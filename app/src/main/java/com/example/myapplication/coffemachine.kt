package com.example.myapplication

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// 1. 咖啡机状态数据类
data class MachineUiState(
    val water: Int = 400,
    val milk: Int = 540,
    val beans: Int = 120,
    val cups: Int = 9,
    val money: Int = 550,
    // 将原本的 String? 改为带参数的 Resource Message 接口，或者直接用 Int?
    val snackbarMessageResId: Int? = null,
    val snackbarArg: Int? = null // 用于传递像现金数量这样的动态数字
)

// 2. ViewModel 管理逻辑
class CoffeeMachineViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MachineUiState())
    val uiState: StateFlow<MachineUiState> = _uiState.asStateFlow()

    // 购买咖啡逻辑
    fun buyCoffee(reqWater: Int, reqMilk: Int, reqBeans: Int, price: Int) {
        val current = _uiState.value
        when {
            current.water < reqWater -> showMessage(R.string.msg_err_not_enough_water)
            current.milk < reqMilk -> showMessage(R.string.msg_err_not_enough_milk)
            current.beans < reqBeans -> showMessage(R.string.msg_err_not_enough_beans)
            current.cups < 1 -> showMessage(R.string.msg_err_not_enough_cups)
            else -> {
                _uiState.update {
                    it.copy(
                        water = it.water - reqWater,
                        milk = it.milk - reqMilk,
                        beans = it.beans - reqBeans,
                        cups = it.cups - 1,
                        money = it.money + price,
                        snackbarMessageResId = R.string.msg_coffee_success,
                        snackbarArg = null
                    )
                }
            }
        }
    }

    // 补充原料逻辑
    fun fillSupplies(addWater: Int, addMilk: Int, addBeans: Int, addCups: Int) {
        _uiState.update {
            it.copy(
                water = it.water + addWater,
                milk = it.milk + addMilk,
                beans = it.beans + addBeans,
                cups = it.cups + addCups,
                snackbarMessageResId = R.string.msg_supplies_success,
                snackbarArg = null
            )
        }
    }

    // 取钱逻辑
    fun takeMoney() {
        val currentMoney = _uiState.value.money
        if (currentMoney == 0) {
            showMessage(R.string.msg_err_no_money)
            return
        }
        _uiState.update {
            it.copy(
                money = 0,
                snackbarMessageResId = R.string.msg_take_money_success,
                snackbarArg = currentMoney // 传入给字符串格式化使用的金额数字
            )
        }
    }

    // 清除消息状态
    fun clearMessage() {
        _uiState.update {
            it.copy(snackbarMessageResId = null, snackbarArg = null)
        }
    }

    // 辅助方法：发送不带参数的消息
    private fun showMessage(messageResId: Int) {
        _uiState.update {
            it.copy(
                snackbarMessageResId = messageResId,
                snackbarArg = null
            )
        }
    }
}