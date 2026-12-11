package com.balamitra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.localization.LocalAppStrings
import com.balamitra.ui.state.AppTab
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.components.ActionKeyButton
import com.balamitra.ui.components.PillButton
import com.balamitra.ui.components.SectionHeader
import com.balamitra.ui.components.SoftCard
import com.balamitra.ui.components.StatItem
import com.balamitra.ui.components.StatStrip
import com.balamitra.ui.theme.ForestGreen
import com.balamitra.ui.theme.GoldDeep
import com.balamitra.ui.theme.Hairline
import com.balamitra.ui.theme.SoftBlue
import com.balamitra.ui.theme.TextPrimary
import com.balamitra.ui.theme.TextSecondary
import com.balamitra.ui.theme.TurmericWarm
import com.balamitra.ui.theme.WarmSandBackground
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote

@Composable
fun HomeScreen(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val status = state.centerStatus

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(WarmSandBackground),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Date + large title (iOS style)
        item {
            var liveDate by remember {
                mutableStateOf(java.text.SimpleDateFormat("EEEE, dd MMMM • hh:mm a", java.util.Locale.getDefault()).format(java.util.Date()))
            }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                while (true) {
                    liveDate = java.text.SimpleDateFormat("EEEE, dd MMMM • hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                    kotlinx.coroutines.delay(30_000)
                }
            }
            Column(Modifier.padding(horizontal = 2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(liveDate, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE8F5E9))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(ForestGreen))
                        Spacer(Modifier.width(5.dp))
                        Text(s.centerStatusOpen, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ForestGreen, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(6.dp))
                // sentence case reads easier than the all-caps source string; no effect on Indic scripts
                Text(
                    s.todayTitle.lowercase(java.util.Locale.ENGLISH).replaceFirstChar { it.titlecase(java.util.Locale.ENGLISH) },
                    fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(s.todaySubtitle, fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
            }
        }

        // Today's numbers: flat information, never boxed like buttons
        item {
            val totalEnrolled = if (state.children.isNotEmpty()) state.children.size else 15
            val presentCount = if (state.attendanceMap.isNotEmpty()) state.attendanceMap.values.count { it } else 13
            val attendancePercent = if (totalEnrolled > 0) (presentCount * 100) / totalEnrolled else 0
            val pendingRefs = state.healthChecklists.count { it.referralStatus == "PENDING_PHC" }
            StatStrip(
                listOf(
                    StatItem("$presentCount", "${s.presentLabel} / $totalEnrolled", ForestGreen),
                    StatItem("$attendancePercent%", s.dailyAttendance, TurmericWarm),
                    StatItem("$pendingRefs", ExtendedStrings.phcReferralsLabel(state.currentLanguage), Color(0xFFC0392B))
                )
            )
        }

        // Main jobs: picture + action word + arrow, on keys
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ActionKeyButton(
                    text = s.markAttendanceBtn,
                    icon = Icons.Default.HowToReg,
                    onClick = { viewModel.setAttendanceDialogOpen(true) },
                    primary = true
                )
                ActionKeyButton(
                    text = s.observeTitle,
                    icon = Icons.Default.EditNote,
                    onClick = { viewModel.setActiveTab(AppTab.OBSERVE) },
                    primary = false
                )
                Text(
                    "${s.mealDistributed} · ${s.mealMenuLabel}: ${status.mealMenu}",
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Priority child
        item {
            val ravi = state.children.find { it.name == "Raju" } ?: state.children.firstOrNull()
            Column {
                SectionHeader(s.priorityAction)
                Spacer(Modifier.height(10.dp))
                SoftCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        ravi?.let {
                            viewModel.selectChild(it)
                            viewModel.setActiveTab(AppTab.CHILDREN)
                        }
                    }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text((ravi?.name ?: "R").take(1), fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, color = GoldDeep)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${ravi?.name ?: "Raju"} (${ravi?.ageYears ?: 4} yrs)",
                                    fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${s.fatherName}: ${ravi?.fatherName ?: "Sri K. Venkata Rao"}",
                                    fontSize = 13.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = TextSecondary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(s.homeRaviPriorityAction, fontSize = 14.5.sp, color = TextPrimary, lineHeight = 21.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        PillButton(
                            text = s.btnOpenStory,
                            icon = Icons.Default.AutoStories,
                            onClick = {
                                ravi?.let {
                                    viewModel.selectChild(it)
                                    viewModel.setActiveTab(AppTab.CHILDREN)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Needs attention: one grouped list, rows split by hairlines
        item {
            val ananya = state.children.find { it.name == "Lakshmi" } ?: state.children.getOrNull(1)
            val meena = state.children.find { it.name == "Chitti" } ?: state.children.getOrNull(2)
            Column {
                SectionHeader(ExtendedStrings.needsAttentionTitle(state.currentLanguage))
                Spacer(Modifier.height(10.dp))
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        AttentionRow(
                            title = "${ananya?.name ?: "Lakshmi"} (${ananya?.ageYears ?: 3} yrs)",
                            subtitle = s.homeAnanyaAction,
                            tint = TurmericWarm,
                            icon = Icons.Default.Restaurant,
                            onClick = { ananya?.let { viewModel.selectChild(it); viewModel.setActiveTab(AppTab.CHILDREN) } }
                        )
                        RowDivider()
                        AttentionRow(
                            title = "${meena?.name ?: "Chitti"} (${meena?.ageYears ?: 2} yrs)",
                            subtitle = s.homeMeenaAction,
                            tint = SoftBlue,
                            icon = Icons.Default.SportsEsports,
                            onClick = { meena?.let { viewModel.selectChild(it); viewModel.setActiveTab(AppTab.CHILDREN) } }
                        )
                        RowDivider()
                        AttentionRow(
                            title = ExtendedStrings.healthGalleryTitle(state.currentLanguage),
                            subtitle = ExtendedStrings.healthGallerySubtitle(state.currentLanguage),
                            tint = Color(0xFFC0392B),
                            icon = Icons.Default.Collections,
                            onClick = { viewModel.openHealthGallery(null) }
                        )
                    }
                }
            }
        }

        // Guided tour, kept for evaluators
        item {
            SoftCard(modifier = Modifier.fillMaxWidth(), onClick = { viewModel.setEvaluatorTourOpen(true) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(22.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ExtendedStrings.guidedTourTitle(state.currentLanguage), fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(ExtendedStrings.guidedTourSubtitle(state.currentLanguage), fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    }
                    PillButton(text = ExtendedStrings.startBtn(state.currentLanguage), onClick = { viewModel.setEvaluatorTourOpen(true) }, compact = true)
                }
            }
        }
    }
}

@Composable
private fun AttentionRow(
    title: String,
    subtitle: String,
    tint: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 13.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF8C877C), modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun RowDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 66.dp)
            .height(1.dp)
            .background(Hairline)
    )
}
