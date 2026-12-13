package com.balamitra.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.balamitra.core.model.Language
import com.balamitra.domain.ChildEnrollmentVoiceParser
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class AddChildUiTexts(
    val title: String,
    val centerSubtitle: String,
    val timestampLabel: String,
    val voiceEnrollTitle: String,
    val speakBtn: String,
    val voicePrompt: String,
    val spokenPlaceholder: String,
    val autoFillBtn: String,
    val filledToastPrefix: String,
    val unclearSpeechMsg: String,
    val voiceStoppedMsg: String,
    val micPermMsg: String,
    val childNameLabel: String,
    val ageYearsLabel: String,
    val boyLabel: String,
    val girlLabel: String,
    val weightLabel: String,
    val heightLabel: String,
    val fatherLabel: String,
    val motherLabel: String,
    val wardLabel: String,
    val icdsReqTitle: String,
    val req1Local: String,
    val req2Mcp: String,
    val req3Meal: String,
    val enrollBtn: String,
    val cancelBtn: String
)

private fun addChildUiTextsFor(lang: Language): AddChildUiTexts = when (lang) {
    Language.TELUGU -> AddChildUiTexts(
        "కొత్త విద్యార్థి నమోదు", "బచ్చుపల్లి అంగన్‌వాడీ కేంద్రం", "నమోదు సమయం:",
        "వాయిస్ ద్వారా నమోదు చేయండి", "మాట్లాడు", "పిల్లవాడి పేరు, వయస్సు, బరువు చెప్పండి...",
        "ఉదా: రవి 3 ఏళ్ళు బాలుడు 12 kg తండ్రి సురేష్", "ఆటో-ఫిల్",
        "వివరాలు నింపబడ్డాయి", "మాటలు స్పష్టంగా వినబడలేదు.", "వాయిస్ ఆగిపోయింది. కింద టైప్ చేసి ఆటో-ఫిల్ నొక్కండి.",
        "వాయిస్ కోసం మైక్రోఫోన్ అనుమతి అవసరం.", "బిడ్డ పేరు", "వయస్సు (సం.)",
        "బాలుడు", "బాలిక", "బరువు (kg)", "ఎత్తు (cm)",
        "తండ్రి పేరు", "తల్లి పేరు", "గ్రామం / వార్డు",
        "అంగన్‌వాడీ చేరిక అర్హత ప్రమాణాలు (ICDS):",
        "1. బచ్చుపల్లి పరిధిలో స్థానిక నివాసం",
        "2. మాతా-శిశు సంరక్షణ / టీకాల కార్డు (MCP)",
        "3. వేడి భోజనం & రేషన్ అర్హత",
        "నమోదు చేయండి", "రద్దు"
    )
    Language.HINDI -> AddChildUiTexts(
        "नया बच्चा नामांकन", "बाचुपल्ली आंगनवाड़ी केंद्र", "पंजीकरण समय:",
        "आवाज़ से बच्चा दर्ज करें", "बोलें", "बच्चे का नाम, उम्र, वजन बोलें...",
        "उदा: रवि 3 साल लड़का 12 kg पिता सुरेश", "ऑटो-भरें",
        "विवरण भर गया", "आवाज़ साफ सुनाई नहीं दी।", "वॉइस बंद हुआ। नीचे टाइप करके भरें।",
        "वॉइस इनपुट के लिए माइक अनुमति आवश्यक है।", "बच्चे का नाम", "उम्र (वर्ष)",
        "लड़का", "लड़की", "वजन (kg)", "ऊंचाई (cm)",
        "पिता का नाम", "माता का नाम", "गाँव / वार्ड",
        "आंगनवाड़ी प्रवेश पात्रता जांच (ICDS):",
        "1. क्षेत्र का स्थानीय निवासी",
        "2. मातृ-शिशु सुरक्षा कार्ड (MCP) उपलब्ध",
        "3. गर्म पका भोजन एवं राशन पात्र",
        "नामांकन करें", "रद्द करें"
    )
    Language.KANNADA -> AddChildUiTexts(
        "ಹೊಸ ಮಗುವಿನ ನೋಂದಣಿ", "ಬಾಚುಪಲ್ಲಿ ಅಂಗನವಾಡಿ ಕೇಂದ್ರ", "ನೋಂದಣಿ ಸಮಯ:",
        "ಧ್ವನಿ ಮೂಲಕ ನೋಂದಾಯಿಸಿ", "ಮಾತನಾಡಿ", "ಮಗುವಿನ ಹೆಸರು, ವಯಸ್ಸು, ತೂಕ ಹೇಳಿ...",
        "ಉದಾ: ರವಿ 3 ವರ್ಷ ಹುಡುಗ 12 kg ತಂದೆ ಸುರೇಶ್", "ಸ್ವಯಂ ತುಂಬಿಸಿ",
        "ವಿವರಗಳನ್ನು ತುಂಬಲಾಗಿದೆ", "ಮಾತು ಸ್ಪಷ್ಟವಾಗಿ ಕೇಳಿಸಲಿಲ್ಲ.", "ಧ್ವನಿ ನಿಂತಿದೆ. ಕೆಳಗೆ ಟೈಪ್ ಮಾಡಿ ತುಂಬಿಸಿ.",
        "ಮೈಕ್ರೋಫೋನ್ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.", "ಮಗುವಿನ ಹೆಸರು", "ವಯಸ್ಸು (ವರ್ಷ)",
        "ಹುಡುಗ", "ಹುಡುಗಿ", "ತೂಕ (kg)", "ಎತ್ತರ (cm)",
        "ತಂದೆಯ ಹೆಸರು", "ತಾಯಿಯ ಹೆಸರು", "ಗ್ರಾಮ / ವಾರ್ಡ್",
        "ಅಂಗನವಾಡಿ ಸೇರ್ಪಡೆ ಅರ್ಹತೆ (ICDS):",
        "1. ಸ್ಥಳೀಯ ವ್ಯಾಪ್ತಿಯ ನಿವಾಸಿ",
        "2. ತಾಯಿ-ಮಗು ರಕ್ಷಣಾ ಕಾರ್ಡ್ (MCP) ಲಭ್ಯ",
        "3. ಬಿಸಿ ಊಟ ಮತ್ತು ಪಡಿತರ ಅರ್ಹತೆ",
        "ನೋಂದಾಯಿಸಿ", "ರದ್ದು"
    )
    Language.MARATHI -> AddChildUiTexts(
        "नवीन बाल नोंदणी", "बाचुपल्ली अंगणवाडी केंद्र", "नोंदणी वेळ:",
        "आवाजातून नोंदणी करा", "बोला", "मुलाचे नाव, वय, वजन सांगा...",
        "उदा: रवी 3 वर्षे मुलगा 12 kg वडील सुरेश", "ऑटो-भरा",
        "माहिती भरली", "आवाज स्पष्ट ऐकू आला नाही.", "व्हॉइस थांबले. खाली टाइप करून भरा.",
        "व्हॉइससाठी माइक परवानगी आवश्यक आहे.", "मुलाचे नाव", "वय (वर्षे)",
        "मुलगा", "मुलगी", "वजन (kg)", "उंची (cm)",
        "वडिलांचे नाव", "आईचे नाव", "गाव / वॉर्ड",
        "अंगणवाडी प्रवेश पात्रता (ICDS):",
        "1. स्थानिक कार्यक्षेत्रातील रहिवासी",
        "2. माता-बाल संरक्षण कार्ड (MCP) उपलब्ध",
        "3. गरम आहार व शिधा पात्र",
        "नोंदणी करा", "रद्द करा"
    )
    Language.TAMIL -> AddChildUiTexts(
        "புதிய குழந்தை சேர்க்கை", "பச்சுபள்ளி அங்கன்வாடி மையம்", "பதிவு நேரம்:",
        "குரல் வழிப் பதிவு", "பேசு", "குழந்தை பெயர், வயது, எடையைச் சொல்லவும்...",
        "எ.கா: ரவி 3 வயது சிறுவன் 12 kg தந்தை சுரேஷ்", "தானாக நிரப்பு",
        "விவரங்கள் நிரப்பப்பட்டன", "குரல் தெளிவாகக் கேட்கவில்லை.", "குரல் நின்றது. கீழே தட்டச்சு செய்க.",
        "மைக் அனுமதி தேவை.", "குழந்தையின் பெயர்", "வயது (ஆண்டு)",
        "சிறுவன்", "சிறுமி", "எடை (kg)", "உயரம் (cm)",
        "தந்தை பெயர்", "தாய் பெயர்", "கிராமம் / வார்டு",
        "அங்கன்வாடி சேர்க்கை தகுதி (ICDS):",
        "1. உள்ளூர் பகுதி குடியிருப்பாளர்",
        "2. தாய்-சேய் பாதுகாப்பு அட்டை (MCP)",
        "3. சூடான உணவு மற்றும் ரேஷன் தகுதி",
        "சேர்க்கவும்", "ரத்து"
    )
    Language.ODIA -> AddChildUiTexts(
        "ନୂଆ ଶିଶୁ ପଞ୍ଜୀକରଣ", "ବାଚୁପଲ୍ଲୀ ଅଙ୍ଗନବାଡ଼ି କେନ୍ଦ୍ର", "ପଞ୍ଜୀକରଣ ସମୟ:",
        "ଭଏସ୍ ଦ୍ୱାରା ପଞ୍ଜୀକରଣ", "କୁହନ୍ତୁ", "ଶିଶୁର ନାମ, ବୟସ, ଓଜନ କୁହନ୍ତୁ...",
        "ଉଦା: ରବି 3 ବର୍ଷ ପୁଅ 12 kg ବାପା ସୁରେଶ", "ଅଟୋ-ଭରନ୍ତୁ",
        "ତଥ୍ୟ ଭରାଗଲା", "କଥା ସ୍ପଷ୍ଟ ଶୁଣାଗଲା ନାହିଁ।", "ଭଏସ୍ ବନ୍ଦ ହେଲା। ତଳେ ଟାଇପ୍ କରନ୍ତୁ।",
        "ମାଇକ୍ରୋଫୋନ୍ ଅନୁମତି ଆବଶ୍ୟକ।", "ଶିଶୁର ନାମ", "ବୟସ (ବର୍ଷ)",
        "ପୁଅ", "ଝିଅ", "ଓଜନ (kg)", "ଉଚ୍ଚତା (cm)",
        "ବାପାଙ୍କ ନାମ", "ମାଆଙ୍କ ନାମ", "ଗ୍ରାମ / ୱାର୍ଡ",
        "ଅଙ୍ଗନବାଡ଼ି ଯୋଗଦାନ ଯୋଗ୍ୟତା (ICDS):",
        "1. ସ୍ଥାନୀୟ ଅଞ୍ଚଳର ବାସିନ୍ଦା",
        "2. ମାତୃ-ଶିଶୁ ସୁରକ୍ଷା କାର୍ଡ (MCP)",
        "3. ଗରମ ରନ୍ଧା ଖାଦ୍ୟ ଓ ରାସନ ଯୋଗ୍ୟ",
        "ପଞ୍ଜୀକରଣ କରନ୍ତୁ", "ବାତିଲ୍"
    )
    Language.GUJARATI -> AddChildUiTexts(
        "નવું બાળક નોંધણી", "બાચુપલ્લી આંગણવાડી કેન્દ્ર", "નોંધણી સમય:",
        "વૉઇસ દ્વારા નોંધણી", "બોલો", "બાળકનું નામ, ઉંમર, વજન બોલો...",
        "દા.ત: રવિ 3 વર્ષ છોકરો 12 kg પિતા સુરેશ", "ઓટો-ભરો",
        "વિગતો ભરાઈ ગઈ", "અવાજ સ્પષ્ટ સંભળાયો નહીં.", "વૉઇસ બંધ થયું. નીચે ટાઇપ કરો.",
        "માઇક્રોફોન પરવાનગી જરૂરી છે.", "બાળકનું નામ", "ઉંમર (વર્ષ)",
        "છોકરો", "છોકરી", "વજન (kg)", "ઊંચાઈ (cm)",
        "પિતાનું નામ", "માતાનું નામ", "ગામ / વોર્ડ",
        "આંગણવાડી પ્રવેશ પાત્રતા (ICDS):",
        "1. સ્થાનિક વિસ્તારના રહેવાસી",
        "2. માતા-બાળ સુરક્ષા કાર્ડ (MCP) ઉપલબ્ધ",
        "3. ગરમ ભોજન અને રાશન પાત્ર",
        "નોંધણી કરો", "રદ કરો"
    )
    Language.PUNJABI -> AddChildUiTexts(
        "ਨਵੇਂ ਬੱਚੇ ਦੀ ਰਜਿਸਟ੍ਰੇਸ਼ਨ", "ਬਾਚੁਪੱਲੀ ਆਂਗਨਵਾੜੀ ਕੇਂਦਰ", "ਦਰਜ ਕਰਨ ਦਾ ਸਮਾਂ:",
        "ਵੌਇਸ ਰਾਹੀਂ ਦਰਜ ਕਰੋ", "ਬੋਲੋ", "ਬੱਚੇ ਦਾ ਨਾਮ, ਉਮਰ, ਭਾਰ ਬੋਲੋ...",
        "ਜਿਵੇਂ: ਰਵੀ 3 ਸਾਲ ਮੁੰਡਾ 12 kg ਪਿਤਾ ਸੁਰੇਸ਼", "ਆਟੋ-ਭਰੋ",
        "ਵੇਰਵੇ ਭਰੇ ਗਏ", "ਆਵਾਜ਼ ਸਾਫ਼ ਨਹੀਂ ਸੁਣੀ।", "ਵੌਇਸ ਬੰਦ ਹੋਇਆ। ਹੇਠਾਂ ਟਾਈਪ ਕਰੋ।",
        "ਮਾਈਕ ਦੀ ਇਜਾਜ਼ਤ ਲੋੜੀਂਦੀ ਹੈ।", "ਬੱਚੇ ਦਾ ਨਾਮ", "ਉਮਰ (ਸਾਲ)",
        "ਮੁੰਡਾ", "ਕੁੜੀ", "ਭਾਰ (kg)", "ਕੱਦ (cm)",
        "ਪਿਤਾ ਦਾ ਨਾਮ", "ਮਾਂ ਦਾ ਨਾਮ", "ਪਿੰਡ / ਵਾਰਡ",
        "ਆਂਗਨਵਾੜੀ ਦਾਖਲਾ ਯੋਗਤਾ (ICDS):",
        "1. ਸਥਾਨਕ ਖੇਤਰ ਦਾ ਵਸਨੀਕ",
        "2. ਮਾਂ-ਬੱਚਾ ਸੁਰੱਖਿਆ ਕਾਰਡ (MCP) ਉਪਲਬਧ",
        "3. ਗਰਮ ਭੋਜਨ ਤੇ ਰਾਸ਼ਨ ਯੋਗ",
        "ਦਰਜ ਕਰੋ", "ਰੱਦ ਕਰੋ"
    )
    Language.ENGLISH -> AddChildUiTexts(
        "New Child Enrollment", "Bachupally Anganwadi Center", "Timestamp:",
        "Voice-Assisted Enrollment", "Speak", "Say child's name, age, weight...",
        "Ex: Ravi 3 yrs boy 12 kg father Suresh", "Auto-Fill",
        "Fields populated", "Speech unclear. Please retry.", "Voice cancelled. Use Auto-Fill below.",
        "Microphone permission required for voice input.", "Child Name", "Age (Yrs)",
        "Boy", "Girl", "Weight (kg)", "Height (cm)",
        "Father's Name", "Mother's Name", "Village / Ward",
        "ICDS Joining Requirements Checklist:",
        "1. Local Catchment Resident",
        "2. Maternal & Child Protection Card (MCP) Available",
        "3. Eligible for Hot Meal & Take-Home Ration",
        "Enroll Child", "Cancel"
    )
}

