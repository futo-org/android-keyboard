package org.futo.inputmethod.latin.uix.settings.pages

import android.icu.util.ULocale
import android.view.inputmethod.InputMethodSubtype
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.futo.inputmethod.keyboard.internal.KeyboardTextsTable
import org.futo.inputmethod.latin.MultilingualBucketSetting
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.SubtypesSetting
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.toLocale
import org.futo.inputmethod.latin.uix.FileKind
import org.futo.inputmethod.latin.uix.KeyboardLayoutPreview
import org.futo.inputmethod.latin.uix.LocalKeyboardScheme
import org.futo.inputmethod.latin.uix.ResourceHelper
import org.futo.inputmethod.latin.uix.getSetting
import org.futo.inputmethod.latin.uix.icon
import org.futo.inputmethod.latin.uix.kindTitle
import org.futo.inputmethod.latin.uix.namePreferenceKeyFor
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.ScrollableList
import org.futo.inputmethod.latin.uix.settings.SettingItem
import org.futo.inputmethod.latin.uix.settings.SettingItemGrouping
import org.futo.inputmethod.latin.uix.settings.SettingItemGroupingDirection
import org.futo.inputmethod.latin.uix.settings.SettingItemSurface
import org.futo.inputmethod.latin.uix.settings.SettingToggleDataStoreItem
import org.futo.inputmethod.latin.uix.settings.SettingToggleRaw
import org.futo.inputmethod.latin.uix.settings.SmallSettingsHeading
import org.futo.inputmethod.latin.uix.settings.Tip
import org.futo.inputmethod.latin.uix.settings.TipKind
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.pages.modelmanager.openModelImporter
import org.futo.inputmethod.latin.uix.settings.useDataStore
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsBool
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.utils.Dictionaries
import org.futo.inputmethod.latin.utils.SubtypeLocaleUtils
import org.futo.inputmethod.latin.xlm.ModelPaths
import org.futo.inputmethod.updates.openURI
import java.util.Locale

private val InputMethodSubtype.layoutSetName
    get() = SubtypeLocaleUtils.getKeyboardLayoutSetName(this)

data class LanguageOptions(
    val voiceInputModel: String?,
    val dictionary: String?,
)

@Composable
fun ConfirmResourceActionDialog(
    onDismissRequest: () -> Unit,

    onExplore: () -> Unit,
    onDelete: () -> Unit,
    onImport: () -> Unit,

    resourceKind: FileKind,
    isCurrentlySet: Boolean,
    locale: Locale
) {
    val hasBuiltInFallback = if (resourceKind == FileKind.VoiceInput) {
        ResourceHelper.BuiltInVoiceInputFallbacks[locale.language] != null
    } else if (resourceKind == FileKind.Dictionary) {
        Dictionaries.getDictionaryIfExists(LocalContext.current, locale, Dictionaries.DictionaryKind.Any) != null
    } else {
        true
    }

    AlertDialog(
        icon = {
            Icon(painterResource(id = resourceKind.icon()), contentDescription = null)
        },
        title = {
            Text(text = "${locale.displayLanguage} - ${resourceKind.kindTitle(LocalResources.current)}")
        },
        text = {
            if (isCurrentlySet) {
                Text(
                    text = when (resourceKind) {
                        FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected)
                        FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected)
                        FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected)
                        FileKind.Invalid -> ""
                    } + if (!hasBuiltInFallback) {
                        "\n\n" +
                                when (resourceKind) {
                                    FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected_no_default_warning)
                                    FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected_no_default_warning)
                                    FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected_no_default_warning)
                                    FileKind.Invalid -> ""
                                }
                    } else {
                        ""
                    }
                )
            } else {
                Text(
                    text = when (resourceKind) {
                        FileKind.VoiceInput -> stringResource(R.string.language_settings_resource_voice_input_selected_unset)
                        FileKind.Transformer -> stringResource(R.string.language_settings_resource_transformer_selected_unset)
                        FileKind.Dictionary -> stringResource(R.string.language_settings_resource_dictionary_selected_unset)
                        FileKind.Invalid -> ""
                    }
                )
            }
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(onClick = {
                onImport()
            }) {
                Text(
                    if (isCurrentlySet) {
                        stringResource(R.string.language_settings_resource_replace_button)
                    } else {
                        stringResource(R.string.language_settings_resource_import_file_button)
                    }
                )
            }
        },
        dismissButton = {
            if (isCurrentlySet) {
                TextButton(onClick = { onDelete() }) {
                    if (hasBuiltInFallback) {
                        Text(stringResource(R.string.language_settings_resource_revert_to_default_button))
                    } else {
                        Text(stringResource(R.string.language_settings_resource_remove_button))
                    }

                }
            } else {
                TextButton(onClick = { onExplore() }) {
                    Text(stringResource(R.string.language_settings_resource_explore_online_button))
                }
            }
        }
    )
}


