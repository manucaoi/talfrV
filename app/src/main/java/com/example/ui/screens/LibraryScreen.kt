package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.VrGameEntity
import com.example.model.ControlLayoutMode
import com.example.model.FormatUtils
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.LeftCyanContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RightCoral
import com.example.ui.theme.RightCoralContainer
import com.example.ui.theme.SignalMint
import com.example.ui.theme.SignalMintContainer
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    games: List<VrGameEntity>,
    isImporting: Boolean,
    onImportApkClick: () -> Unit,
    onOpenSandbox: (ControlLayoutMode?) -> Unit,
    onPlayGame: (VrGameEntity) -> Unit,
    onLaunchInstalled: (String) -> Unit,
    onUpdateGameMode: (Long, ControlLayoutMode) -> Unit,
    onDeleteGame: (VrGameEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedGame by remember { mutableStateOf<VrGameEntity?>(null) }

    val heroPlaceholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_vr_deck) else null
    val emptyPlaceholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_library) else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Header Row
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(LeftCyan, RightCoral)))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewInAr,
                                    contentDescription = null,
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = stringResource(R.string.library_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Button(
                        onClick = onImportApkClick,
                        enabled = !isImporting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LeftCyan,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .testTag("import_apk_button")
                    ) {
                        if (isImporting) {
                            CircularProgressIndicator(
                                color = ObsidianBg,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isImporting) "Lendo…" else stringResource(R.string.library_import_apk),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Hero Banner Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_hero_vr_deck,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = heroPlaceholder,
                        error = heroPlaceholder,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0B0E14).copy(alpha = 0.25f),
                                        Color(0xFF0B0E14).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            color = LeftCyanContainer.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.library_hero_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = LeftCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.library_hero_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Text(
                            text = stringResource(R.string.library_hero_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Built-in Interactive Arena Sandbox Card (Always ready to play!)
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(listOf(LeftCyan.copy(alpha = 0.55f), RightCoral.copy(alpha = 0.55f))),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SignalMintContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = SignalMint,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.library_sandbox_title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Pronto para testar em flat screen",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SignalMint
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.library_sandbox_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onOpenSandbox(ControlLayoutMode.DUAL_ARMS) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LeftCyan,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sandbox_arms_button")
                            ) {
                                Icon(Icons.Rounded.PanTool, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Modo Braços", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = { onOpenSandbox(ControlLayoutMode.LOCOMOTION) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RightCoral,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sandbox_walk_button")
                            ) {
                                Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Locomoção", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Section Title
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.library_section_imported),
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = "${games.size} APK${if (games.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LeftCyan
                    )
                }
            }

            if (games.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_library,
                                contentDescription = stringResource(R.string.cd_empty_library),
                                placeholder = emptyPlaceholder,
                                error = emptyPlaceholder,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.library_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = stringResource(R.string.library_empty_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = onImportApkClick,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("empty_import_apk_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.library_import_apk))
                            }
                        }
                    }
                }
            } else {
                items(games, key = { it.id }) { game ->
                    ImportedGameCard(
                        game = game,
                        onPlay = { onPlayGame(game) },
                        onDetails = { inspectedGame = game },
                        onSwitchMode = { mode -> onUpdateGameMode(game.id, mode) },
                        onDelete = { onDeleteGame(game) }
                    )
                }
            }
        }
    }

    inspectedGame?.let { game ->
        ApkDetailsDialog(
            game = game,
            onDismiss = { inspectedGame = null },
            onLaunchInstalled = {
                onLaunchInstalled(game.packageName)
                inspectedGame = null
            },
            onEmulate = {
                onPlayGame(game)
                inspectedGame = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImportedGameCard(
    game: VrGameEntity,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
    onSwitchMode: (ControlLayoutMode) -> Unit,
    onDelete: () -> Unit
) {
    val mode = ControlLayoutMode.fromStorageKey(game.preferredMode)
    val engines = remember(game.detectedEngines) {
        game.detectedEngines.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
            .testTag("game_card_${game.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Extracted APK icon or fallback VR glyph
                val iconFile = remember(game.iconPath) {
                    game.iconPath?.let { File(it) }?.takeIf { it.exists() }
                }
                if (iconFile != null) {
                    AsyncImage(
                        model = iconFile,
                        contentDescription = stringResource(R.string.cd_app_icon),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(LeftCyanContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = null,
                            tint = LeftCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = game.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "v${game.versionName} • ${FormatUtils.formatBytes(game.fileSizeBytes)} • ${game.detectedAbis}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LeftCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_game_${game.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.library_remove_button),
                        tint = InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                engines.forEach { engine ->
                    Surface(
                        color = if (engine.contains("OpenXR") || engine.contains("Meta")) LeftCyanContainer else RightCoralContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = engine,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (engine.contains("OpenXR") || engine.contains("Meta")) LeftCyan else RightCoral,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Preferred control mode selector row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val isArms = mode == ControlLayoutMode.DUAL_ARMS
                Surface(
                    color = if (isArms) LeftCyanContainer else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, if (isArms) LeftCyan else HairlineBorder, RoundedCornerShape(10.dp))
                        .clickable { onSwitchMode(ControlLayoutMode.DUAL_ARMS) }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PanTool,
                            contentDescription = null,
                            tint = if (isArms) LeftCyan else InkSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.library_mode_arms),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isArms) LeftCyan else InkSecondary,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    color = if (!isArms) RightCoralContainer else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, if (!isArms) RightCoral else HairlineBorder, RoundedCornerShape(10.dp))
                        .clickable { onSwitchMode(ControlLayoutMode.LOCOMOTION) }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = if (!isArms) RightCoral else InkSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.library_mode_walk),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!isArms) RightCoral else InkSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDetails,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.library_details_button))
                }
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LeftCyan,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("play_game_${game.id}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.library_play_button))
                }
            }
        }
    }
}

@Composable
private fun ApkDetailsDialog(
    game: VrGameEntity,
    onDismiss: () -> Unit,
    onLaunchInstalled: () -> Unit,
    onEmulate: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = {
            Text(
                text = game.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("Pacote", game.packageName)
                DetailRow("Versão", "${game.versionName} (${game.versionCode})")
                DetailRow("Tamanho", FormatUtils.formatBytes(game.fileSizeBytes))
                DetailRow("Engines / SDKs", game.detectedEngines)
                DetailRow("ABIs Nativas", game.detectedAbis)
                DetailRow("SDK Mín / Alvo", "API ${game.minSdk} / API ${game.targetSdk}")
                DetailRow("Arquivos DEX", "${game.dexCount}")
                if (game.vrFeatures.isNotBlank()) {
                    DetailRow("Recursos VR", game.vrFeatures)
                }
                HorizontalDivider(
                    color = HairlineBorder,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                Text(
                    text = "Por segurança do Android, código binário externo não é executado dentro do app. Você pode emular o rig VR no Viewport Flat-Screen, enviar comandos pela Ponte UDP ou abrir o app se já estiver instalado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onEmulate,
                colors = ButtonDefaults.buttonColors(containerColor = LeftCyan, contentColor = ObsidianBg)
            ) {
                Text(stringResource(R.string.library_play_button))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onLaunchInstalled) {
                    Icon(
                        Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.library_launch_installed))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cd_close))
                }
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = InkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
