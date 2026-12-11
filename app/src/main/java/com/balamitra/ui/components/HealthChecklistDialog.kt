package com.balamitra.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.balamitra.app.R
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.localization.HealthGalleryStrings
import com.balamitra.core.model.HealthScreeningOutcome
import com.balamitra.core.model.Language
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.HealthChecklistEntity
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack
import java.io.File
import java.io.FileOutputStream

data class HealthCategorySpec(
    val id: String,
    val title: String,
    val normalGuide: String,
    val observePrompt: String,
    val signs: List<String>,
    val drawableRes: Int,
    val doctorAdvice: String
)

val HEALTH_CATEGORIES = listOf(
    HealthCategorySpec(
        "head_skull", "1. Head Shapes & Skull Structures",
        "Normal: Smooth symmetrical rounding; fontanelle soft & flat.",
        "Observe for marked asymmetry, unusually small/large head circumference, or bulging soft spot.",
        listOf("Marked skull flattening/asymmetry", "Unusually small or enlarged head", "Bulging or sunken fontanelle"),
        R.drawable.ref_head_skull,
        "Suggest Doctor Visit (PHC / Pediatrician) for head circumference & cranial evaluation."
    ),
    HealthCategorySpec(
        "eye", "2. Eye Abnormalities & Early Cataracts",
        "Normal: Clear black pupil, symmetrical white sclera, steady gaze.",
        "Observe in daylight for cloudy/white pupil reflex, squinting, or persistent watering.",
        listOf("White/cloudy pupil reflex (possible cataract sign)", "Crossed or misaligned eyes", "Yellowish/pale conjunctiva or discharge"),
        R.drawable.ref_eye_cataract,
        "Urgent Doctor Visit Suggested (PHC / RBSK / Eye Specialist) — early cataract needs prompt pediatric eye check."
    ),
    HealthCategorySpec(
        "tongue_oral", "3. Tongue Colour & Oral Abnormalities",
        "Normal: Moist pink tongue, intact palate, smooth swallowing.",
        "Observe for pale/white tongue, deep fissures, tongue-tie limiting lift, or cleft palate.",
        listOf("Very pale or coated tongue", "Restricted tongue movement (tongue-tie)", "Cleft lip/palate or oral ulcers"),
        R.drawable.ref_tongue_oral,
        "Suggest Doctor Visit (PHC / Dental / RBSK) for anemia, oral check, or tongue-tie/palate assessment."
    ),
    HealthCategorySpec(
        "syndromic_face", "4. Syndromic Facial Features",
        "Normal: Proportional facial symmetry typical for family heritage.",
        "Observe gently for upward/downward eye slant, low-set ears, or flat nasal bridge.",
        listOf("Markedly low-set ears", "Distinctive eye-slant with flat nasal bridge", "Unusual facial asymmetry"),
        R.drawable.ref_syndromic_face,
        "Suggest Doctor Visit (RBSK District Early Intervention Centre / Pediatrician) for developmental & genetic screening."
    ),
    HealthCategorySpec(
        "adenoid_facies", "5. Chronic Adenoid Facies Appearance",
        "Normal: Relaxed closed lips breathing quietly through the nose.",
        "Observe if child constantly breathes through an open mouth with nasal congestion.",
        listOf("Persistent open-mouth breathing", "Pinched nostrils / dark under-eye circles", "Chronic snoring or nasal speech"),
        R.drawable.ref_adenoid_facies,
        "Suggest Doctor Visit (PHC / ENT Specialist) to evaluate airway obstruction or enlarged adenoids."
    ),
    HealthCategorySpec(
        "other_physical", "6. Other Unusual Physical Features",
        "Normal: Five distinct fingers/toes, smooth skin tone.",
        "Observe for extra/fused digits, unusual skin patches, or swelling.",
        listOf("Extra or fused fingers/toes", "Unusual birthmarks or depigmented patches", "Neck/inguinal swelling"),
        R.drawable.ref_other_physical,
        "Suggest Doctor Visit (PHC / RBSK Surgeon or Dermatologist) for physical & skin evaluation."
    ),
    HealthCategorySpec(
        "nails", "7. Nail Abnormalities",
        "Normal: Smooth pink nail beds with gentle convex curve.",
        "Observe for spoon-shaped nails (koilonychia), very pale beds, or clubbing.",
        listOf("Pale/white nail beds (anemia indicator)", "Spoon-shaped thin nails", "Rounded clubbing or brittle ridges"),
        R.drawable.ref_nails,
        "Suggest Doctor Visit (PHC Medical Officer) for hemoglobin/iron-deficiency anemia testing."
    ),
    HealthCategorySpec(
        "bone_legs", "8. Bone & Leg Orientation (Bow Legs / Knock Knees)",
        "Normal: Mild toddler bowing (<2y) straightens naturally by age 3-4.",
        "Observe standing alignment: wide gap at knees (bow legs) or ankles apart when knees touch (knock knees).",
        listOf("Pronounced bow legs past age 3", "Marked knock knees past age 4", "Limping or asymmetric limb length"),
        R.drawable.ref_bone_legs,
        "Suggest Doctor Visit (PHC / Orthopedic / RBSK) for Vitamin D, rickets, or bone alignment check."
    ),
    HealthCategorySpec(
        "spinal_posture", "9. Spinal & Posture Abnormalities",
        "Normal: Level shoulders and straight vertical spine when bending forward.",
        "Observe back symmetry, uneven shoulder height, or marked hunching/swayback.",
        listOf("Uneven shoulder/hip height", "Visible sideways spinal curve (scoliosis sign)", "Marked forward hunch or difficulty sitting upright"),
        R.drawable.ref_spinal_posture,
        "Suggest Doctor Visit (PHC / Pediatric Orthopedic / RBSK) for spinal posture assessment."
    )
)

