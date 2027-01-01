package com.vauth.foxyvpn.ui.screens

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.data.FxaAuthRepository
import com.vauth.foxyvpn.data.RedeemClient
import com.vauth.foxyvpn.i18n.tr
import kotlinx.coroutines.launch

/** صفحه‌ی اول Noor: یک دکمه؛ حساب رایگان خودکار ساخته می‌شود. */
@Composable
fun StartScreen(
    authRepository: FxaAuthRepository,
    onSignedIn: () -> Unit,
    onHaveCode: () -> Unit,
) {
    val context = LocalContext.current
    val client = remember { RedeemClient(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { com.vauth.foxyvpn.data.WebViewFxa.prewarm(context) }

    val breath = rememberInfiniteTransition(label = "start-breath").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "start-breath-value",
    )

    fun start() {
        if (loading) return
        loading = true
        error = null
        scope.launch {
            val code = client.requestFreeCode().getOrElse {
                loading = false
                error = it.message ?: tr("Could not create a free account")
                return@launch
            }
            val grant = client.redeem(code).getOrElse {
                loading = false
                error = it.message ?: tr("Could not verify the code")
                return@launch
            }
            client.loginWithFailover(grant) { authRepository.loginWithRefreshToken(it) }
                .onSuccess { onSignedIn() }
                .onFailure {
                    client.activeCode = null
                    error = tr("This code can't sign in right now. Please contact support.")
                }
            loading = false
        }
    }

    NoorIntro(progress = { 1f }) {
        error?.let {
            Text(
                it,
                color = Color(0xFFFF8A80),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
        Button(
            onClick = { start() },
            modifier = Modifier.fillMaxWidth().height(54.dp).graphicsLayer {
                // نفس‌کشیدن آرام دکمه
                val k = if (loading) 1f else 1f + 0.025f * breath.value
                scaleX = k
                scaleY = k
            },
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NoorGold, contentColor = Color(0xFF0A1430)),
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.5.dp, color = Color(0xFF0A1430))
                Spacer(Modifier.width(10.dp))
                Text(tr("Getting ready…"), maxLines = 1, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            } else if (error != null) {
                Text(tr("Try again"), maxLines = 1, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            } else {
                Text("Get started | \u0634\u0631\u0648\u0639 \u06a9\u0646\u06cc\u0645", maxLines = 1, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(tr("Free, no sign-up"), color = Color(0xFF8FA0C8), fontSize = 14.sp)
    }
}
