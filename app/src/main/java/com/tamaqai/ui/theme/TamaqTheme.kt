package com.tamaqai.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tamaqai.R

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tamaqai.TamaqApplication
import com.tamaqai.data.local.ThemeMode

data class WellnessPalette(
    val PageBackground:Color,
    val CardSurface:Color,
    val SecondarySurface:Color,
    val AccentBrown:Color,
    val TextPrimary:Color,
    val TextSecondary:Color,
    val BorderSoft:Color,
    val ControlOutline:Color,
    val SelectedSurface:Color,
    val DisabledSurface:Color,
    val ErrorColor:Color,
    val ErrorSurface:Color,
    val WarningColor:Color,
    val SuccessColor:Color,
    val ProteinColor:Color,
    val FatColor:Color,
    val CarbColor:Color,
    val ChartTrack:Color,
    val ShadowColor:Color,
    val GlassEdge:Color,
)
// The fixed plum and graphite roles are shared by all build variants and locales.
// AccentBrown retains its existing call-site name for the primary action color.
val LightPalette=WellnessPalette(
    PageBackground=Color(0xFFF2EDF2),
    CardSurface=Color(0xFFFFFBFF),
    SecondarySurface=Color(0xFFEBE4ED),
    AccentBrown=Color(0xFF794467),
    TextPrimary=Color(0xFF241F25),
    TextSecondary=Color(0xFF625665),
    BorderSoft=Color(0xFFD7CAD6),
    ControlOutline=Color(0xFF887587),
    SelectedSurface=Color(0xFFE9D8E6),
    DisabledSurface=Color(0xFFE1DBE1),
    ErrorColor=Color(0xFF9E314A),
    ErrorSurface=Color(0xFFFAE1E6),
    WarningColor=Color(0xFF785215),
    SuccessColor=Color(0xFF33634C),
    ProteinColor=Color(0xFF884E75),
    FatColor=Color(0xFF77541D),
    CarbColor=Color(0xFF665783),
    ChartTrack=Color(0xFFD8CADA),
    ShadowColor=Color(0xFF211A22),
    GlassEdge=Color(0xFFB6A0B7),
)
val DarkPalette=WellnessPalette(
    PageBackground=Color(0xFF302931),
    CardSurface=Color(0xFF171419),
    SecondarySurface=Color(0xFF262027),
    AccentBrown=Color(0xFFF1BADB),
    TextPrimary=Color(0xFFF9F3F8),
    TextSecondary=Color(0xFFD1C2CE),
    BorderSoft=Color(0xFF493E48),
    ControlOutline=Color(0xFF9D889B),
    SelectedSurface=Color(0xFF493547),
    DisabledSurface=Color(0xFF352E36),
    ErrorColor=Color(0xFFFFADBD),
    ErrorSurface=Color(0xFF48232F),
    WarningColor=Color(0xFFEEC888),
    SuccessColor=Color(0xFFA2D9B6),
    ProteinColor=Color(0xFFE4A5CF),
    FatColor=Color(0xFFE0BD84),
    CarbColor=Color(0xFFBDB4E5),
    ChartTrack=Color(0xFF514553),
    ShadowColor=Color(0xFF0D0B0F),
    GlassEdge=Color(0xFF7E667A),
)
val LocalWellnessPalette=staticCompositionLocalOf {LightPalette}
val PageBackground:Color @Composable get()=LocalWellnessPalette.current.PageBackground
val CardSurface:Color @Composable get()=LocalWellnessPalette.current.CardSurface
val SecondarySurface:Color @Composable get()=LocalWellnessPalette.current.SecondarySurface
val AccentBrown:Color @Composable get()=LocalWellnessPalette.current.AccentBrown
val TextPrimary:Color @Composable get()=LocalWellnessPalette.current.TextPrimary
val TextSecondary:Color @Composable get()=LocalWellnessPalette.current.TextSecondary
val BorderSoft:Color @Composable get()=LocalWellnessPalette.current.BorderSoft
val ControlOutline:Color @Composable get()=LocalWellnessPalette.current.ControlOutline
val SelectedSurface:Color @Composable get()=LocalWellnessPalette.current.SelectedSurface
val DisabledSurface:Color @Composable get()=LocalWellnessPalette.current.DisabledSurface
val ErrorColor:Color @Composable get()=LocalWellnessPalette.current.ErrorColor
val ErrorSurface:Color @Composable get()=LocalWellnessPalette.current.ErrorSurface
val WarningColor:Color @Composable get()=LocalWellnessPalette.current.WarningColor
val SuccessColor:Color @Composable get()=LocalWellnessPalette.current.SuccessColor
val ProteinColor:Color @Composable get()=LocalWellnessPalette.current.ProteinColor
val FatColor:Color @Composable get()=LocalWellnessPalette.current.FatColor
val CarbColor:Color @Composable get()=LocalWellnessPalette.current.CarbColor
val ChartTrack:Color @Composable get()=LocalWellnessPalette.current.ChartTrack
val ShadowColor:Color @Composable get()=LocalWellnessPalette.current.ShadowColor
val GlassEdge:Color @Composable get()=LocalWellnessPalette.current.GlassEdge
val CameraSurface=Color(0xFF211B22)
val CameraContent=Color(0xFFFFFAFF)
internal fun wellnessColorScheme(p:WellnessPalette,dark:Boolean)= (if(dark) darkColorScheme() else lightColorScheme()).copy(
    primary=p.AccentBrown, onPrimary=if(dark) p.PageBackground else p.CardSurface,
    primaryContainer=p.SelectedSurface, onPrimaryContainer=p.TextPrimary,
    secondary=p.AccentBrown, onSecondary=if(dark) p.PageBackground else p.CardSurface,
    secondaryContainer=p.SecondarySurface, onSecondaryContainer=p.TextPrimary,
    tertiary=p.CarbColor, onTertiary=if(dark) p.PageBackground else p.CardSurface,
    tertiaryContainer=p.SecondarySurface, onTertiaryContainer=p.TextPrimary,
    background=p.PageBackground, onBackground=p.TextPrimary,
    surface=p.CardSurface, onSurface=p.TextPrimary,
    surfaceVariant=p.SecondarySurface, onSurfaceVariant=p.TextSecondary,
    surfaceContainerLowest=p.CardSurface, surfaceContainerLow=p.CardSurface,
    surfaceContainer=p.CardSurface, surfaceContainerHigh=p.CardSurface,
    surfaceContainerHighest=p.SecondarySurface, surfaceBright=p.CardSurface,
    surfaceDim=p.SecondarySurface, surfaceTint=Color.Transparent,
    outline=p.ControlOutline, outlineVariant=p.BorderSoft,
    error=p.ErrorColor, onError=p.CardSurface, errorContainer=p.ErrorSurface, onErrorContainer=p.ErrorColor,
    inverseSurface=p.TextPrimary, inverseOnSurface=p.CardSurface, inversePrimary=if(dark) LightPalette.AccentBrown else DarkPalette.AccentBrown,
    scrim=p.ShadowColor,
)

