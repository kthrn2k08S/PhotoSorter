package com.example.photosorter

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Size
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.Composition
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.hypot

// ---------------- STUDIO DESIGN TOKENS ---------------- //

private val StudioIndigo = Color(0xFF6366F1)
private val StudioViolet = Color(0xFF8B5CF6)
private val StudioEmerald = Color(0xFF10B981)
private val StudioAmber = Color(0xFFF59E0B)
private val StudioRose = Color(0xFFF43F5E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val sharedPreferences = remember {
                context.getSharedPreferences("PhotoSorterMemory", Context.MODE_PRIVATE)
            }
            val db = remember { PhotoSorterDatabase.getInstance(context) }

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    if (!sharedPreferences.getBoolean("migrated_to_room_v1", false)) {
                        val legacySeen = sharedPreferences.getStringSet("seen_photos", emptySet()) ?: emptySet()
                        val legacyLater = sharedPreferences.getStringSet("decide_later", emptySet()) ?: emptySet()
                        val entities = mutableListOf<MediaDecisionEntity>()
                        legacySeen.mapNotNull { it.toLongOrNull() }.forEach {
                            entities.add(MediaDecisionEntity(it, "SEEN"))
                        }
                        legacyLater.mapNotNull { it.toLongOrNull() }.forEach {
                            entities.add(MediaDecisionEntity(it, "LATER"))
                        }
                        if (entities.isNotEmpty()) db.decisionDao().upsertAll(entities)
                        sharedPreferences.edit().putBoolean("migrated_to_room_v1", true).apply()
                    }
                }
            }

            val systemDark = isSystemInDarkTheme()
            var isDarkMode by remember {
                mutableStateOf(sharedPreferences.getBoolean("dark_mode", systemDark))
            }

            val colorScheme = if (isDarkMode) {
                darkColorScheme(
                    primary = Color(0xFF818CF8),
                    onPrimary = Color(0xFF090D16),
                    primaryContainer = Color(0xFF1E1B4B),
                    onPrimaryContainer = Color(0xFFE0E7FF),
                    background = Color(0xFF090D16),
                    surface = Color(0xFF111827),
                    surfaceVariant = Color(0xFF1E293B),
                    outlineVariant = Color(0xFF1F2937),
                    onBackground = Color(0xFFF8FAFC),
                    onSurface = Color(0xFFF1F5F9),
                    onSurfaceVariant = Color(0xFF94A3B8)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF4F46E5),
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFEEF2FF),
                    onPrimaryContainer = Color(0xFF312E81),
                    background = Color(0xFFF8FAFC),
                    surface = Color.White,
                    surfaceVariant = Color(0xFFF1F5F9),
                    outlineVariant = Color(0xFFE2E8F0),
                    onBackground = Color(0xFF0F172A),
                    onSurface = Color(0xFF0F172A),
                    onSurfaceVariant = Color(0xFF64748B)
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Start) }

                    when (val screen = currentScreen) {
                        is AppScreen.Start -> StartScreen(
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = {
                                isDarkMode = !isDarkMode
                                sharedPreferences.edit().putBoolean("dark_mode", isDarkMode).apply()
                            },
                            onPermissionGranted = { currentScreen = AppScreen.Timeline },
                            onOpenSortedBrowser = { currentScreen = AppScreen.SortedBrowser },
                            onOpenSkippedBrowser = { currentScreen = AppScreen.SkippedBrowser },
                            onQuickCleanSelected = { title, media ->
                                currentScreen = AppScreen.Sorting(title, media)
                            },
                            sharedPreferences = sharedPreferences,
                            db = db
                        )
                        is AppScreen.SortedBrowser -> SortedFoldersScreen(
                            onBackToStart = { currentScreen = AppScreen.Start },
                            onResortFolder = { folderName, folderMedia ->
                                currentScreen = AppScreen.Sorting(
                                    groupName = "Re-sort: $folderName",
                                    media = folderMedia,
                                    returnToSorted = true
                                )
                            }
                        )
                        is AppScreen.SkippedBrowser -> SkippedMediaScreen(
                            db = db,
                            onBackToStart = { currentScreen = AppScreen.Start },
                            onSortSkipped = { skippedMedia ->
                                currentScreen = AppScreen.Sorting(
                                    groupName = "Skipped Media",
                                    media = skippedMedia,
                                    returnToSkipped = true
                                )
                            }
                        )
                        is AppScreen.Timeline -> TimelineScreen(
                            sharedPreferences = sharedPreferences,
                            db = db,
                            onBackToStart = { currentScreen = AppScreen.Start },
                            onGroupSelected = { groupName, media ->
                                currentScreen = AppScreen.Sorting(groupName, media)
                            }
                        )
                        is AppScreen.Sorting -> SortingScreen(
                            groupName = screen.groupName,
                            initialMedia = screen.media,
                            sharedPreferences = sharedPreferences,
                            db = db,
                            onBackToTimeline = {
                                currentScreen = when {
                                    screen.returnToSorted -> AppScreen.SortedBrowser
                                    screen.returnToSkipped -> AppScreen.SkippedBrowser
                                    else -> AppScreen.Timeline
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

sealed class AppScreen {
    object Start : AppScreen()
    object SortedBrowser : AppScreen()
    object SkippedBrowser : AppScreen()
    object Timeline : AppScreen()
    data class Sorting(
        val groupName: String,
        val media: List<MediaData>,
        val returnToSorted: Boolean = false,
        val returnToSkipped: Boolean = false
    ) : AppScreen()
}

enum class GroupingType { Month, Week, Year }

data class MediaData(
    val uri: Uri,
    val id: Long,
    val dateSeconds: Long,
    val dateTakenMs: Long,
    val isVideo: Boolean,
    val sizeBytes: Long,
    val displayName: String,
    val mimeType: String,
    val bucketName: String,
    val width: Int,
    val height: Int,
    val isFavorite: Boolean,
    val filePath: String
)

private data class SortedFolderGroup(
    val folderName: String,
    val items: List<MediaData>,
    val totalBytes: Long
)

data class UndoAction(
    val media: MediaData,
    val type: String, // "Move", "Trash", "Skip", "Later"
    val copiedUri: Uri? = null,
    val movedFromPath: String? = null,
    val movedToPath: String? = null
)

private data class MoveResult(
    val newUri: Uri?,
    val movedDirectly: Boolean,
    val destPath: String?
)

// ---------------- CUSTOM FOLDER COLORS & ICONS ---------------- //

val FOLDER_PRESET_COLORS = listOf(
    Color(0xFF6366F1), // Indigo
    Color(0xFF10B981), // Emerald
    Color(0xFFF43F5E), // Rose
    Color(0xFFF59E0B), // Amber
    Color(0xFF8B5CF6), // Violet
    Color(0xFFEC4899), // Pink
    Color(0xFF06B6D4), // Cyan
    Color(0xFF64748B)  // Slate
)

val FOLDER_PRESET_ICONS = listOf(
    "Folder" to Icons.Default.Folder,
    "Star" to Icons.Default.Star,
    "Work" to Icons.Default.Work,
    "Heart" to Icons.Default.Favorite,
    "Home" to Icons.Default.Home,
    "Camera" to Icons.Default.PhotoCamera,
    "School" to Icons.Default.School,
    "Flight" to Icons.Default.Flight
)

fun getFolderColor(prefs: SharedPreferences, category: String): Color {
    if (category == "Delete") return StudioRose
    val defaultHex = when (category.lowercase()) {
        "good" -> StudioEmerald.toArgb()
        "bad" -> StudioAmber.toArgb()
        "work" -> StudioIndigo.toArgb()
        else -> Color(0xFF64748B).toArgb()
    }
    return Color(prefs.getInt("folder_color_$category", defaultHex))
}

fun getFolderIcon(prefs: SharedPreferences, category: String): ImageVector {
    if (category == "Delete") return Icons.Default.Delete
    val defaultKey = when (category.lowercase()) {
        "good" -> "Star"
        "work" -> "Work"
        else -> "Folder"
    }
    val key = prefs.getString("folder_icon_$category", defaultKey) ?: defaultKey
    return FOLDER_PRESET_ICONS.firstOrNull { it.first == key }?.second ?: Icons.Default.Folder
}

// ---------------- UTILITIES, MEDIA3 COMPRESSOR & ML KIT ---------------- //

fun formatSize(size: Long): String {
    if (size <= 0) return "0 MB"
    val mb = size / (1024.0 * 1024.0)
    if (mb > 1024) return String.format(Locale.US, "%.2f GB", mb / 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", min, sec)
}

fun hasStoragePermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }
}

fun updateDailyStreak(context: Context, prefs: SharedPreferences) {
    val today = LocalDate.now().toString()
    val lastDate = prefs.getString("last_sort_date", "") ?: ""
    val currentStreak = prefs.getInt("daily_streak", 0)
    if (lastDate != today) {
        val yesterday = LocalDate.now().minusDays(1).toString()
        val newStreak = if (lastDate == yesterday) currentStreak + 1 else 1
        prefs.edit()
            .putString("last_sort_date", today)
            .putInt("daily_streak", newStreak)
            .apply()
        PhotoSorterWidget.refreshAll(context)
    }
}

private suspend fun getAllProcessedIds(db: PhotoSorterDatabase): Set<Long> = withContext(Dispatchers.IO) {
    (db.decisionDao().getIdsByStatus("SEEN") + db.decisionDao().getIdsByStatus("SKIPPED")).toSet()
}

fun loadAllMedia(
    context: Context,
    processedIds: Set<Long>,
    excludedFolders: Set<String>,
    excludeDownloads: Boolean = false,
    excludeWhatsApp: Boolean = false
): List<MediaData> {
    val mediaList = mutableListOf<MediaData>()
    val projection = mutableListOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.DATA,
        MediaStore.Files.FileColumns.DATE_ADDED,
        "datetaken",
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Files.FileColumns.SIZE,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns.MIME_TYPE,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Files.FileColumns.WIDTH,
        MediaStore.Files.FileColumns.HEIGHT
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        projection.add(MediaStore.MediaColumns.IS_FAVORITE)
    }

    val selectionBuilder = StringBuilder(
        "(${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE} OR " +
                "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO}) AND " +
                "${MediaStore.Files.FileColumns.DATA} NOT LIKE ?"
    )
    val selectionArgs = mutableListOf("%PhotoSorter%")
    excludedFolders.forEach { folderPath ->
        selectionBuilder.append(" AND ${MediaStore.Files.FileColumns.DATA} NOT LIKE ?")
        selectionArgs.add("%$folderPath%")
    }

    context.contentResolver.query(
        MediaStore.Files.getContentUri("external"),
        projection.toTypedArray(),
        selectionBuilder.toString(),
        selectionArgs.toTypedArray(),
        "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
    )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
        val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
        val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)
        val dateTakenCol = cursor.getColumnIndex("datetaken")
        val typeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
        val sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
        val nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
        val mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
        val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
        val widthCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.WIDTH)
        val heightCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.HEIGHT)
        val favCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            cursor.getColumnIndex(MediaStore.MediaColumns.IS_FAVORITE)
        } else -1

        while (cursor.moveToNext()) {
            val idLong = cursor.getLong(idCol)
            if (!processedIds.contains(idLong)) {
                val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) ?: "Unknown" else "Unknown"
                val path = if (dataCol >= 0) cursor.getString(dataCol) ?: "" else ""

                if (excludeDownloads && (
                            bucket.equals("Download", ignoreCase = true) ||
                                    bucket.equals("Downloads", ignoreCase = true) ||
                                    path.contains("/Download/", ignoreCase = true) ||
                                    path.contains("/Downloads/", ignoreCase = true)
                            )
                ) continue

                if (excludeWhatsApp && (
                            bucket.contains("WhatsApp", ignoreCase = true) ||
                                    path.contains("WhatsApp", ignoreCase = true)
                            )
                ) continue

                val isVideo = cursor.getInt(typeCol) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                val baseUri = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                val dateAdded = cursor.getLong(dateCol)
                val dateTaken = if (dateTakenCol >= 0) cursor.getLong(dateTakenCol) else 0L
                val effectiveTaken = if (dateTaken > 0L) dateTaken else dateAdded * 1000L
                val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                val name = if (nameCol >= 0) cursor.getString(nameCol) ?: "Media_$idLong" else "Media_$idLong"
                val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: (if (isVideo) "video/mp4" else "image/jpeg") else (if (isVideo) "video/mp4" else "image/jpeg")
                val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                val isFav = if (favCol >= 0) cursor.getInt(favCol) == 1 else false

                mediaList.add(
                    MediaData(
                        uri = ContentUris.withAppendedId(baseUri, idLong),
                        id = idLong,
                        dateSeconds = dateAdded,
                        dateTakenMs = effectiveTaken,
                        isVideo = isVideo,
                        sizeBytes = size,
                        displayName = name,
                        mimeType = mime,
                        bucketName = bucket,
                        width = width,
                        height = height,
                        isFavorite = isFav,
                        filePath = path
                    )
                )
            }
        }
    }
    return mediaList
}

