package com.example.busease.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.busease.data.util.BanglaTransitHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AutocompleteStopInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "stop_input",
    trailingAction: (@Composable () -> Unit)? = null,
    onSuggestionSelected: ((String) -> Unit)? = null,
    onSearchAction: (() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }
    var filteredSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    // Fast asynchronous background filter to prevent UI lag while typing
    LaunchedEffect(value, suggestions) {
        val q = value.trim()
        if (q.isEmpty()) {
            filteredSuggestions = emptyList()
        } else {
            val results = withContext(Dispatchers.Default) {
                val qLower = q.lowercase()
                val qDigits = BanglaTransitHelper.banglaToEnglishDigits(qLower)

                // Split into primary prefix matches and secondary matches
                val (prefixList, otherList) = suggestions.partition { stop ->
                    val sLower = stop.lowercase()
                    val sDigits = BanglaTransitHelper.banglaToEnglishDigits(sLower)
                    sLower.startsWith(qLower) || sDigits.startsWith(qDigits)
                }

                val matches = mutableListOf<String>()
                val seen = HashSet<String>()

                for (stop in prefixList) {
                    if (BanglaTransitHelper.doesStopMatchQuery(stop, q)) {
                        if (seen.add(stop)) {
                            matches.add(stop)
                            if (matches.size >= 20) break
                        }
                    }
                }

                if (matches.size < 20) {
                    for (stop in otherList) {
                        if (BanglaTransitHelper.doesStopMatchQuery(stop, q)) {
                            if (seen.add(stop)) {
                                matches.add(stop)
                                if (matches.size >= 20) break
                            }
                        }
                    }
                }

                matches
            }
            filteredSuggestions = results
        }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                showSuggestions = true
            },
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (trailingAction != null) {
                        trailingAction()
                    }
                    if (value.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                onValueChange("")
                                showSuggestions = false
                            },
                            modifier = Modifier.testTag("${testTagPrefix}_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear input"
                            )
                        }
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    showSuggestions = false
                    onSearchAction?.invoke()
                }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTagPrefix)
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                    if (focusState.isFocused && value.isNotBlank()) {
                        showSuggestions = true
                    }
                }
        )

        // Robust inline suggestions card that stays visible when typing 1, 2, 3+ characters
        // and doesn't get dismissed or detached by IME soft keyboard updates
        AnimatedVisibility(
            visible = showSuggestions && filteredSuggestions.isNotEmpty() && value.isNotBlank(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp)
                    .heightIn(max = 240.dp)
                    .testTag("${testTagPrefix}_suggestions_card")
            ) {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(filteredSuggestions) { suggestion ->
                        val banglaName = BanglaTransitHelper.getBanglaStopName(suggestion)
                        val isBanglaQuery = BanglaTransitHelper.isBangla(value)
                        val chosen = if (isBanglaQuery && banglaName != suggestion) banglaName else suggestion

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onValueChange(chosen)
                                    showSuggestions = false
                                    onSuggestionSelected?.invoke(chosen)
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("${testTagPrefix}_item_${suggestion.replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = chosen,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (banglaName != suggestion) {
                                        Text(
                                            text = if (isBanglaQuery) suggestion else banglaName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    }
                }
            }
        }
    }
}
