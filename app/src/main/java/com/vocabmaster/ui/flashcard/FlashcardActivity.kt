package com.vocabmaster.ui.flashcard

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.vocabmaster.core.ui.enableDarkEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
import com.vocabmaster.core.speech.SpeechService
import com.vocabmaster.core.ui.AiStudioEase
import com.vocabmaster.core.ui.AppNavigator
import com.vocabmaster.core.ui.ConfirmDialog
import com.vocabmaster.core.ui.LucideIcons
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThe
import com.vocabmaster.core.ui.MauTheGradFlashcard
import com.vocabmaster.core.ui.MauTheGradIndigo
import com.vocabmaster.core.ui.MauTimDam
import com.vocabmaster.core.ui.MauTimNhat
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.StyledBottomNav
import com.vocabmaster.core.ui.VocabHeaderBar
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.core.ui.inferPartOfSpeech
import com.vocabmaster.data.vocab.WordStats

class FlashcardActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()

        speechService = AppContainer.speechService(this)
        val userId = AppContainer.sessionStore(this).userId().coerceAtLeast(1L)
        val factory = ViewModelFactory {
            FlashcardViewModel(
                wordRepository = AppContainer.wordRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId
            )
        }

        setContent {
            val viewModel: FlashcardViewModel = viewModel(factory = factory)
            VocabTheme {
                FlashcardScreen(viewModel = viewModel, speechService = speechService)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        speechService.stop()
    }
}

