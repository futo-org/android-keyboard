package org.futo.inputmethod.latin.uix.settings.pages

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.futo.inputmethod.latin.ATLCompat
import org.futo.inputmethod.latin.BuildConfig
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.LocalNavController
import org.futo.inputmethod.latin.uix.SYSTEM_VOICE_INPUT_PACKAGE
import org.futo.inputmethod.latin.uix.TextEditPopupActivity
import org.futo.inputmethod.latin.uix.USE_SYSTEM_VOICE_INPUT
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import org.futo.inputmethod.latin.uix.settings.SettingItemGrouping
import org.futo.inputmethod.latin.uix.settings.SmallSettingsHeading
import org.futo.inputmethod.latin.uix.settings.UserSetting
import org.futo.inputmethod.latin.uix.settings.UserSettingsMenu
import org.futo.inputmethod.latin.uix.settings.render
import org.futo.inputmethod.latin.uix.settings.useDataStoreValue
import org.futo.inputmethod.latin.uix.settings.userSettingDecorationOnly
import org.futo.inputmethod.latin.uix.settings.userSettingNavigationItem
import org.futo.inputmethod.latin.uix.theme.Typography
import org.futo.inputmethod.updates.openManualUpdateCheck

val HomeScreenLite = UserSettingsMenu(
    title = R.string.settings_home_title,
    navPath = "home", registerNavPath = false,
    settings = listOf(


        userSettingNavigationItem(
            title = R.string.settings_check_for_updates_manually,
            style = NavigationItemStyle.ExternalLink,
            navigate = { nav -> nav.context.openManualUpdateCheck() },
            grouping = SettingItemGrouping.GroupAlone,
            iconographySpace = false
        ),

        //userSettingDecorationOnly { SmallSettingsHeading("Main") },

        userSettingNavigationItem(
            title = R.string.language_settings_title,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = "languages",
            icon = R.drawable.globe,
            grouping = SettingItemGrouping.GroupFirst,
        ),

        userSettingNavigationItem(
            title = R.string.keyboard_settings_title2,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = "keyboardAndTyping",
            icon = R.drawable.sliders,
            grouping = SettingItemGrouping.GroupLast,
        ),

        userSettingDecorationOnly { SmallSettingsHeading(stringResource(R.string.settings_home_heading_input)) },

        userSettingNavigationItem(
            title = R.string.word_settings_title,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = MyWordsMenu.navPath,
            icon = R.drawable.book,
            grouping = SettingItemGrouping.GroupFirst,
        ),

        userSettingNavigationItem(
            title = R.string.prediction_settings_title,
            style = NavigationItemStyle.HomeSecondary,
            navigateTo = PredictiveTextMenu.navPath,
            icon = R.drawable.text_prediction,
            grouping = SettingItemGrouping.GroupMid,
        ),

        userSettingNavigationItem(
            title = SwipeMenu.title,
            style = NavigationItemStyle.HomeSecondary,
            navigateTo = SwipeMenu.navPath,
            icon = R.drawable.swipe_icon,
            grouping = SettingItemGrouping.GroupMid,
        ),

        UserSetting(
            name = R.string.voice_input_settings_title
        ) {
            val navController = LocalNavController.current
            val useExternal = useDataStoreValue(USE_SYSTEM_VOICE_INPUT)
            val externalPkg = useDataStoreValue(SYSTEM_VOICE_INPUT_PACKAGE)
            val name = usePackageReadableName(externalPkg)

            NavigationItem(
                title = stringResource(R.string.voice_input_settings_title),
                style = NavigationItemStyle.HomeSecondary,
                subtitle = if(useExternal && name != null) {
                    stringResource(R.string.voice_input_settings_builtin_disabled_notice2, name)
                } else { null },
                navigate = { navController!!.navigate(VoiceInputMenu.navPath) },
                icon = painterResource(R.drawable.mic_fill),
                grouping = SettingItemGrouping.GroupLast,
            )
        },

        userSettingDecorationOnly { SmallSettingsHeading(stringResource(R.string.settings_home_heading_features)) },

        userSettingNavigationItem(
            title = R.string.theme_settings_title,
            style = NavigationItemStyle.HomeSecondary,
            navigateTo = "themes",
            icon = R.drawable.themes,
            grouping = SettingItemGrouping.GroupFirst,
        ),

        userSettingNavigationItem(
            title = R.string.action_clipboard_manager_settings_title,
            style = NavigationItemStyle.HomeTertiary,
            navigateTo = "actions/clipboard_history",
            icon = R.drawable.clipboard_manager,
            grouping = SettingItemGrouping.GroupLast,
        ),

        userSettingNavigationItem(
            title = R.string.payment_screen_short_title,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = "payment",
            icon = R.drawable.dollar_sign,
            grouping = SettingItemGrouping.GroupAlone,
        ).copy(visibilityCheck = {
            useDataStoreValue(IS_ALREADY_PAID) == false
        }, appearInSearchIfVisibilityCheckFailed = false),

        userSettingDecorationOnly { SmallSettingsHeading(stringResource(R.string.settings_home_heading_other)) },

        userSettingNavigationItem(
            title = R.string.dev_settings_title,
            style = NavigationItemStyle.HomeTertiary,
            navigateTo = "developer",
            icon = R.drawable.code,
            grouping = SettingItemGrouping.GroupAlone,
        ).copy(visibilityCheck = {
            useDataStoreValue(IS_DEVELOPER) == true || LocalInspectionMode.current
        }),

        userSettingNavigationItem(
            title = R.string.misc_settings_title,
            style = NavigationItemStyle.HomeSecondary,
            navigateTo = "misc",
            grouping = SettingItemGrouping.GroupFirst,
            icon = R.drawable.activity,
        ),

        userSettingNavigationItem(
            title = R.string.credits_menu_title,
            style = NavigationItemStyle.HomeTertiary,
            navigateTo = "credits",
            grouping = SettingItemGrouping.GroupMid,
            icon = R.drawable.at_sign,
        ),

        // privacy menu here?

        userSettingNavigationItem(
            title = R.string.help_menu_title,
            style = NavigationItemStyle.HomePrimary,
            navigateTo = "help",
            icon = R.drawable.help_circle,
            grouping = SettingItemGrouping.GroupLast,
        ),

        /*
        userSettingDecorationOnly {
            val context = LocalContext.current
            if(ATLCompat.IsATL) {
                SmallSettingsHeading("ATL actions")

                NavigationItem(
                    title = "Launch keyboard (window)",
                    style = NavigationItemStyle.Misc,
                    navigate = { ATLCompat.launchKeyboard(context, false) },
                    grouping = SettingItemGrouping.GroupTop,
                )
                NavigationItem(
                    title = "Launch keyboard (layershell)",
                    style = NavigationItemStyle.Misc,
                    navigate = { ATLCompat.launchKeyboard(context, true) },
                    grouping = SettingItemGrouping.GroupBtm,
                )
            }
        },*/
    )
)

