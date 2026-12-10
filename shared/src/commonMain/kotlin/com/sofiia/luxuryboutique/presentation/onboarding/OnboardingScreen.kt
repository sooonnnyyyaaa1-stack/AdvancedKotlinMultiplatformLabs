package com.sofiia.luxuryboutique.presentation.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import com.sofiia.luxuryboutique.presentation.ui.CenteredScrollColumn
import com.sofiia.luxuryboutique.presentation.ui.PreviewWindowSizes
import com.sofiia.luxuryboutique.presentation.theme.BoutiqueTheme
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.Dp
import com.sofiia.luxuryboutique.presentation.ui.WindowLayout
import com.sofiia.luxuryboutique.presentation.ui.currentWindowLayout
import com.sofiia.luxuryboutique.presentation.ui.isCompactHeight
import com.sofiia.luxuryboutique.presentation.ui.isTwoPaneLayout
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

    // Адаптивність: визначаємо тип розмітки за розміром вікна (WindowSizeClass)
    val windowLayout = currentWindowLayout()
    val compactHeight = isCompactHeight()
    val twoPane = isTwoPaneLayout()
    val horizontalPadding = if (windowLayout == WindowLayout.COMPACT) 24.dp else 48.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            // На великих екранах не розтягуємо контент на всю ширину
            .widthIn(max = 1100.dp)
            .fillMaxWidth()
            .padding(vertical = if (compactHeight) 8.dp else 16.dp),
    ) {
        // Верхня панель: бренд і «Пропустити»
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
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
                twoPane = twoPane,
                emblemSize = when {
                    compactHeight -> 112.dp
                    windowLayout == WindowLayout.EXPANDED -> 220.dp
                    windowLayout == WindowLayout.MEDIUM -> 196.dp
                    else -> 168.dp
                },
                horizontalPadding = if (windowLayout == WindowLayout.COMPACT) 32.dp else 64.dp,
                largeText = windowLayout != WindowLayout.COMPACT && !compactHeight,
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

        val onBack: () -> Unit = {
            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        }
        val onNext: () -> Unit = {
            if (isLastPage) {
                onAction(OnboardingAction.CompleteOnboarding)
            } else {
                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
        }

        if (twoPane) {
            // Широке або низьке вікно: індикатор і кнопки в один рядок, щоб зекономити висоту
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = if (compactHeight) 4.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(enabled = pagerState.currentPage > 0, onClick = onBack)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    PagerIndicator(pagerState = pagerState)
                }
                NextButton(isLastPage = isLastPage, onClick = onNext)
            }
        } else {
            // Вузьке вікно: індикатор над кнопками
            PagerIndicator(
                pagerState = pagerState,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 24.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(enabled = pagerState.currentPage > 0, onClick = onBack)
                Spacer(modifier = Modifier.weight(1f))
                NextButton(isLastPage = isLastPage, onClick = onNext)
            }
        }
    }
    }
}

@Composable
private fun BackButton(enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(stringResource(Res.string.onboarding_back))
    }
}

@Composable
private fun NextButton(isLastPage: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick) {
        Text(
            text = stringResource(
                if (isLastPage) Res.string.onboarding_start else Res.string.onboarding_next
            ),
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun OnboardingPage(
    slide: OnboardingSlide,
    twoPane: Boolean,
    emblemSize: Dp,
    horizontalPadding: Dp,
    largeText: Boolean,
    modifier: Modifier = Modifier,
) {
    val titleStyle = if (largeText) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineLarge

    if (twoPane) {
        // Дві панелі: емблема ліворуч, текст праворуч
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(0.45f), contentAlignment = Alignment.Center) {
                Emblem(text = slide.emblem, size = emblemSize)
            }
            Spacer(modifier = Modifier.width(48.dp))
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(slide.title),
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onBackground,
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
                    modifier = Modifier.widthIn(max = 520.dp),
                )
            }
        }
    } else {
        // Одна колонка: емблема над текстом
        CenteredScrollColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = horizontalPadding),
        ) {
            Emblem(text = slide.emblem, size = emblemSize)
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = stringResource(slide.title),
                style = titleStyle,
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
                modifier = Modifier.widthIn(max = 560.dp),
            )
        }
    }
}

/** Кругла емблема з тонкою золотою рамкою та монограмою всередині. */
@Composable
private fun Emblem(text: String, size: Dp) {
    val gold = MaterialTheme.colorScheme.secondary
    Box(
        modifier = Modifier
            .size(size)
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

@PreviewWindowSizes
@Composable
private fun OnboardingContentPreview() {
    BoutiqueTheme {
        OnboardingContent(onAction = {})
    }
}
