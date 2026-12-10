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
                text = { Text("Pregnant (ANC • ${state.pregnantWomen.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Postnatal (PNC • ${state.postnatalWomen.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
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
                        Text(if (subTab == 0) "Register ANC" else "Register PNC", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                        "Trimester ${woman.trimester}",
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
                                            "HIGH RISK",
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
                                    "Husband: ${woman.husbandName} • Family: ${woman.familyId}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF566573)
                                )
                                Text(
                                    "EDD: ${dateFormat.format(Date(woman.expectedDeliveryDateMs))} • Hb: ${woman.hemoglobinGdL} g/dL • BP: ${woman.bpSystolic}/${woman.bpDiastolic}",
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
                                Text("${woman.name} + Newborn (${woman.newbornName})", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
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
                                "Delivered: ${dateFormat.format(Date(woman.deliveryDateMs))} (${woman.deliveryType}) • Family: ${woman.familyId}",
                                fontSize = 11.sp,
                                color = Color(0xFF566573)
                            )
                            Text(
                                "Newborn Wt: ${woman.newbornWeightKg} kg • ${woman.breastfeedingStatus}",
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
            onDismiss = { showAddPregnantDialog = false },
            onSave = { woman ->
                viewModel.savePregnantWoman(woman)
                showAddPregnantDialog = false
            }
        )
    }

    if (showAddPostnatalDialog) {
        AddPostnatalWomanDialog(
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
                Text("${woman.name} (${woman.ageYears} yrs)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Trimester ${woman.trimester} • Family ID: ${woman.familyId}", fontSize = 12.sp, color = Color(0xFF566573))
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
                        Text("High-Risk Pregnancy Follow-Up", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFC0392B))
                        Text(woman.highRiskReason, fontSize = 11.5.sp, color = Color(0xFF78281F))
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Registration & Obstetric History", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Husband: ${woman.husbandName} • Phone: ${woman.phone}", fontSize = 12.sp)
                Text("Expected Delivery Date (EDD): ${dateFormat.format(Date(woman.expectedDeliveryDateMs))}", fontSize = 12.sp, color = Color(0xFF1E8449), fontWeight = FontWeight.SemiBold)
                Text("Previous Pregnancies: ${woman.previousPregnancies} (${woman.previousComplications})", fontSize = 12.sp)
                Text("ANC Visits Completed: ${woman.ancVisitsCompleted} • IFA Tablets: ${woman.ifaTabletsCount}", fontSize = 12.sp)
                Text("Immunization: ${woman.ttImmunizationStatus}", fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF1B4F72))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Next Checkup Reminder: ${dateFormat.format(Date(woman.nextAppointmentMs))}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                }
                OutlinedButton(onClick = { viewModel.openFamilyProfile(woman.familyId) }) {
                    Icon(Icons.Default.FamilyRestroom, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Linked Family & Medical History (${woman.familyId})", fontSize = 11.5.sp)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Record Antenatal Checkup (ANC)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hbText, onValueChange = { hbText = it }, label = { Text("Hb (g/dL)") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bpSysText, onValueChange = { bpSysText = it }, label = { Text("BP Sys") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bpDiaText, onValueChange = { bpDiaText = it }, label = { Text("BP Dia") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = nutritionNote, onValueChange = { nutritionNote = it }, label = { Text("Nutrition & Health Notes") }, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = referralStatus == "REFERRED_PHC",
                        onCheckedChange = { checked -> referralStatus = if (checked) "REFERRED_PHC" else "NONE" }
                    )
                    Text("Refer to PHC Medical Officer for High-Risk Review", fontSize = 12.sp)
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
                    Text("Save ANC Checkup & Schedule Next Visit", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PostnatalDetailView(
    woman: PostnatalWomanEntity,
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
                Text("${woman.name} • Postnatal Care", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Newborn: ${woman.newbornName} (${woman.newbornGender}, ${woman.newbornWeightKg} kg)", fontSize = 12.sp, color = Color(0xFF1E8449))
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Delivery & Newborn Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Delivery Date: ${dateFormat.format(Date(woman.deliveryDateMs))} • ${woman.deliveryType}", fontSize = 12.sp)
                Text("PNC Visits: ${woman.pncVisitsCompleted} • Supplements: ${woman.supplementationStatus}", fontSize = 12.sp)
                Text("Next Follow-up: ${dateFormat.format(Date(woman.nextFollowUpMs))}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                Text("Referral History: ${woman.referralHistory}", fontSize = 12.sp)
                OutlinedButton(onClick = { viewModel.openFamilyProfile(woman.familyId) }) {
                    Icon(Icons.Default.FamilyRestroom, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Linked Family (${woman.familyId})", fontSize = 11.5.sp)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Update Postnatal Checkup", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(value = maternalNotes, onValueChange = { maternalNotes = it }, label = { Text("Maternal Health Observation") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = breastfeeding, onValueChange = { breastfeeding = it }, label = { Text("Breastfeeding Observation") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nutritionNotes, onValueChange = { nutritionNotes = it }, label = { Text("Maternal Nutrition & Supplements") }, modifier = Modifier.fillMaxWidth())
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
                    Text("Save PNC Visit & Follow-Up", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AddPregnantWomanDialog(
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
        title = { Text("Register Pregnant Woman (ANC)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Woman Name *") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text("Age") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = trimesterText, onValueChange = { trimesterText = it }, label = { Text("Trimester (1-3)") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = husband, onValueChange = { husband = it }, label = { Text("Husband Name") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = hbText, onValueChange = { hbText = it }, label = { Text("Hb (g/dL)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Ward") }, modifier = Modifier.weight(1f))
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
            ) { Text("Register", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddPostnatalWomanDialog(
    onDismiss: () -> Unit,
    onSave: (PostnatalWomanEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var newbornName by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("2.8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Postnatal Mother (PNC)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Mother Name *") })
                OutlinedTextField(value = newbornName, onValueChange = { newbornName = it }, label = { Text("Newborn Name *") })
                OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Newborn Birth Weight (kg)") })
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
            ) { Text("Register", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
