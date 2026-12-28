package com.skiwax.journal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.skiwax.journal.data.AppDatabase
import com.skiwax.journal.data.TestEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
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
        val dao = AppDatabase.get(applicationContext).testDao()
        val factory = TestViewModelFactory(dao)
        setContent {
            val vm: TestViewModel = viewModel(factory = factory)
            SkiWaxApp(vm)
        }
    }
}

class TestViewModel(private val dao: com.skiwax.journal.data.TestDao) : ViewModel() {
    val tests = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val count = dao.observeCount().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun add(entry: TestEntry) = viewModelScope.launch { dao.insert(entry) }
    fun delete(entry: TestEntry) = viewModelScope.launch { dao.delete(entry) }
}

class TestViewModelFactory(private val dao: com.skiwax.journal.data.TestDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TestViewModel::class.java)) return TestViewModel(dao) as T
        throw IllegalArgumentException("Unknown ViewModel")
    }
}

@Composable
fun SkiWaxApp(vm: TestViewModel) {
    var page by remember { mutableStateOf("home") }
    val tests by vm.tests.collectAsState()
    val count by vm.count.collectAsState()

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
        Surface(Modifier.fillMaxSize(), color = Graphite) {
            when (page) {
                "add" -> AddTestScreen(
                    onBack = { page = "tests" },
                    onSave = { vm.add(it); page = "tests" }
                )
                "tests" -> TestsScreen(
                    tests = tests,
                    onBack = { page = "home" },
                    onAdd = { page = "add" },
                    onDelete = vm::delete
                )
                else -> HomeScreen(
                    count = count,
                    latest = tests.firstOrNull(),
                    onTests = { page = "tests" },
                    onAdd = { page = "add" }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(count: Int, latest: TestEntry?, onTests: () -> Unit, onAdd: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Graphite).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SKIWAX", color = White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("JOURNAL", color = Orange, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            }
            Text("● OFFLINE", color = Color(0xFF73D69A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Text("Твой журнал тестирования", color = Muted, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("ТЕСТОВ", count.toString(), Modifier.weight(1f))
            MetricCard("ПОСЛЕДНЯЯ ТЕМП.", latest?.airTemp?.let { "$it°" } ?: "—", Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = CardGray), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ПОСЛЕДНИЙ ТЕСТ", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(latest?.powder ?: "Пока нет тестов", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(
                    latest?.let { "${it.city} · ${it.snowType} · скольжение ${it.glideScore}/10" }
                        ?: "Добавь первый тест, чтобы начать собирать свою базу.",
                    color = Muted,
                    fontSize = 13.sp
                )
            }
        }
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("НОВЫЙ ТЕСТ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
        OutlinedButton(
            onClick = onTests,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = White)
        ) {
            Icon(Icons.Default.List, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("МОЙ ДНЕВНИК")
        }
        Spacer(Modifier.weight(1f))
        Text("Локальное хранение · Данные остаются на устройстве", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = CardGray), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(value, color = White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun TestsScreen(
    tests: List<TestEntry>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onDelete: (TestEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = tests.filter {
        listOf(it.powder, it.city, it.track, it.snowType).any { value ->
            value.contains(query, ignoreCase = true)
        }
    }
    Column(Modifier.fillMaxSize().background(Graphite).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = White) }
            Text("Мой дневник", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Orange) }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск: порошок, город, снег…", color = Muted) },
            singleLine = true,
            colors = fieldColors()
        )
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (tests.isEmpty()) "Записей пока нет.\nДобавь свой первый тест." else "Ничего не найдено.", color = Muted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { test ->
                    Card(colors = CardDefaults.cardColors(containerColor = CardGray), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(test.powder, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onDelete(test) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Muted)
                                }
                            }
                            Text("${test.city} · ${test.track}", color = Muted, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Воздух ${test.airTemp}°", color = Orange, fontWeight = FontWeight.Bold)
                                Text("Снег ${test.snowTemp}°", color = White)
                                Text("${test.glideScore}/10", color = White, fontWeight = FontWeight.Bold)
                            }
                            Text("${test.snowType} · ${test.skiStyle} · ${test.date}", color = Muted, fontSize = 11.sp)
                            if (test.comment.isNotBlank()) Text(test.comment, color = White, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddTestScreen(onBack: () -> Unit, onSave: (TestEntry) -> Unit) {
    var powder by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var track by remember { mutableStateOf("") }
    var air by remember { mutableStateOf("-5") }
    var snow by remember { mutableStateOf("-7") }
    var humidity by remember { mutableStateOf("") }
    var snowType by remember { mutableStateOf("Свежий") }
    var style by remember { mutableStateOf("Конёк") }
    var score by remember { mutableFloatStateOf(7f) }
    var comment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Graphite).padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = White) }
            Text("Новый тест", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item { FormField("Порошок *", powder, { powder = it }, "Например, Swix FC") }
            item { FormField("Город *", city, { city = it }, "Где тестировал") }
            item { FormField("Трасса", track, { track = it }, "Название трассы") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FormField("Воздух, °C", air, { air = it }, "-5", Modifier.weight(1f), true)
                    FormField("Снег, °C", snow, { snow = it }, "-7", Modifier.weight(1f), true)
                }
            }
            item { FormField("Влажность, %", humidity, { humidity = it }, "Если измерялась", keyboardNumber = true) }
            item {
                Text("Тип снега", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(5.dp))
                ChoiceChips(listOf("Свежий", "Старый", "Крупный", "Искусственный", "Влажный", "Лёд"), snowType) { snowType = it }
            }
            item {
                Text("Стиль лыж", color = Muted, fontSize = 12.sp)
                ChoiceChips(listOf("Конёк", "Классика"), style) { style = it }
            }
            item {
                Text("Оценка скольжения: ${score.toInt()}/10", color = White, fontWeight = FontWeight.Bold)
                Slider(value = score, onValueChange = { score = it }, valueRange = 1f..10f, steps = 8, colors = SliderDefaults.colors(thumbColor = Orange, activeTrackColor = Orange))
            }
            item { FormField("Комментарий", comment, { comment = it }, "Что заметил во время теста") }
            if (error) item { Text("Заполни название порошка и город.", color = Color(0xFFFF8A80)) }
        }
        Button(
            onClick = {
                if (powder.isBlank() || city.isBlank()) error = true
                else {
                    val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                    onSave(TestEntry(
                        date = date, powder = powder.trim(), city = city.trim(), track = track.trim(),
                        airTemp = air.trim(), snowTemp = snow.trim(), humidity = humidity.trim(),
                        snowType = snowType, skiStyle = style, glideScore = score.toInt(), comment = comment.trim()
                    ))
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) { Text("СОХРАНИТЬ ТЕСТ", color = Graphite, fontWeight = FontWeight.Black) }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    keyboardNumber: Boolean = false
) {
    Column(modifier) {
        Text(label, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value, onValueChange = onValue,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(hint, color = Muted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = if (keyboardNumber) KeyboardType.Decimal else KeyboardType.Text),
            colors = fieldColors()
        )
    }
}

@Composable
fun ChoiceChips(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.chunked(3).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowItems.forEach { option ->
                    val active = option == selected
                    Surface(
                        modifier = Modifier.weight(1f).clickable { onSelect(option) },
                        color = if (active) Orange else CardGray,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            option, modifier = Modifier.padding(vertical = 11.dp, horizontal = 5.dp),
                            color = if (active) Graphite else White,
                            fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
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
