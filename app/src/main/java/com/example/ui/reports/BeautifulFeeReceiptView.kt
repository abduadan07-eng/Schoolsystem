package com.example.ui.reports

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.FeePayment
import com.example.data.model.PaymentStatus
import com.example.data.model.SchoolConfig
import com.example.localization.AppStrings
import com.example.ui.components.StatusBadge
import com.example.ui.components.VibrantGradientButton
import com.example.ui.components.VibrantTintedButton
import com.example.ui.theme.AmberBackground
import com.example.ui.theme.AmberDark
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedBackground
import com.example.ui.theme.RedDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BeautifulFeeReceiptView(
    payment: FeePayment,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val (stampText, stampColor, stampBg) = when (payment.status) {
        PaymentStatus.PAID.name -> Triple(strings.paidStamp, GreenAccent, GreenBackground)
        PaymentStatus.PARTIALLY_PAID.name -> Triple(strings.partialStamp, AmberDark, AmberBackground)
        else -> Triple(strings.unpaidStamp, RedDanger, RedBackground)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.5.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(NavyDark, NavyPrimary, NavyLight)))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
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
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = strings.feeReceiptHeader,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusBadge(
                        text = stampText,
                        color = stampColor,
                        backgroundColor = stampBg
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = strings.receiptNoLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = payment.receiptNo.ifBlank { "PENDING" },
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.date,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = payment.paymentDate.ifBlank { "-" },
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = TextPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlueSurface.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = payment.studentName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyDark
                        )
                        Text(
                            text = "ID: ${payment.studentId} • ${payment.className}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = NavyPrimary
                        )
                        Text(
                            text = payment.feeName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSoft),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        ReceiptLine(strings.totalBilled, "$${String.format("%.2f", payment.amount)}", TextPrimary)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderSoft)
                        ReceiptLine(strings.totalPaid, "$${String.format("%.2f", payment.amountPaid)}", GreenAccent)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderSoft)
                        ReceiptLine(
                            strings.balanceRemaining,
                            "$${String.format("%.2f", payment.balance)}",
                            if (payment.balance > 0) RedDanger else GreenAccent
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${schoolConfig.academicYear}\n${schoolConfig.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OfficialSealBadge(text = strings.officialStampText)
                }
            }
        }
    }
}

@Composable
private fun ReceiptLine(label: String, amount: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun FeeReceiptPreviewDialog(
    payment: FeePayment,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    onFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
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
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${payment.receiptNo.ifBlank { payment.feeName }} • ${payment.studentName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    BeautifulFeeReceiptView(
                        payment = payment,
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
                            val uri = FeeReceiptPdfGenerator.saveAndOpenPdf(
                                context = context,
                                payment = payment,
                                schoolConfig = schoolConfig,
                                strings = strings
                            )
                            onFeedback(if (uri != null) strings.pdfSavedMsg else strings.pdfFailedMsg)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "download_receipt_pdf"
                    )
                    VibrantTintedButton(
                        text = strings.print,
                        icon = Icons.Rounded.Print,
                        onClick = {
                            FeeReceiptPdfGenerator.printReceipt(
                                context = context,
                                payment = payment,
                                schoolConfig = schoolConfig,
                                strings = strings
                            )
                        },
                        testTag = "print_receipt_pdf"
                    )
                    VibrantTintedButton(
                        text = strings.share,
                        icon = Icons.Rounded.Share,
                        tintColor = GreenAccent,
                        containerColor = GreenBackground,
                        onClick = {
                            FeeReceiptPdfGenerator.sharePdf(
                                context = context,
                                payment = payment,
                                schoolConfig = schoolConfig,
                                strings = strings
                            )
                        },
                        testTag = "share_receipt_pdf"
                    )
                }
            }
        }
    }
}
