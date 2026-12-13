package com.balamitra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.balamitra.core.localization.MaternalStrings
import com.balamitra.core.model.Language
import com.balamitra.data.local.FamilyProfileEntity
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

private data class FamilyUiTexts(
    val familyIdPrefix: String,
    val attentionFlagTitle: String,
    val attentionFlagDesc: String,
    val linkedBeneficiaries: String,
    val noLinkedMembers: String,
    val childRole: String,
    val pregRole: String,
    val pncRole: String,
    val nuclearLabel: String,
    val jointLabel: String,
    val membersLabel: String,
    val siblingsLabel: String,
    val childrenLabel: String,
    val caregiverLabel: String,
    val phoneLabel: String,
    val householdNotesLabel: String,
    val medicalHistoryTitle: String,
    val diabetesLabel: String,
    val hypertensionLabel: String,
    val cardioLabel: String,
    val hereditaryLabel: String,
    val congenitalLabel: String,
    val otherChronicLabel: String,
    val saveBtn: String,
    val closeBtn: String
)

private fun familyUiTextsFor(lang: Language): FamilyUiTexts = when (lang) {
    Language.TELUGU -> FamilyUiTexts(
        "కుటుంబ ID:", "శ్రద్ధ వహించవలసిన సూచన",
        "కుటుంబ వైద్య చరిత్ర నమోదైంది. PHC డాక్టర్ సంప్రదింపు మరియు ఫాలో-అప్ సూచించబడింది.",
        "అనుసంధానించబడిన కుటుంబ సభ్యులు", "ఇంకా అదనపు సభ్యులు లేరు.", "బిడ్డ", "గర్భిణీ", "బాలింత",
        "చిన్న కుటుంబం", "ఉమ్మడి కుటుంబం", "సభ్యులు", "తోబుట్టువులు", "పిల్లలు",
        "ప్రధాన సంరక్షకులు", "ఫోన్ నంబర్", "ఇంటి వివరాలు", "కుటుంబ వైద్య చరిత్ర",
        "మధుమేహం (Diabetes)", "అధిక రక్తపోటు (High BP)", "గుండె సమస్యలు",
        "వంశపారంపర్య వ్యాధులు", "పుట్టుకతో వచ్చే లోపాలు", "ఇతర దీర్ఘకాలిక గమనికలు",
        "కుటుంబ ప్రొఫైల్ సేవ్ చేయండి", "మూసివేయి"
    )
    Language.HINDI -> FamilyUiTexts(
        "परिवार ID:", "ध्यान देने योग्य संकेत",
        "परिवार का चिकित्सा इतिहास दर्ज है। नियमित PHC परामर्श व फॉलो-अप की सलाह दी जाती है।",
        "जुड़े हुए परिवार के सदस्य", "अभी कोई अन्य सदस्य नहीं जुड़ा है।", "बच्चा", "गर्भवती", "प्रसूता",
        "एकल परिवार", "संयुक्त परिवार", "सदस्य", "भाई-बहन", "बच्चे",
        "मुख्य देखभालकर्ता", "अभिभावक फ़ोन", "घरेलू जानकारी", "पारिवारिक चिकित्सा इतिहास",
        "मधुमेह (डायबिटीज)", "उच्च रक्तचाप (हाई बीपी)", "हृदय संबंधी रोग",
        "आनुवंशिक रोग", "जन्मजात विकार", "अन्य दीर्घकालिक नोट्स",
        "परिवार प्रोफ़ाइल सहेजें", "बंद करें"
    )
    Language.KANNADA -> FamilyUiTexts(
        "ಕುಟುಂಬ ID:", "ಗಮನ ಸೂಚನೆ",
        "ಕುಟುಂಬದ ವೈದ್ಯಕೀಯ ಇತಿಹಾಸ ದಾಖಲಾಗಿದೆ. ನಿಯಮಿತ PHC ತಪಾಸಣೆ ಶಿಫಾರಸು ಮಾಡಲಾಗಿದೆ.",
        "ಸಂಬಂಧಿತ ಕುಟುಂಬ ಸದಸ್ಯರು", "ಇನ್ನೂ ಹೆಚ್ಚುವರಿ ಸದಸ್ಯರಿಲ್ಲ.", "ಮಗು", "ಗರ್ಭಿಣಿ", "ಬಾಣಂತಿ",
        "ವಿಭಕ್ತ ಕುಟುಂಬ", "ಅವಿಭಕ್ತ ಕುಟುಂಬ", "ಸದಸ್ಯರು", "ಸಹೋದರರು", "ಮಕ್ಕಳು",
        "ಪ್ರಮುಖ ಪಾಲಕರು", "ಪೋಷಕರ ಫೋನ್", "ಕುಟುಂಬದ ಮಾಹಿತಿ", "ಕುಟುಂಬ ವೈದ್ಯಕೀಯ ಇತಿಹಾಸ",
        "ಮಧುಮೇಹ", "ಅಧಿಕ ರಕ್ತದೊತ್ತಡ", "ಹೃದಯ ಸಂಬಂಧಿ ತೊಂದರೆಗಳು",
        "ಅನುವಂಶಿಕ ಕಾಯಿಲೆಗಳು", "ಜನ್ಮಜಾತ ದೋಷಗಳು", "ಇತರ ದೀರ್ಘಕಾಲೀನ ಟಿಪ್ಪಣಿ",
        "ಕುಟುಂಬ ಪ್ರೊಫೈಲ್ ಉಳಿಸಿ", "ಮುಚ್ಚಿ"
    )
    Language.MARATHI -> FamilyUiTexts(
        "कुटुंब ID:", "दक्षता सूचना",
        "कौटुंबिक वैद्यकीय इतिहास नोंदवला आहे. नियमित PHC तपासणीची शिफारस केली जाते.",
        "जोडलेले कुटुंब सदस्य", "अद्याप इतर सदस्य जोडलेले नाहीत.", "मूल", "गरोदर", "स्तनदा",
        "विभक्त कुटुंब", "एकत्र कुटुंब", "सदस्य", "भावंडे", "मुले",
        "मुख्य काळजीवाहू", "पालकांचा फोन", "घराची माहिती", "कौटुंबिक वैद्यकीय इतिहास",
        "मधुमेह", "उच्च रक्तदाब", "हृदयविकार",
        "आनुवंशिक आजार", "जन्मजात विकार", "इतर दीर्घकालीन नोंदी",
        "कुटुंब प्रोफाइल जतन करा", "बंद करा"
    )
    Language.TAMIL -> FamilyUiTexts(
        "குடும்ப ID:", "கவனிப்பு எச்சரிக்கை",
        "குடும்ப மருத்துவ வரலாறு பதிவாகியுள்ளது. தொடர்ந்து PHC மருத்துவர் ஆலோசனை பரிந்துரைக்கப்படுகிறது.",
        "இணைக்கப்பட்ட குடும்ப உறுப்பினர்கள்", "கூடுதல் உறுப்பினர்கள் இல்லை.", "குழந்தை", "கர்ப்பிணி", "பிரசவித்த தாய்",
        "தனிக் குடும்பம்", "கூட்டுக் குடும்பம்", "உறுப்பினர்", "சகோதரர்", "குழந்தைகள்",
        "முதன்மைப் பராமரிப்பாளர்", "பெற்றோர் தொலைபேசி", "வீட்டுத் தகவல்", "குடும்ப மருத்துவ வரலாறு",
        "சர்க்கரை நோய் (Diabetes)", "உயர் இரத்த அழுத்தம்", "இதய நோய்கள்",
        "பரம்பரை நோய்கள்", "பிறவிக் குறைபாடுகள்", "பிற நாள்பட்ட குறிப்புகள்",
        "குடும்ப விவரத்தைச் சேமி", "மூடு"
    )
    Language.ODIA -> FamilyUiTexts(
        "ପରିବାର ID:", "ଧ୍ୟାନ ସୂଚନା",
        "ପରିବାରର ଚିକିତ୍ସା ଇତିହାସ ପଞ୍ଜୀକୃତ ଅଛି। ନିୟମିତ PHC ପରାମର୍ଶ ପାଇଁ ସୁପାରିଶ କରାଯାଇଛି।",
        "ସଂଯୁକ୍ତ ପରିବାର ସଦସ୍ୟ", "ଅତିରିକ୍ତ ସଦସ୍ୟ ନାହାନ୍ତି।", "ଶିଶୁ", "ଗର୍ଭବତୀ", "ପ୍ରସୂତା",
        "ଏକକ ପରିବାର", "ଯୌଥ ପରିବାର", "ସଦସ୍ୟ", "ଭାଇଭଉଣୀ", "ଶିଶୁ",
        "ମୁଖ୍ୟ ଯତ୍ନକାରୀ", "ଅଭିଭାବକ ଫୋନ୍", "ପରିବାର ତଥ୍ୟ", "ପରିବାର ଚିକିତ୍ସା ଇତିହାସ",
        "ମଧୁମେହ", "ଉଚ୍ଚ ରକ୍ତଚାପ", "ହୃଦ୍‌ରୋଗ",
        "ବଂଶଗତ ରୋଗ", "ଜନ୍ମଗତ ବିକାର", "ଅନ୍ୟାନ୍ୟ ଦୀର୍ଘକାଳୀନ ତଥ୍ୟ",
        "ପରିବାର ପ୍ରୋଫାଇଲ୍ ସଞ୍ଚୟ କରନ୍ତୁ", "ବନ୍ଦ କରନ୍ତୁ"
    )
    Language.GUJARATI -> FamilyUiTexts(
        "પરિવાર ID:", "ધ્યાન સૂચના",
        "કૌટુંબિક તબીબી ઇતિહાસ નોંધાયેલ છે. નિયમિત PHC સલાહ સૂચવવામાં આવે છે.",
        "જોડાયેલા કુટુંબના સભ્યો", "હજી સુધી અન્ય સભ્યો જોડાયેલા નથી.", "બાળક", "ગર્ભવતી", "પ્રસૂતા",
        "વિભક્ત કુટુંબ", "સંયુક્ત કુટુંબ", "સભ્યો", "ભાઈ-બહેન", "બાળકો",
        "મુખ્ય સંભાળ રાખનાર", "વાલીનો ફોન", "ઘરની માહિતી", "કૌટુંબિક તબીબી ઇતિહાસ",
        "મધુમેહ (ડાયાબિટીસ)", "હાઈ બીપી", "હૃદયના રોગો",
        "વારસાગત રોગો", "જન્મજાત ખામીઓ", "અન્ય લાંબા ગાળાની નોંધ",
        "પરિવાર પ્રોફાઇલ સાચવો", "બંધ કરો"
    )
    Language.PUNJABI -> FamilyUiTexts(
        "ਪਰਿਵਾਰ ID:", "ਧਿਆਨ ਸੰਕੇਤ",
        "ਪਰਿਵਾਰਕ ਡਾਕਟਰੀ ਇਤਿਹਾਸ ਦਰਜ ਹੈ। ਨਿਯਮਤ PHC ਸਲਾਹ ਅਤੇ ਫਾਲੋ-ਅੱਪ ਦੀ ਸਿਫਾਰਸ਼ ਕੀਤੀ ਜਾਂਦੀ ਹੈ।",
        "ਜੁੜੇ ਹੋਏ ਪਰਿਵਾਰਕ ਮੈਂਬਰ", "ਅਜੇ ਕੋਈ ਹੋਰ ਮੈਂਬਰ ਨਹੀਂ ਜੁੜਿਆ।", "ਬੱਚਾ", "ਗਰਭਵਤੀ", "ਜਣੇਪੇ ਤੋਂ ਬਾਅਦ ਮਾਂ",
        "ਛੋਟਾ ਪਰਿਵਾਰ", "ਸਾਂਝਾ ਪਰਿਵਾਰ", "ਮੈਂਬਰ", "ਭੈਣ-ਭਰਾ", "ਬੱਚੇ",
        "ਮੁੱਖ ਦੇਖਭਾਲਕਰਤਾ", "ਮਾਪਿਆਂ ਦਾ ਫ਼ੋਨ", "ਘਰ ਦੀ ਜਾਣਕਾਰੀ", "ਪਰਿਵਾਰਕ ਡਾਕਟਰੀ ਇਤਿਹਾਸ",
        "ਸ਼ੂਗਰ (ਡਾਇਬਟੀਜ਼)", "ਹਾਈ ਬੀਪੀ", "ਦਿਲ ਦੀਆਂ ਬੀਮਾਰੀਆਂ",
        "ਜੱਦੀ ਬੀਮਾਰੀਆਂ", "ਜਮਾਂਦਰੂ ਵਿਕਾਰ", "ਹੋਰ ਲੰਬੇ ਸਮੇਂ ਦੇ ਨੋਟਸ",
        "ਪਰਿਵਾਰ ਪ੍ਰੋਫਾਈਲ ਸੇਵ ਕਰੋ", "ਬੰਦ ਕਰੋ"
    )
    Language.ENGLISH -> FamilyUiTexts(
        "Family ID:", "Attention Flag (Non-Diagnostic)",
        "Documented family medical history present. Recommend periodic PHC consultation and follow-up.",
        "Linked Household Beneficiaries", "No additional linked members yet.", "Child", "Pregnant", "Postnatal",
        "Nuclear Family", "Joint Family", "Members", "Siblings", "Children",
        "Primary Caregiver", "Guardian Phone", "Household Info", "Family Medical History",
        "Diabetes", "Hypertension (High BP)", "Cardiovascular Conditions",
        "Hereditary Conditions", "Congenital Disorders", "Other Chronic Notes",
        "Save Family Profile", "Close"
    )
}

