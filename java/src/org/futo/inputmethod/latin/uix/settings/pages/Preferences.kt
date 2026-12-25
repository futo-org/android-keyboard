package org.futo.inputmethod.latin.uix.settings.pages

import android.content.Context
import android.media.AudioManager
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalTextInputService
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.ImeOptions
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TextInputSession
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import org.futo.inputmethod.accessibility.AccessibilityUtils
import org.futo.inputmethod.engine.IMESettingsMenu
import org.futo.inputmethod.latin.MultilingualBucketSetting
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.localeFromString
import org.futo.inputmethod.latin.settings.LongPressKey
import org.futo.inputmethod.latin.settings.LongPressKeyLayoutSetting
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.settings.Settings.PREF_KEYPRESS_SOUND_VOLUME
import org.futo.inputmethod.latin.settings.Settings.PREF_VIBRATION_DURATION_SETTINGS
import org.futo.inputmethod.latin.settings.description
import org.futo.inputmethod.latin.settings.name
import org.futo.inputmethod.latin.settings.toEncodedString
import org.futo.inputmethod.latin.settings.toLongPressKeyLayoutItems
import org.futo.inputmethod.latin.uix.AndroidTextInput
import org.futo.inputmethod.latin.uix.BasicThemeProvider
import org.futo.inputmethod.latin.uix.KeyHintsSetting
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SettingsKey
import org.futo.inputmethod.latin.uix.getSettingBlocking
import org.futo.inputmethod.latin.uix.settings.BottomSpacer
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.SettingItem
import org.futo.inputmethod.latin.uix.settings.SettingItemGrouping
import org.futo.inputmethod.latin.uix.settings.SettingRadio
import org.futo.inputmethod.latin.uix.settings.SettingSlider
import org.futo.inputmethod.latin.uix.settings.SettingSliderSharedPrefsInt
import org.futo.inputmethod.latin.uix.settings.SettingToggleRaw
import org.futo.inputmethod.latin.uix.settings.SmallSettingsHeading
import org.futo.inputmethod.latin.uix.settings.SyncDataStoreToPreferencesFloat
import org.futo.inputmethod.latin.uix.settings.SyncDataStoreToPreferencesInt
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.uix.settings.TipKind
import org.futo.inputmethod.latin.uix.settings.UserSetting
import org.futo.inputmethod.latin.uix.settings.UserSettingDialog
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.render
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsBool
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsInt
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingToggleDataStore
import org.futo.inputmethod.latin.uix.settings.userSettingToggleSharedPrefs
import org.futo.inputmethod.latin.uix.theme.Typography
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.time.Duration.Companion.milliseconds

val vibrationDurationSetting = SettingsKey(
    intPreferencesKey("vibration_duration"),
    -1
)

val keySoundVolumeSetting = SettingsKey(
    floatPreferencesKey("key_sound_volume"),
    0.0f
)

val ActionBarDisplayedSetting = SettingsKey(
    booleanPreferencesKey("enable_action_bar"),
    true
)

val InlineAutofillSetting = SettingsKey(
    booleanPreferencesKey("inline_autofill"),
    true
)

val ResizeMenuLite = UserSettingsMenu(
    title = R.string.size_settings_title,
    navPath = "resize", registerNavPath = false,
    settings = listOf(

    )
)

