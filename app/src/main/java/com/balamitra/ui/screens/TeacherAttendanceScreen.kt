package com.balamitra.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.model.Language
import com.balamitra.data.local.ChildEntity
import com.balamitra.domain.biometric.MatchStatus
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

private data class TeacherUiStrings(
    val subtitle: String,
    val optionalBannerTitle: String,
    val optionalBannerDesc: String,
    val todayAttendance: String,
    val presentLabel: String,
    val absentLabel: String,
    val templatesEnrolled: String,
    val studentsSuffix: String,
    val facialScansLabel: String,
    val monthlyLoggedLabel: String,
    val scanTitle: String,
    val scanDesc: String,
    val openCameraBtn: String,
    val scanResultsTitle: String,
    val uncertainPrefix: String,
    val verifyManualHint: String,
    val verifyBtn: String,
    val unidentifiedPrefix: String,
    val faceWord: String,
    val rosterTitle: String,
    val enrolledWithGuardian: String,
    val enrolledChildOnly: String,
    val manualVoiceReady: String,
    val enrollFaceBtn: String,
    val withdrawContentDesc: String,
    val dialogTitlePrefix: String,
    val dialogPrivacyDesc: String,
    val guardianNameLabel: String,
    val consentCheckboxLabel: String,
    val captureGuardianBtn: String,
    val retakeGuardianBtn: String,
    val captureChildBtn: String,
    val retakeChildBtn: String,
    val saveTemplateBtn: String,
    val cancelBtn: String
)

