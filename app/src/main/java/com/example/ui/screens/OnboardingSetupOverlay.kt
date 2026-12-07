package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.NeonGlassCard

/**
 * Registrierung, Anmeldung & Ersteinrichtung ausschließlich in Tablet- und Smartphone-Haupt-App.
 * Uhr-App & Scanner-App werden anschließend per QR-Code mit diesem Konto verbunden.
 */
@Composable
fun OnboardingSetupOverlay(
    onCompleteSetup: (
        email: String,
        displayName: String,
        password: String,
        avatarIndex: Int,
        lockAvatar: Boolean,
        appPin: String,
        enablePin: Boolean,
        firstSubject: String,
        firstCe: String,
        firstRoom: String,
        firstTeacher: String,
        firstStartTime: String,
        firstEndTime: String,
        supabaseUrl: String,
        supabaseAnonKey: String
    ) -> Unit,
    onSignIn: (
        email: String,
        passwordOrPin: String,
        supabaseUrl: String,
        supabaseAnonKey: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit
) {
    var authTab by remember { mutableIntStateOf(0) } // 0 = Registrieren, 1 = Anmelden
    var step by remember { mutableIntStateOf(0) }

    var email by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var avatarIndex by remember { mutableIntStateOf(0) }
    var lockAvatar by remember { mutableStateOf(false) }

    var enablePin by remember { mutableStateOf(false) }
    var appPin by remember { mutableStateOf("") }

    var firstSubject by remember { mutableStateOf("") }
    var firstCe by remember { mutableStateOf("") }
    var firstRoom by remember { mutableStateOf("") }
    var firstTeacher by remember { mutableStateOf("") }
    var firstStart by remember { mutableStateOf("08:00") }
    var firstEnd by remember { mutableStateOf("09:30") }

    var supabaseUrl by remember { mutableStateOf("") }
    var supabaseAnonKey by remember { mutableStateOf("") }

    var loginEmail by remember { mutableStateOf("") }
    var loginSecret by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
            .testTag("onboarding_setup_overlay"),
        contentAlignment = Alignment.Center
    ) {
        NeonGlassCard(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "NUR TABLET & HANDY HAUPT-APP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = "Willkommen bei \$koolZZ HS",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Registriere dein Lernkonto oder melde dich an. Uhr- & Scanner-App werden danach bequem per QR-Code gekoppelt.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TabRow(selectedTabIndex = authTab) {
                    Tab(
                        selected = authTab == 0,
                        onClick = { authTab = 0 },
                        text = { Text("Registrieren") }
                    )
                    Tab(
                        selected = authTab == 1,
                        onClick = { authTab = 1 },
                        text = { Text("Anmelden") }
                    )
                }

                if (authTab == 1) {
                    Text(
                        text = "Anmelden mit bestehendem Konto",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    OutlinedTextField(
                        value = loginEmail,
                        onValueChange = { loginEmail = it; loginError = null },
                        label = { Text("E-Mail-Adresse") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = loginSecret,
                        onValueChange = { loginSecret = it; loginError = null },
                        label = { Text("Passwort oder 4-stellige App-PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supabaseUrl,
                        onValueChange = { supabaseUrl = it },
                        label = { Text("Supabase Projekt-URL (optional für Sync)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supabaseAnonKey,
                        onValueChange = { supabaseAnonKey = it },
                        label = { Text("Supabase Anon Key (optional)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (loginError != null) {
                        Text(loginError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        enabled = !isSigningIn && loginEmail.isNotBlank() && loginSecret.length >= 4,
                        onClick = {
                            isSigningIn = true
                            loginError = null
                            onSignIn(loginEmail, loginSecret, supabaseUrl, supabaseAnonKey) { ok, msg ->
                                isSigningIn = false
                                if (!ok) loginError = msg
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("auth_login_button")
                    ) {
                        Text(if (isSigningIn) "Prüfe Anmeldung…" else "Anmelden & App öffnen")
                    }
                } else {
                    Text(
                        text = "Schritt ${step + 1} von 3 • Neues Konto einrichten",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    when (step) {
                        0 -> {
                            Text("1. Dein Profil & Zugangsdaten", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Eigene E-Mail-Adresse") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = { Text("Anzeigename") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Konto-Passwort (mind. 6 Zeichen)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Profilbild auswählen:", style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Pflege-Stern", "Herz-Puls", "Buch-Neon").forEachIndexed { idx, label ->
                                    FilterChip(
                                        selected = avatarIndex == idx,
                                        onClick = { avatarIndex = idx },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Profilbild fest sperren (später nicht änderbar)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Switch(checked = lockAvatar, onCheckedChange = { lockAvatar = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("4-stellige App-PIN aktivieren", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = enablePin, onCheckedChange = { enablePin = it })
                            }
                            if (enablePin) {
                                OutlinedTextField(
                                    value = appPin,
                                    onValueChange = { appPin = it.filter(Char::isDigit).take(4) },
                                    label = { Text("Eigene 4-stellige PIN festlegen") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        1 -> {
                            Text("2. Erster Stundenplan-Eintrag (optional)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                            Text(
                                "Es sind noch 0 Stunden hinterlegt. Du kannst jetzt eine erste Stunde eintragen oder leer starten.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = firstSubject,
                                onValueChange = { firstSubject = it },
                                label = { Text("Fach / Thema (leer lassen zum Überspringen)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = firstCe,
                                onValueChange = { firstCe = it },
                                label = { Text("CE-Zuordnung (optional, z. B. CE 01)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = firstRoom,
                                    onValueChange = { firstRoom = it },
                                    label = { Text("Raum") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = firstTeacher,
                                    onValueChange = { firstTeacher = it },
                                    label = { Text("Lehrkraft") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = firstStart,
                                    onValueChange = { firstStart = it },
                                    label = { Text("Start (HH:MM)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = firstEnd,
                                    onValueChange = { firstEnd = it },
                                    label = { Text("Ende (HH:MM)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        2 -> {
                            Text("3. Cloud-Sync (optional • Standard: offline)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = "Ohne Zugangsdaten bleibt alles sicher lokal. Dein Fachbuch (S. 0–688) ist bereits bereit.",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            OutlinedTextField(
                                value = supabaseUrl,
                                onValueChange = { supabaseUrl = it },
                                label = { Text("Supabase Projekt-URL (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = supabaseAnonKey,
                                onValueChange = { supabaseAnonKey = it },
                                label = { Text("Supabase Anon Key (optional)") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (step > 0) {
                            OutlinedButton(onClick = { step -= 1 }) { Text("Zurück") }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        if (step < 2) {
                            val canAdvance = step != 0 ||
                                ((password.isEmpty() || password.length >= 6) && (!enablePin || appPin.length == 4))
                            Button(
                                enabled = canAdvance,
                                onClick = { step += 1 }
                            ) { Text("Weiter") }
                        } else {
                            Button(
                                onClick = {
                                    onCompleteSetup(
                                        email,
                                        displayName,
                                        password,
                                        avatarIndex,
                                        lockAvatar,
                                        appPin,
                                        enablePin,
                                        firstSubject,
                                        firstCe,
                                        firstRoom,
                                        firstTeacher,
                                        firstStart,
                                        firstEnd,
                                        supabaseUrl,
                                        supabaseAnonKey
                                    )
                                },
                                modifier = Modifier.testTag("onboarding_finish_button")
                            ) { Text("Registrierung abschließen") }
                        }
                    }
                }
            }
        }
    }
}
