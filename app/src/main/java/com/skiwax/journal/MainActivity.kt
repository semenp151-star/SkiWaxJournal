
package com.skiwax.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skiwax.journal.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Graphite = Color(0xFF17191D)
private val CardGray = Color(0xFF252930)
private val Orange = Color(0xFFFF7417)
private val Muted = Color(0xFFAEB4BE)
private val White = Color(0xFFF7F8FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.get(applicationContext)

        setContent {
            SkiWaxApp(database)
        }
    }
}

@Composable
fun SkiWaxApp(database: AppDatabase) {
    var page by remember { mutableStateOf("home") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Orange,
            background = Graphite,
            surface = CardGray,
            onPrimary = Graphite,
            onBackground = White,
            onSurface = White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Graphite
        ) {
            when (page) {
                "powder" -> PowderTestScreen(
                    database = database,
                    onBack = { page = "home" },
                    onSaved = { page = "home" }
                )

                "skis" -> TestTypeScreen(
                    title = "ИСПЫТАНИЕ ЛЫЖ",
                    description = "Здесь будет отдельная откатка пары лыж, паспорт лыж и структура скользящей поверхности.",
                    onBack = { page = "home" }
                )

                "combined" -> TestTypeScreen(
                    title = "ЛЫЖИ + ПОРОШОК",
                    description = "Здесь будет испытание конкретной пары лыж с конкретным порошком.",
                    onBack = { page = "home" }
                )

                else -> HomeScreen(
                    onPowder = { page = "powder" },
                    onSkis = { page = "skis" },
                    onCombined = { page = "combined" }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onPowder: () -> Unit,
    onSkis: () -> Unit,
    onCombined: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Graphite)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(12.dp))

        Text(
            "SKIWAX",
            color = White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp
        )

        Text(
            "JOURNAL",
            color = Orange,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 5.sp
        )

        Text(
            "Журнал тестирования лыжных порошков",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "ВЫБЕРИ ТИП ИСПЫТАНИЯ",
            color = Orange,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )

        TestCard("01", "ПОРОШОК", "Испытание на измерительном приборе", onPowder)
        TestCard("02", "ЛЫЖИ", "Отдельная откатка пары лыж", onSkis)
        TestCard("03", "ЛЫЖИ + ПОРОШОК", "Испытание лыж с нанесённым порошком", onCombined)

        Spacer(Modifier.weight(1f))

        Text(
            "Локальное хранение · Работа без интернета",
            color = Muted,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun TestCard(
    number: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardGray)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                number,
                color = Orange,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(Modifier.width(18.dp))

            Column(Modifier.weight(1f)) {
                Text(title, color = White, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }

            Text("›", color = Orange, fontSize = 30.sp)
        }
    }
}

@Composable
fun PowderTestScreen(
    database: AppDatabase,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var powder by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var track by remember { mutableStateOf("") }

    var deviceName by remember { mutableStateOf("") }
    var deviceModel by remember { mutableStateOf("") }
    var metric by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var higherIsBetter by remember { mutableStateOf(true) }

    var airTemp by remember { mutableStateOf("") }
    var snowTemp by remember { mutableStateOf("") }
    var humidity by remember { mutableStateOf("") }
    var snowType by remember { mutableStateOf("") }
    var snowStructure by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }

    val passes = remember { mutableStateListOf("") }

    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Graphite)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = White
                )
            }

            Text(
                "ИСПЫТАНИЕ ПОРОШКА",
                color = White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        SectionTitle("1. ПОРОШОК")

        InputField("Название порошка *", powder, { powder = it })
        InputField("Город *", city, { city = it })
        InputField("Трасса", track, { track = it })

        SectionTitle("2. ИЗМЕРИТЕЛЬНЫЙ ПРИБОР")

        InputField("Название прибора *", deviceName, { deviceName = it })
        InputField("Модель прибора", deviceModel, { deviceModel = it })
        InputField("Что измеряет прибор *", metric, { metric = it })
        InputField("Единица измерения *", unit, { unit = it })

        Text("Направление оценки", color = Muted, fontSize = 12.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DirectionButton(
                text = "Больше — лучше",
                selected = higherIsBetter,
                modifier = Modifier.weight(1f)
            ) { higherIsBetter = true }

            DirectionButton(
                text = "Меньше — лучше",
                selected = !higherIsBetter,
                modifier = Modifier.weight(1f)
            ) { higherIsBetter = false }
        }

        SectionTitle("3. УСЛОВИЯ ТЕСТИРОВАНИЯ")

        InputField(
            "Температура воздуха, °C",
            airTemp,
            { airTemp = it },
            numeric = true
        )

        InputField(
            "Температура снега, °C",
            snowTemp,
            { snowTemp = it },
            numeric = true
        )

        InputField(
            "Влажность, %",
            humidity,
            { humidity = it },
            numeric = true
        )

        InputField("Тип снега", snowType, { snowType = it })
        InputField("Структура снега", snowStructure, { snowStructure = it })

        SectionTitle("4. ПОКАЗАНИЯ ПРИБОРА")

        Text(
            "Каждый проход записывается отдельно.",
            color = Muted,
            fontSize = 12.sp
        )

        passes.forEachIndexed { index, value ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${index + 1}.",
                    color = Orange,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = value,
                    onValueChange = { passes[index] = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Показание ($unit)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    colors = fieldColors()
                )

                if (passes.size > 1) {
                    TextButton(onClick = { passes.removeAt(index) }) {
                        Text("×", color = Orange, fontSize = 22.sp)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { passes.add("") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Orange)
        ) {
            Text("+ ДОБАВИТЬ ПРОХОД")
        }

        SectionTitle("5. КОММЕНТАРИЙ")

        InputField(
            "Примечания",
            comment,
            { comment = it },
            singleLine = false
        )

        if (error.isNotBlank()) {
            Text(error, color = Color(0xFFFF8A80), fontSize = 13.sp)
        }

        Button(
            onClick = {
                val values = passes.map {
                    it.trim().replace(',', '.').toDoubleOrNull()
                }

                when {
                    powder.isBlank() || city.isBlank() ->
                        error = "Укажи название порошка и город."

                    deviceName.isBlank() || metric.isBlank() || unit.isBlank() ->
                        error = "Заполни данные измерительного прибора."

                    values.any { it == null } ->
                        error = "Проверь показания: каждый проход должен содержать число."

                    values.isEmpty() ->
                        error = "Добавь хотя бы один проход."

                    else -> {
                        error = ""
                        saving = true

                        scope.launch {
                            try {
                                val existingPowder =
                                    database.powderDao().findByName(powder.trim())

                                val powderId = existingPowder?.id
                                    ?: database.powderDao().insert(
                                        Powder(name = powder.trim())
                                    )

                                val existingDevice =
                                    database.deviceDao().findByName(deviceName.trim())

                                val deviceId = existingDevice?.id
                                    ?: database.deviceDao().insert(
                                        DeviceProfile(
                                            name = deviceName.trim(),
                                            model = deviceModel.trim(),
                                            measuredMetric = metric.trim(),
                                            unit = unit.trim(),
                                            higherIsBetter = higherIsBetter
                                        )
                                    )

                                val date = SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm",
                                    Locale.getDefault()
                                ).format(Date())

                                val testId = database.powderTestDao().insert(
                                    PowderTest(
                                        powderId = powderId,
                                        powderName = powder.trim(),
                                        deviceId = deviceId,
                                        date = date,
                                        city = city.trim(),
                                        track = track.trim(),
                                        airTemp = airTemp.trim(),
                                        snowTemp = snowTemp.trim(),
                                        humidity = humidity.trim(),
                                        snowType = snowType.trim(),
                                        snowStructure = snowStructure.trim(),
                                        comment = comment.trim()
                                    )
                                )

                                database.measurementPassDao().insertAll(
                                    values.mapIndexed { index, number ->
                                        MeasurementPass(
                                            testType = "POWDER",
                                            testId = testId,
                                            passNumber = index + 1,
                                            value = number!!,
                                            measuredAt = date
                                        )
                                    }
                                )

                                onSaved()
                            } catch (e: Exception) {
                                error = "Не удалось сохранить: ${e.localizedMessage ?: "ошибка базы данных"}"
                            } finally {
                                saving = false
                            }
                        }
                    }
                }
            },
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange,
                contentColor = Graphite
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (saving) "СОХРАНЕНИЕ..." else "СОХРАНИТЬ ИСПЫТАНИЕ",
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        color = Orange,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.7.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    numeric: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
        ),
        colors = fieldColors()
    )
}

@Composable
fun DirectionButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Orange else CardGray,
            contentColor = if (selected) Graphite else White
        ),
        contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp)
    ) {
        Text(text, fontSize = 11.sp)
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Orange,
    unfocusedBorderColor = Color(0xFF414751),
    focusedTextColor = White,
    unfocusedTextColor = White,
    cursorColor = Orange,
    focusedLabelColor = Orange,
    unfocusedLabelColor = Muted
)

@Composable
fun TestTypeScreen(
    title: String,
    description: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Graphite)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = White
                )
            }
            Text(title, color = White, fontWeight = FontWeight.Bold)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CardGray),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                description,
                color = White,
                modifier = Modifier.padding(20.dp)
            )
        }
    }
}