private fun teacherUiStringsFor(lang: Language): TeacherUiStrings = when (lang) {
    Language.TELUGU -> TeacherUiStrings(
        subtitle = "పరికరంలో ఎన్‌క్రిప్ట్ చేయబడిన ముఖ నమూనాలు • వాయిస్ & మాన్యువల్ హాజరు ఎప్పుడైనా అందుబాటులో",
        optionalBannerTitle = "ఫోటో & సమ్మతి పూర్తిగా ఐచ్ఛికం",
        optionalBannerDesc = "ఫోటో లేకుండానే మాన్యువల్ మరియు వాయిస్ హాజరు నేరుగా సేవ్ అవుతుంది.",
        todayAttendance = "నేటి హాజరు",
        presentLabel = "హాజరు",
        absentLabel = "గైర్హాజరు",
        templatesEnrolled = "నమోదైన ముఖాలు",
        studentsSuffix = "మంది పిల్లలు",
        facialScansLabel = "నేటి ఫేస్ స్కాన్లు",
        monthlyLoggedLabel = "నెలవారీ నమోదులు",
        scanTitle = "ఆటో-హాజరు కోసం విద్యార్థిని స్కాన్ చేయండి",
        scanDesc = "పరికరంలోనే 5 ముఖాల వరకు గుర్తిస్తుంది, డూప్లికేట్ హాజరును ఆపుతుంది.",
        openCameraBtn = "కెమెరా తెరిచి ముఖాలను గుర్తించండి",
        scanResultsTitle = "స్కాన్ నిర్ధారణ ఫలితాలు:",
        uncertainPrefix = "అనిశ్చితం:",
        verifyManualHint = "మాన్యువల్‌గా నిర్ధారించండి",
        verifyBtn = "నిర్ధారించు",
        unidentifiedPrefix = "గుర్తించబడలేదు",
        faceWord = "ముఖం",
        rosterTitle = "విద్యార్థుల జాబితా — ముఖ నమోదు & మాన్యువల్ హాజరు",
        enrolledWithGuardian = "ముఖం + తల్లిదండ్రుల ఫోటో సేవ్ చేయబడింది",
        enrolledChildOnly = "ఎన్‌క్రిప్ట్ ముఖం నమోదైంది",
        manualVoiceReady = "ఫోటో అవసరం లేదు (మాన్యువల్ / వాయిస్ సిద్ధం)",
        enrollFaceBtn = "ముఖం నమోదు",
        withdrawContentDesc = "సమ్మతి ఉపసంహరించు & తొలగించు",
        dialogTitlePrefix = "ముఖ నమూనా నమోదు",
        dialogPrivacyDesc = "బయోమెట్రిక్ వివరాలు పరికరంలోనే ఎన్‌క్రిప్ట్ చేయబడతాయి. తల్లిదండ్రులు ఎప్పుడైనా డేటా తొలగించవచ్చు.",
        guardianNameLabel = "తల్లిదండ్రి / సంరక్షకుల పేరు",
        consentCheckboxLabel = "తల్లిదండ్రుల బయోమెట్రిక్ సమ్మతి ఇవ్వబడింది",
        captureGuardianBtn = "1. సంరక్షకుల ఫోటో తీయండి (సమ్మతి రుజువు)",
        retakeGuardianBtn = "సంరక్షకుల ఫోటో మళ్ళీ తీయండి ✓",
        captureChildBtn = "2. బిడ్డ ముఖం ఫోటో తీయండి",
        retakeChildBtn = "బిడ్డ ఫోటో మళ్ళీ తీయండి ✓",
        saveTemplateBtn = "ఎన్‌క్రిప్ట్ టెంప్లేట్ సేవ్ చేయండి",
        cancelBtn = "రద్దు"
    )
    Language.HINDI -> TeacherUiStrings(
        subtitle = "डिवाइस पर एन्क्रिप्टेड फेस टेम्पलेट • वॉइस व मैनुअल उपस्थिति हमेशा उपलब्ध (अनिवार्य नहीं)",
        optionalBannerTitle = "फोटो और सहमति पूरी तरह वैकल्पिक",
        optionalBannerDesc = "यदि सहमति नहीं है या फोटो नहीं है, तो भी वॉइस व मैनुअल उपस्थिति सीधे सहेजी जाती है।",
        todayAttendance = "आज की उपस्थिति",
        presentLabel = "उपस्थित",
        absentLabel = "अनुपस्थित",
        templatesEnrolled = "पंजीकृत चेहरे",
        studentsSuffix = "बच्चे",
        facialScansLabel = "आज के फेस स्कैन",
        monthlyLoggedLabel = "मासिक रिकॉर्ड",
        scanTitle = "ऑटो-उपस्थिति के लिए छात्र स्कैन करें",
        scanDesc = "ऑन-डिवाइस 5 चेहरों तक पहचानता है, डुप्लिकेट उपस्थिति रोकता है।",
        openCameraBtn = "कैमरा खोलें और चेहरे पहचानें",
        scanResultsTitle = "स्कैन सत्यापन परिणाम:",
        uncertainPrefix = "अनिश्चित:",
        verifyManualHint = "मैनुअल सत्यापित करें",
        verifyBtn = "सत्यापित करें",
        unidentifiedPrefix = "अज्ञात",
        faceWord = "चेहरा",
        rosterTitle = "छात्र सूची — फेस नामांकन व मैनुअल उपस्थिति",
        enrolledWithGuardian = "चेहरा + अभिभावक फोटो सहेजा गया",
        enrolledChildOnly = "एन्क्रिप्टेड चेहरा पंजीकृत",
        manualVoiceReady = "फोटो आवश्यक नहीं (मैनुअल / वॉइस तैयार)",
        enrollFaceBtn = "चेहरा जोड़ें",
        withdrawContentDesc = "सहमति वापस लें और हटाएं",
        dialogTitlePrefix = "फेस टेम्पलेट नामांकन",
        dialogPrivacyDesc = "बायोमेट्रिक डेटा केवल इस फोन में एन्क्रिप्टेड रहता है। अभिभावक कभी भी डेटा हटा सकते हैं।",
        guardianNameLabel = "माता-पिता / अभिभावक का नाम",
        consentCheckboxLabel = "माता-पिता / अभिभावक की सहमति प्राप्त है",
        captureGuardianBtn = "1. अभिभावक की फोटो लें (सहमति प्रमाण)",
        retakeGuardianBtn = "अभिभावक फोटो दोबारा लें ✓",
        captureChildBtn = "2. बच्चे की चेहरे की फोटो लें",
        retakeChildBtn = "बच्चे की फोटो दोबारा लें ✓",
        saveTemplateBtn = "एन्क्रिप्टेड टेम्पलेट सहेजें",
        cancelBtn = "रद्द करें"
    )
    Language.KANNADA -> TeacherUiStrings(
        subtitle = "ಫೋನ್‌ನಲ್ಲಿ ಎನ್‌ಕ್ರಿಪ್ಟ್ ಆದ ಮುಖ ಟೆಂಪ್ಲೇಟ್ • ಧ್ವನಿ ಮತ್ತು ಕೈಪಿಡಿ ಹಾಜರಾತಿ ಯಾವಾಗಲೂ ಲಭ್ಯ",
        optionalBannerTitle = "ಫೋಟೋ ಮತ್ತು ಸಮ್ಮತಿ ಕಡ್ಡಾಯವಲ್ಲ",
        optionalBannerDesc = "ಫೋಟೋ ಇಲ್ಲದೆಯೂ ಧ್ವನಿ ಹಾಗೂ ಕೈಪಿಡಿ ಹಾಜರಾತಿ ನೇರವಾಗಿ ಉಳಿಯುತ್ತದೆ.",
        todayAttendance = "ಇಂದಿನ ಹಾಜರಾತಿ",
        presentLabel = "ಹಾಜರು",
        absentLabel = "ಗೈರು",
        templatesEnrolled = "ದಾಖಲಾದ ಮುಖಗಳು",
        studentsSuffix = "ಮಕ್ಕಳು",
        facialScansLabel = "ಇಂದಿನ ಫೇಸ್ ಸ್ಕ್ಯಾನ್",
        monthlyLoggedLabel = "ತಿಂಗಳ ದಾಖಲೆ",
        scanTitle = "ಸ್ವಯಂ ಹಾಜರಾತಿಗಾಗಿ ವಿದ್ಯಾರ್ಥಿಯನ್ನು ಸ್ಕ್ಯಾನ್ ಮಾಡಿ",
        scanDesc = "ಫೋನ್‌ನಲ್ಲಿ 5 ಮುಖಗಳವರೆಗೆ ಗುರುತಿಸುತ್ತದೆ, ನಕಲು ಹಾಜರಾತಿ ತಡೆಯುತ್ತದೆ.",
        openCameraBtn = "ಕ್ಯಾಮೆರಾ ತೆರೆದು ಮುಖ ಗುರುತಿಸಿ",
        scanResultsTitle = "ಸ್ಕ್ಯಾನ್ ಪರಿಶೀಲನೆ ಫಲಿತಾಂಶ:",
        uncertainPrefix = "ಅನಿಶ್ಚಿತ:",
        verifyManualHint = "ಕೈಯಾರೆ ದೃಢೀಕರಿಸಿ",
        verifyBtn = "ದೃಢೀಕರಿಸಿ",
        unidentifiedPrefix = "ಗುರುತಿಸಲಾಗಿಲ್ಲ",
        faceWord = "ಮುಖ",
        rosterTitle = "ವಿದ್ಯಾರ್ಥಿ ಪಟ್ಟಿ — ಮುಖ ನೋಂದಣಿ ಮತ್ತು ಹಾಜರಾತಿ",
        enrolledWithGuardian = "ಮುಖ + ಪೋಷಕರ ಫೋಟೋ ಉಳಿಸಲಾಗಿದೆ",
        enrolledChildOnly = "ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮುಖ ನೋಂದಾಯಿತ",
        manualVoiceReady = "ಫೋಟೋ ಅಗತ್ಯವಿಲ್ಲ (ಕೈಪಿಡಿ / ಧ್ವನಿ ಸಿದ್ಧ)",
        enrollFaceBtn = "ಮುಖ ನೋಂದಣಿ",
        withdrawContentDesc = "ಸಮ್ಮತಿ ಹಿಂಪಡೆಯಿರಿ ಮತ್ತು ಅಳಿಸಿ",
        dialogTitlePrefix = "ಮುಖ ಟೆಂಪ್ಲೇಟ್ ನೋಂದಣಿ",
        dialogPrivacyDesc = "ಬಯೋಮೆಟ್ರಿಕ್ ಡೇಟಾ ಫೋನ್‌ನಲ್ಲಿ ಮಾತ್ರ ಸುರಕ್ಷಿತವಾಗಿದೆ. ಪೋಷಕರು ಯಾವಾಗ ಬೇಕಾದರೂ ಅಳಿಸಬಹುದು.",
        guardianNameLabel = "ಪೋಷಕರ / ಪಾಲಕರ ಹೆಸರು",
        consentCheckboxLabel = "ಪೋಷಕರ ಬಯೋಮೆಟ್ರಿಕ್ ಸಮ್ಮತಿ ನೀಡಲಾಗಿದೆ",
        captureGuardianBtn = "1. ಪೋಷಕರ ಫೋಟೋ ತೆಗೆಯಿರಿ (ಸಮ್ಮತಿ ಪುರಾವೆ)",
        retakeGuardianBtn = "ಪೋಷಕರ ಫೋಟೋ ಮರು ತೆಗೆಯಿರಿ ✓",
        captureChildBtn = "2. ಮಗುವಿನ ಮುಖದ ಫೋಟೋ ತೆಗೆಯಿರಿ",
        retakeChildBtn = "ಮಗುವಿನ ಫೋಟೋ ಮರು ತೆಗೆಯಿರಿ ✓",
        saveTemplateBtn = "ಎನ್‌ಕ್ರಿಪ್ಟ್ ಟೆಂಪ್ಲೇಟ್ ಉಳಿಸಿ",
        cancelBtn = "ರದ್ದು"
    )
    Language.MARATHI -> TeacherUiStrings(
        subtitle = "डिव्हाइसवर एन्क्रिप्टेड चेहरा डेटा • व्हॉइस आणि मॅन्युअल हजेरी नेहमी उपलब्ध",
        optionalBannerTitle = "फोटो आणि संमती पूर्णपणे ऐच्छिक",
        optionalBannerDesc = "फोटो किंवा संमती नसली तरी व्हॉइस आणि मॅन्युअल हजेरी थेट जतन होते.",
        todayAttendance = "आजची हजेरी",
        presentLabel = "हजर",
        absentLabel = "गैरहजर",
        templatesEnrolled = "नोंदलेले चेहरे",
        studentsSuffix = "मुले",
        facialScansLabel = "आजचे फेस स्कॅन",
        monthlyLoggedLabel = "मासिक नोंदी",
        scanTitle = "ऑटो-हजेरीसाठी विद्यार्थी स्कॅन करा",
        scanDesc = "ऑन-डिव्हाइस 5 चेहरे ओळखते आणि दुहेरी हजेरी टाळते.",
        openCameraBtn = "कॅमेरा उघडा आणि चेहरे ओळखा",
        scanResultsTitle = "स्कॅन तपासणी निकाल:",
        uncertainPrefix = "अनिश्चित:",
        verifyManualHint = "मॅन्युअल खात्री करा",
        verifyBtn = "तपासा",
        unidentifiedPrefix = "ओळखले नाही",
        faceWord = "चेहरा",
        rosterTitle = "विद्यार्थी यादी — चेहरा नोंदणी व हजेरी",
        enrolledWithGuardian = "चेहरा + पालक फोटो जतन",
        enrolledChildOnly = "एन्क्रिप्टेड चेहरा नोंदला",
        manualVoiceReady = "फोटो गरजेचा नाही (मॅन्युअल / व्हॉइस तयार)",
        enrollFaceBtn = "चेहरा नोंदवा",
        withdrawContentDesc = "संमती मागे घ्या आणि हटवा",
        dialogTitlePrefix = "चेहरा टेम्पलेट नोंदणी",
        dialogPrivacyDesc = "बायोमेट्रिक माहिती फक्त या फोनमध्ये एन्क्रिप्टेड राहते. पालक कधीही डेटा हटवू शकतात.",
        guardianNameLabel = "पालक / अभिभावकाचे नाव",
        consentCheckboxLabel = "पालक / अभिभावकाची बायोमेट्रिक संमती आहे",
        captureGuardianBtn = "1. पालकाचा फोटो घ्या (संमती पुरावा)",
        retakeGuardianBtn = "पालक फोटो पुन्हा घ्या ✓",
        captureChildBtn = "2. मुलाचा चेहरा फोटो घ्या",
        retakeChildBtn = "मुलाचा फोटो पुन्हा घ्या ✓",
        saveTemplateBtn = "एन्क्रिप्टेड टेम्पलेट जतन करा",
        cancelBtn = "रद्द करा"
    )
    Language.TAMIL -> TeacherUiStrings(
        subtitle = "சாதனத்தில் குறியாக்கப்பட்ட முக மாதிரி • குரல் & கைமுறை வருகை எப்போதும் கிடைக்கும்",
        optionalBannerTitle = "புகைப்படம் மற்றும் சம்மதம் கட்டாயமில்லை",
        optionalBannerDesc = "புகைப்படம் இல்லாமலேயே குரல் மற்றும் கைமுறை வருகை நேரடியாகச் சேமிக்கப்படும்.",
        todayAttendance = "இன்றைய வருகை",
        presentLabel = "வருகை",
        absentLabel = "இல்லை",
        templatesEnrolled = "பதிவான முகங்கள்",
        studentsSuffix = "குழந்தைகள்",
        facialScansLabel = "இன்றைய ஸ்கேன்கள்",
        monthlyLoggedLabel = "மாதாந்திர பதிவுகள்",
        scanTitle = "தானியங்கி வருகைக்கு மாணவரை ஸ்கேன் செய்க",
        scanDesc = "சாதனத்தில் 5 முகங்கள் வரை கண்டறியும், இரட்டை வருகையைத் தடுக்கும்.",
        openCameraBtn = "கேமரா திறந்து முகங்களை அடையாளம் காண்க",
        scanResultsTitle = "ஸ்கேன் சரிபார்ப்பு முடிவுகள்:",
        uncertainPrefix = "நிச்சயமற்றது:",
        verifyManualHint = "கைமுறையாக உறுதிப்படுத்து",
        verifyBtn = "உறுதி செய்",
        unidentifiedPrefix = "அடையாளம் காணவில்லை",
        faceWord = "முகம்",
        rosterTitle = "மாணவர் பட்டியல் — முகப் பதிவு & வருகை",
        enrolledWithGuardian = "முகம் + பெற்றோர் புகைப்படம் சேமிக்கப்பட்டது",
        enrolledChildOnly = "குறியாக்கப்பட்ட முகம் பதிவு",
        manualVoiceReady = "புகைப்படம் தேவையில்லை (கைமுறை / குரல் தயார்)",
        enrollFaceBtn = "முகம் பதிவு",
        withdrawContentDesc = "சம்மதத்தை விலக்கி அழிக்கவும்",
        dialogTitlePrefix = "முக மாதிரி பதிவு",
        dialogPrivacyDesc = "பயோமெட்ரிக் தரவு இந்தக் கருவியில் மட்டுமே குறியாக்கப்படும். பெற்றோர் எப்போது வேண்டுமானாலும் நீக்கலாம்.",
        guardianNameLabel = "பெற்றோர் / பாதுகாவலர் பெயர்",
        consentCheckboxLabel = "பெற்றோர் / பாதுகாவலர் பயோமெட்ரிக் சம்மதம் வழங்கப்பட்டது",
        captureGuardianBtn = "1. பெற்றோர் புகைப்படம் எடுக்கவும் (சம்மத சான்று)",
        retakeGuardianBtn = "பெற்றோர் படத்தை மீண்டும் எடு ✓",
        captureChildBtn = "2. குழந்தையின் முகப் படம் எடுக்கவும்",
        retakeChildBtn = "குழந்தை படத்தை மீண்டும் எடு ✓",
        saveTemplateBtn = "குறியாக்கப்பட்ட மாதிரியைச் சேமி",
        cancelBtn = "ரத்து"
    )
    Language.ODIA -> TeacherUiStrings(
        subtitle = "ଡିଭାଇସ୍‌ରେ ଏନକ୍ରିପ୍ଟେଡ୍ ମୁହଁ ନମୁନା • ଭଏସ୍ ଓ ମାନୁଆଲ୍ ଉପସ୍ଥାନ ସର୍ବଦା ଉପଲବ୍ଧ",
        optionalBannerTitle = "ଫଟୋ ଓ ସମ୍ମତି ବାଧ୍ୟତାମୂଳକ ନୁହେଁ",
        optionalBannerDesc = "ଫଟୋ କିମ୍ବା ସମ୍ମତି ବିନା ମଧ୍ୟ ଭଏସ୍ ଓ ମାନୁଆଲ୍ ଉପସ୍ଥାନ ସିଧାସଳଖ ସଞ୍ଚୟ ହୁଏ।",
        todayAttendance = "ଆଜିର ଉପସ୍ଥାନ",
        presentLabel = "ଉପସ୍ଥିତ",
        absentLabel = "ଅନୁପସ୍ଥିତ",
        templatesEnrolled = "ପଞ୍ଜୀକୃତ ମୁହଁ",
        studentsSuffix = "ଶିଶୁ",
        facialScansLabel = "ଆଜିର ଫେସ୍ ସ୍କାନ୍",
        monthlyLoggedLabel = "ମାସିକ ରେକର୍ଡ",
        scanTitle = "ଅଟୋ-ଉପସ୍ଥାନ ପାଇଁ ଛାତ୍ରଙ୍କୁ ସ୍କାନ୍ କରନ୍ତୁ",
        scanDesc = "ଫୋନ୍‌ରେ 5 ଜଣଙ୍କ ମୁହଁ ଚିହ୍ନଟ କରେ ଓ ଡୁପ୍ଲିକେଟ୍ ଉପସ୍ଥାନ ରୋକେ।",
        openCameraBtn = "କ୍ୟାମେରା ଖୋଲି ମୁହଁ ଚିହ୍ନଟ କରନ୍ତୁ",
        scanResultsTitle = "ସ୍କାନ୍ ଯାଞ୍ଚ ଫଳାଫଳ:",
        uncertainPrefix = "ଅନିଶ୍ଚିତ:",
        verifyManualHint = "ମାନୁଆଲ୍ ଯାଞ୍ଚ କରନ୍ତୁ",
        verifyBtn = "ଯାଞ୍ଚ କରନ୍ତୁ",
        unidentifiedPrefix = "ଚିହ୍ନଟ ହେଲା ନାହିଁ",
        faceWord = "ମୁହଁ",
        rosterTitle = "ଛାତ୍ର ତାଲିକା — ମୁହଁ ପଞ୍ଜୀକରଣ ଓ ଉପସ୍ଥାନ",
        enrolledWithGuardian = "ମୁହଁ + ଅଭିଭାବକ ଫଟୋ ସଞ୍ଚିତ",
        enrolledChildOnly = "ଏନକ୍ରିପ୍ଟେଡ୍ ମୁହଁ ପଞ୍ଜୀକୃତ",
        manualVoiceReady = "ଫଟୋ ଆବଶ୍ୟକ ନାହିଁ (ମାନୁଆଲ୍ / ଭଏସ୍ ପ୍ରସ୍ତୁତ)",
        enrollFaceBtn = "ମୁହଁ ଯୋଡ଼ନ୍ତୁ",
        withdrawContentDesc = "ସମ୍ମତି ପ୍ରତ୍ୟାହାର ଓ ବିଲୋପ କରନ୍ତୁ",
        dialogTitlePrefix = "ମୁହଁ ଟେମ୍ପଲେଟ୍ ପଞ୍ଜୀକରଣ",
        dialogPrivacyDesc = "ବାୟୋମେଟ୍ରିକ୍ ଡାଟା କେବଳ ଏହି ଫୋନ୍‌ରେ ସୁରକ୍ଷିତ ରହେ। ଅଭିଭାବକ ଯେକୌଣସି ସମୟରେ ଡିଲିଟ୍ କରିପାରିବେ।",
        guardianNameLabel = "ପିତାମାତା / ଅଭିଭାବକଙ୍କ ନାମ",
        consentCheckboxLabel = "ପିତାମାତା / ଅଭିଭାବକଙ୍କ ସମ୍ମତି ପ୍ରଦାନ କରାଯାଇଛି",
        captureGuardianBtn = "1. ଅଭିଭାବକଙ୍କ ଫଟୋ ନିଅନ୍ତୁ (ସମ୍ମତି ପ୍ରମାଣ)",
        retakeGuardianBtn = "ଅଭିଭାବକ ଫଟୋ ପୁନଃ ନିଅନ୍ତୁ ✓",
        captureChildBtn = "2. ଶିଶୁର ମୁହଁ ଫଟୋ ନିଅନ୍ତୁ",
        retakeChildBtn = "ଶିଶୁ ଫଟୋ ପୁନଃ ନିଅନ୍ତୁ ✓",
        saveTemplateBtn = "ଏନକ୍ରିପ୍ଟେଡ୍ ଟେମ୍ପଲେଟ୍ ସଞ୍ଚୟ କରନ୍ତୁ",
        cancelBtn = "ବାତିଲ୍"
    )
    Language.GUJARATI -> TeacherUiStrings(
        subtitle = "ડિવાઇસ પર એન્ક્રિપ્ટેડ ચહેરા ટેમ્પલેટ • વૉઇસ અને મેન્યુઅલ હાજરી હંમેશા ઉપલબ્ધ",
        optionalBannerTitle = "ફોટો અને સંમતિ ફરજિયાત નથી",
        optionalBannerDesc = "ફોટો કે સંમતિ વગર પણ વૉઇસ અને મેન્યુઅલ હાજરી સીધી સાચવી શકાય છે.",
        todayAttendance = "આજની હાજરી",
        presentLabel = "હાજર",
        absentLabel = "ગેરહાજર",
        templatesEnrolled = "નોંધાયેલ ચહેરા",
        studentsSuffix = "બાળકો",
        facialScansLabel = "આજના ફેસ સ્કેન",
        monthlyLoggedLabel = "માસિક નોંધો",
        scanTitle = "ઓટો-હાજરી માટે વિદ્યાર્થી સ્કેન કરો",
        scanDesc = "ફોન પર 5 ચહેરા સુધી ઓળખે છે અને ડુપ્લિકેટ હાજરી અટકાવે છે.",
        openCameraBtn = "કેમેરા ખોલો અને ચહેરા ઓળખો",
        scanResultsTitle = "સ્કેન ચકાસણી પરિણામ:",
        uncertainPrefix = "અનિશ્ચિત:",
        verifyManualHint = "મેન્યુઅલ ચકાસો",
        verifyBtn = "ચકાસો",
        unidentifiedPrefix = "અજાણ્યો",
        faceWord = "ચહેરો",
        rosterTitle = "વિદ્યાર્થી યાદી — ચહેરા નોંધણી અને હાજરી",
        enrolledWithGuardian = "ચહેરો + વાલીનો ફોટો સાચવેલ",
        enrolledChildOnly = "એન્ક્રિપ્ટેડ ચહેરો નોંધાયેલ",
        manualVoiceReady = "ફોટો જરૂરી નથી (મેન્યુઅલ / વૉઇસ તૈયાર)",
        enrollFaceBtn = "ચહેરો નોંધો",
        withdrawContentDesc = "સંમતિ પાછી ખેંચો અને કાઢી નાખો",
        dialogTitlePrefix = "ચહેરા ટેમ્પલેટ નોંધણી",
        dialogPrivacyDesc = "બાયોમેટ્રિક ડેટા ફક્ત આ ફોનમાં એન્ક્રિપ્ટેડ રહે છે. વાલી ગમે ત્યારે ડેટા કાઢી શકે છે.",
        guardianNameLabel = "માતા-પિતા / વાલીનું નામ",
        consentCheckboxLabel = "માતા-પિતા / વાલીની બાયોમેટ્રિક સંમતિ મળેલ છે",
        captureGuardianBtn = "1. વાલીનો ફોટો લો (સંમતિ પુરાવો)",
        retakeGuardianBtn = "વાલીનો ફોટો ફરી લો ✓",
        captureChildBtn = "2. બાળકના ચહેરાનો ફોટો લો",
        retakeChildBtn = "બાળકનો ફોટો ફરી લો ✓",
        saveTemplateBtn = "એન્ક્રિપ્ટેડ ટેમ્પલેટ સાચવો",
        cancelBtn = "રદ કરો"
    )
    Language.PUNJABI -> TeacherUiStrings(
        subtitle = "ਫ਼ੋਨ ਉੱਤੇ ਐਨਕ੍ਰਿਪਟਡ ਚਿਹਰਾ ਟੈਮਪਲੇਟ • ਵੌਇਸ ਅਤੇ ਮੈਨੂਅਲ ਹਾਜ਼ਰੀ ਹਮੇਸ਼ਾ ਉਪਲਬਧ",
        optionalBannerTitle = "ਫੋਟੋ ਅਤੇ ਸਹਿਮਤੀ ਲਾਜ਼ਮੀ ਨਹੀਂ",
        optionalBannerDesc = "ਫੋਟੋ ਜਾਂ ਸਹਿਮਤੀ ਤੋਂ ਬਿਨਾਂ ਵੀ ਵੌਇਸ ਤੇ ਮੈਨੂਅਲ ਹਾਜ਼ਰੀ ਸਿੱਧੀ ਸੇਵ ਹੁੰਦੀ ਹੈ।",
        todayAttendance = "ਅੱਜ ਦੀ ਹਾਜ਼ਰੀ",
        presentLabel = "ਹਾਜ਼ਰ",
        absentLabel = "ਗੈਰਹਾਜ਼ਰ",
        templatesEnrolled = "ਦਰਜ ਚਿਹਰੇ",
        studentsSuffix = "ਬੱਚੇ",
        facialScansLabel = "ਅੱਜ ਦੇ ਫੇਸ ਸਕੈਨ",
        monthlyLoggedLabel = "ਮਹੀਨਾਵਾਰ ਰਿਕਾਰਡ",
        scanTitle = "ਆਟੋ-ਹਾਜ਼ਰੀ ਲਈ ਵਿਦਿਆਰਥੀ ਸਕੈਨ ਕਰੋ",
        scanDesc = "ਫ਼ੋਨ ਉੱਤੇ 5 ਚਿਹਰਿਆਂ ਤੱਕ ਪਛਾਣਦਾ ਹੈ ਅਤੇ ਡੁਪਲੀਕੇਟ ਹਾਜ਼ਰੀ ਰੋਕਦਾ ਹੈ।",
        openCameraBtn = "ਕੈਮਰਾ ਖੋਲ੍ਹੋ ਅਤੇ ਚਿਹਰੇ ਪਛਾਣੋ",
        scanResultsTitle = "ਸਕੈਨ ਤਸਦੀਕ ਨਤੀਜੇ:",
        uncertainPrefix = "ਅਨਿਸ਼ਚਿਤ:",
        verifyManualHint = "ਮੈਨੂਅਲ ਤਸਦੀਕ ਕਰੋ",
        verifyBtn = "ਤਸਦੀਕ ਕਰੋ",
        unidentifiedPrefix = "ਅਣਪਛਾਤਾ",
        faceWord = "ਚਿਹਰਾ",
        rosterTitle = "ਵਿਦਿਆਰਥੀ ਸੂਚੀ — ਚਿਹਰਾ ਦਰਜ ਤੇ ਹਾਜ਼ਰੀ",
        enrolledWithGuardian = "ਚਿਹਰਾ + ਮਾਪਿਆਂ ਦੀ ਫੋਟੋ ਸੇਵ",
        enrolledChildOnly = "ਐਨਕ੍ਰਿਪਟਡ ਚਿਹਰਾ ਦਰਜ",
        manualVoiceReady = "ਫੋਟੋ ਲੋੜੀਂਦੀ ਨਹੀਂ (ਮੈਨੂਅਲ / ਵੌਇਸ ਤਿਆਰ)",
        enrollFaceBtn = "ਚਿਹਰਾ ਜੋੜੋ",
        withdrawContentDesc = "ਸਹਿਮਤੀ ਵਾਪਸ ਲਓ ਅਤੇ ਮਿਟਾਓ",
        dialogTitlePrefix = "ਚਿਹਰਾ ਟੈਮਪਲੇਟ ਦਰਜ ਕਰੋ",
        dialogPrivacyDesc = "ਬਾਇਓਮੈਟ੍ਰਿਕ ਡੇਟਾ ਸਿਰਫ਼ ਇਸ ਫ਼ੋਨ ਵਿੱਚ ਸੁਰੱਖਿਅਤ ਰਹਿੰਦਾ ਹੈ। ਮਾਪੇ ਕਦੇ ਵੀ ਡੇਟਾ ਹਟਾ ਸਕਦੇ ਹਨ।",
        guardianNameLabel = "ਮਾਤਾ-ਪਿਤਾ / ਸਰਪ੍ਰਸਤ ਦਾ ਨਾਮ",
        consentCheckboxLabel = "ਮਾਤਾ-ਪਿਤਾ / ਸਰਪ੍ਰਸਤ ਦੀ ਬਾਇਓਮੈਟ੍ਰિક ਸਹਿਮਤੀ ਹੈ",
        captureGuardianBtn = "1. ਮਾਪਿਆਂ ਦੀ ਫੋਟੋ ਖਿੱਚੋ (ਸਹਿਮਤੀ ਸਬੂਤ)",
        retakeGuardianBtn = "ਮਾਪਿਆਂ ਦੀ ਫੋਟੋ ਦੁਬਾਰਾ ਖਿੱਚੋ ✓",
        captureChildBtn = "2. ਬੱਚੇ ਦੇ ਚਿਹਰੇ ਦੀ ਫੋਟੋ ਖਿੱਚੋ",
        retakeChildBtn = "ਬੱਚੇ ਦੀ ਫੋਟੋ ਦੁਬਾਰਾ ਖਿੱਚੋ ✓",
        saveTemplateBtn = "ਐਨਕ੍ਰਿਪਟਡ ਟੈਮਪਲੇਟ ਸੇਵ ਕਰੋ",
        cancelBtn = "ਰੱਦ ਕਰੋ"
    )
    Language.ENGLISH -> TeacherUiStrings(
        subtitle = "On-device encrypted facial templates • Manual & Voice attendance always available",
        optionalBannerTitle = "Photo & Consent Strictly Optional",
        optionalBannerDesc = "Attendance saves directly via Voice command or Manual tap without any photo or consent.",
        todayAttendance = "Today's Attendance",
        presentLabel = "Present",
        absentLabel = "Absent",
        templatesEnrolled = "Face Templates Enrolled",
        studentsSuffix = "Students",
        facialScansLabel = "Facial Scans Today",
        monthlyLoggedLabel = "Monthly Records Logged",
        scanTitle = "Scan Student(s) for Auto-Attendance",
        scanDesc = "Detects up to 5 faces on-device, prevents duplicate daily attendance, and separates uncertain matches.",
        openCameraBtn = "Open Camera & Identify Faces",
        scanResultsTitle = "Scan Verification Results:",
        uncertainPrefix = "Uncertain:",
        verifyManualHint = "Verify Manually",
        verifyBtn = "Verify",
        unidentifiedPrefix = "Unidentified",
        faceWord = "Face",
        rosterTitle = "Student Roster — Face Enrollment & Manual Attendance",
        enrolledWithGuardian = "Encrypted Face + Guardian Photo Saved",
        enrolledChildOnly = "Encrypted Face Enrolled",
        manualVoiceReady = "No Photo Needed (Manual / Voice Ready)",
        enrollFaceBtn = "Enroll Face",
        withdrawContentDesc = "Withdraw consent & delete face",
        dialogTitlePrefix = "Enroll Face Template",
        dialogPrivacyDesc = "Biometric templates are encrypted and stored strictly on this device. Guardians may withdraw consent and delete data anytime.",
        guardianNameLabel = "Parent / Guardian Name",
        consentCheckboxLabel = "Parental/Guardian biometric consent granted",
        captureGuardianBtn = "1. Capture Guardian Photo (Part of Consent)",
        retakeGuardianBtn = "Retake Guardian Photo ✓",
        captureChildBtn = "2. Capture Child Face Photo",
        retakeChildBtn = "Retake Child Photo ✓",
        saveTemplateBtn = "Save Encrypted Template",
        cancelBtn = "Cancel"
    )
}