@Composable
fun ConfirmDeleteLanguageDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    locale: Locale
) {
    AlertDialog(
        icon = {
            Icon(painterResource(id = R.drawable.trash), contentDescription = null)
        },
        title = {
            Text(
                text = stringResource(
                    R.string.language_settings_remove_language_title,
                    locale.displayLanguage
                )
            )
        },
        text = {
            Text(
                text = stringResource(
                    R.string.language_settings_remove_language_body,
                    locale.displayLanguage
                )
            )
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.language_settings_remove_language_remove_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.language_settings_remove_language_cancel_button))
            }
        }
    )
}


data class DeleteInfo(
    val locale: Locale,
    val kind: FileKind
)

val LanguageSettingsTop = listOf(
    userSettingNavigationItem(
        title = R.string.language_settings_add_language_button,
        style = NavigationItemStyle.MiscNoArrow,
        navigateTo = "addLanguage",
        grouping = SettingItemGrouping.GroupAlone,
        icon = R.drawable.plus_circle
    )
)
val LanguageSettingsBottom = listOf(
    userSettingNavigationItem(
        title = R.string.language_settings_import_resource_from_file,
        style = NavigationItemStyle.Misc,
        navigate = { nav ->
            openModelImporter(nav.context)
        },
        grouping = SettingItemGrouping.GroupFirst,
    ),
    userSettingNavigationItem(
        title = R.string.language_settings_explore_voice_input_models_online,
        style = NavigationItemStyle.Misc,
        navigate = { nav ->
            nav.context.openURI(
                FileKind.VoiceInput.getAddonUrlForLocale(null),
                true
            )
        },
        grouping = SettingItemGrouping.GroupMid,
    ),
    userSettingNavigationItem(
        title = R.string.language_settings_explore_dictionaries_online,
        style = NavigationItemStyle.Misc,
        navigate = { nav ->
            nav.context.openURI(
                FileKind.Dictionary.getAddonUrlForLocale(null),
                true
            )
        },
        grouping = SettingItemGrouping.GroupMid,
    ),
    userSettingNavigationItem(
        title = R.string.language_settings_explore_transformers_online,
        style = NavigationItemStyle.Misc,
        navigate = { nav ->
            nav.context.openURI(
                FileKind.Transformer.getAddonUrlForLocale(null),
                true
            )
        },
        grouping = SettingItemGrouping.GroupLast,
    )
)

val LanguageSettingsLite = UserSettingsMenu(
    title = R.string.language_settings_title,
    navPath = "languages", registerNavPath = false,
    settings = LanguageSettingsTop + listOf(
        userSettingNavigationItem(
            title = R.string.language_settings_manage_languages_title,
            subtitle = R.string.language_settings_manage_languages_subtitle,
            navigateTo = "languages",
            style = NavigationItemStyle.Misc
        )
    ) + LanguageSettingsBottom
)

