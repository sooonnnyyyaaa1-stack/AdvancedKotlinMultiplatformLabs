package com.sofiia.luxuryboutique.presentation.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.Dp
import com.sofiia.luxuryboutique.presentation.ui.CenteredScrollColumn
import com.sofiia.luxuryboutique.presentation.ui.PreviewWindowSizes
import com.sofiia.luxuryboutique.presentation.ui.WindowLayout
import com.sofiia.luxuryboutique.presentation.ui.currentWindowLayout
import com.sofiia.luxuryboutique.presentation.ui.isCompactHeight
import com.sofiia.luxuryboutique.presentation.ui.isTwoPaneLayout
import com.sofiia.luxuryboutique.resources.login_side_text
import com.sofiia.luxuryboutique.resources.login_side_title
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.presentation.theme.BoutiqueTheme
import com.sofiia.luxuryboutique.presentation.ui.ObserveEvents
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.brand_label
import com.sofiia.luxuryboutique.resources.login_demo_hint
import com.sofiia.luxuryboutique.resources.login_error_password_too_short
import com.sofiia.luxuryboutique.resources.login_footer
import com.sofiia.luxuryboutique.resources.login_password_hide
import com.sofiia.luxuryboutique.resources.login_password_label
import com.sofiia.luxuryboutique.resources.login_password_show
import com.sofiia.luxuryboutique.resources.login_sign_in
import com.sofiia.luxuryboutique.resources.login_subtitle
import com.sofiia.luxuryboutique.resources.login_title
import com.sofiia.luxuryboutique.resources.login_username_label

private val FormMaxWidth = 440.dp

@Composable
internal fun LoginScreen(
    onSignedIn: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            LoginEvent.OnSignedIn -> onSignedIn()
            // Помилку входу показуємо спливним снекбаром
            is LoginEvent.ShowError -> coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(getString(event.error.message))
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        LoginContent(
            state = state,
            onAction = viewModel::onAction,
            // Відступи Scaffold «поглинаємо», щоб системні відступи не додавались двічі
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
        )
    }
}

@Composable
internal fun LoginContent(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Адаптивність: вибираємо розмітку за розміром вікна (WindowSizeClass)
    val windowLayout = currentWindowLayout()
    val compactHeight = isCompactHeight()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding(),
    ) {
        if (isTwoPaneLayout()) {
            LoginTwoPane(state = state, onAction = onAction, compactHeight = compactHeight)
        } else {
            LoginSinglePane(
                state = state,
                onAction = onAction,
                // На планшеті в портреті форма в рамці-картці, на телефоні — без рамки
                inCard = windowLayout == WindowLayout.MEDIUM,
            )
        }
    }
}

/** Телефон (і планшет у портреті): одна колонка по центру. */
@Composable
private fun LoginSinglePane(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    inCard: Boolean,
) {
    CenteredScrollColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 32.dp),
    ) {
        val formModifier = Modifier
            .widthIn(max = FormMaxWidth)
            .fillMaxWidth()
        if (inCard) {
            Surface(
                modifier = formModifier,
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 40.dp, vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LoginHeader(showEmblem = true)
                    LoginFormSection(state = state, onAction = onAction)
                }
            }
        } else {
            Column(modifier = formModifier, horizontalAlignment = Alignment.CenterHorizontally) {
                LoginHeader(showEmblem = true)
                LoginFormSection(state = state, onAction = onAction)
            }
        }
    }
}

/**
 * Широке вікно (планшет у ландшафті, ПК, браузер) або телефон у ландшафті:
 * ліворуч — панель бренду, праворуч — форма входу.
 */
@Composable
private fun LoginTwoPane(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    compactHeight: Boolean,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        BrandPanel(
            compactHeight = compactHeight,
            modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight(),
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(MaterialTheme.colorScheme.outline),
        )
        CenteredScrollColumn(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(
                horizontal = 40.dp,
                vertical = if (compactHeight) 16.dp else 32.dp,
            ),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = FormMaxWidth)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Емблема вже є на панелі бренду, тут лише заголовок
                LoginHeader(showEmblem = false)
                LoginFormSection(state = state, onAction = onAction)
            }
        }
    }
}

