package com.vocabmaster.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauDo
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.ui.main.MainActivity

/**
 * Man hinh dang nhap / dang ky (launcher cua ung dung).
 * Tai khoan luu offline trong Room, mat khau duoc bam PBKDF2.
 */
class AuthActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = AppContainer.userRepository(this)

        // Da dang nhap truoc do -> vao thang man hinh chinh
        if (repository.isLoggedIn()) {
            moManHinhChinh()
            return
        }

        // Tao factory dung chung mot lan cho ca Activity, khong tao lai moi lan recompose
        val factory = ViewModelFactory { AuthViewModel(repository) }

        setContent {
            val viewModel: AuthViewModel = viewModel(factory = factory)
            VocabTheme {
                ManHinhDangNhap(
                    viewModel = viewModel,
                    onDangNhapThanhCong = { moManHinhChinh() }
                )
            }
        }
    }

    private fun moManHinhChinh() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

// =====================================================================
// Giao dien dang nhap / dang ky
// =====================================================================
@Composable
fun ManHinhDangNhap(
    viewModel: AuthViewModel,
    onDangNhapThanhCong: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.loggedIn) {
        if (uiState.loggedIn) onDangNhapThanhCong()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MauNen, Color(0xFF101735))))
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        brush = Brush.linearGradient(listOf(MauChinh, Color(0xFF4F46E5))),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "V",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "VocabMaster",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
            Text(
                text = "Học từ vựng tiếng Anh mỗi ngày",
                color = MauChuPhu,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(26.dp))

            Card(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MauVien),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    // Hai tab: Dang nhap / Dang ky
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MauThePhu, RoundedCornerShape(12.dp))
                            .padding(3.dp)
                    ) {
                        ChonCheDo(
                            text = "Đăng nhập",
                            dangChon = uiState.mode == AuthMode.LOGIN,
                            onClick = {
                                if (uiState.mode != AuthMode.LOGIN) viewModel.switchMode()
                            }
                        )
                        ChonCheDo(
                            text = "Đăng ký",
                            dangChon = uiState.mode == AuthMode.REGISTER,
                            onClick = {
                                if (uiState.mode != AuthMode.REGISTER) viewModel.switchMode()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = uiState.username,
                        onValueChange = viewModel::onUsernameChange,
                        label = { Text("Tên đăng nhập") },
                        placeholder = { Text("vd: kiet_01", fontSize = 13.sp) },
                        singleLine = true,
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.mode == AuthMode.REGISTER) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.displayName,
                            onValueChange = viewModel::onDisplayNameChange,
                            label = { Text("Tên hiển thị") },
                            placeholder = { Text("vd: Kiet", fontSize = 13.sp) },
                            singleLine = true,
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = { Text("Mật khẩu") },
                        singleLine = true,
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (uiState.mode == AuthMode.REGISTER) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { viewModel.submit() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.mode == AuthMode.REGISTER) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.confirmPassword,
                            onValueChange = viewModel::onConfirmPasswordChange,
                            label = { Text("Nhập lại mật khẩu") },
                            singleLine = true,
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { viewModel.submit() }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    uiState.error?.let { thongBao ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = thongBao,
                            color = MauDo,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = viewModel::submit,
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (uiState.mode == AuthMode.LOGIN) {
                                    "Đăng nhập"
                                } else {
                                    "Tạo tài khoản"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Tài khoản được lưu trên thiết bị bằng Room Database, " +
                            "không cần kết nối mạng.",
                        color = MauChuPhu,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.ChonCheDo(
    text: String,
    dangChon: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (dangChon) MauChinh else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (dangChon) Color.White else MauChuPhu,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}