val languageIdentities = mapOf(
    "af" to "ZA",
    "ak" to "GH",
    "ar" to "EG",
    "be" to "BY",
    "bg" to "BG",
    "cs" to "CZ",
    "cy" to "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC77\uDB40\uDC6C\uDB40\uDC73\uDB40\uDC7F",
    "da" to "DK",
    "de" to "DE",
    "dz" to "BT",
    "el" to "GR",
    "en-Shaw" to "GB",
    "es" to "ES",
    "fi" to "FI",
    "fr" to "FR",
    "ga" to "IE",
    "hi" to "IN",
    "hi-Latn" to "IN",
    "hr" to "HR",
    "hu" to "HU",
    "id" to "ID",
    "it" to "IT",
    "he" to "IL",
    "kk" to "KZ",
    "kk-Latn" to "KZ",
    "ko" to "KR",
    "ky" to "KG",
    "lt" to "LT",
    "lv" to "LV",
    "mk" to "MK",
    "mt" to "MT",
    "nb" to "NO",
    "nl" to "NL",
    "pl" to "PL",
    "ro" to "RO",
    "ru" to "RU",
    "sk" to "SK",
    "sl" to "SI",
    "sq" to "AL",
    "sr" to "RS",
    "sr-Latn" to "RS",
    "sv" to "SE",
    "tg" to "TJ",
    "th" to "TH",
    "tk" to "TM",
    "tl" to "PH",
    "tr" to "TR",
    "uk" to "UA",
    "vi" to "VN",
    "xsr" to "NP",
    "zgh" to "MA",
    "zgh-Latn" to "MA",
    "zu" to "ZA",
    "ja" to "JP",

    "zh" to "简",
    "zh-Hant" to "繁",

    "es-419" to "",
    "tkr-RU" to "",
    "eo" to "\uD83C\uDF0D",
    "ipa" to "\uD83C\uDF0D",
    "tok" to "\uD83C\uDF0D",
    "zz" to "\uD83C\uDF0D",
)

fun Locale.emoji() = when {
    toLanguageTag() in languageIdentities -> languageIdentities[toLanguageTag()] ?: ""
    country.isNotBlank() -> country.uppercase()
    else -> ""
    /*
    else -> {
        val extra = ULocale.addLikelySubtags(ULocale.forLocale(this))
        extra.country.upperase()
    }
     */
}.let { s ->
    if(s.any { it !in 'A'..'Z' }) {
        s
    } else {
        buildString {
            s.forEach { appendCodePoint(127462 + (it.code - 'A'.code)) }
        }
    }
}