@Composable
fun AddChildDialog(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel
) {
    if (!state.isAddChildDialogOpen) return

    val context = LocalContext.current
    val lang = state.currentLanguage
    val ui = addChildUiTextsFor(lang)

    val realTimeFormatted = remember {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.forLanguageTag(lang.localeTag))
        sdf.format(Date())
    }

    var name by remember { mutableStateOf("") }
    var ageYearsText by remember { mutableStateOf("3") }
    var gender by remember { mutableStateOf("M") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var villageWard by remember { mutableStateOf("Bachupally Ward-1") }
    var weightKgText by remember { mutableStateOf("12.5") }
    var heightCmText by remember { mutableStateOf("92.0") }
    var baselineNotes by remember { mutableStateOf("") }
    var recognizedSpokenText by remember { mutableStateOf("") }

    var residentInCatchment by remember { mutableStateOf(true) }
    var mcpCardAvailable by remember { mutableStateOf(true) }
    var eligibleForMealRation by remember { mutableStateOf(true) }

    fun parseVoiceToEnrollment(spoken: String) {
        val clean = spoken.trim()
        recognizedSpokenText = clean
        baselineNotes = clean

        val parsed = ChildEnrollmentVoiceParser.parse(clean)
        parsed.name?.let { name = it }
        parsed.ageYears?.let { ageYearsText = it.toString() }
        gender = parsed.gender
        parsed.weightKg?.let { weightKgText = it.toString() }
        parsed.heightCm?.let { heightCmText = it.toString() }
        parsed.fatherName?.let { fatherName = it }
        parsed.motherName?.let { motherName = it }
        parsed.villageWard?.let { villageWard = it }

        val displayInfo = buildString {
            append("${ui.filledToastPrefix}: ")
            if (name.isNotBlank()) append("$name • ")
            append("$ageYearsText ($gender)")
            if (weightKgText.isNotBlank()) append(" • $weightKgText kg")
        }
        Toast.makeText(context, displayInfo, Toast.LENGTH_LONG).show()
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                parseVoiceToEnrollment(spoken)
            } else {
                Toast.makeText(context, ui.unclearSpeechMsg, Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, ui.voiceStoppedMsg, Toast.LENGTH_SHORT).show()
        }
    }

    fun launchSpeechIntent() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang.localeTag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra("android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES", arrayOf(lang.localeTag, "en-IN"))
            putExtra(RecognizerIntent.EXTRA_PROMPT, ui.voicePrompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Voice unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchSpeechIntent()
        } else {
            Toast.makeText(context, ui.micPermMsg, Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerVoiceInput() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            launchSpeechIntent()
        }
    }

    Dialog(
        onDismissRequest = { viewModel.closeAddChildDialog() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .clip(RoundedCornerShape(20.dp)),
                color = Color.White,
                shadowElevation = 10.dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 1. Pinned Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(BrandYellowPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.ChildCare, contentDescription = null, tint = DeepBlack, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(ui.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                    Text(ui.centerSubtitle, fontSize = 11.sp, color = Color(0xFF555555))
                                }
                            }

                            IconButton(onClick = { viewModel.closeAddChildDialog() }) {
                                Icon(Icons.Default.Close, contentDescription = ui.cancelBtn, tint = DeepBlack)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFDF5)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BrandYellowPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ui.timestampLabel, fontSize = 10.5.sp, color = Color(0xFF555555), fontWeight = FontWeight.Medium)
                                Text(realTimeFormatted, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

                    // 2. Scrollable Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.Mic, contentDescription = null, tint = DeepBlack, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(ui.voiceEnrollTitle, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                    }

                                    Button(
                                        onClick = { triggerVoiceInput() },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Mic, contentDescription = null, tint = DeepBlack, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(ui.speakBtn, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = recognizedSpokenText,
                                        onValueChange = { recognizedSpokenText = it },
                                        placeholder = { Text(ui.spokenPlaceholder, fontSize = 10.5.sp, color = Color(0xFF888888)) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = {
                                            if (recognizedSpokenText.isNotBlank()) {
                                                parseVoiceToEnrollment(recognizedSpokenText)
                                            } else {
                                                triggerVoiceInput()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = DeepBlack, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(ui.autoFillBtn, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(ui.childNameLabel) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ageYearsText,
                                onValueChange = { ageYearsText = it },
                                label = { Text(ui.ageYearsLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (gender == "M") BrandYellowPrimary else Color(0xFFF1F5F9))
                                        .clickable { gender = "M" }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(ui.boyLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (gender == "F") BrandYellowPrimary else Color(0xFFF1F5F9))
                                        .clickable { gender = "F" }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(ui.girlLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = weightKgText,
                                onValueChange = { weightKgText = it },
                                label = { Text(ui.weightLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = heightCmText,
                                onValueChange = { heightCmText = it },
                                label = { Text(ui.heightLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = fatherName,
                            onValueChange = { fatherName = it },
                            label = { Text(ui.fatherLabel) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = motherName,
                            onValueChange = { motherName = it },
                            label = { Text(ui.motherLabel) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = villageWard,
                            onValueChange = { villageWard = it },
                            label = { Text(ui.wardLabel) },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(ui.icdsReqTitle, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                        Spacer(modifier = Modifier.height(6.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = residentInCatchment, onCheckedChange = { residentInCatchment = it })
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(ui.req1Local, fontSize = 11.sp, color = DeepBlack)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = mcpCardAvailable, onCheckedChange = { mcpCardAvailable = it })
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(ui.req2Mcp, fontSize = 11.sp, color = DeepBlack)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = eligibleForMealRation, onCheckedChange = { eligibleForMealRation = it })
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(ui.req3Meal, fontSize = 11.sp, color = DeepBlack)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

                    Surface(color = Color(0xFFF8FAFC), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val parsedAge = ageYearsText.toIntOrNull() ?: 3
                                    val parsedWeight = weightKgText.toDoubleOrNull()
                                    val parsedHeight = heightCmText.toDoubleOrNull()
                                    val finalName = if (name.isNotBlank()) name else "Child Student"
                                    viewModel.registerChild(
                                        name = finalName,
                                        ageYears = parsedAge,
                                        gender = gender,
                                        fatherName = fatherName,
                                        motherName = motherName,
                                        villageWard = villageWard,
                                        weightKg = parsedWeight,
                                        heightCm = parsedHeight,
                                        notes = baselineNotes
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ui.enrollBtn, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.closeAddChildDialog() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.7f)
                                    .height(48.dp)
                            ) {
                                Text(ui.cancelBtn, color = DeepBlack, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
