package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.GameEnvironment
import com.example.model.PlayerProgress
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.IslimiDivider
import com.example.ui.components.PersianScreenHeader
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryPaper

@Composable
fun AboutScreen(
    progress: PlayerProgress,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val env = GameEnvironment.byId(progress.selectedEnvironmentId)

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = env, darkenAlpha = 0.74f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(title = "درباره حکم‌خونه", subtitle = "دورهمی، رفاقت، یک دست حکم!", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("داستان حکم‌خونه", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        Text(
                            text = "حکم‌خونه برای زنده کردن خاطره شیرین دورهمی‌های ایرانی طراحی شده است؛ جایی که خانواده و دوستان کنار سماور، چای تازه‌دم و پسته، یک دست حکم پرهیجان می‌زنند.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = IvoryPaper
                        )
                    }
                }

                IslimiDivider()

                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("مرور سریع قوانین اصیل حکم", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        RuleLine("۱. بازی با ۴ بازیکن در ۲ تیم (روبه‌روی هم یار هستند) و ۵۲ ورق استاندارد انجام می‌شود.")
                        RuleLine("۲. حاکم با دیدن ۵ ورق اول، خال حکم را از میان دل، خشت، گشنیز یا پیک انتخاب می‌کند.")
                        RuleLine("۳. هر بازیکن موظف است در صورت داشتن خال زمینه، همان خال را بازی کند.")
                        RuleLine("۴. ورق‌های حکم از سایر خال‌ها قوی‌ترند و بالاترین ورق دست را می‌برد.")
                        RuleLine("۵. تیمی که زودتر ۷ دست بگیرد برنده دور می‌شود؛ برد ۷ بر ۰ «کُت» (+۲ امتیاز) و اگر حاکم کُت شود «حاکم‌کُت» (+۳ امتیاز) محسوب می‌شود.")
                    }
                }

                GlassPanel(borderColor = GoldBright.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("طراحی و ساخت", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Text("علی مهرآرا • نسخه ۱.۰", style = MaterialTheme.typography.bodyLarge, color = IvoryPaper)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun RuleLine(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = IvoryPaper.copy(alpha = 0.9f))
}
