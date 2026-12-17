package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SongEntity
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HeroEnd
import com.example.ui.theme.HeroMid
import com.example.ui.theme.HeroStart
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.OnHeroButton
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary
import java.io.File

fun formatDurationMs(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = durationMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}

@Composable
fun SongCoverArt(
    song: SongEntity?,
    size: Dp,
    cornerRadius: Dp = 12.dp,
    isPlaying: Boolean = false,
    modifier: Modifier = Modifier
) {
    val artBitmap = remember(song?.artPath) {
        song?.artPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                runCatching {
                    BitmapFactory.decodeFile(path)?.asImageBitmap()
                }.getOrNull()
            } else null
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    val coverGradient = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFFE48FCB), Color(0xFF6935A8), CosmicIndigo)
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(coverGradient)
            .then(
                if (isPlaying) {
                    Modifier.border(2.dp, VioletGlow, shape)
                } else {
                    Modifier.border(1.dp, GlassBorder, shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (artBitmap != null) {
            Image(
                bitmap = artBitmap,
                contentDescription = song?.title ?: stringResource(R.string.local_audio_artist),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

@Composable
fun HeroBannerCard(
    onAddMusicClick: () -> Unit,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val heroBrush = remember {
        Brush.linearGradient(
            colors = listOf(HeroStart, HeroMid, HeroEnd)
        )
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .background(heroBrush)
                .padding(horizontal = if (isCompact) 20.dp else 28.dp, vertical = if (isCompact) 20.dp else 26.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.hero_eyebrow),
                    style = MaterialTheme.typography.labelSmall,
                    color = LavenderSoft.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.hero_title),
                    style = if (isCompact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderSoft
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAddMusicClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = OnHeroButton
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("hero_add_music_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.hero_cta),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            val discSize = if (isCompact) 84.dp else 118.dp
            Surface(
                modifier = Modifier.size(discSize),
                shape = CircleShape,
                color = VioletPrimary.copy(alpha = 0.3f),
                border = BorderStroke(5.dp, Color.White.copy(alpha = 0.22f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_disc),
                    contentDescription = stringResource(R.string.hero_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
fun VioletEmptyState(
    title: String,
    subtitle: String,
    showAddButton: Boolean,
    onAddMusicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(144.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_vinyl),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (showAddButton) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onAddMusicClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VioletPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("empty_add_music_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.hero_cta),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