@Composable
fun HealthChecklistDialog(
    child: ChildEntity,
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.currentLanguage
    val selectedSigns = remember { mutableStateMapOf<String, MutableSet<String>>() }
    var customNotes by remember { mutableStateOf("") }
    var guardianConsent by remember { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedPhotoPath by remember { mutableStateOf<String?>(null) }
    var outcome by remember { mutableStateOf(HealthScreeningOutcome.NO_CONCERN) }
    var followUpComments by remember { mutableStateOf("") }
    var zoomedCategory by remember { mutableStateOf<HealthCategorySpec?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            capturedBitmap = bmp
            val file = File(context.filesDir, "health_${child.id}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.JPEG, 85, out) }
            savedPhotoPath = file.absolutePath
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try { cameraLauncher.launch(null) } catch (_: Throwable) {}
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = Color(0xFF1B4F72))
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(ExtendedStrings.healthChecklistTitle(state.currentLanguage), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${child.name} (${child.ageYears}y) • Early Screening Only (Non-Diagnostic)", fontSize = 10.5.sp, color = Color(0xFF566573))
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HEALTH_CATEGORIES.forEach { cat ->
                    val locCat = HealthGalleryStrings.category(cat.id, lang)
                    val checkedSet = selectedSigns.getOrPut(cat.id) { mutableSetOf() }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFBF9F4))
                            .border(1.dp, Color(0xFFE8E5DF), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(locCat.title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = DeepBlack)
                        Spacer(modifier = Modifier.height(6.dp))

                        // Reference Educational Picture comparing Normal vs Concerning Sign (tap to enlarge)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .clickable { zoomedCategory = cat }
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = cat.drawableRes),
                                    contentDescription = locCat.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(115.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xCC0F172A))
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(HealthGalleryStrings.tapToEnlarge(lang), fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(locCat.normalGuide, fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                            Text(locCat.observePrompt, fontSize = 10.sp, color = Color(0xFF485460))
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        locCat.signs.forEach { sign ->
                            var isChecked by remember(cat.id, sign) { mutableStateOf(checkedSet.contains(sign)) }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { c ->
                                        isChecked = c
                                        if (c) checkedSet.add(sign) else checkedSet.remove(sign)
                                        if (selectedSigns.values.any { it.isNotEmpty() }) {
                                            outcome = HealthScreeningOutcome.MEDICAL_EVALUATION_RECOMMENDED
                                        }
                                    }
                                )
                                Text(sign, fontSize = 11.sp)
                            }
                        }
                        if (checkedSet.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFDEDEC))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFFC0392B), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(locCat.doctorAdvice, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF922B21))
                            }
                        }
                    }
                }

                if (selectedSigns.values.any { it.isNotEmpty() }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFDEDEC))
                            .border(1.dp, Color(0xFFF5B7B1), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFFC0392B), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(HealthGalleryStrings.doctorVisitSuggestedTitle(lang), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF922B21))
                            Text(
                                HealthGalleryStrings.doctorVisitAlertBody(child.name, lang),
                                fontSize = 10.5.sp,
                                color = Color(0xFF78281F)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customNotes,
                    onValueChange = { customNotes = it },
                    label = { Text(HealthGalleryStrings.screeningNotesLabel(lang)) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Guardian Consent & Optional Photo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEBF5FB))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = guardianConsent, onCheckedChange = { guardianConsent = it })
                        Text(HealthGalleryStrings.guardianConsentPhoto(lang), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (guardianConsent) {
                        OutlinedButton(onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                try { cameraLauncher.launch(null) } catch (_: Throwable) {}
                            } else {
                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(HealthGalleryStrings.capturePhoto(capturedBitmap != null, lang), fontSize = 11.5.sp)
                        }
                        capturedBitmap?.let { bmp ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Image(bitmap = bmp.asImageBitmap(), contentDescription = "Observation photo", modifier = Modifier.height(90.dp).clip(RoundedCornerShape(8.dp)))
                        }
                    }
                }

                Text(HealthGalleryStrings.screeningOutcomeTitle(lang), fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                FilterChip(
                    selected = outcome == HealthScreeningOutcome.NO_CONCERN,
                    onClick = { outcome = HealthScreeningOutcome.NO_CONCERN },
                    label = { Text(HealthGalleryStrings.outcomeNoConcern(lang), fontSize = 11.sp) }
                )
                FilterChip(
                    selected = outcome == HealthScreeningOutcome.FOLLOW_UP_RECOMMENDED,
                    onClick = { outcome = HealthScreeningOutcome.FOLLOW_UP_RECOMMENDED },
                    label = { Text(HealthGalleryStrings.outcomeFollowUp(lang), fontSize = 11.sp) }
                )
                FilterChip(
                    selected = outcome == HealthScreeningOutcome.MEDICAL_EVALUATION_RECOMMENDED,
                    onClick = { outcome = HealthScreeningOutcome.MEDICAL_EVALUATION_RECOMMENDED },
                    label = { Text(HealthGalleryStrings.outcomeMedicalEval(lang), fontSize = 11.sp) }
                )

                OutlinedTextField(
                    value = followUpComments,
                    onValueChange = { followUpComments = it },
                    label = { Text(HealthGalleryStrings.referralCommentsLabel(lang)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val referralStatus = if (outcome == HealthScreeningOutcome.NO_CONCERN) "NONE" else "PENDING_PHC"
                    viewModel.saveHealthChecklist(
                        HealthChecklistEntity(
                            childId = child.id,
                            childName = child.name,
                            headSkullSigns = selectedSigns["head_skull"]?.joinToString("; ") ?: "",
                            eyeSigns = selectedSigns["eye"]?.joinToString("; ") ?: "",
                            tongueOralSigns = selectedSigns["tongue_oral"]?.joinToString("; ") ?: "",
                            syndromicFaceSigns = selectedSigns["syndromic_face"]?.joinToString("; ") ?: "",
                            adenoidFaciesSigns = selectedSigns["adenoid_facies"]?.joinToString("; ") ?: "",
                            otherPhysicalSigns = selectedSigns["other_physical"]?.joinToString("; ") ?: "",
                            nailSigns = selectedSigns["nails"]?.joinToString("; ") ?: "",
                            boneLegSigns = selectedSigns["bone_legs"]?.joinToString("; ") ?: "",
                            spinalPostureSigns = selectedSigns["spinal_posture"]?.joinToString("; ") ?: "",
                            customNotes = customNotes,
                            photoPath = savedPhotoPath,
                            guardianConsent = guardianConsent,
                            outcome = outcome,
                            referralStatus = referralStatus,
                            followUpComments = followUpComments
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(HealthGalleryStrings.saveAndReferBtn(lang), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(HealthGalleryStrings.cancelBtn(lang)) } }
    )

    zoomedCategory?.let { cat ->
        ZoomableReferenceDialog(category = cat, lang = lang, onDismiss = { zoomedCategory = null })
    }
}

@Composable
fun ZoomableReferenceDialog(
    category: HealthCategorySpec,
    lang: Language = Language.ENGLISH,
    onDismiss: () -> Unit
) {
    val locCat = HealthGalleryStrings.category(category.id, lang)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(locCat.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            Image(
                painter = painterResource(id = category.drawableRes),
                contentDescription = locCat.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
            )
            Text(locCat.normalGuide, fontSize = 11.5.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
            Text(locCat.observePrompt, fontSize = 11.5.sp, color = Color(0xFF334155))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFDEDEC))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFFC0392B), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(locCat.doctorAdvice, fontSize = 11.sp, color = Color(0xFF922B21), fontWeight = FontWeight.Medium)
            }
        }
    }
}

