package com.balamitra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.data.local.FamilyProfileEntity
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

@Composable
fun FamilyProfileDialog(
    family: FamilyProfileEntity,
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    onDismiss: () -> Unit
) {
    var familyType by remember(family.familyId) { mutableStateOf(family.familyType) }
    var totalMembersText by remember(family.familyId) { mutableStateOf(family.totalMembers.toString()) }
    var siblingsText by remember(family.familyId) { mutableStateOf(family.siblingsCount.toString()) }
    var childrenCountText by remember(family.familyId) { mutableStateOf(family.childrenCount.toString()) }
    var primaryCaregiver by remember(family.familyId) { mutableStateOf(family.primaryCaregiver) }
    var phone by remember(family.familyId) { mutableStateOf(family.guardianPhone) }
    var householdNotes by remember(family.familyId) { mutableStateOf(family.householdNotes) }

    var hasDiabetes by remember(family.familyId) { mutableStateOf(family.hasDiabetes) }
    var hasHypertension by remember(family.familyId) { mutableStateOf(family.hasHypertension) }
    var hasCardio by remember(family.familyId) { mutableStateOf(family.hasCardiovascular) }
    var hasHereditary by remember(family.familyId) { mutableStateOf(family.hasHereditary) }
    var hasCongenital by remember(family.familyId) { mutableStateOf(family.hasCongenital) }
    var otherChronic by remember(family.familyId) { mutableStateOf(family.otherChronicConditions) }

    val linkedChildren = state.children.filter { it.familyId == family.familyId }
    val linkedPregnant = state.pregnantWomen.filter { it.familyId == family.familyId }
    val linkedPostnatal = state.postnatalWomen.filter { it.familyId == family.familyId }

    val anyChronic = hasDiabetes || hasHypertension || hasCardio || hasHereditary || hasCongenital

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(ExtendedStrings.familyHistoryTitle(state.currentLanguage), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Family ID: ${family.familyId} • ${family.headOfFamily}", fontSize = 11.5.sp, color = Color(0xFF1B4F72))
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (anyChronic) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEF9E7))
                            .border(1.dp, Color(0xFFF1C40F), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text("Attention Flag (Non-Diagnostic)", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF9A7D0A))
                        Text(
                            "Documented family medical history present. Recommend periodic PHC consultation and follow-up.",
                            fontSize = 11.sp,
                            color = Color(0xFF7D6608)
                        )
                    }
                }

                // Linked Members under same Family ID
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEBF5FB))
                        .padding(8.dp)
                ) {
                    Text("Linked Household Beneficiaries", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF1B4F72))
                    if (linkedChildren.isEmpty() && linkedPregnant.isEmpty() && linkedPostnatal.isEmpty()) {
                        Text("No additional linked members yet.", fontSize = 11.sp)
                    } else {
                        linkedChildren.forEach { Text("• Child: ${it.name} (${it.ageYears}y)", fontSize = 11.sp) }
                        linkedPregnant.forEach { Text("• Pregnant: ${it.name} (Trimester ${it.trimester})", fontSize = 11.sp) }
                        linkedPostnatal.forEach { Text("• Postnatal: ${it.name} (Newborn ${it.newbornName})", fontSize = 11.sp) }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = familyType == "NUCLEAR", onClick = { familyType = "NUCLEAR" }, label = { Text("Nuclear Family", fontSize = 11.sp) })
                    FilterChip(selected = familyType == "JOINT", onClick = { familyType = "JOINT" }, label = { Text("Joint Family", fontSize = 11.sp) })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = totalMembersText, onValueChange = { totalMembersText = it }, label = { Text("Members") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = siblingsText, onValueChange = { siblingsText = it }, label = { Text("Siblings") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = childrenCountText, onValueChange = { childrenCountText = it }, label = { Text("Children") }, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = primaryCaregiver, onValueChange = { primaryCaregiver = it }, label = { Text("Primary Caregiver") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Guardian Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = householdNotes, onValueChange = { householdNotes = it }, label = { Text("Household Info") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(4.dp))
                Text("Family Medical History", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                MedicalHistoryCheck("Diabetes", hasDiabetes) { hasDiabetes = it }
                MedicalHistoryCheck("Hypertension (High BP)", hasHypertension) { hasHypertension = it }
                MedicalHistoryCheck("Cardiovascular Conditions", hasCardio) { hasCardio = it }
                MedicalHistoryCheck("Hereditary Conditions", hasHereditary) { hasHereditary = it }
                MedicalHistoryCheck("Congenital Disorders", hasCongenital) { hasCongenital = it }
                OutlinedTextField(value = otherChronic, onValueChange = { otherChronic = it }, label = { Text("Other Chronic Notes") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.saveFamilyProfile(
                        family.copy(
                            familyType = familyType,
                            totalMembers = totalMembersText.toIntOrNull() ?: family.totalMembers,
                            siblingsCount = siblingsText.toIntOrNull() ?: family.siblingsCount,
                            childrenCount = childrenCountText.toIntOrNull() ?: family.childrenCount,
                            primaryCaregiver = primaryCaregiver,
                            guardianPhone = phone,
                            householdNotes = householdNotes,
                            hasDiabetes = hasDiabetes,
                            hasHypertension = hasHypertension,
                            hasCardiovascular = hasCardio,
                            hasHereditary = hasHereditary,
                            hasCongenital = hasCongenital,
                            otherChronicConditions = otherChronic
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) { Text("Save Family Profile", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun MedicalHistoryCheck(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 12.sp)
    }
}