// Unmodified local variable fonts; only regular and semibold instances.
@OptIn(ExperimentalTextApi::class)
private fun family(resource:Int)=FontFamily(
    Font(resource,weight=FontWeight.Normal,variationSettings=FontVariation.Settings(FontVariation.weight(400))),
    Font(resource,weight=FontWeight.SemiBold,variationSettings=FontVariation.Settings(FontVariation.weight(600))),
)
private val InterFont=family(R.font.inter)
private val LoraFont=family(R.font.lora)
private val BodoniFont=FontFamily(Font(R.font.bodoni_moda,FontWeight.Normal))
val NotoFallback=family(R.font.noto_sans)
private val LocalHeading=staticCompositionLocalOf {LoraFont}
val BodyFont=InterFont
val HeadingFont:FontFamily @Composable get()=LocalHeading.current
private fun text(size:Int,height:Int,weight:FontWeight=FontWeight.Normal,heading:Boolean=false,spacing:Float=0f,head:FontFamily=LoraFont)=
    TextStyle(fontFamily=if(heading) head else BodyFont,fontSize=size.sp,lineHeight=height.sp,
        fontWeight=if(heading) FontWeight.Normal else weight,letterSpacing=spacing.sp,
        fontFeatureSettings=if(heading) null else "tnum")
private fun typography(head:FontFamily)=Typography(
    displayLarge=text(48,58,FontWeight.SemiBold,spacing=-1f),
    displayMedium=text(44,54,FontWeight.SemiBold,spacing=-.8f),
    displaySmall=text(40,50,FontWeight.SemiBold,spacing=-.6f),
    headlineLarge=text(32,42,FontWeight.SemiBold,true,head=head),
    headlineMedium=text(26,35,FontWeight.SemiBold,true,head=head),
    headlineSmall=text(22,30,FontWeight.SemiBold,true,head=head),
    titleLarge=text(19,27,FontWeight.SemiBold,true,head=head),
    titleMedium=text(16,23,FontWeight.SemiBold),titleSmall=text(14,21,FontWeight.SemiBold),
    bodyLarge=text(16,24),bodyMedium=text(14,21),bodySmall=text(12,18),
    labelLarge=text(14,20,FontWeight.SemiBold),labelMedium=text(12,18,FontWeight.SemiBold),labelSmall=text(11,16,FontWeight.SemiBold),
)
@Composable fun TamaqTheme(darkTheme:Boolean?=null,content:@Composable ()->Unit) {
    val preferences=(LocalContext.current.applicationContext as TamaqApplication).preferences
    val mode by preferences.theme.collectAsStateWithLifecycle()
    val dark=darkTheme ?: when(mode) {ThemeMode.Dark->true;ThemeMode.Light->false;ThemeMode.System->isSystemInDarkTheme()}
    val palette=if(dark) DarkPalette else LightPalette
    val language=LocalConfiguration.current.locales[0].language
    val heading=if(language in listOf("ru","kk")) LoraFont else BodoniFont
    MaterialTheme(colorScheme=wellnessColorScheme(palette,dark),typography=typography(heading),
        shapes=Shapes(extraSmall=RoundedCornerShape(8.dp),small=RoundedCornerShape(12.dp),
            medium=RoundedCornerShape(WellnessSpace.control),large=RoundedCornerShape(WellnessSpace.card),extraLarge=RoundedCornerShape(24.dp))) {
        CompositionLocalProvider(LocalWellnessPalette provides palette,LocalHeading provides heading,
            LocalContentColor provides palette.TextPrimary) {content()}
    }
}