/**
 * Educational clinical vector diagram comparing Normal Anatomy (left, green) vs Sign Worth Referring (right, amber).
 */
@Composable
private fun ReferenceDiagramCanvas(categoryId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFF8FAFC))) {
        val w = size.width
        val h = size.height
        val green = Color(0xFF2E7D32)
        val amber = Color(0xFFD97706)

        // Divider
        drawLine(Color(0xFFCBD5E1), Offset(w / 2f, 4f), Offset(w / 2f, h - 4f), strokeWidth = 1.5f)

        when (categoryId) {
            "eye" -> {
                // Normal clear pupil vs cloudy pupil
                drawCircle(green, radius = h * 0.25f, center = Offset(w * 0.25f, h * 0.5f), style = Stroke(2.5f))
                drawCircle(Color.Black, radius = h * 0.1f, center = Offset(w * 0.25f, h * 0.5f))
                drawCircle(amber, radius = h * 0.25f, center = Offset(w * 0.75f, h * 0.5f), style = Stroke(2.5f))
                drawCircle(Color(0xFFE2E8F0), radius = h * 0.13f, center = Offset(w * 0.75f, h * 0.5f))
            }
            "bone_legs" -> {
                // Straight legs vs bowed legs
                drawLine(green, Offset(w * 0.2f, 6f), Offset(w * 0.2f, h - 6f), strokeWidth = 3f)
                drawLine(green, Offset(w * 0.32f, 6f), Offset(w * 0.32f, h - 6f), strokeWidth = 3f)
                val p1 = Path().apply { moveTo(w * 0.68f, 6f); quadraticTo(w * 0.58f, h * 0.5f, w * 0.68f, h - 6f) }
                val p2 = Path().apply { moveTo(w * 0.82f, 6f); quadraticTo(w * 0.92f, h * 0.5f, w * 0.82f, h - 6f) }
                drawPath(p1, amber, style = Stroke(3f))
                drawPath(p2, amber, style = Stroke(3f))
            }
            "spinal_posture" -> {
                // Straight spine vs curved S-spine
                drawLine(green, Offset(w * 0.25f, 6f), Offset(w * 0.25f, h - 6f), strokeWidth = 3.5f)
                val sp = Path().apply { moveTo(w * 0.75f, 6f); cubicTo(w * 0.62f, h * 0.35f, w * 0.88f, h * 0.65f, w * 0.75f, h - 6f) }
                drawPath(sp, amber, style = Stroke(3.5f))
            }
            else -> {
                // Symmetrical head/profile vs asymmetrical/flagged indicator
                drawCircle(green, radius = h * 0.28f, center = Offset(w * 0.25f, h * 0.5f), style = Stroke(2.5f))
                drawCircle(amber, radius = h * 0.28f, center = Offset(w * 0.75f, h * 0.5f), style = Stroke(2.5f))
                drawLine(amber, Offset(w * 0.75f, h * 0.35f), Offset(w * 0.75f, h * 0.58f), strokeWidth = 2.5f)
                drawCircle(amber, radius = 2.5f, center = Offset(w * 0.75f, h * 0.68f))
            }
        }
    }
}