private suspend fun loadSkippedMedia(context: Context, db: PhotoSorterDatabase): List<MediaData> =
    withContext(Dispatchers.IO) {
        val skippedIds = (db.decisionDao().getIdsByStatus("SKIPPED") +
                db.decisionDao().getIdsByStatus("SEEN")).toSet()
        if (skippedIds.isEmpty()) return@withContext emptyList()

        val result = mutableListOf<MediaData>()
        val projection = mutableListOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DATE_ADDED,
            "datetaken",
            MediaStore.Files.FileColumns.MEDIA_TYPE,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Files.FileColumns.WIDTH,
            MediaStore.Files.FileColumns.HEIGHT
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            projection.add(MediaStore.MediaColumns.IS_FAVORITE)
        }

        val selection = "(${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE} OR " +
                "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO}) AND " +
                "${MediaStore.Files.FileColumns.DATA} NOT LIKE ?"
        val selectionArgs = arrayOf("%/PhotoSorter/%")

        context.contentResolver.query(
            MediaStore.Files.getContentUri("external"),
            projection.toTypedArray(),
            selection,
            selectionArgs,
            "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)
            val dateTakenCol = cursor.getColumnIndex("datetaken")
            val typeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
            val nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
            val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val widthCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.WIDTH)
            val heightCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.HEIGHT)
            val favCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.MediaColumns.IS_FAVORITE)
            } else -1

            while (cursor.moveToNext()) {
                val idLong = cursor.getLong(idCol)
                if (!skippedIds.contains(idLong)) continue

                val isVideo = cursor.getInt(typeCol) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                val baseUri = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                val dateAdded = cursor.getLong(dateCol)
                val dateTaken = if (dateTakenCol >= 0) cursor.getLong(dateTakenCol) else 0L
                val effectiveTaken = if (dateTaken > 0L) dateTaken else dateAdded * 1000L
                val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                val name = if (nameCol >= 0) cursor.getString(nameCol) ?: "Media_$idLong" else "Media_$idLong"
                val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: (if (isVideo) "video/mp4" else "image/jpeg") else (if (isVideo) "video/mp4" else "image/jpeg")
                val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) ?: "Unknown" else "Unknown"
                val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                val isFav = if (favCol >= 0) cursor.getInt(favCol) == 1 else false
                val path = if (dataCol >= 0) cursor.getString(dataCol) ?: "" else ""

                result.add(
                    MediaData(
                        uri = ContentUris.withAppendedId(baseUri, idLong),
                        id = idLong,
                        dateSeconds = dateAdded,
                        dateTakenMs = effectiveTaken,
                        isVideo = isVideo,
                        sizeBytes = size,
                        displayName = name,
                        mimeType = mime,
                        bucketName = bucket,
                        width = width,
                        height = height,
                        isFavorite = isFav,
                        filePath = path
                    )
                )
            }
        }
        result
    }

private fun loadSortedFolderGroups(context: Context): List<SortedFolderGroup> {
    val grouped = linkedMapOf<String, MutableList<MediaData>>()
    val projection = mutableListOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.DATA,
        MediaStore.Files.FileColumns.DATE_ADDED,
        "datetaken",
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Files.FileColumns.SIZE,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns.MIME_TYPE,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Files.FileColumns.WIDTH,
        MediaStore.Files.FileColumns.HEIGHT
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        projection.add(MediaStore.MediaColumns.IS_FAVORITE)
    }

    val selection = "(${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE} OR " +
            "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO}) AND " +
            "${MediaStore.Files.FileColumns.DATA} LIKE ?"
    val selectionArgs = arrayOf("%/PhotoSorter/%")

    context.contentResolver.query(
        MediaStore.Files.getContentUri("external"),
        projection.toTypedArray(),
        selection,
        selectionArgs,
        "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
    )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
        val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
        val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)
        val dateTakenCol = cursor.getColumnIndex("datetaken")
        val typeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
        val sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
        val nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
        val mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
        val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
        val widthCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.WIDTH)
        val heightCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.HEIGHT)
        val favCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            cursor.getColumnIndex(MediaStore.MediaColumns.IS_FAVORITE)
        } else -1

        while (cursor.moveToNext()) {
            val path = if (dataCol >= 0) cursor.getString(dataCol) ?: "" else ""
            val afterMarker = path.substringAfter("/PhotoSorter/", "")
            val folderName = afterMarker.substringBefore('/').takeIf { it.isNotBlank() } ?: continue
            if (folderName.equals("Compressed", ignoreCase = true)) continue

            val idLong = cursor.getLong(idCol)
            val isVideo = cursor.getInt(typeCol) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
            val baseUri = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val dateAdded = cursor.getLong(dateCol)
            val dateTaken = if (dateTakenCol >= 0) cursor.getLong(dateTakenCol) else 0L
            val effectiveTaken = if (dateTaken > 0L) dateTaken else dateAdded * 1000L
            val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
            val name = if (nameCol >= 0) cursor.getString(nameCol) ?: "Media_$idLong" else "Media_$idLong"
            val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: (if (isVideo) "video/mp4" else "image/jpeg") else (if (isVideo) "video/mp4" else "image/jpeg")
            val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) ?: folderName else folderName
            val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
            val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
            val isFav = if (favCol >= 0) cursor.getInt(favCol) == 1 else false

            grouped.getOrPut(folderName) { mutableListOf() }.add(
                MediaData(
                    uri = ContentUris.withAppendedId(baseUri, idLong),
                    id = idLong,
                    dateSeconds = dateAdded,
                    dateTakenMs = effectiveTaken,
                    isVideo = isVideo,
                    sizeBytes = size,
                    displayName = name,
                    mimeType = mime,
                    bucketName = bucket,
                    width = width,
                    height = height,
                    isFavorite = isFav,
                    filePath = path
                )
            )
        }
    }

    return grouped.map { (name, items) ->
        SortedFolderGroup(
            folderName = name,
            items = items,
            totalBytes = items.sumOf { it.sizeBytes }
        )
    }
}

private suspend fun moveOrCopyMediaToCategory(
    context: Context,
    media: MediaData,
    categoryName: String,
    useDcimRoot: Boolean
): MoveResult = withContext(Dispatchers.IO) {
    if (categoryName == "Delete") return@withContext MoveResult(null, false, null)
    if (media.filePath.contains("/PhotoSorter/$categoryName/", ignoreCase = true)) {
        return@withContext MoveResult(null, false, null)
    }

    val rootDirName = if (useDcimRoot) Environment.DIRECTORY_DCIM else Environment.DIRECTORY_PICTURES

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
        Environment.isExternalStorageManager() &&
        media.filePath.isNotBlank()
    ) {
        try {
            val srcFile = File(media.filePath)
            if (srcFile.exists()) {
                val destDir = File(
                    Environment.getExternalStoragePublicDirectory(rootDirName),
                    "PhotoSorter/$categoryName"
                )
                if (!destDir.exists()) destDir.mkdirs()

                var destFile = File(destDir, srcFile.name)
                if (destFile.exists()) {
                    val base = srcFile.nameWithoutExtension
                    val ext = srcFile.extension
                    destFile = if (ext.isNotEmpty()) {
                        File(destDir, "${base}_${System.currentTimeMillis()}.$ext")
                    } else {
                        File(destDir, "${base}_${System.currentTimeMillis()}")
                    }
                }

                if (srcFile.renameTo(destFile)) {
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(srcFile.absolutePath, destFile.absolutePath),
                        null,
                        null
                    )
                    return@withContext MoveResult(Uri.fromFile(destFile), true, destFile.absolutePath)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    try {
        val resolver = context.contentResolver
        val cv = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, media.displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, media.mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "$rootDirName/PhotoSorter/$categoryName")
            put(MediaStore.MediaColumns.DATE_ADDED, media.dateSeconds)
            put(MediaStore.MediaColumns.DATE_MODIFIED, media.dateSeconds)
            put("datetaken", media.dateTakenMs)
        }
        val target = if (media.isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val newUri = resolver.insert(target, cv)
        if (newUri != null) {
            resolver.openInputStream(media.uri)?.use { input ->
                resolver.openOutputStream(newUri)?.use { output ->
                    val buffer = ByteArray(256 * 1024)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                    }
                    output.flush()
                }
            }
            return@withContext MoveResult(newUri, false, null)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    MoveResult(null, false, null)
}

private fun permanentlyDeleteMediaItems(context: Context, items: List<MediaData>): List<MediaData> {
    val remaining = mutableListOf<MediaData>()
    val hasAllFilesAccess = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()
    for (item in items) {
        var deleted = false
        try {
            if (hasAllFilesAccess && item.filePath.isNotBlank()) {
                val f = File(item.filePath)
                if (!f.exists() || f.delete()) deleted = true
            }
            val rows = context.contentResolver.delete(item.uri, null, null)
            if (rows > 0) deleted = true
        } catch (_: Exception) {
            deleted = false
        }
        if (!deleted) remaining.add(item)
    }
    return remaining
}

@OptIn(UnstableApi::class)
fun compressVideoWithMedia3(
    context: Context,
    media: MediaData,
    onResult: (success: Boolean, message: String) -> Unit
) {
    val outFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.mp4")
    val transformer = Transformer.Builder(context)
        .setVideoMimeType(MimeTypes.VIDEO_H264)
        .addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                try {
                    val resolver = context.contentResolver
                    val cv = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, "Compressed_${media.displayName}")
                        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/PhotoSorter/Compressed")
                        put(MediaStore.MediaColumns.DATE_ADDED, media.dateSeconds)
                        put(MediaStore.MediaColumns.DATE_MODIFIED, media.dateSeconds)
                        put("datetaken", media.dateTakenMs)
                    }
                    val newUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv)
                    if (newUri != null) {
                        outFile.inputStream().use { input ->
                            resolver.openOutputStream(newUri)?.use { output -> input.copyTo(output) }
                        }
                        val savedBytes = (media.sizeBytes - outFile.length()).coerceAtLeast(0L)
                        outFile.delete()
                        onResult(true, "Saved compressed video (${formatSize(savedBytes)} smaller)!")
                    } else {
                        outFile.delete()
                        onResult(false, "Could not save compressed file.")
                    }
                } catch (e: Exception) {
                    outFile.delete()
                    onResult(false, "Error: ${e.localizedMessage}")
                }
            }

            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                outFile.delete()
                onResult(false, "Compression failed: ${exportException.localizedMessage}")
            }
        })
        .build()

    transformer.start(MediaItem.fromUri(media.uri), outFile.absolutePath)
}

