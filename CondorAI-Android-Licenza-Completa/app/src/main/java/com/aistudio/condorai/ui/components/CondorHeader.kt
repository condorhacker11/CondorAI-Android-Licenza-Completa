package com.aistudio.condorai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.condorai.model.CreditState
import com.aistudio.condorai.model.LicenseTier
import com.aistudio.condorai.ui.theme.CondorBorder
import com.aistudio.condorai.ui.theme.CondorDanger
import com.aistudio.condorai.ui.theme.CondorGreen
import com.aistudio.condorai.ui.theme.CondorHeaderBg
import com.aistudio.condorai.ui.theme.CondorOrange
import com.aistudio.condorai.ui.theme.CondorPink

@Composable
fun CondorHeader(
    credits: CreditState,
    onGoHome: () -> Unit,
    onOpenPinDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlimited = credits.unlimited || credits.licenseType == LicenseTier.UNLIMITED
    val isLocked = credits.licenseType == LicenseTier.LOCKED
    val badgeColor = when {
        isUnlimited -> CondorGreen
        isLocked -> CondorDanger
        else -> CondorOrange
    }
    val badgeLabel = when {
        isUnlimited -> "ILLIMITATA"
        isLocked -> "BLOCCATA"
        else -> "${credits.remaining}/${credits.maxCredits}"
    }

    Surface(
        color = CondorHeaderBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onGoHome() }
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CondorOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "Logo CondorAI",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("CONDOR")
                                }
                                withStyle(SpanStyle(color = CondorGreen, fontWeight = FontWeight.ExtraBold)) {
                                    append("AI")
                                }
                            },
                            fontSize = 18.sp,
                            maxLines = 1
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                    append("Programma Professionale 2026 creato da ")
                                }
                                withStyle(SpanStyle(color = CondorOrange, fontWeight = FontWeight.Bold)) {
                                    append("CONDORPROF")
                                }
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                    append(" © Copyright")
                                }
                            },
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeColor.copy(alpha = 0.12f))
                            .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable { onOpenPinDialog() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("license_status_badge"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isUnlimited) Icons.Default.Shield else Icons.Default.Lock,
                            contentDescription = "Stato licenza",
                            tint = badgeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = badgeColor,
                            fontSize = 10.sp
                        )
                    }

                    IconButton(
                        onClick = onOpenPinDialog,
                        modifier = Modifier.testTag("header_pin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Attiva PIN licenza",
                            tint = CondorPink
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CondorBorder)
                    .padding(top = 1.dp)
            )
        }
    }
}