@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true)
@Composable
fun ResizeScreen(navController: NavHostController = rememberNavController()) {
    val textInputService = LocalTextInputService.current
    val session = remember { mutableStateOf<TextInputSession?>(null) }

    DisposableEffect(Unit) {
        session.value = textInputService?.startInput(
            TextFieldValue(""),
            imeOptions = ImeOptions.Default.copy(
                platformImeOptions = PlatformImeOptions(
                    privateImeOptions = "org.futo.inputmethod.latin.ResizeMode=1"
                )
            ),
            onEditCommand = { },
            onImeActionPerformed = { }
        )

        onDispose {
            textInputService?.stopInput(session.value ?: return@onDispose)
        }
    }

    Box {
        ScrollableList {
            ScreenTitle(stringResource(R.string.size_settings_title), showBack = true)

            PaymentSurface(
                isPrimary = false,
            ) {
                PaymentSurfaceHeading(title = stringResource(R.string.settings_tip_kind_tip))

                Text(
                    buildAnnotatedString {
                        append(stringResource(R.string.size_settings_keyboard_modes_tip))
                        append(" ")
                        appendInlineContent("icon")
                        appendLine()
                        append(stringResource(R.string.size_settings_keyboard_modes_portrait_landscape_tip))
                        appendLine()
                        append(stringResource(R.string.size_settings_resize_tip))
                    },
                    style = Typography.Body.MediumMl,
                    color = LocalContentColor.current,
                    inlineContent = mapOf(
                        "icon" to InlineTextContent(
                            Placeholder(
                                width = with(LocalDensity.current) { 24.dp.toPx().toSp() },
                                height = with(LocalDensity.current) { 24.dp.toPx().toSp() },
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            )
                        ){
                            Icon(painterResource(R.drawable.keyboard_gear), contentDescription = null)
                        }
                    ))
            }

            Spacer(Modifier.height(8.dp))
            ResizeMenuLite.render(showTitle = false)

            AndroidTextInput(allowPredictions = false, customOptions = setOf("org.futo.inputmethod.latin.ResizeMode"), autoshow = false)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DraggableSettingItem(idx: Int, item: LongPressKey, moveItem: (LongPressKey, Int) -> Unit, disable: (LongPressKey) -> Unit, dragIcon: @Composable () -> Unit, limits: IntRange) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val talkBackOn = remember {
        AccessibilityUtils.init(context)
        AccessibilityUtils.getInstance().isAccessibilityEnabled
    }

    val customActions = remember(idx, limits, item, resources) {
        buildList {
            if (idx > limits.first) {
                add(
                    CustomAccessibilityAction(
                        resources.getString(R.string.morekey_settings_move_kind_up)
                    ) {
                        moveItem(item, -1)
                        true
                    }
                )

                add(
                    CustomAccessibilityAction(
                        resources.getString(R.string.morekey_settings_move_kind_up_to_top)
                    ) {
                        moveItem(item, -100)
                        true
                    }
                )
            }
            if (idx < limits.last) {
                add(
                    CustomAccessibilityAction(
                        resources.getString(R.string.morekey_settings_move_kind_down)
                    ) {
                        moveItem(item, 1)
                        true
                    }
                )
                add(
                    CustomAccessibilityAction(
                        resources.getString(R.string.morekey_settings_move_kind_down_to_bottom)
                    ) {
                        moveItem(item, 100)
                        true
                    }
                )
            }
            add(
                CustomAccessibilityAction(
                    resources.getString(R.string.morekey_settings_disable)
                ) {
                    disable(item)
                    true
                }
            )
        }
    }

    val semantics = Modifier.clearAndSetSemantics {
        contentDescription = item.name(resources)
        stateDescription = resources.getString(
            R.string.morekey_settings_kind_position,
            (idx + 1).toString(),
            (limits.last + 1).toString()
        )

        if (talkBackOn) {
            this.customActions = customActions
        }
    }

    val dragging = remember { mutableStateOf(false) }
    val offset = remember { mutableFloatStateOf(0.0f) }
    val height = remember { mutableIntStateOf(1) }

    val pendingOffsetDiff = remember { mutableFloatStateOf(0.0f) }
    LaunchedEffect(idx, pendingOffsetDiff.floatValue) {
        if(pendingOffsetDiff.floatValue != 0.0f) {
            offset.floatValue += pendingOffsetDiff.floatValue
            pendingOffsetDiff.floatValue = 0.0f
        }
    }

    val shouldClampLower = (idx - 1) < limits.first
    val shouldClampUpper = (idx + 1) > limits.last

    SettingItem(
        title = "${idx+1}. " + item.name(resources),
        subtitle = item.description(resources),
        icon = {
            if(talkBackOn) {
                Column {
                    IconButton(onClick = { moveItem(item, -1) }) {
                        Icon(
                            Icons.Default.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.morekey_settings_move_kind_up)
                        )
                    }
                    IconButton(onClick = { moveItem(item, 1) }) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.morekey_settings_move_kind_down)
                        )
                    }
                }
            } else {
                Box(Modifier.pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            dragging.value = true
                            offset.floatValue = 0.0f
                        },
                        onDragEnd = {
                            dragging.value = false
                            offset.floatValue = 0.0f
                        },
                        onDragCancel = {
                            dragging.value = false
                            offset.floatValue = 0.0f
                        },
                        onDrag = { change, dragAmount ->
                            offset.floatValue += dragAmount.y

                            if ((offset.floatValue + pendingOffsetDiff.floatValue).absoluteValue > height.intValue) {
                                val direction = offset.floatValue.sign.toInt()
                                moveItem(
                                    item,
                                    direction
                                )
                                pendingOffsetDiff.floatValue -= height.intValue * direction
                            }

                        }
                    )
                }) {
                    dragIcon()
                }
            }
        },
        modifier = semantics
            .onSizeChanged { size -> height.intValue = size.height }
            .let { modifier ->
                if (!dragging.value) {
                    modifier
                        .background(LocalKeyboardScheme.current.surfaceTint.copy(alpha = if(idx % 2 == 0) 0.02f else 0.06f))
                } else {
                    modifier
                        .zIndex(10.0f)
                        .graphicsLayer {
                            clip = false
                            translationX = 0.0f
                            translationY = offset.floatValue.let {
                                if (shouldClampLower && it < 0.0f) 0.0f
                                else if (shouldClampUpper && it > 0.0f) 0.0f
                                else it
                            }
                        }
                        .background(
                            LocalKeyboardScheme.current.surfaceTint.copy(alpha = 0.2f)
                                .compositeOver(LocalKeyboardScheme.current.background)
                        )
                }
            }
    ) {
        IconButton(onClick = { disable(item) }) {
            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.morekey_settings_disable))
        }
    }
}

// true if ordering is met, false if not met, null if either element missing
private fun<T> List<T>.orderedSuchly(a: T, b: T): Boolean? {
    val ia = indexOf(a)
    val ib = indexOf(b)
    if(ia == -1 || ib == -1) return null
    return ib > ia
}

