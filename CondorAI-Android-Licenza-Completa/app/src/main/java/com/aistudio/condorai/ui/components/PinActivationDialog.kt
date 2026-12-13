package com.aistudio.condorai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.aistudio.condorai.model.CondorDefaults
import com.aistudio.condorai.ui.theme.CondorCard
import com.aistudio.condorai.ui.theme.CondorOrange

@Composable
fun PinActivationDialog(
    isDismissible: Boolean,
    errorMessage: String?,
    onActivate: (String) -> Boolean,
    onOpenPricing: () -> Unit,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (isDismissible) onDismiss() },
        containerColor = CondorCard,
        icon = {
            Icon(
                imageVector = Icons.Default.Key,
                contentDescription = "Attivazione PIN",
                tint = CondorOrange
            )
        },
        title = {
            Text(
                text = "Attivazione Licenza",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Inserisci il PIN di prova limitata \"condor\" (5 generazioni AI) oppure il tuo PIN Master riservato dopo l'acquisto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it },
                    label = { Text("PIN Licenza") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_input_field")
                )

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { onActivate(CondorDefaults.LIMITED_PIN) },
                        modifier = Modifier.testTag("use_demo_pin_button")
                    ) {
                        Text("Usa prova: condor", color = CondorOrange)
                    }
                    TextButton(
                        onClick = {
                            if (isDismissible) onDismiss()
                            onOpenPricing()
                        },
                        modifier = Modifier.testTag("dialog_open_pricing_button")
                    ) {
                        Text("Vedi Listino")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onActivate(pinInput)) {
                        pinInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CondorOrange, contentColor = Color.Black),
                modifier = Modifier.testTag("activate_pin_button")
            ) {
                Text("Attiva")
            }
        },
        dismissButton = if (isDismissible) {
            {
                TextButton(onClick = onDismiss) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chiudi")
                }
            }
        } else null
    )
}
