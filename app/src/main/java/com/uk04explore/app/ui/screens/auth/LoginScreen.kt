package com.uk04explore.app.ui.screens.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uk04explore.app.R
import com.uk04explore.app.ui.components.MountainRoadScene
import com.uk04explore.app.ui.components.clickableNoRipple
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.AuthViewModel
import com.uk04explore.app.viewmodel.UiState

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoggedIn: () -> Unit,
    onGoToRegister: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        if (authState is UiState.Success) {
            authViewModel.resetAuthState()
            onLoggedIn()
        }
    }

    Box(Modifier.fillMaxSize().background(Pine950)) {
        MountainRoadScene(Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x33052E1A), Color(0xCC052E1A), Pine950))))

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(34.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xCC0E4728), Color(0xE6052E1A))))
                    .border(1.dp, Lime.copy(alpha = 0.35f), RoundedCornerShape(34.dp))
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painterResource(R.drawable.ic_logo), contentDescription = "UK04 Explore",
                    modifier = Modifier.size(104.dp).clip(CircleShape).border(3.dp, Lime.copy(alpha = 0.7f), CircleShape),
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    buildAnnotatedString {
                        append("Welcome ")
                        withStyle(SpanStyle(color = Lime)) { append("Back") }
                    },
                    color = Color.White, fontWeight = FontWeight.Black, fontSize = 32.sp,
                )
                Box(Modifier.padding(top = 6.dp).width(44.dp).height(4.dp).clip(CircleShape).background(Lime))
                Spacer(Modifier.height(12.dp))
                Text(
                    "Login to manage your bookings, trips and adventures.",
                    color = TextDim, textAlign = TextAlign.Center, fontSize = 15.sp,
                )
                Spacer(Modifier.height(24.dp))

                PillField(email, { email = it }, "Email", Icons.Filled.MailOutline, KeyboardType.Email)
                Spacer(Modifier.height(14.dp))
                PillField(
                    password, { password = it }, "Password", Icons.Filled.Lock, KeyboardType.Password,
                    isPassword = true, visible = passwordVisible, onToggle = { passwordVisible = !passwordVisible },
                )
                Text(
                    "Forgot Password?",
                    color = Lime, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.End).padding(top = 10.dp).clickableNoRipple {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/918979836212?text=" + Uri.encode("Hi UK04 Explore, I need help resetting my app password. My email: $email")))
                        )
                    },
                )

                if (authState is UiState.Error) {
                    Spacer(Modifier.height(10.dp))
                    Text((authState as UiState.Error).message, color = Color(0xFFFCA5A5), fontSize = 13.sp, textAlign = TextAlign.Center)
                }

                Spacer(Modifier.height(20.dp))
                val enabled = email.isNotBlank() && password.isNotBlank() && authState !is UiState.Loading
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(LimeSoft, Lime, Color(0xFF2E9E4F))), alpha = if (enabled) 1f else 0.5f)
                        .clickableNoRipple { if (enabled) authViewModel.login(email.trim(), password) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (authState is UiState.Loading) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = Pine950, strokeWidth = 2.5.dp)
                    } else {
                        Text("Login", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White)
                    }
                }

                Row(Modifier.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).height(1.dp).background(GlassBorder))
                    Box(Modifier.padding(horizontal = 10.dp).size(38.dp).clip(CircleShape).border(1.dp, GlassBorder, CircleShape), contentAlignment = Alignment.Center) {
                        Text("or", color = Color.White, fontSize = 13.sp)
                    }
                    Box(Modifier.weight(1f).height(1.dp).background(GlassBorder))
                }

                Row(
                    Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(50)).border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(50))
                        .clickableNoRipple(onContinueAsGuest),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.PersonOutline, null, tint = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Text("Continue as Guest", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }

                Spacer(Modifier.height(20.dp))
                Row {
                    Text("Don't have an account?  ", color = Color.White.copy(alpha = 0.85f))
                    Text("Register", color = Lime, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clickableNoRipple(onGoToRegister))
                }
            }
        }
    }
}

@Composable
private fun PillField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    visible: Boolean = false,
    onToggle: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.6f)) },
        leadingIcon = { Icon(icon, null, tint = Color.White) },
        trailingIcon = if (isPassword) {
            { IconButton(onClick = onToggle) { Icon(if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, "Show password", tint = Color.White) } }
        } else null,
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = if (isPassword) ImeAction.Done else ImeAction.Next),
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color(0x33000000),
            unfocusedContainerColor = Color(0x33000000),
            focusedBorderColor = Lime,
            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
            cursorColor = Lime,
        ),
        modifier = Modifier.fillMaxWidth().height(60.dp),
    )
}