private fun<T> List<T>.indexOfLast(v: List<T>) = v.maxOf { indexOf(it) }

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LongPressKeyLayoutEditor(expanded: Boolean, grouping: SettingItemGrouping = SettingItemGrouping.None) {
    val context = LocalContext.current
    val setting = useDataStore(LongPressKeyLayoutSetting)

    val items = setting.value.toLongPressKeyLayoutItems()
    val isOrderedCorrectly =
        items.contains(LongPressKey.LanguageKeys) &&
                items.orderedSuchly(LongPressKey.LanguageKeys, LongPressKey.Symbols) != false &&
                items.orderedSuchly(LongPressKey.Numbers, LongPressKey.Symbols) != false &&
                items.orderedSuchly(LongPressKey.LanguageKeys, LongPressKey.MiscLetters) != false &&
                items.orderedSuchly(LongPressKey.LanguageKeys, LongPressKey.Symbols) != false &&
                items.orderedSuchly(LongPressKey.LanguageKeys, LongPressKey.QuickActions) != false &&
                items.orderedSuchly(LongPressKey.Symbols, LongPressKey.QuickActions) != false


    if(!expanded) {
        val nav = LocalNavController.current
        NavigationItem(
            title = stringResource(R.string.morekey_settings_layout2),
            subtitle = if(!isOrderedCorrectly) {
                stringResource(R.string.morekey_settings_layout2_subtitle_customized)
            } else null,
            style = NavigationItemStyle.Misc,
            grouping = grouping,
            navigate = {
                nav?.navigate(PrivateNavPaths.LongPressKeyLayout)
            },
            iconographySpace = false
        )
        return
    }

    val numberKeysHasPriority = items.getOrNull(0) == LongPressKey.Numbers
    val numbersActive = items.contains(LongPressKey.Numbers)
    val symbolsActive = items.contains(LongPressKey.Symbols)
    val actionsActive = items.contains(LongPressKey.QuickActions)
    val miscAccentsActive = items.contains(LongPressKey.MiscLetters)
    val simpleEditor = remember { mutableStateOf(isOrderedCorrectly) }

    ScreenTitle(stringResource(R.string.morekey_settings_layout2), centered = true)

    val displayLocale = LocalLocale.current
    val multilingualBucket = useDataStoreValue(MultilingualBucketSetting)
    if(multilingualBucket.size >= 2) {
        Tip(stringResource(R.string.morekey_settings_multilingual_tip, multilingualBucket.joinToString(", ") {
            Subtypes.getLocaleDisplayName(localeFromString(it), displayLocale.platformLocale)
        }), TipKind.Info)
    }

    if(simpleEditor.value) {
        SettingToggleRaw(
            stringResource(R.string.morekey_settings_layout_number_keys_priority_toggle),
            enabled = numberKeysHasPriority,
            setValue = { priority ->
                setting.setValue(items.toMutableList().also {
                    it.remove(LongPressKey.Numbers)
                    it.add(if(priority) 0 else it.indexOf(LongPressKey.LanguageKeys)+1, LongPressKey.Numbers)
                }.toEncodedString())
            },
            disabled = !numbersActive,
            iconographySpace = false,
        )

        val valueSetterFor = {insertAfter: List<LongPressKey>, value: LongPressKey ->
            { enable: Boolean ->
                setting.setValue(items.toMutableList().also {
                    if(enable) it.add(it.indexOfLast(insertAfter) + 1, value)
                    else it.remove(value)
                }.toEncodedString())
            }
        }

        SettingToggleRaw(
            stringResource(R.string.morekey_settings_kind_numbers),
            subtitle = stringResource(R.string.morekey_settings_kind_numbers_example),
            enabled = numbersActive,
            setValue = valueSetterFor(listOf(LongPressKey.LanguageKeys), LongPressKey.Numbers),
            iconographySpace = false,
        )


        SettingToggleRaw(
            stringResource(R.string.morekey_settings_kind_symbols),
            subtitle = stringResource(R.string.morekey_settings_kind_symbols_example),
            enabled = symbolsActive,
            setValue = valueSetterFor(listOf(LongPressKey.LanguageKeys, LongPressKey.Numbers), LongPressKey.Symbols),
            iconographySpace = false,
        )

        SettingToggleRaw(
            stringResource(R.string.morekey_settings_kind_actions),
            subtitle = stringResource(R.string.morekey_settings_kind_actions_example),
            enabled = actionsActive,
            setValue = valueSetterFor(listOf(LongPressKey.LanguageKeys, LongPressKey.Numbers, LongPressKey.Symbols), LongPressKey.QuickActions),
            iconographySpace = false,
        )

        SettingToggleRaw(
            stringResource(R.string.morekey_settings_kind_misc_common2),
            subtitle = stringResource(R.string.morekey_settings_kind_misc_common_example2),
            enabled = miscAccentsActive,
            setValue = valueSetterFor(listOf(LongPressKey.LanguageKeys, LongPressKey.Numbers, LongPressKey.Symbols, LongPressKey.QuickActions), LongPressKey.MiscLetters),
            iconographySpace = false,
        )

        TextButton(onClick = {
            simpleEditor.value = false
        }) {
            Text(stringResource(R.string.morekey_settings_layout_advanced_editor))
        }
    } else {
        val resources = LocalResources.current

        val dragIcon: @Composable () -> Unit = {
            Icon(Icons.Default.Menu, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f))
        }


        val moveItem: (item: LongPressKey, direction: Int) -> Unit = { item, direction ->
            val oldItems = context.getSettingBlocking(LongPressKeyLayoutSetting).toLongPressKeyLayoutItems()
            val oldIdx = oldItems.indexOf(item)

            val insertIdx = (oldIdx + direction).coerceAtLeast(0).coerceAtMost(oldItems.size - 1)

            val newItems = oldItems.filter { it != item }.toMutableList().apply {
                add(insertIdx, item)
            }.toEncodedString()

            setting.setValue(newItems)
        }

        val disable: (item : LongPressKey) -> Unit = { item ->
            if(item == LongPressKey.LanguageKeys) {
                Toast.makeText(context, "Language keys should not be disabled", Toast.LENGTH_SHORT).show()
            } else {
                val oldItems = context.getSettingBlocking(LongPressKeyLayoutSetting)
                    .toLongPressKeyLayoutItems()
                val newItems = oldItems.filter { it != item }.toEncodedString()
                setting.setValue(newItems)
            }
        }

        val enable: (item : LongPressKey) -> Unit = { item ->
            val oldItems = context.getSettingBlocking(LongPressKeyLayoutSetting).toLongPressKeyLayoutItems()

            val newItems = oldItems.filter { it != item }.toMutableList().apply {
                add(item)
            }.toEncodedString()

            setting.setValue(newItems)
        }

        if(items.isNotEmpty()) {
            Text(
                stringResource(R.string.morekey_settings_active),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Column(Modifier.semantics {
                collectionInfo = CollectionInfo(
                    rowCount = items.size,
                    columnCount = 1
                )
                contentDescription = resources.getString(R.string.morekey_settings_active)
            }) {
                items.forEachIndexed { i, v ->
                    key(v.ordinal) {
                        DraggableSettingItem(
                            idx = i,
                            item = v,
                            moveItem = moveItem,
                            disable = disable,
                            dragIcon = dragIcon,
                            limits = items.indices
                        )
                    }
                }
            }
        }

        val inactiveEntries = LongPressKey.entries.filter { !items.contains(it) }
        if(inactiveEntries.isNotEmpty()) {
            Text(
                stringResource(R.string.morekey_settings_inactive),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Column(Modifier.semantics {
                collectionInfo = CollectionInfo(
                    rowCount = inactiveEntries.size,
                    columnCount = 1
                )
                contentDescription = resources.getString(R.string.morekey_settings_inactive)
            }) {
                inactiveEntries.forEach {
                    SettingItem(
                        title = it.name(resources),
                        subtitle = it.description(resources),
                        modifier = Modifier.clearAndSetSemantics {
                            contentDescription = it.name(resources)

                            onClick(label = resources.getString(R.string.morekey_settings_reactivate)) {
                                enable(it)
                                true
                            }
                        }
                    ) {
                        IconButton(onClick = { enable(it) }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = stringResource(R.string.morekey_settings_reactivate)
                            )
                        }
                    }
                }
            }
        }

        TextButton(onClick = {
            setting.setValue(LongPressKeyLayoutSetting.default)
            simpleEditor.value = true
        }) {
            Text(stringResource(R.string.morekey_settings_reset))
        }
    }


}

