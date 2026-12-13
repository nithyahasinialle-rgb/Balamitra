package com.balamitra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.core.model.Language
import com.balamitra.data.local.SyncQueueEntity
import com.balamitra.data.sync.NetworkTrafficMonitor
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

private data class DataSyncUiStrings(
    val title: String,
    val subtitle: String,
    val totalToday: String,
    val appUidLabel: String,
    val speechEstLabel: String,
    val onDeviceMode: String,
    val systemServiceMode: String,
    val onlineLabel: String,
    val offlineLabel: String,
    val outboxTitle: String,
    val pendingLabel: String,
    val queuedBytesLabel: String,
    val savedBandwidthLabel: String,
    val biometricPrivacyTitle: String,
    val biometricPrivacyDesc: String,
    val emptyQueue: String,
    val syncNowBtn: String,
    val syncingBtn: String,
    val testConflictBtn: String,
    val keepLocalBtn: String,
    val keepServerBtn: String,
    val closeBtn: String
)

private fun dataSyncStringsFor(lang: Language): DataSyncUiStrings = when (lang) {
    Language.TELUGU -> DataSyncUiStrings(
        title = "లైవ్ డేటా & అవుట్‌బాక్స్ సింక్",
        subtitle = "OS టెలిమెట్రీ + SHA-256 Room సింక్ క్యూ",
        totalToday = "ఈరోజు మొత్తం డేటా",
        appUidLabel = "యాప్ UID నెట్‌వర్క్ (TrafficStats)",
        speechEstLabel = "వాయిస్ సర్వీస్ అంచనా",
        onDeviceMode = "ఆఫ్‌లైన్ ప్యాక్ (0 KB)",
        systemServiceMode = "Google స్పీచ్ సర్వీస్ (~అంచనా)",
        onlineLabel = "నెట్‌వర్క్ ఆన్‌లైన్",
        offlineLabel = "ఆఫ్‌లైన్ మోడ్",
        outboxTitle = "SQLite సింక్ అవుట్‌బాక్స్ క్యూ",
        pendingLabel = "పెండింగ్",
        queuedBytesLabel = "డెల్టా పరిమాణం",
        savedBandwidthLabel = "క్లౌడ్ కంటే ఆదా",
        biometricPrivacyTitle = "LOCAL_ONLY బయోమెట్రిక్ భద్రత",
        biometricPrivacyDesc = "ముఖ డేటా & తల్లిదండ్రుల ఫోటోలు పరికరంలోనే ఉంటాయి — సింక్ క్యూకు వెళ్లవు (0 KB అప్‌లోడ్).",
        emptyQueue = "సింక్ క్యూ శుభ్రంగా ఉంది.",
        syncNowBtn = "డెల్టా సింక్ చేయండి",
        syncingBtn = "సింక్ అవుతోంది...",
        testConflictBtn = "కాన్‌ఫ్లిక్ట్ పరీక్ష",
        keepLocalBtn = "స్థానికం ఉంచు",
        keepServerBtn = "సర్వర్ ఉంచు",
        closeBtn = "మూసివేయండి"
    )
    Language.HINDI -> DataSyncUiStrings(
        title = "लाइव डेटा और आउटबॉक्स सिंक",
        subtitle = "OS टेलीमेट्री + SHA-256 Room सिंक कतार",
        totalToday = "आज का कुल डेटा",
        appUidLabel = "ऐप UID नेटवर्क (TrafficStats)",
        speechEstLabel = "वॉइस सेवा अनुमान",
        onDeviceMode = "ऑन-डिवाइस पैक (0 KB)",
        systemServiceMode = "Google स्पीच सेवा (~अनुमानित)",
        onlineLabel = "नेटवर्क ऑनलाइन",
        offlineLabel = "ऑफलाइन मोड",
        outboxTitle = "SQLite सिंक आउटबॉक्स कतार",
        pendingLabel = "लंबित",
        queuedBytesLabel = "डेल्टा आकार",
        savedBandwidthLabel = "क्लाउड से बचत",
        biometricPrivacyTitle = "LOCAL_ONLY बायोमेट्रिक सुरक्षा",
        biometricPrivacyDesc = "चेहरे का डेटा और अभिभावक फोटो केवल फोन में रहते हैं — कभी अपलोड नहीं होते (0 KB)।",
        emptyQueue = "सिंक कतार साफ है।",
        syncNowBtn = "डेल्टा सिंक करें",
        syncingBtn = "सिंक हो रहा है...",
        testConflictBtn = "कॉन्फ्लिक्ट जांचें",
        keepLocalBtn = "लोकल रखें",
        keepServerBtn = "सर्वर स्वीकारें",
        closeBtn = "बंद करें"
    )
    Language.KANNADA -> DataSyncUiStrings(
        title = "ಲೈವ್ ಡೇಟಾ ಮತ್ತು ಔಟ್‌ಬಾಕ್ಸ್ ಸಿಂಕ್",
        subtitle = "OS ಟೆಲಿಮೆಟ್ರಿ + SHA-256 Room ಸಿಂಕ್ ಕ್ಯೂ",
        totalToday = "ಇಂದಿನ ಒಟ್ಟು ಡೇಟಾ",
        appUidLabel = "ಆ್ಯಪ್ UID ನೆಟ್‌ವರ್ಕ್ (TrafficStats)",
        speechEstLabel = "ಧ್ವನಿ ಸೇವೆ ಅಂದಾಜು",
        onDeviceMode = "ಆಫ್‌ಲೈನ್ ಪ್ಯಾಕ್ (0 KB)",
        systemServiceMode = "Google ಸ್ಪೀಚ್ ಸೇವೆ (~ಅಂದಾಜು)",
        onlineLabel = "ನೆಟ್‌ವರ್ಕ್ ಆನ್‌ಲೈನ್",
        offlineLabel = "ಆಫ್‌ಲೈನ್ ಮೋಡ್",
        outboxTitle = "SQLite ಸಿಂಕ್ ಔಟ್‌ಬಾಕ್ಸ್ ಕ್ಯೂ",
        pendingLabel = "ಬಾಕಿ",
        queuedBytesLabel = "ಡೆಲ್ಟಾ ಗಾತ್ರ",
        savedBandwidthLabel = "ಕ್ಲೌಡ್‌ಗಿಂತ ಉಳಿತಾಯ",
        biometricPrivacyTitle = "LOCAL_ONLY ಬಯೋಮೆಟ್ರಿಕ್ ಸುರಕ್ಷತೆ",
        biometricPrivacyDesc = "ಮುಖದ ಡೇಟಾ ಮತ್ತು ಪೋಷಕರ ಫೋಟೋಗಳು ಫೋನ್‌ನಲ್ಲೇ ಇರುತ್ತವೆ (0 KB ಅಪ್‌ಲೋಡ್).",
        emptyQueue = "ಸಿಂಕ್ ಕ್ಯೂ ಖಾಲಿಯಾಗಿದೆ.",
        syncNowBtn = "ಡೆಲ್ಟಾ ಸಿಂಕ್ ಮಾಡಿ",
        syncingBtn = "ಸಿಂಕ್ ಆಗುತ್ತಿದೆ...",
        testConflictBtn = "ಕಾನ್‌ಫ್ಲಿಕ್ಟ್ ಪರೀಕ್ಷೆ",
        keepLocalBtn = "ಸ್ಥಳೀಯ ಉಳಿಸಿ",
        keepServerBtn = "ಸರ್ವರ್ ಸ್ವೀಕರಿಸಿ",
        closeBtn = "ಮುಚ್ಚಿ"
    )
    Language.MARATHI -> DataSyncUiStrings(
        title = "लाइव्ह डेटा आणि आउटबॉक्स सिंक",
        subtitle = "OS टेलिमेट्री + SHA-256 Room सिंक रांग",
        totalToday = "आजचा एकूण डेटा",
        appUidLabel = "अॅप UID नेटवर्क (TrafficStats)",
        speechEstLabel = "व्हॉइस सेवा अंदाज",
        onDeviceMode = "ऑफलाइन पॅक (0 KB)",
        systemServiceMode = "Google स्पीच सेवा (~अंदाजित)",
        onlineLabel = "नेटवर्क ऑनलाइन",
        offlineLabel = "ऑफलाइन मोड",
        outboxTitle = "SQLite सिंक आउटबॉक्स रांग",
        pendingLabel = "प्रलंबित",
        queuedBytesLabel = "डेल्टा आकार",
        savedBandwidthLabel = "क्लाउडपेक्षा बचत",
        biometricPrivacyTitle = "LOCAL_ONLY बायोमेट्रिक सुरक्षा",
        biometricPrivacyDesc = "चेहऱ्याचा डेटा व पालक फोटो फक्त फोनवरच राहतात — अपलोड होत नाहीत (0 KB).",
        emptyQueue = "सिंक रांग रिकामी आहे.",
        syncNowBtn = "डेल्टा सिंक करा",
        syncingBtn = "सिंक होत आहे...",
        testConflictBtn = "कॉन्फ्लिक्ट चाचणी",
        keepLocalBtn = "स्थानिक ठेवा",
        keepServerBtn = "सर्व्हर स्वीकारा",
        closeBtn = "बंद करा"
    )
    Language.TAMIL -> DataSyncUiStrings(
        title = "நேரடி தரவு & அவுட்பாக்ஸ் ஒத்திசைவு",
        subtitle = "OS அளவீடு + SHA-256 Room ஒத்திசைவு வரிசை",
        totalToday = "இன்றைய மொத்த தரவு",
        appUidLabel = "செயலி UID நெட்வொர்க் (TrafficStats)",
        speechEstLabel = "குரல் சேவை மதிப்பீடு",
        onDeviceMode = "ஆஃப்லைன் பேக் (0 KB)",
        systemServiceMode = "Google பேச்சு சேவை (~மதிப்பீடு)",
        onlineLabel = "இணையம் இணைப்பில்",
        offlineLabel = "ஆஃப்லைன் நிலை",
        outboxTitle = "SQLite ஒத்திசைவு வரிசை",
        pendingLabel = "நிலுவை",
        queuedBytesLabel = "டெல்டா அளவு",
        savedBandwidthLabel = "சேமித்த தரவு",
        biometricPrivacyTitle = "LOCAL_ONLY பயோமெட்ரிக் பாதுகாப்பு",
        biometricPrivacyDesc = "முகத் தரவும் பெற்றோர் புகைப்படமும் கருவியிலேயே இருக்கும் (0 KB பதிவேற்றம்).",
        emptyQueue = "ஒத்திசைவு வரிசை காலியாக உள்ளது.",
        syncNowBtn = "டெல்டா ஒத்திசை",
        syncingBtn = "ஒத்திசைக்கிறது...",
        testConflictBtn = "மோதல் சோதனை",
        keepLocalBtn = "உள்ளூர் வைத்திரு",
        keepServerBtn = "சர்வர் ஏற்கவும்",
        closeBtn = "மூடு"
    )
    Language.ODIA -> DataSyncUiStrings(
        title = "ଲାଇଭ୍ ଡାଟା ଏବଂ ଆଉଟବକ୍ସ ସିଙ୍କ୍",
        subtitle = "OS ଟେଲିମେଟ୍ରି + SHA-256 Room ସିଙ୍କ୍ ଧାଡ଼ି",
        totalToday = "ଆଜିର ମୋଟ ଡାଟା",
        appUidLabel = "ଆପ୍ UID ନେଟୱାର୍କ (TrafficStats)",
        speechEstLabel = "ଭଏସ୍ ସେବା ଆକଳନ",
        onDeviceMode = "ଅଫଲାଇନ୍ ପ୍ୟାକ୍ (0 KB)",
        systemServiceMode = "Google ସ୍ପିଚ୍ ସେବା (~ଆକଳିତ)",
        onlineLabel = "ନେଟୱାର୍କ ଅନଲାଇନ୍",
        offlineLabel = "ଅଫଲାଇନ୍ ମୋଡ୍",
        outboxTitle = "SQLite ସିଙ୍କ୍ ଆଉଟବକ୍ସ",
        pendingLabel = "ବାକି ଅଛି",
        queuedBytesLabel = "ଡେଲ୍ଟା ଆକାର",
        savedBandwidthLabel = "କ୍ଲାଉଡ୍‌ରୁ ସଞ୍ଚୟ",
        biometricPrivacyTitle = "LOCAL_ONLY ବାୟୋମେଟ୍ରିକ୍ ସୁରକ୍ଷା",
        biometricPrivacyDesc = "ମୁହଁ ଡାଟା ଓ ଅଭିଭାବକ ଫଟୋ କେବଳ ଫୋନ୍‌ରେ ରହେ — ଅପଲୋଡ୍ ହୁଏ ନାହିଁ (0 KB)।",
        emptyQueue = "ସିଙ୍କ୍ ଧାଡ଼ି ଖାଲି ଅଛି।",
        syncNowBtn = "ଡେଲ୍ଟା ସିଙ୍କ୍ କରନ୍ତୁ",
        syncingBtn = "ସିଙ୍କ୍ ହେଉଛି...",
        testConflictBtn = "କନଫ୍ଲିକ୍ଟ ପରୀକ୍ଷା",
        keepLocalBtn = "ଲୋକାଲ୍ ରଖନ୍ତୁ",
        keepServerBtn = "ସର୍ଭର୍ ଗ୍ରହଣ",
        closeBtn = "ବନ୍ଦ କରନ୍ତୁ"
    )
    Language.GUJARATI -> DataSyncUiStrings(
        title = "લાઇવ ડેટા અને આઉટબોક્સ સિંક",
        subtitle = "OS ટેલિમેટ્રી + SHA-256 Room સિંક કતાર",
        totalToday = "આજનો કુલ ડેટા",
        appUidLabel = "એપ UID નેટવર્ક (TrafficStats)",
        speechEstLabel = "વૉઇસ સેવા અંદાજ",
        onDeviceMode = "ઓફલાઇન પેક (0 KB)",
        systemServiceMode = "Google સ્પીચ સેવા (~અંદાજિત)",
        onlineLabel = "નેટવર્ક ઓનલાઇન",
        offlineLabel = "ઓફલાઇન મોડ",
        outboxTitle = "SQLite સિંક આઉટબોક્સ કતાર",
        pendingLabel = "બાકી",
        queuedBytesLabel = "ડેલ્ટા કદ",
        savedBandwidthLabel = "ક્લાઉડ કરતાં બચત",
        biometricPrivacyTitle = "LOCAL_ONLY બાયોમેટ્રિક સુરક્ષા",
        biometricPrivacyDesc = "ચહેરાનો ડેટા અને વાલીના ફોટા માત્ર ફોનમાં જ રહે છે (0 KB અપલોડ).",
        emptyQueue = "સિંક કતાર ખાલી છે.",
        syncNowBtn = "ડેલ્ટા સિંક કરો",
        syncingBtn = "સિંક થઈ રહ્યું છે...",
        testConflictBtn = "કોન્ફ્લિક્ટ ટેસ્ટ",
        keepLocalBtn = "લોકલ રાખો",
        keepServerBtn = "સર્વર સ્વીકારો",
        closeBtn = "બંધ કરો"
    )
    Language.PUNJABI -> DataSyncUiStrings(
        title = "ਲਾਈਵ ਡੇਟਾ ਅਤੇ ਆਊਟਬਾਕਸ ਸਿੰਕ",
        subtitle = "OS ਟੈਲੀਮੈਟਰੀ + SHA-256 Room ਸਿੰਕ ਕਤਾਰ",
        totalToday = "ਅੱਜ ਦਾ ਕੁੱਲ ਡੇਟਾ",
        appUidLabel = "ਐਪ UID ਨੈੱਟਵਰਕ (TrafficStats)",
        speechEstLabel = "ਵੌਇਸ ਸੇਵਾ ਅੰਦਾਜ਼ਾ",
        onDeviceMode = "ਔਫਲਾਈਨ ਪੈਕ (0 KB)",
        systemServiceMode = "Google ਸਪੀਚ ਸੇਵਾ (~ਅੰਦਾਜ਼ਨ)",
        onlineLabel = "ਨੈੱਟਵਰਕ ਔਨਲਾਈਨ",
        offlineLabel = "ਔਫਲਾਈਨ ਮੋਡ",
        outboxTitle = "SQLite ਸਿੰਕ ਆਊਟਬਾਕਸ ਕਤਾਰ",
        pendingLabel = "ਬਾਕੀ",
        queuedBytesLabel = "ਡੇਲਟਾ ਆਕਾਰ",
        savedBandwidthLabel = "ਕਲਾਉਡ ਤੋਂ ਬਚਤ",
        biometricPrivacyTitle = "LOCAL_ONLY ਬਾਇਓਮੈਟ੍ਰਿਕ ਸੁਰੱਖਿਆ",
        biometricPrivacyDesc = "ਚਿਹਰੇ ਦਾ ਡੇਟਾ ਅਤੇ ਮਾਪਿਆਂ ਦੀਆਂ ਫੋਟੋਆਂ ਸਿਰਫ਼ ਫ਼ੋਨ ਵਿੱਚ ਰਹਿੰਦੀਆਂ ਹਨ (0 KB ਅੱਪਲੋਡ)।",
        emptyQueue = "ਸਿੰਕ ਕਤਾਰ ਖਾਲੀ ਹੈ।",
        syncNowBtn = "ਡੇਲਟਾ ਸਿੰਕ ਕਰੋ",
        syncingBtn = "ਸਿੰਕ ਹੋ ਰਿਹਾ ਹੈ...",
        testConflictBtn = "ਟਕਰਾਅ ਟੈਸਟ",
        keepLocalBtn = "ਲੋਕਲ ਰੱਖੋ",
        keepServerBtn = "ਸਰਵਰ ਮੰਨੋ",
        closeBtn = "ਬੰਦ ਕਰੋ"
    )
    Language.ENGLISH -> DataSyncUiStrings(
        title = "Live Data & Outbox Sync",
        subtitle = "OS TrafficStats + SHA-256 Room Sync Queue",
        totalToday = "Total App + Voice Est.",
        appUidLabel = "App UID Network (TrafficStats)",
        speechEstLabel = "Speech Service Estimate",
        onDeviceMode = "On-Device Pack (0 KB)",
        systemServiceMode = "Google Speech Service (~Est.)",
        onlineLabel = "Network Online",
        offlineLabel = "Offline Mode",
        outboxTitle = "SQLite Sync Outbox Queue",
        pendingLabel = "Pending",
        queuedBytesLabel = "Delta Payload",
        savedBandwidthLabel = "Saved vs Cloud",
        biometricPrivacyTitle = "LOCAL_ONLY Biometric Vault",
        biometricPrivacyDesc = "Face embeddings & guardian photos stay strictly on-device in SQLite and never enter the sync queue (0 KB).",
        emptyQueue = "Outbox queue is empty.",
        syncNowBtn = "Sync Delta",
        syncingBtn = "Syncing...",
        testConflictBtn = "Test Conflict",
        keepLocalBtn = "Keep Local",
        keepServerBtn = "Use Server",
        closeBtn = "Close"
    )
}

