package com.balamitra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PregnantWoman
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.localization.MaternalStrings
import com.balamitra.core.model.Language
import com.balamitra.data.local.PostnatalWomanEntity
import com.balamitra.data.local.PregnantWomanEntity
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MaternalScreen(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    modifier: Modifier = Modifier
) {
    val lang = state.currentLanguage
    var subTab by remember { mutableIntStateOf(0) } // 0: Pregnant, 1: Postnatal
    var showAddPregnantDialog by remember { mutableStateOf(false) }
    var showAddPostnatalDialog by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH) }

    if (state.selectedPregnantWoman != null) {
        PregnantDetailView(
            woman = state.selectedPregnantWoman,
            lang = lang,
            dateFormat = dateFormat,
            viewModel = viewModel,
            onBack = { viewModel.selectPregnantWoman(null) },
            modifier = modifier
        )
        return
    }

    if (state.selectedPostnatalWoman != null) {
        PostnatalDetailView(
            woman = state.selectedPostnatalWoman,
            lang = lang,
            dateFormat = dateFormat,
            viewModel = viewModel,
            onBack = { viewModel.selectPostnatalWoman(null) },
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab, containerColor = Color.White) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text(MaternalStrings.pregnantTab(state.pregnantWomen.size, lang), fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text(MaternalStrings.postnatalTab(state.postnatalWomen.size, lang), fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ExtendedStrings.navMaternal(lang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = {
                            if (subTab == 0) showAddPregnantDialog = true else showAddPostnatalDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (subTab == 0) MaternalStrings.registerAnc(lang) else MaternalStrings.registerPnc(lang), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (subTab == 0) {
                items(state.pregnantWomen) { woman ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (woman.isHighRisk) 1.5.dp else 1.dp,
                                color = if (woman.isHighRisk) Color(0xFFE74C3C) else Color(0xFFE8E5DF),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { viewModel.selectPregnantWoman(woman) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (woman.isHighRisk) Color(0xFFFDEDEC) else Color(0xFFFEF9E7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.PregnantWoman,
                                    contentDescription = null,
                                    tint = if (woman.isHighRisk) Color(0xFFC0392B) else Color(0xFFB7950B)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(woman.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        MaternalStrings.trimester(woman.trimester, lang),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B4F72),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFEBF5FB))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                    if (woman.isHighRisk) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            MaternalStrings.highRiskBadge(lang),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFC0392B))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "${MaternalStrings.husbandLabel(lang)}: ${woman.husbandName} • ${MaternalStrings.familyLabel(lang)}: ${woman.familyId}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF566573)
                                )
                                Text(
                                    "${MaternalStrings.eddShort(lang)}: ${dateFormat.format(Date(woman.expectedDeliveryDateMs))} • Hb: ${woman.hemoglobinGdL} g/dL • BP: ${woman.bpSystolic}/${woman.bpDiastolic}",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.postnatalWomen) { woman ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE8E5DF), RoundedCornerShape(14.dp))
                            .clickable { viewModel.selectPostnatalWoman(woman) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${woman.name} + ${MaternalStrings.newbornLabel(lang)} (${woman.newbornName})", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                Text(
                                    "PNC ${woman.pncVisitsCompleted}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E8449),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${MaternalStrings.deliveredLabel(lang)}: ${dateFormat.format(Date(woman.deliveryDateMs))} (${MaternalStrings.localizeClinicalValue(woman.deliveryType, lang)}) • ${MaternalStrings.familyLabel(lang)}: ${woman.familyId}",
                                fontSize = 11.sp,
                                color = Color(0xFF566573)
                            )
                            Text(
                                "${MaternalStrings.newbornWtLabel(lang)}: ${woman.newbornWeightKg} kg • ${MaternalStrings.localizeClinicalValue(woman.breastfeedingStatus, lang)}",
                                fontSize = 11.sp,
                                color = Color(0xFF1B4F72),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddPregnantDialog) {
        AddPregnantWomanDialog(
            lang = lang,
            onDismiss = { showAddPregnantDialog = false },
            onSave = { woman ->
                viewModel.savePregnantWoman(woman)
                showAddPregnantDialog = false
            }
        )
    }

    if (showAddPostnatalDialog) {
        AddPostnatalWomanDialog(
            lang = lang,
            onDismiss = { showAddPostnatalDialog = false },
            onSave = { woman ->
                viewModel.savePostnatalWoman(woman)
                showAddPostnatalDialog = false
            }
        )
    }
}

@Composable
private fun PregnantDetailView(
    woman: PregnantWomanEntity,
    lang: Language,
    dateFormat: SimpleDateFormat,
    viewModel: BalamitraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hbText by remember(woman.id) { mutableStateOf(woman.hemoglobinGdL.toString()) }
    var weightText by remember(woman.id) { mutableStateOf(woman.weightKg.toString()) }
    var bpSysText by remember(woman.id) { mutableStateOf(woman.bpSystolic.toString()) }
    var bpDiaText by remember(woman.id) { mutableStateOf(woman.bpDiastolic.toString()) }
    var nutritionNote by remember(woman.id) { mutableStateOf(woman.nutritionNotes) }
    var referralStatus by remember(woman.id) { mutableStateOf(woman.referralStatus) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("${woman.name} (${woman.ageYears} ${MaternalStrings.yrsLabel(lang)})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${MaternalStrings.trimester(woman.trimester, lang)} • ${MaternalStrings.familyLabel(lang)}: ${woman.familyId}", fontSize = 12.sp, color = Color(0xFF566573))
            }
        }

        if (woman.isHighRisk) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDEDEC)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE74C3C), RoundedCornerShape(12.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFC0392B))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(MaternalStrings.highRiskFollowUpTitle(lang), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFC0392B))
                        Text(MaternalStrings.localizeClinicalValue(woman.highRiskReason, lang), fontSize = 11.5.sp, color = Color(0xFF78281F))
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(MaternalStrings.regHistoryTitle(lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${MaternalStrings.husbandLabel(lang)}: ${woman.husbandName} • ${MaternalStrings.phoneLabel(lang)}: ${woman.phone}", fontSize = 12.sp)
                Text("${MaternalStrings.expectedDeliveryFull(lang)}: ${dateFormat.format(Date(woman.expectedDeliveryDateMs))}", fontSize = 12.sp, color = Color(0xFF1E8449), fontWeight = FontWeight.SemiBold)
                Text("${MaternalStrings.prevPregnancies(lang)}: ${woman.previousPregnancies} (${MaternalStrings.localizeClinicalValue(woman.previousComplications, lang)})", fontSize = 12.sp)
                Text("${MaternalStrings.ancVisitsLabel(lang)}: ${woman.ancVisitsCompleted} • ${MaternalStrings.ifaTabletsLabel(lang)}: ${woman.ifaTabletsCount}", fontSize = 12.sp)
                Text("${MaternalStrings.immunizationLabel(lang)}: ${MaternalStrings.localizeClinicalValue(woman.ttImmunizationStatus, lang)}", fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF1B4F72))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${MaternalStrings.nextCheckupLabel(lang)}: ${dateFormat.format(Date(woman.nextAppointmentMs))}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                }
                OutlinedButton(onClick = { viewModel.openFamilyProfile(woman.familyId) }) {
                    Icon(Icons.Default.FamilyRestroom, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(MaternalStrings.viewLinkedFamilyFull(woman.familyId, lang), fontSize = 11.5.sp)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(MaternalStrings.recordAncTitle(lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text(MaternalStrings.weightKgLabel(lang)) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hbText, onValueChange = { hbText = it }, label = { Text("Hb (g/dL)") }, modifier = Modifier.weight(1f))
                }
                val bpSysLabel = when (lang) {
                    Language.TELUGU -> "పై BP (Sys)"
                    Language.HINDI -> "ऊपरी बीपी (Sys)"
                    Language.KANNADA -> "ಮೇಲಿನ ಬಿಪಿ (Sys)"
                    Language.MARATHI -> "वरचा बीपी (Sys)"
                    Language.TAMIL -> "மேல் அழுத்தம் (BP)"
                    Language.ODIA -> "ଉପର ବିପି (Sys)"
                    Language.GUJARATI -> "ઉપરનું બીપી (Sys)"
                    Language.PUNJABI -> "ਉੱਪਰਲਾ ਬੀਪੀ (Sys)"
                    Language.ENGLISH -> "BP Sys"
                }
                val bpDiaLabel = when (lang) {
                    Language.TELUGU -> "కింది BP (Dia)"
                    Language.HINDI -> "निचला बीपी (Dia)"
                    Language.KANNADA -> "ಕೆಳಗಿನ ಬಿಪಿ (Dia)"
                    Language.MARATHI -> "खालचा बीपी (Dia)"
                    Language.TAMIL -> "கீழ் அழுத்தம் (BP)"
                    Language.ODIA -> "ତଳ ବିପି (Dia)"
                    Language.GUJARATI -> "નીચેનું બીપી (Dia)"
                    Language.PUNJABI -> "ਹੇਠਲਾ ਬੀਪੀ (Dia)"
                    Language.ENGLISH -> "BP Dia"
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bpSysText, onValueChange = { bpSysText = it }, label = { Text(bpSysLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bpDiaText, onValueChange = { bpDiaText = it }, label = { Text(bpDiaLabel) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = nutritionNote, onValueChange = { nutritionNote = it }, label = { Text(MaternalStrings.nutritionNotesLabel(lang)) }, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = referralStatus == "REFERRED_PHC",
                        onCheckedChange = { checked -> referralStatus = if (checked) "REFERRED_PHC" else "NONE" }
                    )
                    Text(MaternalStrings.referPhcCheck(lang), fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        val hb = hbText.toDoubleOrNull() ?: woman.hemoglobinGdL
                        val sys = bpSysText.toIntOrNull() ?: woman.bpSystolic
                        val dia = bpDiaText.toIntOrNull() ?: woman.bpDiastolic
                        val highRisk = hb < 9.5 || sys >= 140 || dia >= 90 || referralStatus == "REFERRED_PHC"
                        val updated = woman.copy(
                            weightKg = weightText.toDoubleOrNull() ?: woman.weightKg,
                            hemoglobinGdL = hb,
                            bpSystolic = sys,
                            bpDiastolic = dia,
                            nutritionNotes = nutritionNote,
                            ancVisitsCompleted = woman.ancVisitsCompleted + 1,
                            isHighRisk = highRisk,
                            highRiskReason = if (highRisk) "Hb: $hb g/dL, BP: $sys/$dia" else "",
                            referralStatus = referralStatus,
                            nextAppointmentMs = System.currentTimeMillis() + (14L * 86_400_000L)
                        )
                        viewModel.savePregnantWoman(updated)
                        viewModel.selectPregnantWoman(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(MaternalStrings.saveAncBtn(lang), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PostnatalDetailView(
    woman: PostnatalWomanEntity,
    lang: Language,
    dateFormat: SimpleDateFormat,
    viewModel: BalamitraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var breastfeeding by remember(woman.id) { mutableStateOf(woman.breastfeedingStatus) }
    var nutritionNotes by remember(woman.id) { mutableStateOf(woman.nutritionNotes) }
    var maternalNotes by remember(woman.id) { mutableStateOf(woman.maternalHealthNotes) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("${woman.name} • ${MaternalStrings.postnatalCareTitle(lang)}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${MaternalStrings.newbornLabel(lang)}: ${woman.newbornName} (${woman.newbornGender}, ${woman.newbornWeightKg} kg)", fontSize = 12.sp, color = Color(0xFF1E8449))
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(MaternalStrings.deliverySummaryTitle(lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${MaternalStrings.deliveryDateLabel(lang)}: ${dateFormat.format(Date(woman.deliveryDateMs))} • ${MaternalStrings.localizeClinicalValue(woman.deliveryType, lang)}", fontSize = 12.sp)
                Text("${MaternalStrings.pncVisitsLabel(lang)}: ${woman.pncVisitsCompleted} • ${MaternalStrings.supplementsLabel(lang)}: ${MaternalStrings.localizeClinicalValue(woman.supplementationStatus, lang)}", fontSize = 12.sp)
                Text("${MaternalStrings.nextFollowUpLabel(lang)}: ${dateFormat.format(Date(woman.nextFollowUpMs))}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                Text("${MaternalStrings.referralHistoryLabel(lang)}: ${MaternalStrings.localizeClinicalValue(woman.referralHistory, lang)}", fontSize = 12.sp)
                OutlinedButton(onClick = { viewModel.openFamilyProfile(woman.familyId) }) {
                    Icon(Icons.Default.FamilyRestroom, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(MaternalStrings.viewLinkedFamilyShort(woman.familyId, lang), fontSize = 11.5.sp)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(MaternalStrings.updatePncTitle(lang), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(value = maternalNotes, onValueChange = { maternalNotes = it }, label = { Text(MaternalStrings.maternalObsLabel(lang)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = breastfeeding, onValueChange = { breastfeeding = it }, label = { Text(MaternalStrings.breastfeedingObsLabel(lang)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nutritionNotes, onValueChange = { nutritionNotes = it }, label = { Text(MaternalStrings.maternalNutritionLabel(lang)) }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val updated = woman.copy(
                            maternalHealthNotes = maternalNotes,
                            breastfeedingStatus = breastfeeding,
                            nutritionNotes = nutritionNotes,
                            pncVisitsCompleted = woman.pncVisitsCompleted + 1,
                            nextFollowUpMs = System.currentTimeMillis() + (7L * 86_400_000L)
                        )
                        viewModel.savePostnatalWoman(updated)
                        viewModel.selectPostnatalWoman(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(MaternalStrings.savePncBtn(lang), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AddPregnantWomanDialog(
    lang: Language,
    onDismiss: () -> Unit,
    onSave: (PregnantWomanEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("25") }
    var husband by remember { mutableStateOf("") }
    var trimesterText by remember { mutableStateOf("2") }
    var hbText by remember { mutableStateOf("10.8") }
    var ward by remember { mutableStateOf("Bachupally Ward-1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(MaternalStrings.regPregDialogTitle(lang), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(MaternalStrings.womanNameLabel(lang)) })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text(MaternalStrings.ageLabel(lang)) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = trimesterText, onValueChange = { trimesterText = it }, label = { Text(MaternalStrings.trimesterInputLabel(lang)) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = husband, onValueChange = { husband = it }, label = { Text(MaternalStrings.husbandInputLabel(lang)) })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = hbText, onValueChange = { hbText = it }, label = { Text("Hb (g/dL)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text(MaternalStrings.wardLabel(lang)) }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        val tri = (trimesterText.toIntOrNull() ?: 2).coerceIn(1, 3)
                        val hb = hbText.toDoubleOrNull() ?: 10.8
                        val suffix = (100..999).random()
                        onSave(
                            PregnantWomanEntity(
                                id = "preg_${name.lowercase().filter { it.isLetter() }}_$suffix",
                                familyId = "FAM-BCH-$suffix",
                                name = name.trim(),
                                ageYears = ageText.toIntOrNull() ?: 25,
                                husbandName = husband.ifBlank { "Sri Guardian" },
                                phone = "9848000$suffix",
                                villageWard = ward,
                                registrationDateMs = now,
                                lmpDateMs = now - (tri * 80L * 86_400_000L),
                                expectedDeliveryDateMs = now + ((4 - tri) * 85L * 86_400_000L),
                                trimester = tri,
                                previousPregnancies = 0,
                                previousComplications = "None",
                                weightKg = 52.0,
                                hemoglobinGdL = hb,
                                bpSystolic = 118,
                                bpDiastolic = 76,
                                nutritionNotes = "Enrolled for ANC nutrition & IFA",
                                ancVisitsCompleted = 1,
                                ifaTabletsCount = 30,
                                ttImmunizationStatus = "TT-1 Given",
                                nextAppointmentMs = now + (14L * 86_400_000L),
                                isHighRisk = hb < 9.5,
                                highRiskReason = if (hb < 9.5) "Low Hemoglobin ($hb g/dL)" else ""
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) { Text(MaternalStrings.registerBtn(lang), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(MaternalStrings.cancelBtn(lang)) } }
    )
}

@Composable
private fun AddPostnatalWomanDialog(
    lang: Language,
    onDismiss: () -> Unit,
    onSave: (PostnatalWomanEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var newbornName by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("2.8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(MaternalStrings.regPostDialogTitle(lang), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(MaternalStrings.motherNameLabel(lang)) })
                OutlinedTextField(value = newbornName, onValueChange = { newbornName = it }, label = { Text(MaternalStrings.newbornNameInputLabel(lang)) })
                OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text(MaternalStrings.newbornBirthWtLabel(lang)) })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        val suffix = (100..999).random()
                        onSave(
                            PostnatalWomanEntity(
                                id = "pnc_${name.lowercase().filter { it.isLetter() }}_$suffix",
                                familyId = "FAM-BCH-$suffix",
                                name = name.trim(),
                                husbandName = "Sri Guardian",
                                phone = "9848000$suffix",
                                villageWard = "Bachupally Ward-1",
                                deliveryDateMs = now - (10L * 86_400_000L),
                                deliveryType = "Normal Institutional",
                                maternalHealthNotes = "Stable postnatal recovery",
                                newbornName = newbornName.ifBlank { "Baby" },
                                newbornGender = "F",
                                newbornWeightKg = weightText.toDoubleOrNull() ?: 2.8,
                                breastfeedingStatus = "Exclusive Breastfeeding initiated",
                                nutritionNotes = "PNC THR & Calcium active",
                                pncVisitsCompleted = 1,
                                supplementationStatus = "IFA & Calcium active",
                                nextFollowUpMs = now + (7L * 86_400_000L)
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) { Text(MaternalStrings.registerBtn(lang), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(MaternalStrings.cancelBtn(lang)) } }
    )
}