private object PrivateNavPaths {
    val LongPressKeyLayout = "longpresskey_dialog"
    val LongPressDelay = "longpressdelay_dialog"
    val AutoSpaces = "autospaces_dialog"
    val SpacebarShortcut = "spacebarshortcut_dialog"
    val BackspaceShortcut = "backspaceshortcut_dialog"

    val KeypressSound = "keypresssound_dialog"
    val KeypressVibration = "keypressvibration_dialog"
}

@Composable
private fun AutoSpacesSetting(expanded: Boolean, grouping: SettingItemGrouping = SettingItemGrouping.None) {
    val altSpacesMode = useSharedPrefsInt(Settings.PREF_ALT_SPACES_MODE, Settings.DEFAULT_ALT_SPACES_MODE)
    val showingAll = remember { mutableStateOf(altSpacesMode.value == Settings.SPACES_MODE_NONE) }
    LaunchedEffect(altSpacesMode.value) {
        if(altSpacesMode.value == Settings.SPACES_MODE_NONE) {
            showingAll.value = true
        }
    }
    val autoSpaceModes = buildMap {
        put(Settings.SPACES_MODE_ALL,
            stringResource(R.string.typing_settings_auto_space_mode_auto3)
            to stringResource(R.string.typing_settings_auto_space_mode_auto3_sub)
        )
        put(Settings.SPACES_MODE_SUGGESTIONS,
            stringResource(R.string.typing_settings_auto_space_mode_suggestions3)
            to stringResource(R.string.typing_settings_auto_space_mode_suggestions3_sub))
        put(Settings.SPACES_MODE_LEGACY,
            stringResource(R.string.typing_settings_auto_space_mode_legacy3)
            to stringResource(R.string.typing_settings_auto_space_mode_legacy3_sub))

        if(!expanded || showingAll.value) put(Settings.SPACES_MODE_NONE,
            stringResource(R.string.typing_settings_auto_space_mode_none3)
            to stringResource(R.string.typing_settings_auto_space_mode_none3_sub))
    }

    if(expanded) {
        ScreenTitle(stringResource(R.string.typing_settings_auto_space_mode), showBack = false, centered = true)
        SettingRadio(
            title = null,
            options = autoSpaceModes.keys.toList(),
            optionNames = autoSpaceModes.values.toList().map { it.first },
            subtitles = autoSpaceModes.values.toList().map { it.second },
            setting = altSpacesMode,
            noGrouping = true
        )
        if(!showingAll.value) {
            TextButton(onClick = {
                showingAll.value = true
            }) {
                Text(stringResource(R.string.swipe_settings_show_unsupported))
            }
        }
    } else {
        val nav = LocalNavController.current
        NavigationItem(
            title = stringResource(R.string.typing_settings_auto_space_mode),
            subtitle = autoSpaceModes[altSpacesMode.value]?.first,
            navigate = {
                nav?.navigate(PrivateNavPaths.AutoSpaces)
            },
            style = NavigationItemStyle.MiscNoArrow,
            iconographySpace = false,
            grouping = grouping
        )
    }
}

