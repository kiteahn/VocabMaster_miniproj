package com.vocabmaster.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
import com.vocabmaster.core.speech.SpeechService
import com.vocabmaster.core.ui.AppNavigator
import com.vocabmaster.core.ui.ChipLoc
import com.vocabmaster.core.ui.ConfirmDialog
import com.vocabmaster.core.ui.DauTrang
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChinhNhat
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauDo
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.OThongKeNho
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.core.ui.WordFormDialog
import com.vocabmaster.core.ui.WordItem
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.data.vocab.WordFilter
import com.vocabmaster.data.vocab.WordSort
import com.vocabmaster.ui.auth.AuthActivity
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private const val PREFETCH_DISTANCE = 5

class MainActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val session = AppContainer.sessionStore(this)
        if (!session.isLoggedIn()) {
            moManHinhDangNhap()
            return
        }

        speechService = AppContainer.speechService(this)
        val tenNguoiDung = session.displayName().ifBlank { "bạn" }
        val userId = session.userId().coerceAtLeast(1L)

        val factory = ViewModelFactory {
            VocabViewModel(
                repository = AppContainer.wordRepository(this),
                quizRepository = AppContainer.quizRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId
            )
        }

        setContent {
            val viewModel: VocabViewModel = viewModel(factory = factory)
            VocabTheme {
                VocabApp(
                    viewModel = viewModel,
                    speechService = speechService,
                    tenNguoiDung = tenNguoiDung,
                    onDangXuat = { dangXuat() }
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (::speechService.isInitialized) {
            speechService.stop()
        }
    }

    private fun moManHinhDangNhap() {
        val intent = Intent(this, AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun dangXuat() {
        AppContainer.sessionStore(this).clear()
        moManHinhDangNhap()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabApp(
    viewModel: VocabViewModel,
    speechService: SpeechService,
    tenNguoiDung: String,
    onDangXuat: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val levelStats by viewModel.levelStats.collectAsState()
    val quizStats by viewModel.quizStats.collectAsState()
    val challenges by viewModel.challenges.collectAsState()
    val challengePoints by viewModel.challengePoints.collectAsState()

    var tabDangChon by remember { mutableStateOf(0) }
    val trangThaiDanhSach = rememberLazyListState()
    var menuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedWord by remember { mutableStateOf<Word?>(null) }
    var editingWord by remember { mutableStateOf<Word?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
            snackbarHostState.showSnackbar(thongBao)
        }
    }

    val mauTab = NavigationBarItemDefaults.colors(
        selectedIconColor = MauChinhNhat,
        selectedTextColor = MauChinhNhat,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MauChuPhu,
        unselectedTextColor = MauChuPhu
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { DauTrang() },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Text(text = "⋮", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Xin chào, $tenNguoiDung",
                                        color = MauChuPhu,
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = {},
                                enabled = false
                            )
                            HorizontalDivider(color = MauVien.copy(alpha = 0.6f))
                            DropdownMenuItem(
                                text = { Text("Thêm từ mới") },
                                onClick = {
                                    menuExpanded = false
                                    showAddDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Làm bài kiểm tra") },
                                onClick = {
                                    menuExpanded = false
                                    AppNavigator.openQuiz(context)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ôn tập Flashcard") },
                                onClick = {
                                    menuExpanded = false
                                    AppNavigator.openFlashcard(context)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Thử thách & Lịch sử") },
                                onClick = {
                                    menuExpanded = false
                                    AppNavigator.openChallenges(context)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sắp xếp A-Z") },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.onSortChange(WordSort.A_TO_Z)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sắp xếp Z-A") },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.onSortChange(WordSort.Z_TO_A)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Xóa tất cả") },
                                onClick = {
                                    menuExpanded = false
                                    showDeleteAllDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Giới thiệu") },
                                onClick = {
                                    menuExpanded = false
                                    showAboutDialog = true
                                }
                            )
                            HorizontalDivider(color = MauVien.copy(alpha = 0.6f))
                            DropdownMenuItem(
                                text = { Text("Đăng xuất", color = MauDo) },
                                onClick = {
                                    menuExpanded = false
                                    showLogoutDialog = true
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MauVien.copy(alpha = 0.6f))
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = tabDangChon == 0,
                        onClick = { tabDangChon = 0 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = MauChinh) {
                                        Text(text = "${stats.total}", color = Color.White)
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Home, contentDescription = null)
                            }
                        },
                        label = { Text("Từ vựng") },
                        colors = mauTab
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { AppNavigator.openQuiz(context) },
                        icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) },
                        label = { Text("Kiểm tra") },
                        colors = mauTab
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { AppNavigator.openFlashcard(context) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        label = { Text("Flashcard") },
                        colors = mauTab
                    )
                    NavigationBarItem(
                        selected = tabDangChon == 3,
                        onClick = { tabDangChon = 3 },
                        icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                        label = { Text("Tiến độ") },
                        colors = mauTab
                    )
                }
            }
        },
        floatingActionButton = {
            if (tabDangChon == 0) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MauChinh,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text = "+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        if (tabDangChon == 3) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                ManHinhTienDo(
                    stats = stats,
                    levelStats = levelStats,
                    quizStats = quizStats,
                    challenges = challenges,
                    challengePoints = challengePoints,
                    onMoThuThach = { AppNavigator.openChallenges(context) },
                    onKhoiPhuc = { showResetDialog = true }
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MauVien),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Đã học ${stats.learned} / ${stats.total} từ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(MauChinh, RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${stats.learnedPercent}%",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = "Mục tiêu tuần", color = MauChuPhu, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { if (stats.total == 0) 0f else stats.learned.toFloat() / stats.total },
                            color = MauChinh,
                            trackColor = MauThePhu,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MauVien)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OThongKeNho("Tổng số từ", "${stats.total}", MauChuPhu, Color.White, Modifier.weight(1f))
                            OThongKeNho("Đã học", "${stats.learned}", MauXanhLa, MauXanhLa, Modifier.weight(1f))
                            OThongKeNho("Yêu thích", "${stats.favorite}", MauVang, MauVang, Modifier.weight(1f))
                            OThongKeNho("Chưa học", "${stats.unlearned}", MauXanhDuong, Color.White, Modifier.weight(1f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val cacChipLoc = listOf(
                    WordFilter.ALL to "Tất cả (${stats.total})",
                    WordFilter.LEARNED to "Đã học (${stats.learned})",
                    WordFilter.UNLEARNED to "Chưa học (${stats.unlearned})",
                    WordFilter.FAVORITE to "Yêu thích (${stats.favorite})",
                    WordFilter.LEVEL_A1 to "Cấp A1",
                    WordFilter.LEVEL_A2 to "Cấp A2"
                )
                OutlinedTextField(
                    value = query.keyword,
                    onValueChange = viewModel::onKeywordChange,
                    placeholder = { Text("Tìm kiếm từ tiếng Anh hoặc nghĩa Việt...", fontSize = 13.sp, color = MauChuPhu) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MauChuPhu) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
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
                        WordItem(
                            word = word,
                            onLearnClick = { viewModel.toggleLearned(word) },
                            onFavoriteClick = { viewModel.toggleFavorite(word) },
                            onSpeakClick = { speechService.speak(word.english) },
                            onEditClick = { editingWord = word },
                            onDeleteClick = { selectedWord = word },
                            onShareClick = { AppNavigator.shareWord(context, word) },
                            onDictionaryClick = { AppNavigator.openDictionary(context, word.english) }
                        )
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
                            Text(
                                text = if (query.keyword.isBlank() && query.filter == WordFilter.ALL) {
                                    "Danh sách từ vựng đang trống. Nhấn + để thêm từ mới."
                                } else {
                                    "Không tìm thấy từ nào phù hợp."
                                },
                                color = MauChuPhu,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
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
        }
    }

    if (showAddDialog) {
        WordFormDialog(
            title = "Thêm từ mới",
            onDismiss = { showAddDialog = false },
            onSave = { english, phonetic, vietnamese, example, level ->
                viewModel.addWord(english, phonetic, vietnamese, example, level)
                showAddDialog = false
                Toast.makeText(context, "Đã thêm từ thành công", Toast.LENGTH_SHORT).show()
            }
        )
    }

    editingWord?.let { word ->
        WordFormDialog(
            title = "Cập nhật từ vựng",
            initialWord = word,
            onDismiss = { editingWord = null },
            onSave = { english, phonetic, vietnamese, example, level ->
                viewModel.updateWord(
                    word.copy(
                        english = english,
                        phonetic = phonetic,
                        vietnamese = vietnamese,
                        example = example,
                        level = level
                    )
                )
                editingWord = null
                Toast.makeText(context, "Đã cập nhật từ", Toast.LENGTH_SHORT).show()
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
            title = { Text("Giới thiệu", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ứng dụng Học từ vựng tiếng Anh (VocabMaster)", fontWeight = FontWeight.SemiBold)
                    Text("Mini Project môn Lập trình ứng dụng di động")
                    Text("Kiến trúc: 4 Database độc lập (User, Vocab, Quiz, Challenge)")
                    Text("Ngôn ngữ: Kotlin + Jetpack Compose + Material 3")
                    Text("Cơ sở dữ liệu: Room Database (SQLite)")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Đóng")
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
