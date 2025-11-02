package com.example.halloween

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.halloween.data.HalloweenDatabase
import com.example.halloween.repository.HalloweenRepository
import com.example.halloween.viewmodel.HalloweenViewModel
import com.example.halloween.models.House

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = HalloweenDatabase(this)
        val repository = HalloweenRepository(database)
        val viewModel = HalloweenViewModel(repository)

        setContent {
            HalloweenTheme {
                TrickOrTreatApp(viewModel)
            }
        }
    }
}

@Composable
fun HalloweenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFF6B35),
            secondary = Color(0xFFAA4465),
            background = Color(0xFF1A0B2E),
            surface = Color(0xFF2D1B3D)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrickOrTreatApp(viewModel: HalloweenViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddHouseDialog by remember { mutableStateOf(false) }
    var showHouseDetailsDialog by remember { mutableStateOf(false) }
    var showEditHouseDialog by remember { mutableStateOf(false) }
    var houseToEdit by remember { mutableStateOf<House?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🎃 Trick-or-Treat Tracker",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A0B2E),
                    titleContentColor = Color(0xFFFF6B35)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddHouseDialog = true },
                containerColor = Color(0xFFFF6B35)
            ) {
                Icon(Icons.Default.Add, "Adicionar Casa", tint = Color.White)
            }
        },
        containerColor = Color(0xFF1A0B2E)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            StatsSection(
                totalHouses = uiState.houses.size,
                totalCandies = uiState.totalCandies,
                averageCandies = if (uiState.houses.isNotEmpty())
                    uiState.totalCandies.toFloat() / uiState.houses.size else 0f
            )

            Spacer(modifier = Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF2D1B3D),
                contentColor = Color(0xFFFF6B35)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("🏠 Casas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("🏆 Ranking") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> HousesList(
                    houses = uiState.houses,
                    onHouseClick = {
                        viewModel.selectHouse(it)
                        showHouseDetailsDialog = true
                    },
                    onDeleteHouse = { viewModel.deleteHouse(it.id) },
                    onEditHouse = {
                        houseToEdit = it
                        showEditHouseDialog = true
                    }
                )
                1 -> RankingList(mostGenerous = uiState.mostGenerousHouses)
            }
        }

        // Diálogo para adicionar casa
        if (showAddHouseDialog) {
            AddHouseDialog(
                onDismiss = { showAddHouseDialog = false },
                onConfirm = { name, address, scareLevel ->
                    viewModel.addHouse(name, address, scareLevel)
                    showAddHouseDialog = false
                }
            )
        }

        // Diálogo para ver detalhes da casa
        if (showHouseDetailsDialog && uiState.selectedHouse != null) {
            HouseDetailsDialog(
                house = uiState.selectedHouse!!,
                onDismiss = {
                    showHouseDetailsDialog = false
                    viewModel.selectHouse(null)
                },
                onAddCandy = { type, qty ->
                    viewModel.addCandy(uiState.selectedHouse!!.id, type, qty)
                }
            )
        }

        // Diálogo para editar casa
        if (showEditHouseDialog && houseToEdit != null) {
            EditHouseDialog(
                house = houseToEdit!!,
                onDismiss = {
                    showEditHouseDialog = false
                    houseToEdit = null
                },
                onConfirm = { name, address, scareLevel ->
                    val updatedHouse = houseToEdit!!.copy(
                        name = name,
                        address = address,
                        scareLevel = scareLevel
                    )
                    viewModel.updateHouse(updatedHouse)
                    showEditHouseDialog = false
                    houseToEdit = null
                }
            )
        }
    }
}

@Composable
fun StatsSection(totalHouses: Int, totalCandies: Int, averageCandies: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(Modifier.weight(1f), "🏠", totalHouses.toString(), "Casas")
        StatCard(Modifier.weight(1f), "🍬", totalCandies.toString(), "Doces")
        StatCard(Modifier.weight(1f), "📊", String.format("%.1f", averageCandies), "Média")
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, icon: String, value: String, label: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D1B3D)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 32.sp)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B35))
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun HousesList(
    houses: List<House>,
    onHouseClick: (House) -> Unit,
    onDeleteHouse: (House) -> Unit,
    onEditHouse: (House) -> Unit
) {
    if (houses.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("👻", fontSize = 64.sp)
                Text("Nenhuma casa visitada ainda", color = Color.Gray, fontSize = 16.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(houses) { house ->
                HouseCard(
                    house = house,
                    onClick = { onHouseClick(house) },
                    onDelete = { onDeleteHouse(house) },
                    onEdit = { onEditHouse(house) }
                )
            }
        }
    }
}