fun loadSmallBitmap(context: Context, uri: Uri, size: Int): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.contentResolver.loadThumbnail(uri, Size(size, size), null)
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inSampleSize = 6 }
                BitmapFactory.decodeStream(stream, null, opts)
            }
        }
    } catch (_: Exception) {
        null
    }
}

fun computeDHash(context: Context, uri: Uri): Long? {
    val bmp = loadSmallBitmap(context, uri, 64) ?: return null
    val scaled = Bitmap.createScaledBitmap(bmp, 9, 8, true)
    var hash = 0L
    var bit = 0
    for (y in 0 until 8) {
        for (x in 0 until 8) {
            val left = scaled.getPixel(x, y)
            val right = scaled.getPixel(x + 1, y)
            val lGray = (((left shr 16) and 0xFF) * 30 + ((left shr 8) and 0xFF) * 59 + (left and 0xFF) * 11) / 100
            val rGray = (((right shr 16) and 0xFF) * 30 + ((right shr 8) and 0xFF) * 59 + (right and 0xFF) * 11) / 100
            if (lGray > rGray) hash = hash or (1L shl bit)
            bit++
        }
    }
    if (scaled != bmp) scaled.recycle()
    bmp.recycle()
    return hash
}

fun computeBlurScore(context: Context, uri: Uri): Double? {
    val bmp = loadSmallBitmap(context, uri, 128) ?: return null
    val w = bmp.width
    val h = bmp.height
    if (w < 3 || h < 3) return null
    val gray = IntArray(w * h)
    val pixels = IntArray(w * h)
    bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    for (i in pixels.indices) {
        val p = pixels[i]
        gray[i] = (((p shr 16) and 0xFF) * 30 + ((p shr 8) and 0xFF) * 59 + (p and 0xFF) * 11) / 100
    }
    var sum = 0.0
    var sumSq = 0.0
    var count = 0
    for (y in 1 until h - 1) {
        for (x in 1 until w - 1) {
            val idx = y * w + x
            val lap = (-gray[idx - w] - gray[idx - 1] + 4 * gray[idx] - gray[idx + 1] - gray[idx + w]).toDouble()
            sum += lap
            sumSq += lap * lap
            count++
        }
    }
    bmp.recycle()
    if (count == 0) return null
    val mean = sum / count
    return (sumSq / count) - (mean * mean)
}

suspend fun hasSignificantTextMLKit(context: Context, uri: Uri): Boolean {
    val bmp = loadSmallBitmap(context, uri, 320) ?: return false
    return suspendCancellableCoroutine { cont ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val image = InputImage.fromBitmap(bmp, 0)
        recognizer.process(image)
            .addOnSuccessListener { result ->
                bmp.recycle()
                recognizer.close()
                if (cont.isActive) cont.resume(result.text.trim().length >= 30)
            }
            .addOnFailureListener {
                bmp.recycle()
                recognizer.close()
                if (cont.isActive) cont.resume(false)
            }
    }
}

suspend fun hasFacesMLKit(context: Context, uri: Uri): Boolean {
    val bmp = loadSmallBitmap(context, uri, 320) ?: return false
    return suspendCancellableCoroutine { cont ->
        val opts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()
        val detector = FaceDetection.getClient(opts)
        val image = InputImage.fromBitmap(bmp, 0)
        detector.process(image)
            .addOnSuccessListener { faces ->
                bmp.recycle()
                detector.close()
                if (cont.isActive) cont.resume(faces.isNotEmpty())
            }
            .addOnFailureListener {
                bmp.recycle()
                detector.close()
                if (cont.isActive) cont.resume(false)
            }
    }
}

// ---------------- MEDIA3 EXOPLAYER VIEWER (3 GB SAFE) ---------------- //

