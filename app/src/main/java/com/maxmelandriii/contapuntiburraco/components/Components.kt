package com.maxmelandriii.contapuntiburraco.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SheetState
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.maxmelandriii.contapuntiburraco.viewmodel.PastMatch
import com.maxmelandriii.contapuntiburraco.viewmodel.PlayerPastResult
import com.maxmelandriii.contapuntiburraco.viewmodel.RoundTeamState
import com.maxmelandriii.contapuntimarafone.domain.Player
import com.maxmelandriii.contapuntimarafone.domain.RoundDetail
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RowScope.SquadNameField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    customFontSize: Int
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.weight(1f),
        textStyle = LocalTextStyle.current.copy(
            textAlign = TextAlign.Center,
            fontSize = customFontSize.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        ),
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = customFontSize.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
fun PlayerCard(
    nome: String,
    onNomeChange: (String) -> Unit,
    placeholderName: String,
    punti: Int,
    vittoria: Boolean,
    profileImageBitmap: Bitmap?,
    profileImageUri: Uri?,
    onImageCaptured: (Bitmap) -> Unit,
    onImageSelected: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onImageSelected(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let { onImageCaptured(it) }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showDialog = true
        }
    }

    val bitmapFromUri = remember(profileImageUri) {
        profileImageUri?.let {
            try {
                if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Imposta Foto Profilo") },
            text = { Text("Vuoi scattare una foto o sceglierne una dalla galleria?") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        cameraLauncher.launch()
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Text("Fotocamera")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    galleryLauncher.launch("image/*")
                }) {
                    Text("Galleria")
                }
            }
        )
    }

    val scaleAnimata by animateFloatAsState(
        targetValue = if (vittoria) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ScaleCardAnim"
    )

    Card(
        modifier = modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .graphicsLayer(
                scaleX = scaleAnimata,
                scaleY = scaleAnimata
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (vittoria)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
            else
                MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (vittoria) 6.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(if (vittoria) 90.dp else 80.dp)
                    .clip(CircleShape)
                    .background(
                        if (vittoria) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    )
                    .clickable {
                        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Manifest.permission.READ_MEDIA_IMAGES
                        } else {
                            Manifest.permission.READ_EXTERNAL_STORAGE
                        }

                        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                            showDialog = true
                        } else {
                            permissionLauncher.launch(permission)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val bitmapToShow = profileImageBitmap ?: bitmapFromUri
                if (bitmapToShow != null) {
                    Image(
                        bitmap = bitmapToShow.asImageBitmap(),
                        contentDescription = "Foto Profilo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Aggiungi Foto",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                SquadNameField(
                    value = nome,
                    onValueChange = onNomeChange,
                    placeholder = placeholderName,
                    customFontSize = if (placeholderName.startsWith("G")) 15 else 18
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            SlotNumber(
                punti = punti,
                customFontSize = if (placeholderName.startsWith("G")) 42 else 54
            )
        }
    }
}

@Composable
fun MatchHistory(players: List<Player>) {
    val historySize = players.firstOrNull()?.cronologiaDettagliata?.size ?: 0
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(historySize) { index ->
                HistoryRoundItem(index + 1, players.map { it.cronologiaDettagliata[index] })
            }
        }
    }
}

@Composable
fun HistoryRoundItem(roundNumber: Int, details: List<RoundDetail>) {
    val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                details.forEachIndexed { index, detail ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${detail.bonus}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider(modifier = Modifier.width(44.dp), thickness = 0.5.dp)
                        Text("${detail.carte}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        HorizontalDivider(modifier = Modifier.width(64.dp), thickness = 1.5.dp, color = colors[index % colors.size])
                        Text("${detail.totaleMano}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    if (index == 0 && details.size == 2) {
                        HistoryRoundLabel(roundNumber)
                    } else if (index < details.size - 1) {
                         Spacer(modifier = Modifier.width(8.dp))
                    }
                }
                
                if (details.size > 2) {
                    HistoryRoundLabel(roundNumber)
                }
            }
        }
    }
}

