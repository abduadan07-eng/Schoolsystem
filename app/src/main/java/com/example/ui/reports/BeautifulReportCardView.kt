package com.example.ui.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.ExamResult
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.repository.SchoolRepository
import com.example.localization.AppStrings
import com.example.ui.components.AvatarImage
import com.example.ui.components.VibrantGradientButton
import com.example.ui.components.VibrantTintedButton
import com.example.ui.theme.AmberBackground
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.BronzeBurnished
import com.example.ui.theme.BronzeLight
import com.example.ui.theme.CrimsonRibbon
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldImperial
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedBackground
import com.example.ui.theme.RedDanger
import com.example.ui.theme.SilverLight
import com.example.ui.theme.SilverPlatinum
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletBackground
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BeautifulReportCardView(
    result: ExamResult,
    student: Student?,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val remarkText = result.teacherRemarks.ifBlank {
        strings.autoRemarkForPercentage(result.percentage)
    }
    val reportDate = SchoolRepository.todayIsoDate()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.5.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Curved Royal Blue & Gold Wave Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val navyPath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.72f)
                        quadraticTo(w * 0.72f, h * 0.96f, w * 0.45f, h * 0.78f)
                        quadraticTo(w * 0.18f, h * 0.60f, 0f, h * 0.84f)
                        close()
                    }
                    drawPath(
                        path = navyPath,
                        brush = Brush.horizontalGradient(listOf(NavyDark, NavyPrimary, NavyLight))
                    )
                    val goldWave = Path().apply {
                        moveTo(0f, h * 0.84f)
                        quadraticTo(w * 0.18f, h * 0.60f, w * 0.45f, h * 0.78f)
                        quadraticTo(w * 0.72f, h * 0.96f, w, h * 0.72f)
                        lineTo(w, h * 0.80f)
                        quadraticTo(w * 0.72f, h * 1.04f, w * 0.45f, h * 0.86f)
                        quadraticTo(w * 0.18f, h * 0.68f, 0f, h * 0.92f)
                        close()
                    }
                    drawPath(path = goldWave, color = GoldBright)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.dp, GoldBright, CircleShape)
                            .padding(3.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.school_logo),
                            contentDescription = schoolConfig.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = schoolConfig.name.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = schoolConfig.motto,
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${schoolConfig.academicYear} • ${schoolConfig.phone}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1
                        )
                    }
                }

                // Floating Exam Result Report Pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = GoldImperial,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, Color.White)
                ) {
                    Text(
                        text = strings.examResultReportHeader,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }

            // 3-Column Top Section: Photo | Ice-Blue Info Box | Tiered Position Rosette Medal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .border(2.5.dp, GoldBright, CircleShape)
                        .padding(2.dp)
                ) {
                    AvatarImage(
                        photoBase64 = student?.photoUrl.orEmpty(),
                        fullName = result.studentName,
                        size = 64.dp,
                        borderColor = NavyPrimary
                    )
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = BlueSurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, BlueSecondary.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = result.studentName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${result.studentId} • ${result.className}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = NavyPrimary
                        )
                        Text(
                            text = result.examName,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                PositionRosetteMedal(
                    position = result.position,
                    modifier = Modifier.size(68.dp)
                )
            }

            // Subject Marks Table
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSoft),
                color = Color.White
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NavyPrimary)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(26.dp)
                        )
                        Text(
                            text = strings.subjectCol,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.marksCol,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(64.dp)
                        )
                        Text(
                            text = strings.gradeCol,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(56.dp)
                        )
                    }

                    val entries = result.subjectMarks.entries.toList()
                    entries.forEachIndexed { idx, (subject, mark) ->
                        val rowBg = if (idx % 2 == 0) Color.White else Color(0xFFF8FAFC)
                        val subjectGrade = SchoolConfig.computeGrade(mark, schoolConfig.gradingScale)
                        val (gradeColor, gradeBg) = gradePillColors(subjectGrade)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.width(26.dp)
                            )
                            Text(
                                text = subject,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (mark % 1.0 == 0.0) mark.toInt().toString() else String.format("%.1f", mark),
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NavyDark,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(64.dp)
                            )
                            Box(
                                modifier = Modifier.width(56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = gradeBg
                                ) {
                                    Text(
                                        text = subjectGrade,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = gradeColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        if (idx < entries.lastIndex) {
                            HorizontalDivider(color = BorderSoft.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3 Colorful Metric Cards: Total Marks | Average | Position
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniCard(
                    label = strings.totalMarksLabel,
                    value = "${result.totalObtained.toInt()}/${result.totalMax.toInt()}",
                    accent = NavyPrimary,
                    bg = BlueSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = strings.averageLabel,
                    value = "${String.format("%.1f", result.percentage)}% (${result.grade})",
                    accent = GreenAccent,
                    bg = GreenBackground,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = strings.positionLabel,
                    value = strings.positionLabelText(result.position),
                    accent = VioletAccent,
                    bg = VioletBackground,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Teacher's Reply Card with Cursive Vector Signature
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(14.dp),
                color = AmberBackground.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.teachersReplyLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberDark
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = remarkText,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    // Cursive vector signature
                    Canvas(modifier = Modifier.size(width = 78.dp, height = 36.dp)) {
                        val sig = Path().apply {
                            moveTo(4f, size.height * 0.7f)
                            cubicTo(
                                size.width * 0.18f, size.height * 0.1f,
                                size.width * 0.32f, size.height * 0.9f,
                                size.width * 0.48f, size.height * 0.35f
                            )
                            cubicTo(
                                size.width * 0.58f, size.height * 0.15f,
                                size.width * 0.66f, size.height * 0.85f,
                                size.width * 0.85f, size.height * 0.4f
                            )
                            lineTo(size.width * 0.96f, size.height * 0.55f)
                        }
                        drawPath(
                            path = sig,
                            color = NavyPrimary,
                            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Bottom Gold/Navy Wave + Report Date Pill + Circular Official Stamp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val goldWave = Path().apply {
                        moveTo(0f, h * 0.35f)
                        quadraticTo(w * 0.35f, h * 0.05f, w * 0.65f, h * 0.35f)
                        quadraticTo(w * 0.85f, h * 0.55f, w, h * 0.25f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = goldWave, color = GoldBright)

                    val navyWave = Path().apply {
                        moveTo(0f, h * 0.48f)
                        quadraticTo(w * 0.35f, h * 0.18f, w * 0.65f, h * 0.48f)
                        quadraticTo(w * 0.85f, h * 0.68f, w, h * 0.38f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = navyWave, color = NavyPrimary)
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, GoldBright)
                    ) {
                        Text(
                            text = "${strings.reportDateLabel}: $reportDate",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = NavyDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    OfficialSealBadge(text = strings.officialStampText)
                }
            }
        }
    }
}

@Composable
fun PositionRosetteMedal(
    position: Long,
    modifier: Modifier = Modifier
) {
    val (outerColor, innerColor, ribbonColor) = when (position) {
        1L -> Triple(GoldImperial, GoldBright, CrimsonRibbon)
        2L -> Triple(SilverPlatinum, SilverLight, BlueSecondary)
        3L -> Triple(BronzeBurnished, BronzeLight, GreenAccent)
        else -> Triple(NavyPrimary, BlueSurface, NavyLight)
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val r = size.minDimension * 0.32f

            // Ribbons
            val leftRibbon = Path().apply {
                moveTo(cx - r * 0.45f, cy + r * 0.4f)
                lineTo(cx - r * 0.85f, size.height * 0.96f)
                lineTo(cx - r * 0.35f, size.height * 0.84f)
                lineTo(cx - r * 0.05f, size.height * 0.96f)
                close()
            }
            val rightRibbon = Path().apply {
                moveTo(cx + r * 0.45f, cy + r * 0.4f)
                lineTo(cx + r * 0.05f, size.height * 0.96f)
                lineTo(cx + r * 0.35f, size.height * 0.84f)
                lineTo(cx + r * 0.85f, size.height * 0.96f)
                close()
            }
            drawPath(leftRibbon, color = ribbonColor)
            drawPath(rightRibbon, color = ribbonColor)

            if (position in 1L..3L) {
                // Scalloped Rosette Seal
                val points = 16
                val rosette = Path()
                for (i in 0 until points * 2) {
                    val angle = (i * Math.PI / points).toFloat()
                    val rad = if (i % 2 == 0) r * 1.12f else r * 0.92f
                    val px = cx + rad * cos(angle)
                    val py = cy + rad * sin(angle)
                    if (i == 0) rosette.moveTo(px, py) else rosette.lineTo(px, py)
                }
                rosette.close()
                drawPath(rosette, color = outerColor)
                drawCircle(color = innerColor, radius = r * 0.78f, center = Offset(cx, cy))
                drawCircle(
                    color = Color.White,
                    radius = r * 0.78f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5f)
                )
            } else {
                // Clean Academic Shield for 4th+
                val shield = Path().apply {
                    moveTo(cx - r, cy - r * 0.8f)
                    lineTo(cx + r, cy - r * 0.8f)
                    lineTo(cx + r, cy + r * 0.2f)
                    quadraticTo(cx + r * 0.6f, cy + r * 0.95f, cx, cy + r * 1.15f)
                    quadraticTo(cx - r * 0.6f, cy + r * 0.95f, cx - r, cy + r * 0.2f)
                    close()
                }
                drawPath(shield, color = outerColor)
                drawPath(
                    shield,
                    color = GoldBright,
                    style = Stroke(width = 2.5f)
                )
            }
        }
        Text(
            text = if (position > 0) "#$position" else "-",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (position in 1L..3L) NavyDark else Color.White,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun MetricMiniCard(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OfficialSealBadge(text: String) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.92f),
        border = BorderStroke(2.dp, NavyPrimary)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .padding(4.dp)
                .border(1.dp, GoldImperial, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.take(16),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, lineHeight = 8.sp),
                fontWeight = FontWeight.ExtraBold,
                color = NavyPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StudentReportPreviewDialog(
    result: ExamResult,
    student: Student?,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    onFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showCelebration by remember(result.id) { mutableStateOf(result.position in 1L..3L) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyDark.copy(alpha = 0.85f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .then(if (showCelebration) Modifier.blur(8.dp) else Modifier)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${result.studentName} • ${result.examName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    BeautifulReportCardView(
                        result = result,
                        student = student,
                        schoolConfig = schoolConfig,
                        strings = strings
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VibrantGradientButton(
                        text = strings.downloadPdf,
                        icon = Icons.Rounded.Download,
                        onClick = {
                            val uri = ReportCardPdfGenerator.saveAndOpenPdf(
                                context = context,
                                result = result,
                                student = student,
                                schoolConfig = schoolConfig,
                                strings = strings
                            )
                            onFeedback(if (uri != null) strings.pdfSavedMsg else strings.pdfFailedMsg)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "download_report_pdf"
                    )
                    VibrantTintedButton(
                        text = strings.print,
                        icon = Icons.Rounded.Print,
                        onClick = {
                            ReportCardPdfGenerator.printReportCard(
                                context = context,
                                result = result,
                                student = student,
                                schoolConfig = schoolConfig,
                                strings = strings
                            )
                        },
                        testTag = "print_report_pdf"
                    )
                    VibrantTintedButton(
                        text = strings.share,
                        icon = Icons.Rounded.Share,
                        tintColor = GreenAccent,
                        containerColor = GreenBackground,
                        onClick = {
                            ReportCardPdfGenerator.sharePdf(
                                context = context,
                                result = result,
                                student = student,
                                schoolConfig = schoolConfig,
                                strings = strings
                            )
                        },
                        testTag = "share_report_pdf"
                    )
                }
            }

            TopThreeConfettiOverlay(
                visible = showCelebration,
                position = result.position,
                studentName = result.studentName,
                strings = strings,
                onDismiss = { showCelebration = false }
            )
        }
    }
}

private fun gradePillColors(grade: String): Pair<Color, Color> = when {
    grade.startsWith("A") -> GreenAccent to GreenBackground
    grade == "B" -> BlueSecondary to BlueSurface
    grade == "C" || grade == "D" -> AmberDark to AmberBackground
    else -> RedDanger to RedBackground
}
