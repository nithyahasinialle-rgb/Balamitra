package com.balamitra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.border
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.core.localization.LocalAppStrings
import com.balamitra.core.model.Language
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

@Composable
fun InsightsScreen(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val insights = state.centreInsights
    val worker = state.currentWorker

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = s.centreInsightsTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = s.centreInsightsSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp
            )
        }

        // Centre Infrastructure & Location Geotag Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HomeWork,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${worker.centerName} (${worker.centerCode})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Worker: ${worker.name} • ASHA: ${worker.ashaWorkerName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        color = Color(0xFF2C3E50)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF16A085),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Geotag: ${worker.latitude}° N, ${worker.longitude}° E • ${worker.sector}, ${worker.district}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 11.sp,
                            color = Color(0xFF16A085),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Edge Data Usage & Cloud Sync Card (Feature Request)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(0xFF22C55E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Mobile Data Usage: 0.00 KB",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Color(0xFF14532D),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                text = "100% On-Device AI • Saved ~44.9 MB",
                                fontSize = 10.5.sp,
                                color = Color(0xFF166534),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.openDataMonitorDialog() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandYellowPrimary,
                            contentColor = DeepBlack
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = when (state.currentLanguage) {
                                com.balamitra.core.model.Language.TELUGU -> "వివరాలు"
                                com.balamitra.core.model.Language.HINDI -> "जांचें"
                                com.balamitra.core.model.Language.ENGLISH, com.balamitra.core.model.Language.KANNADA, com.balamitra.core.model.Language.MARATHI, com.balamitra.core.model.Language.TAMIL, com.balamitra.core.model.Language.ODIA, com.balamitra.core.model.Language.GUJARATI, com.balamitra.core.model.Language.PUNJABI -> "Inspect"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Aggregate Metrics Cards
        if (insights != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = s.childrenObserved,
                        value = "${insights.activeChildrenCount}",
                        subtitle = "This week",
                        color = Color(0xFF2980B9),
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = s.activitiesDone,
                        value = "${insights.activitiesCompletedThisWeek}",
                        subtitle = "Completed",
                        color = Color(0xFF27AE60),
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = s.followupsPending,
                        value = "${insights.followupsPendingCount}",
                        subtitle = "Active focus",
                        color = Color(0xFFE67E22),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

        // GRAPHICAL REPRESENTATION 1: Weekly Attendance Trend Bar Chart (Mon - Sat)
        item {
            val calendar = java.util.Calendar.getInstance()
            val currentDayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            val currentDayLocalized = com.balamitra.core.localization.getDayOfWeekLocalized(currentDayOfWeek, state.currentLanguage)

            val weekAttendanceData = remember(state.attendanceMap) {
                val presentToday = if (state.attendanceMap.isNotEmpty()) state.attendanceMap.values.count { it } else 13
                listOf(
                    Triple("Mon", if (currentDayOfWeek == java.util.Calendar.MONDAY) presentToday else 14, java.util.Calendar.MONDAY),
                    Triple("Tue", if (currentDayOfWeek == java.util.Calendar.TUESDAY) presentToday else 13, java.util.Calendar.TUESDAY),
                    Triple("Wed", if (currentDayOfWeek == java.util.Calendar.WEDNESDAY) presentToday else 15, java.util.Calendar.WEDNESDAY),
                    Triple("Thu", if (currentDayOfWeek == java.util.Calendar.THURSDAY) presentToday else 13, java.util.Calendar.THURSDAY),
                    Triple("Fri", if (currentDayOfWeek == java.util.Calendar.FRIDAY) presentToday else 14, java.util.Calendar.FRIDAY),
                    Triple("Sat", if (currentDayOfWeek == java.util.Calendar.SATURDAY) presentToday else 15, java.util.Calendar.SATURDAY)
                )
            }
            val maxCapacity = 15

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (state.currentLanguage) {
                                    com.balamitra.core.model.Language.TELUGU -> "వారపు హాజరు గణాంకాలు"
                                    com.balamitra.core.model.Language.HINDI -> "साप्ताहिक उपस्थिति रुझान"
                                    com.balamitra.core.model.Language.ENGLISH, com.balamitra.core.model.Language.KANNADA, com.balamitra.core.model.Language.MARATHI, com.balamitra.core.model.Language.TAMIL, com.balamitra.core.model.Language.ODIA, com.balamitra.core.model.Language.GUJARATI, com.balamitra.core.model.Language.PUNJABI -> "Weekly Attendance Trend"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Avg: 93%",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF27AE60)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Bachupally AWC 1 • Today: $currentDayLocalized",
                        fontSize = 11.sp,
                        color = Color(0xFF7F8C8D)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Bar Chart Columns
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weekAttendanceData.forEach { (dayName, present, dayCal) ->
                            val isToday = dayCal == currentDayOfWeek
                            val barFraction = (present.toFloat() / maxCapacity.toFloat()).coerceIn(0.2f, 1f)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$present",
                                    fontSize = 10.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) Color(0xFFB7950B) else Color(0xFF566573)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height((barFraction * 85).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            if (isToday) BrandYellowPrimary else Color(0xFF3498DB)
                                        )
                                        .let {
                                            if (isToday) it.border(1.5.dp, DeepBlack, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            else it
                                        }
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = dayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) DeepBlack else Color(0xFF7F8C8D)
                                )

                                if (isToday) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(DeepBlack)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // GRAPHICAL REPRESENTATION 2: Nutritional Status Distribution (WHO Standards)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = null,
                                tint = Color(0xFFE67E22),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (state.currentLanguage) {
                                    com.balamitra.core.model.Language.TELUGU -> "పిల్లల పోషణ స్థితి వర్గీకరణ"
                                    com.balamitra.core.model.Language.HINDI -> "पोषण स्थिति वर्गीकरण (WHO)"
                                    com.balamitra.core.model.Language.ENGLISH, com.balamitra.core.model.Language.KANNADA, com.balamitra.core.model.Language.MARATHI, com.balamitra.core.model.Language.TAMIL, com.balamitra.core.model.Language.ODIA, com.balamitra.core.model.Language.GUJARATI, com.balamitra.core.model.Language.PUNJABI -> "Nutritional Status (WHO Standards)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "15 Enrolled",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF566573)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Multi-segment horizontal bar (Normal 73%, MAM 20%, SAM 7%)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.73f)
                                .fillMaxSize()
                                .background(Color(0xFF27AE60))
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .fillMaxSize()
                                .background(Color(0xFFF39C12))
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.07f)
                                .fillMaxSize()
                                .background(Color(0xFFE74C3C))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Legend Badges (9-language localized)
                    val normalTag = when (state.currentLanguage) {
                        Language.TELUGU -> "సాధారణం: 11 (73%)"
                        Language.HINDI -> "सामान्य: 11 (73%)"
                        Language.KANNADA -> "ಸಾಮಾನ್ಯ: 11 (73%)"
                        Language.MARATHI -> "सामान्य: 11 (73%)"
                        Language.TAMIL -> "இயல்பு: 11 (73%)"
                        Language.ODIA -> "ସାଧାରଣ: 11 (73%)"
                        Language.GUJARATI -> "સામાન્ય: 11 (73%)"
                        Language.PUNJABI -> "ਸਧਾਰਨ: 11 (73%)"
                        Language.ENGLISH -> "Normal: 11 (73%)"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF27AE60)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(normalTag, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFFF39C12)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("MAM: 3 (20%)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFFE74C3C)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SAM: 1 (7%)", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // OFFICIAL POSHAN TRACKER GOVERNMENT EXPORT CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFF16A085),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "పోషణ్ ట్రాకర్ ప్రభుత్వ ఎగుమతి"
                                        Language.HINDI -> "आधिकारिक पोषण ट्रैकर निर्यात"
                                        Language.KANNADA -> "ಅಧಿಕೃತ ಪೋಷಣ್ ಟ್ರ್ಯಾಕರ್ ರಫ್ತು"
                                        Language.MARATHI -> "अधिकृत पोषण ट्रॅकर निर्यात"
                                        Language.TAMIL -> "போஷன் டிராக்கர் அரசு ஏற்றுமதி"
                                        Language.ODIA -> "ସରକାରୀ ପୋଷଣ ଟ୍ରାକର୍ ରପ୍ତାନି"
                                        Language.GUJARATI -> "સત્તાવાર પોષણ ટ્રેકર નિકાસ"
                                        Language.PUNJABI -> "ਅਧਿਕਾਰਤ ਪੋਸ਼ਣ ਟਰੈਕਰ ਨਿਰਯਾਤ"
                                        Language.ENGLISH -> "Official Poshan Tracker Export"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0E6251)
                                )
                                Text(
                                    text = "MoWCD / ICDS",
                                    fontSize = 11.sp,
                                    color = Color(0xFF166534)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (state.currentLanguage) {
                                    Language.TELUGU -> "15/15 సిద్ధం"
                                    Language.HINDI -> "15/15 तैयार"
                                    Language.KANNADA -> "15/15 ಸಿದ್ಧ"
                                    Language.MARATHI -> "15/15 तयार"
                                    Language.TAMIL -> "15/15 தயார்"
                                    Language.ODIA -> "15/15 ପ୍ରସ୍ତୁତ"
                                    Language.GUJARATI -> "15/15 તૈયાર"
                                    Language.PUNJABI -> "15/15 ਤਿਆਰ"
                                    Language.ENGLISH -> "15/15 Ready"
                                },
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = when (state.currentLanguage) {
                            Language.TELUGU -> "WHO పెరుగుదల వర్గీకరణలు, Z-స్కోర్లు మరియు భోజన వివరాలు జాతీయ పోషణ్ ట్రాకర్ అప్‌లోడ్ కోసం CSV రూపంలో సిద్ధంగా ఉన్నాయి."
                            Language.HINDI -> "WHO विकास वर्गीकरण, बायोमेट्रिक Z-स्कोर और भोजन वितरण लॉग राष्ट्रीय पोषण ट्रैकर अपलोड के लिए तैयार हैं।"
                            Language.KANNADA -> "WHO ಬೆಳವಣಿಗೆ ವರ್ಗೀಕರಣ, Z-ಸ್ಕೋರ್ ಮತ್ತು ಆಹಾರ ದಾಖಲೆಗಳು ಪೋಷಣ್ ಟ್ರ್ಯಾಕರ್ ಅಪ್‌ಲೋಡ್‌ಗೆ ಸಿದ್ಧವಾಗಿವೆ."
                            Language.MARATHI -> "WHO वाढीचे वर्गीकरण, Z-स्कोअर व आहार नोंदी पोषण ट्रॅकर अपलोडसाठी CSV रूपात तयार आहेत."
                            Language.TAMIL -> "WHO வளர்ச்சி அளவுகள் மற்றும் உணவுப் பதிவுகள் தேசிய போஷன் டிராக்கர் பதிவேற்றத்திற்குத் தயாராக உள்ளன."
                            Language.ODIA -> "WHO ଅଭିବୃଦ୍ଧି ଓ ଖାଦ୍ୟ ତାଲିକା ପୋଷଣ ଟ୍ରାକର୍ ଅପଲୋଡ୍ ପାଇଁ ପ୍ରସ୍ତୁତ ଅଛି।"
                            Language.GUJARATI -> "WHO વૃદ્ધિ વર્ગીકરણ અને ભોજન નોંધો પોષણ ટ્રેકર અપલોડ માટે તૈયાર છે."
                            Language.PUNJABI -> "WHO ਵਿਕਾਸ ਵਰਗੀਕਰਨ ਅਤੇ ਭੋਜਨ ਰਿਕਾਰਡ ਪੋਸ਼ਣ ਟਰੈਕਰ ਅੱਪਲੋਡ ਲਈ ਤਿਆਰ ਹਨ।"
                            Language.ENGLISH -> "Calibrated WHO growth classifications, biometric Z-scores, and meal distribution logs formatted for seamless upload to the national Poshan Tracker portal."
                        },
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = Color(0xFF1F2937)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setPoshanCsvDialogOpen(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF16A085),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when (state.currentLanguage) {
                                    Language.TELUGU -> "CSV చూడండి"
                                    Language.HINDI -> "CSV देखें"
                                    Language.KANNADA -> "CSV ನೋಡಿ"
                                    Language.MARATHI -> "CSV पहा"
                                    Language.TAMIL -> "CSV பார்"
                                    Language.ODIA -> "CSV ଦେଖନ୍ତୁ"
                                    Language.GUJARATI -> "CSV જુઓ"
                                    Language.PUNJABI -> "CSV ਦੇਖੋ"
                                    Language.ENGLISH -> "View Sample CSV"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.copyPoshanCsvToClipboard(context, com.balamitra.data.model.PoshanTrackerRepository.generateCsvString())
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0E6251)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when (state.currentLanguage) {
                                    Language.TELUGU -> "CSV కాపీ"
                                    Language.HINDI -> "CSV निर्यात"
                                    Language.KANNADA -> "CSV ರಫ್ತು"
                                    Language.MARATHI -> "CSV कॉपी"
                                    Language.TAMIL -> "CSV ஏற்று"
                                    Language.ODIA -> "CSV କପି"
                                    Language.GUJARATI -> "CSV નિકાસ"
                                    Language.PUNJABI -> "CSV ਕਾਪੀ"
                                    Language.ENGLISH -> "Export CSV"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = "Domains",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.focusAreasTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        insights.topFocusDomains.forEach { (domain, count) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = domain.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$count activities",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFE8F8F5))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "💡 ${s.resourceInsightTitle}: ${insights.resourceHighlight}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF0E6251),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Materials Inventory (Home Reality)
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = "Materials",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = s.materialsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.materialsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 11.sp
                    )
                }
            }
        }

        items(state.materials) { material ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = material.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Checkbox(
                        checked = material.isAvailable,
                        onCheckedChange = { isChecked ->
                            viewModel.toggleMaterial(material.id, isChecked)
                        }
                    )
                }
            }
        }

        // Pending-Task & Reminders Dashboard (Poshan Tracker / NHTS / DRE-FRS Inspired)
        item {
            val highRiskPreg = state.pregnantWomen.count { it.isHighRisk }
            val pendingHealthRefs = state.healthChecklists.count { it.referralStatus == "PENDING_PHC" }
            val l = state.currentLanguage
            val remindersTitle = when (l) {
                Language.TELUGU -> "పెండింగ్ పనులు & తల్లి/బిడ్డ రిమైండర్లు"
                Language.HINDI -> "लंबित कार्य और मातृ/शिशु रिमाइंडर"
                Language.KANNADA -> "ಬಾಕಿ ಕೆಲಸಗಳು ಮತ್ತು ತಾಯಿ/ಮಗು ಜ್ಞಾಪನೆಗಳು"
                Language.MARATHI -> "प्रलंबित कामे व माता/बाल स्मरणपत्रे"
                Language.TAMIL -> "நிலுவைப் பணிகள் & தாய்/சேய் நினைவூட்டல்கள்"
                Language.ODIA -> "ବାକି କାମ ଓ ମାତୃ/ଶିଶୁ ସ୍ମାରକ"
                Language.GUJARATI -> "બાકી કાર્યો અને માતા/બાળ રિમાઇન્ડર"
                Language.PUNJABI -> "ਬਾਕੀ ਕੰਮ ਅਤੇ ਮਾਂ/ਬੱਚੇ ਦੀਆਂ ਯਾਦ-ਦਹਾਨੀਆਂ"
                Language.ENGLISH -> "Pending Tasks & Maternal/Child Reminders"
            }
            val highRiskLine = when (l) {
                Language.TELUGU -> "• అధిక ప్రమాద గర్భిణీ తనిఖీలు బాకీ: $highRiskPreg"
                Language.HINDI -> "• उच्च जोखिम मातृ जांच बाकी: $highRiskPreg"
                Language.KANNADA -> "• ಹೆಚ್ಚು ಅಪಾಯದ ಗರ್ಭಿಣಿ ತಪಾಸಣೆ ಬಾಕಿ: $highRiskPreg"
                Language.MARATHI -> "• अतिजोखीम माता तपासण्या बाकी: $highRiskPreg"
                Language.TAMIL -> "• அதிக ஆபத்து தாய் பரிசோதனை நிலுவை: $highRiskPreg"
                Language.ODIA -> "• ଉଚ୍ଚ ବିପଦ ମାତୃ ଯାଞ୍ଚ ବାକି: $highRiskPreg"
                Language.GUJARATI -> "• ઉચ્ચ જોખમ માતા તપાસ બાકી: $highRiskPreg"
                Language.PUNJABI -> "• ਉੱਚ ਜੋਖਮ ਮਾਂ ਜਾਂਚਾਂ ਬਾਕੀ: $highRiskPreg"
                Language.ENGLISH -> "• High-Risk Maternal Checkups Due: $highRiskPreg"
            }
            val refLine = when (l) {
                Language.TELUGU -> "• పెండింగ్ PHC/RBSK ఆరోగ్య రిఫరల్స్: $pendingHealthRefs"
                Language.HINDI -> "• लंबित PHC/RBSK स्वास्थ्य रेफरल: $pendingHealthRefs"
                Language.KANNADA -> "• ಬಾಕಿ PHC/RBSK ಆರೋಗ್ಯ ರೆಫರಲ್: $pendingHealthRefs"
                Language.MARATHI -> "• प्रलंबित PHC/RBSK आरोग्य संदर्भ: $pendingHealthRefs"
                Language.TAMIL -> "• நிலுவை PHC/RBSK பரிந்துரைகள்: $pendingHealthRefs"
                Language.ODIA -> "• ବାକି PHC/RBSK ସ୍ୱାସ୍ଥ୍ୟ ରେଫରାଲ୍: $pendingHealthRefs"
                Language.GUJARATI -> "• બાકી PHC/RBSK આરોગ્ય રેફરલ: $pendingHealthRefs"
                Language.PUNJABI -> "• ਬਾਕੀ PHC/RBSK ਸਿਹਤ ਰੈਫਰਲ: $pendingHealthRefs"
                Language.ENGLISH -> "• Pending Health Screening Referrals (PHC/RBSK): $pendingHealthRefs"
            }
            val pncLine = when (l) {
                Language.TELUGU -> "• ప్రసవానంతర (PNC) ఫాలో-అప్‌లు: ${state.postnatalWomen.size}"
                Language.HINDI -> "• प्रसवोत्तर (PNC) फॉलो-अप सक्रिय: ${state.postnatalWomen.size}"
                Language.KANNADA -> "• ಬಾಣಂತಿ (PNC) ಫಾಲೋ-ಅಪ್‌ಗಳು: ${state.postnatalWomen.size}"
                Language.MARATHI -> "• प्रसूतीपश्चात (PNC) भेटी सक्रिय: ${state.postnatalWomen.size}"
                Language.TAMIL -> "• பிரசவத்திற்குப் பிந்தைய (PNC) வருகைகள்: ${state.postnatalWomen.size}"
                Language.ODIA -> "• ପ୍ରସବ ପରବର୍ତ୍ତୀ (PNC) ଫଲୋ-ଅପ୍: ${state.postnatalWomen.size}"
                Language.GUJARATI -> "• પ્રસૂતિ પછીના (PNC) ફોલો-અપ: ${state.postnatalWomen.size}"
                Language.PUNJABI -> "• ਜਣੇਪੇ ਤੋਂ ਬਾਅਦ (PNC) ਫਾਲੋ-ਅੱਪ: ${state.postnatalWomen.size}"
                Language.ENGLISH -> "• Postnatal Follow-Up Visits Active: ${state.postnatalWomen.size}"
            }
            val growthReadyLine = when (l) {
                Language.TELUGU -> "• పెరుగుదల & నెలవారీ రిపోర్ట్ ఎగుమతి సిద్ధం"
                Language.HINDI -> "• विकास निगरानी व मासिक रिपोर्ट निर्यात तैयार"
                Language.KANNADA -> "• ಬೆಳವಣಿಗೆ ಮತ್ತು ಮಾಸಿಕ ವರದಿ ರಫ್ತು ಸಿದ್ಧ"
                Language.MARATHI -> "• वाढ निरीक्षण व मासिक अहवाल निर्यात तयार"
                Language.TAMIL -> "• வளர்ச்சி & மாதாந்திர அறிக்கை ஏற்றுமதி தயார்"
                Language.ODIA -> "• ଅଭିବୃଦ୍ଧି ଓ ମାସିକ ରିପୋର୍ଟ ପ୍ରସ୍ତୁତ"
                Language.GUJARATI -> "• વૃદ્ધિ દેખરેખ અને માસિક રિપોર્ટ તૈયાર"
                Language.PUNJABI -> "• ਵਿਕਾਸ ਨਿਗਰਾਨੀ ਤੇ ਮਹੀਨਾਵਾਰ ਰਿਪੋਰਟ ਤਿਆਰ"
                Language.ENGLISH -> "• Growth Monitoring & Monthly Report Export Ready"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9E7)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(remindersTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF9A7D0A))
                    Text(highRiskLine, fontSize = 12.sp)
                    Text(refLine, fontSize = 12.sp)
                    Text(pncLine, fontSize = 12.sp)
                    Text(growthReadyLine, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val csv = viewModel.generateMonthlyReportCsv()
                                viewModel.copyPoshanCsvToClipboard(context, csv)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = com.balamitra.ui.theme.BrandYellowPrimary, contentColor = com.balamitra.ui.theme.DeepBlack),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                when (l) {
                                    Language.TELUGU -> "నెలవారీ CSV"
                                    Language.HINDI -> "मासिक CSV"
                                    Language.KANNADA -> "ಮಾಸಿಕ CSV"
                                    Language.MARATHI -> "मासिक CSV"
                                    Language.TAMIL -> "மாதாந்திர CSV"
                                    Language.ODIA -> "ମାସିକ CSV"
                                    Language.GUJARATI -> "માસિક CSV"
                                    Language.PUNJABI -> "ਮਹੀਨਾਵਾਰ CSV"
                                    Language.ENGLISH -> "Monthly Report CSV"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, viewModel.generateDailyWorkSummaryText())
                                }
                                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Daily Summary"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                when (l) {
                                    Language.TELUGU -> "సారాంశం షేర్"
                                    Language.HINDI -> "सारांश भेजें"
                                    Language.KANNADA -> "ಸಾರಾಂಶ ಹಂಚಿ"
                                    Language.MARATHI -> "सारांश पाठवा"
                                    Language.TAMIL -> "சுருக்கம் பகிர்"
                                    Language.ODIA -> "ସାରାଂଶ ପଠାନ୍ତୁ"
                                    Language.GUJARATI -> "સારાંશ મોકલો"
                                    Language.PUNJABI -> "ਸਾਰ ਭੇਜੋ"
                                    Language.ENGLISH -> "Share Summary"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.openHealthGallery(null) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(com.balamitra.core.localization.HealthGalleryStrings.galleryTitle(state.currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                    }
                }
            }
        }

        // Offline-First Sync Queue & Conflict-Safe Synchronization
        item {
            val l = state.currentLanguage
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FB)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = com.balamitra.core.localization.ExtendedStrings.syncStatusLabel(
                            state.pendingSyncCount,
                            state.isNetworkConnected,
                            l
                        ),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color(0xFF1B4F72)
                    )
                    Text(
                        when (l) {
                            Language.TELUGU -> "రికార్డులు ముందుగా Room SQLite లో ఆఫ్‌లైన్‌లో సేవ్ అవుతాయి; ఇంటర్నెట్ రాగానే డెల్టా సింక్ అవుతాయి."
                            Language.HINDI -> "रिकॉर्ड पहले Room SQLite में ऑफलाइन सहेजे जाते हैं और इंटरनेट मिलने पर सुरक्षित सिंक होते हैं।"
                            Language.KANNADA -> "ದಾಖಲೆಗಳು ಮೊದಲು Room SQLite ನಲ್ಲಿ ಆಫ್‌ಲೈನ್ ಆಗಿ ಉಳಿಯುತ್ತವೆ; ನೆಟ್‌ವರ್ಕ್ ಬಂದಾಗ ಸಿಂಕ್ ಆಗುತ್ತವೆ."
                            Language.MARATHI -> "नोंदी आधी Room SQLite मध्ये ऑफलाइन जतन होतात आणि इंटरनेट आल्यावर सुरक्षित सिंक होतात."
                            Language.TAMIL -> "பதிவுகள் முதலில் Room SQLite இல் ஆஃப்லைனில் சேமிக்கப்பட்டு இணையம் வந்ததும் ஒத்திசைக்கப்படும்."
                            Language.ODIA -> "ରେକର୍ଡ ପ୍ରଥମେ Room SQLite ରେ ଅଫଲାଇନ୍ ସଞ୍ଚୟ ହୁଏ ଏବଂ ଇଣ୍ଟରନେଟ୍ ଆସିଲେ ସିଙ୍କ୍ ହୁଏ।"
                            Language.GUJARATI -> "નોંધો પહેલા Room SQLite માં ઓફલાઇન સાચવાય છે અને ઇન્ટરનેટ મળતા સુરક્ષિત સિંક થાય છે."
                            Language.PUNJABI -> "ਰਿਕਾਰਡ ਪਹਿਲਾਂ Room SQLite ਵਿੱਚ ਔਫਲਾਈਨ ਸੇਵ ਹੁੰਦੇ ਹਨ ਅਤੇ ਇੰਟਰਨੈੱਟ ਆਉਣ 'ਤੇ ਸਿੰਕ ਹੁੰਦੇ ਹਨ।"
                            Language.ENGLISH -> "Records are saved to Room SQLite offline first and queued for conflict-safe synchronization when internet returns."
                        },
                        fontSize = 11.sp,
                        color = Color(0xFF2C3E50)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.toggleNetworkConnectivityAndSync(!state.isNetworkConnected) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4F72), contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                if (state.isNetworkConnected) {
                                    when (l) {
                                        Language.TELUGU -> "ఆఫ్‌లైన్ మోడ్"
                                        Language.HINDI -> "ऑफलाइन जाएं"
                                        Language.KANNADA -> "ಆಫ್‌ಲೈನ್ ಮೋಡ್"
                                        Language.MARATHI -> "ऑफलाइन व्हा"
                                        Language.TAMIL -> "ஆஃப்லைன் செல்"
                                        Language.ODIA -> "ଅଫଲାଇନ୍ ଯାଆନ୍ତୁ"
                                        Language.GUJARATI -> "ઓફલાઇન જાઓ"
                                        Language.PUNJABI -> "ਔਫਲਾਈਨ ਜਾਓ"
                                        Language.ENGLISH -> "Go Offline"
                                    }
                                } else {
                                    when (l) {
                                        Language.TELUGU -> "ఆన్‌లైన్ & ఆటో-సింక్"
                                        Language.HINDI -> "ऑनलाइन व ऑटो-सिंक"
                                        Language.KANNADA -> "ಮರುಸಂಪರ್ಕ ಮತ್ತು ಸಿಂಕ್"
                                        Language.MARATHI -> "पुन्हा जोडा व सिंक"
                                        Language.TAMIL -> "இணைத்து ஒத்திசை"
                                        Language.ODIA -> "ଅନଲାଇନ୍ ଓ ଅଟୋ-ସିଙ୍କ୍"
                                        Language.GUJARATI -> "ઓનલાઇન અને ઓટો-સિંક"
                                        Language.PUNJABI -> "ਔਨਲਾਈਨ ਤੇ ਆਟੋ-ਸਿੰਕ"
                                        Language.ENGLISH -> "Reconnect & Auto-Sync"
                                    }
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.triggerOfflineSync() },
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text(
                                when (l) {
                                    Language.TELUGU -> "ఇప్పుడు సింక్"
                                    Language.HINDI -> "अभी सिंक करें"
                                    Language.KANNADA -> "ಈಗ ಸಿಂಕ್"
                                    Language.MARATHI -> "आता सिंक"
                                    Language.TAMIL -> "இப்போது ஒத்திசை"
                                    Language.ODIA -> "ଏବେ ସିଙ୍କ୍"
                                    Language.GUJARATI -> "હવે સિંક કરો"
                                    Language.PUNJABI -> "ਹੁਣੇ ਸਿੰਕ"
                                    Language.ENGLISH -> "Sync Now"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 9.sp,
                color = Color(0xFF7F8C8D)
            )
        }
    }
}
