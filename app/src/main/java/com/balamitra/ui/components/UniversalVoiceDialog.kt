package com.balamitra.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.model.Language
import com.balamitra.core.model.StructuredObservationDraft
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

private data class VoiceUiTexts(
    val fallbackTitle: String,
    val fallbackHint: String,
    val typeFieldLabel: String,
    val runBtn: String,
    val closeBtn: String,
    val listeningPrefix: String,
    val speakNowHint: String,
    val stopBtn: String,
    val attendanceConfirmTitle: String,
    val noPhotoNeededNote: String,
    val presentLabel: String,
    val absentLabel: String,
    val confirmBtn: String,
    val cancelBtn: String,
    val childLabel: String,
    val weightKgLabel: String,
    val heightCmLabel: String,
    val mealLabel: String,
    val milestoneLabel: String
)

private fun voiceUiTextsFor(lang: Language): VoiceUiTexts = when (lang) {
    Language.TELUGU -> VoiceUiTexts(
        fallbackTitle = "టైప్ కమాండ్ (లాంగ్-ప్రెస్ ఫాల్‌బ్యాక్)",
        fallbackHint = "సాధారణ మాట్లాడేందుకు మైక్‌పై ఒకసారి నొక్కండి. ఇక్కడ టైప్ చేయవచ్చు.",
        typeFieldLabel = "ఆదేశం లేదా గమనిక టైప్ చేయండి",
        runBtn = "నడుపు",
        closeBtn = "మూసివేయి",
        listeningPrefix = "వింటోంది",
        speakNowHint = "ఇప్పుడు మాట్లాడండి...",
        stopBtn = "ఆపు",
        attendanceConfirmTitle = "హాజరు నమోదు చేయాలా?",
        noPhotoNeededNote = "వాయిస్ హాజరు కోసం ఫోటో లేదా సమ్మతి అవసరం లేదు — వెంటనే సేవ్ అవుతుంది.",
        presentLabel = "హాజరు",
        absentLabel = "గైర్హాజరు",
        confirmBtn = "నిర్ధారించు",
        cancelBtn = "రద్దు",
        childLabel = "బిడ్డ:",
        weightKgLabel = "బరువు (kg)",
        heightCmLabel = "ఎత్తు (cm)",
        mealLabel = "భోజనం / పోషణ",
        milestoneLabel = "గమనిక / మైలురాయి"
    )
    Language.HINDI -> VoiceUiTexts(
        fallbackTitle = "कमांड टाइप करें (लॉन्ग-प्रेस विकल्प)",
        fallbackHint = "बोलने के लिए माइक को एक बार दबाएं। यहाँ टाइप करके चलाएं।",
        typeFieldLabel = "कमांड या अवलोकन टाइप करें",
        runBtn = "चलाएं",
        closeBtn = "बंद करें",
        listeningPrefix = "सुन रहा है",
        speakNowHint = "अब बोलें...",
        stopBtn = "रोकें",
        attendanceConfirmTitle = "क्या उपस्थिति दर्ज करें?",
        noPhotoNeededNote = "वॉइस उपस्थिति के लिए फोटो या सहमति अनिवार्य नहीं है — तुरंत सहेजा जाएगा।",
        presentLabel = "उपस्थित",
        absentLabel = "अनुपस्थित",
        confirmBtn = "पुष्टि करें",
        cancelBtn = "रद्द करें",
        childLabel = "बच्चा:",
        weightKgLabel = "वजन (kg)",
        heightCmLabel = "ऊंचाई (cm)",
        mealLabel = "भोजन / पोषण",
        milestoneLabel = "अवलोकन / मील का पत्थर"
    )
    Language.KANNADA -> VoiceUiTexts(
        fallbackTitle = "ಕಮಾಂಡ್ ಟೈಪ್ ಮಾಡಿ (ಲಾಂಗ್-ಪ್ರೆಸ್)",
        fallbackHint = "ಮಾತನಾಡಲು ಮೈಕ್ ಅನ್ನು ಒಮ್ಮೆ ಒತ್ತಿ. ಇಲ್ಲಿ ಟೈಪ್ ಮಾಡಬಹುದು.",
        typeFieldLabel = "ಆದೇಶ ಅಥವಾ ಮಾಹಿತಿ ಟೈಪ್ ಮಾಡಿ",
        runBtn = "ಚಲಾಯಿಸಿ",
        closeBtn = "ಮುಚ್ಚಿ",
        listeningPrefix = "ಆಲಿಸುತ್ತಿದೆ",
        speakNowHint = "ಈಗ ಮಾತನಾಡಿ...",
        stopBtn = "ನಿಲ್ಲಿಸಿ",
        attendanceConfirmTitle = "ಹಾಜರಾತಿ ದಾಖಲಿಸಬೇಕೇ?",
        noPhotoNeededNote = "ಧ್ವನಿ ಹಾಜರಾತಿಗೆ ಫೋಟೋ ಅಥವಾ ಸಮ್ಮತಿ ಕಡ್ಡಾಯವಲ್ಲ — ತಕ್ಷಣ ಉಳಿಸಲಾಗುತ್ತದೆ.",
        presentLabel = "ಹಾಜರು",
        absentLabel = "ಗೈರು",
        confirmBtn = "ದೃಢೀಕರಿಸಿ",
        cancelBtn = "ರದ್ದು",
        childLabel = "ಮಗು:",
        weightKgLabel = "ತೂಕ (kg)",
        heightCmLabel = "ಎತ್ತರ (cm)",
        mealLabel = "ಆಹಾರ / ಪೋಷಣೆ",
        milestoneLabel = "ಗಮನಿಕೆ / ಮೈಲಿಗಲ್ಲು"
    )
    Language.MARATHI -> VoiceUiTexts(
        fallbackTitle = "कमांड टाइप करा (लाँग-प्रेस पर्याय)",
        fallbackHint = "बोलण्यासाठी माइक एकदा दाबा. येथे टाइप करून चालवा.",
        typeFieldLabel = "आदेश किंवा नोंद टाइप करा",
        runBtn = "चालवा",
        closeBtn = "बंद करा",
        listeningPrefix = "ऐकत आहे",
        speakNowHint = "आता बोला...",
        stopBtn = "थांबा",
        attendanceConfirmTitle = "हजेरी नोंदवायची का?",
        noPhotoNeededNote = "व्हॉइस हजेरीसाठी फोटो किंवा संमती आवश्यक नाही — लगेच जतन होईल.",
        presentLabel = "हजर",
        absentLabel = "गैरहजर",
        confirmBtn = "निश्चित करा",
        cancelBtn = "रद्द करा",
        childLabel = "मूल:",
        weightKgLabel = "वजन (kg)",
        heightCmLabel = "उंची (cm)",
        mealLabel = "आहार / पोषण",
        milestoneLabel = "निरीक्षण / टप्पा"
    )
    Language.TAMIL -> VoiceUiTexts(
        fallbackTitle = "கட்டளை தட்டச்சு (நீண்ட அழுத்தம்)",
        fallbackHint = "பேச மைக்கை ஒருமுறை அழுத்தவும். இங்கே தட்டச்சு செய்யலாம்.",
        typeFieldLabel = "கட்டளை அல்லது குறிப்பை தட்டச்சு செய்க",
        runBtn = "இயக்கு",
        closeBtn = "மூடு",
        listeningPrefix = "கேட்கிறது",
        speakNowHint = "இப்போது பேசுங்கள்...",
        stopBtn = "நிறுத்து",
        attendanceConfirmTitle = "வருகை பதிவு செய்யவா?",
        noPhotoNeededNote = "குரல் வருகைக்கு புகைப்படம் அல்லது சம்மதம் தேவையில்லை — உடனே சேமிக்கப்படும்.",
        presentLabel = "வருகை",
        absentLabel = "இல்லை",
        confirmBtn = "உறுதி செய்",
        cancelBtn = "ரத்து",
        childLabel = "குழந்தை:",
        weightKgLabel = "எடை (kg)",
        heightCmLabel = "உயரம் (cm)",
        mealLabel = "உணவு / ஊட்டச்சத்து",
        milestoneLabel = "கவனிப்பு / மைல்கல்"
    )
    Language.ODIA -> VoiceUiTexts(
        fallbackTitle = "କମାଣ୍ଡ ଟାଇପ୍ (ଲଙ୍ଗ୍-ପ୍ରେସ୍ ବିକଳ୍ପ)",
        fallbackHint = "କହିବା ପାଇଁ ମାଇକ୍ ଥରେ ଦବାନ୍ତୁ। ଏଠାରେ ଟାଇପ୍ କରି ଚଲାନ୍ତୁ।",
        typeFieldLabel = "ଆଦେଶ କିମ୍ବା ତଥ୍ୟ ଟାଇପ୍ କରନ୍ତୁ",
        runBtn = "ଚଲାନ୍ତୁ",
        closeBtn = "ବନ୍ଦ କରନ୍ତୁ",
        listeningPrefix = "ଶୁଣୁଛି",
        speakNowHint = "ଏବେ କୁହନ୍ତୁ...",
        stopBtn = "ରୋକନ୍ତୁ",
        attendanceConfirmTitle = "ଉପସ୍ଥାନ ଦାଖଲ କରିବେ କି?",
        noPhotoNeededNote = "ଭଏସ୍ ଉପସ୍ଥାନ ପାଇଁ ଫଟୋ କିମ୍ବା ସମ୍ମତି ବାଧ୍ୟତାମୂଳକ ନୁହେଁ — ତୁରନ୍ତ ସଞ୍ଚୟ ହେବ।",
        presentLabel = "ଉପସ୍ଥିତ",
        absentLabel = "ଅନୁପସ୍ଥିତ",
        confirmBtn = "ନିଶ୍ଚିତ କରନ୍ତୁ",
        cancelBtn = "ବାତିଲ୍",
        childLabel = "ଶିଶୁ:",
        weightKgLabel = "ଓଜନ (kg)",
        heightCmLabel = "ଉଚ୍ଚତା (cm)",
        mealLabel = "ଖାଦ୍ୟ / ପୋଷଣ",
        milestoneLabel = "ପର୍ଯ୍ୟବେକ୍ଷଣ / ମାଇଲଖୁଣ୍ଟ"
    )
    Language.GUJARATI -> VoiceUiTexts(
        fallbackTitle = "કમાન્ડ ટાઇપ કરો (લોંગ-પ્રેસ વિકલ્પ)",
        fallbackHint = "બોલવા માટે માઇક એક વાર દબાવો. અહીં ટાઇપ કરીને ચલાવો.",
        typeFieldLabel = "આદેશ અથવા નોંધ ટાઇપ કરો",
        runBtn = "ચલાવો",
        closeBtn = "બંધ કરો",
        listeningPrefix = "સાંભળે છે",
        speakNowHint = "હવે બોલો...",
        stopBtn = "રોકો",
        attendanceConfirmTitle = "હાજરી નોંધવી છે?",
        noPhotoNeededNote = "વૉઇસ હાજરી માટે ફોટો કે સંમતિ ફરજિયાત નથી — તરત સાચવાશે.",
        presentLabel = "હાજર",
        absentLabel = "ગેરહાજર",
        confirmBtn = "પુષ્ટિ કરો",
        cancelBtn = "રદ કરો",
        childLabel = "બાળક:",
        weightKgLabel = "વજન (kg)",
        heightCmLabel = "ઊંચાઈ (cm)",
        mealLabel = "ખોરાક / પોષણ",
        milestoneLabel = "નિરીક્ષણ / સીમાચિહ્ન"
    )
    Language.PUNJABI -> VoiceUiTexts(
        fallbackTitle = "ਕਮਾਂਡ ਟਾਈਪ ਕਰੋ (ਲੌਂਗ-ਪ੍ਰੈਸ ਵਿਕਲਪ)",
        fallbackHint = "ਬੋਲਣ ਲਈ ਮਾਈਕ ਨੂੰ ਇੱਕ ਵਾਰ ਦਬਾਓ। ਇੱਥੇ ਟਾਈਪ ਕਰਕੇ ਚਲਾਓ।",
        typeFieldLabel = "ਹੁਕਮ ਜਾਂ ਵੇਰਵਾ ਟਾਈਪ ਕਰੋ",
        runBtn = "ਚਲਾਓ",
        closeBtn = "ਬੰਦ ਕਰੋ",
        listeningPrefix = "ਸੁਣ ਰਿਹਾ ਹੈ",
        speakNowHint = "ਹੁਣ ਬੋਲੋ...",
        stopBtn = "ਰੋਕੋ",
        attendanceConfirmTitle = "ਹਾਜ਼ਰੀ ਦਰਜ ਕਰਨੀ ਹੈ?",
        noPhotoNeededNote = "ਵੌਇਸ ਹਾਜ਼ਰੀ ਲਈ ਫੋਟੋ ਜਾਂ ਸਹਿਮਤੀ ਲਾਜ਼ਮੀ ਨਹੀਂ — ਤੁਰੰਤ ਸੇਵ ਹੋਵੇਗੀ।",
        presentLabel = "ਹਾਜ਼ਰ",
        absentLabel = "ਗੈਰਹਾਜ਼ਰ",
        confirmBtn = "ਪੁਸ਼ਟੀ ਕਰੋ",
        cancelBtn = "ਰੱਦ ਕਰੋ",
        childLabel = "ਬੱਚਾ:",
        weightKgLabel = "ਭਾਰ (kg)",
        heightCmLabel = "ਕੱਦ (cm)",
        mealLabel = "ਭੋਜਨ / ਪੋਸ਼ਣ",
        milestoneLabel = "ਨਿਰੀਖਣ / ਮੀਲ ਪੱਥਰ"
    )
    Language.ENGLISH -> VoiceUiTexts(
        fallbackTitle = "Type Command (Long-Press Fallback)",
        fallbackHint = "Tap mic once for voice. Use this keyboard box when noisy.",
        typeFieldLabel = "Type voice command or child note",
        runBtn = "Run",
        closeBtn = "Close",
        listeningPrefix = "Listening",
        speakNowHint = "Speak now...",
        stopBtn = "Stop",
        attendanceConfirmTitle = "Confirm Attendance?",
        noPhotoNeededNote = "Photo and guardian consent are optional for voice attendance — saves directly.",
        presentLabel = "Present",
        absentLabel = "Absent",
        confirmBtn = "Confirm",
        cancelBtn = "Cancel",
        childLabel = "Child:",
        weightKgLabel = "Weight (kg)",
        heightCmLabel = "Height (cm)",
        mealLabel = "Meal / Nutrition",
        milestoneLabel = "Observation / Milestone"
    )
}

