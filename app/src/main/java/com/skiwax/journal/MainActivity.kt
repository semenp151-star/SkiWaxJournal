
package com.skiwax.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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

private val Graphite = Color(0xFF111419)
private val CardGray = Color(0xFF1D232B)
private val CardLight = Color(0xFF272F39)
private val Orange = Color(0xFFFF7417)
private val Muted = Color(0xFF9BA5B2)
private val White = Color(0xFFF5F7FA)
private val Green = Color(0xFF63C995)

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
                    number = "02",
                    description = "Отдельное тестирование пары лыж без порошка. Здесь будут паспорт лыж, параметры скользящей поверхности и результаты измерений.",
                    onBack = { page = "home" }
                )

                "combined" -> TestTypeScreen(
                    title = "ЛЫЖИ + ПОРОШОК",
                    number = "03",
                    description = "Испытание конкретной пары лыж с нанесённым порошком. Результаты будут связаны с выбранной парой и порошком.",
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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "SKIWAX",
                    color = White,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Text(
                    "JOURNAL",
                    color = Orange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardLight)
                    .border(1.dp, Color(0xFF39424D), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("S", color = Orange, fontSize = 25.sp, fontWeight = FontWeight.Black)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF303943),
                            Color(0xFF1D232B),
                            Color(0xFF20252C)
                        )
                    )
                )
                .border(
                    1.dp,
                    Color(0xFF414B57),
                    RoundedCornerShape(24.dp)
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x33FF7417))
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text(
                        "ТЕСТОВАЯ ПЛАТФОРМА",
                        color = Orange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Text(
                "Точность в каждом\nиспытании.",
                color = White,
                fontSize = 27.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "Тестируй. Сравнивай. Находи лучшие результаты.",
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Green)
                )
                Text(
                    "ЛОКАЛЬНАЯ БАЗА · РАБОТА БЕЗ ИНТЕРНЕТА",
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "ИСПЫТАНИЯ",
                color = Orange,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                "Выбери направление",
                color = White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }

        TestCard(
            number = "01",
            symbol = "P",
            title = "ПОРОШОК",
            subtitle = "Измерения на специальном приборе",
            description = "Отдельная оценка порошка",
            onClick = onPowder
        )

        TestCard(
            number = "02",
            symbol = "S",
            title = "ЛЫЖИ",
            subtitle = "Тестирование отдельной пары",
            description = "Паспорт лыж и результаты откатки",
            onClick = onSkis
        )

        TestCard(
            number = "03",
            symbol = "S+P",
            title = "ЛЫЖИ + ПОРОШОК",
            subtitle = "Совместное тестирование",
            description = "Результат конкретной пары с порошком",
            onClick = onCombined
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardGray)
                .padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                "SKIWAX JOURNAL",
                color = White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                "Все испытания в одной системе. Точные данные вместо догадок.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        Text(
            "VERSION 0.2  ·  SKIWAX JOURNAL",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            color = Color(0xFF68727E),
            fontSize = 9.sp,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun TestCard(
    number: String,
    symbol: String,
    title: String,
    subtitle: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color(0xFF343D48),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardGray),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(42.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    number,
                    color = Orange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color(0x33FF7417)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        symbol,
                        color = Orange,
                        fontSize = if (symbol.length > 2) 12.sp else 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    title,
                    color = White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    subtitle,
                    color = Muted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
                Text(
                    description,
                    color = Color(0xFF7F8B98),
                    fontSize = 10.sp
                )
            }

            Text(
                "›",
                color = Orange,
                fontSize = 31.sp,
                fontWeight = FontWeight.Light
            )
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 5.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = White
                )
            }

            Column {
                Text(
                    "НОВОЕ ИСПЫТАНИЕ",
                    color = Orange,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "Порошок",
                    color = White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        SectionTitle("01  ·  ПОРОШОК")

        InputField("Название порошка *", powder, { powder = it })
        InputField("Город *", city, { city = it })
        InputField("Трасса", track, { track = it })

        SectionTitle("02  ·  ИЗМЕРИТЕЛЬНЫЙ ПРИБОР")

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

        SectionTitle("03  ·  УСЛОВИЯ ТЕСТИРОВАНИЯ")

        InputField("Температура воздуха, °C", airTemp, { airTemp = it }, numeric = true)
        InputField("Температура снега, °C", snowTemp, { snowTemp = it }, numeric = true)
        InputField("Влажность, %", humidity, { humidity = it }, numeric = true)
        InputField("Тип снега", snowType, { snowType = it })
        InputField("Структура снега", snowStructure, { snowStructure = it })

        SectionTitle("04  ·  ПОКАЗАНИЯ ПРИБОРА")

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
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Orange),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("+ ДОБАВИТЬ ПРОХОД")
        }

        SectionTitle("05  ·  КОММЕНТАРИЙ")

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

                    values.isEmpty() ->
                        error = "Добавь хотя бы один проход."

                    values.any { it == null } ->
                        error = "Проверь показания: каждый проход должен содержать число."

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
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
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
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 12.dp)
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
        colors = fieldColors(),
        shape = RoundedCornerShape(13.dp)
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
        contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Orange,
    unfocusedBorderColor = Color(0xFF414B57),
    focusedTextColor = White,
    unfocusedTextColor = White,
    cursorColor = Orange,
    focusedLabelColor = Orange,
    unfocusedLabelColor = Muted,
    focusedContainerColor = CardGray,
    unfocusedContainerColor = CardGray
)

@Composable
fun TestTypeScreen(
    title: String,
    number: String,
    description: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Graphite)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = White
                )
            }

            Column {
                Text(
                    "НАПРАВЛЕНИЕ $number",
                    color = Orange,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    title,
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CardGray)
                .border(1.dp, Color(0xFF343D48), RoundedCornerShape(22.dp))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                number,
                color = Orange,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                description,
                color = White,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }

        Text(
            "РАЗДЕЛ БУДЕТ РАСШИРЕН",
            color = Muted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