val NumberRowSettingMenu = UserSettingsMenu(
    title = R.string.keyboard_settings_number_row_title,
    navPath = "numberRow", registerNavPath = true,
    settings = listOf(
        userSettingToggleSharedPrefs(
            R.string.keyboard_settings_show_number_row,
            default = {false},
            key = Settings.PREF_ENABLE_NUMBER_ROW,
            grouping = SettingItemGrouping.GroupAlone,
            iconographySpace = false,
        ).copy(appearsInSearch = false),

        UserSetting(name = R.string.keyboard_settings_number_row_style, visibilityCheck = {
            useSharedPrefsBool(Settings.PREF_ENABLE_NUMBER_ROW, false).value
        }) {
            val context = LocalContext.current
            val scheme = LocalKeyboardScheme.current
            val provider = remember(scheme) {
                BasicThemeProvider(context, scheme)
            }
            val keySize = with(LocalDensity.current) {
                32.dp.toPx() to 48.dp.toPx()
            }
            val keyGap = with(LocalDensity.current) {
                4.dp.toPx()
            }
            val background = remember(provider) {
                provider.keyBackground.toBitmap(
                    width = keySize.first.toInt(),
                    height = keySize.second.toInt()
                ).asImageBitmap()
            }

            val measurer = rememberTextMeasurer()
            val textSizePx = background.height / 2f
            val textSizeSp = with(LocalDensity.current) { textSizePx.toSp() }
            val color = LocalKeyboardScheme.current.onKeyboardContainer

            val textLayoutResult = listOf("1", "2", "3").map {
                measurer.measure(
                    text = it,
                    style = TextStyle(
                        fontSize = textSizeSp,
                        color = color,
                        textAlign = TextAlign.Center
                    )
                )
            }.reversed()

            val contwidth = LocalWindowInfo.current.containerDpSize.width.value - 16.0f
            val gradientStop = ((contwidth - 136.0f) / contwidth).coerceAtLeast(0.001f)
            val gradientCol1 = MaterialTheme.colorScheme.surfaceBright
            val gradientCol2 = LocalKeyboardScheme.current.keyboardSurface

            val backgroundBrush = remember(gradientStop, gradientCol1, gradientCol2) {
                Brush.linearGradient(
                    0.0f to gradientCol1,
                    (gradientStop / 2f) to gradientCol1,
                    gradientStop to gradientCol2,
                    1.0f to gradientCol2,

                    start = Offset(0.0f, 0.0f),
                    end = Offset(Float.POSITIVE_INFINITY, 0.0f)
                )
            }

            SettingRadio(
                title = stringResource(R.string.keyboard_settings_number_row_style),
                options = listOf(
                    Settings.NUMBER_ROW_MODE_DEFAULT,
                    Settings.NUMBER_ROW_MODE_CLASSIC
                ),
                optionNames = listOf(
                    stringResource(R.string.keyboard_settings_number_row_style_default),
                    stringResource(R.string.keyboard_settings_number_row_style_classic),
                ),
                setting = useSharedPrefsInt(
                    key = Settings.PREF_NUMBER_ROW_MODE,
                    default = Settings.NUMBER_ROW_MODE_DEFAULT
                ),
                backgroundBrush = backgroundBrush,
                hints = listOf(
                    {
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier.size(32.dp * 3 + 4.dp * 2, 48.dp)
                        ) {
                            textLayoutResult.forEachIndexed { index, result ->
                                val offset = size.width - (index+1) * keySize.first - index * keyGap
                                drawText(
                                    textLayoutResult = result,
                                    topLeft = Offset(
                                        x = offset + background.width / 2.0f - result.size.width / 2.0f,
                                        y = background.height / 2.0f - result.size.height / 2.0f,
                                    )
                                )
                            }

                        }
                    },
                    {
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier.size(32.dp * 3 + 4.dp * 2, 48.dp)
                        ) {
                            textLayoutResult.forEachIndexed { index, result ->
                                val offset = size.width - (index+1) * keySize.first - index * keyGap
                                drawImage(background, topLeft = Offset(offset, 0.0f))
                                drawText(
                                    textLayoutResult = result,
                                    topLeft = Offset(
                                        x = offset + background.width / 2.0f - result.size.width / 2.0f,
                                        y = background.height / 2.0f - result.size.height / 2.0f,
                                    )
                                )
                            }
                        }
                    },
                )
            )
        },
    )
)

