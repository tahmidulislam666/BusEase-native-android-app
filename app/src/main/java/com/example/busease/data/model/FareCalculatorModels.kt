package com.example.busease.data.model

enum class PassengerType {
    REGULAR,
    STUDENT,
    SENIOR;

    fun getDisplayName(isBangla: Boolean): String = when (this) {
        REGULAR -> if (isBangla) "সাধারণ (পূর্ণ ভাড়া)" else "Regular"
        STUDENT -> if (isBangla) "শিক্ষার্থী (হাফ পাস ৫০%)" else "Student (Half 50%)"
        SENIOR -> if (isBangla) "প্রবীণ নাগরিক" else "Senior"
    }
}

enum class BusCategory {
    REGULAR_NON_AC,
    AC_EXPRESS;

    fun getDisplayName(isBangla: Boolean): String = when (this) {
        REGULAR_NON_AC -> if (isBangla) "সাধারণ বাস (Non-AC)" else "Regular (Non-AC)"
        AC_EXPRESS -> if (isBangla) "এসি বাস (AC Express)" else "AC Express"
    }

    fun getRatePerKm(): Double = when (this) {
        REGULAR_NON_AC -> 2.45
        AC_EXPRESS -> 4.00
    }

    fun getMinFare(): Int = when (this) {
        REGULAR_NON_AC -> 10
        AC_EXPRESS -> 20
    }
}

data class FareCalculationResult(
    val fromStop: String,
    val toStop: String,
    val distanceKm: Double,
    val baseFarePerPerson: Int,
    val passengerType: PassengerType,
    val passengerCount: Int,
    val isRoundTrip: Boolean,
    val busCategory: BusCategory,
    val discountPerPerson: Int,
    val netFarePerPerson: Int,
    val totalFare: Int,
    val appliedRuleDescription: String,
    val matchedRouteName: String = "",
    val availableBuses: List<BusRoute> = emptyList()
)

data class FareBreakdownComputation(
    val baseFarePerPerson: Int,
    val discountPerPerson: Int,
    val netFarePerPerson: Int,
    val totalFare: Int,
    val appliedRuleDescription: String
)

object FareCalculator {
    fun computeFareBreakdown(
        distanceKm: Double,
        passengerType: PassengerType = PassengerType.REGULAR,
        passengerCount: Int = 1,
        isRoundTrip: Boolean = false,
        busCategory: BusCategory = BusCategory.REGULAR_NON_AC
    ): FareBreakdownComputation {
        val safeDistanceKm = if (distanceKm < 0.5) 1.0 else distanceKm
        val rate = busCategory.getRatePerKm()
        val minFare = busCategory.getMinFare()
        val calculated = Math.round(safeDistanceKm * rate).toInt()
        val baseFare = Math.max(minFare, calculated)

        val ruleDescription = if (busCategory == BusCategory.AC_EXPRESS) {
            "বিআরটিএ এসি বাস নীতিমালা (কিলোমিটার প্রতি ৳৪.০০, সর্বনিম্ন ৳২০)"
        } else {
            "বিআরটিএ সরকারি দূরত্ব রেট (কিলোমিটার প্রতি ৳২.৪৫, সর্বনিম্ন ৳১০)"
        }

        val discountPerPerson: Int
        val netFarePerPerson: Int

        when (passengerType) {
            PassengerType.STUDENT -> {
                val halfDiscount = baseFare / 2
                discountPerPerson = halfDiscount
                netFarePerPerson = Math.max(5, baseFare - halfDiscount)
            }
            PassengerType.SENIOR -> {
                val seniorDiscount = Math.round(baseFare * 0.20).toInt()
                discountPerPerson = seniorDiscount
                netFarePerPerson = Math.max(8, baseFare - seniorDiscount)
            }
            PassengerType.REGULAR -> {
                discountPerPerson = 0
                netFarePerPerson = baseFare
            }
        }

        val tripMultiplier = if (isRoundTrip) 2 else 1
        val safeCount = Math.max(1, passengerCount)
        val totalFare = netFarePerPerson * safeCount * tripMultiplier

        return FareBreakdownComputation(
            baseFarePerPerson = baseFare,
            discountPerPerson = discountPerPerson,
            netFarePerPerson = netFarePerPerson,
            totalFare = totalFare,
            appliedRuleDescription = ruleDescription
        )
    }
}
