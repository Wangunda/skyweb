package com.beicode.skyweb.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.beicode.skyweb.ui.components.SkywebPrimaryButton
import com.beicode.skyweb.ui.theme.SkywebAccent
import com.beicode.skyweb.ui.theme.SkywebBorder
import com.beicode.skyweb.ui.theme.SkywebMuted
import com.beicode.skyweb.ui.theme.SkywebSurface
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun SignInScreen(
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String) -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = padding.calculateTopPadding() + 48.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                ),
        ) {
            Text("Skyweb", style = MaterialTheme.typography.headlineMedium, color = SkywebText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Your world, briefed every morning.",
                style = MaterialTheme.typography.bodyMedium,
                color = SkywebMuted,
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(errorMessage, color = SkywebAccent, style = MaterialTheme.typography.bodyMedium)
            }
            if (infoMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(infoMessage, color = SkywebMuted, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator(color = SkywebAccent)
            } else {
                SkywebPrimaryButton(
                    text = "Sign in",
                    onClick = { onSignIn(email.trim(), password) },
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = { onSignUp(email.trim(), password) }) {
                    Text("Create an account", color = SkywebAccent)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onContinueAsGuest) {
                    Text("Continue as guest", color = SkywebMuted)
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SkywebSurface,
    unfocusedContainerColor = SkywebSurface,
    focusedBorderColor = SkywebAccent,
    unfocusedBorderColor = SkywebBorder,
    focusedTextColor = SkywebText,
    unfocusedTextColor = SkywebText,
    focusedLabelColor = SkywebMuted,
    unfocusedLabelColor = SkywebMuted,
)
