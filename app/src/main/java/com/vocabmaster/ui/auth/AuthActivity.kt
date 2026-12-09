package com.vocabmaster.ui.auth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
import com.vocabmaster.core.speech.SpeechService
import com.vocabmaster.core.ui.AiStudioEase
import com.vocabmaster.core.ui.LucideIcons
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChinhNhat
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauHongDo
import com.vocabmaster.core.ui.MauHongNhat
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThe
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauTimDam
import com.vocabmaster.core.ui.MauTimViolet
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.core.ui.enableDarkEdgeToEdge
import com.vocabmaster.ui.flashcard.FlashcardViewModel
import com.vocabmaster.ui.main.VocabApp
import com.vocabmaster.ui.main.VocabViewModel
import com.vocabmaster.ui.quiz.QuizViewModel

/**
 * Launcher cua ung dung.
 * Chuyen doi muot ma giua Auth va Main ngay trong cung cua so Compose (AnimatedContent),
 * khop 100% hieu ung zoom/slide/fade cua App.tsx tren Google AI Studio.
 */
class AuthActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()

        val repository = AppContainer.userRepository(this)
        val sessionStore = AppContainer.sessionStore(this)
        speechService = AppContainer.speechService(this)
        val authFactory = ViewModelFactory { AuthViewModel(repository) }

        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)
            var isLoggedIn by remember { mutableStateOf(repository.isLoggedIn()) }
            var sessionUserId by remember { mutableLongStateOf(sessionStore.userId().coerceAtLeast(1L)) }
            var displayName by remember { mutableStateOf(sessionStore.displayName().ifBlank { "bạn" }) }
            var welcomeMessage by remember { mutableStateOf<String?>(null) }

            VocabTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MauNen)
                ) {
                    AnimatedContent(
                        targetState = isLoggedIn,
                        transitionSpec = {
                            if (targetState) {
                                // Auth -> Main: giong App.tsx (Auth scale 0.96 fadeOut; Main y +24dp + scale 0.98 fadeIn)
                                (fadeIn(tween(280, easing = AiStudioEase)) +
                                    slideInVertically(tween(280, easing = AiStudioEase)) { it / 28 } +
                                    scaleIn(tween(280, easing = AiStudioEase), initialScale = 0.98f)) togetherWith
                                    (fadeOut(tween(220, easing = AiStudioEase)) +
                                    scaleOut(tween(220, easing = AiStudioEase), targetScale = 0.96f))
                            } else {
                                // Main -> Auth (Logout)
                                (fadeIn(tween(260, easing = AiStudioEase)) +
                                    scaleIn(tween(260, easing = AiStudioEase), initialScale = 0.98f)) togetherWith
                                    (fadeOut(tween(200, easing = AiStudioEase)) +
                                    slideOutVertically(tween(200, easing = AiStudioEase)) { -it / 30 })
                            }
                        },
                        label = "authToMainTransition",
                        modifier = Modifier.fillMaxSize()
                    ) { loggedInNow ->
                        if (!loggedInNow) {
                            ManHinhDangNhap(
                                viewModel = authViewModel,
                                onDangNhapThanhCong = { isNewAccount, userDisplayName ->
                                    val uid = sessionStore.userId().coerceAtLeast(1L)
                                    sessionUserId = uid
                                    displayName = userDisplayName.ifBlank { "bạn" }
                                    welcomeMessage = if (isNewAccount) {
                                        "Chào mừng $displayName! Tài khoản đã sẵn sàng."
                                    } else {
                                        "Chào mừng trở lại, $displayName!"
                                    }
                                    isLoggedIn = true
                                }
                            )
                        } else {
                            key(sessionUserId) {
                                val uid = sessionUserId
                                val vocabFactory = remember(uid) {
                                    ViewModelFactory {
                                        VocabViewModel(
                                            repository = AppContainer.wordRepository(this@AuthActivity),
                                            quizRepository = AppContainer.quizRepository(this@AuthActivity),
                                            challengeRepository = AppContainer.challengeRepository(this@AuthActivity),
                                            userId = uid
                                        )
                                    }
                                }
                                val quizFactory = remember(uid) {
                                    ViewModelFactory {
                                        QuizViewModel(
                                            wordRepository = AppContainer.wordRepository(this@AuthActivity),
                                            quizRepository = AppContainer.quizRepository(this@AuthActivity),
                                            challengeRepository = AppContainer.challengeRepository(this@AuthActivity),
                                            userId = uid,
                                            questionCount = 5
                                        )
                                    }
                                }
                                val flashcardFactory = remember(uid) {
                                    ViewModelFactory {
                                        FlashcardViewModel(
                                            wordRepository = AppContainer.wordRepository(this@AuthActivity),
                                            challengeRepository = AppContainer.challengeRepository(this@AuthActivity),
                                            userId = uid
                                        )
                                    }
                                }

                                val vocabViewModel: VocabViewModel = viewModel(key = "vocab_$uid", factory = vocabFactory)
                                val quizViewModel: QuizViewModel = viewModel(key = "quiz_$uid", factory = quizFactory)
                                val flashcardViewModel: FlashcardViewModel = viewModel(key = "flash_$uid", factory = flashcardFactory)

                                VocabApp(
                                    viewModel = vocabViewModel,
                                    quizViewModel = quizViewModel,
                                    flashcardViewModel = flashcardViewModel,
                                    speechService = speechService,
                                    tenNguoiDung = displayName,
                                    username = "ID #$uid",
                                    initialWelcomeMessage = welcomeMessage,
                                    onDangXuat = {
                                        speechService.stop()
                                        repository.logout()
                                        authViewModel.resetForLogout()
                                        welcomeMessage = null
                                        isLoggedIn = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (::speechService.isInitialized) {
            speechService.stop()
        }
    }
}

@Composable
fun ManHinhDangNhap(
    viewModel: AuthViewModel,
    onDangNhapThanhCong: (isNewAccount: Boolean, displayName: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLogin = uiState.mode == AuthMode.LOGIN

    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showConfirmPassword by rememberSaveable { mutableStateOf(false) }
    var appeared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { appeared = true }
    LaunchedEffect(uiState.loggedIn) {
        if (uiState.loggedIn) {
            onDangNhapThanhCong(uiState.loggedInIsNewAccount, uiState.loggedInName)
        }
    }

    val aiEase = AiStudioEase
    val heroAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(350, easing = aiEase),
        label = "authHeroAlpha"
    )
    val heroOffset by animateDpAsState(
        targetValue = if (appeared) 0.dp else (-10).dp,
        animationSpec = tween(350, easing = aiEase),
        label = "authHeroOffset"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(350, delayMillis = 50, easing = aiEase),
        label = "authCardAlpha"
    )
    val cardOffset by animateDpAsState(
        targetValue = if (appeared) 0.dp else 12.dp,
        animationSpec = tween(350, delayMillis = 50, easing = aiEase),
        label = "authCardOffset"
    )
    val noteAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(350, delayMillis = 100, easing = aiEase),
        label = "authNoteAlpha"
    )
    val noteOffset by animateDpAsState(
        targetValue = if (appeared) 0.dp else 8.dp,
        animationSpec = tween(350, delayMillis = 100, easing = aiEase),
        label = "authNoteOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MauNen)
            .imePadding()
    ) {
        // Subtle ambient glows matching AuthScreen.tsx
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(MauChinh.copy(alpha = 0.20f), Color.Transparent),
                        radius = 650f
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 80.dp, end = 12.dp)
                .size(160.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(MauXanhDuong.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Hero Brand Block
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .alpha(heroAlpha)
                    .offset(y = heroOffset)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Outer neon halo glow
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(MauChinh.copy(alpha = 0.55f), MauXanhDuong.copy(alpha = 0.18f), Color.Transparent)
                                )
                            )
                    )
                    // Glowing V Logo box
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(MauTimDam, MauChinh, MauXanhDuong)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = MauChinhNhat.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "V",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "VocabMaster",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(50))
                            .border(1.dp, MauXanhDuong.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PRO",
                            color = MauXanhDuong,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Chinh phục từ vựng tiếng Anh thông minh với\nFlashcard 3D & Trắc nghiệm",
                    color = MauChuPhu,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Auth Card (opacity 0->1, y 12->0, delay 50ms)
            Surface(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .alpha(cardAlpha)
                    .offset(y = cardOffset),
                shape = RoundedCornerShape(24.dp),
                color = MauThe.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, MauVien)
            ) {
                Column(
                    modifier = Modifier
                        .animateContentSize(animationSpec = tween(260, easing = aiEase))
                        .padding(18.dp)
                ) {
                    // Sliding Segmented Tab Switcher
                    SlidingAuthTabs(
                        isLogin = isLogin,
                        onSelectLogin = {
                            if (!isLogin) {
                                viewModel.switchMode()
                                showPassword = false
                                showConfirmPassword = false
                            }
                        },
                        onSelectRegister = {
                            if (isLogin) {
                                viewModel.switchMode()
                                showPassword = false
                                showConfirmPassword = false
                            }
                        }
                    )

                    // Animated Error Banner
                    AnimatedVisibility(
                        visible = uiState.error != null,
                        enter = fadeIn(tween(180)) + expandVertically(tween(180)),
                        exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
                    ) {
                        uiState.error?.let { errMsg ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(MauHongDo.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                    .border(1.dp, MauHongDo.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = LucideIcons.AlertCircle,
                                    contentDescription = null,
                                    tint = MauHongDo,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errMsg,
                                    color = MauHongNhat,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tên đăng nhập
                    AuthStyledTextField(
                        label = "Tên đăng nhập",
                        value = uiState.username,
                        onValueChange = viewModel::onUsernameChange,
                        placeholder = if (isLogin) {
                            "Nhập tên đăng nhập (vd: hocvien)"
                        } else {
                            "Chọn tên đăng nhập (vd: minhanh)"
                        },
                        leadingIcon = LucideIcons.User,
                        accentColor = MauChinh,
                        enabled = !uiState.isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Next
                        )
                    )

                    // Tên hiển thị (Register only, animated expand)
                    AnimatedVisibility(
                        visible = !isLogin,
                        enter = fadeIn(tween(220, easing = aiEase)) + expandVertically(tween(220, easing = aiEase)),
                        exit = fadeOut(tween(220, easing = aiEase)) + shrinkVertically(tween(220, easing = aiEase))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthStyledTextField(
                                label = "Tên hiển thị",
                                value = uiState.displayName,
                                onValueChange = viewModel::onDisplayNameChange,
                                placeholder = "Ví dụ: Võ Anh Kiệt",
                                leadingIcon = LucideIcons.User,
                                accentColor = MauXanhDuong,
                                enabled = !uiState.isLoading,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mật khẩu
                    AuthStyledTextField(
                        label = "Mật khẩu",
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        placeholder = if (isLogin) {
                            "Nhập mật khẩu (mẫu: 123456)"
                        } else {
                            "Tối thiểu 6 ký tự"
                        },
                        leadingIcon = LucideIcons.Lock,
                        accentColor = MauChinh,
                        enabled = !uiState.isLoading,
                        isPassword = true,
                        passwordVisible = showPassword,
                        onTogglePasswordVisible = { showPassword = !showPassword },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (isLogin) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (isLogin) viewModel.submit() }
                        )
                    )

                    // Nhập lại mật khẩu (Register only)
                    AnimatedVisibility(
                        visible = !isLogin,
                        enter = fadeIn(tween(220, easing = aiEase)) + expandVertically(tween(220, easing = aiEase)),
                        exit = fadeOut(tween(220, easing = aiEase)) + shrinkVertically(tween(220, easing = aiEase))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthStyledTextField(
                                label = "Nhập lại mật khẩu",
                                value = uiState.confirmPassword,
                                onValueChange = viewModel::onConfirmPasswordChange,
                                placeholder = "Xác nhận lại mật khẩu",
                                leadingIcon = LucideIcons.KeyRound,
                                accentColor = MauXanhLa,
                                enabled = !uiState.isLoading,
                                isPassword = true,
                                passwordVisible = showConfirmPassword,
                                onTogglePasswordVisible = { showConfirmPassword = !showConfirmPassword },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { viewModel.submit() }
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary Purple Gradient CTA Button with press bounce
                    val ctaInteraction = remember { MutableInteractionSource() }
                    val ctaPressed by ctaInteraction.collectIsPressedAsState()
                    val ctaScale by animateFloatAsState(
                        targetValue = if (ctaPressed) 0.98f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "authCtaScale"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .scale(ctaScale)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(MauTimDam, MauChinh, MauTimViolet)
                                )
                            )
                            .border(
                                1.dp,
                                MauChinhNhat.copy(alpha = 0.35f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = ctaInteraction,
                                indication = null,
                                enabled = !uiState.isLoading,
                                onClick = viewModel::submit
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isLogin) LucideIcons.LogIn else LucideIcons.UserPlus,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isLogin) "Đăng nhập" else "Tạo tài khoản",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MauVien.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Demo Access with press bounce
                    val quickInteraction = remember { MutableInteractionSource() }
                    val quickPressed by quickInteraction.collectIsPressedAsState()
                    val quickScale by animateFloatAsState(
                        targetValue = if (quickPressed) 0.98f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "authQuickScale"
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .scale(quickScale)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MauThePhu.copy(alpha = 0.9f))
                            .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = quickInteraction,
                                indication = null,
                                enabled = !uiState.isLoading
                            ) {
                                if (isLogin) viewModel.quickDemoLogin() else viewModel.quickSampleRegister()
                            }
                            .padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.Zap,
                            contentDescription = null,
                            tint = MauVang,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AnimatedContent(
                            targetState = isLogin,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "quickDemoText"
                        ) { loginTab ->
                            Text(
                                text = if (loginTab) {
                                    "Đăng nhập mẫu tức thì (hocvien)"
                                } else {
                                    "Đăng ký & vào app mẫu tức thì"
                                },
                                color = MauXanhDuong,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (isLogin) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("Tài khoản mẫu: ")
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.SemiBold)) {
                                    append("hocvien")
                                }
                                append(" · Mật khẩu: ")
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.SemiBold)) {
                                    append("123456")
                                }
                            },
                            color = MauChuPhu,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Offline Room Database Security Note Card (opacity 0->1, y 8->0, delay 100ms)
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .alpha(noteAlpha)
                    .offset(y = noteOffset)
                    .background(MauThe.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                    .border(1.dp, MauVien.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(MauXanhLa.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        .border(1.dp, MauXanhLa.copy(alpha = 0.30f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LucideIcons.Database,
                        contentDescription = null,
                        tint = MauXanhLa,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = LucideIcons.ShieldCheck,
                                contentDescription = null,
                                tint = MauXanhLa,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Lưu cục bộ Room Database",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = LucideIcons.WifiOff,
                                contentDescription = null,
                                tint = MauXanhLa,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Offline",
                                color = MauXanhLa,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Dữ liệu tài khoản và từ vựng được bảo mật trực tiếp trên thiết bị, học mọi lúc không cần mạng.",
                        color = MauChuPhu,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SlidingAuthTabs(
    isLogin: Boolean,
    onSelectLogin: () -> Unit,
    onSelectRegister: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(MauNen, RoundedCornerShape(16.dp))
            .border(1.dp, MauVien, RoundedCornerShape(16.dp))
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (isLogin) 0.dp else tabWidth,
            animationSpec = spring(stiffness = 420f, dampingRatio = 0.78f),
            label = "authTabIndicator"
        )

        // Sliding pill indicator
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .height(38.dp)
                .background(
                    Brush.horizontalGradient(listOf(MauThePhu, Color(0xFF26325F))),
                    RoundedCornerShape(12.dp)
                )
                .border(1.dp, MauChinh.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        )

        val loginTextColor by animateColorAsState(
            targetValue = if (isLogin) Color.White else MauChuPhu,
            animationSpec = tween(200),
            label = "authLoginTabColor"
        )
        val registerTextColor by animateColorAsState(
            targetValue = if (!isLogin) Color.White else MauChuPhu,
            animationSpec = tween(200),
            label = "authRegisterTabColor"
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSelectLogin),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Đăng nhập",
                    color = loginTextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSelectRegister),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Đăng ký",
                    color = registerTextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun AuthStyledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    accentColor: Color,
    enabled: Boolean,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisible: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused) accentColor else MauVien,
        animationSpec = tween(180),
        label = "authFieldBorderColor"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (focused) 1.5.dp else 1.dp,
        animationSpec = tween(180),
        label = "authFieldBorderWidth"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = MauChuPhu,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(MauNen, RoundedCornerShape(12.dp))
                .border(
                    width = borderWidth,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(start = 12.dp, end = if (isPassword) 4.dp else 12.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = MauChuPhu.copy(alpha = 0.55f),
                        fontSize = 12.sp
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(accentColor),
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focused = it.isFocused }
                )
            }
            if (isPassword && onTogglePasswordVisible != null) {
                IconButton(
                    onClick = onTogglePasswordVisible,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) LucideIcons.EyeOff else LucideIcons.Eye,
                        contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                        tint = MauChuPhu,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