@Composable
fun HouseCard(house: House, onClick: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D1B3D)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(house.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B35))
                if (house.address.isNotEmpty()) {
                    Text("📍 ${house.address}", fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("${getScareEmoji(house.scareLevel)} ${house.scareLevel}/5", fontSize = 14.sp)
                    Text("🍬 ${house.candies.sumOf { it.qty }} doces", fontSize = 14.sp, color = Color(0xFFE91E63))
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "Editar", tint = Color(0xFF4CAF50))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Deletar", tint = Color(0xFFFF6B35))
            }
        }
    }
}

@Composable
fun RankingList(mostGenerous: List<Pair<House, Int>>) {
    if (mostGenerous.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Nenhuma casa ainda", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(mostGenerous.size) { index ->
                RankingCard(index + 1, mostGenerous[index].first, mostGenerous[index].second)
            }
        }
    }
}

@Composable
fun RankingCard(position: Int, house: House, totalCandies: Int) {
    val medal = when (position) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "#$position"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D1B3D)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(medal, fontSize = 32.sp, modifier = Modifier.width(60.dp))
            Column(Modifier.weight(1f)) {
                Text(house.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B35))
                if (house.address.isNotEmpty()) {
                    Text(house.address, fontSize = 12.sp, color = Color.Gray)
                }
            }
            Text("$totalCandies\ndoces", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE91E63))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHouseDialog(onDismiss: () -> Unit, onConfirm: (String, String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var scareLevel by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🏠 Nova Casa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da Casa *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Endereço") },
                    singleLine = true
                )
                Text("Nível de Susto: $scareLevel ${getScareEmoji(scareLevel)}")
                Slider(
                    value = scareLevel.toFloat(),
                    onValueChange = { scareLevel = it.toInt() },
                    valueRange = 0f..5f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Nenhum susto", fontSize = 10.sp, color = Color.Gray)
                    Text("Aterrorizante!", fontSize = 10.sp, color = Color.Gray)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name, address, scareLevel) },
                enabled = name.isNotBlank()
            ) {
                Text("Adicionar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHouseDialog(
    house: House,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(house.name) }
    var address by remember { mutableStateOf(house.address) }
    var scareLevel by remember { mutableIntStateOf(house.scareLevel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("✏️ Editar Casa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da Casa *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Endereço") },
                    singleLine = true
                )
                Text("Nível de Susto: $scareLevel ${getScareEmoji(scareLevel)}")
                Slider(
                    value = scareLevel.toFloat(),
                    onValueChange = { scareLevel = it.toInt() },
                    valueRange = 0f..5f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Nenhum susto", fontSize = 10.sp, color = Color.Gray)
                    Text("Aterrorizante!", fontSize = 10.sp, color = Color.Gray)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, address, scareLevel)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseDetailsDialog(house: House, onDismiss: () -> Unit, onAddCandy: (String, Int) -> Unit) {
    var showAddCandyDialog by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🏠 ${house.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (house.address.isNotEmpty()) Text("📍 ${house.address}")
                Text("😱 Susto: ${house.scareLevel}/5 ${getScareEmoji(house.scareLevel)}")
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("🍬 Doces", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showAddCandyDialog = true }) { Text("+ Adicionar") }
                }
                if (house.candies.isEmpty()) {
                    Text("Nenhum doce ainda", color = Color.Gray, fontSize = 12.sp)
                } else {
                    house.candies.forEach { candy ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween) {
                            Text(candy.type)
                            Text("${candy.qty}x", color = Color(0xFFE91E63))
                        }
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Total:", fontWeight = FontWeight.Bold)
                        Text("${house.candies.sumOf { it.qty }} doces", fontWeight = FontWeight.Bold, color = Color(0xFFE91E63))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } }
    )

    if (showAddCandyDialog) {
        AddCandyDialog(
            onDismiss = { showAddCandyDialog = false },
            onConfirm = { type, qty -> onAddCandy(type, qty); showAddCandyDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCandyDialog(onDismiss: () -> Unit, onConfirm: (String, Int) -> Unit) {
    var type by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🍬 Novo Doce") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Tipo de Doce *") },
                    placeholder = { Text("Ex: Chocolate, Bala...") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it.filter { c -> c.isDigit() } },
                    label = { Text("Quantidade") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (type.isNotBlank()) onConfirm(type, qty.toIntOrNull() ?: 1) },
                enabled = type.isNotBlank()
            ) {
                Text("Adicionar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

fun getScareEmoji(level: Int) = when (level) {
    0 -> "😊"
    1 -> "😐"
    2 -> "😨"
    3 -> "😱"
    4 -> "💀"
    5 -> "👻"
    else -> "😊"
}