/**
 * Compact live banner shown directly over the bottom bar while single-tap voice is listening.
 */
@Composable
fun VoiceListeningBanner(
    visible: Boolean,
    language: Language,
    partialText: String,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ui = voiceUiTextsFor(language)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepBlack),
            border = BorderStroke(1.5.dp, Color(0xFF00E676)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E676).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${ui.listeningPrefix} (${language.displayName})",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676)
                    )
                    Text(
                        text = if (partialText.isNotBlank()) partialText else ui.speakNowHint,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 2
                    )
                }
                OutlinedButton(
                    onClick = onStopClick,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(ui.stopBtn, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Clean standalone Attendance Confirmation dialog triggered directly after voice recognition
 * without opening any suggestion-chip dialog. Saves directly without requiring photo/consent.
 */
@Composable
fun ConfirmVoiceAttendanceDialog(
    pending: VoiceCommandResult.MarkAttendanceConfirm,
    language: Language,
    onPresenceToggle: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ui = voiceUiTextsFor(language)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.HowToReg, contentDescription = null, tint = DeepBlack)
                Text(ui.attendanceConfirmTitle, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (pending.isPresent) Color(0xFFE8F5E9) else Color(0xFFFDEDEC))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${pending.child.name} — ${if (pending.isPresent) ui.presentLabel else ui.absentLabel}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = if (pending.isPresent) Color(0xFF1E8449) else Color(0xFFC0392B)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ui.noPhotoNeededNote,
                        fontSize = 11.5.sp,
                        color = DeepBlack.copy(alpha = 0.78f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = pending.isPresent,
                        onClick = { onPresenceToggle(true) },
                        label = { Text(ui.presentLabel, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD4EFDF))
                    )
                    FilterChip(
                        selected = !pending.isPresent,
                        onClick = { onPresenceToggle(false) },
                        label = { Text(ui.absentLabel, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFADBD8))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pending.isPresent) Color(0xFF27AE60) else Color(0xFFC0392B),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(ui.confirmBtn, fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(ui.cancelBtn) }
        }
    )
}

