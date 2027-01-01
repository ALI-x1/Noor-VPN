package com.vauth.foxyvpn.ui.screens

import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.R

internal val NoorGold = Color(0xFFF7A51C)
internal val NoorNameFont = FontFamily(Font(R.font.jakarta_bold, FontWeight.Bold))
internal val NoorFaFont = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

// مکان نسبی و شعاع ستاره‌ها
private val STARS = listOf(
    Triple(0.12f, 0.09f, 1.4f), Triple(0.31f, 0.17f, 0.9f), Triple(0.52f, 0.06f, 1.1f), Triple(0.73f, 0.13f, 1.6f),
    Triple(0.90f, 0.22f, 1.0f), Triple(0.08f, 0.29f, 0.8f), Triple(0.84f, 0.07f, 0.8f), Triple(0.64f, 0.24f, 0.9f),
    Triple(0.22f, 0.36f, 1.0f), Triple(0.94f, 0.39f, 0.8f), Triple(0.43f, 0.27f, 0.7f), Triple(0.17f, 0.20f, 0.7f),
)

/**
 * قاب مشترک لودینگ و صفحه‌ی شروع (جای لوگو در هر دو یکی است تا جابه‌جایی دیده نشود).
 * progress: پیشرفت طلوع از 0 تا 1 (فقط در فاز رسم خوانده می‌شود).
 */
@Composable
internal fun NoorIntro(progress: () -> Float, bottom: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // آسمان همراه طلوع از تیره به سرمه‌ای روشن می‌شود
                val p = progress()
                drawRect(
                    Brush.verticalGradient(
                        listOf(lerp(Color(0xFF05070F), Color(0xFF0E1C44), p), lerp(Color(0xFF04060C), Color(0xFF070B18), p)),
                    ),
                )
                // ستاره‌های ریز؛ با بالا آمدن خورشید کم‌رنگ می‌شوند
                val a = 0.75f - 0.55f * p
                STARS.forEach { (x, y, r) ->
                    drawCircle(Color.White.copy(alpha = a * r / 1.6f), r.dp.toPx(), Offset(x * size.width, y * size.height))
                }
            },
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center).padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.width(280.dp).aspectRatio(832f / 523f).clipToBounds().drawWithContent {
                    val p = progress()
                    if (p >= 0.999f) {
                        drawContent()
                    } else {
                        // بادبزنی از وسط رو به دو طرف؛ کمانِ پایین همیشه پیداست
                        val cy = size.height * 0.66f
                        val half = 6f + 104f * ((p - 0.15f) / 0.85f).coerceIn(0f, 1f)
                        val fan = Path().apply {
                            moveTo(size.width / 2f, cy)
                            arcTo(Rect(Offset(size.width / 2f, cy), size.width), 270f - half, half * 2f, false)
                            close()
                            addRect(Rect(0f, cy, size.width, size.height))
                        }
                        clipPath(fan) { this@drawWithContent.drawContent() }
                    }
                },
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_noor_sun),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        val p = progress()
                        translationY = (1f - p) * size.height * 0.75f
                        val s = 0.75f + 0.25f * p
                        scaleX = s
                        scaleY = s
                        alpha = (p * 2.5f).coerceAtMost(1f)
                    },
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("NOOR ") }
                    withStyle(SpanStyle(color = NoorGold)) { append("VPN") }
                },
                fontFamily = NoorNameFont,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = ((progress() - 0.55f) / 0.45f).coerceIn(0f, 1f)
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        val t = (progress() - 0.7f) / 0.3f
                        if (t > 0f && t < 1f) {
                            val x = t * size.width * 1.6f - size.width * 0.3f
                            drawRect(
                                Brush.linearGradient(
                                    listOf(Color.Transparent, Color(0xFFFFF1B8), Color.Transparent),
                                    start = Offset(x - 50.dp.toPx(), 0f),
                                    end = Offset(x + 50.dp.toPx(), size.height),
                                ),
                                blendMode = BlendMode.SrcAtop,
                            )
                        }
                    },
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            bottom()
            Spacer(Modifier.height(22.dp))
            Text(
                text = "\u200f\u0646\u0648\u0631 \u0628\u0631 \u062a\u0627\u0631\u06cc\u06a9\u06cc \u067e\u06cc\u0631\u0648\u0632 \u0627\u0633\u062a",
                fontFamily = NoorFaFont,
                fontSize = 16.sp,
                letterSpacing = 0.sp,
                color = Color(0xFFC9D3EE),
                modifier = Modifier.graphicsLayer { alpha = ((progress() - 0.6f) / 0.4f).coerceIn(0f, 1f) },
            )
        }
    }
}
