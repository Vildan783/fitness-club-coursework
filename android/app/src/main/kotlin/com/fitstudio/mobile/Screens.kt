package com.fitstudio.mobile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
private fun limeButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ClubText,
    unfocusedTextColor = ClubText,
    focusedBorderColor = Lime,
    unfocusedBorderColor = ClubMuted,
    cursorColor = Lime,
    focusedLabelColor = Lime,
    unfocusedLabelColor = ClubMuted
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClubBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { TextButton(onClick = onBack) { Text("Назад", color = Lime) } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ClubBg, titleContentColor = ClubText)
    )
}

@Composable
private fun InfoCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = ClubSurface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = ClubText, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = ClubMuted)
        }
    }
}

@Composable
fun HomeScreen(nav: NavHostController) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("КЛУБ", color = Lime, fontWeight = FontWeight.Bold)
        Text("FIT\nSTUDIO", color = ClubText, fontSize = 56.sp, fontWeight = FontWeight.Black, lineHeight = 58.sp)
        Spacer(Modifier.height(8.dp))
        Text("Клиенты, абонементы и расписание зала", color = ClubMuted)
        Spacer(Modifier.height(28.dp))
        Card(onClick = { nav.navigate("classes") }, colors = CardDefaults.cardColors(containerColor = ClubSurface)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Расписание", color = ClubText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Групповые занятия и запись", color = ClubMuted)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(onClick = { nav.navigate("clients") }, colors = CardDefaults.cardColors(containerColor = ClubSurface)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Клиенты", color = ClubText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Карточки и абонементы", color = ClubMuted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(nav: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<Client>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    fun load() {
        loading = true
        scope.launch {
            try {
                rows = withContext(Dispatchers.IO) { context.store().clients(query) }
            } catch (ex: Exception) {
                context.toast(ex.message ?: "Не удалось загрузить клиентов")
            } finally {
                loading = false
            }
        }
    }

    LifecycleResumeEffect(Unit) {
        load()
        onPauseOrDispose { }
    }

    Scaffold(containerColor = ClubBg, topBar = { ClubBar("Клиенты") { nav.popBackStack() } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("ФИО, телефон или почта") },
                singleLine = true,
                colors = fieldColors()
            )
            Spacer(Modifier.height(8.dp))
            limeButton("Найти", onClick = { load() })
            if (loading) CircularProgressIndicator(color = Lime, modifier = Modifier.padding(top = 16.dp))
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(rows, key = { it.clientId }) { client ->
                    InfoCard(client.fullName, "${client.phone} · с ${isoDate(client.registeredAt)}") {
                        nav.navigate("client/${client.clientId}")
                    }
                }
            }
            if (!loading && rows.isEmpty()) Text("Ничего не найдено", color = ClubMuted)
            limeButton("Новый клиент") { nav.navigate("client/edit/0") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(nav: NavHostController, clientId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var info by remember { mutableStateOf("") }
    var plans by remember { mutableStateOf<List<Plan>>(emptyList()) }
    var planIndex by remember { mutableIntStateOf(0) }
    var memberships by remember { mutableStateOf<List<Membership>>(emptyList()) }
    var start by remember { mutableStateOf(today()) }
    var picking by remember { mutableStateOf(false) }

    fun load() {
        scope.launch {
            try {
                val db = context.store()
                val client = withContext(Dispatchers.IO) { db.client(clientId) }
                plans = withContext(Dispatchers.IO) { db.plans() }
                memberships = withContext(Dispatchers.IO) { db.memberships(clientId) }
                info = listOf(
                    client.fullName,
                    client.phone,
                    client.email ?: "почта не указана",
                    "Дата рождения: ${isoDate(client.birthDate)}",
                    "В клубе с ${isoDate(client.registeredAt)}"
                ).joinToString("\n")
            } catch (ex: Exception) {
                context.toast(ex.message ?: "Не удалось открыть карточку")
            }
        }
    }

    LifecycleResumeEffect(clientId) {
        load()
        onPauseOrDispose { }
    }

    Scaffold(containerColor = ClubBg, topBar = { ClubBar("Карточка клиента") { nav.popBackStack() } }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(info, color = ClubText) }
            item { limeButton("Изменить данные") { nav.navigate("client/edit/$clientId") } }
            item { Text("Новый абонемент", color = Lime, fontWeight = FontWeight.Bold) }
            item {
                OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(plans.getOrNull(planIndex)?.toString() ?: "Нет тарифов", color = ClubText)
                }
            }
            item {
                OutlinedButton(onClick = { context.pickDate(start) { start = it } }, modifier = Modifier.fillMaxWidth()) {
                    Text("Дата начала: $start", color = ClubText)
                }
            }
            item {
                limeButton("Оформить абонемент") {
                    val plan = plans.getOrNull(planIndex)
                    if (plan == null) {
                        context.toast("Нет тарифов")
                    } else {
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) { context.store().issueMembership(clientId, plan.planId, start) }
                                context.toast("Абонемент оформлен")
                                load()
                            } catch (ex: Exception) {
                                context.toast(ex.message ?: "Не удалось оформить абонемент")
                            }
                        }
                    }
                }
            }
            item { Text("Абонементы", color = Lime, fontWeight = FontWeight.Bold) }
            items(memberships, key = { it.membershipId }) { pass ->
                val left = pass.visitsLeft?.toString() ?: "безлимит"
                InfoCard(
                    pass.planName,
                    "${pass.status} · ${isoDate(pass.startDate)} — ${isoDate(pass.endDate)} · осталось $left"
                ) {}
            }
        }
    }
    if (picking) {
        OptionDialog("Тариф", plans.map { it.toString() }, { picking = false }) { index ->
            planIndex = index
            picking = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientFormScreen(nav: NavHostController, clientId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var birth by remember { mutableStateOf("2000-01-01") }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(clientId) {
        if (clientId == 0) return@LaunchedEffect
        try {
            val client = withContext(Dispatchers.IO) { context.store().client(clientId) }
            name = client.fullName
            phone = client.phone
            email = client.email.orEmpty()
            birth = isoDate(client.birthDate)
        } catch (ex: Exception) {
            context.toast(ex.message ?: "Не удалось открыть клиента")
        }
    }

    Scaffold(
        containerColor = ClubBg,
        topBar = { ClubBar(if (clientId == 0) "Новый клиент" else "Клиент") { nav.popBackStack() } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("ФИО") }, singleLine = true, colors = fieldColors())
            OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Телефон") }, singleLine = true, colors = fieldColors())
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Почта") }, singleLine = true, colors = fieldColors())
            OutlinedButton(onClick = { context.pickDate(birth) { birth = it } }, modifier = Modifier.fillMaxWidth()) {
                Text("Дата рождения: $birth", color = ClubText)
            }
            limeButton("Сохранить", enabled = !saving) {
                if (name.trim().length < 3 || phone.trim().length < 6) {
                    context.toast("Укажите ФИО и телефон")
                } else {
                    saving = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                context.store().saveClient(clientId, name.trim(), phone.trim(), email.trim().ifBlank { null }, birth)
                            }
                            context.toast("Сохранено")
                            nav.popBackStack()
                        } catch (ex: Exception) {
                            saving = false
                            context.toast(ex.message ?: "Не удалось сохранить")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassesScreen(nav: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<GymClass>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }

    fun load() {
        loading = true
        scope.launch {
            try {
                rows = withContext(Dispatchers.IO) { context.store().classes(query) }
            } catch (ex: Exception) {
                context.toast(ex.message ?: "Не удалось загрузить расписание")
            } finally {
                loading = false
            }
        }
    }

    LifecycleResumeEffect(Unit) {
        load()
        onPauseOrDispose { }
    }

    Scaffold(containerColor = ClubBg, topBar = { ClubBar("Расписание") { nav.popBackStack() } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                query, { query = it }, Modifier.fillMaxWidth(),
                label = { Text("Название, тренер или зал") }, singleLine = true, colors = fieldColors()
            )
            Spacer(Modifier.height(8.dp))
            limeButton("Найти") { load() }
            if (loading) CircularProgressIndicator(color = Lime, modifier = Modifier.padding(top = 16.dp))
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(rows, key = { it.classId }) { item ->
                    val free = item.maxParticipants - item.taken
                    InfoCard(
                        item.title,
                        "${isoDateTime(item.startsAt)} · ${item.trainerName}\n${item.hallName} · свободно $free из ${item.maxParticipants}"
                    ) { nav.navigate("class/${item.classId}") }
                }
            }
            limeButton("Новое занятие") { nav.navigate("class/edit/0") }
        }
    }
}

@Composable
fun ClassDetailScreen(nav: NavHostController, classId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var info by remember { mutableStateOf("") }
    var clients by remember { mutableStateOf<List<Named>>(emptyList()) }
    var clientIndex by remember { mutableIntStateOf(0) }
    var rows by remember { mutableStateOf<List<Enrollment>>(emptyList()) }
    var picking by remember { mutableStateOf(false) }
    var cancelId by remember { mutableStateOf<Enrollment?>(null) }

    fun load() {
        scope.launch {
            try {
                val db = context.store()
                val item = withContext(Dispatchers.IO) { db.gymClass(classId) }
                clients = withContext(Dispatchers.IO) { db.clientOptions() }
                rows = withContext(Dispatchers.IO) { db.enrollments(classId) }
                val free = item.maxParticipants - item.taken
                info = listOf(
                    item.title,
                    isoDateTime(item.startsAt) + ", ${item.durationMinutes} мин",
                    "Тренер: ${item.trainerName}",
                    "Зал: ${item.hallName}",
                    "Свободно $free из ${item.maxParticipants}"
                ).joinToString("\n")
            } catch (ex: Exception) {
                context.toast(ex.message ?: "Не удалось открыть занятие")
            }
        }
    }

    LifecycleResumeEffect(classId) {
        load()
        onPauseOrDispose { }
    }

    Scaffold(containerColor = ClubBg, topBar = { ClubBar("Занятие") { nav.popBackStack() } }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(info, color = ClubText) }
            item { limeButton("Изменить занятие") { nav.navigate("class/edit/$classId") } }
            item { Text("Записать клиента", color = Lime, fontWeight = FontWeight.Bold) }
            item {
                OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(clients.getOrNull(clientIndex)?.label ?: "Нет клиентов", color = ClubText)
                }
            }
            item {
                limeButton("Записать") {
                    val client = clients.getOrNull(clientIndex)
                    if (client == null) context.toast("Нет клиентов")
                    else scope.launch {
                        try {
                            withContext(Dispatchers.IO) { context.store().enroll(classId, client.id) }
                            context.toast("Клиент записан")
                            load()
                        } catch (ex: Exception) {
                            context.toast(ex.message ?: "Не удалось записать клиента")
                        }
                    }
                }
            }
            items(rows, key = { it.enrollmentId }) { row ->
                Card(colors = CardDefaults.cardColors(containerColor = ClubSurface), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(row.clientName, color = ClubText, fontWeight = FontWeight.SemiBold)
                            Text("${row.status} · ${isoDateTime(row.enrolledAt)}", color = ClubMuted)
                        }
                        TextButton(onClick = { cancelId = row }) { Text("Отменить", color = Lime) }
                    }
                }
            }
        }
    }
    if (picking) {
        OptionDialog("Клиент", clients.map { it.label }, { picking = false }) {
            clientIndex = it
            picking = false
        }
    }
    cancelId?.let { row ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { cancelId = null },
            title = { Text("Отменить запись") },
            text = { Text(row.clientName) },
            confirmButton = {
                TextButton(onClick = {
                    cancelId = null
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { context.store().cancelEnrollment(row.enrollmentId) }
                            context.toast("Запись отменена, посещение возвращено")
                            load()
                        } catch (ex: Exception) {
                            context.toast(ex.message ?: "Не удалось отменить запись")
                        }
                    }
                }) { Text("Отменить") }
            },
            dismissButton = { TextButton(onClick = { cancelId = null }) { Text("Закрыть") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassFormScreen(nav: NavHostController, classId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("60") }
    var max by remember { mutableStateOf("12") }
    var date by remember { mutableStateOf(today()) }
    var time by remember { mutableStateOf("18:00") }
    var trainers by remember { mutableStateOf<List<Named>>(emptyList()) }
    var halls by remember { mutableStateOf<List<Named>>(emptyList()) }
    var trainerIndex by remember { mutableIntStateOf(0) }
    var hallIndex by remember { mutableIntStateOf(0) }
    var pick by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(classId) {
        try {
            val db = context.store()
            trainers = withContext(Dispatchers.IO) { db.trainers() }
            halls = withContext(Dispatchers.IO) { db.halls() }
            if (classId != 0) {
                val item = withContext(Dispatchers.IO) { db.gymClass(classId) }
                title = item.title
                duration = item.durationMinutes.toString()
                max = item.maxParticipants.toString()
                date = isoDate(item.startsAt)
                time = isoDateTime(item.startsAt).takeLast(5)
                trainerIndex = trainers.indexOfFirst { it.id == item.trainerId }.coerceAtLeast(0)
                hallIndex = halls.indexOfFirst { it.id == item.hallId }.coerceAtLeast(0)
            }
        } catch (ex: Exception) {
            context.toast(ex.message ?: "Не удалось открыть форму")
        }
    }

    Scaffold(
        containerColor = ClubBg,
        topBar = { ClubBar(if (classId == 0) "Новое занятие" else "Занятие") { nav.popBackStack() } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Название") }, singleLine = true, colors = fieldColors())
            OutlinedButton(onClick = { pick = "trainer" }, modifier = Modifier.fillMaxWidth()) {
                Text(trainers.getOrNull(trainerIndex)?.label ?: "Тренер", color = ClubText)
            }
            OutlinedButton(onClick = { pick = "hall" }, modifier = Modifier.fillMaxWidth()) {
                Text(halls.getOrNull(hallIndex)?.label ?: "Зал", color = ClubText)
            }
            OutlinedButton(onClick = { context.pickDate(date) { date = it } }, modifier = Modifier.fillMaxWidth()) {
                Text("Дата: $date", color = ClubText)
            }
            OutlinedButton(onClick = { context.pickTime(time) { time = it } }, modifier = Modifier.fillMaxWidth()) {
                Text("Время: $time", color = ClubText)
            }
            OutlinedTextField(duration, { duration = it }, Modifier.fillMaxWidth(), label = { Text("Длительность, мин") }, singleLine = true, colors = fieldColors())
            OutlinedTextField(max, { max = it }, Modifier.fillMaxWidth(), label = { Text("Лимит мест") }, singleLine = true, colors = fieldColors())
            limeButton("Сохранить", enabled = !saving) {
                val trainer = trainers.getOrNull(trainerIndex)
                val hall = halls.getOrNull(hallIndex)
                val minutes = duration.toIntOrNull() ?: 0
                val limit = max.toIntOrNull() ?: 0
                if (title.trim().length < 3 || trainer == null || hall == null || minutes <= 0 || limit <= 0) {
                    context.toast("Заполните название, тренера, зал, длительность и лимит")
                } else {
                    saving = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                context.store().saveClass(classId, title.trim(), trainer.id, hall.id, "$date $time:00", minutes, limit)
                            }
                            Toast.makeText(context, "Сохранено", Toast.LENGTH_LONG).show()
                            nav.popBackStack()
                        } catch (ex: Exception) {
                            saving = false
                            context.toast(ex.message ?: "Не удалось сохранить занятие")
                        }
                    }
                }
            }
        }
    }
    when (pick) {
        "trainer" -> OptionDialog("Тренер", trainers.map { it.label }, { pick = null }) { trainerIndex = it; pick = null }
        "hall" -> OptionDialog("Зал", halls.map { it.label }, { pick = null }) { hallIndex = it; pick = null }
    }
}

@Composable
private fun OptionDialog(title: String, options: List<String>, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn {
                items(options.size) { index ->
                    TextButton(onClick = { onPick(index) }, modifier = Modifier.fillMaxWidth()) {
                        Text(options[index], color = ClubText)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } }
    )
}
