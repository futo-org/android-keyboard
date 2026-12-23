package org.futo.inputmethod.latin.uix.settings.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.Subtypes
import org.futo.inputmethod.latin.uix.SettingsTextEdit
import org.futo.inputmethod.latin.uix.actions.searchMultiple
import org.futo.inputmethod.latin.uix.settings.Route
import org.futo.inputmethod.latin.uix.settings.ScreenTitle
import org.futo.inputmethod.latin.uix.settings.SettingItem
import org.futo.inputmethod.v2keyboard.LayoutManager
import java.text.Normalizer

private val alphaRegex = Regex("[^a-zA-Z\\s]")
fun normalize(str: String): String {
    return Normalizer.normalize(str, Normalizer.Form.NFD)
        .replace(alphaRegex, "")
}


@Preview
@Composable
fun SelectLanguageScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val layoutMapping = remember { LayoutManager.getLayoutMapping(context) }

    val systemLocale = remember { resources.configuration.locales[0] }
    val textFieldValue = remember { mutableStateOf("") }

    val locales = remember {
        layoutMapping.keys.toList().sortedBy {
            it.getDisplayName(systemLocale)
        }
    }

    val searchKeys = if(textFieldValue.value.isEmpty()) {
        locales
    } else {
        locales.searchMultiple(textFieldValue.value.lowercase(), limitLength = true, maxDistance = Int.MAX_VALUE) {
            listOf(
                it.language,
                Subtypes.getLocaleDisplayName(it, systemLocale),
                Subtypes.getLocaleDisplayName(it, it),
            ).map { normalize(it.lowercase()) }.flatMap { it.split(" ") }.filter { it.isNotBlank() }
        }
    }

    LazyColumn {
        item(key=0) {
            ScreenTitle(stringResource(R.string.language_settings_select_language), showBack = true)
            Box(Modifier.padding(8.dp)) {
                SettingsTextEdit(textFieldValue, icon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = stringResource(R.string.settings_search_menu_title)
                    )
                }, autofocus = true, forceQwerty = true)
            }
        }

        items(searchKeys) {
            SettingItem(
                title = Subtypes.getLocaleDisplayName(it, systemLocale),
                subtitle = Subtypes.getLocaleDisplayName(it, it),
                onClick = {
                    navController.navigateUp()
                    navController.navigate(Route.EditLanguage(it.toLanguageTag()))
                },
                content = {},
                icon = { Text(it.emoji()) }
            )
        }
    }
}