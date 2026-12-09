package com.vocabmaster.ui.quiz

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.vocabmaster.core.ui.enableDarkEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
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
import com.vocabmaster.core.ui.MauDo
import com.vocabmaster.core.ui.MauHongNhat
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThe
import com.vocabmaster.core.ui.MauTimDam
import com.vocabmaster.core.ui.MauTimNhat
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.StyledBottomNav
import com.vocabmaster.core.ui.VocabHeaderBar
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.data.quiz.QuizLogic
import com.vocabmaster.data.vocab.WordStats

class QuizActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()

        speechService = AppContainer.speechService(this)
        val soCauHoi = intent.getIntExtra("SO_CAU_HOI", 5)
        val userId = AppContainer.sessionStore(this).userId().coerceAtLeast(1L)

        val factory = ViewModelFactory {
            QuizViewModel(
                wordRepository = AppContainer.wordRepository(this),
                quizRepository = AppContainer.quizRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId,
                questionCount = soCauHoi
            )
        }

        setContent {
            val viewModel: QuizViewModel = viewModel(factory = factory)
            VocabTheme {
                QuizScreen(viewModel = viewModel, speechService = speechService)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        speechService.stop()
    }
}

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    speechService: SpeechService
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val sessionStore = remember { AppContainer.sessionStore(context) }
    val userId = remember { sessionStore.userId().coerceAtLeast(1L) }
    val tenNguoiDung = remember { sessionStore.displayName().ifBlank { "bạn" } }
    val wordStats by remember { AppContainer.wordRepository(context).stats }.collectAsState(initial = WordStats())
    val challengePoints by remember { AppContainer.challengeRepository(context).observeTotalPoints(userId) }.collectAsState(initial = 0)
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MauNen,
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
                activeTab = 1,
                wordCount = wordStats.total,
                onSelectVocab = { AppNavigator.openMainTab(context, 0) },
                onSelectQuiz = {},
                onSelectFlashcard = { AppNavigator.openFlashcard(context, finishCurrent = true) },
                onSelectProgress = { AppNavigator.openMainTab(context, 3) }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        QuizTabContent(
            viewModel = viewModel,
            speechService = speechService,
            onBackToVocab = { AppNavigator.openMainTab(context, 0) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
fun QuizTabContent(
    viewModel: QuizViewModel,
    speechService: SpeechService,
    onBackToVocab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier) {
        val quizViewPhase = when {
            uiState.isLoading -> 0
            uiState.questionWords.isEmpty() -> 1
            uiState.isCompleted -> 2
            else -> 3
        }
        AnimatedContent(
            targetState = quizViewPhase,
            transitionSpec = {
                (fadeIn(tween(260, easing = AiStudioEase)) +
                    scaleIn(tween(260, easing = AiStudioEase), initialScale = 0.96f)) togetherWith
                    (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.97f))
            },
            label = "quizPhaseTransition",
            modifier = Modifier.fillMaxSize()
        ) { phase ->
            when (phase) {
                0 -> {
                    Text(text = "Đang tải câu hỏi...", color = MauChuPhu)
                }

                1 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MauVien),
                        colors = CardDefaults.cardColors(containerColor = MauThe)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = LucideIcons.HelpCircle,
                                contentDescription = null,
                                tint = MauChuPhu.copy(alpha = 0.6f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Chưa đủ từ vựng để tạo bài kiểm tra",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Cần thêm từ vựng ở màn hình chính để bắt đầu bài kiểm tra trắc nghiệm.",
                                color = MauChuPhu,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MauChinh)
                                    .clickable { onBackToVocab() }
                            ) {
                                Icon(
                                    imageVector = LucideIcons.ArrowLeft,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quay lại thêm từ", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                2 -> {
                    val total = uiState.questionWords.size
                    val percentage = if (total == 0) 0 else (uiState.score * 100) / total
                    val grade = QuizLogic.rankScore(uiState.score, total)
                    val gradeColor = when {
                        percentage >= 80 -> MauXanhLa
                        percentage >= 60 -> MauChinh
                        percentage >= 40 -> MauVang
                        else -> MauDo
                    }
                    var bounce by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { bounce = true }
                    val trophyScale by animateFloatAsState(
                        targetValue = if (bounce) 1f else 0.7f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                        label = "trophyBounce"
                    )
                    val animatedResultBar by animateFloatAsState(
                        targetValue = percentage / 100f,
                        animationSpec = tween(700),
                        label = "resultBar"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MauThe, RoundedCornerShape(20.dp))
                                .border(1.dp, MauVien, RoundedCornerShape(20.dp))
                                .padding(20.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .scale(trophyScale)
                                        .background(gradeColor.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                                        .border(1.dp, gradeColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = LucideIcons.Trophy,
                                        contentDescription = null,
                                        tint = gradeColor,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Hoàn thành bài kiểm tra!",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Đã hoàn thành $total câu trắc nghiệm",
                                    fontSize = 12.sp,
                                    color = MauChuPhu
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // 2-column Score & Grade cards
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(MauNen.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                            .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        Text("Điểm số", color = MauChuPhu, fontSize = 11.sp)
                                        Text(
                                            text = "${uiState.score} / $total",
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "+${uiState.score * 10} XP",
                                            color = MauXanhLa,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(MauNen.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                            .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        Text("Xếp loại", color = MauChuPhu, fontSize = 11.sp)
                                        Text(
                                            text = grade,
                                            color = gradeColor,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "$percentage% chính xác",
                                            color = MauChuPhu,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Result progress bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(MauNen)
                                        .border(1.dp, MauVien, CircleShape)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(animatedResultBar.coerceIn(0f, 1f))
                                            .clip(CircleShape)
                                            .background(gradeColor)
                                    )
                                }

                                if (uiState.completedChallengeTitles.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MauXanhDuong.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                            .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = LucideIcons.Sparkles,
                                            contentDescription = null,
                                            tint = MauXanhDuong,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Hoàn thành thử thách: ${uiState.completedChallengeTitles.joinToString(", ")}",
                                            color = MauXanhDuong,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Làm lại | Quay lại
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MauChinh)
                                            .clickable { viewModel.startNewQuiz() }
                                    ) {
                                        Icon(
                                            imageVector = LucideIcons.RotateCcw,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Làm lại", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MauNen)
                                            .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                                            .clickable { onBackToVocab() }
                                    ) {
                                        Icon(
                                            imageVector = LucideIcons.ArrowLeft,
                                            contentDescription = null,
                                            tint = MauChuPhu,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Quay lại", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }

                        if (uiState.answerHistory.isNotEmpty()) {
                            Text(
                                text = "Chi tiết các câu hỏi:",
                                color = MauChuPhu,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            uiState.answerHistory.forEach { item ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MauThe, RoundedCornerShape(14.dp))
                                        .border(
                                            width = 1.dp,
                                            color = if (item.isCorrect) MauXanhLa.copy(alpha = 0.28f) else MauDo.copy(alpha = 0.28f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = item.questionText,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (item.isCorrect) MauXanhLa.copy(alpha = 0.16f) else MauDo.copy(alpha = 0.16f),
                                                    RoundedCornerShape(50)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (item.isCorrect) "Đúng" else "Sai",
                                                color = if (item.isCorrect) MauXanhLa else MauHongNhat,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = buildAnnotatedString {
                                            append("Bạn chọn: ")
                                            withStyle(
                                                SpanStyle(
                                                    color = if (item.isCorrect) MauXanhLa else MauHongNhat,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            ) {
                                                append(item.selected)
                                            }
                                        },
                                        color = MauChuPhu,
                                        fontSize = 12.sp
                                    )
                                    if (!item.isCorrect) {
                                        Text(
                                            text = buildAnnotatedString {
                                                append("Đáp án đúng: ")
                                                withStyle(
                                                    SpanStyle(
                                                        color = MauXanhLa,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                ) {
                                                    append(item.correctAnswer)
                                                }
                                            },
                                            color = MauChuPhu,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val totalQuestions = uiState.questionWords.size
                    val progressTarget = if (totalQuestions == 0) 0f else (uiState.currentIndex + 1).toFloat() / totalQuestions
                    val animatedQuizProgress by animateFloatAsState(
                        targetValue = progressTarget,
                        animationSpec = tween(320, easing = AiStudioEase),
                        label = "quizProgress"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Quiz Header Row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bài kiểm tra từ vựng",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Trắc nghiệm phản xạ nghĩa",
                                    color = MauChuPhu,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(MauChinh.copy(alpha = 0.2f), RoundedCornerShape(50))
                                    .border(1.dp, MauChinh.copy(alpha = 0.30f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Câu ${uiState.currentIndex + 1} / $totalQuestions",
                                    color = MauTimNhat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MauThe)
                                .border(1.dp, MauVien, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedQuizProgress.coerceIn(0f, 1f))
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(MauTimDam, MauChinh)))
                            )
                        }

                        AnimatedContent(
                            targetState = uiState.currentIndex,
                            transitionSpec = {
                                (fadeIn(tween(260, easing = AiStudioEase)) +
                                    slideInHorizontally(tween(280, easing = AiStudioEase)) { it / 6 }) togetherWith
                                    (fadeOut(tween(150)) + slideOutHorizontally(tween(170)) { -it / 6 })
                            },
                            label = "quizQuestionSlide"
                        ) { qIndex ->
                            val word = remember(qIndex) { uiState.currentWord } ?: return@AnimatedContent
                            val chieuNguoc = remember(qIndex) { uiState.isReverseDirection }
                            val dapAnDung = remember(qIndex) { uiState.correctAnswer }
                            val choices = remember(qIndex) { uiState.currentChoices }
                            var frozenHasAnswered by remember(qIndex) { mutableStateOf(false) }
                            var frozenChoice by remember(qIndex) { mutableStateOf<String?>(null) }
                            if (qIndex == uiState.currentIndex) {
                                frozenHasAnswered = uiState.hasAnswered
                                frozenChoice = uiState.selectedChoice
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Question Card (matches QuizTab.tsx & 02_kiem_tra.png)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MauThe, RoundedCornerShape(16.dp))
                                .border(1.dp, MauVien, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (chieuNguoc) "VI ➔ EN" else "EN ➔ VI",
                                            color = MauXanhDuong,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (!chieuNguoc) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MauNen)
                                                .border(1.dp, MauVien, RoundedCornerShape(8.dp))
                                                .clickable { speechService.speak(word.english) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = LucideIcons.Volume2,
                                                contentDescription = "Nghe phát âm",
                                                tint = MauTimNhat,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (chieuNguoc) {
                                        "\"${word.vietnamese}\" là nghĩa của từ nào?"
                                    } else {
                                        "Từ \"${word.english}\" có nghĩa là gì?"
                                    },
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 23.sp
                                )

                                if (!chieuNguoc) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = word.phonetic,
                                        color = MauChuPhu,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }
                        }

                        // 4 Full-width Stacked Answer Cards matching 02_kiem_tra.png
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            choices.forEachIndexed { idx, luaChon ->
                                val letter = "ABCD".getOrElse(idx) { '?' }
                                val hasAnswered = frozenHasAnswered
                                val isCorrect = luaChon == dapAnDung
                                val isSelected = luaChon == frozenChoice

                                val cardBg by animateColorAsState(
                                    targetValue = when {
                                        !hasAnswered -> MauThe
                                        isCorrect -> MauXanhLa.copy(alpha = 0.20f)
                                        isSelected -> MauDo.copy(alpha = 0.20f)
                                        else -> MauThe.copy(alpha = 0.45f)
                                    },
                                    animationSpec = tween(200),
                                    label = "quizCardBg_$idx"
                                )
                                val cardBorder by animateColorAsState(
                                    targetValue = when {
                                        !hasAnswered -> MauVien
                                        isCorrect -> MauXanhLa
                                        isSelected -> MauDo
                                        else -> MauVien.copy(alpha = 0.4f)
                                    },
                                    animationSpec = tween(200),
                                    label = "quizCardBorder_$idx"
                                )
                                val badgeBg by animateColorAsState(
                                    targetValue = when {
                                        hasAnswered && isCorrect -> MauXanhLa
                                        hasAnswered && isSelected -> MauDo
                                        else -> MauNen
                                    },
                                    animationSpec = tween(200),
                                    label = "quizBadgeBg_$idx"
                                )
                                val badgeBorder by animateColorAsState(
                                    targetValue = when {
                                        hasAnswered && isCorrect -> MauXanhLa
                                        hasAnswered && isSelected -> MauDo
                                        else -> MauVien
                                    },
                                    animationSpec = tween(200),
                                    label = "quizBadgeBorder_$idx"
                                )
                                val badgeTextColor = when {
                                    hasAnswered && isCorrect -> Color.Black
                                    hasAnswered && isSelected -> Color.White
                                    else -> MauChuPhu
                                }
                                val optionTextColor by animateColorAsState(
                                    targetValue = when {
                                        !hasAnswered -> Color.White
                                        isCorrect -> MauXanhLa
                                        isSelected -> MauHongNhat
                                        else -> MauChuPhu
                                    },
                                    animationSpec = tween(200),
                                    label = "quizOptText_$idx"
                                )
                                val optInteraction = remember { MutableInteractionSource() }
                                val optPressed by optInteraction.collectIsPressedAsState()
                                val optScale by animateFloatAsState(
                                    targetValue = if (optPressed && !hasAnswered) 0.98f else 1f,
                                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                                    label = "quizOptScale_$idx"
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .scale(optScale)
                                        .alpha(if (hasAnswered && !isCorrect && !isSelected) 0.6f else 1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(cardBg)
                                        .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
                                        .clickable(
                                            interactionSource = optInteraction,
                                            indication = null,
                                            enabled = !hasAnswered
                                        ) {
                                            viewModel.submitAnswer(luaChon)
                                        }
                                        .padding(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(badgeBg, RoundedCornerShape(8.dp))
                                            .border(1.dp, badgeBorder, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$letter",
                                            color = badgeTextColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = luaChon,
                                        color = optionTextColor,
                                        fontWeight = if (hasAnswered && (isCorrect || isSelected)) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (hasAnswered && isCorrect) {
                                        Icon(
                                            imageVector = LucideIcons.CheckCircle2,
                                            contentDescription = null,
                                            tint = MauXanhLa,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else if (hasAnswered && isSelected) {
                                        Icon(
                                            imageVector = LucideIcons.XCircle,
                                            contentDescription = null,
                                            tint = MauDo,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Immediate feedback & "Câu tiếp theo" button (matches QuizTab.tsx lines 362-398)
                        AnimatedVisibility(
                            visible = frozenHasAnswered,
                            enter = fadeIn(tween(220, easing = AiStudioEase)) + expandVertically(tween(220, easing = AiStudioEase))
                        ) {
                            val answeredCorrectly = frozenChoice == dapAnDung
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (answeredCorrectly) MauXanhLa.copy(alpha = 0.15f) else MauDo.copy(alpha = 0.15f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (answeredCorrectly) MauXanhLa.copy(alpha = 0.30f) else MauDo.copy(alpha = 0.30f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (answeredCorrectly) LucideIcons.CheckCircle2 else LucideIcons.XCircle,
                                        contentDescription = null,
                                        tint = if (answeredCorrectly) MauXanhLa else MauHongNhat,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (answeredCorrectly) {
                                        Text(
                                            text = "Chính xác! +10 XP",
                                            color = MauXanhLa,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    } else {
                                        Text(
                                            text = buildAnnotatedString {
                                                append("Chưa đúng! Đáp án đúng: ")
                                                withStyle(
                                                    SpanStyle(
                                                        color = MauXanhLa,
                                                        fontWeight = FontWeight.Bold,
                                                        textDecoration = TextDecoration.Underline
                                                    )
                                                ) {
                                                    append(dapAnDung)
                                                }
                                            },
                                            color = MauHongNhat,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                val nextBtnInteraction = remember { MutableInteractionSource() }
                                val nextBtnPressed by nextBtnInteraction.collectIsPressedAsState()
                                val nextBtnScale by animateFloatAsState(
                                    targetValue = if (nextBtnPressed) 0.98f else 1f,
                                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                                    label = "quizNextScale"
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .scale(nextBtnScale)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.horizontalGradient(listOf(MauTimDam, MauChinh)))
                                        .clickable(
                                            interactionSource = nextBtnInteraction,
                                            indication = null
                                        ) { viewModel.nextQuestion() }
                                ) {
                                    Text(
                                        text = if (qIndex == totalQuestions - 1) "Xem kết quả" else "Câu tiếp theo",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = LucideIcons.ArrowRight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                            }
                        }
                    }
                }
            }
        }
    }
}
