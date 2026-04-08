package ru.youruniversity.mygoodmusic

import androidx.compose.foundation.background
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.youruniversity.mygoodmusic.ui.theme.MYGoodMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MYGoodMusicTheme {
                // Сделаем фон чёрным во всей активности
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        NavigationScreen(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}

@Composable
fun NavigationScreen(modifier: Modifier = Modifier) {
    var currentScreen by remember { mutableStateOf("welcome") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (currentScreen) {
            "welcome" -> WelcomeScreen(
                onNavigateToMain = { currentScreen = "main" }
            )
            "main" -> MainScreen(
                onNavigateToPlayer = { currentScreen = "player" }
            )
            "player" -> PlayerScreen(
                onNavigateBack = { currentScreen = "main" }
            )
        }
    }
}

@Composable
fun PlayerScreen(onNavigateBack: () -> Unit) {
    // Просто добавим фон и кнопку выхода
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = onNavigateBack) {
            Text(text = "Вернуться назад", color = Color.White)
        }
    }
}

@Composable
fun WelcomeScreen(onNavigateToMain: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // Фон чёрный
    ) {
        Text(
            text = "Хелл Дайвер",
            fontSize = 30.sp,
            color = Color.White
        )
        Text(
            text = "Приятного слушания КМБ",
            fontSize = 24.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onNavigateToMain,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            )
        ) {
            Text(text = "Перейти в зал демократии")
        }
    }
}