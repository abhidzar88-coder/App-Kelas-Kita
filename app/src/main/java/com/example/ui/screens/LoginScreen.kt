package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AmbientMeshBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun LoginScreen(
    namaKelas: String,
    tahunAjaran: String,
    errorMessage: String?,
    onLogin: (identity: String, pin: String, remember: Boolean) -> Unit
) {
    var identity by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var showPin by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientMeshBackdrop(modifier = Modifier.fillMaxSize())

        // Decorative glowing header background
        Image(
            painter = painterResource(id = R.drawable.banner_kelas_bg_1797996481803),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Slate950.copy(alpha = 0.25f),
                            Slate950.copy(alpha = 0.85f),
                            Slate950
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // App Emblem
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Slate900)
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(Cyan400, Indigo400)),
                        RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.kelaskita_icon_fg_1797996461399),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(4.dp).clip(RoundedCornerShape(18.dp))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StatusBadge(
                text = "SMP • KELAS $namaKelas • TA $tahunAjaran",
                color = Cyan400,
                leadingDot = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "KelasKita SMP",
                style = MaterialTheme.typography.displaySmall,
                color = Slate100
            )
            Text(
                text = "Absensi, Kas 5 Hari, Jadwal & Poin — Sinkron Google Sheets",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Login Form Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                borderColor = Cyan500.copy(alpha = 0.25f),
                contentPadding = PaddingValues(20.dp)
            ) {
                Text(
                    text = "Masuk Akun",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate100
                )
                Text(
                    text = "Gunakan NISN / Username dan PIN 4–6 digit",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = identity,
                    onValueChange = { identity = it },
                    label = { Text("NISN / Username") },
                    placeholder = { Text("walikelas / pengurus / 0091234501") },
                    leadingIcon = {
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = Cyan400)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_identity_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Cyan500,
                        unfocusedBorderColor = Slate700,
                        focusedLabelColor = Cyan400,
                        cursorColor = Cyan400,
                        focusedContainerColor = Slate950.copy(alpha = 0.6f),
                        unfocusedContainerColor = Slate950.copy(alpha = 0.4f)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                    label = { Text("PIN (4–6 Digit)") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = Indigo400)
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPin = !showPin }) {
                            Icon(
                                imageVector = if (showPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPin) "Sembunyikan PIN" else "Tampilkan PIN",
                                tint = Slate400
                            )
                        }
                    },
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_pin_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Cyan500,
                        unfocusedBorderColor = Slate700,
                        focusedLabelColor = Cyan400,
                        cursorColor = Cyan400,
                        focusedContainerColor = Slate950.copy(alpha = 0.6f),
                        unfocusedContainerColor = Slate950.copy(alpha = 0.4f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { rememberMe = !rememberMe }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Cyan500,
                            checkmarkColor = Slate950,
                            uncheckedColor = Slate600
                        )
                    )
                    Text(
                        text = "Ingat saya di perangkat ini",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate300
                    )
                }

                AnimatedVisibility(visible = errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Rose500.copy(alpha = 0.16f))
                            .border(1.dp, Rose500.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose400
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { onLogin(identity, pin, rememberMe) },
                    enabled = identity.isNotBlank() && pin.length >= 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_submit_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cyan500,
                        contentColor = Slate950,
                        disabledContainerColor = Slate800,
                        disabledContentColor = Slate500
                    )
                ) {
                    Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Masuk ke KelasKita",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Quick Demo Role Selector
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.School,
                        contentDescription = null,
                        tint = Indigo400,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Akun Uji Cepat (3 Peran)",
                        style = MaterialTheme.typography.titleSmall,
                        color = Slate100
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickRoleTile(
                        title = "Wali Kelas",
                        subtitle = "Akses penuh",
                        color = Cyan400,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            identity = "walikelas"
                            pin = "1234"
                            onLogin("walikelas", "1234", rememberMe)
                        }
                    )
                    QuickRoleTile(
                        title = "Pengurus",
                        subtitle = "Input data",
                        color = Indigo400,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            identity = "pengurus"
                            pin = "2345"
                            onLogin("pengurus", "2345", rememberMe)
                        }
                    )
                    QuickRoleTile(
                        title = "Siswa",
                        subtitle = "Baca saja",
                        color = Emerald400,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            identity = "0091234501"
                            pin = "1111"
                            onLogin("0091234501", "1111", rememberMe)
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuickRoleTile(
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = Slate100,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
