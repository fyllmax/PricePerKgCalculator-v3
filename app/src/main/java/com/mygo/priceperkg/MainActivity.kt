package com.mygo.priceperkg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mygo.priceperkg.ui.theme.PricePerKgTheme
import java.math.BigDecimal
import java.math.RoundingMode

private val EurToBgn = BigDecimal("1.95583")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PricePerKgTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var priceText by rememberSaveable { mutableStateOf("") }
    var gramsText by rememberSaveable { mutableStateOf("") }
    var bgnText by rememberSaveable { mutableStateOf("") }
    var eurText by rememberSaveable { mutableStateOf("") }

    val price = parseDecimal(priceText)
    val grams = parseDecimal(gramsText)

    val eurPerKg =
        if (price != null && grams != null && grams > BigDecimal.ZERO) {
            price.multiply(BigDecimal(1000))
                .divide(grams, 8, RoundingMode.HALF_UP)
        } else null

    val bgnPerKg = eurPerKg?.multiply(EurToBgn)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF7F7F9)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val compact = maxHeight < 700.dp
            val sidePadding = if (compact) 12.dp else 16.dp
            val verticalPadding = if (compact) 8.dp else 12.dp
            val gap = if (compact) 5.dp else 7.dp
            val fieldHeight = if (compact) 50.dp else 54.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sidePadding, vertical = verticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Text(
                    text = "ЦЕНА ЗА КИЛОГРАМ",
                    fontSize = if (compact) 17.sp else 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF202124)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = sanitizeDecimalInput(it) },
                        modifier = Modifier.weight(1f).heightIn(min = fieldHeight),
                        label = { Text("Цена", fontSize = 11.sp) },
                        suffix = { Text("€", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(13.dp)
                    )

                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = { gramsText = sanitizeDecimalInput(it) },
                        modifier = Modifier.weight(1f).heightIn(min = fieldHeight),
                        label = { Text("Грамаж", fontSize = 11.sp) },
                        suffix = { Text("g", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(13.dp)
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = if (compact) 7.dp else 9.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ЦЕНА ЗА 1 КГ",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF74777C)
                        )

                        Text(
                            text = eurPerKg?.let { "${formatMoney(it)} €/кг" } ?: "— €/кг",
                            fontSize = if (compact) 25.sp else 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111315),
                            textAlign = TextAlign.Center
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = Color(0xFFE9EAEC)
                        )

                        Text(
                            text = bgnPerKg?.let { "${formatMoney(it)} лв./кг" } ?: "— лв./кг",
                            fontSize = if (compact) 18.sp else 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A4D51),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = {
                        priceText = ""
                        gramsText = ""
                    },
                    enabled = priceText.isNotEmpty() || gramsText.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2B2D31),
                        contentColor = Color.White
                    )
                ) {
                    Text("Изчисти", fontSize = 13.sp)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = if (compact) 7.dp else 9.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp)
                    ) {
                        Text(
                            text = "ПРЕВАЛУТИРАНЕ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF202124)
                        )

                        OutlinedTextField(
                            value = bgnText,
                            onValueChange = { newValue ->
                                val cleaned = sanitizeDecimalInput(newValue)
                                bgnText = cleaned
                                eurText = if (cleaned.isBlank()) {
                                    ""
                                } else {
                                    parseDecimal(cleaned)
                                        ?.divide(EurToBgn, 8, RoundingMode.HALF_UP)
                                        ?.let(::formatMoney)
                                        ?: ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = fieldHeight),
                            label = { Text("Лева", fontSize = 11.sp) },
                            suffix = { Text("лв.", fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(13.dp)
                        )

                        Text(
                            text = "⇅",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6F7378)
                        )

                        OutlinedTextField(
                            value = eurText,
                            onValueChange = { newValue ->
                                val cleaned = sanitizeDecimalInput(newValue)
                                eurText = cleaned
                                bgnText = if (cleaned.isBlank()) {
                                    ""
                                } else {
                                    parseDecimal(cleaned)
                                        ?.multiply(EurToBgn)
                                        ?.let(::formatMoney)
                                        ?: ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = fieldHeight),
                            label = { Text("Евро", fontSize = 11.sp) },
                            suffix = { Text("€", fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(13.dp)
                        )

                        Text(
                            text = "1 € = 1,95583 лв.",
                            fontSize = 10.sp,
                            color = Color(0xFF8A8D91)
                        )
                    }
                }
            }
        }
    }
}

private fun parseDecimal(value: String): BigDecimal? {
    return value.trim().replace(',', '.').toBigDecimalOrNull()
}

private fun sanitizeDecimalInput(value: String): String {
    val normalized = value.replace(',', '.')
    val filtered = buildString {
        var separatorUsed = false
        normalized.forEach { char ->
            when {
                char.isDigit() -> append(char)
                char == '.' && !separatorUsed -> {
                    append(char)
                    separatorUsed = true
                }
            }
        }
    }
    return filtered.replace('.', ',')
}

private fun formatMoney(value: BigDecimal): String {
    return value.setScale(2, RoundingMode.HALF_UP)
        .toPlainString()
        .replace('.', ',')
}
