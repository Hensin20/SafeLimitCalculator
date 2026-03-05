package com.safelimit.app.ui.screens.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.safelimit.app.R
import com.safelimit.app.ui.navigation.Screen
import com.safelimit.app.ui.theme.AppTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(navController: NavHostController) {
    val pagesCount = 3
    val pagerState = rememberPagerState(pageCount = { pagesCount })
    val scope = rememberCoroutineScope()

    // Тексти згідно з master promt.json
    val titles = listOf("Контроль", "Витрати", "Резерв")
    val descriptions = listOf(
        "Ми розрахуємо, скільки можна витратити сьогодні, щоб грошей вистачило до наступного доходу.",
        "Просто записуйте свої витрати, а система миттєво оновить ваш безпечний денний ліміт.",
        "Враховуйте обов'язкові платежі та створюйте фінансовий резерв для вашого спокою."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Кнопка пропуску (згідно з принципами UX для онбордингу)
        TextButton(
            onClick = { navController.navigate(Screen.Setup.route) },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Пропустити", color = AppTheme.colors.textSecondary, fontSize = 14.sp)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Заголовок (використовуємо primaryAccent для акценту на важливому)
                Text(
                    text = titles[page],
                    style = AppTheme.typography.headline1.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = AppTheme.colors.primaryAccent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Опис
                Text(
                    text = descriptions[page],
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Індикатор сторінок (крапочки)
        Row(
            modifier = Modifier.padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(pagesCount) { iteration ->
                val color = if (pagerState.currentPage == iteration) AppTheme.colors.primaryAccent else AppTheme.colors.iconInactive
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        // Кнопка дії
        Button(
            onClick = {
                if (pagerState.currentPage < pagesCount - 1) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    // ТЗ: після онбордингу йдемо на SetupScreen для введення даних
                    navController.navigate(Screen.Setup.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppTheme.colors.primaryAccent),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (pagerState.currentPage < pagesCount - 1) "Далі" else "Налаштувати ліміт",
                style = AppTheme.typography.body.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.background
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}