@Composable
fun DataUsageMonitorDialog(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel
) {
    if (!state.isDataMonitorDialogOpen) return

    val ui = dataSyncStringsFor(state.currentLanguage)

    AlertDialog(
        onDismissRequest = { viewModel.closeDataMonitorDialog() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BrandYellowPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DataUsage,
                        contentDescription = null,
                        tint = DeepBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = ui.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = DeepBlack
                    )
                    Text(
                        text = ui.subtitle,
                        fontSize = 11.sp,
                        color = Color(0xFF5D6D7E)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Connectivity + Total Usage Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFBF4)),
                    border = BorderStroke(1.dp, Color(0xFFE5DEC9)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ui.totalToday, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                            Text(
                                text = if (state.isNetworkConnected) "● ${ui.onlineLabel}" else "● ${ui.offlineLabel}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isNetworkConnected) Color(0xFF1E824C) else Color(0xFFB7791F)
                            )
                        }
                        Text(
                            text = NetworkTrafficMonitor.formatBytes(state.dataUsedTodayBytes),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF1E824C)
                        )
                        TelemetryRow(
                            label = ui.appUidLabel,
                            value = NetworkTrafficMonitor.formatBytes(state.appUidNetworkBytes)
                        )
                        TelemetryRow(
                            label = ui.speechEstLabel,
                            value = if (state.isOnDeviceAsrAvailable && !state.isNetworkConnected) {
                                ui.onDeviceMode
                            } else {
                                "${NetworkTrafficMonitor.formatBytes(state.speechServiceEstBytes)} (${if (state.isOnDeviceAsrAvailable) ui.onDeviceMode else ui.systemServiceMode})"
                            }
                        )
                        TelemetryRow(
                            label = ui.savedBandwidthLabel,
                            value = NetworkTrafficMonitor.formatBytes(state.dataSavedVsCloudBytes)
                        )
                    }
                }

                // Biometric LOCAL_ONLY Privacy Proof
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF7F1)),
                    border = BorderStroke(1.dp, Color(0xFFB7DFC5)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = Color(0xFF1E824C),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(ui.biometricPrivacyTitle, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E824C))
                            Text(ui.biometricPrivacyDesc, fontSize = 11.sp, lineHeight = 15.sp, color = DeepBlack)
                        }
                    }
                }

                // SQLite Transactional Outbox Queue Inspector
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = BorderStroke(1.dp, Color(0xFFE0E4E8)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ui.outboxTitle, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlack)
                            Text(
                                "${ui.pendingLabel}: ${state.pendingSyncCount} (${NetworkTrafficMonitor.formatBytes(state.pendingSyncPayloadBytes)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.pendingSyncCount > 0) Color(0xFFC05621) else Color(0xFF1E824C)
                            )
                        }

                        if (state.lastSyncBatchSha256.isNotBlank()) {
                            Text(
                                text = "Batch SHA-256: ${state.lastSyncBatchSha256.take(18)}...",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF4A5568)
                            )
                        }

                        if (state.syncQueueItems.isEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudDone, null, tint = Color(0xFF1E824C), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ui.emptyQueue, fontSize = 11.5.sp, color = Color(0xFF4A5568))
                            }
                        } else {
                            state.syncQueueItems.take(12).forEach { item ->
                                SyncOutboxRow(
                                    item = item,
                                    ui = ui,
                                    onKeepLocal = { viewModel.resolveSyncConflict(item.id, "LOCAL") },
                                    onUseServer = { viewModel.resolveSyncConflict(item.id, "SERVER") }
                                )
                            }
                        }
                    }
                }

                // Action Controls: Sync Pending Delta & Conflict Demo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.triggerOfflineSync() },
                        enabled = !state.isCloudSyncSimulating,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlack, contentColor = BrandYellowPrimary),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        if (state.isCloudSyncSimulating) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = BrandYellowPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(ui.syncingBtn, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.CloudSync, null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(ui.syncNowBtn, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.simulateConflictDemo() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Warning, null, tint = Color(0xFFC05621), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(ui.testConflictBtn, fontSize = 11.sp, color = Color(0xFFC05621), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.closeDataMonitorDialog() },
                colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
            ) {
                Text(ui.closeBtn, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = Color(0xFF4A5568), modifier = Modifier.weight(1f))
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = DeepBlack)
    }
}

