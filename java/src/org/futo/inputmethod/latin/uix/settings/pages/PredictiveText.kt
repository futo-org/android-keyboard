package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.runtime.Composable
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.settings.Settings
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.SettingItemGrouping
import org.futo.inputmethod.latin.uix.settings.SmallSettingsSubtext
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.useSharedPrefsBool
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.settings.userSettingToggleSharedPrefs

val visibilityCheckLMEnabled = @Composable {
    useSharedPrefsBool(Settings.PREF_KEY_USE_TRANSFORMER_LM, true).value
}

val MyWordsMenu = UserSettingsMenu(
    title = R.string.word_settings_title,
    navPath = "myWords", registerNavPath = true,
    settings = listOf(
        userSettingToggleSharedPrefs(
            title = R.string.use_personalized_dicts,
            subtitle = R.string.use_personalized_dicts_summary,
            key = Settings.PREF_KEY_USE_PERSONALIZED_DICTS,
            default = {true},
            grouping = SettingItemGrouping.GroupAlone,
            iconographySpace = false,
        ),

        userSettingNavigationItem(
            title = R.string.edit_personal_dictionary,
            style = NavigationItemStyle.Misc,
            navigate = { nav ->
                nav.navigate("pdict")
            },
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ),

        userSettingNavigationItem(
            title = R.string.prediction_settings_word_blacklist,
            style = NavigationItemStyle.Misc,
            navigateTo = "blacklist",
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
        ),

        /* TODO userSettingNavigationItem(
            title = R.string.prediction_settings_text_replacement,
            style = NavigationItemStyle.Misc,
            navigateTo = "home",
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
        ),*/
    )
)

val PredictiveTextMenu = UserSettingsMenu(
    title = R.string.prediction_settings_title,
    navPath = "predictiveText", registerNavPath = true,
    settings = listOf(

        // TODO: It doesn't make a lot of sense in the case of having autocorrect on but show_suggestions off
        userSettingToggleSharedPrefs(
            title = R.string.auto_correction,
            subtitle = R.string.auto_correction_summary,
            key = Settings.PREF_AUTO_CORRECTION,
            default = {true},
            grouping = SettingItemGrouping.GroupFirst,
            iconographySpace = false,
        ).copy(searchTags = R.string.auto_correction_tags),

        userSettingToggleSharedPrefs(
            title = R.string.prediction_settings_smart_keyhit_detection,
            subtitle = R.string.prediction_settings_smart_keyhit_detection_subtitle,
            key = Settings.PREF_USE_DICT_KEY_BOOSTING,
            default = {true},
            grouping = SettingItemGrouping.GroupMid,
            iconographySpace = false,
        ),

        userSettingToggleSharedPrefs(
            title = R.string.prefs_show_suggestions,
            subtitle = R.string.prefs_show_suggestions_summary,
            key = Settings.PREF_SHOW_SUGGESTIONS,
            default = {true},
            grouping = SettingItemGrouping.GroupLast,
            iconographySpace = false,
        ),


        userSettingToggleSharedPrefs(
            title = R.string.prediction_settings_transformer,
            key = Settings.PREF_KEY_USE_TRANSFORMER_LM,
            default = { true },
            grouping = SettingItemGrouping.GroupAlone,
            iconographySpace = false,
        ),

        userSettingDecorationOnly {
            SmallSettingsSubtext("Want to add words or configure blocked words? Go to the 'My words' menu instead.")
        }

        /*
        //if(!transformerLmEnabled) {
        userSettingToggleSharedPrefs(
            title = R.string.bigram_prediction,
            subtitle = R.string.bigram_prediction_summary,
            key = Settings.PREF_BIGRAM_PREDICTIONS,
            default = { booleanResource(R.bool.config_default_next_word_prediction) }
        ).copy(visibilityCheck = {
            // Opposite of visibilityCheckLMEnabled
            !useSharedPrefsBool(Settings.PREF_KEY_USE_TRANSFORMER_LM, true).value
        })
        //}
        */
    )
)