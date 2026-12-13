package com.aistudio.condorai.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.aistudio.condorai.model.CondorDefaults
import com.aistudio.condorai.ui.theme.CondorBorder
import com.aistudio.condorai.ui.theme.CondorCard
import com.aistudio.condorai.ui.theme.CondorDark
import com.aistudio.condorai.ui.theme.CondorGreen
import com.aistudio.condorai.ui.theme.CondorOrange
import com.aistudio.condorai.ui.theme.CondorPink
import com.aistudio.condorai.viewmodel.CondorUiState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EditorScreen(
    state: CondorUiState,
    onPromptChange: (String) -> Unit,
    onAppendChip: (String) -> Unit,
    onTemplateChange: (String) -> Unit,
    onPotenzia: () -> Unit,
    onGenerate: () -> Unit,
    onToggleShowCode: (Boolean) -> Unit,
    onToggleViewport: (Boolean) -> Unit,
    onSave: () -> Unit,
    onExportZip: () -> Unit,
    onAnalyzeSeo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageScroll = rememberScrollState()
    val codeScroll = rememberScrollState()

    val infiniteTransition = rememberInfiniteTransition(label = "cursorBlink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    LaunchedEffect(state.editorCode, state.isGenerating) {
        if (state.isGenerating && state.editorShowCode) {
            codeScroll.scrollTo(codeScroll.maxValue)
        }
    }

    val quickChips = listOf(
        "+ Catalogo & Prezzi",
        "+ Form Ordini",
        "+ Chi Siamo",
        "+ Recensioni 5 Stelle",
        "+ Foto HD"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CondorDark)
            .verticalScroll(pageScroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Prompt section + POTENZIA button
        Card(
            colors = CardDefaults.cardColors(containerColor = CondorCard),
            border = BorderStroke(1.dp, CondorBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Descrizione Prodotti / Sito",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Button(
                        onClick = onPotenzia,
                        enabled = !state.isPotenziando && state.editorPrompt.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CondorOrange,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.testTag("potenzia_button")
                    ) {
                        if (state.isPotenziando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("POTENZIO...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("⚡ POTENZIA")
                        }
                    }
                }

                OutlinedTextField(
                    value = state.editorPrompt,
                    onValueChange = onPromptChange,
                    placeholder = {
                        Text("Es: Negozio di scarpe artigianali in pelle a Firenze con catalogo e prezzi...")
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prompt_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { chip ->
                        FilterChip(
                            selected = false,
                            onClick = { onAppendChip(chip) },
                            label = { Text(chip, fontSize = 11.sp) }
                        )
                    }
                }

                Text(
                    text = "Stile Grafico",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CondorDefaults.TEMPLATES.forEach { tpl ->
                        val selected = tpl.id == state.editorTemplate
                        FilterChip(
                            selected = selected,
                            onClick = { onTemplateChange(tpl.id) },
                            label = { Text(tpl.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(tpl.colorHex).copy(alpha = 0.22f),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Button(
                    onClick = onGenerate,
                    enabled = !state.isGenerating && state.editorPrompt.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CondorPink,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("generate_site_button")
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val mins = state.generationSeconds / 60
                        val secs = state.generationSeconds % 60
                        Text("SVILUPPO ${"%02d:%02d".format(mins, secs)}")
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GENERA SITO")
                    }
                }
            }
        }

        // Toolbar for Preview / Code / Save / Export
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = state.editorShowCode,
                    onClick = { onToggleShowCode(true) },
                    label = { Text("Codice") },
                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = !state.editorShowCode,
                    onClick = { onToggleShowCode(false) },
                    label = { Text("Anteprima") },
                    leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            Row {
                IconButton(onClick = { onToggleViewport(!state.editorMobileViewport) }) {
                    Icon(
                        imageVector = if (state.editorMobileViewport) Icons.Default.Smartphone else Icons.Default.Computer,
                        contentDescription = "Cambia vista mobile o desktop",
                        tint = CondorOrange
                    )
                }
                IconButton(onClick = onSave, modifier = Modifier.testTag("save_project_button")) {
                    Icon(Icons.Default.Save, contentDescription = "Salva progetto", tint = CondorGreen)
                }
                IconButton(
                    onClick = onExportZip,
                    enabled = state.editorCode.isNotBlank(),
                    modifier = Modifier.testTag("export_zip_button")
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Esporta ZIP",
                        tint = if (state.editorCode.isNotBlank()) Color.White else Color.Gray
                    )
                }
            }
        }

        // Live Terminal with Blinking Cursor ("il lampeggio") OR Live WebView Preview
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF050505)),
            border = BorderStroke(1.dp, if (state.isGenerating) CondorGreen.copy(alpha = 0.7f) else CondorBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
        ) {
            if (state.editorShowCode) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F0F0F))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.isGenerating) "SVILUPPO IN TEMPO REALE" else "CODICE HTML",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.isGenerating) CondorGreen else CondorOrange
                        )
                        Text(
                            text = "${state.editorCode.length} char",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(codeScroll)
                            .padding(12.dp)
                    ) {
                        val displayCode = state.editorCode.ifBlank {
                            "<!DOCTYPE html>\n<html lang=\"it\">\n<!-- Premi GENERA SITO per vedere lo sviluppo dal vivo... -->"
                        }
                        Row {
                            Text(
                                text = displayCode,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = CondorGreen,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (state.isGenerating) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 2.dp)
                                        .size(width = 8.dp, height = 14.dp)
                                        .alpha(cursorAlpha)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(CondorGreen)
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val html = state.editorCode.ifBlank {
                        "<html><body style='background:#111;color:#fff;font-family:sans-serif;padding:24px;'><h3>Anteprima vuota</h3><p>Genera prima un sito web.</p></body></html>"
                    }
                    val previewModifier = if (state.editorMobileViewport) {
                        Modifier
                            .width(340.dp)
                            .fillMaxSize()
                    } else {
                        Modifier.fillMaxSize()
                    }
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                        },
                        modifier = previewModifier
                    )
                }
            }
        }

        // SEO Intelligence Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CondorCard),
            border = BorderStroke(1.dp, CondorBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SEO Intelligence",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    OutlinedButton(
                        onClick = onAnalyzeSeo,
                        enabled = !state.isAnalyzingSeo && state.editorCode.isNotBlank(),
                        modifier = Modifier.testTag("analyze_seo_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.isAnalyzingSeo) "Analizzo..." else "Ottimizza SEO")
                    }
                }
                val seo = state.editorSeo
                if (seo != null) {
                    Text(
                        text = "Punteggio: ${seo.score}/100",
                        style = MaterialTheme.typography.labelLarge,
                        color = CondorGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Titolo: ${seo.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                    Text(
                        text = "Descrizione: ${seo.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Genera un sito e premi Ottimizza SEO per calcolare titolo, meta description e punteggio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
