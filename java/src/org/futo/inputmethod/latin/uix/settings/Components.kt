package org.futo.inputmethod.latin.uix.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.getSettingBlocking
import org.futo.inputmethod.latin.uix.settings.BorderShineKind.None
import org.futo.inputmethod.latin.uix.theme.Typography
import kotlin.math.pow

@Composable
fun ScreenTitle(title: String, showBack: Boolean = false, centered: Boolean = false, navController: NavHostController? = LocalNavController.current ?: rememberNavController()) {
    val rowModifier = if(showBack) {
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Navigate back") {
                navController!!.navigateUp()
            }
    } else {
        Modifier.fillMaxWidth()
    }
    Row(modifier = rowModifier, horizontalArrangement = if(centered) { Arrangement.Center } else { Arrangement.Start }) {
        Spacer(modifier = Modifier.width(16.dp))

        if(showBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.align(CenterVertically))
            Spacer(modifier = Modifier.width(18.dp))
        }
        Text(title, style = Typography.Heading.Medium, modifier = Modifier
            .align(CenterVertically)
            .padding(0.dp, 16.dp))
    }
}

@Composable
fun ScreenTitleWithIcon(title: String, painter: Painter) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.width(16.dp))

        Icon(painter, contentDescription = null, modifier = Modifier.align(CenterVertically))
        Spacer(modifier = Modifier.width(18.dp))
        Text(title, style = Typography.Heading.Medium, modifier = Modifier
            .align(CenterVertically)
            .padding(0.dp, 16.dp))
    }
}

enum class TipKind(val icon: ImageVector?, val header: Int?, val bgColor: (ColorScheme) -> Color) {
    Info(Icons.Default.Info, R.string.settings_tip_kind_tip, { it.surfaceContainerHigh }),
    Warning(Icons.Default.Warning, R.string.settings_tip_kind_warning, { it.primaryContainer }),
    Error(Icons.Default.Close, R.string.settings_tip_kind_error, { it.errorContainer }),
    None(null, null, { it.surfaceContainerHigh }),
    WhatsNew(null, R.string.settings_tip_kind_news, { it.primaryContainer })
}

@Composable
fun Tip(text: String, kind: TipKind, onAction: (() -> Unit)? = null, actionText: Int = R.string.settings_whats_new_read_more, onDismiss: (() -> Unit)? = null, dismissText: Int = R.string.manual_update_notice_dismiss_notice_button) {
    val bgColor = kind.bgColor(MaterialTheme.colorScheme)
    val fgColor = contentColorFor(bgColor)

    Surface(
        color = bgColor, modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp), shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if(kind.icon != null && kind.header != null)
                Row(Modifier.align(Alignment.CenterHorizontally).alpha(0.67f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(kind.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(stringResource(kind.header), style = Typography.SmallMl.copy(fontWeight = FontWeight.Medium))
                }
            Text(
                text,
                style = Typography.Body.RegularMl,
                color = fgColor
            )
            Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if(onAction != null) {
                    Button(onClick = onAction) {
                        Text(stringResource(actionText))
                    }
                }

                if(onDismiss != null) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(dismissText))
                    }
                }
            }
        }
    }
}



@Composable
fun SpacedColumn(gap: Dp, modifier: Modifier = Modifier, horizontalAlignment: Alignment.Horizontal = Alignment.Start, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap), horizontalAlignment = horizontalAlignment) {
        content()
    }
}

enum class SettingItemGroupingDirection(val prepadding: PaddingValues, val postpadding: PaddingValues) {
    Vertical(PaddingValues(8.dp, 1.5.dp), PaddingValues(12.dp, 4.dp)),
    Horizontal(PaddingValues(1.5.dp, 8.dp), PaddingValues(4.dp, 12.dp)),
}

enum class SettingItemGrouping(val drawBg: Boolean, val startAway: Boolean, val endAway: Boolean) {
    None(false, false, false),
    GroupFirst(true, true, false),
    GroupMid(true, false, false),
    GroupLast(true, false, true),
    GroupAlone(true, true, true);

