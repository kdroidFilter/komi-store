package zed.rainxch.profile.presentation.whatsnew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import zed.rainxch.core.presentation.texts.stringResource
import zed.rainxch.core.domain.model.announcement.WhatsNewSection
import zed.rainxch.core.domain.model.announcement.WhatsNewSectionType
import zed.rainxch.core.presentation.components.surfaces.KomiSurface
import zed.rainxch.core.presentation.components.surfaces.KomiSurfaceElevation
import zed.rainxch.core.presentation.components.text.KomiText
import zed.rainxch.core.presentation.components.text.KomiTextRole
import zed.rainxch.core.presentation.locals.LocalPersonality

@Composable
fun SectionBlock(section: WhatsNewSection) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(type = section.type)

        KomiSurface(
            modifier = Modifier.fillMaxWidth(),
            elevation = KomiSurfaceElevation.Card,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                section.bullets.forEach { bullet ->
                    BulletRow(text = bullet)
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(type: WhatsNewSectionType) {
    val colors = LocalPersonality.current.colors
    val color = if (type == WhatsNewSectionType.HEADS_UP) colors.error else colors.primary

    KomiText(
        text = stringResource(type.sectionText),
        role = KomiTextRole.Overline,
        color = color,
    )
}

@Composable
private fun BulletRow(text: String) {
    val colors = LocalPersonality.current.colors
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KomiText(
            text = "•",
            role = KomiTextRole.Body,
            color = colors.onSurfaceVariant,
        )
        KomiText(
            text = text,
            role = KomiTextRole.Body,
            color = colors.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
