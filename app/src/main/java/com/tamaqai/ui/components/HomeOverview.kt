package com.tamaqai.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tamaqai.R
import com.tamaqai.ui.theme.*

@Composable fun HomeGreeting(name: String?, hour: Int, onMenu: () -> Unit, history: Boolean = false,
    menuFocusRequester: FocusRequester? = null) {
    val greeting = stringResource(when(hour) {
        in 5..11 -> R.string.home_morning
        in 12..17 -> R.string.home_afternoon
        in 18..22 -> R.string.home_evening
        else -> R.string.home_night
    })
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!LocalExpandedNavigation.current) IconButton(onMenu, Modifier.size(48.dp).matteSurface(shape = CircleShape)
            .then(menuFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)) {
            Icon(Icons.Outlined.Menu, stringResource(R.string.menu), tint = TextPrimary, modifier = Modifier.size(23.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            if (!LocalExpandedNavigation.current) Text(stringResource(R.string.app_name), color = TextSecondary,
                style = MaterialTheme.typography.labelMedium)
            Text(if(history) stringResource(R.string.history) else name?.takeIf {it.isNotBlank()}?.let {
                stringResource(R.string.home_named_greeting, greeting, it.trim())
            } ?: greeting, Modifier.testTag("home-greeting").semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** The camera and manual path remain distinct; other existing sources stay in the add menu. */
@Composable fun HomeFoodActions(onScan: () -> Unit, onManual: () -> Unit, onOther: () -> Unit, scanLabel:Int=R.string.home_scan_food, showAnalysisDisclosure: Boolean = false) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(if(pressed) .985f else 1f,
        androidx.compose.animation.core.tween(WellnessMotion.press), label = "scan food press")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onScan, Modifier.weight(1f).testTag("scan-food").heightIn(min = 52.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }, interactionSource = interactions,
                shape = RoundedCornerShape(WellnessSpace.control), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(scanLabel), style = MaterialTheme.typography.labelLarge)
            }
            IconButton(onOther, Modifier.size(52.dp).matteSurface(shape = RoundedCornerShape(WellnessSpace.control))) {
                Icon(Icons.Outlined.MoreHoriz, stringResource(R.string.add), tint = TextPrimary)
            }
        }
        if (showAnalysisDisclosure) Text(
            stringResource(R.string.home_photo_analysis_disclosure),
            Modifier.fillMaxWidth().padding(horizontal = 2.dp).testTag("photo-analysis-disclosure"),
            style = MaterialTheme.typography.bodySmall, color = TextSecondary,
        )
        Row(Modifier.fillMaxWidth().testTag("manual-food").matteSurface(shape = RoundedCornerShape(WellnessSpace.control))
            .clickable(role = Role.Button, onClick = onManual).heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.EditNote, null, Modifier.size(20.dp), tint = AccentBrown)
            Text(stringResource(R.string.manual), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Icon(Icons.Outlined.ChevronRight, null, Modifier.size(16.dp), tint = TextSecondary)
        }
    }
}




@Composable fun HomeEmptyDiary(onAdd: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CeramicIllustration(CeramicScene.Diary, Modifier.size(76.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.empty_diary_title), style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary)
                Text(stringResource(R.string.home_empty_hint), style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary)
            }
        }
        WellnessTextButton(onAdd, Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.empty_first_meal), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(18.dp))
        }
    }
}