@Composable
fun TeacherAttendanceScreen(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    modifier: Modifier = Modifier
) {
    val ui = teacherUiStringsFor(state.currentLanguage)
    var enrollTargetChild by remember { mutableStateOf<ChildEntity?>(null) }
    var lastScannedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val scanLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            lastScannedBitmap = bmp
            viewModel.runFacialAttendanceRecognition(bmp)
        }
    }

    val scanCameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try { scanLauncher.launch(null) } catch (_: Throwable) {}
        }
    }

    val templateByChild = state.faceTemplates.associateBy { it.childId }
    val todayPresentCount = state.attendanceMap.values.count { it }.coerceAtLeast(state.todayAttendanceRecords.count { it.isPresent })
    val facialMarkedCount = state.todayAttendanceRecords.count { it.method == "FACIAL" && it.isPresent }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = ExtendedStrings.faceAttendanceTitle(state.currentLanguage),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ui.subtitle,
                fontSize = 11.5.sp,
                color = Color(0xFF566573)
            )
        }

        // Photo-optional clarity banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(ui.optionalBannerTitle, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8D6E00))
                    Text(ui.optionalBannerDesc, fontSize = 11.sp, color = DeepBlack)
                }
            }
        }

        // Daily & Monthly Summary Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(ui.todayAttendance, fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            Text("$todayPresentCount / ${state.children.size} ${ui.presentLabel}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(ui.templatesEnrolled, fontSize = 11.sp, color = Color(0xFF1B4F72), fontWeight = FontWeight.Bold)
                            Text("${state.faceTemplates.size} ${ui.studentsSuffix}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "${ui.facialScansLabel}: $facialMarkedCount • ${ui.monthlyLoggedLabel}: ${state.monthlyAttendanceRecords.size}",
                        fontSize = 11.sp,
                        color = Color(0xFF1E8449)
                    )
                }
            }
        }

        // Camera Scan Action Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.5.dp, BrandYellowPrimary, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = DeepBlack)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(ui.scanTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(ui.scanDesc, fontSize = 11.sp, color = Color(0xFF566573))
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                try { scanLauncher.launch(null) } catch (_: Throwable) {}
                            } else {
                                scanCameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ui.openCameraBtn, fontWeight = FontWeight.Bold)
                    }

                    lastScannedBitmap?.let { bmp ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.height(120.dp).clip(RoundedCornerShape(10.dp)))
                    }

                    if (state.lastFaceMatchOutcomes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(ui.scanResultsTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        state.lastFaceMatchOutcomes.forEach { outcome ->
                            val bg = when (outcome.status) {
                                MatchStatus.MATCHED -> Color(0xFFE8F5E9)
                                MatchStatus.UNCERTAIN -> Color(0xFFFEF9E7)
                                MatchStatus.UNIDENTIFIED -> Color(0xFFFDEDEC)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (outcome.status) {
                                        MatchStatus.MATCHED -> "✓ ${outcome.matchedTemplate?.childName} (${(outcome.confidence * 100).toInt()}%)"
                                        MatchStatus.UNCERTAIN -> "⚠ ${ui.uncertainPrefix} ${outcome.matchedTemplate?.childName ?: "?"} (${(outcome.confidence * 100).toInt()}%) — ${ui.verifyManualHint}"
                                        MatchStatus.UNIDENTIFIED -> "✕ ${ui.faceWord} #${outcome.faceIndex + 1} ${ui.unidentifiedPrefix}"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (outcome.status == MatchStatus.UNCERTAIN && outcome.matchedTemplate != null) {
                                    OutlinedButton(
                                        onClick = {
                                            val child = state.children.find { it.id == outcome.matchedTemplate.childId }
                                            if (child != null) viewModel.markPersistedAttendance(child, true, "MANUAL")
                                        }
                                    ) { Text(ui.verifyBtn, fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Student Roster: Face Enrollment (with Guardian Photo + Consent + Delete) + Manual Attendance
        item {
            Text(ui.rosterTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        items(state.children) { child ->
            val template = templateByChild[child.id]
            val hasFace = template != null
            val hasGuardianPhoto = !template?.guardianPhotoBase64.isNullOrBlank()
            val isPresent = state.attendanceMap[child.id] ?: false
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${child.name} (${ExtendedStrings.ageLabel(state.currentLanguage, child.ageMonths, child.ageYears)})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(12.dp), tint = if (hasFace) Color(0xFF2E7D32) else Color(0xFF95A5A6))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when {
                                    hasFace && hasGuardianPhoto -> ui.enrolledWithGuardian
                                    hasFace -> ui.enrolledChildOnly
                                    else -> ui.manualVoiceReady
                                },
                                fontSize = 10.5.sp,
                                color = if (hasFace) Color(0xFF2E7D32) else Color(0xFF7F8C8D)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (hasFace) {
                            IconButton(onClick = { viewModel.withdrawFaceConsentAndDelete(child.id, child.name) }) {
                                Icon(Icons.Default.DeleteForever, contentDescription = ui.withdrawContentDesc, tint = Color(0xFFC0392B))
                            }
                        } else {
                            OutlinedButton(onClick = { enrollTargetChild = child }) {
                                Text(ui.enrollFaceBtn, fontSize = 10.5.sp)
                            }
                        }

                        Button(
                            onClick = { viewModel.markPersistedAttendance(child, !isPresent, "MANUAL") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPresent) Color(0xFF27AE60) else Color(0xFFE74C3C),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isPresent) ui.presentLabel else ui.absentLabel,
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    enrollTargetChild?.let { child ->
        EnrollFaceConsentDialog(
            child = child,
            ui = ui,
            onDismiss = { enrollTargetChild = null },
            onEnrolled = { childBmp, guardianName, guardianBmp ->
                viewModel.enrollChildFace(child, childBmp, guardianName, guardianBmp)
                enrollTargetChild = null
            }
        )
    }
}

@Composable
private fun EnrollFaceConsentDialog(
    child: ChildEntity,
    ui: TeacherUiStrings,
    onDismiss: () -> Unit,
    onEnrolled: (Bitmap, String, Bitmap?) -> Unit
) {
    var consent by remember { mutableStateOf(false) }
    var guardianName by remember { mutableStateOf(child.motherName) }
    var guardianCaptured by remember { mutableStateOf<Bitmap?>(null) }
    var captured by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCaptureTarget by remember { mutableStateOf("CHILD") }
    val context = androidx.compose.ui.platform.LocalContext.current

    val childCamLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) captured = bmp
    }

    val guardianCamLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) guardianCaptured = bmp
    }

    val enrollCameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try {
                if (pendingCaptureTarget == "GUARDIAN") guardianCamLauncher.launch(null) else childCamLauncher.launch(null)
            } catch (_: Throwable) {}
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${ui.dialogTitlePrefix} — ${child.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(ui.dialogPrivacyDesc, fontSize = 11.5.sp, color = Color(0xFF485460))
                OutlinedTextField(
                    value = guardianName,
                    onValueChange = { guardianName = it },
                    label = { Text(ui.guardianNameLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it })
                    Text(ui.consentCheckboxLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
                if (consent) {
                    val guardianDone = guardianCaptured != null
                    val childDone = captured != null
                    // 1. Guardian picture captured as part of consent verification
                    Button(
                        onClick = {
                            pendingCaptureTarget = "GUARDIAN"
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                try { guardianCamLauncher.launch(null) } catch (_: Throwable) {}
                            } else {
                                enrollCameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (guardianDone) Color(0xFF27AE60) else DeepBlack,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = if (guardianDone) Color.White else BrandYellowPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (!guardianDone) ui.captureGuardianBtn else ui.retakeGuardianBtn,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    guardianCaptured?.let { gBmp ->
                        Image(bitmap = gBmp.asImageBitmap(), contentDescription = null, modifier = Modifier.height(90.dp).clip(RoundedCornerShape(8.dp)))
                    }

                    // 2. Child face picture for encrypted face embedding
                    Button(
                        onClick = {
                            pendingCaptureTarget = "CHILD"
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                try { childCamLauncher.launch(null) } catch (_: Throwable) {}
                            } else {
                                enrollCameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (childDone) Color(0xFF27AE60) else BrandYellowPrimary,
                            contentColor = if (childDone) Color.White else DeepBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = if (childDone) Color.White else DeepBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (!childDone) ui.captureChildBtn else ui.retakeChildBtn,
                            color = if (childDone) Color.White else DeepBlack,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    captured?.let { bmp ->
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.height(90.dp).clip(RoundedCornerShape(8.dp)))
                    }
                }
            }
        },
        confirmButton = {
            val canSave = consent && captured != null && guardianCaptured != null
            Button(
                enabled = canSave,
                onClick = { captured?.let { onEnrolled(it, guardianName, guardianCaptured) } },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF27AE60),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE2E8F0),
                    disabledContentColor = Color(0xFF475569)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (canSave) Color.White else Color(0xFF475569),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ui.saveTemplateBtn,
                    color = if (canSave) Color.White else Color(0xFF475569),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(ui.cancelBtn) } }
    )
}
