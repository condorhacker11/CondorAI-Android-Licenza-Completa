package com.aistudio.condorai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.condorai.model.CreditState
import com.aistudio.condorai.model.LicenseTier
import com.aistudio.condorai.model.Project
import com.aistudio.condorai.ui.theme.CondorBorder
import com.aistudio.condorai.ui.theme.CondorCard
import com.aistudio.condorai.ui.theme.CondorDark
import com.aistudio.condorai.ui.theme.CondorGreen
import com.aistudio.condorai.ui.theme.CondorOrange
import com.aistudio.condorai.ui.theme.CondorPink
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    projects: List<Project>,
    credits: CreditState,
    onCreateNew: () -> Unit,
    onOpenProject: (Project) -> Unit,
    onDeleteProject: (String) -> Unit,
    onExportProject: (Project) -> Unit,
    onOpenPricing: () -> Unit,
    onOpenPinDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlimited = credits.unlimited || credits.licenseType == LicenseTier.UNLIMITED
    val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALIAN)

    Scaffold(
        containerColor = CondorDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNew,
                containerColor = CondorOrange,
                contentColor = Color.Black,
                modifier = Modifier.testTag("create_project_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuovo progetto")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CondorCard),
                    border = BorderStroke(
                        1.dp,
                        if (isUnlimited) CondorGreen.copy(alpha = 0.45f) else CondorOrange.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isUnlimited) Icons.Default.Shield else Icons.Default.Lock,
                                contentDescription = "Stato licenza",
                                tint = if (isUnlimited) CondorGreen else CondorOrange
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isUnlimited -> "Licenza Master Illimitata Attiva"
                                    credits.licenseType == LicenseTier.LIMITED ->
                                        "Licenza Limitata (${credits.remaining}/${credits.maxCredits} rimaste)"
                                    else -> "Licenza Bloccata — Inserisci PIN"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Text(
                            text = if (isUnlimited) {
                                "Generazioni AI illimitate, esportazione .ZIP e gestione prezzi attiva."
                            } else {
                                "Usa il PIN pubblico \"condor\" per la prova oppure sblocca la licenza completa dal listino."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onOpenPinDialog,
                                border = BorderStroke(1.dp, CondorPink.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("dashboard_pin_button")
                            ) {
                                Text("Inserisci PIN", color = Color.White)
                            }
                            Button(
                                onClick = onOpenPricing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isUnlimited) CondorGreen else CondorOrange,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.testTag("dashboard_pricing_button")
                            ) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listino & Licenze")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "I Tuoi Progetti (${projects.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (projects.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CondorCard),
                        border = BorderStroke(1.dp, CondorBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "Nessun progetto",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Nessun progetto ancora",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Tocca il tasto + per creare il tuo primo sito web con CondorAI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onCreateNew,
                                colors = ButtonDefaults.buttonColors(containerColor = CondorOrange, contentColor = Color.Black),
                                modifier = Modifier.testTag("empty_create_button")
                            ) {
                                Text("Crea Nuovo Sito")
                            }
                        }
                    }
                }
            } else {
                items(projects, key = { it.id }) { project ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CondorCard),
                        border = BorderStroke(1.dp, CondorBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProject(project) }
                            .testTag("project_item_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = project.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = project.template.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CondorOrange
                                )
                            }
                            Text(
                                text = project.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Aggiornato: ${dateFmt.format(Date(project.updatedAt))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6B7280)
                                )
                                Row {
                                    if (project.code.isNotBlank()) {
                                        IconButton(onClick = { onExportProject(project) }) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Esporta ZIP",
                                                tint = CondorGreen
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteProject(project.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Elimina progetto",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
