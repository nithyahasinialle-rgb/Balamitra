package com.balamitra.ui.components

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.balamitra.core.localization.HealthGalleryStrings
import com.balamitra.core.model.HealthScreeningOutcome
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.HealthChecklistEntity
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

@Composable
fun HealthPictureGalleryDialog(
    initialChild: ChildEntity?,
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.currentLanguage
    var selectedChild by remember(initialChild, state.children) {
        mutableStateOf(initialChild ?: state.selectedChild ?: state.children.firstOrNull())
    }
    var childMenuExpanded by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var zoomedCategory by remember { mutableStateOf<HealthCategorySpec?>(null) }
    var referredAlert by remember { mutableStateOf<Pair<ChildEntity, HealthCategorySpec>?>(null) }

    val visibleCategories = remember(selectedCategoryId) {
        if (selectedCategoryId == null) HEALTH_CATEGORIES
        else HEALTH_CATEGORIES.filter { it.id == selectedCategoryId }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF8FAFC)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1B4F72))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Collections, contentDescription = null, tint = BrandYellowPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                HealthGalleryStrings.galleryTitle(lang),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                HealthGalleryStrings.gallerySubtitle(lang),
                                color = Color(0xFFD6EAF8),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Child Selector Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(HealthGalleryStrings.checkingChildLabel(lang), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                    Box {
                        OutlinedButton(
                            onClick = { childMenuExpanded = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                selectedChild?.let { "${it.name} (${com.balamitra.core.localization.ExtendedStrings.ageLabel(lang, it.ageMonths, it.ageYears)})" } ?: HealthGalleryStrings.selectChildLabel(lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DropdownMenu(
                            expanded = childMenuExpanded,
                            onDismissRequest = { childMenuExpanded = false }
                        ) {
                            state.children.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.name} (${com.balamitra.core.localization.ExtendedStrings.ageLabel(lang, c.ageMonths, c.ageYears)})", fontSize = 12.5.sp) },
                                    onClick = {
                                        selectedChild = c
                                        childMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text(HealthGalleryStrings.allCategoriesChip(lang), fontSize = 11.sp) }
                    )
                    HEALTH_CATEGORIES.forEach { cat ->
                        val locCat = HealthGalleryStrings.category(cat.id, lang)
                        val shortLabel = locCat.title.substringAfter(". ").substringBefore(" (").take(18)
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                            label = { Text(shortLabel, fontSize = 11.sp) }
                        )
                    }
                }

                // Doctor Visit Suggested Confirmation Banner
                referredAlert?.let { (child, cat) ->
                    val locAlertCat = HealthGalleryStrings.category(cat.id, lang)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDEDEC)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .border(1.dp, Color(0xFFE74C3C), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFFC0392B), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    HealthGalleryStrings.doctorSuggestedFor(child.name, lang),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF922B21)
                                )
                            }
                            Text(locAlertCat.doctorAdvice, fontSize = 11.sp, color = Color(0xFF78281F))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val msg = "Balamitra: ${child.name} — ${locAlertCat.title}. ${locAlertCat.doctorAdvice}"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, msg)
                                        }
                                        context.startActivity(Intent.createChooser(intent, HealthGalleryStrings.shareWithParent(lang)))
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(HealthGalleryStrings.shareWithParent(lang), fontSize = 11.sp)
                                }
                                Button(
                                    onClick = {
                                        onDismiss()
                                        viewModel.openHealthChecklist(child)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(HealthGalleryStrings.openFullChecklist(lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Scrollable Picture Gallery Cards
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleCategories, key = { it.id }) { cat ->
                        val locCat = HealthGalleryStrings.category(cat.id, lang)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(locCat.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepBlack)

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .clickable { zoomedCategory = cat }
                                        .padding(6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = cat.drawableRes),
                                        contentDescription = locCat.title,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xCC0F172A))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(HealthGalleryStrings.zoomLabel(lang), fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                Text(locCat.normalGuide, fontSize = 11.5.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                                Text(locCat.observePrompt, fontSize = 11.5.sp, color = Color(0xFF334155))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFEF9E7))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(HealthGalleryStrings.signsToWatchLabel(lang), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7D6608))
                                    locCat.signs.forEach { sign ->
                                        Text("• $sign", fontSize = 11.sp, color = Color(0xFF475569))
                                    }
                                }

                                Button(
                                    onClick = {
                                        val target = selectedChild ?: return@Button
                                        val firstSign = locCat.signs.firstOrNull() ?: locCat.title
                                        val checklist = HealthChecklistEntity(
                                            childId = target.id,
                                            childName = target.name,
                                            headSkullSigns = if (cat.id == "head_skull") firstSign else "",
                                            eyeSigns = if (cat.id == "eye") firstSign else "",
                                            tongueOralSigns = if (cat.id == "tongue_oral") firstSign else "",
                                            syndromicFaceSigns = if (cat.id == "syndromic_face") firstSign else "",
                                            adenoidFaciesSigns = if (cat.id == "adenoid_facies") firstSign else "",
                                            otherPhysicalSigns = if (cat.id == "other_physical") firstSign else "",
                                            nailSigns = if (cat.id == "nails") firstSign else "",
                                            boneLegSigns = if (cat.id == "bone_legs") firstSign else "",
                                            spinalPostureSigns = if (cat.id == "spinal_posture") firstSign else "",
                                            customNotes = "Flagged from Visual Disease Gallery: ${locCat.title}",
                                            guardianConsent = false,
                                            outcome = HealthScreeningOutcome.MEDICAL_EVALUATION_RECOMMENDED,
                                            referralStatus = "PENDING_PHC",
                                            followUpComments = locCat.doctorAdvice
                                        )
                                        viewModel.saveHealthChecklist(checklist)
                                        referredAlert = target to cat
                                    },
                                    enabled = selectedChild != null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFC0392B),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        HealthGalleryStrings.foundSuggestDoctorBtn(selectedChild?.name, lang),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    zoomedCategory?.let { cat ->
        ZoomableReferenceDialog(category = cat, lang = lang, onDismiss = { zoomedCategory = null })
    }
}