@Composable
fun FirstTimeScrollIndicated(state: LazyListState, content: @Composable () -> Unit) {
    val dimColor = MaterialTheme.colorScheme.surfaceBright
    val foregroundColor = MaterialTheme.colorScheme.onSurface

    val scrolledAtAll = remember { mutableStateOf(false) }
    LaunchedEffect(state.firstVisibleItemIndex) {
        if(state.firstVisibleItemIndex > 0) scrolledAtAll.value = true
    }
    val arrow = rememberVectorPainter(Icons.Default.ArrowForward)

    val brush = remember {
        Brush.linearGradient(0.0f to dimColor.copy(alpha=0.0f), 1.0f to dimColor,
            start = Offset.Zero,
            end = Offset(Offset.Infinite.x, 0.0f))
    }
    val indicatorAlpha = animateFloatAsState(if(scrolledAtAll.value) 0.0f else 1.0f)

    Box {
        content()

        if(state.canScrollForward) {
            Box(Modifier.matchParentSize()) {
                Canvas(
                    Modifier.fillMaxHeight().width(160.dp).align(Alignment.CenterEnd)
                        .alpha(indicatorAlpha.value)
                ) {
                    val iconSize = 24.dp.toPx()
                    drawRect(brush)
                    translate(
                        size.width / 2.0f - iconSize / 2.0f,
                        size.height / 2.0f - iconSize / 2.0f
                    ) {
                        with(arrow) {
                            draw(
                                Size(iconSize, iconSize),
                                colorFilter = ColorFilter.tint(foregroundColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

private val WesternNumerals = "1234567890"
private fun getScriptNumerals(locale: Locale): String? {
    val table = KeyboardTextsTable.getTextsTable(locale)

    val numerals = WesternNumerals.mapNotNull {
        KeyboardTextsTable.getText("keyspec_symbols_${it}", table, false)
    }

    if(numerals.isNotEmpty()) return numerals.joinToString("") else return null
}

@Composable
fun languageOptionsFor(locale: Locale): LanguageOptions {
    val context = LocalContext.current
    val resources = LocalResources.current

    val voiceInputModelName = ResourceHelper.tryFindingVoiceInputModelForLocale(
        context,
        locale
    )?.name?.let { stringResource(it) }

    val dictionaryName = ResourceHelper.findKeyForLocaleAndKind(
        context,
        locale,
        FileKind.Dictionary
    )?.let {
        context.getSetting(
            FileKind.Dictionary.namePreferenceKeyFor(it),
            "Dictionary"
        ) + " " + resources.getString(R.string.language_settings_resource_imported_indicator)
    } ?: if (Dictionaries.getDictionaryIfExists(context, locale, Dictionaries.DictionaryKind.Any) != null) {
        resources.getString(R.string.language_settings_resource_builtin_dictionary_name)
    } else {
        null
    }

    /*val transformerName =
        runBlocking { ModelPaths.getModelOptions(context) }.get(locale.language)?.let {
            it.loadDetails()?.let {
                it.name + if (it.isUnsupported()) (" " + resources.getString(R.string.language_settings_resource_unsupported_indicator)) else ""
            }
        }*/

    val options = LanguageOptions(
        voiceInputModel = voiceInputModelName,
        dictionary = dictionaryName,
    )

    return options
}

@Preview(showBackground = true)
@Composable
fun LanguageScreen(localeString: String = "en", navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = LocalLifecycleOwner.current.lifecycleScope

    val inputMethods = useDataStoreValue(SubtypesSetting)
    val inputMethodList = remember(inputMethods) {
        Subtypes.layoutsMappedByLanguage(inputMethods)
    }

    val languageDeleteInfo = remember { mutableStateOf<Locale?>(null) }
    val deleteDialogInfo = remember { mutableStateOf<DeleteInfo?>(null) }
    LanguageDialogs(deleteDialogInfo, languageDeleteInfo)

    val multilingualBucket = useDataStore(MultilingualBucketSetting)

    val subtypes = inputMethodList[localeString] ?: emptyList()
    val locale = Subtypes.getLocale(localeString)
    val name = Subtypes.getLocaleDisplayName(locale, locale)


    val numerals = remember(localeString) { getScriptNumerals(locale) }
    val options = languageOptionsFor(locale)

    ScrollableList {
        ScreenTitle(name, showBack = true)


        if(subtypes.isNotEmpty()) {
            if(options.dictionary == null) {
                Tip(stringResource(R.string.language_settings_warning_language_has_no_dict), TipKind.Warning)
            }

            NavigationItem(
                title = FileKind.Dictionary.kindTitle(resources),
                subtitle = options.dictionary ?: stringResource(R.string.language_settings_resource_none),
                style = NavigationItemStyle.MiscNoArrow,
                navigate = {
                    deleteDialogInfo.value = DeleteInfo(locale, FileKind.Dictionary)
                },
                icon = painterResource(FileKind.Dictionary.icon()),
                grouping = SettingItemGrouping.GroupFirst
            )

            NavigationItem(
                title = FileKind.VoiceInput.kindTitle(resources),
                subtitle = options.voiceInputModel ?: stringResource(R.string.language_settings_resource_none),
                style = NavigationItemStyle.MiscNoArrow,
                navigate = {
                    deleteDialogInfo.value = DeleteInfo(locale, FileKind.VoiceInput)
                },
                icon = painterResource(FileKind.VoiceInput.icon()),
                grouping = SettingItemGrouping.GroupLast
            )

            if(numerals != null) {
                val useWestern = useSharedPrefsBool(Settings.PREF_USE_WESTERN_NUMERALS, false)
                SettingToggleDataStoreItem(
                    stringResource(R.string.keyboard_settings_number_row_prefer_western_numerals),
                    dataStoreItem = useWestern,
                    subtitle = if(useWestern.value) WesternNumerals else numerals,
                    grouping = SettingItemGrouping.GroupAlone
                )
            }

            val otherLocales = (inputMethodList.keys - setOf(localeString)).filter {
                ULocale.addLikelySubtags(ULocale.forLocale(it.toLocale())).script ==
                        ULocale.addLikelySubtags(ULocale.forLocale(locale)).script
            }
            if(otherLocales.isNotEmpty()) {
                SettingToggleRaw(
                    stringResource(R.string.language_settings_enable_multilingual_typing_for_this_language),
                    enabled = multilingualBucket.value.contains(localeString),
                    setValue = {
                        multilingualBucket.setValue(
                            if (it) {
                                multilingualBucket.value + setOf(localeString)
                            } else {
                                multilingualBucket.value - setOf(localeString)
                            }
                        )
                    },
                    grouping = SettingItemGrouping.GroupAlone,
                    iconographySpace = false
                )
                val displayLocale = LocalLocale.current
                if (multilingualBucket.value.contains(localeString)) {
                    otherLocales.forEach { otherLocale ->
                        SettingToggleRaw(
                            Subtypes.getLocaleDisplayName(otherLocale.toLocale(), displayLocale.platformLocale),
                            enabled = multilingualBucket.value.contains(otherLocale),
                            setValue = {
                                multilingualBucket.setValue(
                                    if (it) {
                                        multilingualBucket.value + setOf(otherLocale)
                                    } else {
                                        multilingualBucket.value - setOf(otherLocale)
                                    }
                                )
                            },
                            grouping = SettingItemGrouping.None,
                            iconographySpace = true
                        )
                    }
                }
            }
        }
        SmallSettingsHeading(stringResource(R.string.language_settings_layouts_of_this_language))

        val isAddingSubtype = remember { mutableStateOf(subtypes.isEmpty()) }

        subtypes.forEachIndexed { index, subtype ->
            SettingItem(
                icon = { /*Icon(painterResource(R.drawable.grip))*/ },
                title = Subtypes.getLayoutName(context, subtype.layoutSetName),
                grouping = SettingItemGrouping.forItem(index, subtypes.size + if(!isAddingSubtype.value) 1 else 0)
            ) {
                IconButton(onClick = {
                    Subtypes.removeLanguage(context, subtype)
                }) {
                    Icon(painterResource(R.drawable.trash), contentDescription = null)
                }
            }
        }

        if(!isAddingSubtype.value) {
            SettingItem(
                icon = { Icon(painterResource(R.drawable.plus_circle), contentDescription = null) },
                title = stringResource(R.string.language_settings_add_layout_for_this_language2),
                grouping = SettingItemGrouping.forItem(subtypes.size, subtypes.size + 1),
                onClick = { isAddingSubtype.value = true },
                content = { }
            )
        }

        if(isAddingSubtype.value) {
            val layouts = remember {
                Subtypes.findClosestLocaleLayouts(context, locale)
            }
            val lazyListState = rememberLazyListState()

            SettingItemSurface(SettingItemGrouping.GroupAlone) {
                FirstTimeScrollIndicated(lazyListState) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(), state = lazyListState,
                        verticalAlignment = Alignment.CenterVertically /* need FILL vertically */
                    ) {
                        items(layouts.size) { i ->
                            val v = layouts[i]
                            SettingItemSurface(
                                grouping = SettingItemGrouping.forItem(i, layouts.size),
                                background = LocalKeyboardScheme.current.keyboardSurface,
                                direction = SettingItemGroupingDirection.Horizontal,
                                modifier = Modifier.clickable {
                                    scope.launch {
                                        Subtypes.addLanguage(context, locale, v)
                                    }
                                    isAddingSubtype.value = false
                                }
                            ) {
                                Column(
                                    Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    KeyboardLayoutPreview(v, locale = locale)
                                    Text(Subtypes.getLayoutName(context, v))
                                }
                            }
                        }
                    }
                }
            }
        }

        if(subtypes.isNotEmpty()) {
            TextButton(onClick = {
                languageDeleteInfo.value = locale
            }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text(stringResource(R.string.language_settings_remove_this_language))
            }
        }
    }
}

@Composable
private fun LanguageDialogs(deleteDialogInfo: MutableState<DeleteInfo?>, languageDeleteInfo: MutableState<Locale?>) {
    val context = LocalContext.current
    val inputMethods = useDataStoreValue(SubtypesSetting)
    val inputMethodList = remember(inputMethods) {
        Subtypes.layoutsMappedByLanguage(inputMethods)
    }

    val multilingualBucket = useDataStore(MultilingualBucketSetting)

    val inputMethodKeys = remember(inputMethodList) { inputMethodList.keys.toList().sorted() }
    if (deleteDialogInfo.value != null) {
        val info = deleteDialogInfo.value!!
        ConfirmResourceActionDialog(
            onDismissRequest = { deleteDialogInfo.value = null },
            onExplore = {
                context.openURI(info.kind.getAddonUrlForLocale(info.locale), true)
                deleteDialogInfo.value = null
            },
            onDelete = {
                ResourceHelper.deleteResourceForLanguage(context, info.kind, info.locale)
                deleteDialogInfo.value = null
            },
            onImport = {
                openModelImporter(context)
                deleteDialogInfo.value = null
            },

            resourceKind = info.kind,
            locale = info.locale,
            isCurrentlySet = runBlocking {
                ResourceHelper.findFileForKind(
                    context,
                    info.locale,
                    info.kind
                )?.exists() == true
            }
        )
    } else if (languageDeleteInfo.value != null) {
        val info = languageDeleteInfo.value!!
        ConfirmDeleteLanguageDialog(
            locale = info,
            onDelete = {
                languageDeleteInfo.value = null

                val key = inputMethodKeys.find { localeString ->
                    Subtypes.getLocale(localeString) == info
                }

                if (key != null) {
                    val subtypes = inputMethodList[key]!!
                    subtypes.forEach { Subtypes.removeLanguage(context, it) }

                    if(multilingualBucket.value.contains(key)) {
                        multilingualBucket.value.toMutableSet().apply {
                            remove(key)
                            multilingualBucket.setValue(this)
                        }
                    }
                }
            },
            onDismissRequest = {
                languageDeleteInfo.value = null
            }
        )
    }
}


@Preview(showBackground = true)
@Composable
fun LanguagesScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val inputMethods = useDataStoreValue(SubtypesSetting)
    val inputMethodList = remember(inputMethods) {
        Subtypes.layoutsMappedByLanguage(inputMethods)
    }
    val inputMethodKeys = remember(inputMethodList) { inputMethodList.keys.toList().sorted() }

    LazyColumn() {
        item {
            ScreenTitle(
                stringResource(R.string.language_settings_title),
                showBack = true
            )
        }

        items(inputMethodKeys.size) { i ->
            val localeString = inputMethodKeys[i]
            val subtypes = inputMethodList[localeString]!!

            val locale = Subtypes.getLocale(localeString)

            val name = Subtypes.getName(subtypes.first())

            val options = languageOptionsFor(locale)

            SettingItem(
                title = name,
                onClick = {
                    navController.navigate(Route.EditLanguage(localeString))
                },
                subtitle = if(options.dictionary == null) {
                    stringResource(R.string.keyboard_actionbar_no_dictionary_installed_notice)
                } else null,
                icon = {
                    Text(locale.emoji())
                },
                content = {
                    // maybe we should do a toggle here with clickable separated
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                },
                grouping = SettingItemGrouping.forItem(i, inputMethodKeys.size)
            )
        }

        items(LanguageSettingsTop) {
            it.component()
        }

    }
}