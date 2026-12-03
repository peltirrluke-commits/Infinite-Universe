package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BureauPacketCatalog
import com.example.model.PacketChapter
import com.example.model.ProgressionSnapshot
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.EmeraldNebula
import com.example.ui.theme.IonCyan
import com.example.ui.theme.NebulaMuted
import com.example.ui.theme.StarlightWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BureauPacketSheet(
    progression: ProgressionSnapshot,
    philosophicalRelicsCount: Int,
    commissionedSystemsCount: Int,
    incidentsSeenCount: Int,
    onDismiss: () -> Unit
) {
    val chapters = remember(progression, philosophicalRelicsCount, commissionedSystemsCount, incidentsSeenCount) {
        BureauPacketCatalog.buildChapters(
            progression = progression,
            philosophicalRelicsCount = philosophicalRelicsCount,
            commissionedSystemsCount = commissionedSystemsCount,
            incidentsSeenCount = incidentsSeenCount
        )
    }
    val unlockedCount = chapters.count { it.unlocked }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightWhite,
        modifier = Modifier.testTag("bureau_packet_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = "Bureau Introductory Packet",
                    tint = IonCyan,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bureau Introductory Packet",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Expanding field manual • $unlockedCount/${chapters.size} chapters declassified",
                        style = MaterialTheme.typography.labelMedium,
                        color = IonCyan
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
            ) {
                items(chapters, key = { it.id }) { chapter ->
                    PacketChapterCard(chapter = chapter)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PacketChapterCard(chapter: PacketChapter) {
    val borderColor = if (chapter.unlocked) chapter.accent.copy(alpha = 0.65f) else CosmicOutline
    Surface(
        color = CosmicSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("packet_chapter_${chapter.code.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = (if (chapter.unlocked) chapter.accent else NebulaMuted).copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Text(
                        text = chapter.code,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (chapter.unlocked) chapter.accent else NebulaMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (chapter.unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = if (chapter.unlocked) "Unlocked chapter" else "Locked chapter",
                        tint = if (chapter.unlocked) EmeraldNebula else NebulaMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (chapter.unlocked) "DECLASSIFIED" else "SEALED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (chapter.unlocked) EmeraldNebula else NebulaMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (chapter.unlocked) StarlightWhite else NebulaMuted,
                fontWeight = FontWeight.Bold
            )

            if (chapter.unlocked) {
                Text(
                    text = chapter.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = chapter.accent
                )
                Text(
                    text = chapter.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite
                )
                Surface(
                    color = chapter.accent.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, chapter.accent.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tip: ${chapter.tip}",
                        style = MaterialTheme.typography.labelSmall,
                        color = chapter.accent,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                Text(
                    text = chapter.unlockHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = NebulaMuted
                )
            }
        }
    }
}