val PreferencesSettingsMenu = UserSettingsMenu(
    title = R.string.keyboard_settings_title2,
    navPath = "keyboard", registerNavPath = true,
    dialogs = listOf(
        UserSettingDialog(PrivateNavPaths.KeypressVibration) {
            val context = LocalContext.current
            val resources = LocalResources.current
            SyncDataStoreToPreferencesInt(vibrationDurationSetting, PREF_VIBRATION_DURATION_SETTINGS)

            val view = LocalView.current
            val value = remember { mutableIntStateOf(0) }
            LaunchedEffect(value.intValue) {
                delay(100L.milliseconds)

                if(value.intValue == -1) {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                } else if(value.intValue != 0) {
                    val vibrator =
                        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    vibrator?.vibrate(value.intValue.toLong())
                }
            }

            ScreenTitle(stringResource(R.string.vibrate_on_keypress), showBack = false, centered = true)
            SettingSlider(
                title = null,
                setting = vibrationDurationSetting,
                range = -1.0f .. 100.0f,
                hardRange = -1.0f .. 2000.0f,
                transform = {
                    val result = it.roundToInt()
                    value.intValue = result
                    result
                },
                indicator = {
                    if(it == -1) {
                        resources.getString(R.string.typing_settings_vibration_strength_default)
                    } else {
                        resources.getString(R.string.abbreviation_unit_milliseconds, "$it")
                    }
                }
            )
        },

        UserSettingDialog(PrivateNavPaths.KeypressSound) {
            val context = LocalContext.current
            val resources = LocalResources.current
            SyncDataStoreToPreferencesFloat(keySoundVolumeSetting, PREF_KEYPRESS_SOUND_VOLUME)

            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val value = remember { mutableFloatStateOf(0.0f) }
            val isMuted = remember { mutableStateOf(audioManager.isStreamMute(AudioManager.STREAM_SYSTEM)) }
            val firstPlayback = remember { mutableStateOf(false) }

            LaunchedEffect(value.floatValue) {
                delay(100L.milliseconds) // debounce
                if(!firstPlayback.value) {
                    firstPlayback.value = true
                    return@LaunchedEffect
                }
                val volume = value.floatValue.let {
                    if(it == -1.0f) {
                        Settings.readDefaultKeypressSoundVolume(resources)
                    } else {
                        it
                    }
                }

                isMuted.value = audioManager.isStreamMute(AudioManager.STREAM_SYSTEM)

                if(!isMuted.value) {
                    audioManager.playSoundEffect(
                        AudioManager.FX_KEYPRESS_STANDARD,
                        volume
                    )
                }
            }

            ScreenTitle(stringResource(R.string.sound_on_keypress), showBack = false, centered = true)

            if(isMuted.value) {
                Tip(
                    stringResource(R.string.typing_settings_keypress_sound_volume_ringer_mode_warning2),
                    TipKind.Error
                )
            } else {
                Tip(
                    stringResource(R.string.typing_settings_keypress_sound_volume_vendor_warning),
                    TipKind.Info
                )
            }

            SettingSlider(
                title = null,
                setting = keySoundVolumeSetting,
                range = 0.0f .. 1.0f,
                hardRange = 0.0f .. 1.0f,
                transform = {
                    value.floatValue = it
                    if(it == 0.0f) {
                        -1.0f
                    } else {
                        it
                    }
                },
                indicator = {
                    if(it <= 0.0f) {
                        resources.getString(R.string.typing_settings_keypress_sound_volume_default)
                    } else {
                        "${(it * 100.0f).roundToInt()}%"
                    }
                }
            )
        },

        UserSettingDialog(PrivateNavPaths.BackspaceShortcut) {
            ScreenTitle(stringResource(R.string.morekey_settings_backspace_title), centered = true)

            run {
                val oldSetting = useSharedPrefsInt(
                    key = Settings.PREF_BACKSPACE_MODE,
                    default = Settings.BACKSPACE_MODE_CHARACTERS
                )

                val setting = useSharedPrefsInt(
                    key = Settings.PREF_BACKSPACE_MODE_HOLD,
                    default = oldSetting.value
                )

                SettingRadio(
                    title = stringResource(R.string.morekey_settings_spacebar_hold_shortcut),
                    options = listOf(Settings.BACKSPACE_MODE_CHARACTERS, Settings.BACKSPACE_MODE_WORDS),
                    optionNames = listOf(
                        stringResource(R.string.morekey_settings_backspace_hold_delete_characters),
                        stringResource(R.string.morekey_settings_backspace_hold_delete_words),
                    ),
                    setting = setting,
                    noGrouping = true,
                )
            }

            Box(Modifier.padding(24.dp, 6.dp)) { HorizontalDivider(color = MaterialTheme.colorScheme.outline) }

            run {
                val setting = useSharedPrefsInt(
                    key = Settings.PREF_BACKSPACE_MODE,
                    default = Settings.BACKSPACE_MODE_CHARACTERS
                )

                val deleteModes = mapOf(
                    Settings.BACKSPACE_MODE_OFF to stringResource(R.string.morekey_settings_backspace_swipe_to_delete_off),
                    Settings.BACKSPACE_MODE_CHARACTERS to stringResource(R.string.morekey_settings_backspace_swipe_to_delete_characters_full),
                    Settings.BACKSPACE_MODE_WORDS to stringResource(R.string.morekey_settings_backspace_swipe_to_delete_words_full),
                )

                SettingRadio(
                    title = stringResource(R.string.morekey_settings_spacebar_swipe_shortcut),
                    options = deleteModes.keys.toList(),
                    optionNames = deleteModes.values.toList(),
                    setting = setting,
                    noGrouping = true,
                )
            }
        },

        UserSettingDialog(PrivateNavPaths.SpacebarShortcut) {
            ScreenTitle(stringResource(R.string.morekey_settings_spacebar_title), centered = true)

            run {
                val setting = useSharedPrefsInt(
                    key = Settings.PREF_SPACEBAR_SWIPE_MODE,
                    default = remember { Settings.getInstance().current?.mSpacebarSwipeMode ?: Settings.SPACEBAR_MODE_CURSOR }
                )

                val modes = mapOf(
                    Settings.SPACEBAR_MODE_OFF to stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_off),
                    Settings.SPACEBAR_MODE_CURSOR to stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_cursor_full),
                    Settings.SPACEBAR_MODE_LANGUAGE to stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_language_full),
                )

                SettingRadio(
                    title = stringResource(R.string.morekey_settings_spacebar_swipe_shortcut),
                    options = modes.keys.toList(),
                    optionNames = modes.values.toList(),
                    setting = setting,
                    noGrouping = true,
                )
            }

            Box(Modifier.padding(24.dp, 6.dp)) { HorizontalDivider(color = MaterialTheme.colorScheme.outline) }

            run {
                val setting = useSharedPrefsInt(
                    key = Settings.PREF_SPACEBAR_HOLD_MODE,
                    default = remember { Settings.getInstance().current?.mSpacebarHoldMode ?: Settings.SPACEBAR_MODE_LANGUAGE }
                )

                val modes = mapOf(
                    Settings.SPACEBAR_MODE_CURSOR to stringResource(R.string.morekey_settings_spacebar_hold_shortcut_cursor_full),
                    Settings.SPACEBAR_MODE_LANGUAGE to stringResource(R.string.morekey_settings_spacebar_hold_shortcut_language_full),
                )

                SettingRadio(
                    title = stringResource(R.string.morekey_settings_spacebar_hold_shortcut),
                    options = modes.keys.toList(),
                    optionNames = modes.values.toList(),
                    setting = setting,
                    noGrouping = true,
                )
            }
        },

        UserSettingDialog(PrivateNavPaths.AutoSpaces) {
            AutoSpacesSetting(true)
        },

        UserSettingDialog(PrivateNavPaths.LongPressKeyLayout) {
            LongPressKeyLayoutEditor(expanded = true)
        },

        UserSettingDialog(PrivateNavPaths.LongPressDelay) {
            val resources = LocalResources.current
            SettingSliderSharedPrefsInt(
                title = stringResource(R.string.morekey_settings_duration),
                subtitle = stringResource(R.string.morekey_settings_duration_subtitle),
                key = Settings.PREF_KEY_LONGPRESS_TIMEOUT,
                default = 300,
                range = 100.0f..700.0f,
                hardRange = 25.0f..1200.0f,
                transform = { it.roundToInt() },
                indicator = { resources.getString(R.string.abbreviation_unit_milliseconds, "$it") },
                grouping = SettingItemGrouping.None,
                steps = 23
            )
        }
    ),
    settings = listOf(
        userSettingToggleDataStore(
            title = R.string.morekey_settings_show_hints2,
            subtitle = R.string.morekey_settings_show_hints_subtitle,
            setting = KeyHintsSetting,
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ).copy(searchTags = R.string.morekey_settings_show_hints_tags),

        userSettingToggleSharedPrefs(
            title = R.string.keyboard_settings_period_key2,
            subtitle = R.string.keyboard_settings_period_key_subtitle2,
            key = Settings.PREF_ENABLE_ALT_PERIOD_KEY,
            default = {false},
            grouping = SettingItemGrouping.GroupMid,
            iconographySpace = false,
        ),

        UserSetting(
            name = R.string.morekey_settings_duration,
            subtitle = R.string.morekey_settings_duration_subtitle,
        ) {
            val nav = LocalNavController.current
            val currentDuration = useSharedPrefsInt(Settings.PREF_KEY_LONGPRESS_TIMEOUT, 300)
            NavigationItem(
                title = stringResource(R.string.morekey_settings_duration),
                subtitle = stringResource(R.string.abbreviation_unit_milliseconds, currentDuration.value.toString()),
                style = NavigationItemStyle.MiscNoArrow,
                grouping = SettingItemGrouping.GroupMid,
                iconographySpace = false,
                navigate = {
                    nav?.navigate(PrivateNavPaths.LongPressDelay)
                },
            )
        },

        UserSetting(name = R.string.morekey_settings_layout2) {
            LongPressKeyLayoutEditor(expanded = false, grouping = SettingItemGrouping.GroupLast)
        },


        userSettingToggleSharedPrefs(
            title = R.string.keyboard_settings_show_number_row,
            subtitle = R.string.keyboard_settings_show_number_row_subtitle,
            key = Settings.PREF_ENABLE_NUMBER_ROW,
            default = {false},
            submenu = NumberRowSettingMenu.navPath,
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ),

        userSettingToggleSharedPrefs(
            title = R.string.keyboard_settings_show_arrow_row,
            subtitle = R.string.keyboard_settings_show_arrow_row_subtitle,
            key = Settings.PREF_ENABLE_ARROW_ROW,
            default = {false},
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
        ),

        userSettingDecorationOnly {
            SmallSettingsHeading(stringResource(R.string.settings_preferences_general_behavior_heading))
        },

        userSettingToggleSharedPrefs(
            title = R.string.auto_cap,
            subtitle = R.string.auto_cap_summary,
            key = Settings.PREF_AUTO_CAP,
            default = {true},
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ),

        userSettingToggleSharedPrefs(
            title = R.string.typing_settings_revert_correction_on_backspace,
            key = Settings.PREF_BACKSPACE_UNDO_AUTOCORRECT,
            default = {true},
            grouping = SettingItemGrouping.GroupMid,
            iconographySpace = false,
        ),

        userSettingToggleSharedPrefs(
            title = R.string.use_double_space_period,
            subtitle = R.string.use_double_space_period_summary,
            key = Settings.PREF_KEY_USE_DOUBLE_SPACE_PERIOD,
            default = {true},
            grouping = SettingItemGrouping.GroupMid,
            iconographySpace = false,
        ),

        UserSetting(
            name = R.string.typing_settings_auto_space_mode,
            component = {
                AutoSpacesSetting(false, grouping = SettingItemGrouping.GroupLast)
            }
        ),



        UserSetting(
            name = R.string.morekey_settings_backspace_swipe_and_hold_behavior_title,
            searchTagList = listOf(
                R.string.morekey_settings_backspace_hold_delete_words,
                R.string.morekey_settings_backspace_hold_delete_characters,
                R.string.morekey_settings_backspace_swipe_to_delete_words_full,
                R.string.morekey_settings_backspace_swipe_to_delete_characters_full
            )
        ) {
            val nav = LocalNavController.current

            val backspaceSwipeMode = useSharedPrefsInt(
                key = Settings.PREF_BACKSPACE_MODE,
                default = Settings.BACKSPACE_MODE_CHARACTERS
            )

            val backspaceHeldMode = useSharedPrefsInt(
                key = Settings.PREF_BACKSPACE_MODE_HOLD,
                default = backspaceSwipeMode.value
            )

            val subtitle = buildString {
                when(backspaceHeldMode.value) {
                    Settings.BACKSPACE_MODE_CHARACTERS -> append(stringResource(R.string.morekey_settings_backspace_hold_delete_characters))
                    Settings.BACKSPACE_MODE_WORDS -> append(stringResource(R.string.morekey_settings_backspace_hold_delete_words))
                }

                when(backspaceSwipeMode.value) {
                    Settings.BACKSPACE_MODE_CHARACTERS -> {
                        if(isNotEmpty()) append("; ")
                        append(stringResource(R.string.morekey_settings_backspace_swipe_to_delete_characters_full))
                    }
                    Settings.BACKSPACE_MODE_WORDS -> {
                        if(isNotEmpty()) append("; ")
                        append(stringResource(R.string.morekey_settings_backspace_swipe_to_delete_words_full))
                    }
                }
            }

            NavigationItem(
                title = stringResource(R.string.morekey_settings_backspace_swipe_and_hold_behavior_title),
                subtitle = subtitle,
                style = NavigationItemStyle.MiscNoArrow,
                navigate = { nav?.navigate(PrivateNavPaths.BackspaceShortcut) },
                grouping = SettingItemGrouping.GroupFirst,
                iconographySpace = false,
            )
        },


        UserSetting(
            name = R.string.morekey_settings_spacebar_title,
            searchTagList = listOf(
                R.string.morekey_settings_spacebar_hold_shortcut_cursor_full,
                R.string.morekey_settings_spacebar_hold_shortcut_language_full,
                R.string.morekey_settings_spacebar_swipe_shortcut_cursor_full,
                R.string.morekey_settings_spacebar_swipe_shortcut_language_full,
            )
        ) {
            val nav = LocalNavController.current

            val spacebarSwipeMode = useSharedPrefsInt(
                key = Settings.PREF_SPACEBAR_SWIPE_MODE,
                default = remember { Settings.getInstance().current?.mSpacebarSwipeMode ?: Settings.SPACEBAR_MODE_CURSOR }
            )

            val spacebarHeldMode = useSharedPrefsInt(
                key = Settings.PREF_SPACEBAR_HOLD_MODE,
                default = remember { Settings.getInstance().current?.mSpacebarHoldMode ?: Settings.SPACEBAR_MODE_LANGUAGE }
            )

            val subtitle = buildString {
                when(spacebarHeldMode.value) {
                    Settings.SPACEBAR_MODE_CURSOR -> append(stringResource(R.string.morekey_settings_spacebar_hold_shortcut_cursor_full))
                    Settings.SPACEBAR_MODE_LANGUAGE -> append(stringResource(R.string.morekey_settings_spacebar_hold_shortcut_language_full))
                }

                when(spacebarSwipeMode.value) {
                    Settings.SPACEBAR_MODE_CURSOR -> {
                        if(isNotEmpty()) append("; ")
                        append(stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_cursor_full))
                    }
                    Settings.SPACEBAR_MODE_LANGUAGE -> {
                        if(isNotEmpty()) append("; ")
                        append(stringResource(R.string.morekey_settings_spacebar_swipe_shortcut_language_full))
                    }
                }
            }

            NavigationItem(
                title = stringResource(R.string.morekey_settings_spacebar_title),
                subtitle = subtitle,
                style = NavigationItemStyle.MiscNoArrow,
                navigate = { nav?.navigate(PrivateNavPaths.SpacebarShortcut) },
                grouping = SettingItemGrouping.GroupLast,
                iconographySpace = false,
            )
        },

        userSettingDecorationOnly {
            SmallSettingsHeading(stringResource(R.string.settings_preferences_keypress_feedback_heading))
        },

        userSettingToggleSharedPrefs(
            title = R.string.popup_on_keypress,
            key = Settings.PREF_POPUP_ON,
            default = {booleanResource(R.bool.config_default_key_preview_popup)},
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ),
        userSettingToggleSharedPrefs(
            title = R.string.vibrate_on_keypress,
            key = Settings.PREF_VIBRATE_ON,
            default = {booleanResource(R.bool.config_default_vibration_enabled)},
            grouping = SettingItemGrouping.GroupMid,
            iconographySpace = false,
            submenu = PrivateNavPaths.KeypressVibration,
        ),
        userSettingToggleSharedPrefs(
            title = R.string.sound_on_keypress,
            key = Settings.PREF_SOUND_ON,
            default = {booleanResource(R.bool.config_default_sound_enabled)},
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
            submenu = PrivateNavPaths.KeypressSound,
        ),

        /*userSettingNavigationItem(
            title = R.string.size_settings_title,
            subtitle = R.string.size_settings_subtitle2,
            style = NavigationItemStyle.Misc,
            navigateTo = "resize",
            icon = R.drawable.maximize
        ),
        userSettingNavigationItem(
            title = R.string.morekey_settings_title,
            subtitle = R.string.morekey_settings_subtitle,
            style = NavigationItemStyle.Misc,
            navigateTo = "longPress",
            icon = R.drawable.arrow_up
        ),
        userSettingToggleDataStore(
            title = R.string.keyboard_settings_show_suggestion_row,
            subtitle = R.string.keyboard_settings_show_suggestion_row_subtitle,
            setting = ActionBarDisplayedSetting,
            icon = {
                Icon(painterResource(id = R.drawable.more_horizontal), contentDescription = null)
            }
        ),*/
    )
)

val TypingSettingsMenu = UserSettingsMenu(
    title = R.string.typing_settings_title,
    navPath = "typing", registerNavPath = true,
    settings = listOf(

        /*userSettingToggleDataStore(
            title = R.string.typing_settings_suggest_emojis,
            subtitle = R.string.typing_settings_suggest_emojis_subtitle,
            setting = SHOW_EMOJI_SUGGESTIONS,
            icon = {
                Icon(painterResource(id = R.drawable.smile), contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f))
            }
        ),*/

        /*
        */
    )
)

@Preview(showBackground = true)
@Composable
fun PreferencesSettingScreen(navController: NavHostController = rememberNavController()) {
    ScrollableList {
        if(IMESettingsMenu.visibilityCheck!!()) {
            ScreenTitle("", showBack = true)
            IMESettingsMenu.render(showBack = false)
            ScreenTitle(
                stringResource(
                    PreferencesSettingsMenu.title
                ),
                showBack = false
            )
        } else {
            ScreenTitle(
                stringResource(
                    PreferencesSettingsMenu.title
                ),
                showBack = true
            )
        }

        PreferencesSettingsMenu.render(showBack = false, showTitle = false)
        BottomSpacer()
    }
}