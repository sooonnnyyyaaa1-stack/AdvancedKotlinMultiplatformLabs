package com.sofiia.luxuryboutique.presentation.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.presentation.ui.ObserveEvents
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.brand_label
import com.sofiia.luxuryboutique.resources.onboarding_1_text
import com.sofiia.luxuryboutique.resources.onboarding_1_title
import com.sofiia.luxuryboutique.resources.onboarding_2_text
import com.sofiia.luxuryboutique.resources.onboarding_2_title
import com.sofiia.luxuryboutique.resources.onboarding_3_text
import com.sofiia.luxuryboutique.resources.onboarding_3_title
import com.sofiia.luxuryboutique.resources.onboarding_4_text
import com.sofiia.luxuryboutique.resources.onboarding_4_title
import com.sofiia.luxuryboutique.resources.onboarding_back
import com.sofiia.luxuryboutique.resources.onboarding_next
import com.sofiia.luxuryboutique.resources.onboarding_skip
import com.sofiia.luxuryboutique.resources.onboarding_start
import kotlin.math.absoluteValue

/** Один слайд знайомства: монограма-емблема, заголовок і опис. */
private data class OnboardingSlide(
    val emblem: String,
    val title: StringResource,
    val text: StringResource,
)

private val slides = listOf(
    OnboardingSlide("LB", Res.string.onboarding_1_title, Res.string.onboarding_1_text),
    OnboardingSlide("I", Res.string.onboarding_2_title, Res.string.onboarding_2_text),
    OnboardingSlide("II", Res.string.onboarding_3_title, Res.string.onboarding_3_text),
    OnboardingSlide("III", Res.string.onboarding_4_title, Res.string.onboarding_4_text),
)

@Composable
internal fun OnboardingScreen(
    onFinishOnboarding: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    ObserveEvents(viewModel.events) { event ->
        when (event) {
            OnboardingEvent.OnOnboardingPassed -> onFinishOnboarding()
        }
    }

    OnboardingContent(onAction = viewModel::onAction)
}

@Composable
private fun OnboardingContent(
    onAction: (OnboardingAction) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == slides.lastIndex

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            onAction(OnboardingAction.OnPageChanged(page))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(vertical = 16.dp),
    ) {
        // Верхня панель: бренд і «Пропустити»
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.brand_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            if (!isLastPage) {
                TextButton(onClick = { onAction(OnboardingAction.OnSkip) }) {
                    Text(
                        text = stringResource(Res.string.onboarding_skip),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            OnboardingPage(
                slide = slides[page],
                modifier = Modifier.graphicsLayer {
                    // Анімація: сусідні сторінки трохи зменшуються та тьмяніють
                    val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue.coerceIn(0f, 1f)
                    alpha = lerp(start = 0.2f, stop = 1f, fraction = 1f - pageOffset)
                    val scale = lerp(start = 0.85f, stop = 1f, fraction = 1f - pageOffset)
                    scaleX = scale
                    scaleY = scale
                },
            )
        }

        PagerIndicator(
            pagerState = pagerState,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 24.dp),
        )

        // Нижня панель навігації
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                    }
                },
                enabled = pagerState.currentPage > 0,
            ) {
                Text(stringResource(Res.string.onboarding_back))
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    if (isLastPage) {
                        onAction(OnboardingAction.CompleteOnboarding)
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
            ) {
                Text(
                    text = stringResource(
                        if (isLastPage) Res.string.onboarding_start else Res.string.onboarding_next
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    slide: OnboardingSlide,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Emblem(text = slide.emblem)
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = stringResource(slide.title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(
            modifier = Modifier.width(48.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(slide.text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Кругла емблема з тонкою золотою рамкою та монограмою всередині. */
@Composable
private fun Emblem(text: String) {
    val gold = MaterialTheme.colorScheme.secondary
    Box(
        modifier = Modifier
            .size(168.dp)
            .border(width = 1.dp, color = gold, shape = CircleShape)
            .padding(10.dp)
            .border(width = 1.dp, color = gold.copy(alpha = 0.4f), shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.displayMedium,
            color = gold,
        )
    }
}

/** Індикатор сторінок: активна точка розтягується в золоту «таблетку». */
@Composable
private fun PagerIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pagerState.pageCount) { index ->
            val isSelected = pagerState.currentPage == index
            val width by animateDpAsState(if (isSelected) 28.dp else 8.dp)
            val color by animateColorAsState(
                if (isSelected) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.outline
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
