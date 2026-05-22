package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Note
import com.example.data.NoteViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                NoteApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun NoteApp(viewModel: NoteViewModel) {
    val notes by viewModel.notesState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isEditing by viewModel.isEditing.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val isDark = isSystemInDarkTheme()

    // Determine layout columns adaptively (fits Compact up to Expanded tablet orientations)
    val columns = GridCells.Adaptive(minSize = 160.dp)

    // Separate notes into pinned and others for better organization
    val pinnedNotes = remember(notes) { notes.filter { it.isPinned } }
    val otherNotes = remember(notes) { notes.filter { !it.isPinned } }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (!isEditing) {
                FloatingActionButton(
                    onClick = { viewModel.startNewNote() },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("add_note_fab"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tạo ghi chú mới")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ghi Chú",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()) // Respect navigation bar depth
        ) {
            // MAIN HOME SHEET
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()) // Respect status bar depth
            ) {
                // Header Area with Title and Local Storage Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sổ Ghi Chú",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = "Offline Mode",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Lưu trữ offline an toàn",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Search Bar Field styled cleanly with TextField
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("search_note_input"),
                    placeholder = { Text("Tìm kiếm ghi chú theo từ khoá...") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Tìm kiếm",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Xoá từ khoá",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                // Notes List container
                if (notes.isEmpty()) {
                    // Empty list state helper
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentPaste,
                                contentDescription = "No Notes Icon",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "Không tìm thấy ghi chú" else "Chưa có ghi chú nào",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "Hãy thử tìm kiếm với từ khoá khác." else "Viết những ý tưởng, công việc, hay kế hoạch của bạn ngay bây giờ để lưu trữ offline an toàn nhé!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            if (searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = { viewModel.startNewNote() },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("Tạo ghi chú đầu tiên")
                                }
                            }
                        }
                    }
                } else {
                    // Adaptive Grid Layout for list
                    LazyVerticalGrid(
                        columns = columns,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Section: Pinned Notes
                        if (pinnedNotes.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "ĐÃ GHIM",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                )
                            }
                            items(items = pinnedNotes, key = { note -> note.id }) { note ->
                                NoteCardItem(
                                    note = note,
                                    isDark = isDark,
                                    onClick = { viewModel.startEditNote(note) },
                                    onPinToggle = { viewModel.togglePinnedDirect(note) },
                                    onDelete = {
                                        viewModel.deleteNote(note)
                                        coroutineScope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Đã xoá: ${if (note.title.isBlank()) "Ghi chú không tiêu đề" else note.title}",
                                                actionLabel = "Hoàn tác",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.restoreNote(note)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        // Section: Other Notes
                        if (otherNotes.isNotEmpty()) {
                            if (pinnedNotes.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text(
                                        text = "TẤT CẢ GHI CHÚ",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 4.dp)
                                    )
                                }
                            }
                            items(items = otherNotes, key = { note -> note.id }) { note ->
                                NoteCardItem(
                                    note = note,
                                    isDark = isDark,
                                    onClick = { viewModel.startEditNote(note) },
                                    onPinToggle = { viewModel.togglePinnedDirect(note) },
                                    onDelete = {
                                        viewModel.deleteNote(note)
                                        coroutineScope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Đã xoá: ${if (note.title.isBlank()) "Ghi chú không tiêu đề" else note.title}",
                                                actionLabel = "Hoàn tác",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.restoreNote(note)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // FULL-SCREEN / OVERLAY NOTE EDITOR
            AnimatedVisibility(
                visible = isEditing,
                enter = slideInVertically { h -> h } + fadeIn(),
                exit = slideOutVertically { h -> h } + fadeOut()
            ) {
                NoteEditorOverlay(
                    viewModel = viewModel,
                    isDark = isDark
                )
            }
        }
    }
}

@Composable
fun NoteCardItem(
    note: Note,
    isDark: Boolean,
    onClick: () -> Unit,
    onPinToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val cardColor = parseNoteColor(note.colorHex, isDark)
    val contentColor = if (isDark) Color(0xFFE3E3E3) else Color(0xFF2C2C2C)
    val titleColor = if (isDark) Color.White else Color(0xFF1C1C1C)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("note_card_${note.id}"),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            width = 1.dp,
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Title & Pin Button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = note.title.ifEmpty { "Không tiêu đề" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp
                    ),
                    color = if (note.title.isEmpty()) titleColor.copy(alpha = 0.5f) else titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onPinToggle,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("pin_note_button")
                ) {
                    Icon(
                        imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (note.isPinned) "Bỏ ghim" else "Ghim ghi chú",
                        tint = if (note.isPinned) MaterialTheme.colorScheme.primary else titleColor.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body content preview
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 18.sp
                ),
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom label & Delete bin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatNoteDate(note.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.5f)
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("delete_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Xoá ghi chú",
                        tint = if (isDark) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NoteEditorOverlay(
    viewModel: NoteViewModel,
    isDark: Boolean
) {
    val titleInput by viewModel.titleInput.collectAsStateWithLifecycle()
    val contentInput by viewModel.contentInput.collectAsStateWithLifecycle()
    val colorHexInput by viewModel.colorHexInput.collectAsStateWithLifecycle()
    val isPinnedInput by viewModel.isPinnedInput.collectAsStateWithLifecycle()
    val editingNoteId by viewModel.editingNoteId.collectAsStateWithLifecycle()

    val editorBgColor = parseNoteColor(colorHexInput, isDark)
    val textPrimary = if (isDark) Color.White else Color(0xFF1C1C1C)
    val textHint = textPrimary.copy(alpha = 0.4f)

    // Soft pastel selectable color spectrum
    val selectableColors = listOf(
        "#FFF7C2", // Warm Canary Yellow
        "#E8D4FF", // Soft Lavender
        "#D4FCD6", // Soft Mint
        "#FFD4D4", // Soft Sakura Pink
        "#D4F1FC", // Soft Sky Blue
        "#FFEAD4"  // Gentle Sunset Peach
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = editorBgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Top action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.closeEditor() },
                    modifier = Modifier.testTag("cancel_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Hủy bỏ",
                        tint = textPrimary
                    )
                }

                Text(
                    text = if (editingNoteId == null) "Ghi Chú Mới" else "Sửa Ghi Chú",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Inline pin inside editor
                    IconButton(
                        onClick = { viewModel.togglePinned() },
                        modifier = Modifier.testTag("pin_note_editor")
                    ) {
                        Icon(
                            imageVector = if (isPinnedInput) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (isPinnedInput) "Bỏ ghim" else "Ghim ghi chú",
                            tint = if (isPinnedInput) MaterialTheme.colorScheme.primary else textPrimary.copy(alpha = 0.6f)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Floating checkmark style
                    IconButton(
                        onClick = { viewModel.saveNote() },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .size(36.dp)
                            .testTag("save_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Lưu ghi chú",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Title input
            TextField(
                value = titleInput,
                onValueChange = { viewModel.titleInput.value = it },
                placeholder = {
                    Text(
                        text = "Tiêu đề...",
                        style = MaterialTheme.typography.titleLarge,
                        color = textHint,
                        fontWeight = FontWeight.Bold
                    )
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                ),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input")
            )

            // Dynamic paper separator line
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(textPrimary.copy(alpha = 0.12f))
                    .padding(vertical = 4.dp)
            )

            // Content text area
            TextField(
                value = contentInput,
                onValueChange = { viewModel.contentInput.value = it },
                placeholder = {
                    Text(
                        text = "Bắt đầu ghi lại suy nghĩ offline của bạn...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = textHint
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = textPrimary,
                    lineHeight = 24.sp
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("note_content_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Background color spectrum bottom bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "Màu ghi chú",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    selectableColors.forEach { hex ->
                        val itemColor = parseNoteColor(hex, isDark)
                        val isSelected = colorHexInput.equals(hex, ignoreCase = true)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp) // Accessibility clickable target of 48dp
                                .clickable { viewModel.selectColor(hex) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(itemColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else textPrimary.copy(
                                            alpha = 0.2f
                                        ),
                                        shape = CircleShape
                                    )
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Đã chọn",
                                        tint = if (isDark) Color.White else Color.Black.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.Center)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun parseNoteColor(hex: String, isDark: Boolean): Color {
    return when (hex.uppercase()) {
        "#FFF7C2" -> if (isDark) Color(0xFF534C17) else Color(0xFFFFFAD6) // Soft Warm Canary Yellow
        "#E8D4FF" -> if (isDark) Color(0xFF321A4B) else Color(0xFFF3EBFF) // Soft Beautiful Lavender
        "#D4FCD6" -> if (isDark) Color(0xFF133F17) else Color(0xFFECFDEC) // Soft Refreshing Sage/Mint
        "#FFD4D4" -> if (isDark) Color(0xFF5A1E1E) else Color(0xFFFFF2F2) // Soft Bubblegum/Sakura Pink
        "#D4F1FC" -> if (isDark) Color(0xFF0C3342) else Color(0xFFECF8FD) // Soft Clean Sky Blue
        "#FFEAD4" -> if (isDark) Color(0xFF4C2706) else Color(0xFFFFF3E5) // Gentle Sunset Peach
        else -> if (isDark) Color(0xFF242424) else Color(0xFFF5F5F5)    // Neutral Fallback
    }
}

fun formatNoteDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
