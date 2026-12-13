package com.aistudio.condorai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.condorai.model.CondorDefaults
import com.aistudio.condorai.model.CreditState
import com.aistudio.condorai.model.LicenseTier
import com.aistudio.condorai.model.PricingPlan
import com.aistudio.condorai.ui.theme.CondorBorder
import com.aistudio.condorai.ui.theme.CondorCard
import com.aistudio.condorai.ui.theme.CondorDark
import com.aistudio.condorai.ui.theme.CondorGreen
import com.aistudio.condorai.ui.theme.CondorOrange
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PricingScreen(
    plans: List<PricingPlan>,
    credits: CreditState,
    onPurchase: (PricingPlan, String) -> Unit,
    onUpdatePlans: (List<PricingPlan>) -> Unit,
    onOpenPinDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlimited = credits.unlimited || credits.licenseType == LicenseTier.UNLIMITED
    val euroFormat = remember { NumberFormat.getIntegerInstance(Locale.ITALIAN) }

    var editingPrices by remember { mutableStateOf(false) }
    var draftPrices by remember(plans) { mutableStateOf(plans.associate { it.id to it.price.toString() }) }
    var checkoutPlan by remember { mutableStateOf<PricingPlan?>(null) }
    var buyerName by remember { mutableStateOf("") }
    var receiptPlan by remember { mutableStateOf<PricingPlan?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CondorCard),
                border = BorderStroke(1.dp, CondorOrange.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Listino Ufficiale & Licenze",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "PIN Licenza Limitata (prova): condor (5 generazioni). Il PIN Master completo è riservato e sblocca funzioni illimitate e gestione prezzi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenPinDialog) {
                            Text("Inserisci PIN")
                        }
                        if (isUnlimited) {
                            Button(
                                onClick = {
                                    if (editingPrices) {
                                        val updated = plans.map { p ->
                                            val newPrice = draftPrices[p.id]?.toIntOrNull() ?: p.price
                                            p.copy(price = newPrice.coerceAtLeast(0))
                                        }
                                        onUpdatePlans(updated)
                                        editingPrices = false
                                    } else {
                                        editingPrices = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CondorGreen,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.testTag("toggle_edit_prices_button")
                            ) {
                                Icon(
                                    imageVector = if (editingPrices) Icons.Default.Save else Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (editingPrices) "Salva Prezzi" else "Modifica Prezzi")
                            }
                        }
                    }
                }
            }
        }

        items(plans, key = { it.id }) { plan ->
            val borderColor = when {
                plan.highlighted -> CondorOrange
                plan.licenseType == LicenseTier.UNLIMITED -> CondorGreen.copy(alpha = 0.35f)
                else -> CondorBorder
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CondorCard),
                border = BorderStroke(if (plan.highlighted) 2.dp else 1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = plan.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = plan.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        plan.badge?.let { badge ->
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelLarge,
                                color = CondorOrange
                            )
                        }
                    }

                    if (editingPrices) {
                        OutlinedTextField(
                            value = draftPrices[plan.id] ?: plan.price.toString(),
                            onValueChange = { v ->
                                draftPrices = draftPrices + (plan.id to v.filter { it.isDigit() })
                            },
                            label = { Text("Prezzo (€)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "€${euroFormat.format(plan.price)}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (plan.highlighted) CondorOrange else Color.White
                            )
                            if (plan.originalPrice != null && plan.originalPrice > plan.price) {
                                Text(
                                    text = "€${euroFormat.format(plan.originalPrice)}",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textDecoration = TextDecoration.LineThrough,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = plan.creditsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = CondorGreen
                    )

                    plan.features.forEach { feat ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = CondorGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = feat,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE5E7EB)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (plan.licenseType == LicenseTier.LIMITED) {
                                onPurchase(plan, "Demo")
                                receiptPlan = plan
                            } else {
                                checkoutPlan = plan
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (plan.highlighted) CondorOrange else CondorDark,
                            contentColor = if (plan.highlighted) Color.Black else Color.White
                        ),
                        border = if (!plan.highlighted) BorderStroke(1.dp, CondorBorder) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buy_plan_${plan.id}")
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (plan.licenseType == LicenseTier.LIMITED) "Attiva Prova (condor)"
                            else "Acquista ${plan.name}"
                        )
                    }
                }
            }
        }
    }

    checkoutPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { checkoutPlan = null },
            containerColor = CondorCard,
            title = { Text("Conferma Ordine: ${plan.name}", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Totale: €${euroFormat.format(plan.price)} — Licenza Illimitata",
                        color = CondorGreen,
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = buyerName,
                        onValueChange = { buyerName = it },
                        label = { Text("Nome / Azienda") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchase(plan, buyerName)
                        receiptPlan = plan
                        checkoutPlan = null
                        buyerName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CondorOrange, contentColor = Color.Black)
                ) {
                    Text("Conferma")
                }
            },
            dismissButton = {
                TextButton(onClick = { checkoutPlan = null }) {
                    Text("Annulla")
                }
            }
        )
    }

    receiptPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { receiptPlan = null },
            containerColor = CondorCard,
            title = { Text("Licenza Attivata", color = CondorGreen) },
            text = {
                Text(
                    text = if (plan.licenseType == LicenseTier.LIMITED) {
                        "Piano: ${plan.name}\nPIN Prova Attivo: condor\n5 generazioni AI pronte."
                    } else {
                        "Piano: ${plan.name}\nStato: Licenza Master Illimitata Attiva\nPIN Master: ${CondorDefaults.MASKED_MASTER_PIN} (Riservato CONDORPROF)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = { receiptPlan = null },
                    colors = ButtonDefaults.buttonColors(containerColor = CondorGreen, contentColor = Color.Black)
                ) {
                    Text("Perfetto")
                }
            }
        )
    }
}