/**
 * Long-Press Typing Fallback Dialog (suggestions & redundant second mic removed per UX request).
 */
@Composable
fun UniversalVoiceDialog(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    onDismiss: () -> Unit
) {
    val ui = voiceUiTextsFor(state.currentLanguage)
    var commandText by remember { mutableStateOf(state.universalVoiceTranscript) }

    LaunchedEffect(state.universalVoiceTranscript) {
        if (state.universalVoiceTranscript.isNotBlank()) {
            commandText = state.universalVoiceTranscript
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = DeepBlack)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(ui.fallbackTitle, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = ui.closeBtn) }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    ui.fallbackHint,
                    fontSize = 11.5.sp,
                    color = Color(0xFF485460)
                )

                if (state.universalVoiceReply.isNotBlank()) {
                    Text(
                        text = state.universalVoiceReply,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandYellowPrimary.copy(alpha = 0.25f))
                            .padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    label = { Text(ui.typeFieldLabel) },
                    trailingIcon = {
                        IconButton(onClick = { if (commandText.isNotBlank()) viewModel.processUniversalVoiceCommand(commandText) }) {
                            Icon(Icons.Default.Send, contentDescription = ui.runBtn)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                val pending = state.pendingVoiceConfirmation
                if (pending is VoiceCommandResult.MarkAttendanceConfirm) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (pending.isPresent) Color(0xFFE8F5E9) else Color(0xFFFDEDEC))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${pending.child.name} — ${if (pending.isPresent) ui.presentLabel else ui.absentLabel}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (pending.isPresent) Color(0xFF1E8449) else Color(0xFFC0392B)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = pending.isPresent,
                                onClick = { viewModel.setPendingAttendancePresence(true) },
                                label = { Text(ui.presentLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD4EFDF))
                            )
                            FilterChip(
                                selected = !pending.isPresent,
                                onClick = { viewModel.setPendingAttendancePresence(false) },
                                label = { Text(ui.absentLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFADBD8))
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.confirmPendingVoiceAction() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (pending.isPresent) Color(0xFF27AE60) else Color(0xFFC0392B),
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(ui.confirmBtn, fontSize = 11.5.sp, color = Color.White)
                            }
                            OutlinedButton(onClick = { viewModel.dismissPendingVoiceConfirmation() }) {
                                Text(ui.cancelBtn, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (commandText.isNotBlank()) viewModel.processUniversalVoiceCommand(commandText) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) { Text(ui.runBtn, fontWeight = FontWeight.Bold, color = DeepBlack) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(ui.closeBtn) } }
    )
}