@Composable
fun FlashcardScreen(
    viewModel: FlashcardViewModel,
    speechService: SpeechService
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionStore = remember { AppContainer.sessionStore(context) }
    val userId = remember { sessionStore.userId().coerceAtLeast(1L) }
    val tenNguoiDung = remember { sessionStore.displayName().ifBlank { "bạn" } }
    val wordStats by remember { AppContainer.wordRepository(context).stats }.collectAsState(initial = WordStats())
    val challengePoints by remember { AppContainer.challengeRepository(context).observeTotalPoints(userId) }.collectAsState(initial = 0)
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val gocXoay by animateFloatAsState(
        targetValue = if (uiState.isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "latThe3D"
    )

    Scaffold(
        containerColor = MauNen,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            VocabHeaderBar(
                subtitle = "Xin chào, $tenNguoiDung",
                streakCount = wordStats.learned,
                xpPoints = challengePoints,
                onStatsClick = { AppNavigator.openChallenges(context) },
                onLogoutClick = { showLogoutDialog = true }
            )
        },
        bottomBar = {
            StyledBottomNav(
                activeTab = 2,
                wordCount = wordStats.total,
                onSelectVocab = { AppNavigator.openMainTab(context, 0) },
                onSelectQuiz = { AppNavigator.openQuiz(context, finishCurrent = true) },
                onSelectFlashcard = {},
                onSelectProgress = { AppNavigator.openMainTab(context, 3) }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        FlashcardTabContent(
            viewModel = viewModel,
            speechService = speechService,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Đăng xuất",
            message = "Bạn có chắc muốn đăng xuất khỏi tài khoản hiện tại?",
            confirmText = "Đăng xuất",
            onConfirm = {
                showLogoutDialog = false
                AppNavigator.logoutToAuth(context)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
fun FlashcardTabContent(
    viewModel: FlashcardViewModel,
    speechService: SpeechService,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var slideDir by remember { mutableIntStateOf(1) }

    Column(modifier = modifier) {

            when {
                uiState.isLoading -> {
                    Text(text = "Đang tải thẻ...", color = MauChuPhu)
                }

                uiState.words.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MauThe, RoundedCornerShape(16.dp))
                            .border(1.dp, MauVien, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = LucideIcons.Layers,
                                contentDescription = null,
                                tint = MauChuPhu.copy(alpha = 0.5f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Chưa có flashcard nào",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Hãy thêm từ mới ở màn hình Từ vựng để bắt đầu luyện tập với flashcard 3D.",
                                color = MauChuPhu,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    val word = uiState.currentWord ?: return@Column
                    val progressTarget = (uiState.currentIndex + 1).toFloat() / uiState.words.size
                    val animatedProgress by animateFloatAsState(
                        targetValue = progressTarget,
                        animationSpec = tween(300, easing = AiStudioEase),
                        label = "flashcardProgress"
                    )

                    // Top Header & Counter Pill
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Luyện Flashcard 3D",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Ghi nhớ phản xạ từ vựng",
                                color = MauChuPhu,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(MauChinh.copy(alpha = 0.15f), RoundedCornerShape(50))
                                .border(1.dp, MauChinh.copy(alpha = 0.30f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Thẻ ${uiState.currentIndex + 1} / ${uiState.words.size}",
                                color = MauTimNhat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(MauThe)
                            .border(1.dp, MauVien.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(MauChinh, MauXanhDuong)))
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // 3D Flip Card matching FlashcardTab.tsx & 03_flashcard.png
                    AnimatedContent(
                        targetState = uiState.currentIndex,
                        transitionSpec = {
                            (fadeIn(tween(240, easing = AiStudioEase)) +
                                slideInHorizontally(tween(260, easing = AiStudioEase)) { width ->
                                    if (slideDir >= 0) width / 5 else -width / 5
                                }) togetherWith
                                (fadeOut(tween(160)) +
                                    slideOutHorizontally(tween(180)) { width ->
                                        if (slideDir >= 0) -width / 5 else width / 5
                                    })
                        },
                        label = "flashcardSlide"
                    ) { cardIndex ->
                        val initialCard = remember(cardIndex, uiState.words.size) {
                            uiState.words.getOrNull(cardIndex)
                        } ?: return@AnimatedContent
                        var slotFlipped by remember(cardIndex) { mutableStateOf(false) }
                        var slotWord by remember(cardIndex) { mutableStateOf(initialCard) }
                        if (cardIndex == uiState.currentIndex) {
                            slotFlipped = uiState.isFlipped
                            slotWord = uiState.currentWord ?: initialCard
                        }
                        val word = slotWord
                        val gocXoay by animateFloatAsState(
                            targetValue = if (slotFlipped) 180f else 0f,
                            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                            label = "latThe3D_$cardIndex"
                        )
                        val dangHienMatTruoc = gocXoay <= 90f
                        val posTag = remember(word.english) { inferPartOfSpeech(word.english) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .graphicsLayer {
                                    rotationY = gocXoay
                                    cameraDistance = 12f * density
                                }
                                .clickable { viewModel.flipCard() },
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(
                                width = 2.dp,
                                color = if (!dangHienMatTruoc) MauChinh.copy(alpha = 0.55f) else MauVien
                            ),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                        val cardGradient = if (dangHienMatTruoc) {
                            Brush.linearGradient(listOf(MauThe, MauThe, MauTheGradFlashcard))
                        } else {
                            Brush.linearGradient(listOf(MauThe, MauThe, MauTheGradIndigo))
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(cardGradient)
                                .graphicsLayer {
                                    rotationY = if (dangHienMatTruoc) 0f else 180f
                                }
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top row badges
                            if (dangHienMatTruoc) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(50))
                                            .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = word.level,
                                            color = MauXanhDuong,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    if (posTag != null) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(MauVien.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = posTag,
                                                color = MauChuPhu,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (word.learned) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .background(MauXanhLa.copy(alpha = 0.15f), RoundedCornerShape(50))
                                                .border(1.dp, MauXanhLa.copy(alpha = 0.30f), RoundedCornerShape(50))
                                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = LucideIcons.Check,
                                                contentDescription = null,
                                                tint = MauXanhLa,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Đã thuộc",
                                                color = MauXanhLa,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Icon(
                                        imageVector = if (word.favorite) LucideIcons.StarFilled else LucideIcons.StarOutline,
                                        contentDescription = "Yêu thích",
                                        tint = if (word.favorite) MauVang else MauChuPhu,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { viewModel.toggleFavorite(word) }
                                    )
                                }

                                // Center Front: Word + IPA + Nghe phat am pill
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = word.english,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = word.phonetic,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = MauChuPhu,
                                        fontStyle = FontStyle.Italic
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(MauNen)
                                            .border(1.dp, MauVien, RoundedCornerShape(50))
                                            .clickable { speechService.speak(word.english) }
                                            .padding(horizontal = 14.dp, vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = LucideIcons.Volume2,
                                            contentDescription = null,
                                            tint = MauTimNhat,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Nghe phát âm",
                                            color = MauTimNhat,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                // Bottom prompt
                                Column {
                                    HorizontalDivider(color = MauVien.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = LucideIcons.Sparkles,
                                            contentDescription = null,
                                            tint = MauChinh,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Chạm vào thẻ để lật xem nghĩa",
                                            color = MauChuPhu,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            } else {
                                // BACK SIDE
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(50))
                                            .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Cấp độ ${word.level}",
                                            color = MauXanhDuong,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(MauChinh.copy(alpha = 0.15f), RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Mặt sau",
                                            color = MauChinh,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "NGHĨA TIẾNG VIỆT",
                                        color = MauChuPhu,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = word.vietnamese,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = MauVien.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "VÍ DỤ TRONG CÂU",
                                        color = MauChuPhu,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "\"${word.example}\"",
                                        color = MauChuPhu,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 18.sp
                                    )
                                }

                                Column {
                                    HorizontalDivider(color = MauVien.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val learnedPillBg by animateColorAsState(
                                            targetValue = if (word.learned) MauXanhLa.copy(alpha = 0.2f) else MauNen,
                                            animationSpec = tween(200),
                                            label = "fcLearnBg"
                                        )
                                        val learnedPillBorder by animateColorAsState(
                                            targetValue = if (word.learned) MauXanhLa.copy(alpha = 0.4f) else MauVien,
                                            animationSpec = tween(200),
                                            label = "fcLearnBorder"
                                        )
                                        val learnedPillTint by animateColorAsState(
                                            targetValue = if (word.learned) MauXanhLa else MauChuPhu,
                                            animationSpec = tween(200),
                                            label = "fcLearnTint"
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(learnedPillBg)
                                                .border(1.dp, learnedPillBorder, RoundedCornerShape(10.dp))
                                                .clickable(enabled = !word.learned) {
                                                    viewModel.markLearned(word)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = LucideIcons.Check,
                                                contentDescription = null,
                                                tint = learnedPillTint,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (word.learned) "Đã thuộc từ này" else "Đánh dấu đã thuộc",
                                                color = learnedPillTint,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Text(
                                            text = "Chạm lại để lật",
                                            color = MauChuPhu,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Control Buttons matching FlashcardTab.tsx: Lật thẻ | Nghe | Từ tiếp theo >
                    val flipInteraction = remember { MutableInteractionSource() }
                    val flipPressed by flipInteraction.collectIsPressedAsState()
                    val flipScale by animateFloatAsState(
                        targetValue = if (flipPressed) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                        label = "fcFlipScale"
                    )
                    val speakInteraction = remember { MutableInteractionSource() }
                    val speakPressed by speakInteraction.collectIsPressedAsState()
                    val speakScale by animateFloatAsState(
                        targetValue = if (speakPressed) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                        label = "fcSpeakScale"
                    )
                    val nextInteraction = remember { MutableInteractionSource() }
                    val nextPressed by nextInteraction.collectIsPressedAsState()
                    val nextScale by animateFloatAsState(
                        targetValue = if (nextPressed) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                        label = "fcNextScale"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .scale(flipScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MauThe)
                                .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                                .clickable(interactionSource = flipInteraction, indication = null) {
                                    viewModel.flipCard()
                                }
                        ) {
                            Icon(
                                imageVector = LucideIcons.RotateCcw,
                                contentDescription = null,
                                tint = MauChinh,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lật thẻ",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(0.9f)
                                .height(44.dp)
                                .scale(speakScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MauThe)
                                .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                                .clickable(interactionSource = speakInteraction, indication = null) {
                                    speechService.speak(word.english)
                                }
                        ) {
                            Icon(
                                imageVector = LucideIcons.Volume2,
                                contentDescription = null,
                                tint = MauXanhDuong,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nghe",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(44.dp)
                                .scale(nextScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.horizontalGradient(listOf(MauTimDam, MauChinh)))
                                .clickable(interactionSource = nextInteraction, indication = null) {
                                    slideDir = 1
                                    viewModel.nextCard()
                                }
                        ) {
                            Text(
                                text = "Từ tiếp theo",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = LucideIcons.ChevronRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Previous word subtle button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                slideDir = -1
                                viewModel.previousCard()
                            }
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.ChevronLeft,
                            contentDescription = null,
                            tint = MauChuPhu,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Quay lại từ trước",
                            color = MauChuPhu,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