/** Ліва панель з емблемою та описом бутика. */
@Composable
private fun BrandPanel(
    compactHeight: Boolean,
    modifier: Modifier = Modifier,
) {
    val gold = MaterialTheme.colorScheme.secondary
    CenteredScrollColumn(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentPadding = PaddingValues(horizontal = 40.dp, vertical = 24.dp),
    ) {
        Emblem(size = if (compactHeight) 88.dp else 160.dp)
        Spacer(modifier = Modifier.height(if (compactHeight) 16.dp else 28.dp))
        Text(
            text = stringResource(Res.string.brand_label),
            style = MaterialTheme.typography.labelSmall,
            color = gold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.login_side_title),
            style = if (compactHeight) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        // У низькому вікні опис ховаємо, щоб усе вмістилось
        if (!compactHeight) {
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(modifier = Modifier.width(48.dp), thickness = 1.dp, color = gold)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(Res.string.login_side_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
        }
    }
}

/** Поля, кнопка входу та підказки — однакові для всіх розміток. */
@Composable
private fun LoginFormSection(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
) {
    Spacer(modifier = Modifier.height(32.dp))
    LoginForm(state = state, onAction = onAction)
    Spacer(modifier = Modifier.height(28.dp))
    Button(
        onClick = { onAction(LoginAction.SignIn) },
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = MaterialTheme.shapes.small,
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.secondary,
            )
        } else {
            Text(
                text = stringResource(Res.string.login_sign_in).uppercase(),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(Res.string.login_demo_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.secondary,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Text(
        text = stringResource(Res.string.login_footer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Emblem(size: Dp) {
    val gold = MaterialTheme.colorScheme.secondary
    Box(
        modifier = Modifier
            .size(size)
            .border(1.dp, gold, CircleShape)
            .padding(size / 14)
            .border(1.dp, gold.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "LB",
            style = if (size > 120.dp) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
            color = gold,
        )
    }
}

@Composable
private fun LoginHeader(showEmblem: Boolean) {
    val gold = MaterialTheme.colorScheme.secondary
    if (showEmblem) {
        Emblem(size = 88.dp)
        Spacer(modifier = Modifier.height(20.dp))
    }
    Text(
        text = stringResource(Res.string.brand_label),
        style = MaterialTheme.typography.labelSmall,
        color = gold,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(Res.string.login_title),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(modifier = Modifier.width(48.dp), thickness = 1.dp, color = gold)
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = stringResource(Res.string.login_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun LoginForm(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        LabeledField(
            label = stringResource(Res.string.login_username_label),
            value = state.username,
            onValueChange = { onAction(LoginAction.ChangeUsername(it)) },
            errorMessage = state.usernameError?.let { stringResource(it) },
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
            // Кнопка «Далі» на клавіатурі переводить фокус на поле пароля
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Next) }
            ),
        )
        LabeledField(
            label = stringResource(Res.string.login_password_label),
            value = state.password,
            onValueChange = { onAction(LoginAction.ChangePassword(it)) },
            errorMessage = state.passwordError?.let { stringResource(it) },
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            // Кнопка «Готово» на клавіатурі виконує ту саму дію, що й кнопка «Увійти»
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onAction(LoginAction.SignIn)
                }
            ),
            visualTransformation = if (state.isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailing = {
                TextButton(
                    onClick = { onAction(LoginAction.TogglePasswordVisibility) },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (state.isPasswordVisible) Res.string.login_password_hide
                            else Res.string.login_password_show
                        ).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            },
        )
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    errorMessage: String?,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val isError = errorMessage != null
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge,
            trailingIcon = trailing,
            isError = isError,
            supportingText = errorMessage?.let { { Text(it) } },
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.secondary,
            ),
        )
    }
}

@PreviewWindowSizes
@Composable
private fun LoginContentPreview() {
    BoutiqueTheme {
        LoginContent(state = LoginState(), onAction = {})
    }
}

@Preview
@Composable
private fun LoginContentErrorPreview() {
    BoutiqueTheme {
        LoginContent(
            state = LoginState(
                username = "emilys",
                password = "short",
                passwordError = Res.string.login_error_password_too_short,
            ),
            onAction = {},
        )
    }
}
