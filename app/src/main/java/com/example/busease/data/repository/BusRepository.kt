package com.example.busease.data.repository

import android.content.Context
import androidx.room.Room
import com.example.busease.data.local.AppDatabase
import com.example.busease.data.local.CachedBusRouteEntity
import com.example.busease.data.local.FavoriteBusEntity
import com.example.busease.data.model.BusCategory
import com.example.busease.data.model.BusRoute
import com.example.busease.data.model.FareCalculationResult
import com.example.busease.data.model.PassengerType
import com.example.busease.data.util.BanglaTransitHelper
import com.example.busease.data.util.DhakaTransitCoordinates
import com.example.busease.data.util.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BusRepository private constructor(appContext: Context) {

    private val assets = appContext.assets

    private val db = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "busease_local.db"
    )
        .fallbackToDestructiveMigration()
        .build()

    private val favoriteDao = db.favoriteBusDao()
    private val cachedRouteDao = db.cachedBusRouteDao()

    @Volatile
    private var cachedBuses: List<BusRoute>? = null

    @Volatile
    private var cachedStops: List<String>? = null

    @Volatile
    private var cachedFareStops: List<String>? = null

    /**
     * Returns all buses from the local Room database cache first.
     * If the Room database cache is empty, it parses and populates the database
     * from the bundled dataset so it is permanently cached offline.
     */
    suspend fun getAllBuses(): List<BusRoute> = withContext(Dispatchers.IO) {
        cachedBuses?.let { return@withContext it }

        // 1. Check Room database cache first
        try {
            val roomEntities = cachedRouteDao.getAllCachedRoutes()
            if (roomEntities.isNotEmpty()) {
                val mapped = roomEntities.map { entity ->
                    BusRoute(
                        id = entity.routeId,
                        englishName = entity.englishName,
                        banglaName = entity.banglaName,
                        image = entity.image,
                        routes = parseJsonStops(entity.stopsJson),
                        serviceType = entity.serviceType,
                        time = entity.time
                    )
                }
                cachedBuses = mapped
                return@withContext mapped
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Room cache was empty: load initial dataset, cache into Room database, and return
        val buses = mutableListOf<BusRoute>()
        val entitiesToCache = mutableListOf<CachedBusRouteEntity>()
        try {
            val jsonString = assets.open("dhaka-city-local-bus.json").bufferedReader().use { it.readText() }
            val rootObj = JSONObject(jsonString)
            val dataArray = rootObj.optJSONArray("data") ?: JSONArray()
            for (i in 0 until dataArray.length()) {
                val item = dataArray.getJSONObject(i)
                val english = item.optString("english", "")
                val bangla = item.optString("bangle", "")
                val image = item.optString("image", "")
                val serviceType = item.optString("service_type", "")
                val time = item.optString("time", "")
                val routesJson = item.optJSONArray("routes") ?: JSONArray()
                val routesList = mutableListOf<String>()
                for (j in 0 until routesJson.length()) {
                    val stop = routesJson.optString(j, "").trim()
                    if (stop.isNotEmpty()) {
                        routesList.add(stop)
                    }
                }
                if (english.isNotEmpty()) {
                    val start = routesList.firstOrNull() ?: ""
                    val end = routesList.lastOrNull() ?: ""
                    val uniqueId = "${english}_${start}_${end}_$i"
                    val bus = BusRoute(
                        id = uniqueId,
                        englishName = english,
                        banglaName = bangla,
                        image = image,
                        routes = routesList,
                        serviceType = serviceType,
                        time = time
                    )
                    buses.add(bus)

                    // Prepare Room Entity
                    val stopsArray = JSONArray(routesList)
                    entitiesToCache.add(
                        CachedBusRouteEntity(
                            routeId = uniqueId,
                            englishName = english,
                            banglaName = bangla,
                            serviceType = serviceType,
                            image = image,
                            time = time,
                            startStop = start,
                            endStop = end,
                            stopsJson = stopsArray.toString(),
                            stopsCount = routesList.size,
                            cachedAt = System.currentTimeMillis()
                        )
                    )
                }
            }

            // Persist full route catalog into Room DB for 100% offline access
            if (entitiesToCache.isNotEmpty()) {
                cachedRouteDao.insertAll(entitiesToCache)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        cachedBuses = buses
        buses
    }

    private fun parseJsonStops(stopsJson: String): List<String> {
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(stopsJson)
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "").trim()
                if (s.isNotEmpty()) list.add(s)
            }
        } catch (e: Exception) {
            // Fallback to comma separated
            return stopsJson.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return list
    }

    /**
     * Re-caches/syncs routes into Room Database explicitly.
     */
    suspend fun refreshLocalDatabaseCache(): Int = withContext(Dispatchers.IO) {
        cachedBuses = null
        cachedRouteDao.clearAll()
        val reloaded = getAllBuses()
        reloaded.size
    }

    /**
     * Returns total number of cached routes currently in Room Database.
     */
    suspend fun getCachedRoutesCount(): Int = withContext(Dispatchers.IO) {
        cachedRouteDao.getCachedRoutesCount()
    }

    suspend fun getAllStops(): List<String> = withContext(Dispatchers.IO) {
        cachedStops?.let { return@withContext it }
        val buses = getAllBuses()
        val stopSet = sortedSetOf<String>(String.CASE_INSENSITIVE_ORDER)
        for (bus in buses) {
            for (stop in bus.routes) {
                if (stop.isNotBlank()) {
                    stopSet.add(stop)
                }
            }
        }
        val list = stopSet.toList()
        cachedStops = list
        list
    }

    suspend fun searchBusesBetween(start: String, end: String): List<BusRoute> = withContext(Dispatchers.IO) {
        val allBuses = getAllBuses()
        val s = start.trim()
        val e = end.trim()

        if (s.isEmpty() && e.isEmpty()) return@withContext allBuses

        allBuses.filter { bus ->
            val startMatch = if (s.isNotEmpty()) {
                bus.routes.any { stop -> BanglaTransitHelper.doesStopMatchQuery(stop, s) }
            } else true

            val endMatch = if (e.isNotEmpty()) {
                bus.routes.any { stop -> BanglaTransitHelper.doesStopMatchQuery(stop, e) }
            } else true

            startMatch && endMatch
        }
    }

    suspend fun searchBusesByQuery(query: String): List<BusRoute> = withContext(Dispatchers.IO) {
        val allBuses = getAllBuses()
        val q = query.trim()
        if (q.isEmpty()) return@withContext allBuses

        val qLower = q.lowercase()
        allBuses.filter { bus ->
            bus.englishName.lowercase().contains(qLower) ||
                    bus.banglaName.contains(q) ||
                    bus.banglaName.lowercase().contains(qLower) ||
                    bus.serviceType.lowercase().contains(qLower) ||
                    bus.routes.any { stop -> BanglaTransitHelper.doesStopMatchQuery(stop, q) }
        }
    }

    suspend fun getBusById(id: String): BusRoute? = withContext(Dispatchers.IO) {
        getAllBuses().firstOrNull { it.routeId == id || it.id == id }
    }

    /**
     * Finds bus routes that have one or more stops within [radiusMeters] (default 1000m / 1km)
     * of the specified user latitude and longitude.
     * Returns matching bus routes paired with their nearest stop name and distance in meters.
     */
    suspend fun searchBusesNearLocation(
        userLat: Double,
        userLon: Double,
        radiusMeters: Double = 1000.0
    ): List<NearbyBusMatch> = withContext(Dispatchers.IO) {
        val allBuses = getAllBuses()
        val nearbyStopsWithDist = DhakaTransitCoordinates.getStopsWithinRadius(userLat, userLon, radiusMeters)
        if (nearbyStopsWithDist.isEmpty()) return@withContext emptyList()

        // Create quick lookup for stop name -> distance in meters
        val stopDistanceMap = mutableMapOf<String, Double>()
        for ((stopName, dist) in nearbyStopsWithDist) {
            stopDistanceMap[stopName.lowercase().trim()] = dist
        }

        val results = mutableListOf<NearbyBusMatch>()
        for (bus in allBuses) {
            var minDistance = Double.MAX_VALUE
            var closestStopName = ""

            for (busStop in bus.routes) {
                val clean = busStop.lowercase().trim()
                // Direct lookup or fuzzy match against known nearby stops
                var matchedDist: Double? = stopDistanceMap[clean]
                if (matchedDist == null) {
                    for ((knownStop, dist) in stopDistanceMap) {
                        if (clean.contains(knownStop) || knownStop.contains(clean)) {
                            matchedDist = dist
                            break
                        }
                    }
                }

                if (matchedDist != null && matchedDist < minDistance) {
                    minDistance = matchedDist
                    closestStopName = busStop
                }
            }

            if (minDistance <= radiusMeters && closestStopName.isNotEmpty()) {
                results.add(
                    NearbyBusMatch(
                        bus = bus,
                        nearestStop = closestStopName,
                        distanceMeters = minDistance
                    )
                )
            }
        }

        // Sort by distance to nearest stop (closest first)
        results.sortedBy { it.distanceMeters }
    }

    suspend fun getBusByName(name: String): BusRoute? = withContext(Dispatchers.IO) {
        getAllBuses().firstOrNull { it.routeId == name || it.id == name || it.englishName.equals(name, ignoreCase = true) }
    }

    val DEFAULT_TOP_STOPS = listOf(
        "ফার্মগেট - Farmgate",
        "মিরপুর ১০ - Mirpur 10",
        "মিরপুর ১ - Mirpur 1",
        "মিরপুর ১২ - Mirpur 12",
        "মতিঝিল - Motijheel",
        "উত্তরা - Uttara",
        "বিমানবন্দর - Airport",
        "ধানমন্ডি - Dhanmondi",
        "ধানমন্ডি ২৭ - Dhanmondi 27",
        "ধানমন্ডি ৩২ - Dhanmondi 32",
        "যাত্রাবাড়ী - Jatrabari",
        "গুলিস্তান - Gulistan",
        "শাহবাগ - Shahbag",
        "মহাখালী - Mohakhali",
        "গুলশান - Gulshan",
        "গুলশান ১ - Gulshan 1",
        "গুলশান ২ - Gulshan 2",
        "বনানী - Banani",
        "সায়েন্স ল্যাব - Science Lab",
        "আজিমপুর - Azimpur",
        "বাড্ডা - Badda",
        "নতুন বাজার - Notun Bazar",
        "কুড়িল বিশ্বরোড - Kuril Bishwa Road",
        "গাবতলী - Gabtoli",
        "রামপুরা - Rampura",
        "মালিবাগ - Malibag",
        "সায়েদাবাদ - Sayedabad",
        "মোহাম্মদপুর - Mohammadpur",
        "আসাদগেট - Asad Gate",
        "শ্যামলী - Shyamoli",
        "টেকনিক্যাল - Technical",
        "কাওরান বাজার - Kawran Bazar",
        "বাংলামোটর - Bangla Motor",
        "প্রেস ক্লাব - Press Club",
        "পল্টন - Paltan",
        "কমলাপুর - Kamalapur",
        "সদরঘাট - Sadarghat",
        "কাকরাইল - Kakrail",
        "বিজয় সরণি - Bijoy Sarani",
        "আগারগাঁও - Agargaon",
        "শেওড়াপাড়া - Shewrapara",
        "কাজীপাড়া - Kazipara"
    )

    fun getInitialFareStops(): List<String> {
        return cachedFareStops ?: DEFAULT_TOP_STOPS
    }

    suspend fun getFareStops(): List<String> = withContext(Dispatchers.IO) {
        cachedFareStops?.let { return@withContext it }
        val combined = sortedSetOf<String>(String.CASE_INSENSITIVE_ORDER)
        combined.addAll(DEFAULT_TOP_STOPS)
        try {
            val routeStops = getAllStops()
            for (stop in routeStops) {
                val bn = BanglaTransitHelper.getBanglaStopName(stop)
                if (bn != stop) {
                    combined.add("$bn - $stop")
                } else {
                    combined.add(stop)
                }
            }
        } catch (_: Exception) {}
        val list = combined.toList()
        cachedFareStops = list
        list
    }

    /**
     * Estimates bus fare and distance between two stops on a route
     * using smoothed route corridor coordinates and BRTA government rate
     * (~2.45 BDT/km with minimum fare of 10 BDT).
     */
    suspend fun estimateRouteFare(
        fromStop: String,
        toStop: String,
        routeStops: List<String>
    ): RouteFareEstimate = withContext(Dispatchers.IO) {
        val cleanFrom = fromStop.trim()
        val cleanTo = toStop.trim()
        if (cleanFrom.isEmpty() || cleanTo.isEmpty()) {
            return@withContext RouteFareEstimate(
                fareTaka = 0,
                distanceKm = 0.0,
                stopsTraveled = 0,
                source = "none"
            )
        }

        // If the same stop is selected as pickup and drop-off
        if (cleanFrom.equals(cleanTo, ignoreCase = true)) {
            return@withContext RouteFareEstimate(
                fareTaka = 0,
                distanceKm = 0.0,
                stopsTraveled = 0,
                source = "same_stop"
            )
        }

        // Calculate stops count along routeStops
        val stopsLower = routeStops.map { it.trim().lowercase() }
        val idx1 = stopsLower.indexOf(cleanFrom.lowercase())
        val idx2 = stopsLower.indexOf(cleanTo.lowercase())
        val stopsTraveled = if (idx1 != -1 && idx2 != -1) Math.abs(idx2 - idx1) else 1

        // Route corridor coordinate distance estimation using smoothed polyline
        var distKm = 0.0
        if (idx1 != -1 && idx2 != -1 && routeStops.isNotEmpty()) {
            val polyline = DhakaTransitCoordinates.resolveRoutePolyline(routeStops)
            val startIdx = Math.min(idx1, idx2)
            val endIdx = Math.max(idx1, idx2)
            var accumMeters = 0.0
            for (i in startIdx until endIdx) {
                if (i < polyline.size && i + 1 < polyline.size) {
                    val p1 = polyline[i].second
                    val p2 = polyline[i + 1].second
                    val leg = DhakaTransitCoordinates.calculateDistanceMeters(
                        p1.latitude, p1.longitude,
                        p2.latitude, p2.longitude
                    )
                    val realisticLeg = if (leg < 200.0) 950.0 else (leg * 1.18)
                    accumMeters += realisticLeg
                } else {
                    accumMeters += 1200.0
                }
            }
            distKm = accumMeters / 1000.0
        } else {
            val c1 = DhakaTransitCoordinates.getStopCoordinate(cleanFrom)
            val c2 = DhakaTransitCoordinates.getStopCoordinate(cleanTo)
            if (c1 != null && c2 != null) {
                val directMeters = DhakaTransitCoordinates.calculateDistanceMeters(
                    c1.latitude, c1.longitude,
                    c2.latitude, c2.longitude
                )
                distKm = (directMeters * 1.25) / 1000.0
            } else {
                distKm = stopsTraveled * 1.35
            }
        }

        if (distKm < 0.5) {
            distKm = Math.max(1.0, stopsTraveled * 1.2)
        }

        // Dhaka City bus official government rate: ৳2.45 per km, minimum fare ৳10
        val calcFare = Math.round(distKm * 2.45).toInt()
        val finalFare = Math.max(10, calcFare)

        RouteFareEstimate(
            fareTaka = finalFare,
            distanceKm = distKm,
            stopsTraveled = stopsTraveled,
            source = "BRTA Distance Rate (৳2.45/km, Min ৳10)"
        )
    }

    /**
     * Calculates estimated bus fares based on BRTA distance-based fare rules,
     * passenger category concessions (e.g. Student 50% discount),
     * passenger count, round-trip calculations, and connecting direct buses.
     */
    suspend fun calculateDetailedFare(
        fromStop: String,
        toStop: String,
        passengerType: PassengerType = PassengerType.REGULAR,
        passengerCount: Int = 1,
        isRoundTrip: Boolean = false,
        busCategory: BusCategory = BusCategory.REGULAR_NON_AC
    ): FareCalculationResult = withContext(Dispatchers.IO) {
        val cleanFrom = fromStop.trim()
        val cleanTo = toStop.trim()

        if (cleanFrom.isEmpty() || cleanTo.isEmpty() || cleanFrom.equals(cleanTo, ignoreCase = true)) {
            return@withContext FareCalculationResult(
                fromStop = cleanFrom,
                toStop = cleanTo,
                distanceKm = 0.0,
                baseFarePerPerson = 0,
                passengerType = passengerType,
                passengerCount = Math.max(1, passengerCount),
                isRoundTrip = isRoundTrip,
                busCategory = busCategory,
                discountPerPerson = 0,
                netFarePerPerson = 0,
                totalFare = 0,
                appliedRuleDescription = if (cleanFrom.equals(cleanTo, ignoreCase = true) && cleanFrom.isNotEmpty())
                    "উৎস এবং গন্তব্য একই স্টপ হয়েছে" else "উৎস ও গন্তব্য স্টপ নির্বাচন করুন",
                availableBuses = emptyList()
            )
        }

        // Find available direct buses between these two stops
        val availableBuses = searchBusesBetween(cleanFrom, cleanTo)

        // Compute route corridor distance: prefer coordinate lookup, and refine using direct bus corridor if available
        var distanceKm = 0.0
        val c1 = DhakaTransitCoordinates.getStopCoordinate(cleanFrom)
        val c2 = DhakaTransitCoordinates.getStopCoordinate(cleanTo)
        if (c1 != null && c2 != null) {
            val directMeters = DhakaTransitCoordinates.calculateDistanceMeters(
                c1.latitude, c1.longitude,
                c2.latitude, c2.longitude
            )
            distanceKm = (directMeters * 1.28) / 1000.0
        } else if (availableBuses.isNotEmpty()) {
            val firstBus = availableBuses.first()
            val i1 = firstBus.routes.indexOfFirst { BanglaTransitHelper.doesStopMatchQuery(it, cleanFrom) }
            val i2 = firstBus.routes.indexOfFirst { BanglaTransitHelper.doesStopMatchQuery(it, cleanTo) }
            val stopsBetween = if (i1 != -1 && i2 != -1) Math.max(1, Math.abs(i2 - i1)) else 3
            distanceKm = stopsBetween * 1.35
        } else {
            distanceKm = 4.5
        }
        val safeDistanceKm = if (distanceKm < 0.5) 1.0 else distanceKm
        val breakdown = com.example.busease.data.model.FareCalculator.computeFareBreakdown(
            distanceKm = safeDistanceKm,
            passengerType = passengerType,
            passengerCount = passengerCount,
            isRoundTrip = isRoundTrip,
            busCategory = busCategory
        )

        FareCalculationResult(
            fromStop = cleanFrom,
            toStop = cleanTo,
            distanceKm = safeDistanceKm,
            baseFarePerPerson = breakdown.baseFarePerPerson,
            passengerType = passengerType,
            passengerCount = Math.max(1, passengerCount),
            isRoundTrip = isRoundTrip,
            busCategory = busCategory,
            discountPerPerson = breakdown.discountPerPerson,
            netFarePerPerson = breakdown.netFarePerPerson,
            totalFare = breakdown.totalFare,
            appliedRuleDescription = breakdown.appliedRuleDescription,
            matchedRouteName = availableBuses.firstOrNull()?.englishName ?: "",
            availableBuses = availableBuses
        )
    }

    fun getAllFavorites(): Flow<List<FavoriteBusEntity>> = favoriteDao.getAllFavorites()

    fun isFavorite(routeId: String): Flow<Boolean> = favoriteDao.isFavorite(routeId)

    suspend fun toggleFavorite(bus: BusRoute) = withContext(Dispatchers.IO) {
        val entity = FavoriteBusEntity(
            routeId = bus.routeId,
            englishName = bus.englishName,
            banglaName = bus.banglaName,
            serviceType = bus.serviceType,
            image = bus.image,
            startStop = bus.startStop,
            endStop = bus.endStop,
            stopsCsv = bus.routes.joinToString(",")
        )
        favoriteDao.insertFavorite(entity)
    }

    suspend fun removeFavorite(routeId: String) = withContext(Dispatchers.IO) {
        favoriteDao.deleteFavorite(routeId)
    }

    companion object {
        @Volatile
        private var instance: BusRepository? = null

        fun getInstance(context: Context): BusRepository {
            return instance ?: synchronized(this) {
                instance ?: BusRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}

/**
 * Result model representing a bus route passing through a stop within radius of the user.
 */
data class NearbyBusMatch(
    val bus: BusRoute,
    val nearestStop: String,
    val distanceMeters: Double
)

/**
 * Result model for estimated bus fare between two stops along a route.
 */
data class RouteFareEstimate(
    val fareTaka: Int,
    val distanceKm: Double,
    val stopsTraveled: Int,
    val source: String
)
