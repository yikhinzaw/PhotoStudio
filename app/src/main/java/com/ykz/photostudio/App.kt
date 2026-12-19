package com.ykz.photostudio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class Screen { HOME, EDIT, COLLAGE }

@Composable
fun AppRoot() {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

    when (screen) {
        Screen.HOME -> HomeScreen(onEdit = { screen = Screen.EDIT }, onCollage = { screen = Screen.COLLAGE })
        Screen.EDIT -> EditorScreen()
        Screen.COLLAGE -> CollageScreen()
    }
}

@Composable
private fun HomeScreen(onEdit: () -> Unit, onCollage: () -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text("PhotoStudio", style = MaterialTheme.typography.headlineLarge)
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Edit a photo") }
        Button(onClick = onCollage, modifier = Modifier.fillMaxWidth()) { Text("Make a collage") }
    }
}
