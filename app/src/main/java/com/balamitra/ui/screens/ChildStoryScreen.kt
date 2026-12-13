package com.balamitra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.balamitra.core.localization.LocalAppStrings
import com.balamitra.core.model.AgeCategory
import com.balamitra.core.model.GrowthStatus
import com.balamitra.core.model.Language
import com.balamitra.core.model.OverrideReason
import com.balamitra.data.local.ChildEntity
import com.balamitra.domain.speech.SpeechTherapyGuidelines
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChildStoryScreen(
    child: ChildEntity,
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val rec = state.currentRecommendation
    val fullDateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    var isSpeechGuidelinesExpanded by remember { mutableStateOf(child.specialNeedsType == "SPEECH_HEARING") }
    var showAllSpeechMilestones by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    androidx.compose.runtime.LaunchedEffect(state.childStoryTargetSection, child.id, state.multiDayNutritionResult, rec) {
        val target = state.childStoryTargetSection ?: return@LaunchedEffect
        val hasDiet = state.multiDayNutritionResult != null
        val hasAdaptive = child.specialNeedsType != "NONE"
        val dietIdx = 1
        val speechIdx = 1 + (if (hasDiet) 1 else 0) + (if (hasAdaptive) 1 else 0)
        val intelIdx = speechIdx + 1
        val activityIdx = intelIdx + 1
        val timelineIdx = activityIdx + (if (rec != null) 1 else 0)
        val scrollIdx = when (target) {
            com.balamitra.core.model.ChildSection.TOP -> 0
            com.balamitra.core.model.ChildSection.DIET -> if (hasDiet) dietIdx else 0
            com.balamitra.core.model.ChildSection.SPEECH -> {
                isSpeechGuidelinesExpanded = true
                speechIdx
            }
            com.balamitra.core.model.ChildSection.INTELLIGENCE -> intelIdx
            com.balamitra.core.model.ChildSection.ACTIVITY -> if (rec != null) activityIdx else intelIdx
            com.balamitra.core.model.ChildSection.TIMELINE -> timelineIdx
        }
        listState.animateScrollToItem(scrollIdx)
        viewModel.clearChildStoryTargetSection()
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Child Profile Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(BrandYellowPrimary.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = child.name.take(1),
                                style = MaterialTheme.typography.headlineMedium,
                                color = DeepBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = child.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.ageGenderNative(child.ageYears, child.gender, child.preferredLanguage.uppercase()),
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = Color(0xFF566573)
                            )
                            Text(
                                text = "${s.fatherName}: ${child.fatherName} • ${s.motherName}: ${child.motherName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 11.sp,
                                color = Color(0xFF7F8C8D)
                            )
                            if (!child.specialNeedsTitle.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE8F8F5))
                                        .border(0.5.dp, Color(0xFFA3E4D7), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "🌟 ${child.specialNeedsTitle}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF117A65)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            val sdfAdmission = remember { SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH) }
                            val admissionText = when (state.currentLanguage) {
                                Language.TELUGU -> "అంగన్‌వాడీ చేరిన తేదీ: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.HINDI -> "आंगनवाड़ी प्रवेश तिथि: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.KANNADA -> "ದಾಖಲಾತಿ ದಿನಾಂಕ: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.MARATHI -> "अंगणवाडी प्रवेश तारीख: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.TAMIL -> "சேர்க்கை தேதி: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.ODIA -> "ନାମଲେଖା ତାରିଖ: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.GUJARATI -> "પ્રવેશ તારીખ: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.PUNJABI -> "ਦਾਖਲਾ ਮਿਤੀ: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                                Language.ENGLISH -> "Anganwadi Admission: ${sdfAdmission.format(Date(child.createdAtEpochMs))}"
                            }
                            Text(
                                text = admissionText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2980B9)
                            )
                            val nutritionEntitlement = if (child.ageYears < 3) {
                                when (state.currentLanguage) {
                                    Language.TELUGU -> "పోషకాహారం: టేక్ హోమ్ రేషన్ (THR - బాలామృతం)"
                                    Language.HINDI -> "पोषण: टेक होम राशन (THR - बालमृतम)"
                                    Language.KANNADA -> "ಪೋಷಣೆ: ಟೇಕ್ ಹೋಮ್ ರೇಷನ್ (THR)"
                                    Language.MARATHI -> "पोषण: टेक होम रेशन (THR)"
                                    Language.TAMIL -> "ஊட்டச்சத்து: வீட்டுக்கு எடுத்துச் செல்லும் உணவு (THR)"
                                    Language.ODIA -> "ପୋଷଣ: ଘରୋଇ ରାସନ (THR)"
                                    Language.GUJARATI -> "પોષણ: ટેક હોમ રાશન (THR)"
                                    Language.PUNJABI -> "ਪੋਸ਼ਣ: ਘਰ ਲਿਜਾਣ ਵਾਲਾ ਰਾਸ਼ਨ (THR)"
                                    Language.ENGLISH -> "Nutrition: Take Home Ration (THR - Balamrutham)"
                                }
                            } else {
                                when (state.currentLanguage) {
                                    Language.TELUGU -> "పోషకాహారం: వేడి వండిన భోజనం (HCM - అన్నం, పప్పు, గుడ్డు)"
                                    Language.HINDI -> "पोषण: गर्म पका भोजन (HCM - चावल, दाल, अंडा)"
                                    Language.KANNADA -> "ಪೋಷಣೆ: ಬಿಸಿ ಊಟ (HCM - ಅನ್ನ, ಬೇಳೆ, ಮೊಟ್ಟೆ)"
                                    Language.MARATHI -> "पोषण: गरम ताजा आहार (HCM - भात, वरण, अंडे)"
                                    Language.TAMIL -> "ஊட்டச்சத்து: சூடான சமைத்த உணவு (HCM - சாதம், பருப்பு, முட்டை)"
                                    Language.ODIA -> "ପୋଷଣ: ଗରମ ରନ୍ଧା ଖାଦ୍ୟ (HCM - ଭାତ, ଡାଲି, ଅଣ୍ଡା)"
                                    Language.GUJARATI -> "પોષણ: ગરમ તાજું ભોજન (HCM - ભાત, દાળ, ઈંડું)"
                                    Language.PUNJABI -> "ਪੋਸ਼ਣ: ਗਰਮ ਪੱਕਿਆ ਭੋਜਨ (HCM - ਚੌਲ, ਦਾਲ, ਆਂਡਾ)"
                                    Language.ENGLISH -> "Nutrition: Hot Cooked Meal (HCM - Rice, Dal, Egg)"
                                }
                            }
                            Text(
                                text = nutritionEntitlement,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1E8449)
                            )
                            Text(
                                text = "${s.enrollmentId}: ${child.enrollmentId} • ${com.balamitra.core.localization.MaternalStrings.familyLabel(state.currentLanguage)}: ${child.familyId}",
                                fontSize = 10.sp,
                                color = Color(0xFF7F8C8D)
                            )
                            val ageCat = AgeCategory.fromDob(child.effectiveDobEpochMs())
                            val immLabel = com.balamitra.core.localization.MaternalStrings.immunizationLabel(state.currentLanguage)
                            Text(
                                text = "${ExtendedStrings.ageCategoryLabel(ageCat, state.currentLanguage)} • $immLabel: ${child.immunizationSummary}",
                                fontSize = 10.sp,
                                color = Color(0xFF1B4F72),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val familyBtnLabel = when (state.currentLanguage) {
                        Language.TELUGU -> "కుటుంబ చరిత్ర"
                        Language.HINDI -> "परिवार इतिहास"
                        Language.KANNADA -> "ಕುಟುಂಬ ಇತಿಹಾಸ"
                        Language.MARATHI -> "कुटुंब इतिहास"
                        Language.TAMIL -> "குடும்ப வரலாறு"
                        Language.ODIA -> "ପରିବାର ଇତିହାସ"
                        Language.GUJARATI -> "પરિવાર ઇતિહાસ"
                        Language.PUNJABI -> "ਪਰਿਵਾਰ ਇਤਿਹਾਸ"
                        Language.ENGLISH -> "Family History"
                    }
                    val healthCheckBtnLabel = when (state.currentLanguage) {
                        Language.TELUGU -> "ఆరోగ్య తనిఖీ"
                        Language.HINDI -> "स्वास्थ्य जांच"
                        Language.KANNADA -> "ಆರೋಗ್ಯ ತಪಾಸಣೆ"
                        Language.MARATHI -> "आरोग्य तपासणी"
                        Language.TAMIL -> "நலப் பரிசோதனை"
                        Language.ODIA -> "ସ୍ୱାସ୍ଥ୍ୟ ଯାଞ୍ଚ"
                        Language.GUJARATI -> "આરોગ્ય તપાસ"
                        Language.PUNJABI -> "ਸਿਹਤ ਜਾਂਚ"
                        Language.ENGLISH -> "Health Checklist"
                    }
                    // Family Profile & 9-Category Health Checklist Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.openFamilyProfile(child.familyId) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(familyBtnLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.openHealthChecklist(child) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4F72), contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(healthCheckBtnLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { viewModel.openHealthGallery(child) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Collections, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color(0xFF1B4F72))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(com.balamitra.core.localization.HealthGalleryStrings.galleryTitle(state.currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B4F72))
                    }

                    val childChecklists = state.healthChecklists.filter { it.childId == child.id }
                    if (childChecklists.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val latestCheck = childChecklists.first()
                        val needsDoctor = latestCheck.outcome != com.balamitra.core.model.HealthScreeningOutcome.NO_CONCERN ||
                            latestCheck.referralStatus == "PENDING_PHC"
                        val observedList = listOf(
                            latestCheck.headSkullSigns,
                            latestCheck.eyeSigns,
                            latestCheck.tongueOralSigns,
                            latestCheck.syndromicFaceSigns,
                            latestCheck.adenoidFaciesSigns,
                            latestCheck.otherPhysicalSigns,
                            latestCheck.nailSigns,
                            latestCheck.boneLegSigns,
                            latestCheck.spinalPostureSigns
                        ).filter { it.isNotBlank() }.joinToString(" • ")

                        if (needsDoctor) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFDEDEC))
                                    .border(1.dp, Color(0xFFE74C3C), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFFC0392B), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = com.balamitra.core.localization.HealthGalleryStrings.doctorVisitSuggestedTitle(state.currentLanguage),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF922B21)
                                    )
                                }
                                if (observedList.isNotBlank()) {
                                    val obsPrefix = when (state.currentLanguage) {
                                        Language.TELUGU -> "గమనించినది"
                                        Language.HINDI -> "अवलोकित"
                                        Language.KANNADA -> "ಗಮನಿಸಿದ"
                                        Language.MARATHI -> "निरीक्षण"
                                        Language.TAMIL -> "காணப்பட்டது"
                                        Language.ODIA -> "ଦେଖାଯାଇଛି"
                                        Language.GUJARATI -> "નોંધાયેલ"
                                        Language.PUNJABI -> "ਦੇਖਿਆ ਗਿਆ"
                                        Language.ENGLISH -> "Observed"
                                    }
                                    Text("$obsPrefix: $observedList", fontSize = 11.sp, color = Color(0xFF78281F), fontWeight = FontWeight.Medium)
                                }
                                if (latestCheck.followUpComments.isNotBlank()) {
                                    Text(latestCheck.followUpComments, fontSize = 10.5.sp, color = Color(0xFF78281F))
                                }
                                val ctx = androidx.compose.ui.platform.LocalContext.current
                                OutlinedButton(
                                    onClick = {
                                        val msg = "Balamitra Doctor Referral for ${child.name}: Observed [$observedList]. ${latestCheck.followUpComments.ifBlank { "Please visit nearest PHC / RBSK / Pediatrician." }}"
                                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_TEXT, msg)
                                        }
                                        ctx.startActivity(android.content.Intent.createChooser(shareIntent, "Share Doctor Referral"))
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF922B21))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(com.balamitra.core.localization.HealthGalleryStrings.shareWithParent(state.currentLanguage), fontSize = 11.sp, color = Color(0xFF922B21), fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = com.balamitra.core.localization.HealthGalleryStrings.outcomeNoConcern(state.currentLanguage),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF27AE60)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Status Indicators: Growth, Nutrition, Development
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val latestGrowth = state.growthHistory.firstOrNull()
                        StatusBadge(
                            label = s.childGrowth,
                            status = when (latestGrowth?.trajectoryStatus) {
                                GrowthStatus.INCREASING -> s.statusIncreasing
                                GrowthStatus.DECREASING -> s.statusDecreasing
                                else -> s.statusStable
                            },
                            color = Color(0xFF27AE60)
                        )

                        StatusBadge(
                            label = s.childNutrition,
                            status = s.statusStable,
                            color = Color(0xFF27AE60)
                        )

                        val needsDev = state.developmentHistory.any { it.needsFollowUp }
                        StatusBadge(
                            label = s.childDevelopment,
                            status = if (needsDev) s.statusNeedsReview else s.statusStable,
                            color = if (needsDev) Color(0xFFE67E22) else Color(0xFF27AE60)
                        )
                    }
                }
            }
        }

        // MULTI-DAY LONGITUDINAL NUTRITION INTELLIGENCE CARD
        if (state.multiDayNutritionResult != null) {
            val nut = state.multiDayNutritionResult
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, BrandYellowPrimary.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = Color(0xFFD49A0E),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "5-రోజుల పోషకాహార విశ్లేషణ"
                                        Language.HINDI -> "5-दिवसीय पोषण विश्लेषण व सुझाव"
                                        Language.KANNADA -> "5-ದಿನಗಳ ಪೋಷಣೆ ವಿಶ್ಲೇಷಣೆ"
                                        Language.MARATHI -> "5-दिवसीय पोषण विश्लेषण"
                                        Language.TAMIL -> "5-நாள் ஊட்டச்சத்து பகுப்பாய்வு"
                                        Language.ODIA -> "୫-ଦିନିଆ ପୋଷଣ ବିଶ୍ଳେଷଣ"
                                        Language.GUJARATI -> "5-દિવસીય પોષણ વિશ્લેષણ"
                                        Language.PUNJABI -> "5-ਦਿਨਾ ਪੋਸ਼ਣ ਵਿਸ਼ਲੇਸ਼ਣ"
                                        Language.ENGLISH -> "Multi-Day Nutrition Intelligence"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandYellowPrimary)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "DDS: ${nut.dietaryDiversityScore}/5",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlack
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = nut.diversityRating,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB7950B)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // 5-Day Strip
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(nut.daysStrip) { day ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFBF9F4))
                                        .border(0.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = day.dayLabel, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                        Text(
                                            text = day.foods.joinToString(", ").take(16),
                                            fontSize = 9.sp,
                                            color = Color(0xFF4A5568)
                                        )
                                        Row(modifier = Modifier.padding(top = 2.dp)) {
                                            if (day.hasProtein) Text("🍗", fontSize = 8.sp)
                                            if (day.hasVegetables) Text("🥬", fontSize = 8.sp)
                                            if (day.hasFruits) Text("🍌", fontSize = 8.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // AI Observation & Suggestion
                        Text(
                            text = nut.mainObservation,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = Color(0xFF2D3748)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "కార్యకర్తకు కార్యాచరణ సూచన:"
                                        Language.HINDI -> "कार्यकर्ता के लिए पोषण सुझाव:"
                                        Language.KANNADA -> "ಕಾರ್ಯಕರ್ತರಿಗೆ ಪೋಷಣೆ ಮಾರ್ಗದರ್ಶನ:"
                                        Language.MARATHI -> "कार्यकर्त्यासाठी पोषण मार्गदर्शन:"
                                        Language.TAMIL -> "பணியாளருக்கான உணவு வழிகாட்டல்:"
                                        Language.ODIA -> "କର୍ମୀଙ୍କ ପାଇଁ ପୋଷଣ ପରାମର୍ଶ:"
                                        Language.GUJARATI -> "કાર્યકર માટે પોષણ માર્ગદર્શન:"
                                        Language.PUNJABI -> "ਵਰਕਰ ਲਈ ਖੁਰਾਕ ਸੁਝਾਅ:"
                                        Language.ENGLISH -> "Actionable Nutrition Guidance:"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = nut.actionableSuggestion,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF78350F),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ADAPTIVE FOOD PATTERN & SPECIALIZED NUTRITION (FOR CHILDREN WITH SPECIAL NEEDS)
        if (!child.adaptiveDietPlan.isNullOrBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFF27AE60).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🥣", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "ప్రత్యేక ఆహార ప్రణాళిక & పోషణ"
                                        Language.HINDI -> "अनुकूली आहार योजना एवं विशेष पोषण"
                                        Language.KANNADA -> "ವಿಶೇಷ ಆಹಾರ ಯೋಜನೆ ಮತ್ತು ಪೋಷಣೆ"
                                        Language.MARATHI -> "विशेष आहार योजना व पोषण"
                                        Language.TAMIL -> "சிறப்பு உணவுத் திட்டம் & ஊட்டச்சத்து"
                                        Language.ODIA -> "ବିଶେଷ ଖାଦ୍ୟ ଯୋଜନା ଓ ପୋଷଣ"
                                        Language.GUJARATI -> "વિશેષ આહાર યોજના અને પોષણ"
                                        Language.PUNJABI -> "ਵਿਸ਼ੇਸ਼ ਖੁਰਾਕ ਯੋਜਨਾ ਤੇ ਪੋਸ਼ਣ"
                                        Language.ENGLISH -> "Adaptive Food Pattern & Diet"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF1E8449),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD5F5E3))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "సమ్మిళిత ఆహారం"
                                        Language.HINDI -> "समावेशी पोषण"
                                        Language.KANNADA -> "ಸಮಗ್ರ ಆಹಾರ"
                                        Language.MARATHI -> "समावेशक आहार"
                                        Language.TAMIL -> "அனைவருக்குமான உணவு"
                                        Language.ODIA -> "ସମନ୍ୱିତ ଖାଦ୍ୟ"
                                        Language.GUJARATI -> "સમાવેશી આહાર"
                                        Language.PUNJABI -> "ਸਾਂਝੀ ਖੁਰਾਕ"
                                        Language.ENGLISH -> "Inclusive Diet"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF196F3D)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = child.adaptiveDietPlan,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = Color(0xFF2C3E50),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when (state.currentLanguage) {
                                Language.TELUGU -> "గమనిక: భోజనం అందించేటప్పుడు బిడ్డను నిటారుగా కూర్చోబెట్టండి. నమలడం, మింగడం సులభతరం చేసేందుకు ఆహారాన్ని మెత్తగా వండండి."
                                Language.HINDI -> "मार्गदर्शन: भोजन कराते समय बच्चे को सीधा बैठाएं। चबाने और निगलने में आसानी के लिए भोजन को सुपाच्य रखें।"
                                Language.KANNADA -> "ಮಾರ್ಗದರ್ಶನ: ಆಹಾರ ನೀಡುವಾಗ ಮಗುವನ್ನು ನೇರವಾಗಿ ಕೂರಿಸಿ ಮತ್ತು ಮೃದುವಾಗಿ ಬೇಯಿಸಿದ ಆಹಾರ ನೀಡಿ."
                                Language.MARATHI -> "मार्गदर्शन: जेवण देताना मुलाला ताठ बसवा आणि गिळण्यास सोपा मऊ आहार द्या."
                                Language.TAMIL -> "வழிகாட்டல்: உணவளிக்கும்போது குழந்தையை நேராக உட்கார வைத்து மென்மையான உணவைக் கொடுக்கவும்."
                                Language.ODIA -> "ପରାମର୍ଶ: ଖାଇବାବେଳେ ଶିଶୁକୁ ସିଧା ବସାନ୍ତୁ ଓ ନରମ ଖାଦ୍ୟ ଦିଅନ୍ତୁ।"
                                Language.GUJARATI -> "માર્ગદર્શન: ખવડાવતી વખતે બાળકને સીધું બેસાડો અને નરમ સુપાચ્ય ખોરાક આપો."
                                Language.PUNJABI -> "ਸੇਧ: ਖਾਣਾ ਖੁਆਉਂਦੇ ਸਮੇਂ ਬੱਚੇ ਨੂੰ ਸਿੱਧਾ ਬਿਠਾਓ ਅਤੇ ਨਰਮ ਭੋਜਨ ਦਿਓ।"
                                Language.ENGLISH -> "Guidance: Ensure upright seated posture during feeds. Maintain smooth mastication consistency to assist oral-motor swallow reflex."
                            },
                            fontSize = 10.5.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = Color(0xFF7F8C8D)
                        )
                    }
                }
            }
        }

        // SPEECH & LANGUAGE THERAPY REFERRAL & SCREENING CARD
        item {
            val speechGuideline = SpeechTherapyGuidelines.getReferralGuidance(child.ageYears, state.currentLanguage)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2980B9).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEBF5FB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🗣️", fontSize = 15.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "స్పీచ్ థెరపీ & వికాస సూచనలు"
                                        Language.HINDI -> "स्पीच थेरेपी एवं रेफरल गाइड"
                                        Language.KANNADA -> "ಸ್ಪೀಚ್ ಥೆರಪಿ ಮತ್ತು ರೆಫರಲ್ ಮಾರ್ಗದರ್ಶಿ"
                                        Language.MARATHI -> "स्पीच थेरपी व संदर्भ मार्गदर्शक"
                                        Language.TAMIL -> "பேச்சுப் பயிற்சி & பரிந்துரை வழிகாட்டி"
                                        Language.ODIA -> "ସ୍ପିଚ୍ ଥେରାପି ଓ ରେଫରାଲ୍ ଗାଇଡ୍"
                                        Language.GUJARATI -> "સ્પીચ થેરાપી અને રેફરલ માર્ગદર્શિકા"
                                        Language.PUNJABI -> "ਸਪੀਚ ਥੈਰੇਪੀ ਤੇ ਰੈਫਰਲ ਗਾਈਡ"
                                        Language.ENGLISH -> "Speech Therapy Referral Screener"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4F72)
                                )
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "RBSK / DEIC ముందస్తు గుర్తింపు ప్రోటోకాల్"
                                        Language.HINDI -> "RBSK / DEIC प्रारंभिक पहचान प्रोटोकॉल"
                                        Language.KANNADA -> "RBSK / DEIC ಆರಂಭಿಕ ಗುರುತಿಸುವಿಕೆ"
                                        Language.MARATHI -> "RBSK / DEIC प्राथमिक ओळख प्रोटोकॉल"
                                        Language.TAMIL -> "RBSK / DEIC ஆரம்பகட்ட அடையாள நெறிமுறை"
                                        Language.ODIA -> "RBSK / DEIC ପ୍ରାରମ୍ଭିକ ଚିହ୍ନଟ ପ୍ରୋଟୋକଲ୍"
                                        Language.GUJARATI -> "RBSK / DEIC પ્રારંભિક ઓળખ પ્રોટોકોલ"
                                        Language.PUNJABI -> "RBSK / DEIC ਸ਼ੁਰੂਆਤੀ ਪਛਾਣ ਪ੍ਰੋਟੋਕੋਲ"
                                        Language.ENGLISH -> "Official RBSK / DEIC Early Identification"
                                    },
                                    fontSize = 10.sp,
                                    color = Color(0xFF2980B9)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { isSpeechGuidelinesExpanded = !isSpeechGuidelinesExpanded },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isSpeechGuidelinesExpanded) {
                                    when (state.currentLanguage) {
                                        Language.TELUGU -> "మూసివేయి"
                                        Language.HINDI -> "बंद करें"
                                        Language.KANNADA -> "ಮರೆಮಾಡಿ"
                                        Language.MARATHI -> "लपवा"
                                        Language.TAMIL -> "மறை"
                                        Language.ODIA -> "ଲୁଚାନ୍ତୁ"
                                        Language.GUJARATI -> "છુપાવો"
                                        Language.PUNJABI -> "ਲੁਕਾਓ"
                                        Language.ENGLISH -> "Hide"
                                    }
                                } else {
                                    when (state.currentLanguage) {
                                        Language.TELUGU -> "చూడండి"
                                        Language.HINDI -> "देखें"
                                        Language.KANNADA -> "ನೋಡಿ"
                                        Language.MARATHI -> "पहा"
                                        Language.TAMIL -> "பார்"
                                        Language.ODIA -> "ଦେଖନ୍ତୁ"
                                        Language.GUJARATI -> "જુઓ"
                                        Language.PUNJABI -> "ਦੇਖੋ"
                                        Language.ENGLISH -> "Review"
                                    }
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Summary Banner: When to Refer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEBF5FB))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = when (state.currentLanguage) {
                                    Language.TELUGU -> "ఎప్పుడు స్పీచ్ థెరపీ అవసరం? (${child.ageYears} ఏళ్ళు):"
                                    Language.HINDI -> "कब स्पीच थेरेपी की आवश्यकता होती है? (${child.ageYears} वर्ष):"
                                    Language.KANNADA -> "ಸ್ಪೀಚ್ ಥೆರಪಿ ಯಾವಾಗ ಅಗತ್ಯ? (${child.ageYears} ವರ್ಷ):"
                                    Language.MARATHI -> "स्पीच थेरपी केव्हा आवश्यक आहे? (${child.ageYears} वर्षे):"
                                    Language.TAMIL -> "பேச்சுப் பயிற்சி எப்போது தேவை? (${child.ageYears} வயது):"
                                    Language.ODIA -> "ସ୍ପିଚ୍ ଥେରାପି କେବେ ଆବଶ୍ୟକ? (${child.ageYears} ବର୍ଷ):"
                                    Language.GUJARATI -> "સ્પીચ થેરાપી ક્યારે જરૂરી છે? (${child.ageYears} વર્ષ):"
                                    Language.PUNJABI -> "ਸਪੀਚ ਥੈਰੇਪੀ ਕਦੋਂ ਲੋੜੀਂਦੀ ਹੈ? (${child.ageYears} ਸਾਲ):"
                                    Language.ENGLISH -> "When is Speech Therapy Required? (${child.ageYears} Years):"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B4F72)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = speechGuideline.whenToReferSummary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFF2C3E50)
                            )
                        }
                    }

                    if (isSpeechGuidelinesExpanded) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Red Flag Indicators
                        Text(
                            text = when (state.currentLanguage) {
                                Language.TELUGU -> "ప్రధాన హెచ్చరిక సంకేతాలు (Red Flags):"
                                Language.HINDI -> "प्रमुख चेतावनी संकेत (Red Flags):"
                                Language.KANNADA -> "ಪ್ರಮುಖ ಎಚ್ಚರಿಕೆ ಲಕ್ಷಣಗಳು:"
                                Language.MARATHI -> "प्रमुख धोक्याची लक्षणे:"
                                Language.TAMIL -> "முக்கிய எச்சரிக்கை அறிகுறிகள்:"
                                Language.ODIA -> "ପ୍ରମୁଖ ସତର୍କ ସଙ୍କେତ:"
                                Language.GUJARATI -> "મુખ્ય ચેતવણી સંકેતો:"
                                Language.PUNJABI -> "ਮੁੱਖ ਚੇਤਾਵਨੀ ਸੰਕੇਤ:"
                                Language.ENGLISH -> "Key Warning Red Flags (When to Escalate):"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC0392B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        speechGuideline.keyIndicators.forEach { indicator ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", fontSize = 12.sp, color = Color(0xFFC0392B), fontWeight = FontWeight.Bold)
                                Text(indicator, fontSize = 11.sp, color = Color(0xFF34495E), lineHeight = 15.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Anganwadi Action
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9E7)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "అంగన్‌వాడీ కార్యకర్త చేయవలసిన చర్య (RBSK / DEIC):"
                                        Language.HINDI -> "आंगनवाड़ी कार्यकर्ता के लिए आवश्यक कदम (RBSK / DEIC):"
                                        Language.KANNADA -> "ಅಂಗನವಾಡಿ ಕಾರ್ಯಕರ್ತೆಯ ಕ್ರಮ (RBSK / DEIC):"
                                        Language.MARATHI -> "अंगणवाडी सेविकेचे पाऊल (RBSK / DEIC):"
                                        Language.TAMIL -> "அங்கன்வாடி பணியாளர் நடவடிக்கை (RBSK / DEIC):"
                                        Language.ODIA -> "ଅଙ୍ଗନବାଡ଼ି କର୍ମୀଙ୍କ ପଦକ୍ଷେପ (RBSK / DEIC):"
                                        Language.GUJARATI -> "આંગણવાડી કાર્યકરનું પગલું (RBSK / DEIC):"
                                        Language.PUNJABI -> "ਆਂਗਨਵਾੜੀ ਵਰਕਰ ਦਾ ਕਦਮ (RBSK / DEIC):"
                                        Language.ENGLISH -> "Anganwadi Worker Action (RBSK / DEIC):"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF996515)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = speechGuideline.anganwadiAction,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color(0xFF7D6608)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Parent Home Guidance
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F6F6)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = when (state.currentLanguage) {
                                        Language.TELUGU -> "తల్లిదండ్రులకు ఇంటివద్ద సలహా:"
                                        Language.HINDI -> "माता-पिता के लिए घरेलू मार्गदर्शन:"
                                        Language.KANNADA -> "ಪೋಷಕರಿಗೆ ಮನೆಯ ಮಾರ್ಗದರ್ಶನ:"
                                        Language.MARATHI -> "पालकांसाठी घरगुती मार्गदर्शन:"
                                        Language.TAMIL -> "பெற்றோருக்கு வீட்டு வழிகாட்டல்:"
                                        Language.ODIA -> "ଅଭିଭାବକଙ୍କ ପାଇଁ ଘରୋଇ ପରାମର୍ଶ:"
                                        Language.GUJARATI -> "વાલીઓ માટે ઘરનું માર્ગદર્શન:"
                                        Language.PUNJABI -> "ਮਾਪਿਆਂ ਲਈ ਘਰੇਲੂ ਸੇਧ:"
                                        Language.ENGLISH -> "Home Responsive Interaction for Parents:"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2C3E50)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = speechGuideline.parentGuidance,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color(0xFF34495E)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggle Milestone Table
                        OutlinedButton(
                            onClick = { showAllSpeechMilestones = !showAllSpeechMilestones },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (showAllSpeechMilestones) {
                                    when (state.currentLanguage) {
                                        Language.TELUGU -> "వయస్సుల మైలురాళ్ళ పట్టికను దాచు"
                                        Language.HINDI -> "आयु-वार मील के पत्थर छिपाएं"
                                        Language.KANNADA -> "ವಯಸ್ಸಿನ ಮೈಲಿಗಲ್ಲುಗಳನ್ನು ಮರೆಮಾಡಿ"
                                        Language.MARATHI -> "वयोमानाचे टप्पे लपवा"
                                        Language.TAMIL -> "மைல்கல் அட்டவணையை மறை"
                                        Language.ODIA -> "ବୟସ ସ୍ତର ତାଲିକା ଲୁଚାନ୍ତୁ"
                                        Language.GUJARATI -> "ઉંમરના સીમાચિહ્નો છુપાવો"
                                        Language.PUNJABI -> "ਮੀਲ ਪੱਥਰ ਸੂਚੀ ਲੁਕਾਓ"
                                        Language.ENGLISH -> "Hide Age-Wise Milestones Matrix"
                                    }
                                } else {
                                    when (state.currentLanguage) {
                                        Language.TELUGU -> "1-6 ఏళ్ళ స్పీచ్ మైలురాళ్ళు & హెచ్చరికలు"
                                        Language.HINDI -> "1-6 वर्ष के स्पीच मील के पत्थर व संकेत"
                                        Language.KANNADA -> "1-6 ವರ್ಷದ ಮಾತು ಮೈಲಿಗಲ್ಲುಗಳು"
                                        Language.MARATHI -> "1-6 वर्षे वाचा टप्पे व लक्षणे"
                                        Language.TAMIL -> "1-6 வயது பேச்சு மைல்கற்கள்"
                                        Language.ODIA -> "୧-୬ ବର୍ଷ ସ୍ପିଚ୍ ମାଇଲଖୁଣ୍ଟ"
                                        Language.GUJARATI -> "1-6 વર્ષ વાણીના સીમાચિહ્નો"
                                        Language.PUNJABI -> "1-6 ਸਾਲ ਬੋਲੀ ਦੇ ਮੀਲ ਪੱਥਰ"
                                        Language.ENGLISH -> "View Full 1-6y Speech Milestones & Red Flags"
                                    }
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (showAllSpeechMilestones) {
                            val expectedLbl = when (state.currentLanguage) {
                                Language.TELUGU -> "ఆశించదగినది"
                                Language.HINDI -> "अपेक्षित"
                                Language.KANNADA -> "ನಿರೀಕ್ಷಿತ"
                                Language.MARATHI -> "अपेक्षित"
                                Language.TAMIL -> "எதிர்பார்ப்பு"
                                Language.ODIA -> "ଆଶାକରାଯାଏ"
                                Language.GUJARATI -> "અપેક્ષિત"
                                Language.PUNJABI -> "ਉਮੀਦ"
                                Language.ENGLISH -> "Expected"
                            }
                            val redFlagLbl = when (state.currentLanguage) {
                                Language.TELUGU -> "హెచ్చరిక"
                                Language.HINDI -> "चेतावनी संकेत"
                                Language.KANNADA -> "ಎಚ್ಚರಿಕೆ"
                                Language.MARATHI -> "धोक्याचा संकेत"
                                Language.TAMIL -> "எச்சரிக்கை"
                                Language.ODIA -> "ସତର୍କ ସଙ୍କେତ"
                                Language.GUJARATI -> "ચેતવણી"
                                Language.PUNJABI -> "ਚੇਤਾਵਨੀ"
                                Language.ENGLISH -> "Red Flag"
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            SpeechTherapyGuidelines.getAgeMilestones(state.currentLanguage).forEach { milestone ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFF9F9F9))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = milestone.ageMonthsRange,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B4F72)
                                    )
                                    Text(
                                        text = "$expectedLbl: ${milestone.expectedMilestone}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF27AE60)
                                    )
                                    Text(
                                        text = "$redFlagLbl: ${milestone.redFlagIndicator}",
                                        fontSize = 10.sp,
                                        color = Color(0xFFC0392B),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // HERO BUTTONS ROW: "WHAT CHANGED?" + "CONNECT THE DOTS"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Button 1: WHAT CHANGED?
                Button(
                    onClick = { viewModel.openWhatChanged() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = "What Changed",
                        tint = DeepBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.btnWhatChanged,
                        color = DeepBlack,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Button 2: CONNECT THE DOTS
                Button(
                    onClick = { viewModel.openConnectTheDots() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlack),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Connect Dots",
                        tint = BrandYellowPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.btnConnectDots,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // SUGGESTED NEXT ACTION CARD with WHY?, CAMERA VERIFIER, and WORKER OVERRIDE
        if (rec != null) {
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
                            Text(
                                text = s.suggestedActionTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFD49A0E),
                                fontWeight = FontWeight.Bold
                            )

                            // WHY? Button
                            OutlinedButton(
                                onClick = { viewModel.openWhyDialog() },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = "Why",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(s.btnWhyThis, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = rec.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Duration: ${rec.durationMinutes} mins • Materials: ${rec.requiredMaterials.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = Color(0xFF27AE60),
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = s.howToConduct,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        rec.steps.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))


                        // Worker Authority Controls: USE THIS / CHANGE / SKIP
                        Text(
                            text = s.workerDecisionTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7F8C8D)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.openReObserveDialog() },
                                modifier = Modifier.weight(1.3f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(s.btnDoActivity, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { viewModel.openOverrideDialog() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(s.btnChange, fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = { viewModel.recordWorkerOverride(OverrideReason.NOT_SUITABLE_TODAY, "Skipped by worker") },
                                modifier = Modifier.weight(0.8f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(s.btnSkip, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // EXPLAIN TO PARENT BUTTON
        item {
            Button(
                onClick = { viewModel.openParentExplainDialog() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepBlack),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = "Explain to parent",
                    tint = BrandYellowPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.btnExplainParent,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        // LONGITUDINAL OBSERVATION TIMELINE WITH EXPLICIT DATES
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.timelineTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepBlack
            )
            Text(
                text = s.timelineSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 11.sp
            )
        }

        items(state.developmentHistory) { dev ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📅 ${fullDateFormat.format(Date(dev.timestampEpochMs))}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFD49A0E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )

                        if (dev.needsFollowUp) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFEF9E7))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(s.areaWorthObserving, color = Color(0xFFB7950B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dev.observationText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 13.sp,
                        color = Color(0xFF2C3E50)
                    )

                    if (!dev.rawWorkerSpeech.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Spoken: \"${dev.rawWorkerSpeech}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 11.sp,
                            color = Color(0xFF7F8C8D)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(
    label: String,
    status: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = status,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}
