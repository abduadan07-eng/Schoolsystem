package com.example.ui.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExamResult
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.localization.AppStrings
import com.example.ui.components.StatusBadge
import com.example.ui.components.VibrantGradientButton
import com.example.ui.components.VibrantTintedButton
import com.example.ui.theme.AmberBackground
import com.example.ui.theme.AmberDark
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletBackground

@Composable
fun StudentResultSummaryCard(
    result: ExamResult,
    student: Student?,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    onPreview: () -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview)
            .testTag("result_summary_card_${result.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.examName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${result.studentName} • ${result.className}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(
                    text = strings.positionLabelText(result.position),
                    color = if (result.position in 1L..3L) AmberDark else VioletAccent,
                    backgroundColor = if (result.position in 1L..3L) AmberBackground else VioletBackground
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(strings.totalMarksLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "${result.totalObtained.toInt()}/${result.totalMax.toInt()}",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(strings.averageLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "${String.format("%.1f", result.percentage)}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = GreenAccent
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(strings.gradeCol, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    StatusBadge(
                        text = result.grade,
                        color = BlueSecondary,
                        backgroundColor = BlueSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VibrantGradientButton(
                    text = strings.preview,
                    icon = Icons.Rounded.Visibility,
                    onClick = onPreview,
                    modifier = Modifier.weight(1f),
                    testTag = "preview_result_${result.id}"
                )
                VibrantTintedButton(
                    text = "PDF",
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
                    testTag = "download_result_${result.id}"
                )
                VibrantTintedButton(
                    text = strings.print,
                    icon = Icons.Rounded.Print,
                    tintColor = GreenAccent,
                    containerColor = GreenBackground,
                    onClick = {
                        ReportCardPdfGenerator.printReportCard(
                            context = context,
                            result = result,
                            student = student,
                            schoolConfig = schoolConfig,
                            strings = strings
                        )
                    },
                    testTag = "print_result_${result.id}"
                )
            }
        }
    }
}