    companion object {
        fun forItem(i: Int, len: Int) = when {
            i == 0 && i == len-1 -> GroupAlone
            i == 0 -> GroupFirst
            i == len-1 -> GroupLast
            else -> GroupMid
        }
    }

    @Composable
    fun effective() = when {
        this == None -> this
        LocalIsInSearch.current -> None
        else -> this
    }

    val verticalShine = when {
        startAway && endAway -> BorderShineKind.OutwardBoth
        startAway -> BorderShineKind.OutwardTop
        endAway -> BorderShineKind.OutwardBottom
        else -> BorderShineKind.None
    }

    val verticalShape = RoundedCornerShape(
        if(startAway) 16.dp else 2.dp,
        if(startAway) 16.dp else 2.dp,
        if(endAway) 16.dp else 2.dp,
        if(endAway) 16.dp else 2.dp,
    )
    val horizontalShape = RoundedCornerShape(
        if(startAway) 16.dp else 2.dp,
        if(endAway) 16.dp else 2.dp,
        if(endAway) 16.dp else 2.dp,
        if(startAway) 16.dp else 2.dp,
    )

    val verticalGap = PaddingValues(
        0.dp,
        if(startAway) 8.dp else 0.dp,
        0.dp,
        if(endAway) 8.dp else 0.dp
    )
    val horizontalGap = PaddingValues(
        if(startAway) 8.dp else 0.dp,
        0.dp,
        if(endAway) 8.dp else 0.dp,
        0.dp
    )
}