@Composable
private fun SyncOutboxRow(
    item: SyncQueueEntity,
    ui: DataSyncUiStrings,
    onKeepLocal: () -> Unit,
    onUseServer: () -> Unit
) {
    val isConflict = item.status == "CONFLICT"
    val isPending = item.status == "PENDING"
    val bgColor = when {
        isConflict -> Color(0xFFFFF5F5)
        isPending -> Color(0xFFFFFAF0)
        else -> Color.White
    }
    val borderColor = when {
        isConflict -> Color(0xFFFC8181)
        isPending -> Color(0xFFF6AD55)
        else -> Color(0xFFE2E8F0)
    }
    val statusColor = when {
        isConflict -> Color(0xFFC53030)
        isPending -> Color(0xFFC05621)
        else -> Color(0xFF1E824C)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.entityType} · ${item.action}",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlack
            )
            Text(
                text = item.status,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        }
        Text(
            text = item.payloadSummary,
            fontSize = 11.sp,
            color = DeepBlack
        )
        Text(
            text = "${item.payloadBytes} B • v${item.localVersion} • SHA:${item.sha256Checksum.take(12)}",
            fontSize = 9.5.sp,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFF718096)
        )
        if (item.conflictNote.isNotBlank()) {
            Text(
                text = item.conflictNote,
                fontSize = 10.sp,
                color = if (isConflict) Color(0xFFC53030) else Color(0xFF2D3748)
            )
        }
        if (isConflict) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(onClick = onKeepLocal, modifier = Modifier.weight(1f)) {
                    Text(ui.keepLocalBtn, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                }
                Button(
                    onClick = onUseServer,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlack, contentColor = BrandYellowPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(ui.keepServerBtn, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