@Composable
fun HistoryRoundLabel(roundNumber: Int) {
    Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
        Text(
            "M$roundNumber",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPointsBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    roundStates: List<RoundTeamState>,
    playerNames: List<String>,
    placeholders: List<String>,
    errore: String? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isThreePlayers = roundStates.size == 3

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        CircleShape
                    )
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Inserimento Punti",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isThreePlayers) Spacer(modifier = Modifier.weight(1.2f))
                
                roundStates.forEachIndexed { index, _ ->
                    val name = playerNames[index].ifEmpty { placeholders[index] }
                    Text(
                        text = name,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.ExtraBold,
                        color = when(index) {
                            0 -> MaterialTheme.colorScheme.primary
                            1 -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.tertiary
                        },
                        maxLines = 1,
                        style = if (isThreePlayers) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            
            AnimatedVisibility(
                visible = errore != null,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errore ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ScoringCategory(label = "Punti Tavola", isThreePlayers = isThreePlayers) {
                    roundStates.forEach { state ->
                        PointField(value = state.terra, onValueChange = { state.terra = it }, modifier = Modifier.weight(1f))
                    }
                }

                ScoringCategory(label = "Punti Mano (-)", isThreePlayers = isThreePlayers) {
                    roundStates.forEach { state ->
                         PointField(value = state.mano, onValueChange = { state.mano = it }, modifier = Modifier.weight(1f))
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                ScoringCategory(label = "Burraco Pulito", isThreePlayers = isThreePlayers) {
                    roundStates.forEach { state ->
                        CounterControl(count = state.burracoPulito, onValueChange = { state.burracoPulito = it }, modifier = Modifier.weight(1f), compact = isThreePlayers)
                    }
                }
                
                ScoringCategory(label = "Burraco Semi", isThreePlayers = isThreePlayers) {
                    roundStates.forEach { state ->
                        CounterControl(count = state.burracoSemi, onValueChange = { state.burracoSemi = it }, modifier = Modifier.weight(1f), compact = isThreePlayers)
                    }
                }

                ScoringCategory(label = "Burraco Sporco", isThreePlayers = isThreePlayers) {
                    roundStates.forEach { state ->
                        CounterControl(count = state.burracoSporco, onValueChange = { state.burracoSporco = it }, modifier = Modifier.weight(1f), compact = isThreePlayers)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                ScoringCategory(label = "Mazzetto Preso", isThreePlayers = isThreePlayers) {
                    roundStates.forEach { state ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Switch(checked = state.presoMazzetto, onCheckedChange = { state.presoMazzetto = it }, modifier = if(isThreePlayers) Modifier.scale(0.8f) else Modifier)
                        }
                    }
                }

                ScoringCategory(label = "Chiusura", isThreePlayers = isThreePlayers) {
                    roundStates.forEachIndexed { index, state ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Switch(checked = state.haChiuso, onCheckedChange = { 
                                state.haChiuso = it
                                if(it) {
                                    roundStates.forEachIndexed { j, s -> if(index != j) s.haChiuso = false }
                                }
                            }, modifier = if(isThreePlayers) Modifier.scale(0.8f) else Modifier)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Conferma Risultati", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ScoringCategory(label: String, isThreePlayers: Boolean, content: @Composable RowScope.() -> Unit) {
    if (isThreePlayers) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1.2f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            content()
        }
    }
}

@Composable
fun PointField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.all { char -> char.isDigit() }) onValueChange(it) },
        modifier = modifier.padding(horizontal = 4.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    )
}

@Composable
fun CounterControl(count: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    Row(
        modifier = modifier.padding(horizontal = if (compact) 2.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { if (count > 0) onValueChange(count - 1) },
            modifier = Modifier.size(if (compact) 28.dp else 32.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(if (compact) 14.dp else 16.dp))
        }
        
        Text(
            text = count.toString(),
            modifier = Modifier.padding(horizontal = if (compact) 4.dp else 8.dp),
            style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        IconButton(
            onClick = { onValueChange(count + 1) },
            modifier = Modifier.size(if (compact) 28.dp else 32.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(if (compact) 14.dp else 16.dp))
        }
    }
}

@Composable
fun VictoryDialog(
    vincitore: String,
    puntiIo: Int,
    puntiTu: Int,
    onReset: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = { 
            Text(
                "🎉 Partita Conclusa!", 
                modifier = Modifier.fillMaxWidth(), 
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold 
            ) 
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Vince $vincitore!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$puntiIo - $puntiTu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Nuova Partita")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    onDismiss: () -> Unit,
    modalitaAttuale: Int,
    onModalitaSelected: (Int) -> Unit,
    history: List<PastMatch>
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var selectedTab by remember { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Gioca", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.PlayArrow, null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Cronologia", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.History, null) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxWidth().then(
                if (selectedTab == 1) Modifier.fillMaxHeight(0.85f) else Modifier.wrapContentHeight()
            )) {
                when (selectedTab) {
                    0 -> GameSettingsView(modalitaAttuale, onModalitaSelected)
                    1 -> HistoryArchiveView(history)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GameSettingsView(modalitaAttuale: Int, onModalitaSelected: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = "Modalità di Gioco",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Seleziona il numero di giocatori",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ModeSelectionItem(
                label = "2 Giocatori",
                selected = modalitaAttuale == 2,
                onClick = { onModalitaSelected(2) }
            )
            ModeSelectionItem(
                label = "3 Giocatori",
                selected = modalitaAttuale == 3,
                onClick = { onModalitaSelected(3) }
            )
            ModeSelectionItem(
                label = "4 Giocatori",
                selected = modalitaAttuale == 4,
                onClick = { onModalitaSelected(4) }
            )
        }
    }
}

@Composable
fun HistoryArchiveView(history: List<PastMatch>) {
    var selectedMatch by remember { mutableStateOf<PastMatch?>(null) }

    if (selectedMatch != null) {
        MatchDetailView(match = selectedMatch!!, onBack = { selectedMatch = null })
    } else {
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nessuna partita salvata", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(history) { match ->
                    PastMatchItem(match = match, onClick = { selectedMatch = match })
                }
            }
        }
    }
}

@Composable
fun PastMatchItem(match: PastMatch, onClick: () -> Unit) {
    val dateStr = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(match.id))
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dateStr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("${match.mode} Giocatori", style = MaterialTheme.typography.labelSmall)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                match.results.forEachIndexed { index, res ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(res.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${res.finalScore}", style = MaterialTheme.typography.titleMedium)
                    }
                    if (index < match.results.size - 1) {
                        Text("-", modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MatchDetailView(match: PastMatch, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Text("← Torna all'archivio")
        }
        
        Text("Dettaglio Partita", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val numRounds = match.results.firstOrNull()?.rounds?.size ?: 0
            items(numRounds) { roundIdx ->
                HistoryRoundItem(
                    roundNumber = roundIdx + 1,
                    details = match.results.map { it.rounds[roundIdx] }
                )
            }
        }
    }
}

@Composable
fun ModeSelectionItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