@Preview(showBackground = true)
@Composable
fun HomeScreen(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val isDeveloper = useDataStoreValue(IS_DEVELOPER)
    val isPaid = useDataStoreValue(IS_ALREADY_PAID)

    Column {
        Column(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
        ) {
            //Spacer(modifier = Modifier.height(24.dp))
            Row(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.english_ime_settings), style = Typography.Heading.Medium, modifier = Modifier
                    .align(CenterVertically)
                    .weight(1.0f))

                Spacer(Modifier.width(4.dp))

                IconButton(onClick = {
                    navController.navigate("search")
                }) {
                    Icon(Icons.Default.Search, contentDescription = stringResource(
                        R.string.settings_search_menu_title
                    ))
                }
            }

            //ConditionalMigrateUpdateNotice()
            //ConditionalUnpaidNoticeWithNav(navController)

            HomeScreenLite.render(showTitle = false)


            Spacer(modifier = Modifier.height(16.dp))

            if(isPaid || LocalInspectionMode.current) {
                Text(
                    stringResource(R.string.payment_paid_version_indicator),
                    style = Typography.SmallMl,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                "v${BuildConfig.VERSION_NAME}",
                style = Typography.Small,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if(ATLCompat.IsATL) {
                BottomButton("Launch window", center=true) { ATLCompat.launchKeyboard(context, false) }
                BottomButton("Launch layershell", center=true) { ATLCompat.launchKeyboard(context, true) }
            } else {
                BottomButton(stringResource(R.string.settings_try_typing_here)) {
                    val intent = Intent()
                    intent.setClass(context, TextEditPopupActivity::class.java)
                    intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                    context.startActivity(intent)
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomButton(text: String, center: Boolean = false, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.weight(1.0f)) {
        Text(
            text,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = if(center) TextAlign.Center else TextAlign.Right
        )
    }
}