@OptIn(UnstableApi::class)
@Composable
fun MediaViewer(
    media: MediaData,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    initialMuted: Boolean = true,
    showVideoControls: Boolean = true
) {
    if (media.isVideo) {
        val context = LocalContext.current
        var isMuted by remember(media.uri) { mutableStateOf(initialMuted) }
        var isFastSpeed by remember(media.uri) { mutableStateOf(false) }
        var currentPosMs by remember(media.uri) { mutableStateOf(0L) }
        var durationMs by remember(media.uri) { mutableStateOf(1L) }
        var playerFailed by remember(media.uri) { mutableStateOf(false) }

        val exoPlayer = remember(media.uri) {
            ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        playerFailed = true
                    }
                })
                try {
                    setMediaItem(MediaItem.fromUri(media.uri))
                    repeatMode = Player.REPEAT_MODE_ONE
                    volume = if (initialMuted) 0f else 1f
                    prepare()
                    playWhenReady = true
                } catch (_: Exception) {
                    playerFailed = true
                }
            }
        }

        DisposableEffect(exoPlayer) {
            onDispose {
                try {
                    exoPlayer.release()
                } catch (_: Exception) {
                }
            }
        }

        LaunchedEffect(exoPlayer, playerFailed) {
            while (!playerFailed) {
                currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                if (exoPlayer.duration > 0L) durationMs = exoPlayer.duration
                delay(250)
            }
        }

        Box(modifier = modifier.background(Color.Black)) {
            if (playerFailed) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        media.displayName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${formatSize(media.sizeBytes)} • Preview unavailable, swipe to sort",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    },
                    update = { view -> view.player = exoPlayer },
                    modifier = Modifier.fillMaxSize()
                )

                if (showVideoControls) {
                    Row(
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.size(34.dp).clickable {
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                    contentDescription = "Mute",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Surface(
                            color = if (isFastSpeed) StudioIndigo else Color.Black.copy(alpha = 0.6f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.height(34.dp).clickable {
                                isFastSpeed = !isFastSpeed
                                exoPlayer.playbackParameters = PlaybackParameters(if (isFastSpeed) 2f else 1f)
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(if (isFastSpeed) "2x" else "1x", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Slider(
                            value = (currentPosMs.toFloat() / durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction ->
                                val target = (fraction * durationMs).toLong()
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                            },
                            modifier = Modifier.height(22.dp)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatDurationMs(currentPosMs), color = Color.White, fontSize = 10.sp)
                            Text(formatDurationMs(durationMs), color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    } else {
        AsyncImage(
            model = media.uri,
            contentDescription = media.displayName,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

// ---------------- SORTED PICS & VIDEOS BROWSER SCREEN ---------------- //

@Composable
private fun SortedFoldersScreen(
    onBackToStart: () -> Unit,
    onResortFolder: (String, List<MediaData>) -> Unit
) {
    val context = LocalContext.current
    var folders by remember { mutableStateOf<List<SortedFolderGroup>>(emptyList()) }
    var selectedFolder by remember { mutableStateOf<SortedFolderGroup?>(null) }
    var previewMedia by remember { mutableStateOf<MediaData?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            folders = loadSortedFolderGroups(context)
        }
        isLoading = false
    }

    if (previewMedia != null) {
        Dialog(
            onDismissRequest = { previewMedia = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                MediaViewer(
                    media = previewMedia!!,
                    contentScale = ContentScale.Fit,
                    initialMuted = false,
                    showVideoControls = true,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { previewMedia = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(42.dp).clickable {
                        if (selectedFolder != null) selectedFolder = null else onBackToStart()
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = selectedFolder?.folderName ?: "Sorted Gallery",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedFolder != null) {
                            "${selectedFolder!!.items.size} items • ${formatSize(selectedFolder!!.totalBytes)}"
                        } else {
                            "${folders.size} organized folders"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (selectedFolder != null && selectedFolder!!.items.isNotEmpty()) {
                Button(
                    onClick = {
                        val target = selectedFolder!!
                        onResortFolder(target.folderName, target.items)
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Re-sort", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Re-sort", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (selectedFolder == null) {
            if (folders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PermMedia, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("No sorted folders yet", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Swipe media into folders to browse them here.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(folders, key = { it.folderName }) { folder ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedFolder = folder },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(144.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    folder.items.firstOrNull()?.let { cover ->
                                        AsyncImage(
                                            model = cover.uri,
                                            contentDescription = folder.folderName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                                )
                                            )
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                    ) {
                                        Text(
                                            "${folder.items.size}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            folder.folderName,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            formatSize(folder.totalBytes),
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val itemsInFolder = selectedFolder!!.items
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(itemsInFolder, key = { it.id }) { item ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { previewMedia = item }
                    ) {
                        AsyncImage(
                            model = item.uri,
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (item.isVideo) {
                            Icon(
                                Icons.Default.PlayCircleFilled,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier.align(Alignment.Center).size(30.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- SKIPPED PICS & VIDEOS BROWSER SCREEN ---------------- //

@Composable
private fun SkippedMediaScreen(
    db: PhotoSorterDatabase,
    onBackToStart: () -> Unit,
    onSortSkipped: (List<MediaData>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var skippedMedia by remember { mutableStateOf<List<MediaData>>(emptyList()) }
    var previewMedia by remember { mutableStateOf<MediaData?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        skippedMedia = loadSkippedMedia(context, db)
        isLoading = false
    }

    if (previewMedia != null) {
        val current = previewMedia!!
        Dialog(
            onDismissRequest = { previewMedia = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                MediaViewer(
                    media = current,
                    contentScale = ContentScale.Fit,
                    initialMuted = false,
                    showVideoControls = true,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                db.decisionDao().deleteByIdAndStatus(current.id, "SKIPPED")
                                db.decisionDao().deleteByIdAndStatus(current.id, "SEEN")
                            }
                            skippedMedia = skippedMedia.filter { it.id != current.id }
                            previewMedia = null
                            Toast.makeText(context, "Restored to main sorting queue", Toast.LENGTH_SHORT).show()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioIndigo)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore to Queue", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = { previewMedia = null },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(42.dp).clickable { onBackToStart() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Skipped Pics & Videos",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${skippedMedia.size} items • ${formatSize(skippedMedia.sumOf { it.sizeBytes })}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (skippedMedia.isNotEmpty()) {
                Button(
                    onClick = { onSortSkipped(skippedMedia) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Sort All", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sort All", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (skippedMedia.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.SkipNext, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("No skipped pics or videos", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Swipe up on any photo or video while sorting to see it here.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(skippedMedia, key = { it.id }) { item ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { previewMedia = item }
                    ) {
                        AsyncImage(
                            model = item.uri,
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (item.isVideo) {
                            Icon(
                                Icons.Default.PlayCircleFilled,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier.align(Alignment.Center).size(30.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- START SCREEN (STUDIO BENTO LAYOUT) ---------------- //

@Composable
fun StartScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onPermissionGranted: () -> Unit,
    onOpenSortedBrowser: () -> Unit,
    onOpenSkippedBrowser: () -> Unit,
    onQuickCleanSelected: (String, List<MediaData>) -> Unit,
    sharedPreferences: SharedPreferences,
    db: PhotoSorterDatabase
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var excludedFolders by remember {
        mutableStateOf(sharedPreferences.getStringSet("excluded_folders", emptySet())?.toSet() ?: emptySet())
    }
    var excludeDownloads by remember {
        mutableStateOf(sharedPreferences.getBoolean("exclude_downloads", false))
    }
    var excludeWhatsApp by remember {
        mutableStateOf(sharedPreferences.getBoolean("exclude_whatsapp", false))
    }
    var showExcludeDialog by remember { mutableStateOf(false) }

    var useDcimRoot by remember {
        mutableStateOf(sharedPreferences.getBoolean("use_dcim_root", false))
    }
    var showStorageHelpDialog by remember { mutableStateOf(false) }

    var permanentDeleteEnabled by remember {
        mutableStateOf(sharedPreferences.getBoolean("permanent_delete_enabled", false))
    }

    var expireDays by remember { mutableStateOf(sharedPreferences.getInt("screenshot_expire_days", 7)) }
    var expiredScreenshots by remember { mutableStateOf<List<MediaData>>(emptyList()) }
    var allUnsortedMedia by remember { mutableStateOf<List<MediaData>>(emptyList()) }
    var isScanningBlur by remember { mutableStateOf(false) }
    var totalSortedCount by remember { mutableStateOf(0) }
    var skippedMediaCount by remember { mutableStateOf(0) }

    val spaceSavedBytes = sharedPreferences.getLong("space_saved", 0L)
    val dailyStreak = sharedPreferences.getInt("daily_streak", 0)

    LaunchedEffect(expireDays, excludedFolders, excludeDownloads, excludeWhatsApp) {
        withContext(Dispatchers.IO) {
            totalSortedCount = db.decisionDao().countByStatus("SEEN")
            if (hasStoragePermission(context)) {
                val processedIds = getAllProcessedIds(db)
                val all = loadAllMedia(context, processedIds, excludedFolders, excludeDownloads, excludeWhatsApp)
                allUnsortedMedia = all
                skippedMediaCount = loadSkippedMedia(context, db).size
                sharedPreferences.edit().putInt("unsorted_count", all.size).apply()
                PhotoSorterWidget.refreshAll(context)
                val cutoffMs = System.currentTimeMillis() - (expireDays * 24L * 60L * 60L * 1000L)
                expiredScreenshots = all.filter {
                    (it.bucketName.contains("Screenshot", ignoreCase = true) ||
                            it.displayName.contains("Screenshot", ignoreCase = true)) &&
                            it.dateTakenMs < cutoffMs
                }
            }
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            val pathPart = Uri.decode(uri.toString()).substringAfter("tree/", "").substringAfter(":", "")
            if (pathPart.isNotBlank()) {
                val newExcluded = excludedFolders + pathPart
                excludedFolders = newExcluded
                sharedPreferences.edit().putStringSet("excluded_folders", newExcluded).apply()
            }
        }
    }
    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
            onPermissionGranted()
        }
    }
    val standardPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions.values.all { it }) onPermissionGranted()
    }

    // EXCLUDE FOLDERS DIALOG
    if (showExcludeDialog) {
        AlertDialog(
            onDismissRequest = { showExcludeDialog = false },
            title = { Text("Exclude Folders", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Hide noisy folders from your sorting queue:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Downloads", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Skip /Download folder", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = excludeDownloads,
                                onCheckedChange = {
                                    excludeDownloads = it
                                    sharedPreferences.edit().putBoolean("exclude_downloads", it).apply()
                                }
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Skip WhatsApp Images & Video", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = excludeWhatsApp,
                                onCheckedChange = {
                                    excludeWhatsApp = it
                                    sharedPreferences.edit().putBoolean("exclude_whatsapp", it).apply()
                                }
                            )
                        }
                    }

                    if (excludedFolders.isNotEmpty()) {
                        Text("Custom Excluded:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        LazyColumn(modifier = Modifier.heightIn(max = 110.dp)) {
                            items(excludedFolders.toList()) { folder ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(folder, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = StudioRose,
                                        modifier = Modifier.size(16.dp).clickable {
                                            val updated = excludedFolders - folder
                                            excludedFolders = updated
                                            sharedPreferences.edit().putStringSet("excluded_folders", updated).apply()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            showExcludeDialog = false
                            folderPickerLauncher.launch(null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add other folders", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExcludeDialog = false }) { Text("Done", fontWeight = FontWeight.Bold) }
            }
        )
    }

    // BACKUP STATUS BREAKDOWN DIALOG
    if (showStorageHelpDialog) {
        AlertDialog(
            onDismissRequest = { showStorageHelpDialog = false },
            title = { Text("Cloud Backup Behavior", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = StudioEmerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Will Back Up", fontWeight = FontWeight.Bold, color = StudioEmerald, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (useDcimRoot) "All sorted folders (Good, Work & custom folders) inside DCIM/PhotoSorter/ auto-upload to Google Photos."
                                else "Only sorted folders inside Pictures/PhotoSorter/ that you explicitly toggle ON in Google Photos.",
                                fontSize = 12.sp
                            )
                        }
                    }
                    Surface(
                        color = StudioRose.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Will NOT Back Up", fontWeight = FontWeight.Bold, color = StudioRose, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (useDcimRoot) "Trash / Delete items, Skipped items, and Excluded folders."
                                else "Folders left off in Google Photos, Trash / Delete items, and Excluded folders.",
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showStorageHelpDialog = false }) { Text("Got it", fontWeight = FontWeight.Bold) } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 46.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // TOP EDITORIAL HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "PhotoSorter",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            "STUDIO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    "Offline gallery organizer & declutter engine",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(42.dp).clickable { onToggleDarkMode() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // HERO ACTION CARD: START SORTING
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(StudioIndigo, StudioViolet)
                    )
                )
                .clickable {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (Environment.isExternalStorageManager()) onPermissionGranted()
                        else {
                            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                            intent.data = Uri.fromParts("package", context.packageName, null)
                            settingsLauncher.launch(intent)
                        }
                    } else {
                        if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                            onPermissionGranted()
                        } else {
                            standardPermissionLauncher.launch(
                                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            )
                        }
                    }
                }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = if (allUnsortedMedia.isNotEmpty()) "${allUnsortedMedia.size} items ready" else "Gallery ready",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Start Sorting",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Swipe through timeline, smart queues & bursts",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "Start",
                            tint = StudioIndigo,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // SORTED PICS & VIDEOS CARD (DIRECTLY BELOW START SORTING)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                    if (hasStoragePermission(context)) onOpenSortedBrowser()
                    else Toast.makeText(context, "Grant storage permission first", Toast.LENGTH_SHORT).show()
                },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PermMedia, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Sorted Pics & Videos", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Browse sorted folders & re-sort anytime", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // SKIPPED PICS & VIDEOS CARD (DIRECTLY BELOW SORTED PICS & VIDEOS)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                    if (hasStoragePermission(context)) onOpenSkippedBrowser()
                    else Toast.makeText(context, "Grant storage permission first", Toast.LENGTH_SHORT).show()
                },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioAmber.copy(alpha = 0.14f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.SkipNext, contentDescription = null, tint = StudioAmber, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Skipped Pics & Videos", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (skippedMediaCount > 0) "$skippedMediaCount skipped item(s) • Review or sort"
                            else "View & sort items you swiped up to skip",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (skippedMediaCount > 0) {
                        Surface(
                            color = StudioAmber.copy(alpha = 0.15f),
                            shape = CircleShape
                        ) {
                            Text(
                                "$skippedMediaCount",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StudioAmber,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 3-COLUMN BENTO STATS ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.SdStorage,
                accent = StudioEmerald,
                value = formatSize(spaceSavedBytes),
                label = "Freed Up"
            )
            StatBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.CheckCircle,
                accent = StudioIndigo,
                value = "$totalSortedCount",
                label = "Sorted"
            )
            StatBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.LocalFireDepartment,
                accent = StudioAmber,
                value = "${dailyStreak}d",
                label = "Streak"
            )
        }

        // SECTION: QUICK CLEAN TOOLS
        Text(
            "SMART CLEAN",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
        )

        // 1. AUTO-EXPIRE SCREENSHOTS CARD (WITH 7D, 15D, 30D, 60D)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(enabled = expiredScreenshots.isNotEmpty()) {
                    onQuickCleanSelected("Expired Screenshots (${expireDays}d+)", expiredScreenshots)
                },
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StudioAmber.copy(alpha = 0.14f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AutoDelete, contentDescription = null, tint = StudioAmber, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Auto-Expire Screenshots", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (expiredScreenshots.isNotEmpty()) {
                                    "${expiredScreenshots.size} older than ${expireDays}d • Tap to clean"
                                } else {
                                    "Clean screenshots older than $expireDays days"
                                },
                                fontSize = 12.sp,
                                color = if (expiredScreenshots.isNotEmpty()) StudioRose else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 15, 30, 60).forEach { days ->
                        val selected = expireDays == days
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape,
                            modifier = Modifier.clickable {
                                expireDays = days
                                sharedPreferences.edit().putInt("screenshot_expire_days", days).apply()
                            }
                        ) {
                            Text(
                                "${days}d",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 2. BLUR PHOTOS SORT CARD (BELOW AUTO-EXPIRE SCREENSHOTS)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(enabled = !isScanningBlur) {
                    if (!hasStoragePermission(context)) {
                        Toast.makeText(context, "Grant storage permission first", Toast.LENGTH_SHORT).show()
                        return@clickable
                    }
                    scope.launch {
                        isScanningBlur = true
                        val blurry = withContext(Dispatchers.IO) {
                            allUnsortedMedia.filter { !it.isVideo }.take(220).mapNotNull { m ->
                                val score = computeBlurScore(context, m.uri)
                                if (score != null && score in 8.0..85.0) m to score else null
                            }.sortedBy { it.second }.map { it.first }
                        }
                        isScanningBlur = false
                        if (blurry.isEmpty()) {
                            Toast.makeText(context, "No blurry photos found!", Toast.LENGTH_SHORT).show()
                        } else {
                            onQuickCleanSelected("Blurry Photos", blurry)
                        }
                    }
                },
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioViolet.copy(alpha = 0.14f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.BlurOn, contentDescription = null, tint = StudioViolet, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Blur Photos Sort", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (isScanningBlur) "Analyzing sharpness across recent photos..."
                            else "Surface out-of-focus & motion-blurred shots",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isScanningBlur) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // SECTION: STORAGE & PREFERENCES (GROUPED STUDIO CONTAINER)
        Text(
            "STORAGE & RULES",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                // Row 1: Exclude Folders
                val activeExclusions = (if (excludeDownloads) 1 else 0) + (if (excludeWhatsApp) 1 else 0) + excludedFolders.size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showExcludeDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.FolderOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Exclude Folders", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (activeExclusions > 0) "$activeExclusions source(s) hidden from queue"
                                else "Toggle Downloads, WhatsApp or custom folders",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Row 2: Save to Pictures / DCIM + Backup Info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStorageHelpDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (useDcimRoot) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = if (useDcimRoot) StudioEmerald else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            if (useDcimRoot) "Save to DCIM/" else "Save to Pictures/",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showStorageHelpDialog = true }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.HelpOutline, contentDescription = "Backup Details", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = useDcimRoot,
                            onCheckedChange = {
                                useDcimRoot = it
                                sharedPreferences.edit().putBoolean("use_dcim_root", it).apply()
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = StudioEmerald.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (useDcimRoot) "Backs up: All sorted" else "Backs up: Selected folders",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = StudioRose.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "No backup: Trash & Excluded",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioRose,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Row 3: Permanent Delete Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = if (permanentDeleteEnabled) StudioRose else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Permanent Delete",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (permanentDeleteEnabled) StudioRose else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            if (permanentDeleteEnabled) "Adds 'Permanent Delete' inside Review Trash"
                            else "Moves deleted items to 30-day Trash only",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = permanentDeleteEnabled,
                        onCheckedChange = {
                            permanentDeleteEnabled = it
                            sharedPreferences.edit().putBoolean("permanent_delete_enabled", it).apply()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBentoTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    accent: Color,
    value: String,
    label: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ---------------- TIMELINE & OFFLINE ML KIT SMART QUEUES ---------------- //

@Composable
fun TimelineScreen(
    sharedPreferences: SharedPreferences,
    db: PhotoSorterDatabase,
    onBackToStart: () -> Unit,
    onGroupSelected: (String, List<MediaData>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentGrouping by remember { mutableStateOf(GroupingType.Month) }
    var allMedia by remember { mutableStateOf<List<MediaData>>(emptyList()) }
    var decideLaterIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var isLoading by remember { mutableStateOf(true) }
    var isScanningSmart by remember { mutableStateOf(false) }
    var smartScanStatus by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val processedIds = getAllProcessedIds(db)
            decideLaterIds = db.decisionDao().getIdsByStatus("LATER").toSet()
            val excluded = sharedPreferences.getStringSet("excluded_folders", emptySet())?.toSet() ?: emptySet()
            val excludeDownloads = sharedPreferences.getBoolean("exclude_downloads", false)
            val excludeWhatsApp = sharedPreferences.getBoolean("exclude_whatsapp", false)
            allMedia = loadAllMedia(context, processedIds, excluded, excludeDownloads, excludeWhatsApp)
            sharedPreferences.edit().putInt("unsorted_count", allMedia.size).apply()
            PhotoSorterWidget.refreshAll(context)
        }
        isLoading = false
    }

    val groupedMedia = remember(allMedia, currentGrouping) {
        allMedia.groupBy { media ->
            val zdt = Instant.ofEpochMilli(media.dateTakenMs).atZone(ZoneId.systemDefault())
            when (currentGrouping) {
                GroupingType.Month -> zdt.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                GroupingType.Year -> zdt.format(DateTimeFormatter.ofPattern("yyyy"))
                GroupingType.Week -> "Week of " + zdt.with(DayOfWeek.MONDAY).format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Timeline", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
                Text("${allMedia.size} unsorted items", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.clickable { onBackToStart() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Home", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        if (!isLoading && allMedia.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                item {
                    SmartQueuePill(Icons.Default.Shuffle, "Random 50") {
                        onGroupSelected("Random 50", allMedia.shuffled().take(50))
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.CalendarToday, "On This Day") {
                        val today = LocalDate.now()
                        val onThisDay = allMedia.filter {
                            val d = Instant.ofEpochMilli(it.dateTakenMs).atZone(ZoneId.systemDefault()).toLocalDate()
                            d.month == today.month && d.dayOfMonth == today.dayOfMonth
                        }
                        if (onThisDay.isEmpty()) Toast.makeText(context, "No photos from this date!", Toast.LENGTH_SHORT).show()
                        else onGroupSelected("On This Day", onThisDay)
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.Storage, "Largest") {
                        onGroupSelected("Largest Files", allMedia.sortedByDescending { it.sizeBytes }.take(50))
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.Movie, "Videos") {
                        val vids = allMedia.filter { it.isVideo }.sortedByDescending { it.sizeBytes }
                        if (vids.isEmpty()) Toast.makeText(context, "No videos left!", Toast.LENGTH_SHORT).show()
                        else onGroupSelected("Videos Only", vids)
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.Screenshot, "Screenshots") {
                        val shots = allMedia.filter {
                            it.bucketName.contains("Screenshot", ignoreCase = true) ||
                                    it.displayName.contains("Screenshot", ignoreCase = true)
                        }
                        if (shots.isEmpty()) Toast.makeText(context, "No screenshots found!", Toast.LENGTH_SHORT).show()
                        else onGroupSelected("Screenshots", shots)
                    }
                }
                if (decideLaterIds.isNotEmpty()) {
                    item {
                        SmartQueuePill(Icons.Default.Bookmark, "Later (${decideLaterIds.size})") {
                            val later = allMedia.filter { decideLaterIds.contains(it.id) }
                            if (later.isEmpty()) Toast.makeText(context, "Decide Later queue is empty!", Toast.LENGTH_SHORT).show()
                            else onGroupSelected("Decide Later", later)
                        }
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.AutoFixHigh, "Duplicates") {
                        scope.launch {
                            isScanningSmart = true
                            smartScanStatus = "Scanning duplicates & bursts..."
                            val dupes = withContext(Dispatchers.IO) {
                                val images = allMedia.filter { !it.isVideo }.take(250)
                                val hashes = images.mapNotNull { m -> computeDHash(context, m.uri)?.let { m to it } }
                                val matched = linkedSetOf<MediaData>()
                                for (i in hashes.indices) {
                                    for (j in i + 1 until hashes.size) {
                                        if ((hashes[i].second xor hashes[j].second).countOneBits() <= 8) {
                                            matched.add(hashes[i].first)
                                            matched.add(hashes[j].first)
                                        }
                                    }
                                }
                                matched.toList()
                            }
                            isScanningSmart = false
                            if (dupes.isEmpty()) Toast.makeText(context, "No duplicates or bursts found!", Toast.LENGTH_SHORT).show()
                            else onGroupSelected("Duplicates & Bursts", dupes)
                        }
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.BlurOn, "Blurry") {
                        scope.launch {
                            isScanningSmart = true
                            smartScanStatus = "Scanning blurry photos..."
                            val blurry = withContext(Dispatchers.IO) {
                                allMedia.filter { !it.isVideo }.take(200).mapNotNull { m ->
                                    val score = computeBlurScore(context, m.uri)
                                    if (score != null && score in 8.0..85.0) m to score else null
                                }.sortedBy { it.second }.map { it.first }
                            }
                            isScanningSmart = false
                            if (blurry.isEmpty()) Toast.makeText(context, "No blurry photos found!", Toast.LENGTH_SHORT).show()
                            else onGroupSelected("Likely Blurry", blurry)
                        }
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.DocumentScanner, "Receipts/Docs") {
                        scope.launch {
                            isScanningSmart = true
                            smartScanStatus = "ML Kit scanning receipts & docs..."
                            val docs = withContext(Dispatchers.IO) {
                                allMedia.filter { !it.isVideo }.take(120).filter { hasSignificantTextMLKit(context, it.uri) }
                            }
                            isScanningSmart = false
                            if (docs.isEmpty()) Toast.makeText(context, "No text-heavy receipts/docs found!", Toast.LENGTH_SHORT).show()
                            else onGroupSelected("Receipts & Docs", docs)
                        }
                    }
                }
                item {
                    SmartQueuePill(Icons.Default.Face, "Faces") {
                        scope.launch {
                            isScanningSmart = true
                            smartScanStatus = "ML Kit finding photos with faces..."
                            val people = withContext(Dispatchers.IO) {
                                allMedia.filter { !it.isVideo }.take(120).filter { hasFacesMLKit(context, it.uri) }
                            }
                            isScanningSmart = false
                            if (people.isEmpty()) Toast.makeText(context, "No faces detected in recent batch!", Toast.LENGTH_SHORT).show()
                            else onGroupSelected("People & Faces", people)
                        }
                    }
                }
            }
        }

        // SEGMENTED GROUPING BAR
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                GroupingType.values().forEach { type ->
                    val isSelected = currentGrouping == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { currentGrouping = type }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            type.name,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        if (isLoading || isScanningSmart) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    if (isScanningSmart) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(smartScanStatus, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        } else if (allMedia.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("All caught up!", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(groupedMedia.entries.toList()) { (groupName, mediaItems) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onGroupSelected(groupName, mediaItems) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(groupName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                                    Text(
                                        "${mediaItems.size}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartQueuePill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

// ---------------- SORTING SCREEN (FULL-CANVAS STUDIO DECK, 3 GB SAFE) ---------------- //

@kotlin.OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SortingScreen(
    groupName: String,
    initialMedia: List<MediaData>,
    sharedPreferences: SharedPreferences,
    db: PhotoSorterDatabase,
    onBackToTimeline: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val useDcimRoot = remember { sharedPreferences.getBoolean("use_dcim_root", false) }
    val permanentDeleteEnabled = remember { sharedPreferences.getBoolean("permanent_delete_enabled", false) }

    var leftCategories by remember {
        mutableStateOf(sharedPreferences.getString("left_categories_csv", "Good,Bad")!!.split(",").filter { it.isNotBlank() })
    }
    var rightCategories by remember {
        mutableStateOf(sharedPreferences.getString("right_categories_csv", "Work,Delete")!!.split(",").filter { it.isNotBlank() })
    }
    var inactiveCategories by remember {
        mutableStateOf(sharedPreferences.getString("inactive_cats_csv", "")!!.split(",").filter { it.isNotBlank() })
    }
    var folderStyleVersion by remember { mutableStateOf(0) }
    var decideLaterIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    LaunchedEffect(Unit) {
        decideLaterIds = withContext(Dispatchers.IO) { db.decisionDao().getIdsByStatus("LATER").toSet() }
    }

    var mediaList by remember { mutableStateOf(initialMedia) }
    var isGridView by remember { mutableStateOf(false) }
    var selectedGridIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var isCompressingVideo by remember { mutableStateOf(false) }
    var isMovingLargeFile by remember { mutableStateOf(false) }

    var undoStack by remember { mutableStateOf<List<UndoAction>>(emptyList()) }
    var stagedTrash by remember { mutableStateOf<List<MediaData>>(emptyList()) }
    var stagedMovedOriginals by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var showPermanentDeleteConfirm by remember { mutableStateOf(false) }

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var isAnimatingOut by remember { mutableStateOf(false) }

    var isZoomedIn by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showTrashReview by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }
    var editTargetSide by remember { mutableStateOf("") }
    var editTargetIndex by remember { mutableStateOf(0) }
    var editOriginalName by remember { mutableStateOf("") }
    var editNewName by remember { mutableStateOf("") }
    var editSelectedColor by remember { mutableStateOf(FOLDER_PRESET_COLORS.first()) }
    var editSelectedIconKey by remember { mutableStateOf("Folder") }
    var showCollectionDialog by remember { mutableStateOf(false) }
    var showSwapDialog by remember { mutableStateOf(false) }
    var swapTargetSide by remember { mutableStateOf("") }
    var pendingCategoryToPlace by remember { mutableStateOf("") }

    val totalPhotos = initialMedia.size
    val currentPhotoNumber = (totalPhotos - mediaList.size + 1).coerceAtMost(totalPhotos.coerceAtLeast(1))

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidthDp = configuration.screenWidthDp.dp
    val screenHeightDp = configuration.screenHeightDp.dp
    val screenWidthPx = with(density) { screenWidthDp.toPx() }
    val screenHeightPx = with(density) { screenHeightDp.toPx() }

    val cardWidth = (screenWidthDp - 156.dp).coerceIn(220.dp, 340.dp)
    val cardHeight = (screenHeightDp * 0.56f).coerceIn(330.dp, 500.dp)

    val trashRequestLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val freed = stagedTrash.sumOf { it.sizeBytes }
            val currentSaved = sharedPreferences.getLong("space_saved", 0L)
            sharedPreferences.edit().putLong("space_saved", currentSaved + freed).apply()
            stagedTrash = emptyList()
            showTrashReview = false
            Toast.makeText(context, "Moved to 30-day Trash (${formatSize(freed)} freed)", Toast.LENGTH_SHORT).show()
        }
    }

    val permanentDeleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val freed = stagedTrash.sumOf { it.sizeBytes }
            val currentSaved = sharedPreferences.getLong("space_saved", 0L)
            sharedPreferences.edit().putLong("space_saved", currentSaved + freed).apply()
            stagedTrash = emptyList()
            showTrashReview = false
            Toast.makeText(context, "Permanently deleted (${formatSize(freed)} freed)", Toast.LENGTH_SHORT).show()
        }
    }

    val favoriteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && mediaList.isNotEmpty()) {
            val first = mediaList.first()
            mediaList = listOf(first.copy(isFavorite = !first.isFavorite)) + mediaList.drop(1)
        }
    }

    val finalizeMovedOriginals: () -> Unit = {
        val toDelete = stagedMovedOriginals.toList()
        stagedMovedOriginals = emptyList()
        if (toDelete.isNotEmpty()) {
            scope.launch(Dispatchers.IO) {
                toDelete.forEach { uri ->
                    try { context.contentResolver.delete(uri, null, null) } catch (_: Exception) {}
                }
            }
        }
    }

    val commitTrashBatch = {
        if (stagedTrash.isNotEmpty()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    val pendingIntent = MediaStore.createTrashRequest(context.contentResolver, stagedTrash.map { it.uri }, true)
                    trashRequestLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
                } catch (_: Exception) {
                    var freed = 0L
                    stagedTrash.forEach { try { context.contentResolver.delete(it.uri, null, null); freed += it.sizeBytes } catch (_: Exception) {} }
                    sharedPreferences.edit().putLong("space_saved", sharedPreferences.getLong("space_saved", 0L) + freed).apply()
                    stagedTrash = emptyList()
                    showTrashReview = false
                }
            } else {
                var freed = 0L
                stagedTrash.forEach { try { context.contentResolver.delete(it.uri, null, null); freed += it.sizeBytes } catch (_: Exception) {} }
                sharedPreferences.edit().putLong("space_saved", sharedPreferences.getLong("space_saved", 0L) + freed).apply()
                stagedTrash = emptyList()
                showTrashReview = false
            }
        }
    }

    val commitPermanentDeleteBatch = {
        if (stagedTrash.isNotEmpty()) {
            scope.launch {
                val totalBytes = stagedTrash.sumOf { it.sizeBytes }
                val remaining = withContext(Dispatchers.IO) {
                    permanentlyDeleteMediaItems(context, stagedTrash)
                }
                if (remaining.isEmpty()) {
                    sharedPreferences.edit()
                        .putLong("space_saved", sharedPreferences.getLong("space_saved", 0L) + totalBytes)
                        .apply()
                    stagedTrash = emptyList()
                    showTrashReview = false
                    Toast.makeText(context, "Permanently deleted (${formatSize(totalBytes)} freed)", Toast.LENGTH_SHORT).show()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        val pi = MediaStore.createDeleteRequest(context.contentResolver, remaining.map { it.uri })
                        permanentDeleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                    } catch (_: Exception) {
                        Toast.makeText(context, "Could not delete some files", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val markSeenInRoom: (Long) -> Unit = { id ->
        scope.launch(Dispatchers.IO) {
            db.decisionDao().deleteByIdAndStatus(id, "SKIPPED")
            db.decisionDao().upsert(MediaDecisionEntity(id, "SEEN"))
        }
    }

    val markSkippedInRoom: (Long) -> Unit = { id ->
        scope.launch(Dispatchers.IO) {
            db.decisionDao().deleteByIdAndStatus(id, "SEEN")
            db.decisionDao().upsert(MediaDecisionEntity(id, "SKIPPED"))
        }
    }

    val commitSwipeDecision: (MediaData, String?, Boolean, Boolean) -> Unit = { media, category, isSkip, isLater ->
        updateDailyStreak(context, sharedPreferences)
        when {
            isLater -> {
                decideLaterIds = decideLaterIds + media.id
                scope.launch(Dispatchers.IO) { db.decisionDao().upsert(MediaDecisionEntity(media.id, "LATER")) }
                undoStack = undoStack + UndoAction(media, "Later")
                mediaList = mediaList.drop(1)
            }
            isSkip -> {
                markSkippedInRoom(media.id)
                undoStack = undoStack + UndoAction(media, "Skip")
                mediaList = mediaList.drop(1)
            }
            category == "Delete" -> {
                stagedTrash = stagedTrash + media
                markSeenInRoom(media.id)
                undoStack = undoStack + UndoAction(media, "Trash")
                mediaList = mediaList.drop(1)
            }
            category != null -> {
                mediaList = mediaList.drop(1)
                scope.launch {
                    isMovingLargeFile = true
                    val res = moveOrCopyMediaToCategory(context, media, category, useDcimRoot)
                    if (!res.movedDirectly && res.newUri != null) {
                        stagedMovedOriginals = stagedMovedOriginals + media.uri
                    }
                    markSeenInRoom(media.id)
                    undoStack = undoStack + UndoAction(
                        media = media,
                        type = "Move",
                        copiedUri = res.newUri,
                        movedFromPath = if (res.movedDirectly) media.filePath else null,
                        movedToPath = res.destPath
                    )
                    isMovingLargeFile = false
                }
            }
        }
    }

    // FULL-SCREEN ZOOM DIALOG
    if (isZoomedIn && mediaList.isNotEmpty()) {
        Dialog(onDismissRequest = { isZoomedIn = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            var scale by remember { mutableStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ -> scale = (scale * zoom).coerceIn(1f, 5f); offset += pan }
                }
            ) {
                MediaViewer(
                    media = mediaList.first(),
                    contentScale = ContentScale.Fit,
                    initialMuted = false,
                    showVideoControls = true,
                    modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
                )
                IconButton(
                    onClick = { isZoomedIn = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.65f), CircleShape)
                ) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White) }
            }
        }
    }

    // MEDIA DETAILS / COMPRESS SHEET
    if (showInfoSheet && mediaList.isNotEmpty()) {
        val m = mediaList.first()
        val formattedDate = Instant.ofEpochMilli(m.dateTakenMs).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a"))
        ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Text("Media Details", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Name: ${m.displayName}", fontSize = 14.sp)
                Text("Date: $formattedDate", fontSize = 14.sp)
                Text("Size: ${formatSize(m.sizeBytes)}", fontSize = 14.sp)
                Text("Resolution: ${m.width} x ${m.height}", fontSize = 14.sp)
                Text("Folder: ${m.bucketName}", fontSize = 14.sp)
                Text("Path: ${m.filePath}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(14.dp))
                if (m.isVideo) {
                    Button(
                        onClick = {
                            isCompressingVideo = true
                            compressVideoWithMedia3(context, m) { _, msg ->
                                isCompressingVideo = false
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        },
                        enabled = !isCompressingVideo,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Compress, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isCompressingVideo) "Compressing offline..." else "Compress Video (Media3)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = m.mimeType
                                putExtra(Intent.EXTRA_STREAM, m.uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Media"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                    OutlinedButton(
                        onClick = {
                            val editIntent = Intent(Intent.ACTION_EDIT).apply {
                                setDataAndType(m.uri, m.mimeType)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            try { context.startActivity(Intent.createChooser(editIntent, "Edit With")) }
                            catch (_: Exception) { Toast.makeText(context, "No external editor found", Toast.LENGTH_SHORT).show() }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // PERMANENT DELETE CONFIRMATION DIALOG
    if (showPermanentDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showPermanentDeleteConfirm = false },
            title = { Text("Permanently Delete ${stagedTrash.size} Items?", fontWeight = FontWeight.Bold) },
            text = {
                Text("These photos and videos will be erased immediately from your phone and cannot be recovered from Trash.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermanentDeleteConfirm = false
                        commitPermanentDeleteBatch()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioRose)
                ) {
                    Text("Permanent Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermanentDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    // REVIEW TRASH SHEET
    if (showTrashReview) {
        ModalBottomSheet(onDismissRequest = { showTrashReview = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Review Trash (${stagedTrash.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(formatSize(stagedTrash.sumOf { it.sizeBytes }), color = StudioRose, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (stagedTrash.isEmpty()) {
                    Text("No items staged for deletion.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 24.dp))
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.heightIn(max = 300.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(stagedTrash, key = { it.id }) { item ->
                            Box(
                                modifier = Modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).clickable {
                                    stagedTrash = stagedTrash.filter { it.id != item.id }
                                    mediaList = listOf(item) + mediaList
                                    scope.launch(Dispatchers.IO) { db.decisionDao().deleteByIdAndStatus(item.id, "SEEN") }
                                }
                            ) {
                                AsyncImage(model = item.uri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.BottomCenter).padding(4.dp)) {
                                    Text("Tap to Rescue", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { commitTrashBatch() },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioRose),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Move ${stagedTrash.size} Items to 30-Day Trash", fontWeight = FontWeight.Bold)
                    }

                    if (permanentDeleteEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showPermanentDeleteConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioRose),
                            border = BorderStroke(1.dp, StudioRose),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = StudioRose)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Permanent Delete (${stagedTrash.size})", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // FOLDER DIALOGS
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Folder", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = newCategoryName, onValueChange = { newCategoryName = it }, label = { Text("Folder Name") }, singleLine = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            if (newCategoryName.isNotBlank() && !inactiveCategories.contains(newCategoryName)) {
                                inactiveCategories = inactiveCategories + newCategoryName
                                sharedPreferences.edit().putString("inactive_cats_csv", inactiveCategories.joinToString(",")).apply()
                                newCategoryName = ""
                                showAddDialog = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save to Inactive Collection") }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (newCategoryName.isNotBlank()) {
                            if (leftCategories.size < 4) {
                                leftCategories = leftCategories + newCategoryName
                                sharedPreferences.edit().putString("left_categories_csv", leftCategories.joinToString(",")).apply()
                                newCategoryName = ""; showAddDialog = false
                            } else { pendingCategoryToPlace = newCategoryName; swapTargetSide = "Left"; showSwapDialog = true; showAddDialog = false }
                        }
                    }) { Text(if (leftCategories.size < 4) "Left" else "Swap L") }
                    Button(onClick = {
                        if (newCategoryName.isNotBlank()) {
                            if (rightCategories.size < 4) {
                                val nl = rightCategories.toMutableList(); nl.add((nl.size - 1).coerceAtLeast(0), newCategoryName)
                                rightCategories = nl
                                sharedPreferences.edit().putString("right_categories_csv", nl.joinToString(",")).apply()
                                newCategoryName = ""; showAddDialog = false
                            } else { pendingCategoryToPlace = newCategoryName; swapTargetSide = "Right"; showSwapDialog = true; showAddDialog = false }
                        }
                    }) { Text(if (rightCategories.size < 4) "Right" else "Swap R") }
                }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    if (showSwapDialog) {
        AlertDialog(
            onDismissRequest = { showSwapDialog = false },
            title = { Text("Swap '$pendingCategoryToPlace' with:") },
            text = {
                Column {
                    val targets = if (swapTargetSide == "Left") leftCategories else rightCategories
                    targets.forEachIndexed { index, cat ->
                        if (cat != "Delete") {
                            Button(
                                onClick = {
                                    val newInactive = inactiveCategories.toMutableList()
                                    if (!newInactive.contains(cat)) newInactive.add(cat)
                                    newInactive.remove(pendingCategoryToPlace)
                                    inactiveCategories = newInactive
                                    sharedPreferences.edit().putString("inactive_cats_csv", newInactive.joinToString(",")).apply()
                                    if (swapTargetSide == "Left") {
                                        val nl = leftCategories.toMutableList(); nl[index] = pendingCategoryToPlace; leftCategories = nl
                                        sharedPreferences.edit().putString("left_categories_csv", nl.joinToString(",")).apply()
                                    } else {
                                        val nl = rightCategories.toMutableList(); nl[index] = pendingCategoryToPlace; rightCategories = nl
                                        sharedPreferences.edit().putString("right_categories_csv", nl.joinToString(",")).apply()
                                    }
                                    newCategoryName = ""; showSwapDialog = false
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) { Text(cat) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSwapDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCollectionDialog) {
        AlertDialog(
            onDismissRequest = { showCollectionDialog = false },
            title = { Text("Inactive Collection") },
            text = {
                if (inactiveCategories.isEmpty()) Text("No inactive folders yet.")
                else {
                    LazyColumn {
                        items(inactiveCategories) { cat ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(cat, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(onClick = {
                                        pendingCategoryToPlace = cat
                                        if (leftCategories.size < 4) {
                                            leftCategories = leftCategories + cat
                                            inactiveCategories = inactiveCategories.filter { it != cat }
                                            sharedPreferences.edit().putString("left_categories_csv", leftCategories.joinToString(",")).putString("inactive_cats_csv", inactiveCategories.joinToString(",")).apply()
                                            showCollectionDialog = false
                                        } else { swapTargetSide = "Left"; showSwapDialog = true; showCollectionDialog = false }
                                    }) { Text("L") }
                                    Button(onClick = {
                                        pendingCategoryToPlace = cat
                                        if (rightCategories.size < 4) {
                                            val nl = rightCategories.toMutableList(); nl.add((nl.size - 1).coerceAtLeast(0), cat); rightCategories = nl
                                            inactiveCategories = inactiveCategories.filter { it != cat }
                                            sharedPreferences.edit().putString("right_categories_csv", nl.joinToString(",")).putString("inactive_cats_csv", inactiveCategories.joinToString(",")).apply()
                                            showCollectionDialog = false
                                        } else { swapTargetSide = "Right"; showSwapDialog = true; showCollectionDialog = false }
                                    }) { Text("R") }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCollectionDialog = false }) { Text("Close") } }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Customize Folder") },
            text = {
                Column {
                    OutlinedTextField(value = editNewName, onValueChange = { editNewName = it }, label = { Text("Rename Folder") }, singleLine = true)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Accent Color:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FOLDER_PRESET_COLORS) { color ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(if (editSelectedColor == color) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    .clickable { editSelectedColor = color }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Icon:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FOLDER_PRESET_ICONS) { (key, icon) ->
                            val isChosen = editSelectedIconKey == key
                            Surface(
                                shape = CircleShape,
                                color = if (isChosen) editSelectedColor else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(34.dp).clickable { editSelectedIconKey = key }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(icon, contentDescription = key, tint = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Reposition:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Button(onClick = {
                            val list = if (editTargetSide == "Left") leftCategories.toMutableList() else rightCategories.toMutableList()
                            if (editTargetIndex > 0) {
                                val temp = list[editTargetIndex]; list[editTargetIndex] = list[editTargetIndex - 1]; list[editTargetIndex - 1] = temp
                                if (editTargetSide == "Left") { leftCategories = list; sharedPreferences.edit().putString("left_categories_csv", list.joinToString(",")).apply() }
                                else { rightCategories = list; sharedPreferences.edit().putString("right_categories_csv", list.joinToString(",")).apply() }
                            }
                            showEditDialog = false
                        }, enabled = editTargetIndex > 0) { Text("↑") }

                        Button(onClick = {
                            val list = if (editTargetSide == "Left") leftCategories.toMutableList() else rightCategories.toMutableList()
                            if (editTargetIndex < list.size - 1 && !(editTargetSide == "Right" && editTargetIndex == list.size - 2 && list.last() == "Delete")) {
                                val temp = list[editTargetIndex]; list[editTargetIndex] = list[editTargetIndex + 1]; list[editTargetIndex + 1] = temp
                                if (editTargetSide == "Left") { leftCategories = list; sharedPreferences.edit().putString("left_categories_csv", list.joinToString(",")).apply() }
                                else { rightCategories = list; sharedPreferences.edit().putString("right_categories_csv", list.joinToString(",")).apply() }
                            }
                            showEditDialog = false
                        }, enabled = (editTargetSide == "Left" && editTargetIndex < leftCategories.size - 1) || (editTargetSide == "Right" && editTargetIndex < rightCategories.size - 2)) { Text("↓") }

                        Button(onClick = {
                            if (editTargetSide == "Left" && rightCategories.size < 4) {
                                val item = leftCategories[editTargetIndex]
                                leftCategories = leftCategories.filterIndexed { i, _ -> i != editTargetIndex }
                                val rc = rightCategories.toMutableList(); rc.add((rc.size - 1).coerceAtLeast(0), item); rightCategories = rc
                                sharedPreferences.edit().putString("left_categories_csv", leftCategories.joinToString(",")).putString("right_categories_csv", rightCategories.joinToString(",")).apply()
                            } else if (editTargetSide == "Right" && leftCategories.size < 4) {
                                val item = rightCategories[editTargetIndex]
                                rightCategories = rightCategories.filterIndexed { i, _ -> i != editTargetIndex }
                                leftCategories = leftCategories + item
                                sharedPreferences.edit().putString("left_categories_csv", leftCategories.joinToString(",")).putString("right_categories_csv", rightCategories.joinToString(",")).apply()
                            }
                            showEditDialog = false
                        }, enabled = (editTargetSide == "Left" && rightCategories.size < 4) || (editTargetSide == "Right" && leftCategories.size < 4)) { Text("Swap") }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val finalName = if (editNewName.isNotBlank() && editNewName != "Delete") editNewName.trim() else editOriginalName
                    if (editTargetSide == "Left") {
                        val nl = leftCategories.toMutableList(); nl[editTargetIndex] = finalName; leftCategories = nl
                        sharedPreferences.edit().putString("left_categories_csv", nl.joinToString(",")).apply()
                    } else {
                        val nl = rightCategories.toMutableList(); nl[editTargetIndex] = finalName; rightCategories = nl
                        sharedPreferences.edit().putString("right_categories_csv", nl.joinToString(",")).apply()
                    }
                    sharedPreferences.edit()
                        .putInt("folder_color_$finalName", editSelectedColor.toArgb())
                        .putString("folder_icon_$finalName", editSelectedIconKey)
                        .apply()
                    folderStyleVersion++
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }

    // ---------------- MAIN SORTING CANVAS ---------------- //
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {

        // TOP HEADER BAR
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 16.dp, vertical = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(42.dp).clickable { showCollectionDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Menu, contentDescription = "Menu", modifier = Modifier.size(19.dp)) }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(42.dp).clickable { isGridView = !isGridView; selectedGridIds = emptySet() }
                ) {
                    Box(contentAlignment = Alignment.Center) { Icon(if (isGridView) Icons.Default.ViewCarousel else Icons.Default.GridView, contentDescription = "Switch View", modifier = Modifier.size(19.dp)) }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        if (isMovingLargeFile) "Moving large file..." else groupName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isMovingLargeFile) StudioAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (mediaList.isNotEmpty()) "$currentPhotoNumber / $totalPhotos" else "Complete",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = if (stagedTrash.isNotEmpty()) StudioRose.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (stagedTrash.isNotEmpty()) StudioRose.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.height(42.dp).clickable { showTrashReview = true }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Delete, contentDescription = "Trash Review", tint = if (stagedTrash.isNotEmpty()) StudioRose else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        if (stagedTrash.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${stagedTrash.size}", color = StudioRose, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(42.dp).clickable(enabled = !isMovingLargeFile) {
                        finalizeMovedOriginals()
                        if (stagedTrash.isNotEmpty()) showTrashReview = true else onBackToTimeline()
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(19.dp)) }
                }
            }
        }

        if (isGridView) {
            Column(modifier = Modifier.fillMaxSize().padding(top = 104.dp, bottom = 16.dp, start = 14.dp, end = 14.dp)) {
                Text(
                    if (selectedGridIds.isEmpty()) "Tap photos to select for bulk actions" else "${selectedGridIds.size} selected",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
                LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(mediaList, key = { it.id }) { item ->
                        val isSelected = selectedGridIds.contains(item.id)
                        Box(
                            modifier = Modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                                .border(if (isSelected) 3.dp else 0.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { selectedGridIds = if (isSelected) selectedGridIds - item.id else selectedGridIds + item.id },
                                    onLongClick = { selectedGridIds = selectedGridIds + item.id }
                                )
                        ) {
                            AsyncImage(model = item.uri, contentDescription = item.displayName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).background(Color.White, CircleShape))
                        }
                    }
                }
                if (selectedGridIds.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                val toTrash = mediaList.filter { selectedGridIds.contains(it.id) }
                                stagedTrash = stagedTrash + toTrash
                                scope.launch(Dispatchers.IO) { db.decisionDao().upsertAll(toTrash.map { MediaDecisionEntity(it.id, "SEEN") }) }
                                mediaList = mediaList.filterNot { selectedGridIds.contains(it.id) }
                                selectedGridIds = emptySet()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioRose),
                            modifier = Modifier.weight(1f)
                        ) { Text("Stage Trash (${selectedGridIds.size})") }
                        OutlinedButton(
                            onClick = {
                                val toSkip = mediaList.filter { selectedGridIds.contains(it.id) }
                                scope.launch(Dispatchers.IO) {
                                    toSkip.forEach { db.decisionDao().deleteByIdAndStatus(it.id, "SEEN") }
                                    db.decisionDao().upsertAll(toSkip.map { MediaDecisionEntity(it.id, "SKIPPED") })
                                }
                                mediaList = mediaList.filterNot { selectedGridIds.contains(it.id) }
                                selectedGridIds = emptySet()
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Skip / Keep") }
                    }
                }
            }
        } else {
            val normalizedY = offsetY.value + (screenHeightPx / 2f)
            val percentY = (normalizedY / screenHeightPx).coerceIn(0f, 1f)
            var overlayCategory: String? = null
            var isOverlaySkip = false

            if (offsetY.value < -180f && abs(offsetX.value) < 150f) isOverlaySkip = true
            else if (offsetX.value < -80f) overlayCategory = leftCategories[(percentY * leftCategories.size).toInt().coerceIn(0, leftCategories.size - 1)]
            else if (offsetX.value > 80f) overlayCategory = rightCategories[(percentY * rightCategories.size).toInt().coerceIn(0, rightCategories.size - 1)]

            // SLEEK EDGE CATEGORY TABS (LEFT)
            key(folderStyleVersion) {
                Column(
                    modifier = Modifier.fillMaxHeight().align(Alignment.CenterStart).width(72.dp).padding(vertical = 124.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    leftCategories.forEachIndexed { index, category ->
                        val accent = getFolderColor(sharedPreferences, category)
                        val icon = getFolderIcon(sharedPreferences, category)
                        val isTarget = overlayCategory == category && offsetX.value < -80f
                        Surface(
                            color = if (isTarget) accent else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp),
                            border = BorderStroke(1.dp, if (isTarget) accent else MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = if (isTarget) 8.dp else 2.dp,
                            modifier = Modifier.fillMaxWidth().pointerInput(category) {
                                detectTapGestures(onLongPress = {
                                    editTargetSide = "Left"; editTargetIndex = index; editOriginalName = category; editNewName = category
                                    editSelectedColor = accent
                                    editSelectedIconKey = sharedPreferences.getString("folder_icon_$category", "Folder") ?: "Folder"
                                    showEditDialog = true
                                })
                            }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                                Icon(icon, contentDescription = null, tint = if (isTarget) Color.White else accent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTarget) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // SLEEK EDGE CATEGORY TABS (RIGHT)
                Column(
                    modifier = Modifier.fillMaxHeight().align(Alignment.CenterEnd).width(72.dp).padding(vertical = 124.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    rightCategories.forEachIndexed { index, category ->
                        val isDelete = category == "Delete"
                        val accent = getFolderColor(sharedPreferences, category)
                        val icon = getFolderIcon(sharedPreferences, category)
                        val isTarget = overlayCategory == category && offsetX.value > 80f
                        Surface(
                            color = when {
                                isTarget -> accent
                                isDelete -> StudioRose.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp),
                            border = BorderStroke(1.dp, if (isTarget || isDelete) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = if (isTarget) 8.dp else 2.dp,
                            modifier = Modifier.fillMaxWidth().pointerInput(category) {
                                detectTapGestures(onLongPress = {
                                    if (!isDelete) {
                                        editTargetSide = "Right"; editTargetIndex = index; editOriginalName = category; editNewName = category
                                        editSelectedColor = accent
                                        editSelectedIconKey = sharedPreferences.getString("folder_icon_$category", "Folder") ?: "Folder"
                                        showEditDialog = true
                                    }
                                })
                            }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                                Icon(icon, contentDescription = null, tint = if (isTarget) Color.White else accent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTarget) Color.White else if (isDelete) StudioRose else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            if (mediaList.isNotEmpty()) {
                val currentMedia = mediaList.first()
                val nextMedia = mediaList.getOrNull(1)

                val burstCluster = remember(mediaList, groupName) {
                    if (mediaList.size < 2) emptyList()
                    else if (groupName == "Duplicates & Bursts") mediaList.take(5)
                    else {
                        val firstTime = mediaList.first().dateTakenMs
                        val close = mediaList.take(5).filter { abs(it.dateTakenMs - firstTime) <= 10_000L }
                        if (close.size >= 2) close else emptyList()
                    }
                }

                val dragDistance = hypot(offsetX.value, offsetY.value)
                val dragProgress = (dragDistance / 360f).coerceIn(0f, 1f)

                if (nextMedia != null) {
                    val backScale = 0.92f + (0.08f * dragProgress)
                    val backAlpha = 0.45f + (0.55f * dragProgress)
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-22).dp)
                            .width(cardWidth)
                            .height(cardHeight)
                            .graphicsLayer(scaleX = backScale, scaleY = backScale, alpha = backAlpha)
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp))
                            .background(Color(0xFF0B0F19))
                    ) {
                        if (nextMedia.isVideo) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        } else {
                            AsyncImage(model = nextMedia.uri, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                        }
                    }
                }

                val overlayAlpha = (if (isOverlaySkip) abs(offsetY.value) / 420f else abs(offsetX.value) / (screenWidthPx / 2.6f)).coerceIn(0f, 0.85f)

                // EXPANDED FULL-CANVAS ACTIVE MEDIA CARD
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-22).dp)
                        .graphicsLayer(translationX = offsetX.value, translationY = offsetY.value, rotationZ = offsetX.value / 18f)
                        .width(cardWidth)
                        .height(cardHeight)
                        .shadow(22.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                        .background(Color(0xFF060911))
                ) {
                    MediaViewer(
                        media = currentMedia,
                        contentScale = ContentScale.Fit,
                        initialMuted = true,
                        showVideoControls = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentMedia.id) { detectTapGestures(onDoubleTap = { isZoomedIn = true }) }
                            .pointerInput(currentMedia.id) {
                                detectDragGestures(
                                    onDragEnd = {
                                        if (isAnimatingOut) return@detectDragGestures
                                        var chosenCat: String? = null
                                        var chosenSkip = false
                                        val endPercentY = ((offsetY.value + screenHeightPx / 2f) / screenHeightPx).coerceIn(0f, 1f)
                                        if (offsetY.value < -180f && abs(offsetX.value) < 150f) chosenSkip = true
                                        else if (offsetX.value < -90f) chosenCat = leftCategories[(endPercentY * leftCategories.size).toInt().coerceIn(0, leftCategories.size - 1)]
                                        else if (offsetX.value > 90f) chosenCat = rightCategories[(endPercentY * rightCategories.size).toInt().coerceIn(0, rightCategories.size - 1)]

                                        scope.launch {
                                            if (chosenCat != null || chosenSkip) {
                                                isAnimatingOut = true
                                                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                                                val targetX = when {
                                                    chosenSkip -> offsetX.value
                                                    offsetX.value < 0 -> -screenWidthPx * 1.15f
                                                    else -> screenWidthPx * 1.15f
                                                }
                                                val targetY = if (chosenSkip) -screenHeightPx * 0.9f else offsetY.value * 1.2f
                                                launch { offsetX.animateTo(targetX, tween(210)) }
                                                offsetY.animateTo(targetY, tween(210))
                                                commitSwipeDecision(currentMedia, chosenCat, chosenSkip, false)
                                                offsetX.snapTo(0f); offsetY.snapTo(0f)
                                                isAnimatingOut = false
                                            } else {
                                                launch { offsetX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) }
                                                offsetY.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                                            }
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        if (!isAnimatingOut) {
                                            change.consume()
                                            scope.launch {
                                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                                offsetY.snapTo(offsetY.value + dragAmount.y)
                                            }
                                        }
                                    }
                                )
                            }
                    )

                    // Top-Right Favorite Button
                    IconButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                try {
                                    val req = MediaStore.createFavoriteRequest(context.contentResolver, listOf(currentMedia.uri), !currentMedia.isFavorite)
                                    favoriteLauncher.launch(IntentSenderRequest.Builder(req.intentSender).build())
                                } catch (_: Exception) {}
                            } else Toast.makeText(context, "System Favorites requires Android 11+", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(34.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    ) {
                        Icon(if (currentMedia.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Favorite", tint = if (currentMedia.isFavorite) Color(0xFFFF4081) else Color.White, modifier = Modifier.size(17.dp))
                    }

                    // Bottom Metadata Pill (Size + Date)
                    if (!currentMedia.isVideo) {
                        val dateLabel = remember(currentMedia.id) {
                            Instant.ofEpochMilli(currentMedia.dateTakenMs)
                                .atZone(ZoneId.systemDefault())
                                .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                        ) {
                            Text(
                                "${formatSize(currentMedia.sizeBytes)} • $dateLabel",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Dynamic Swipe Stamp
                    if (overlayAlpha > 0.1f && (overlayCategory != null || isOverlaySkip)) {
                        val overlayColor = if (isOverlaySkip) Color(0xFF64748B) else getFolderColor(sharedPreferences, overlayCategory!!)
                        val overlayText = if (isOverlaySkip) "SKIP" else overlayCategory!!.uppercase()
                        Box(modifier = Modifier.fillMaxSize().background(overlayColor.copy(alpha = overlayAlpha * 0.65f)), contentAlignment = Alignment.Center) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = overlayText,
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // BURST SIDE-BY-SIDE COMPARE STRIP
                if (burstCluster.size >= 2) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 106.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            burstCluster.forEach { shot ->
                                val isActive = shot.id == currentMedia.id
                                AsyncImage(
                                    model = shot.uri,
                                    contentDescription = "Burst shot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(if (isActive) 2.5.dp else 0.dp, if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (!isActive) {
                                                mediaList = listOf(shot) + mediaList.filter { it.id != shot.id }
                                            }
                                        }
                                )
                            }
                            Surface(
                                color = StudioRose.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(44.dp).clickable {
                                    val others = burstCluster.filter { it.id != currentMedia.id }
                                    stagedTrash = stagedTrash + others
                                    scope.launch(Dispatchers.IO) {
                                        db.decisionDao().upsertAll(others.map { MediaDecisionEntity(it.id, "SEEN") })
                                    }
                                    val otherIds = others.map { it.id }.toSet()
                                    mediaList = mediaList.filterNot { otherIds.contains(it.id) }
                                    Toast.makeText(context, "Kept best shot, staged ${others.size} for Trash", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Trash Rest", tint = StudioRose, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = StudioEmerald.copy(alpha = 0.14f),
                        modifier = Modifier.size(68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StudioEmerald, modifier = Modifier.size(36.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Batch Complete!", fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(16.dp))
                    if (stagedTrash.isNotEmpty()) {
                        Button(onClick = { showTrashReview = true }, colors = ButtonDefaults.buttonColors(containerColor = StudioRose), shape = CircleShape) {
                            Text("Review ${stagedTrash.size} Trashed Items", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Button(
                        onClick = { finalizeMovedOriginals(); onBackToTimeline() },
                        enabled = !isMovingLargeFile,
                        shape = CircleShape
                    ) {
                        Text(
                            text = when {
                                groupName.startsWith("Re-sort:") -> "Back to Sorted Gallery"
                                groupName == "Skipped Media" -> "Back to Skipped Gallery"
                                else -> "Back to Timeline"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // FLOATING STUDIO ACTION DOCK
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 8.dp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val last = undoStack.last()
                            undoStack = undoStack.dropLast(1)
                            when (last.type) {
                                "Trash" -> {
                                    stagedTrash = stagedTrash.filter { it.id != last.media.id }
                                    scope.launch(Dispatchers.IO) { db.decisionDao().deleteByIdAndStatus(last.media.id, "SEEN") }
                                }
                                "Move" -> {
                                    scope.launch(Dispatchers.IO) {
                                        if (last.movedFromPath != null && last.movedToPath != null) {
                                            val movedFile = File(last.movedToPath)
                                            val origFile = File(last.movedFromPath)
                                            if (movedFile.exists() && movedFile.renameTo(origFile)) {
                                                MediaScannerConnection.scanFile(
                                                    context,
                                                    arrayOf(movedFile.absolutePath, origFile.absolutePath),
                                                    null,
                                                    null
                                                )
                                            }
                                        } else {
                                            last.copiedUri?.let {
                                                try { context.contentResolver.delete(it, null, null) } catch (_: Exception) {}
                                            }
                                            stagedMovedOriginals = stagedMovedOriginals.filter { it != last.media.uri }
                                        }
                                        db.decisionDao().deleteByIdAndStatus(last.media.id, "SEEN")
                                    }
                                }
                                "Skip" -> scope.launch(Dispatchers.IO) {
                                    db.decisionDao().deleteByIdAndStatus(last.media.id, "SKIPPED")
                                    db.decisionDao().deleteByIdAndStatus(last.media.id, "SEEN")
                                }
                                "Later" -> {
                                    decideLaterIds = decideLaterIds - last.media.id
                                    scope.launch(Dispatchers.IO) { db.decisionDao().deleteByIdAndStatus(last.media.id, "LATER") }
                                }
                            }
                            mediaList = listOf(last.media) + mediaList
                        },
                        enabled = undoStack.isNotEmpty() && !isMovingLargeFile,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Undo", modifier = Modifier.size(21.dp))
                    }

                    IconButton(
                        onClick = {
                            commitSwipeDecision(mediaList.first(), null, false, true)
                            Toast.makeText(context, "Saved to Decide Later", Toast.LENGTH_SHORT).show()
                        },
                        enabled = mediaList.isNotEmpty() && !isAnimatingOut,
                        modifier = Modifier.size(42.dp)
                    ) {
                        val isBookmarked = mediaList.firstOrNull()?.let { decideLaterIds.contains(it.id) } == true
                        Icon(if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "Decide Later", modifier = Modifier.size(21.dp))
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp).clickable { showAddDialog = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Add Folder", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                        }
                    }

                    IconButton(
                        onClick = { showInfoSheet = true },
                        enabled = mediaList.isNotEmpty(),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info", modifier = Modifier.size(21.dp))
                    }
                }
            }
        }
    }
}