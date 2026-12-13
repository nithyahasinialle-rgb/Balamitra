package com.balamitra.ui.components

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.balamitra.core.localization.LocalAppStrings
import com.balamitra.core.model.Language
import java.util.Locale

private fun shareParentLabel(lang: Language): String = when (lang) {
    Language.TELUGU -> "తల్లిదండ్రులకు షేర్ చేయండి"
    Language.HINDI -> "अभिभावक को भेजें"
    Language.KANNADA -> "ಪೋಷಕರಿಗೆ ಹಂಚಿಕೊಳ್ಳಿ"
    Language.MARATHI -> "पालकांना पाठवा"
    Language.TAMIL -> "பெற்றோருக்குப் பகிரவும்"
    Language.ODIA -> "ଅଭିଭାବକଙ୍କୁ ପଠାନ୍ତୁ"
    Language.GUJARATI -> "વાલીને મોકલો"
    Language.PUNJABI -> "ਮਾਪਿਆਂ ਨਾਲ ਸਾਂਝਾ ਕਰੋ"
    Language.ENGLISH -> "Share with Parent"
}

private fun ttsUnavailableMsg(lang: Language): String = when (lang) {
    Language.TELUGU -> "ఈ ఫోన్‌లో ఆడియో వాయిస్ అందుబాటులో లేదు."
    Language.HINDI -> "इस फोन में इस भाषा की आवाज़ उपलब्ध नहीं है।"
    Language.KANNADA -> "ಈ ಫೋನ್‌ನಲ್ಲಿ ಧ್ವನಿ ಪ್ಯಾಕ್ ಲಭ್ಯವಿಲ್ಲ."
    Language.MARATHI -> "या फोनवर ऑडिओ आवाज उपलब्ध नाही."
    Language.TAMIL -> "இந்த மொபைலில் குரல் இயக்கி கிடைக்கவில்லை."
    Language.ODIA -> "ଏହି ଫୋନ୍‌ରେ ଭଏସ୍ ପ୍ୟାକ୍ ଉପଲବ୍ଧ ନାହିଁ।"
    Language.GUJARATI -> "આ ફોનમાં વૉઇસ ઉપલબ્ધ નથી."
    Language.PUNJABI -> "ਇਸ ਫ਼ੋਨ ਵਿੱਚ ਆਵਾਜ਼ ਉਪਲਬਧ ਨਹੀਂ ਹੈ।"
    Language.ENGLISH -> "Device voice synthesizer unavailable for this language."
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentExplainDialog(
    childName: String,
    messageText: String,
    homeTip: String,
    currentLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    var isPlayingAudio by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isPlayingAudio = true
                }
                override fun onDone(utteranceId: String?) {
                    isPlayingAudio = false
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isPlayingAudio = false
                }
            })
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                tts.stop()
                tts.shutdown()
            } catch (_: Throwable) {}
        }
    }

    Dialog(onDismissRequest = {
        try { tts.stop() } catch (_: Throwable) {}
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = s.parentExplainTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = s.parentExplainSubtitle(childName),
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 11.5.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // All 9 language switcher chips wrapping cleanly across rows
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Language.values().forEach { lang ->
                        val isSelected = currentLanguage == lang
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFF4F6F6))
                                .clickable {
                                    try { tts.stop() } catch (_: Throwable) {}
                                    isPlayingAudio = false
                                    onLanguageSelected(lang)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = lang.nativeName,
                                color = if (isSelected) Color.White else Color(0xFF2C3E50),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // What to say to parent
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2E9)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = s.whatToSayParent,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFBA4A00),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = messageText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF6E2C00),
                            lineHeight = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Simple home game
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F8F5)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = s.simpleHomeActivity,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF117A65),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = homeTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF0E6251)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Working Read Aloud Button (Android TextToSpeech in selected language)
                OutlinedButton(
                    onClick = {
                        if (!ttsReady) {
                            Toast.makeText(context, ttsUnavailableMsg(currentLanguage), Toast.LENGTH_SHORT).show()
                            return@OutlinedButton
                        }
                        if (isPlayingAudio) {
                            try { tts.stop() } catch (_: Throwable) {}
                            isPlayingAudio = false
                        } else {
                            val targetLocale = Locale.forLanguageTag(currentLanguage.localeTag)
                            val avail = tts.setLanguage(targetLocale)
                            if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                                Toast.makeText(context, ttsUnavailableMsg(currentLanguage), Toast.LENGTH_SHORT).show()
                            } else {
                                tts.setSpeechRate(0.92f)
                                val spokenBody = "$messageText. $homeTip"
                                isPlayingAudio = true
                                tts.speak(spokenBody, TextToSpeech.QUEUE_FLUSH, null, "bm_parent_${currentLanguage.code}")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read aloud",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPlayingAudio) s.btnSpeaking(currentLanguage.nativeName) else s.btnReadAloud(currentLanguage.nativeName))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 1-Tap Share to WhatsApp / SMS for Parents
                OutlinedButton(
                    onClick = {
                        val shareBody = "${s.parentExplainSubtitle(childName)}\n\n$messageText\n\n${s.simpleHomeActivity}:\n$homeTip"
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                        }
                        try {
                            context.startActivity(Intent.createChooser(sendIntent, shareParentLabel(currentLanguage)))
                        } catch (_: Throwable) {}
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(shareParentLabel(currentLanguage), fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        try { tts.stop() } catch (_: Throwable) {}
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(s.btnDone)
                }
            }
        }
    }
}
