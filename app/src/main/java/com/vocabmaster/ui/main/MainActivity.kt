package com.vocabmaster.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.vocabmaster.core.ui.enableDarkEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
import com.vocabmaster.core.speech.SpeechService
import com.vocabmaster.core.ui.AiStudioEase
import com.vocabmaster.core.ui.AppNavigator
import com.vocabmaster.core.ui.ChipLoc
import com.vocabmaster.core.ui.ConfirmDialog
import com.vocabmaster.core.ui.InPhoneTopToast
import com.vocabmaster.core.ui.LucideIcons
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChinhNhat
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauDo
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThe
import com.vocabmaster.core.ui.MauTheGradCuoi
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauTimDam
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.OThongKeNho
import com.vocabmaster.core.ui.StyledBottomNav
import com.vocabmaster.core.ui.VocabHeaderBar
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.core.ui.WordFormDialog
import com.vocabmaster.core.ui.WordItem
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.data.vocab.WordFilter
import com.vocabmaster.data.vocab.WordSort
import com.vocabmaster.ui.auth.AuthActivity
import com.vocabmaster.ui.flashcard.FlashcardTabContent
import com.vocabmaster.ui.flashcard.FlashcardViewModel
import com.vocabmaster.ui.quiz.QuizTabContent
import com.vocabmaster.ui.quiz.QuizViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private const val PREFETCH_DISTANCE = 5

class MainActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService
    private val requestedTab = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()

        val session = AppContainer.sessionStore(this)
        if (!session.isLoggedIn()) {
            moManHinhDangNhap()
            return
        }

        requestedTab.intValue = intent.getIntExtra(AppNavigator.EXTRA_START_TAB, 0)
        speechService = AppContainer.speechService(this)
        val tenNguoiDung = session.displayName().ifBlank { "bạn" }
        val userId = session.userId().coerceAtLeast(1L)
        val accountHandle = "ID #$userId"

        val factory = ViewModelFactory {
            VocabViewModel(
                repository = AppContainer.wordRepository(this),
                quizRepository = AppContainer.quizRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId
            )
        }
        val quizFactory = ViewModelFactory {
            QuizViewModel(
                wordRepository = AppContainer.wordRepository(this),
                quizRepository = AppContainer.quizRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId,
                questionCount = 5
            )
        }
        val flashcardFactory = ViewModelFactory {
            FlashcardViewModel(
                wordRepository = AppContainer.wordRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId
            )
        }

        setContent {
            val viewModel: VocabViewModel = viewModel(factory = factory)
            val quizViewModel: QuizViewModel = viewModel(factory = quizFactory)
            val flashcardViewModel: FlashcardViewModel = viewModel(factory = flashcardFactory)
            VocabTheme {
                VocabApp(
                    viewModel = viewModel,
                    quizViewModel = quizViewModel,
                    flashcardViewModel = flashcardViewModel,
                    speechService = speechService,
                    tenNguoiDung = tenNguoiDung,
                    username = accountHandle,
                    requestedTab = requestedTab.intValue,
                    onDangXuat = { dangXuat() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTab.intValue = intent.getIntExtra(AppNavigator.EXTRA_START_TAB, 0)
    }

    override fun onStop() {
        super.onStop()
        if (::speechService.isInitialized) {
            speechService.stop()
        }
    }

    @Suppress("DEPRECATION")
    private fun moManHinhDangNhap() {
        val intent = Intent(this, AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        overridePendingTransition(0, 0)
        finish()
    }

    private fun dangXuat() {
        AppContainer.sessionStore(this).clear()
        moManHinhDangNhap()
    }
}

@Composable
fun VocabApp(
    viewModel: VocabViewModel,
    quizViewModel: QuizViewModel,
    flashcardViewModel: FlashcardViewModel,
    speechService: SpeechService,
    tenNguoiDung: String,
    username: String,
    requestedTab: Int = 0,
    initialWelcomeMessage: String? = null,
    onDangXuat: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val quizUiState by quizViewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val levelStats by viewModel.levelStats.collectAsState()
    val quizStats by viewModel.quizStats.collectAsState()
    val challenges by viewModel.challenges.collectAsState()
    val challengePoints by viewModel.challengePoints.collectAsState()

    var tabDangChon by remember { mutableIntStateOf(requestedTab) }
    var lastQuizTotalWords by remember { mutableIntStateOf(-1) }
    val trangThaiDanhSach = rememberLazyListState()
    var menuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedWord by remember { mutableStateOf<Word?>(null) }
    var editingWord by remember { mutableStateOf<Word?>(null) }
    var searchFocused by remember { mutableStateOf(false) }
    var appeared by remember { mutableStateOf(false) }
    var topToastMessage by remember { mutableStateOf<String?>(null) }
    var topToastIsWarning by remember { mutableStateOf(false) }
    var modalError by remember { mutableStateOf<String?>(null) }
    var modalIsDuplicate by remember { mutableStateOf(false) }
    var modalErrorPulseKey by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showTopToast(msg: String, isWarning: Boolean = false) {
        topToastIsWarning = isWarning
        topToastMessage = msg
    }

    fun clearModalError() {
        modalError = null
        modalIsDuplicate = false
    }

    LaunchedEffect(Unit) {
        appeared = true
        topToastMessage = initialWelcomeMessage ?: "Chào mừng trở lại, $tenNguoiDung!"
    }

    LaunchedEffect(topToastMessage) {
        val currentMsg = topToastMessage ?: return@LaunchedEffect
        delay(2800)
        if (topToastMessage == currentMsg) {
            topToastMessage = null
        }
    }

    LaunchedEffect(requestedTab) {
        tabDangChon = requestedTab
    }

    LaunchedEffect(tabDangChon, stats.total) {
        if (tabDangChon == 1) {
            if (lastQuizTotalWords != -1 && lastQuizTotalWords != stats.total && !quizUiState.hasAnswered) {
                quizViewModel.startNewQuiz()
            }
            lastQuizTotalWords = stats.total
        } else if (tabDangChon == 2) {
            flashcardViewModel.syncIfCountChanged(stats.total)
        }
        speechService.stop()
    }

    LaunchedEffect(query) {
        trangThaiDanhSach.scrollToItem(0)
    }

    LaunchedEffect(trangThaiDanhSach, uiState.words.size, uiState.hasMore) {
        if (!uiState.hasMore) return@LaunchedEffect
        snapshotFlow {
            trangThaiDanhSach.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        }
            .distinctUntilChanged()
            .collect { chiSoCuoi ->
                if (chiSoCuoi >= uiState.words.size - PREFETCH_DISTANCE) {
                    viewModel.loadMore()
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { thongBao ->
            showTopToast(thongBao)
        }
    }
    LaunchedEffect(Unit) {
        quizViewModel.messages.collect { thongBao ->
            showTopToast(thongBao)
        }
    }
    LaunchedEffect(Unit) {
        flashcardViewModel.messages.collect { thongBao ->
            showTopToast(thongBao)
        }
    }

    val appAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.72f,
        animationSpec = tween(260, easing = AiStudioEase),
        label = "mainAppAlpha"
    )
    val appOffsetY by animateDpAsState(
        targetValue = if (appeared) 0.dp else 10.dp,
        animationSpec = tween(260, easing = AiStudioEase),
        label = "mainAppOffsetY"
    )

    Scaffold(
        containerColor = MauNen,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            VocabHeaderBar(
                subtitle = "Xin chào, $tenNguoiDung",
                streakCount = stats.learned,
                xpPoints = challengePoints,
                onStatsClick = { AppNavigator.openChallenges(context) },
                onLogoutClick = { showLogoutDialog = true }
            )
        },
        bottomBar = {
            StyledBottomNav(
                activeTab = tabDangChon,
                wordCount = stats.total,
                onSelectVocab = { tabDangChon = 0 },
                onSelectQuiz = { tabDangChon = 1 },
                onSelectFlashcard = { tabDangChon = 2 },
                onSelectProgress = { tabDangChon = 3 }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .alpha(appAlpha)
                .graphicsLayer { translationY = appOffsetY.toPx() }
        ) {
            AnimatedContent(
                targetState = tabDangChon,
                transitionSpec = {
                    val forward = targetState >= initialState
                    (fadeIn(tween(260, easing = AiStudioEase)) +
                        slideInHorizontally(tween(280, easing = AiStudioEase)) { width ->
                            if (forward) width / 10 else -width / 10
                        } +
                        scaleIn(tween(260, easing = AiStudioEase), initialScale = 0.985f)) togetherWith
                        (fadeOut(tween(160)) +
                            slideOutHorizontally(tween(180)) { width ->
                                if (forward) -width / 14 else width / 14
                            })
                },
                label = "mainTabSwitch",
                modifier = Modifier.fillMaxSize()
            ) { currentTab ->
                when (currentTab) {
                    1 -> {
                        QuizTabContent(
                            viewModel = quizViewModel,
                            speechService = speechService,
                            onBackToVocab = { tabDangChon = 0 },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }

                    2 -> {
                        FlashcardTabContent(
                            viewModel = flashcardViewModel,
                            speechService = speechService,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }

                    3 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            ManHinhTienDo(
                                stats = stats,
                                levelStats = levelStats,
                                quizStats = quizStats,
                                challenges = challenges,
                                challengePoints = challengePoints,
                                displayName = tenNguoiDung,
                                username = username,
                                onMoThuThach = { AppNavigator.openChallenges(context) },
                                onDangXuat = { showLogoutDialog = true },
                                onKhoiPhuc = { showResetDialog = true }
                            )
                        }
                    }

                    else -> {
                        val animatedPercent by animateFloatAsState(
                            targetValue = if (stats.total == 0) 0f else stats.learned.toFloat() / stats.total,
                            animationSpec = tween(500),
                            label = "mainVocabProgress"
                        )

                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp)
                            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Progress Banner Card (matches WordListTab.tsx & 01_tu_vung.png)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(MauThe, MauThe, MauTheGradCuoi)),
                            RoundedCornerShape(16.dp)
                        )
                        .border(1.dp, MauVien, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Đã học ${stats.learned} / ${stats.total} từ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(MauChinh.copy(alpha = 0.15f), RoundedCornerShape(50))
                                    .border(1.dp, MauChinh.copy(alpha = 0.30f), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${stats.learnedPercent}%",
                                    color = MauChinh,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .background(MauXanhDuong.copy(alpha = 0.10f), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Mục tiêu tuần",
                                    color = MauXanhDuong,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(9.dp))

                        // Indigo -> Emerald Gradient Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(MauNen)
                                .border(1.dp, MauVien.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedPercent.coerceIn(0f, 1f))
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(MauChinh, MauXanhLa)))
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MauVien.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // 3 Stat Grid matching WordListTab.tsx: Tổng số từ, Đã học, Yêu thích
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OThongKeNho(
                                tieuDe = "Tổng số từ",
                                giaTri = "${stats.total}",
                                mauTieuDe = MauChuPhu,
                                mauGiaTri = Color.White,
                                mauVien = MauVien.copy(alpha = 0.4f),
                                modifier = Modifier.weight(1f)
                            )
                            OThongKeNho(
                                tieuDe = "Đã học",
                                giaTri = "${stats.learned}",
                                mauTieuDe = MauXanhLa,
                                mauGiaTri = MauXanhLa,
                                mauVien = MauXanhLa.copy(alpha = 0.30f),
                                modifier = Modifier.weight(1f)
                            )
                            OThongKeNho(
                                tieuDe = "Yêu thích",
                                giaTri = "${stats.favorite}",
                                mauTieuDe = MauVang,
                                mauGiaTri = MauVang,
                                mauVien = MauVang.copy(alpha = 0.30f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Modern Search Box (WordListTab.tsx style) + compact options menu button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .background(MauThe, RoundedCornerShape(12.dp))
                            .border(
                                width = if (searchFocused) 1.5.dp else 1.dp,
                                color = if (searchFocused) MauChinh else MauVien,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.Search,
                            contentDescription = null,
                            tint = MauChuPhu,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.keyword.isEmpty()) {
                                Text(
                                    text = "Tìm kiếm từ...",
                                    color = MauChuPhu.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                            BasicTextField(
                                value = query.keyword,
                                onValueChange = viewModel::onKeywordChange,
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                cursorBrush = SolidColor(MauChinh),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { searchFocused = it.isFocused }
                            )
                        }
                        if (query.keyword.isNotEmpty()) {
                            Icon(
                                imageVector = LucideIcons.XClose,
                                contentDescription = "Xóa nội dung tìm kiếm",
                                tint = MauChuPhu,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { viewModel.onKeywordChange("") }
                            )
                        }
                    }

                    Box {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MauThe)
                                .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                                .clickable { menuExpanded = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LucideIcons.MoreVertical,
                                contentDescription = "Tùy chọn danh sách",
                                tint = MauChuPhu,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = MauThe
                        ) {
                            DropdownMenuItem(
                                text = { Text("Thêm từ mới", color = Color.White) },
                                onClick = {
                                    menuExpanded = false
                                    showAddDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Thử thách & Lịch sử", color = Color.White) },
                                onClick = {
                                    menuExpanded = false
                                    AppNavigator.openChallenges(context)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sắp xếp A-Z", color = Color.White) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.onSortChange(WordSort.A_TO_Z)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sắp xếp Z-A", color = Color.White) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.onSortChange(WordSort.Z_TO_A)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Xóa tất cả", color = MauDo) },
                                onClick = {
                                    menuExpanded = false
                                    showDeleteAllDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Giới thiệu", color = Color.White) },
                                onClick = {
                                    menuExpanded = false
                                    showAboutDialog = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val cacChipLoc = listOf(
                    WordFilter.ALL to "Tất cả (${stats.total})",
                    WordFilter.LEARNED to "Đã học (${stats.learned})",
                    WordFilter.UNLEARNED to "Chưa học (${stats.unlearned})",
                    WordFilter.FAVORITE to "Yêu thích (${stats.favorite})",
                    WordFilter.LEVEL_A1 to "Cấp A1",
                    WordFilter.LEVEL_A2 to "Cấp A2"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(cacChipLoc) { chip ->
                        ChipLoc(
                            text = chip.second,
                            dangChon = query.filter == chip.first,
                            onClick = { viewModel.onFilterChange(chip.first) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.isRefreshing) {
                    LinearProgressIndicator(
                        color = MauChinh,
                        trackColor = MauThePhu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                LazyColumn(
                    state = trangThaiDanhSach,
                    contentPadding = PaddingValues(bottom = 84.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items = uiState.words, key = { it.id }) { word ->
                        Box(modifier = Modifier.animateItem()) {
                            WordItem(
                                word = word,
                                onLearnClick = { viewModel.toggleLearned(word) },
                                onFavoriteClick = { viewModel.toggleFavorite(word) },
                                onSpeakClick = { speechService.speak(word.english) },
                                onEditClick = {
                                clearModalError()
                                editingWord = word
                            },
                                onDeleteClick = { selectedWord = word },
                                onShareClick = { AppNavigator.shareWord(context, word) },
                                onDictionaryClick = { AppNavigator.openDictionary(context, word.english) }
                            )
                        }
                    }

                    if (uiState.isLoading) {
                        item(key = "dang_tai_dau") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MauChinh,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Đang tải danh sách...", color = MauChuPhu, fontSize = 13.sp)
                            }
                        }
                    }

                    uiState.error?.let { thongBao ->
                        item(key = "loi_tai") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = thongBao,
                                    color = MauDo,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                                TextButton(onClick = { viewModel.retry() }) {
                                    Text(
                                        text = "Thử lại",
                                        color = MauChinhNhat,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (!uiState.isLoading && uiState.error == null && uiState.words.isEmpty()) {
                        item(key = "danh_sach_rong") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(MauThe.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                    .border(1.dp, MauVien, RoundedCornerShape(16.dp))
                                    .padding(24.dp)
                            ) {
                                Text(
                                    text = "Không tìm thấy từ vựng nào",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (query.keyword.isBlank() && query.filter == WordFilter.ALL) {
                                        "Nhấn nút + bên dưới để thêm từ mới."
                                    } else {
                                        "Thử tìm kiếm với từ khóa khác hoặc bấm nút bên dưới để thêm từ mới."
                                    },
                                    color = MauChuPhu,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MauChinh)
                                        .clickable {
                                            clearModalError()
                                            showAddDialog = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                ) {
                                    Icon(
                                        imageVector = LucideIcons.Plus,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Thêm từ ngay",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.words.isNotEmpty() && uiState.error == null) {
                        item(key = "chan_trang") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (uiState.isLoadingMore) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MauChinh,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (uiState.hasMore) {
                                        "Đang tải thêm từ..."
                                    } else {
                                        "Đã hiển thị tất cả ${uiState.words.size} từ"
                                    },
                                    color = MauChuPhu,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                }

                // Floating Action Button "+" (48.dp, bottom-right, to-tr gradient matching WordListTab.tsx)
                val fabInteraction = remember { MutableInteractionSource() }
                val fabPressed by fabInteraction.collectIsPressedAsState()
                val fabScale by animateFloatAsState(
                    targetValue = if (fabPressed) 0.90f else 1f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
                    label = "fabScale"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 10.dp)
                        .size(48.dp)
                        .scale(fabScale)
                        .shadow(
                            elevation = 12.dp,
                            shape = CircleShape,
                            ambientColor = MauTimDam,
                            spotColor = MauTimDam
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MauTimDam, MauChinh),
                                start = Offset(0f, 130f),
                                end = Offset(130f, 0f)
                            )
                        )
                        .border(1.dp, Color(0xFFA5B4FC).copy(alpha = 0.40f), CircleShape)
                        .clickable(
                            interactionSource = fabInteraction,
                            indication = null
                        ) {
                            clearModalError()
                            showAddDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LucideIcons.Plus,
                        contentDescription = "Thêm từ mới",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
                    }
                }
            }

            InPhoneTopToast(
                message = topToastMessage,
                isWarning = topToastIsWarning,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .zIndex(50f)
            )
        }
    }

    if (showAddDialog) {
        WordFormDialog(
            title = "Thêm từ mới",
            externalError = modalError,
            isDuplicateExternal = modalIsDuplicate,
            externalErrorPulseKey = modalErrorPulseKey,
            onClearExternalError = { clearModalError() },
            toastMessage = topToastMessage,
            toastIsWarning = topToastIsWarning,
            onDismiss = {
                clearModalError()
                showAddDialog = false
            },
            onSave = { english, phonetic, vietnamese, example, level, learned, favorite ->
                viewModel.saveWordIfNotDuplicate(
                    word = Word(
                        english = english,
                        phonetic = phonetic,
                        vietnamese = vietnamese,
                        example = example,
                        level = level,
                        learned = learned,
                        favorite = favorite
                    ),
                    isEdit = false,
                    onDuplicate = {
                        modalError = "Từ \"$english\" với nghĩa \"$vietnamese\" đã tồn tại trong kho từ vựng!"
                        modalIsDuplicate = true
                        modalErrorPulseKey++
                        showTopToast(
                            "Từ \"$english\" ($vietnamese) đã có trong kho từ vựng!",
                            isWarning = true
                        )
                    },
                    onSaved = {
                        clearModalError()
                        showAddDialog = false
                        showTopToast("Đã thêm từ mới \"$english\"! +15 XP")
                    }
                )
            }
        )
    }

    editingWord?.let { word ->
        WordFormDialog(
            title = "Chỉnh sửa từ",
            initialWord = word,
            externalError = modalError,
            isDuplicateExternal = modalIsDuplicate,
            externalErrorPulseKey = modalErrorPulseKey,
            onClearExternalError = { clearModalError() },
            toastMessage = topToastMessage,
            toastIsWarning = topToastIsWarning,
            onDismiss = {
                clearModalError()
                editingWord = null
            },
            onSave = { english, phonetic, vietnamese, example, level, learned, favorite ->
                viewModel.saveWordIfNotDuplicate(
                    word = word.copy(
                        english = english,
                        phonetic = phonetic,
                        vietnamese = vietnamese,
                        example = example,
                        level = level,
                        learned = learned,
                        favorite = favorite
                    ),
                    isEdit = true,
                    onDuplicate = {
                        modalError = "Từ \"$english\" với nghĩa \"$vietnamese\" đã tồn tại trong kho từ vựng!"
                        modalIsDuplicate = true
                        modalErrorPulseKey++
                        showTopToast(
                            "Từ \"$english\" ($vietnamese) đã có trong kho từ vựng!",
                            isWarning = true
                        )
                    },
                    onSaved = {
                        clearModalError()
                        editingWord = null
                        showTopToast("Đã cập nhật từ \"$english\"!")
                    }
                )
            }
        )
    }

    selectedWord?.let { word ->
        ConfirmDialog(
            title = "Xóa từ vựng",
            message = "Bạn có chắc muốn xóa từ '${word.english}'?",
            confirmText = "Xóa",
            onConfirm = {
                viewModel.deleteWord(word)
                selectedWord = null
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = "Đã xóa từ ${word.english}",
                        actionLabel = "Hoàn tác"
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.addWord(word)
                    }
                }
            },
            onDismiss = { selectedWord = null }
        )
    }

    if (showDeleteAllDialog) {
        ConfirmDialog(
            title = "Xóa tất cả",
            message = "Bạn có chắc muốn xóa toàn bộ danh sách từ vựng?",
            confirmText = "Xóa",
            onConfirm = {
                viewModel.deleteAllWords()
                showDeleteAllDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Đã xóa tất cả từ vựng")
                }
            },
            onDismiss = { showDeleteAllDialog = false }
        )
    }

    if (showResetDialog) {
        ConfirmDialog(
            title = "Khôi phục dữ liệu mẫu",
            message = "Danh sách từ hiện tại và tiến độ học sẽ bị thay bằng 50 từ mẫu ban đầu. Bạn có chắc chắn?",
            confirmText = "Khôi phục",
            confirmColor = MauXanhDuong,
            onConfirm = {
                viewModel.khoiPhucDuLieuMau()
                showResetDialog = false
                Toast.makeText(context, "Đã khôi phục dữ liệu mẫu", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = MauThe,
            titleContentColor = Color.White,
            textContentColor = MauChuPhu,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Giới thiệu", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ứng dụng Học từ vựng tiếng Anh (VocabMaster PRO)", fontWeight = FontWeight.SemiBold, color = Color.White)
                    Text("Mini Project môn Lập trình ứng dụng di động")
                    Text("Kiến trúc: 4 Database độc lập (User, Vocab, Quiz, Challenge)")
                    Text("Ngôn ngữ: Kotlin + Jetpack Compose + Material 3")
                    Text("Cơ sở dữ liệu: Room Database (SQLite)")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Đóng", color = MauXanhDuong, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Đăng xuất",
            message = "Bạn có chắc muốn đăng xuất khỏi tài khoản \"$tenNguoiDung\"?",
            confirmText = "Đăng xuất",
            onConfirm = {
                showLogoutDialog = false
                onDangXuat()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}
