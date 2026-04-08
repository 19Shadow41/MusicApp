package ru.youruniversity.mygoodmusic

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Данные о треке с картинкой
data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val coverResId: Int,
    var isFavorite: Boolean = false
)

// Функция для получения метаданных трека из файла в raw
fun getTrackMetadata(context: Context, resId: Int): Pair<String, String> {
    val retriever = MediaMetadataRetriever()
    val afd = context.resources.openRawResourceFd(resId)
        ?: return Pair("Неизвестный трек", "Неизвестный исполнитель")
    retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
    val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE) ?: "Неизвестный трек"
    val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: "Неизвестный исполнитель"
    afd.close()
    retriever.release()
    return Pair(title, artist)
}

// Функция для получения ресурса картинки по названию
fun getDrawableResIdByName(context: Context, name: String): Int {
    val resourceName = name.lowercase().replace(" ", "_")
    val resId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
    // Возвращает дефолтное изображение, если не найдено
    return if (resId != 0) resId else R.drawable.default_cover
}

// Главный экран
@Composable
fun MainScreen(
    onNavigateToPlayer: () -> Unit
) {
    val context = LocalContext.current

    // список ресурсов с песнями
    val trackResources = listOf(
        R.raw.track1,
        R.raw.track2,
        R.raw.track3,
        R.raw.track4,
        R.raw.track5,
        R.raw.track6,
        R.raw.track7,
        R.raw.track8,
        R.raw.track9,
        R.raw.track10
    )

    val tracks = remember {
        // Создаем список треков с метаданными и изображениями
        List(trackResources.size) { index ->
            val (title, artist) = getTrackMetadata(context, trackResources[index])
            val coverResId = getDrawableResIdByName(context, "track${index + 1}")
            Track(
                id = index,
                title = title,
                artist = artist,
                coverResId = coverResId
            )
        }
    }

    var currentTrackIndex by remember { mutableStateOf(0) }
    var showPlayer by remember { mutableStateOf(false) }
    var showFavorites by remember { mutableStateOf(false) }
    val favoriteStates = remember { mutableStateListOf(*Array(tracks.size) { false }) }

    val mediaPlayer = remember { mutableStateOf<MediaPlayer?>(null) }

    fun playTrack(index: Int) {
        if (index !in trackResources.indices) return
        if (currentTrackIndex == index && mediaPlayer.value?.isPlaying == true) {
            return
        }
        mediaPlayer.value?.release()
        val resourceId = trackResources[index]
        mediaPlayer.value = MediaPlayer.create(context, resourceId)
        //mediaPlayer.value?.start()
        currentTrackIndex = index
        showPlayer = true
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.value?.release()
            mediaPlayer.value = null
        }
    }

    fun goToPrevious() {
        if (currentTrackIndex > 0) {
            playTrack(currentTrackIndex - 1)
        }
    }

    fun goToNext() {
        if (currentTrackIndex < tracks.size - 1) {
            playTrack(currentTrackIndex + 1)
        }
    }

    if (showFavorites) {
        FavoriteScreen(
            tracks = tracks,
            favoriteStates = favoriteStates,
            onBack = { showFavorites = false },
            onFavoriteToggle = { index ->
                favoriteStates[index] = !favoriteStates[index]
            },
            onTrackClick = { index ->
                playTrack(index)
                showFavorites = false
            }
        )
    } else if (showPlayer) {
        PlayerScreen(
            track = tracks[currentTrackIndex],
            isFavorite = favoriteStates[currentTrackIndex],
            onBackClick = {
                mediaPlayer.value?.release()
                mediaPlayer.value = null
                showPlayer = false
            },
            onFavoriteClick = {
                favoriteStates[currentTrackIndex] = !favoriteStates[currentTrackIndex]
            },
            onPreviousClick = { goToPrevious() },
            onNextClick = { goToNext() }
        )
    } else {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            TopBar(
                onFavoritesClick = { showFavorites = true }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.Black)
            ) {
                TrackList(
                    tracks = tracks,
                    favoriteStates = favoriteStates,
                    onTrackClick = { index ->
                        playTrack(index)
                    },
                    onFavoriteClick = { index ->
                        favoriteStates[index] = !favoriteStates[index]
                    }
                )
            }
        }
    }
}

@Composable
fun TopBar(onFavoritesClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Мои треки", color = Color.White)
        Spacer(modifier = Modifier.weight(1f))
        IconButton(onClick = onFavoritesClick) {
            Text(text = "⭐", color = Color.White)
        }
    }
}

@Composable
fun TrackList(
    tracks: List<Track>,
    favoriteStates: List<Boolean>,
    onTrackClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(tracks.size) { index ->
            TrackItem(
                track = tracks[index],
                isFavorite = favoriteStates[index],
                onTrackClick = { onTrackClick(index) },
                onFavoriteClick = { onFavoriteClick(index) }
            )
        }
    }
}

