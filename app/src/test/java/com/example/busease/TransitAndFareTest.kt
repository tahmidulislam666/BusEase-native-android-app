package com.example.busease

import com.example.busease.data.model.BusCategory
import com.example.busease.data.model.FareCalculator
import com.example.busease.data.model.PassengerType
import com.example.busease.data.util.BanglaTransitHelper
import com.example.busease.data.util.DhakaTransitCoordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransitAndFareTest {

    @Test
    fun banglaAndEnglishStopMatchingWorksAcrossFormats() {
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Farmgate", "farm"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Farmgate", "ফার্ম"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Farmgate", "ফার্মগেট - Farmgate"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Jashimuddin (Uttara)", "উত্তরা - Uttara"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Dhanmondi 27", "ধানমন্ডি - Dhanmondi"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Gulshan 1", "গুলশান - Gulshan"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Mirpur 10", "মিরপুর ১০"))

        // Verify decomposed vs precomposed Bengali Unicode normalization (ড় vs ড়)
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Kuril Bishwa Road", "কুড়িল"))
        assertTrue(BanglaTransitHelper.doesStopMatchQuery("Kuril Bishwa Road", "কুড়িল"))

        // Verify typo fix in Golap Shah Mazar translation
        assertEquals("গোলাপ শাহ মাজার", BanglaTransitHelper.getBanglaStopName("Golap Shah Mazar"))
    }

    @Test
    fun coordinateLookupAndHaversineDistanceAreAccurate() {
        val farmgate = DhakaTransitCoordinates.getStopCoordinate("ফার্মগেট - Farmgate")
        val motijheel = DhakaTransitCoordinates.getStopCoordinate("Motijheel")
        val uttara = DhakaTransitCoordinates.getStopCoordinate("উত্তরা - Uttara")
        val dhanmondi = DhakaTransitCoordinates.getStopCoordinate("ধানমন্ডি")
        val gulshan = DhakaTransitCoordinates.getStopCoordinate("গুলশান")

        assertNotNull(farmgate)
        assertNotNull(motijheel)
        assertNotNull(uttara)
        assertNotNull(dhanmondi)
        assertNotNull(gulshan)

        val directMeters = DhakaTransitCoordinates.calculateDistanceMeters(
            farmgate!!.latitude, farmgate.longitude,
            motijheel!!.latitude, motijheel.longitude
        )
        assertTrue("Expected ~4.3 km between Farmgate & Motijheel, was $directMeters", directMeters in 3500.0..5200.0)
    }

    @Test
    fun routePolylineInterpolatesUnknownStops() {
        val polyline = DhakaTransitCoordinates.resolveRoutePolyline(
            listOf("Mirpur 10", "Unknown Intermediate Stop", "Farmgate")
        )
        assertEquals(3, polyline.size)
        val mid = polyline[1].second
        assertTrue(mid.latitude in 23.75..23.82)
        assertTrue(mid.longitude in 90.36..90.40)
    }

    @Test
    fun fareCalculatorAppliesBrtaRatesMinimumsAndConcessions() {
        // Non-AC minimum fare 10 BDT for short 1 km trip
        val shortNonAc = FareCalculator.computeFareBreakdown(
            distanceKm = 1.0,
            passengerType = PassengerType.REGULAR,
            passengerCount = 1,
            isRoundTrip = false,
            busCategory = BusCategory.REGULAR_NON_AC
        )
        assertEquals(10, shortNonAc.baseFarePerPerson)
        assertEquals(10, shortNonAc.totalFare)

        // Non-AC 10 km: round(10 * 2.45) = 25 BDT
        val regular10Km = FareCalculator.computeFareBreakdown(
            distanceKm = 10.0,
            passengerType = PassengerType.REGULAR,
            passengerCount = 1,
            isRoundTrip = false,
            busCategory = BusCategory.REGULAR_NON_AC
        )
        assertEquals(25, regular10Km.baseFarePerPerson)
        assertEquals(0, regular10Km.discountPerPerson)
        assertEquals(25, regular10Km.totalFare)

        // Student Half Pass (50% off, min 5 BDT), 2 passengers, round trip
        val studentGroupRoundTrip = FareCalculator.computeFareBreakdown(
            distanceKm = 10.0,
            passengerType = PassengerType.STUDENT,
            passengerCount = 2,
            isRoundTrip = true,
            busCategory = BusCategory.REGULAR_NON_AC
        )
        assertEquals(12, studentGroupRoundTrip.discountPerPerson)
        assertEquals(13, studentGroupRoundTrip.netFarePerPerson)
        assertEquals(52, studentGroupRoundTrip.totalFare)

        // Student minimum fare floor of 5 BDT on short 10 BDT trip
        val shortStudent = FareCalculator.computeFareBreakdown(
            distanceKm = 1.0,
            passengerType = PassengerType.STUDENT,
            passengerCount = 1,
            isRoundTrip = false,
            busCategory = BusCategory.REGULAR_NON_AC
        )
        assertEquals(5, shortStudent.netFarePerPerson)

        // Senior Citizen 20% off, min 8 BDT
        val senior10Km = FareCalculator.computeFareBreakdown(
            distanceKm = 10.0,
            passengerType = PassengerType.SENIOR,
            passengerCount = 1,
            isRoundTrip = false,
            busCategory = BusCategory.REGULAR_NON_AC
        )
        assertEquals(5, senior10Km.discountPerPerson)
        assertEquals(20, senior10Km.netFarePerPerson)

        // AC Express rate: 4.00/km, min 20 BDT
        val shortAc = FareCalculator.computeFareBreakdown(
            distanceKm = 2.0,
            passengerType = PassengerType.REGULAR,
            passengerCount = 1,
            isRoundTrip = false,
            busCategory = BusCategory.AC_EXPRESS
        )
        assertEquals(20, shortAc.totalFare)

        val ac10Km = FareCalculator.computeFareBreakdown(
            distanceKm = 10.0,
            passengerType = PassengerType.REGULAR,
            passengerCount = 1,
            isRoundTrip = false,
            busCategory = BusCategory.AC_EXPRESS
        )
        assertEquals(40, ac10Km.totalFare)
    }
}