@Composable
fun DirectVoiceSaveDialog(
    draft: StructuredObservationDraft,
    spokenText: String,
    state: BalamitraUiState,
    onSave: (StructuredObservationDraft) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = state.currentLanguage
    val ui = voiceUiTextsFor(lang)
    var selectedChild by remember(draft, state.children) {
        mutableStateOf(
            state.children.find { it.id == draft.childId || it.name.equals(draft.childName, ignoreCase = true) }
                ?: state.selectedChild
                ?: state.children.firstOrNull()
        )
    }
    var childMenuOpen by remember { mutableStateOf(false) }
    var weightText by remember(draft) { mutableStateOf(draft.weightKg?.toString() ?: "") }
    var heightText by remember(draft) { mutableStateOf(draft.heightCm?.toString() ?: "") }
    var nutritionText by remember(draft) { mutableStateOf(draft.foodsObserved.joinToString(", ")) }
    var devText by remember(draft) { mutableStateOf(draft.developmentObservations.joinToString("; ")) }

    val titleText = when (lang) {
        Language.TELUGU -> "వివరాలను సేవ్ చేయాలా?"
        Language.HINDI -> "क्या विवरण सहेजें?"
        Language.KANNADA -> "ವಿವರಗಳನ್ನು ಉಳಿಸಬೇಕೇ?"
        Language.MARATHI -> "तपशील जतन करायचा का?"
        Language.TAMIL -> "விவரங்களைச் சேமிக்கவா?"
        Language.ODIA -> "ବିବରଣୀ ସଞ୍ଚୟ କରିବେ କି?"
        Language.GUJARATI -> "વિગતો સાચવવી છે?"
        Language.PUNJABI -> "ਕੀ ਵੇਰਵੇ ਸੇਵ ਕਰਨੇ ਹਨ?"
        Language.ENGLISH -> "Save Updated Details?"
    }
    val saveLabel = when (lang) {
        Language.TELUGU -> "సేవ్ చేయండి"
        Language.HINDI -> "सहेजें"
        Language.KANNADA -> "ಉಳಿಸಿ"
        Language.MARATHI -> "जतन करा"
        Language.TAMIL -> "சேமி"
        Language.ODIA -> "ସଞ୍ଚୟ କରନ୍ତୁ"
        Language.GUJARATI -> "સાચવો"
        Language.PUNJABI -> "ਸੇਵ ਕਰੋ"
        Language.ENGLISH -> "Save"
    }
    val cancelLabel = when (lang) {
        Language.TELUGU -> "వద్దు / రద్దు"
        Language.HINDI -> "रद्द करें"
        Language.KANNADA -> "ಬೇಡ / ರದ್ದು"
        Language.MARATHI -> "नको / रद्द"
        Language.TAMIL -> "வேண்டாம் / ரத்து"
        Language.ODIA -> "ବାତିଲ୍"
        Language.GUJARATI -> "રદ કરો"
        Language.PUNJABI -> "ਰੱਦ ਕਰੋ"
        Language.ENGLISH -> "Don't Save"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleText, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (spokenText.isNotBlank()) {
                    Text(
                        "\"$spokenText\"",
                        fontSize = 11.5.sp,
                        color = Color(0xFF485460),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF4F0E7))
                            .padding(8.dp)
                    )
                }

                // Child selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(ui.childLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Box {
                        OutlinedButton(onClick = { childMenuOpen = true }) {
                            Text(selectedChild?.name ?: draft.childName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        DropdownMenu(expanded = childMenuOpen, onDismissRequest = { childMenuOpen = false }) {
                            state.children.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.name} (${ExtendedStrings.ageLabel(lang, c.ageMonths, c.ageYears)})") },
                                    onClick = {
                                        selectedChild = c
                                        childMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text(ui.weightKgLabel) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text(ui.heightCmLabel) },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = nutritionText,
                    onValueChange = { nutritionText = it },
                    label = { Text(ui.mealLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = devText,
                    onValueChange = { devText = it },
                    label = { Text(ui.milestoneLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = selectedChild
                    onSave(
                        draft.copy(
                            childId = target?.id ?: draft.childId,
                            childName = target?.name ?: draft.childName,
                            weightKg = weightText.toDoubleOrNull(),
                            heightCm = heightText.toDoubleOrNull(),
                            foodsObserved = nutritionText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            developmentObservations = devText.split(";").map { it.trim() }.filter { it.isNotBlank() }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(saveLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text(cancelLabel) }
        }
    )
}
