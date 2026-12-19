package com.example.busease.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.busease.data.AppLanguage
import com.example.busease.data.AppStrings
import com.example.busease.data.model.BusCategory
import com.example.busease.data.model.PassengerType

private val POPULAR_STOPS = listOf(
    "ফার্মগেট - Farmgate",
    "মিরপুর ১০ - Mirpur 10",
    "মতিঝিল - Motijheel",
    "উত্তরা - Uttara",
    "ধানমন্ডি - Dhanmondi",
    "যাত্রাবাড়ী - Jatrabari",
    "গুলশান - Gulshan",
    "মহাখালী - Mohakhali"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FareCalculatorCard(
    lang: AppLanguage,
    fromStop: String,
    toStop: String,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSwap: () -> Unit,
    fareStops: List<String>,
    passengerType: PassengerType,
    onPassengerTypeChange: (PassengerType) -> Unit,
    passengerCount: Int,
    onPassengerCountChange: (Int) -> Unit,
    isRoundTrip: Boolean,
    onRoundTripChange: (Boolean) -> Unit,
    busCategory: BusCategory,
    onBusCategoryChange: (BusCategory) -> Unit,
    isCalculating: Boolean,
    onCalculate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = (lang == AppLanguage.BANGLA)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fare_calculator_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = AppStrings.fareCalcTitle(lang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = AppStrings.fareCalcDesc(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // From stop autocomplete
            AutocompleteStopInput(
                label = AppStrings.sourceStop(lang),
                value = fromStop,
                onValueChange = onFromChange,
                onSuggestionSelected = { stop ->
                    onFromChange(stop)
                },
                onSearchAction = {
                    if (fromStop.isNotBlank() && toStop.isNotBlank()) onCalculate()
                },
                suggestions = fareStops,
                testTagPrefix = "calc_from_input"
            )

            // Swap locations row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = onSwap,
                    modifier = Modifier.testTag("calc_swap_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Swap Locations",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // To stop autocomplete
            AutocompleteStopInput(
                label = AppStrings.destStop(lang),
                value = toStop,
                onValueChange = onToChange,
                onSuggestionSelected = { stop ->
                    onToChange(stop)
                },
                onSearchAction = {
                    if (fromStop.isNotBlank() && toStop.isNotBlank()) onCalculate()
                },
                suggestions = fareStops,
                testTagPrefix = "calc_to_input"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick popular stops suggestions
            Text(
                text = if (isBn) "দ্রুত স্টপ নির্বাচন করুন:" else "Quick stop suggestions:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                POPULAR_STOPS.forEach { popular ->
                    SuggestionChip(
                        onClick = {
                            if (fromStop.isBlank()) {
                                onFromChange(popular)
                            } else if (toStop.isBlank()) {
                                onToChange(popular)
                            } else {
                                onToChange(popular)
                            }
                        },
                        label = {
                            Text(
                                text = popular.split("-").first().trim(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        border = null
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            )

            // Calculator Parameters: Passenger Category
            Text(
                text = AppStrings.passengerType(lang),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PassengerType.entries.forEach { pType ->
                    val selected = (passengerType == pType)
                    FilterChip(
                        selected = selected,
                        onClick = { onPassengerTypeChange(pType) },
                        label = {
                            Text(
                                text = pType.getDisplayName(isBn),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            val icon = when (pType) {
                                PassengerType.STUDENT -> Icons.Default.School
                                else -> Icons.Default.Person
                            }
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("calc_passenger_${pType.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Responsive FlowRow for Passenger Count Stepper & Bus Service Type
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Passenger Count
                Column {
                    Text(
                        text = AppStrings.passengerCount(lang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (passengerCount > 1) onPassengerCountChange(passengerCount - 1)
                            },
                            enabled = passengerCount > 1,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }

                        Text(
                            text = "$passengerCount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        IconButton(
                            onClick = {
                                if (passengerCount < 10) onPassengerCountChange(passengerCount + 1)
                            },
                            enabled = passengerCount < 10,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Bus Service Category (Non-AC vs AC)
                Column {
                    Text(
                        text = AppStrings.busServiceType(lang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = (busCategory == BusCategory.REGULAR_NON_AC),
                            onClick = { onBusCategoryChange(BusCategory.REGULAR_NON_AC) },
                            label = {
                                Text(
                                    text = if (isBn) "নন-এসি (৳২.৪৫)" else "Non-AC",
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        FilterChip(
                            selected = (busCategory == BusCategory.AC_EXPRESS),
                            onClick = { onBusCategoryChange(BusCategory.AC_EXPRESS) },
                            label = {
                                Text(
                                    text = if (isBn) "এসি বাস" else "AC",
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trip Type: One way vs Round trip
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = AppStrings.tripType(lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    FilterChip(
                        selected = !isRoundTrip,
                        onClick = { onRoundTripChange(false) },
                        label = { Text(AppStrings.oneWay(lang), fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                    FilterChip(
                        selected = isRoundTrip,
                        onClick = { onRoundTripChange(true) },
                        label = { Text(AppStrings.roundTrip(lang), fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Calculate Button
            Button(
                onClick = onCalculate,
                enabled = !isCalculating,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("calculate_fare_action_btn")
            ) {
                if (isCalculating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isBn) "ভাড়া হিসাব করা হচ্ছে..." else "Calculating fare...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.calculateBtn(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
