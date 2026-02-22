package com.example.sholatcounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sholatcounter.ui.theme.SholatCounterTheme

data class Sholat(
    val nama: String,
    val goal: Int = 0,
    val done: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SholatCounterTheme {
                SholatScreen()
            }
        }
    }
}

@Composable
fun SholatScreen() {

    var sholatList by remember {
        mutableStateOf(
            listOf(
                Sholat("Subuh"),
                Sholat("Dzuhur"),
                Sholat("Ashar"),
                Sholat("Maghrib"),
                Sholat("Isya")
            )
        )
    }

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var showProgressDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showMenuDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Sholat Counter",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        sholatList.forEachIndexed { index, sholat ->

            val sisa = sholat.goal - sholat.done

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (sholat.goal > 0) {
                                selectedIndex = index
                                showProgressDialog = true
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(modifier = Modifier.weight(1f)) {

                        Text(text = sholat.nama)

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (sholat.goal == 0)
                                "Belum set goal"
                            else
                                "$sisa / ${sholat.goal}"
                        )

                        if (sholat.goal > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = sholat.done.toFloat() / sholat.goal.toFloat(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    IconButton(onClick = {
                        selectedIndex = index
                        showMenuDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            }
        }
    }

    // ===== MENU DIALOG (Edit / Reset) =====
    if (showMenuDialog && selectedIndex != null) {

        val current = sholatList[selectedIndex!!]

        AlertDialog(
            onDismissRequest = { showMenuDialog = false },
            title = { Text("Pengaturan ${current.nama}") },
            confirmButton = {
                Column {

                    TextButton(onClick = {
                        showMenuDialog = false
                        showGoalDialog = true
                    }) {
                        Text("Edit Goal")
                    }

                    TextButton(onClick = {
                        val updated = current.copy(goal = 0, done = 0)
                        sholatList = sholatList.toMutableList().also {
                            it[selectedIndex!!] = updated
                        }
                        showMenuDialog = false
                    }) {
                        Text("Reset")
                    }
                }
            }
        )
    }

    // ===== INPUT PROGRESS =====
    if (showProgressDialog && selectedIndex != null) {

        val current = sholatList[selectedIndex!!]

        InputDialog(
            title = "Tambah Progress ${current.nama}",
            onDismiss = { showProgressDialog = false },
            onConfirm = { input ->

                val newDone = (current.done + input)
                    .coerceAtMost(current.goal)

                val updated = current.copy(done = newDone)

                sholatList = sholatList.toMutableList().also {
                    it[selectedIndex!!] = updated
                }

                showProgressDialog = false
            }
        )
    }

    // ===== EDIT GOAL =====
    if (showGoalDialog && selectedIndex != null) {

        val current = sholatList[selectedIndex!!]

        InputDialog(
            title = "Edit Goal ${current.nama}",
            onDismiss = { showGoalDialog = false },
            onConfirm = { input ->

                val newDone = current.done.coerceAtMost(input)

                val updated = current.copy(
                    goal = input,
                    done = newDone
                )

                sholatList = sholatList.toMutableList().also {
                    it[selectedIndex!!] = updated
                }

                showGoalDialog = false
            }
        )
    }
}

@Composable
fun InputDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Masukkan angka") }
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val number = text.toIntOrNull() ?: 0
                onConfirm(number)
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}