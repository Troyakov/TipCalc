package com.example.tipcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tipcalc.ui.theme.TipCalcTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TipCalcTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    DemoScreen(
                        snackbarHostState = snackbarHostState,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

fun calculateTip(orderAmount: Double, tipPercent: Int): Double {
    return orderAmount * tipPercent / 100.0
}

fun calculateDiscountPercent(dishCount: Int): Int {
    return when {
        dishCount <= 0 -> 0
        dishCount in 1..2 -> 3
        dishCount in 3..5 -> 5
        dishCount in 6..10 -> 7
        else -> 10
    }
}

fun calculateDiscountAmount(orderAmount: Double, dishCount: Int): Double {
    val percent = calculateDiscountPercent(dishCount)
    return orderAmount * percent / 100.0
}

fun calculateTotal(orderAmount: Double, dishCount: Int, tipPercent: Int): Double {
    val tip = calculateTip(orderAmount, tipPercent)
    val discount = calculateDiscountAmount(orderAmount, dishCount)
    return orderAmount + tip - discount
}

@Composable
fun DemoScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    var orderAmount by remember { mutableStateOf("") }
    var dishCount by remember { mutableStateOf("") }
    var tipPercent by remember { mutableStateOf(0f) }
    var resultText by remember { mutableStateOf("0.00") }
    var showTotal by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val amountValue = orderAmount.toDoubleOrNull() ?: 0.0
    val dishValue = dishCount.toIntOrNull() ?: 0
    val tipValue = tipPercent.roundToInt()
    val selectedDiscount = calculateDiscountPercent(dishValue)

    LaunchedEffect(orderAmount, dishCount, tipPercent, showTotal) {
        resultText = if (showTotal) {
            "Итого: %.2f".format(calculateTotal(amountValue, dishValue, tipValue))
        } else {
            "Скидка: %.2f".format(calculateDiscountAmount(amountValue, dishValue))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сумма заказа:", modifier = Modifier.padding(end = 8.dp))
            OutlinedTextField(
                value = orderAmount,
                onValueChange = {
                    orderAmount = it
                    showTotal = false
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Количество блюд:", modifier = Modifier.padding(end = 8.dp))
            OutlinedTextField(
                value = dishCount,
                onValueChange = {
                    dishCount = it
                    showTotal = false
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Чаевые: $tipValue%")
        Slider(
            value = tipPercent,
            onValueChange = { newValue ->
                val snapped = (newValue / 5f).roundToInt() * 5
                tipPercent = snapped.toFloat()
                showTotal = false

                val tipAmount = calculateTip(amountValue, snapped)
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar("Чаевые: %.2f".format(tipAmount))
                }
            },
            valueRange = 0f..25f,
            steps = 4
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0")
            Text("25")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Скидка:")
        val discounts = listOf(3, 5, 7, 10)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            discounts.forEach { percent ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RadioButton(
                        selected = selectedDiscount == percent,
                        onClick = null
                    )
                    Text("$percent%")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = resultText,
            onValueChange = {},
            readOnly = true,
            label = { Text(if (showTotal) "Итого" else "Скидка") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showTotal = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Итого")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DemoScreenPreview() {
    TipCalcTheme {
        val hostState = remember { SnackbarHostState() }
        DemoScreen(snackbarHostState = hostState)
    }
}