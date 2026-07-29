package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CoffeeMachineScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeeMachineScreen(viewModel: CoffeeMachineViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showFillDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // 1. 获取当前 Context 用于根据资源 ID 解析多语言文本
    val resources = LocalResources.current

    // 2. 监听资源 ID 变化并弹出 Snackbar
    LaunchedEffect(uiState.snackbarMessageResId) {
        uiState.snackbarMessageResId?.let { resId ->
            // 使用 resources.getString 代替 context.getString
            // 这样既符合 Lint 规范，又能完美支持多语言动态切换和可变参数
            val message = if (uiState.snackbarArg != null) {
                resources.getString(resId, uiState.snackbarArg)
            } else {
                resources.getString(resId)
            }

            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 仪表盘卡片：展示当前剩余资源
            ResourceDashboard(uiState)

            // 2. 纵向排列在卡片下方的补充原料与取钱功能按钮
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { showFillDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_fill))
                }

                Button(
                    onClick = { viewModel.takeMoney() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachMoney, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_take_money))
                }
            }

            // 3. 购买咖啡选项按钮
            Text(
                text = stringResource(R.string.select_coffee_title),
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CoffeeButton(stringResource(R.string.coffee_espresso), Modifier.weight(1f)) {
                    viewModel.buyCoffee(250, 0, 16, 4)
                }
                CoffeeButton(stringResource(R.string.coffee_latte), Modifier.weight(1f)) {
                    viewModel.buyCoffee(350, 75, 20, 7)
                }
                CoffeeButton(stringResource(R.string.coffee_cappuccino), Modifier.weight(1f)) {
                    viewModel.buyCoffee(200, 100, 12, 6)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }

    // 补充原料弹窗
    if (showFillDialog) {
        FillSuppliesDialog(
            onDismiss = { showFillDialog = false },
            onConfirm = { w, m, b, c ->
                viewModel.fillSupplies(w, m, b, c)
                showFillDialog = false
            }
        )
    }
}

// 资源面板展示卡片
@Composable
fun ResourceDashboard(state: MachineUiState) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.machine_status_title), style = MaterialTheme.typography.titleLarge)
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.status_water, state.water))
                Text(stringResource(R.string.status_milk, state.milk))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.status_beans, state.beans))
                Text(stringResource(R.string.status_cups, state.cups))
            }
            Text(
                text = stringResource(R.string.status_cash, state.money),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CoffeeButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Coffee, contentDescription = null)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// 补充原料的 Dialog（限制键盘只能输入数字）
@Composable
fun FillSuppliesDialog(onDismiss: () -> Unit, onConfirm: (Int, Int, Int, Int) -> Unit) {
    var water by remember { mutableStateOf("") }
    var milk by remember { mutableStateOf("") }
    var beans by remember { mutableStateOf("") }
    var cups by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_fill_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = water,
                    onValueChange = { water = it },
                    label = { Text(stringResource(R.string.label_water)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = milk,
                    onValueChange = { milk = it },
                    label = { Text(stringResource(R.string.label_milk)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = beans,
                    onValueChange = { beans = it },
                    label = { Text(stringResource(R.string.label_beans)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = cups,
                    onValueChange = { cups = it },
                    label = { Text(stringResource(R.string.label_cups)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(
                    water.toIntOrNull() ?: 0,
                    milk.toIntOrNull() ?: 0,
                    beans.toIntOrNull() ?: 0,
                    cups.toIntOrNull() ?: 0
                )
            }) {
                Text(stringResource(R.string.btn_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}