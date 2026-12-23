package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.ui.res.stringResource
import org.futo.inputmethod.latin.HideKeyboardWhenHardKeyboardConnected
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.SettingsExporter
import org.futo.inputmethod.latin.uix.setSettingBlocking
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.SettingItemGrouping
import org.futo.inputmethod.latin.uix.settings.SmallSettingsHeading
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.settings.userSettingToggleDataStore
import org.futo.inputmethod.v2keyboard.KeyboardSettings

val MiscMenu = UserSettingsMenu(
    title = R.string.misc_settings_title,
    navPath = "misc", registerNavPath = true,
    settings = listOf(

        userSettingToggleDataStore(
            title = R.string.keyboard_settings_inline_autofill,
            subtitle = R.string.keyboard_settings_inline_autofill_subtitle,
            setting = InlineAutofillSetting,
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ),
        userSettingToggleDataStore(
            title = R.string.keyboard_settings_hide_when_hardware_keyboard_is_connected,
            setting = HideKeyboardWhenHardKeyboardConnected,
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
        ),
        userSettingNavigationItem(
            title = R.string.size_settings_reset,
            subtitle = R.string.size_settings_reset_subtitle,
            style = NavigationItemStyle.Misc,
            icon = R.drawable.close,
            navigate = { nav ->
                KeyboardSettings.values.forEach {
                    nav.context.setSettingBlocking(it.key, it.default)
                }
            },
            grouping = SettingItemGrouping.GroupAlone,
            iconographySpace = false
        ),
        userSettingDecorationOnly {
            SmallSettingsHeading(stringResource(R.string.settings_export_configuration_title))
        },
        userSettingNavigationItem(
            title = (R.string.settings_export_configuration),
            subtitle = (R.string.settings_export_configuration_subtitle),
            style = NavigationItemStyle.Misc,
            navigateTo = "exportingcfg",
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ).copy(searchTags = R.string.settings_import_export_tags),
        userSettingNavigationItem(
            title = (R.string.settings_import_configuration),
            subtitle = (R.string.settings_import_configuration_subtitle),
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                SettingsExporter.triggerImportSettings(nav.context)
            },
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
        ).copy(searchTags = R.string.settings_import_export_tags),
    )
)