val LocalIsInSearch = compositionLocalOf { false }
val LocalAddIconographySpace = compositionLocalOf { true }
@Composable
fun SmallSettingsHeading(title: String, inSettingItemSurface: Boolean = false,) {
    Text(title, style = Typography.SmallMl.copy(fontWeight = FontWeight.Medium), modifier = Modifier.padding(24.dp, 8.dp, 16.dp, 0.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}


@Composable
fun SmallSettingsSubtext(title: String) {
    Text(title, style = Typography.SmallMl.copy(fontWeight = FontWeight.Normal), modifier = Modifier.padding(24.dp, 8.dp, 16.dp, 0.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

enum class BorderShineColorToken {
    Bright,
    Dark,
    BrightTransparent,
    DarkTransparent;


    @Composable
    fun resolve(): Color = when(this) {
        Bright -> LocalKeyboardScheme.current.brightHighlight
        BrightTransparent -> LocalKeyboardScheme.current.brightHighlight.copy(alpha = 0.0f)

        Dark -> LocalKeyboardScheme.current.darkHighlight
        DarkTransparent -> LocalKeyboardScheme.current.darkHighlight.copy(alpha = 0.0f)
    }
}

enum class BorderShineKind(val topColor: BorderShineColorToken, val bottomColor: BorderShineColorToken) {
    OutwardTop(BorderShineColorToken.Bright, BorderShineColorToken.BrightTransparent),
    OutwardBottom(BorderShineColorToken.DarkTransparent, BorderShineColorToken.Dark),
    OutwardBoth(BorderShineColorToken.Bright, BorderShineColorToken.Dark),
    InwardTop(BorderShineColorToken.Dark, BorderShineColorToken.DarkTransparent),
    InwardBottom(BorderShineColorToken.BrightTransparent, BorderShineColorToken.Bright),
    InwardBoth(BorderShineColorToken.Dark, BorderShineColorToken.Bright),
    None(BorderShineColorToken.DarkTransparent, BorderShineColorToken.DarkTransparent);


    @Composable
    fun gradient(): Brush {
        val topColorResolved = topColor.resolve()
        val bottomColorResolved = bottomColor.resolve()
        return remember(this, topColorResolved, bottomColorResolved) {
            if(this == None)
                SolidColor(Color.Transparent)
            else
                Brush.linearGradient(
                    0.1f to topColorResolved,
                    0.9f to bottomColorResolved,
                    start = Offset.Zero,
                    end = Offset(0.0f, Offset.Infinite.y)
                )
        }
    }
}

private val NoneBorderStroke = BorderStroke(0.dp, Color.Transparent)
@Composable
fun BorderShineKind?.stroke() = if(this == null || this == None) NoneBorderStroke else BorderStroke(Dp.Hairline, gradient())

@Composable
fun SettingItemSurface(grouping: SettingItemGrouping,
                       modifier: Modifier = Modifier,
                       direction: SettingItemGroupingDirection = SettingItemGroupingDirection.Vertical,
                       background: Color? = null,
                       backgroundBrush: Brush? = null,
                       content: @Composable () -> Unit
) {
    val effectiveGrouping = grouping.effective()

    val border = when(direction) {
        SettingItemGroupingDirection.Vertical -> effectiveGrouping.verticalShine.stroke()
        SettingItemGroupingDirection.Horizontal -> NoneBorderStroke
    }

    val backgroundColor = background ?: when {
        effectiveGrouping.drawBg -> MaterialTheme.colorScheme.surfaceBright
        else -> Color.Transparent
    }

    val gap = when(direction) {
        SettingItemGroupingDirection.Vertical -> effectiveGrouping.verticalGap
        SettingItemGroupingDirection.Horizontal -> effectiveGrouping.horizontalGap
    }

    val shape = when(direction) {
        SettingItemGroupingDirection.Vertical -> effectiveGrouping.verticalShape
        SettingItemGroupingDirection.Horizontal -> effectiveGrouping.horizontalShape
    }

    Box(Modifier.padding(gap)) {
        Row(
            modifier = modifier
                //.fillMaxWidth()
                , verticalAlignment = CenterVertically
        ) {
            Box(
                modifier = Modifier.padding(direction.prepadding)
                    .let {
                        if(backgroundBrush != null) {
                            it.background(backgroundBrush, shape)
                        } else {
                            it.background(backgroundColor, shape)
                        }
                    }
                    .border(border, shape)
                    .padding(direction.postpadding)
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingItemTitles(title: String, subtitle: String? = null, subcontent: (@Composable () -> Unit)? = null, modifier: Modifier = Modifier) {
    val textColor = MaterialTheme.colorScheme.onSurface
    val subTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    SpacedColumn(0.dp, modifier = modifier) {
        Text(
            title,
            style = Typography.Subheading.MediumMl,
            color = textColor,
            modifier = Modifier.heightIn(min = 24.dp)
        )

        if (subtitle != null) {
            Text(
                subtitle,
                style = Typography.SmallMl,
                color = subTextColor
            )
        } else if (subcontent != null) {
            subcontent()
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    disabled: Boolean = false,
    subcontent: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    onSubmenuNavigate: (() -> Unit)? = null,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
    background: Color? = null,
    backgroundBrush: Brush? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val spaceForIcon = if(LocalIsInSearch.current) true else (iconographySpace ?: LocalAddIconographySpace.current)
    val effectiveGrouping = grouping.effective()

    SettingItemSurface(grouping, background = background, backgroundBrush = backgroundBrush, modifier = modifier
        .heightIn(when {
            compact -> 48.dp
            effectiveGrouping.drawBg -> 72.dp
            else -> 68.dp
        })
        .height(intrinsicSize = IntrinsicSize.Min)
        .let {
            if(onClick != null && onSubmenuNavigate == null) {
                it.clickable(enabled = !disabled, onClick = {
                    if (!disabled) {
                        onClick()
                    }
                })
            } else if(onSubmenuNavigate != null) {
                it.clickable(enabled = !disabled, onClick = {
                    if (!disabled) {
                        onSubmenuNavigate()
                    }
                })
            } else {
                it
            }
        }
    ) {
        Row(verticalAlignment = CenterVertically) {
            Row(verticalAlignment = CenterVertically, modifier = Modifier.weight(1.0f).fillMaxHeight()) {
                if(spaceForIcon) {
                    Column(
                        modifier = Modifier
                            .width(48.dp)
                            .align(CenterVertically)
                    ) {
                        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            if (icon != null) {
                                icon()
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                } else {
                    Spacer(Modifier.width(4.dp))
                }

                SettingItemTitles(title, subtitle, subcontent, modifier = Modifier.padding(
                    0.dp, if(effectiveGrouping.drawBg) 8.dp else 0.dp
                ).alpha(if(disabled) 0.5f else 1.0f))

                if (onSubmenuNavigate != null) {
                    Spacer(Modifier.width(8.dp))
                }
            }

            if (onSubmenuNavigate != null) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline
                )
                Spacer(Modifier.width(4.dp))
                VerticalDivider(
                    Modifier.height(32.dp),
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(Modifier.width(4.dp))

            Row(Modifier.let {
                if (onSubmenuNavigate != null && onClick != null) {
                    it.clickable(enabled = !disabled, onClick = {
                        if (!disabled) {
                            onClick()
                        }
                    })
                } else {
                    it
                }
            }.fillMaxHeight()) {
                if (onSubmenuNavigate != null) {
                    Spacer(Modifier.width(8.dp))
                }
                Box(
                    modifier = Modifier.align(CenterVertically),
                    contentAlignment = Alignment.Center
                ) {
                    content()
                }

                Spacer(modifier = Modifier.width(12.dp))
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

@Composable
fun SettingToggleRaw(
    title: String,
    enabled: Boolean,
    setValue: (Boolean) -> Unit,
    subtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
    compact: Boolean = false,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
) {
    SettingItem(
        title = title,
        subtitle = subtitle,
        onClick = {
            if (!disabled) {
                setValue(!enabled)
            }
        },
        icon = icon,
        modifier = Modifier.let {
            if(onSubmenuNavigate == null) {
                it.clearAndSetSemantics {
                    this.text = AnnotatedString("$title. ${subtitle ?: ""}")
                    this.role = Role.Switch
                    this.toggleableState = ToggleableState(enabled)
                }
            } else {
                it
            }
        },
        onSubmenuNavigate = onSubmenuNavigate,
        compact = compact,
        grouping = grouping,
        iconographySpace = iconographySpace,
    ) {
        Switch(checked = enabled, onCheckedChange = {
            if (!disabled) {
                setValue(!enabled)
            }
        }, enabled = !disabled)
    }
}

@Composable
fun SettingToggleDataStoreItem(
    title: String,
    dataStoreItem: DataStoreItem<Boolean>,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
) {
    val (enabled, setValue) = dataStoreItem

    val subtitleValue = if (!enabled && disabledSubtitle != null) {
        disabledSubtitle
    } else {
        subtitle
    }

    SettingToggleRaw(title, enabled, { setValue(it) }, subtitleValue, disabled, icon, onSubmenuNavigate,
        grouping = grouping,
        iconographySpace = iconographySpace,)
}

@Composable
fun SettingToggleDataStore(
    title: String,
    setting: SettingsKey<Boolean>,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
) {
    key(setting) {
        SettingToggleDataStoreItem(
            title,
            useDataStore(setting.key, setting.default),
            subtitle,
            disabledSubtitle,
            disabled,
            icon,
            onSubmenuNavigate,
            grouping = grouping,
            iconographySpace = iconographySpace,
        )
    }
}

@Composable
fun SettingToggleSharedPrefs(
    title: String,
    key: String,
    default: Boolean,
    subtitle: String? = null,
    disabledSubtitle: String? = null,
    disabled: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    onSubmenuNavigate: (() -> Unit)? = null,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
) {
    key(key) {
        SettingToggleDataStoreItem(
            title, useSharedPrefsBool(key, default), subtitle, disabledSubtitle, disabled, icon, onSubmenuNavigate,
            grouping = grouping,
            iconographySpace = iconographySpace,
        )
    }
}

@Composable
fun<T> SettingRadio(
    title: String?,
    options: List<T>,
    optionNames: List<String>,
    setting: DataStoreItem<T>,
    modifier: Modifier = Modifier,
    hints: List<@Composable () -> Unit>? = null,
    subcontent: List<@Composable () -> Unit>? = null,
    subtitles: List<String>? = null,
    background: Color? = null,
    backgroundBrush: Brush? = null,
    noGrouping: Boolean = false,
) {
    if(title != null) SmallSettingsHeading(title)
    Column {
        options.zip(optionNames).forEachIndexed { i, it ->
            SettingItem(title = it.second, subtitle = subtitles?.get(i), onClick = { setting.setValue(it.first) }, icon = {
                RadioButton(selected = setting.value == it.first, onClick = null)
            }, modifier = modifier.clearAndSetSemantics {
                this.text = AnnotatedString(it.second)
                this.role = Role.RadioButton
                this.selected = setting.value == it.first
            }, subcontent = subcontent?.getOrNull(i),
            grouping = if(noGrouping) SettingItemGrouping.None else SettingItemGrouping.forItem(i, options.size),
            iconographySpace = true, background = background, backgroundBrush = backgroundBrush) {
                hints?.getOrNull(i)?.invoke()
            }
        }
    }
}

@Composable
fun<T: Number> SettingSliderForDataStoreItem(
    title: String?,
    item: DataStoreItem<T>,
    default: T,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> T,
    indicator: (T) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    subtitle: String? = null,
    steps: Int = 0,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
) {

    val (value, setValue) = item
    var virtualValue by remember { mutableFloatStateOf(value.toFloat().let {
        if(it == Float.POSITIVE_INFINITY || it == Float.NEGATIVE_INFINITY) {
            it
        } else {
            it.pow(1.0f / power)
        }
    }) }
    var isTextFieldVisible by remember { mutableStateOf(false) }
    var hasTextFieldFocusedYet by remember { mutableStateOf(false) }
    var textFieldValue by remember(value) {
        val s = value.toString()
        mutableStateOf(TextFieldValue(
            s,
            selection = TextRange(0, s.length)
        ))
    }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isTextFieldVisible) {
        if(isTextFieldVisible) focusRequester.requestFocus()
    }

    SettingItemSurface(grouping) {
        Column {
            if(title != null) {
                if (grouping.drawBg) {
                    SettingItemTitles(title, subtitle, modifier = Modifier.padding(4.dp, 8.dp))
                } else {
                    ScreenTitle(title, showBack = false)
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            style = Typography.Body.MediumMl,
                            modifier = Modifier.padding(12.dp, 0.dp)
                        )
                    }
                }
            }
            Row(modifier = Modifier.padding(4.dp, 0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                val col = LocalKeyboardScheme.current.outline

                // clickable indicator
                val drawUnderline: DrawScope.() -> Unit = remember {{
                    drawLine(col, Offset(0.0f, size.height), Offset(size.width, size.height))
                }}

                if (isTextFieldVisible) {
                    val apply = {
                        if (isTextFieldVisible) {
                            val number = textFieldValue.text.trim().toFloatOrNull()
                            val newValue = if (number != null) {
                                transform(number.coerceIn(hardRange))
                            } else {
                                default
                            }

                            setValue(newValue)
                            virtualValue = newValue.toFloat().pow(1.0f / power)

                            isTextFieldVisible = false
                            textFieldValue = TextFieldValue()
                        }
                    }

                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { textFieldValue = it },
                        modifier = Modifier
                            .widthIn(64.dp)
                            .align(CenterVertically)
                            .focusRequester(focusRequester)
                            .onFocusChanged {
                                if (it.isFocused) hasTextFieldFocusedYet = true
                                else if (!it.isFocused && hasTextFieldFocusedYet) apply()
                            }
                            .drawBehind(drawUnderline)
                            .padding(8.dp, 4.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                apply()
                            }
                        ),
                        singleLine = true,
                        textStyle = Typography.SmallMl.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                    )
                } else {
                    Text(
                        text = indicator(value),
                        modifier = Modifier
                            .widthIn(64.dp)
                            .align(CenterVertically)
                            .clickable {
                                hasTextFieldFocusedYet = false
                                isTextFieldVisible = true
                            }
                            .drawBehind(drawUnderline)
                            .padding(8.dp, 4.dp),
                        style = Typography.SmallMl
                    )
                }
                Slider(
                    value = virtualValue,
                    onValueChange = {
                        virtualValue = it
                        setValue(transform(it.pow(power)))
                    },
                    valueRange = range.start.pow(1.0f / power)..range.endInclusive.pow(1.0f / power),
                    enabled = !isTextFieldVisible,
                    modifier = Modifier.weight(1.0f),
                    steps = steps
                )
            }
        }
    }
}



@Composable
fun<T: Number> SettingSlider(
    title: String?,
    setting: SettingsKey<T>,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> T,
    indicator: (T) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    subtitle: String? = null,
    steps: Int = 0,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
) {
    SettingSliderForDataStoreItem(
        title = title,
        item = useDataStore(setting, blocking = true),
        default = setting.default,
        range = range,
        transform = transform,
        indicator = indicator,
        hardRange = hardRange,
        power = power,
        subtitle = subtitle,
        steps = steps,
        grouping = grouping,
    )
}

@Composable
fun SettingSliderSharedPrefsInt(
    title: String,
    key: String,
    default: Int,
    range: ClosedFloatingPointRange<Float>,
    transform: (Float) -> Int,
    indicator: (Int) -> String = { it.toString() },
    hardRange: ClosedFloatingPointRange<Float> = range,
    power: Float = 1.0f,
    subtitle: String? = null,
    steps: Int = 0,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
) {
    SettingSliderForDataStoreItem(
        title = title,
        item = useSharedPrefsInt(key, default),
        default = default,
        range = range,
        transform = transform,
        indicator = indicator,
        hardRange = hardRange,
        power = power,
        subtitle = subtitle,
        steps = steps,
        grouping = grouping,
    )
}

@Composable
fun ScrollableList(modifier: Modifier = Modifier, spacing: Dp = 0.dp, horizontalAlignment: Alignment.Horizontal = Alignment.Start, fillMaxSize: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .let { if(fillMaxSize) it.fillMaxSize() else it }
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = horizontalAlignment
    ) {
        content()
    }
}

@Composable
fun SettingListLazy(content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
    ) {
        content()
    }
}


enum class NavigationItemStyle {
    HomePrimary,
    HomeSecondary,
    HomeTertiary,
    MiscNoArrow,
    Misc,
    ExternalLink,
    Mail
}

object NavigationItemColors {
    data class NavItemColors(val Primary: Color, val Secondary: Color, val Tertiary: Color, val OnPrimary: Color, val OnSecondary: Color, val OnTertiary: Color)
    val Dark = NavItemColors(
        Primary = Color(0xFF60B0FF),
        OnPrimary = Color(0xFF001d35),
        Secondary = Color(0xFF47F68F),
        OnSecondary = Color(0xFF00210d),
        Tertiary = Color(0xFFFFC53E),
        OnTertiary = Color(0xFF261900),
    )
    val Light = NavItemColors(
        Primary = Color(0xFFA5BAFA),
        OnPrimary = Color(0xFF001849),
        Secondary = Color(0xFFc4ffc4),
        OnSecondary = Color(0xFF002107),
        Tertiary = Color(0xFFf6e4bc),
        OnTertiary = Color(0xFF231b03),
    )
}

@Composable
fun NavigationItem(title: String, style: NavigationItemStyle, navigate: () -> Unit, icon: Painter? = null, subtitle: String? = null, compact: Boolean = false, grouping: SettingItemGrouping = SettingItemGrouping.None,
        iconographySpace: Boolean? = null,) {
    val scheme = if(MaterialTheme.colorScheme.surfaceContainer.luminance() > 0.5) {
        NavigationItemColors.Light
    } else {
        NavigationItemColors.Dark
    }
    SettingItem(
        title = title,
        subtitle = subtitle,
        onClick = navigate,
        compact = compact,
        grouping = grouping,
        iconographySpace = iconographySpace,
        icon = {
            icon?.let {
                val circleColor = when(style) {
                    NavigationItemStyle.HomePrimary ->   scheme.Primary
                    NavigationItemStyle.HomeSecondary -> scheme.Secondary
                    NavigationItemStyle.HomeTertiary ->  scheme.Tertiary

                    NavigationItemStyle.MiscNoArrow,
                    NavigationItemStyle.Misc,
                    NavigationItemStyle.ExternalLink,
                    NavigationItemStyle.Mail -> Color.Transparent
                }

                val iconColor = when(style) {
                    NavigationItemStyle.HomePrimary ->   scheme.OnPrimary
                    NavigationItemStyle.HomeSecondary -> scheme.OnSecondary
                    NavigationItemStyle.HomeTertiary ->  scheme.OnTertiary

                    NavigationItemStyle.MiscNoArrow,
                    NavigationItemStyle.Mail,
                    NavigationItemStyle.ExternalLink,
                    NavigationItemStyle.Misc -> LocalContentColor.current.copy(alpha = 0.75f)
                }

                Canvas(modifier = Modifier.size(50.dp)) {
                    drawCircle(circleColor, this.size.maxDimension / 2.4f)
                    val iconSize = icon.intrinsicSize * 1.05f
                    translate(
                        left = this.size.width / 2.0f - iconSize.width / 2.0f,
                        top = this.size.height / 2.0f - iconSize.height / 2.0f
                    ) {
                        with(icon) {
                            draw(iconSize, colorFilter = ColorFilter.tint(iconColor))
                        }
                    }
                }
            }
        }
    ) {
        when(style) {
            NavigationItemStyle.Misc -> Icon(Icons.Default.ArrowForward, contentDescription = null)
            NavigationItemStyle.Mail -> Icon(Icons.Default.Send, contentDescription = null)
            NavigationItemStyle.ExternalLink -> Icon(painterResource(R.drawable.external_link), contentDescription = null)
            else -> {}
        }
    }
}

@Composable
fun SettingTextField(title: String, placeholder: String, field: SettingsKey<String>) {
    val context = LocalContext.current

    val personalDict = useDataStore(field)
    val textFieldValue = remember { mutableStateOf(context.getSettingBlocking(
        field.key, field.default)) }

    LaunchedEffect(textFieldValue.value) {
        personalDict.setValue(textFieldValue.value)
    }

    ScreenTitle(title)

    TextField(
        value = textFieldValue.value,
        onValueChange = {
            textFieldValue.value = it
        },
        placeholder = { Text(placeholder) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp, 4.dp),
    )
}

/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun<T> DropDownPicker(
    label: String,
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        },
        modifier = modifier
    ) {
        TextField(
            readOnly = true,
            value = selection?.let(getDisplayName) ?: "None",
            onValueChange = { },
            label = if (label.isNotBlank()) {
                { Text(label) }
            } else {
                null
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors(
                focusedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedIndicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            modifier = Modifier.menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = {
                        Text(getDisplayName(selectionOption))
                    },
                    onClick = {
                        onSet(selectionOption)
                        expanded = false
                    }
                )
            }
        }
    }
}*/

@Composable
fun CollapsibleSection(title: String, modifier: Modifier = Modifier, section: @Composable ColumnScope.() -> Unit) {
    val resources = LocalResources.current
    var expanded by remember { mutableStateOf(false) }

    Column {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable {
                expanded = !expanded
            }.padding(16.dp).semantics {
                stateDescription = resources.getString(
                    if(expanded)
                        R.string.setting_section_expanded
                    else
                        R.string.setting_section_collapsed
                )
                role = Role.DropdownList
            }
        ) {
            RotatingChevronIcon(expanded, tint = LocalContentColor.current)

            Spacer(Modifier.width(16.dp))

            Text(
                text = title,
                style = Typography.Body.Regular,
                color = LocalContentColor.current,
                modifier = Modifier.weight(1.0f)
            )
        }

        AnimatedVisibility(expanded, enter = expandVertically(), exit = shrinkVertically()) {
            Column {
                section()
            }
        }
    }
}


private val DropDownShape = RoundedCornerShape(12.dp)
@Composable
fun<T> DropDownPicker(
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    scrollableOptions: Boolean = false,
    modifier: Modifier = Modifier
) {
    val resources = LocalResources.current
    var expanded by remember { mutableStateOf(false) }

    SpacedColumn(4.dp, modifier = modifier.semantics {
        role = Role.DropdownList
    }) {
        Row(
            Modifier.fillMaxWidth().background(
                MaterialTheme.colorScheme.surfaceContainerHighest, DropDownShape
            ).border(
                if(expanded) { 2.dp } else { 1.dp },
                MaterialTheme.colorScheme.outline,
                DropDownShape
            ).heightIn(min = 44.dp).clip(DropDownShape).clickable {
                expanded = !expanded
            }.padding(16.dp).semantics {
                stateDescription = resources.getString(
                    if(expanded)
                        R.string.setting_section_expanded
                    else
                        R.string.setting_section_collapsed
                )
                role = Role.DropdownList
            }
        ) {
            if(selection != null) {
                Text(
                    text = getDisplayName(selection),
                    style = Typography.Body.Regular,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.0f)
                )
            } else {
                Spacer(Modifier.weight(1.0f))
            }

            RotatingChevronIcon(expanded, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        AnimatedVisibility(expanded, enter = fadeIn(), exit = fadeOut()) {
            val scrollState = rememberScrollState()
            Column(Modifier.let {
                if(scrollableOptions) {
                    it.verticalScroll(scrollState)
                } else {
                    it
                }
            }) {
                Spacer(Modifier.height(9.dp))
                Column(
                    Modifier.fillMaxWidth().background(
                        MaterialTheme.colorScheme.surfaceContainerHighest, DropDownShape
                    ).border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        DropDownShape
                    ).clip(DropDownShape)
                ) {
                    options.forEach {
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 44.dp).background(
                                if(selection == it) {
                                    LocalKeyboardScheme.current.onSurfaceTransparent
                                } else {
                                    Color.Transparent
                                }
                            ).clickable {
                                onSet(it)
                                expanded = false
                            }.padding(16.dp).semantics {
                                selected = selection == it
                                role = Role.DropdownList
                            }
                        ) {
                            Text(
                                getDisplayName(it),
                                style = Typography.Body.Regular,
                                color = if(selection == it) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun<T> DropDownPickerSettingItem(
    label: String,
    options: List<T>,
    selection: T?,
    onSet: (T) -> Unit,
    getDisplayName: (T) -> String,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
    grouping: SettingItemGrouping = SettingItemGrouping.None,
    iconographySpace: Boolean? = null,
) {
    SettingItem(
        title = label,
        icon = icon,
        subcontent = {
            DropDownPicker(options, selection, onSet, getDisplayName)
        },
        modifier = modifier,
        grouping = grouping,
        iconographySpace = iconographySpace,
    ) {

    }
}

@Composable
fun RotatingChevronIcon(isExpanded: Boolean, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) -180f else 0f
    )

    Icon(
        painter = painterResource(R.drawable.chevron_down),
        contentDescription = null,
        modifier = modifier.rotate(rotation),
        tint = tint
    )
}