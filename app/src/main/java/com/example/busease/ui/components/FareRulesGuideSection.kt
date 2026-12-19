package com.example.busease.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.busease.data.AppLanguage
import com.example.busease.data.AppStrings

@Composable
fun FareRulesGuideSection(
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val isBn = (lang == AppLanguage.BANGLA)

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Policy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = AppStrings.storedRulesGuideTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = AppStrings.storedRulesGuideDesc(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                )

                // Rule 1: Distance rate
                RuleItem(
                    icon = Icons.Default.Bookmark,
                    title = if (isBn) "১. কিলোমিটার ভিত্তিক সরকারি রেট" else "1. Official Distance Rate",
                    description = if (isBn) 
                        "ঢাকা ও চট্টগ্রাম মহানগরীর রুটে চলাচলকারী ডিজেল ও সিএনজি চালিত বাসের জন্য সরকার নির্ধারিত রেট প্রতি কিলোমিটার ২.৪৫ টাকা।"
                    else "The government-notified rate for city buses in Dhaka and Chittagong is ৳2.45 per kilometer."
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Rule 2: Minimum fare
                RuleItem(
                    icon = Icons.Default.Gavel,
                    title = if (isBn) "২. সর্বনিম্ন ভাড়া নীতি" else "2. Minimum Fare Policy",
                    description = if (isBn) 
                        "মহানগরীর বাসে যেকোনো দূরত্বের যাত্রার জন্য সর্বনিম্ন ভাড়া ১০ (দশ) টাকা এবং মিনিবাসের ক্ষেত্রে সর্বনিম্ন ভাড়া ৮ (আট) টাকা বাধ্যতামূলক।"
                    else "The statutory minimum fare in city transit is ৳10 for standard buses and ৳8 for minibuses, regardless of short travel distance."
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Rule 3: Student concession
                RuleItem(
                    icon = Icons.Default.School,
                    title = if (isBn) "৩. শিক্ষার্থী হাফ পাস (৫০% ভাড়া)" else "3. Student Half-Pass Concession",
                    description = if (isBn) 
                        "শিক্ষাপ্রতিষ্ঠানের ছবিযুক্ত বৈধ আইডি কার্ড প্রদর্শন সাপেক্ষে শিক্ষার্থীরা ৫০% ভাড়ায় চলাচল করতে পারবে (সরকারি ছুটির দিন ব্যতীত কার্যদিবসে সকাল ৬টা থেকে রাত ৮টা পর্যন্ত)।"
                    else "Students carrying valid institutional student photo ID cards are entitled to a 50% concession on standard fares during operational academic days."
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Rule 4: AC bus guidelines
                RuleItem(
                    icon = Icons.Default.Security,
                    title = if (isBn) "৪. এসি এক্সপ্রেস বাস নীতিমালা" else "4. AC Express Bus Guidelines",
                    description = if (isBn) 
                        "শীতাতপ নিয়ন্ত্রিত (এসি) বাসের ক্ষেত্রে দূরত্ব ভিত্তিক বিশেষ অনুমোদিত হার (আনুমানিক ৳৪.০০/কিমি) ও সর্বনিম্ন ভাড়া ২০ টাকা কার্যকর।"
                    else "Air-conditioned express city buses operate on dedicated comfort schedules with an estimated ~৳4.00/km distance rate and ৳20 minimum fare."
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Rule 5: BRTA emergency helpline / complaint
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isBn) "অতিরিক্ত ভাড়া বা অনিয়মে বিআরটিএ হেল্পলাইন" else "BRTA Consumer Protection Hotline",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isBn) 
                                    "চার্টের অতিরিক্ত ভাড়া দাবি করলে বা অসৌজন্যমূলক আচরণে বিআরটিএ হেল্পলাইন ১৬১০৭ অথবা ০২-৫৫০৪০৭১৬ এ গাড়ির নম্বরসহ অভিযোগ জানাতে পারবেন।"
                                else "For overcharging or transit irregularities, report vehicle numbers to the BRTA national helpline at 16107 or 02-55040716.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                lineHeight = 18.sp
            )
        }
    }
}
