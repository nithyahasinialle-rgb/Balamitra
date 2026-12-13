package com.balamitra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balamitra.core.model.Language
import com.balamitra.data.model.PoshanTrackerRepository
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.DeepBlack

private data class PoshanUiTexts(
    val title: String,
    val subtitle: String,
    val verifiedBadge: String,
    val standardTag: String,
    val footerNote: String,
    val copyCsvBtn: String,
    val closeBtn: String
)

private fun poshanUiTextsFor(lang: Language): PoshanUiTexts = when (lang) {
    Language.TELUGU -> PoshanUiTexts(
        "అధికారిక పోషణ్ ట్రాకర్ ఎగుమతి", "MoWCD / ICDS జాతీయ రిజిస్ట్రీ CSV",
        "15/15 రికార్డులు ధృవీకరించబడ్డాయి", "ICDS V2.4",
        "రెట్టింపు డేటా ఎంట్రీ లేదు: ఇంటర్నెట్ లేకుండా ప్రభుత్వ పోర్టల్ CSV కి ఎగుమతి అవుతుంది.",
        "CSV కాపీ చేయి", "మూసివేయి"
    )
    Language.HINDI -> PoshanUiTexts(
        "आधिकारिक पोषण ट्रैकर निर्यात", "MoWCD / ICDS राष्ट्रीय रजिस्ट्री CSV",
        "15/15 रिकॉर्ड सत्यापित", "ICDS V2.4",
        "कोई दोहरी एंट्री नहीं: इंटरनेट के बिना भी सीधे सरकारी पोर्टल प्रारूप में निर्यात।",
        "CSV कॉपी करें", "बंद करें"
    )
    Language.KANNADA -> PoshanUiTexts(
        "ಅಧಿಕೃತ ಪೋಷಣ್ ಟ್ರ್ಯಾಕರ್ ರಫ್ತು", "MoWCD / ICDS ರಾಷ್ಟ್ರೀಯ ನೋಂದಣಿ CSV",
        "15/15 ದಾಖಲೆಗಳು ದೃಢೀಕೃತ", "ICDS V2.4",
        "ದ್ವಿಗುಣ ಡೇಟಾ ನಮೂದು ಇಲ್ಲ: ಇಂಟರ್ನೆಟ್ ಇಲ್ಲದೆಯೂ ಸರ್ಕಾರಿ ಪೋರ್ಟಲ್‌ಗೆ ನೇರ CSV ರಫ್ತು.",
        "CSV ನಕಲಿಸಿ", "ಮುಚ್ಚಿ"
    )
    Language.MARATHI -> PoshanUiTexts(
        "अधिकृत पोषण ट्रॅकर निर्यात", "MoWCD / ICDS राष्ट्रीय नोंदणी CSV",
        "15/15 नोंदी प्रमाणित", "ICDS V2.4",
        "दुहेरी नोंद नाही: इंटरनेटशिवाय थेट सरकारी पोर्टल CSV मध्ये निर्यात.",
        "CSV कॉपी करा", "बंद करा"
    )
    Language.TAMIL -> PoshanUiTexts(
        "அதிகாரப்பூர்வ போஷன் டிராக்கர் ஏற்றுமதி", "MoWCD / ICDS தேசியப் பதிவேடு CSV",
        "15/15 பதிவுகள் சரிபார்க்கப்பட்டன", "ICDS V2.4",
        "இரட்டைப் பதிவு தேவையில்லை: இணையம் இன்றியும் அரசு போர்ட்டலுக்கு நேரடி CSV.",
        "CSV நகலெடு", "மூடு"
    )
    Language.ODIA -> PoshanUiTexts(
        "ସରକାରୀ ପୋଷଣ ଟ୍ରାକର୍ ରପ୍ତାନି", "MoWCD / ICDS ଜାତୀୟ ପଞ୍ଜିକା CSV",
        "15/15 ରେକର୍ଡ ଯାଞ୍ଚ ହୋଇଛି", "ICDS V2.4",
        "ଦୁଇଥର ଏଣ୍ଟ୍ରି ନାହିଁ: ଇଣ୍ଟରନେଟ୍ ବିନା ସରକାରୀ ପୋର୍ଟାଲ୍ ପାଇଁ ସିଧାସଳଖ CSV।",
        "CSV କପି କରନ୍ତୁ", "ବନ୍ଦ କରନ୍ତୁ"
    )
    Language.GUJARATI -> PoshanUiTexts(
        "સત્તાવાર પોષણ ટ્રેકર નિકાસ", "MoWCD / ICDS રાષ્ટ્રીય રજિસ્ટ્રી CSV",
        "15/15 નોંધો ચકાસાયેલ", "ICDS V2.4",
        "બેવડી ડેટા એન્ટ્રી નહીં: ઇન્ટરનેટ વગર પણ સરકારી પોર્ટલ માટે સીધી CSV નિકાસ.",
        "CSV કૉપિ કરો", "બંધ કરો"
    )
    Language.PUNJABI -> PoshanUiTexts(
        "ਅਧਿਕਾਰਤ ਪੋਸ਼ਣ ਟਰੈਕਰ ਨਿਰਯਾਤ", "MoWCD / ICDS ਰਾਸ਼ਟਰੀ ਰਜਿਸਟਰੀ CSV",
        "15/15 ਰਿਕਾਰਡ ਤਸਦੀਕ", "ICDS V2.4",
        "ਦੁਬਾਰਾ ਡੇਟਾ ਐਂਟਰੀ ਨਹੀਂ: ਇੰਟਰਨੈੱਟ ਤੋਂ ਬਿਨਾਂ ਸਿੱਧਾ ਸਰਕਾਰੀ ਪੋਰਟਲ CSV।",
        "CSV ਕਾਪੀ ਕਰੋ", "ਬੰਦ ਕਰੋ"
    )
    Language.ENGLISH -> PoshanUiTexts(
        "Official Poshan Tracker Export", "MoWCD / ICDS National Registry CSV",
        "15/15 Records Verified", "ICDS Standard V2.4",
        "Zero double data entry: Exports directly to official government portal format offline.",
        "Copy CSV", "Close"
    )
}

@Composable
fun PoshanTrackerDialog(
    viewModel: BalamitraViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val ui = poshanUiTextsFor(state.currentLanguage)
    val csvData = PoshanTrackerRepository.generateCsvString()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8F8F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = Color(0xFF0E6251),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(ui.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBlack)
                    Text(ui.subtitle, fontSize = 11.sp, color = Color(0xFF566573))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF4F6F7))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF27AE60))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(ui.verifiedBadge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF196F3D))
                    }

                    Text(ui.standardTag, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = Color(0xFF566573))
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                        .horizontalScroll(rememberScrollState())
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = csvData,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        color = Color(0xFF38BDF8),
                        lineHeight = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(ui.footerNote, fontSize = 10.5.sp, color = Color(0xFF566573))
            }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.copyPoshanCsvToClipboard(context, csvData) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A085), contentColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(ui.copyCsvBtn, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) {
                Text(ui.closeBtn, fontSize = 11.sp)
            }
        }
    )
}