@Composable
fun FamilyProfileDialog(
    family: FamilyProfileEntity,
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    onDismiss: () -> Unit
) {
    val lang = state.currentLanguage
    val ui = familyUiTextsFor(lang)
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
                Text(ExtendedStrings.familyHistoryTitle(lang), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("${ui.familyIdPrefix} ${family.familyId} • ${family.headOfFamily}", fontSize = 11.5.sp, color = Color(0xFF1B4F72))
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
                        Text(ui.attentionFlagTitle, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF9A7D0A))
                        Text(ui.attentionFlagDesc, fontSize = 11.sp, color = Color(0xFF7D6608))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEBF5FB))
                        .padding(8.dp)
                ) {
                    Text(ui.linkedBeneficiaries, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF1B4F72))
                    if (linkedChildren.isEmpty() && linkedPregnant.isEmpty() && linkedPostnatal.isEmpty()) {
                        Text(ui.noLinkedMembers, fontSize = 11.sp)
                    } else {
                        linkedChildren.forEach { Text("• ${ui.childRole}: ${it.name} (${ExtendedStrings.ageLabel(lang, it.ageMonths, it.ageYears)})", fontSize = 11.sp) }
                        linkedPregnant.forEach { Text("• ${ui.pregRole}: ${it.name} (${MaternalStrings.trimester(it.trimester, lang)})", fontSize = 11.sp) }
                        linkedPostnatal.forEach { Text("• ${ui.pncRole}: ${it.name} (${MaternalStrings.newbornLabel(lang)}: ${it.newbornName})", fontSize = 11.sp) }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = familyType == "NUCLEAR", onClick = { familyType = "NUCLEAR" }, label = { Text(ui.nuclearLabel, fontSize = 11.sp) })
                    FilterChip(selected = familyType == "JOINT", onClick = { familyType = "JOINT" }, label = { Text(ui.jointLabel, fontSize = 11.sp) })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = totalMembersText, onValueChange = { totalMembersText = it }, label = { Text(ui.membersLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = siblingsText, onValueChange = { siblingsText = it }, label = { Text(ui.siblingsLabel) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = childrenCountText, onValueChange = { childrenCountText = it }, label = { Text(ui.childrenLabel) }, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = primaryCaregiver, onValueChange = { primaryCaregiver = it }, label = { Text(ui.caregiverLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(ui.phoneLabel) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = householdNotes, onValueChange = { householdNotes = it }, label = { Text(ui.householdNotesLabel) }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.padding(top = 2.dp))
                Text(ui.medicalHistoryTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                MedicalHistoryCheck(ui.diabetesLabel, hasDiabetes) { hasDiabetes = it }
                MedicalHistoryCheck(ui.hypertensionLabel, hasHypertension) { hasHypertension = it }
                MedicalHistoryCheck(ui.cardioLabel, hasCardio) { hasCardio = it }
                MedicalHistoryCheck(ui.hereditaryLabel, hasHereditary) { hasHereditary = it }
                MedicalHistoryCheck(ui.congenitalLabel, hasCongenital) { hasCongenital = it }
                OutlinedTextField(value = otherChronic, onValueChange = { otherChronic = it }, label = { Text(ui.otherChronicLabel) }, modifier = Modifier.fillMaxWidth())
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
            ) { Text(ui.saveBtn, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(ui.closeBtn) } }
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
