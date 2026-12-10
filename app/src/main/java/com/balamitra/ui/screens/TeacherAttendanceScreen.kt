package com.balamitra.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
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
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.data.local.ChildEntity
import com.balamitra.domain.biometric.MatchStatus
import com.balamitra.ui.state.BalamitraUiState
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack

@Composable
fun TeacherAttendanceScreen(
    state: BalamitraUiState,
    viewModel: BalamitraViewModel,
    modifier: Modifier = Modifier
) {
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

    val enrolledIds = state.faceTemplates.map { it.childId }.toSet()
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
                text = "On-device encrypted facial templates • Manual attendance always available (never compulsory)",
                fontSize = 11.5.sp,
                color = Color(0xFF566573)
            )
        }

        // Daily & Monthly Summary Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Today's Attendance", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            Text("$todayPresentCount / ${state.children.size} Present", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepBlack)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Face Templates Enrolled", fontSize = 11.sp, color = Color(0xFF1B4F72), fontWeight = FontWeight.Bold)
                            Text("${state.faceTemplates.size} Students", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Facial Scans Today: $facialMarkedCount • Monthly Records Logged: ${state.monthlyAttendanceRecords.size}",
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
                        Text("Scan Student(s) for Auto-Attendance", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Detects up to 5 faces on-device, prevents duplicate daily attendance, and separates uncertain matches.",
                        fontSize = 11.sp,
                        color = Color(0xFF566573)
                    )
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
                        Text("Open Camera & Identify Faces", fontWeight = FontWeight.Bold)
                    }

                    lastScannedBitmap?.let { bmp ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = "Scanned frame", modifier = Modifier.height(120.dp).clip(RoundedCornerShape(10.dp)))
                    }

                    if (state.lastFaceMatchOutcomes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Scan Verification Results:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                                        MatchStatus.UNCERTAIN -> "⚠ Uncertain: ${outcome.matchedTemplate?.childName ?: "Unknown"} (${(outcome.confidence * 100).toInt()}%) — Verify Manually"
                                        MatchStatus.UNIDENTIFIED -> "✕ Face #${outcome.faceIndex + 1} Unidentified"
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
                                    ) { Text("Verify", fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Student Roster: Face Enrollment (with Consent + Delete) + Manual Attendance
        item {
            Text("Student Roster — Biometric Enrollment & Manual Attendance", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        items(state.children) { child ->
            val hasFace = enrolledIds.contains(child.id)
            val isPresent = state.attendanceMap[child.id] ?: false
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${child.name} (${child.ageYears}y)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(12.dp), tint = if (hasFace) Color(0xFF2E7D32) else Color(0xFF95A5A6))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (hasFace) "Encrypted Face Enrolled" else "Manual Mode Only",
                                fontSize = 10.5.sp,
                                color = if (hasFace) Color(0xFF2E7D32) else Color(0xFF7F8C8D)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (hasFace) {
                            IconButton(onClick = { viewModel.withdrawFaceConsentAndDelete(child.id, child.name) }) {
                                Icon(Icons.Default.DeleteForever, contentDescription = "Withdraw consent & delete face", tint = Color(0xFFC0392B))
                            }
                        } else {
                            OutlinedButton(onClick = { enrollTargetChild = child }) {
                                Text("Enroll Face", fontSize = 10.5.sp)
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
                            Text(if (isPresent) "Present" else "Absent", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    enrollTargetChild?.let { child ->
        EnrollFaceConsentDialog(
            child = child,
            onDismiss = { enrollTargetChild = null },
            onEnrolled = { bmp, guardian ->
                viewModel.enrollChildFace(child, bmp, guardian)
                enrollTargetChild = null
            }
        )
    }
}

@Composable
private fun EnrollFaceConsentDialog(
    child: ChildEntity,
    onDismiss: () -> Unit,
    onEnrolled: (Bitmap, String) -> Unit
) {
    var consent by remember { mutableStateOf(false) }
    var guardianName by remember { mutableStateOf(child.motherName) }
    var captured by remember { mutableStateOf<Bitmap?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) captured = bmp
    }

    val enrollCameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try { launcher.launch(null) } catch (_: Throwable) {}
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enroll Face Template — ${child.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Biometric facial templates are encrypted and stored strictly on this device. Parents may withdraw consent and delete data anytime.",
                    fontSize = 11.5.sp,
                    color = Color(0xFF485460)
                )
                OutlinedTextField(value = guardianName, onValueChange = { guardianName = it }, label = { Text("Parent / Guardian Name") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it })
                    Text("Parental/Guardian biometric consent granted", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
                if (consent) {
                    Button(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                try { launcher.launch(null) } catch (_: Throwable) {}
                            } else {
                                enrollCameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellowPrimary, contentColor = DeepBlack)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (captured == null) "Capture Child Photo" else "Retake Photo ✓")
                    }
                    captured?.let { bmp ->
                        Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.height(100.dp).clip(RoundedCornerShape(8.dp)))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = consent && captured != null,
                onClick = { captured?.let { onEnrolled(it, guardianName) } },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60), contentColor = Color.White)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save Encrypted Template")
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
