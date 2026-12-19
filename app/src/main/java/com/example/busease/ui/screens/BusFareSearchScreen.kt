package com.example.busease.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.busease.data.AppLanguage
import com.example.busease.data.AppSettings
import com.example.busease.data.model.BusCategory
import com.example.busease.data.model.FareCalculationResult
import com.example.busease.data.model.PassengerType
import com.example.busease.data.repository.BusRepository
import com.example.busease.ui.components.FareCalculatorCard
import com.example.busease.ui.components.FareResultCard
import com.example.busease.ui.components.FareRulesGuideSection
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class FareTabMode {
    CALCULATOR,
    RULES_GUIDE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusFareSearchScreen(
    onBusClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember { BusRepository.getInstance(context) }
    val appSettings = remember { AppSettings.getInstance(context) }
    val lang = appSettings.appLanguage
    val isBn = (lang == AppLanguage.BANGLA)
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(FareTabMode.CALCULATOR) }

    // Calculator state
    var fromStop by remember { mutableStateOf("") }
    var toStop by remember { mutableStateOf("") }
    var passengerType by remember { mutableStateOf(PassengerType.REGULAR) }
    var passengerCount by remember { mutableIntStateOf(1) }
    var isRoundTrip by remember { mutableStateOf(false) }
    var busCategory by remember { mutableStateOf(BusCategory.REGULAR_NON_AC) }

    var fareStops by remember { mutableStateOf(repository.getInitialFareStops()) }
    var calculationResult by remember { mutableStateOf<FareCalculationResult?>(null) }
    var isCalculating by remember { mutableStateOf(false) }
    var calculateJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        val list = repository.getFareStops()
        if (list.isNotEmpty()) {
            fareStops = list
        }
    }

    fun executeCalculation(
        from: String = fromStop,
        to: String = toStop,
        pType: PassengerType = passengerType,
        count: Int = passengerCount,
        roundTrip: Boolean = isRoundTrip,
        category: BusCategory = busCategory
    ) {
        if (from.isBlank() && to.isBlank()) return
        calculateJob?.cancel()
        calculateJob = scope.launch {
            isCalculating = true
            val res = repository.calculateDetailedFare(
                fromStop = from,
                toStop = to,
                passengerType = pType,
                passengerCount = count,
                isRoundTrip = roundTrip,
                busCategory = category
            )
            calculationResult = res
            isCalculating = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bus_fare_calculator_screen")
    ) {
        // Mode Selector Tab Row
        PrimaryTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = (activeTab == FareTabMode.CALCULATOR),
                onClick = { activeTab = FareTabMode.CALCULATOR },
                text = {
                    Text(
                        text = if (isBn) "ভাড়া ক্যালকুলেটর" else "Calculator",
                        fontWeight = if (activeTab == FareTabMode.CALCULATOR) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                },
                icon = {
                    Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.testTag("tab_fare_calculator")
            )

            Tab(
                selected = (activeTab == FareTabMode.RULES_GUIDE),
                onClick = { activeTab = FareTabMode.RULES_GUIDE },
                text = {
                    Text(
                        text = if (isBn) "সরকারি নীতিমালা" else "Fare Rules",
                        fontWeight = if (activeTab == FareTabMode.RULES_GUIDE) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                },
                icon = {
                    Icon(Icons.Default.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.testTag("tab_fare_rules")
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                FareTabMode.CALCULATOR -> {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))

                        // Fare Calculator Interactive Card
                        FareCalculatorCard(
                            lang = lang,
                            fromStop = fromStop,
                            toStop = toStop,
                            onFromChange = {
                                fromStop = it
                                if (it.isNotBlank() && toStop.isNotBlank()) executeCalculation(from = it)
                            },
                            onToChange = {
                                toStop = it
                                if (fromStop.isNotBlank() && it.isNotBlank()) executeCalculation(to = it)
                            },
                            onSwap = {
                                val temp = fromStop
                                fromStop = toStop
                                toStop = temp
                                if (fromStop.isNotBlank() || toStop.isNotBlank()) {
                                    executeCalculation(from = fromStop, to = toStop)
                                }
                            },
                            fareStops = fareStops,
                            passengerType = passengerType,
                            onPassengerTypeChange = {
                                passengerType = it
                                executeCalculation(pType = it)
                            },
                            passengerCount = passengerCount,
                            onPassengerCountChange = {
                                passengerCount = it
                                executeCalculation(count = it)
                            },
                            isRoundTrip = isRoundTrip,
                            onRoundTripChange = {
                                isRoundTrip = it
                                executeCalculation(roundTrip = it)
                            },
                            busCategory = busCategory,
                            onBusCategoryChange = {
                                busCategory = it
                                executeCalculation(category = it)
                            },
                            isCalculating = isCalculating,
                            onCalculate = { executeCalculation() }
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                    }

                    // Calculation Result Section
                    if (calculationResult != null && calculationResult!!.fromStop.isNotBlank() && calculationResult!!.toStop.isNotBlank()) {
                        val result = calculationResult!!
                        if (result.fromStop.equals(result.toStop, ignoreCase = true)) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier.padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isBn) "উৎস ও গন্তব্য একই স্টপ হয়েছে। অনুগ্রহ করে দুটি ভিন্ন স্টপ নির্বাচন করুন।"
                                                   else "Pickup and drop-off cannot be the same stop. Please select two different stops.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        } else {
                            item {
                                FareResultCard(
                                    result = result,
                                    lang = lang,
                                    onBusClick = onBusClick
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                    }

                    // Stored Rules Quick Reference Section
                    item {
                        FareRulesGuideSection(lang = lang)
                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }

                FareTabMode.RULES_GUIDE -> {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        FareRulesGuideSection(lang = lang)
                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }
        }
    }
}
