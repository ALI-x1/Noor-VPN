package com.vauth.foxyvpn.ui.screens

import com.vauth.foxyvpn.R
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.Image
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.vauth.foxyvpn.ui.components.softGlow
import com.vauth.foxyvpn.ui.components.softGlowRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vauth.foxyvpn.i18n.AppLanguage
import com.vauth.foxyvpn.i18n.Lang
import com.vauth.foxyvpn.i18n.tr
import com.vauth.foxyvpn.ui.theme.FoxExtras
import com.vauth.foxyvpn.ui.theme.LocalFoxExtras

/** Activity زیر یه زنجیره از ContextWrapper (برای recreate بعد از عوض شدن زبان). */
fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/** نام نمایشی گزینه‌ی زبان (برای ردیف تنظیمات). */
fun languageLabel(language: AppLanguage): String = when (language) {
    AppLanguage.SYSTEM -> tr("System default")
    AppLanguage.PERSIAN -> "فارسی"
    AppLanguage.ENGLISH -> "English"
}

// ───────────────────────── صفحه‌ی انتخاب زبان (اولین اجرا) ─────────────────────────

/**
 * اولین اجرا: هماهنگ با لودینگ (سرمه‌ای و خورشید)؛ دو کارت بزرگ که با یک لمس جلو می‌روند.
 * «زبان سیستم» از تنظیمات در دسترس است.
 */
@Composable
fun LanguageScreen(onConfirm: (AppLanguage) -> Unit) {
    var done by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    fun pick(choice: AppLanguage) {
        if (done) return
        done = true
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onConfirm(choice)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0E1C44), Color(0xFF070B18)))),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(R.drawable.ic_noor_sun),
                contentDescription = null,
                modifier = Modifier.width(220.dp).aspectRatio(640f / 402f),
            )
            Spacer(Modifier.height(36.dp))
            Text("Choose your language", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text("زبان خود را انتخاب کنید", fontFamily = NoorFaFont, fontSize = 17.sp, color = Color(0xFF9FAED6), textAlign = TextAlign.Center)
            Spacer(Modifier.weight(1f))
            BigLanguageCard("فارسی", "Persian", NoorFaFont) { pick(AppLanguage.PERSIAN) }
            Spacer(Modifier.height(14.dp))
            BigLanguageCard("English", "انگلیسی", NoorNameFont) { pick(AppLanguage.ENGLISH) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BigLanguageCard(title: String, subtitle: String, font: FontFamily, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF14224A))
            .border(1.dp, NoorGold.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = NoorGold)
        Text(subtitle, fontSize = 13.sp, color = Color(0xFF9FAED6))
    }
}

// ───────────────────────── کشوی انتخاب زبان (تنظیمات) ─────────────────────────

/** کشوی پایین صفحه با سه گزینه؛ با انتخاب، زبان اعمال می‌شه. */
@Composable
fun LanguagePickerSheet(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = LocalFoxExtras.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.bgTop,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            Text(tr("Language"), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
            Text(tr("Choose the app language"), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(Modifier.height(16.dp))
            LanguageOptions(selected = current, onSelect = onSelect, bilingual = false, c = c)
        }
    }
}

// ───────────────────────── گزینه‌ها (مشترک) ─────────────────────────

@Composable
private fun LanguageOptions(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    bilingual: Boolean,
    c: FoxExtras,
) {
    val haptics = LocalHapticFeedback.current
    val onSelect: (AppLanguage) -> Unit = { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(it) }
    val systemName = if (Lang.systemIsPersian()) "فارسی" else "English"
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LanguageOptionCard(
            title = if (bilingual) "System  ·  سیستم" else tr("System default"),
            subtitle = if (bilingual) "$systemName" else tr("Follows your phone's language") + " ($systemName)",
            icon = { Icon(Icons.Filled.PhoneAndroid, null, tint = c.accent, modifier = Modifier.size(24.dp)) },
            selected = selected == AppLanguage.SYSTEM,
            c = c,
            onClick = { onSelect(AppLanguage.SYSTEM) },
        )
        LanguageOptionCard(
            title = "فارسی",
            subtitle = "Persian",
            icon = { LangBadge("فا", c) },
            selected = selected == AppLanguage.PERSIAN,
            c = c,
            onClick = { onSelect(AppLanguage.PERSIAN) },
        )
        LanguageOptionCard(
            title = "English",
            subtitle = if (bilingual) "انگلیسی" else "English",
            icon = { LangBadge("EN", c) },
            selected = selected == AppLanguage.ENGLISH,
            c = c,
            onClick = { onSelect(AppLanguage.ENGLISH) },
        )
    }
}

@Composable
private fun LangBadge(text: String, c: FoxExtras) {
    Text(text, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = c.accent)
}

@Composable
private fun LanguageOptionCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    c: FoxExtras,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val onAccent = if (c.accent.luminance() > 0.3f) Color(0xFF3A1F00) else Color.White
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selected) Modifier.softGlowRect(c.accent, 22f, 8f, 0.12f) else Modifier)
            .clip(shape)
            .background(if (selected) c.accent.copy(alpha = 0.10f) else c.card)
            .border(if (selected) 2.dp else 1.dp, if (selected) c.accent else c.cardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(c.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) { icon() }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) c.accent else Color.Transparent)
                .border(2.dp, if (selected) c.accent else c.cardBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Filled.Check, null, tint = onAccent, modifier = Modifier.size(16.dp))
        }
    }
}