@Composable
fun TrackItem(
    track: Track,
    isFavorite: Boolean,
    onTrackClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .clickable { onTrackClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            modifier = Modifier.size(50.dp)
        ) {
            Image(
                painter = painterResource(id = track.coverResId),
                contentDescription = "Cover Image",
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(5.dp))

        Column {
            Text(text = track.title, color = Color.White)
            Text(text = track.artist, color = Color.LightGray)
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = onFavoriteClick) {
            Text(
                text = if (isFavorite) "❤" else "♡",
                color = if (isFavorite) Color.Red else Color.Gray,
                fontSize = MaterialTheme.typography.bodyLarge.fontSize
            )
        }
    }
}

@Composable
fun PlayerScreen(
    track: Track,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val context = LocalContext.current
    val mediaPlayer = remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0f) }
    var duration by remember { mutableStateOf(0) }

    LaunchedEffect(track) {
        mediaPlayer.value?.release()
        mediaPlayer.value = MediaPlayer.create(context, getResourceIdForTrack(track))
        duration = mediaPlayer.value?.duration ?: 0
        currentPosition = 0f
        isPlaying = false
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.value?.release()
            mediaPlayer.value = null
        }
    }

    fun playPause() {
        val mp = mediaPlayer.value
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                isPlaying = false
            } else {
                mp.start()
                isPlaying = true
            }
        }
    }

    fun seekTo(position: Float) {
        mediaPlayer.value?.seekTo(position.toInt())
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            mediaPlayer.value?.let { mp ->
                currentPosition = mp.currentPosition.toFloat()
                delay(500)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                onBackClick()
                mediaPlayer.value?.release()
                mediaPlayer.value = null
                isPlaying = false
            }) {
                Text(text = "←", fontSize = 24.sp, color = Color.White)
            }
        }

        // Добавляем изображение обложки
        Card(
            modifier = Modifier.size(300.dp)
        ) {
            Image(
                painter = painterResource(id = track.coverResId),
                contentDescription = "Cover Image",
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Текстовая информация
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Text(
                text = track.title.uppercase(),
                fontSize = 24.sp,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = track.artist,
                fontSize = 18.sp,
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Ползунок и управление
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = formatTime(currentPosition.toInt()), fontSize = 14.sp, color = Color.White)
                Text(text = formatTime(duration), fontSize = 14.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Slider(
                value = currentPosition,
                onValueChange = { newValue ->
                    currentPosition = newValue
                },
                onValueChangeFinished = {
                    seekTo(currentPosition)
                },
                valueRange = 0f..duration.toFloat(),
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.Red,
                    activeTrackColor = Color.Red,
                    inactiveTrackColor = Color.Gray.copy(alpha = 0.3f)
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопки управления
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onPreviousClick() },
                modifier = Modifier.size(48.dp)
            ) {
                Text(text = "<<", fontSize = 32.sp, color = Color.White)
            }

            Button(
                onClick = { playPause() },
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPlaying) "||" else "▶",
                        fontSize = 32.sp,
                        color = Color.White
                    )
                }
            }

            IconButton(
                onClick = { onNextClick() },
                modifier = Modifier.size(48.dp)
            ) {
                Text(text = ">>", fontSize = 32.sp, color = Color.White)
            }
        }
    }
}

// Вспомогательная функция для получения ресурса по треку
fun getResourceIdForTrack(track: Track): Int {
    return when (track.id) {
        0 -> R.raw.track1
        1 -> R.raw.track2
        2 -> R.raw.track3
        3 -> R.raw.track4
        4 -> R.raw.track5
        5 -> R.raw.track6
        6 -> R.raw.track7
        7 -> R.raw.track8
        8 -> R.raw.track9
        9 -> R.raw.track10
        else -> R.raw.track1
    }
}

// Формат времени
fun formatTime(ms: Int): String {
    val seconds = ms / 1000
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%d:%02d".format(minutes, remainingSeconds)
}

// Функция для отображения избранных
@Composable
fun FavoriteScreen(
    tracks: List<Track>,
    favoriteStates: List<Boolean>,
    onBack: () -> Unit,
    onFavoriteToggle: (Int) -> Unit,
    onTrackClick: (Int) -> Unit
) {
    val favoriteTracks = tracks.filterIndexed { index, _ -> favoriteStates[index] }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Button(
            onClick = onBack,
            modifier = Modifier
                .padding(8.dp)
                .align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
        ) {
            Text(text = "Назад", color = Color.White)
        }

        if (favoriteTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет избранных треков",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                items(favoriteTracks.size) { index ->
                    val track = favoriteTracks[index]
                    val trackIndex = tracks.indexOf(track)
                    TrackItem(
                        track = track,
                        isFavorite = true,
                        onTrackClick = { onTrackClick(trackIndex) },
                        onFavoriteClick = { onFavoriteToggle(trackIndex) }
                    )
                }
            }
        }
    }
}