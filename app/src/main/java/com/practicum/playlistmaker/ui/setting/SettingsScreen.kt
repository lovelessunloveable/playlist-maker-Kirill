package com.practicum.playlistmaker.ui.setting

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.ui.components.AppTopBar
import com.practicum.playlistmaker.ui.theme.spResource

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onDarkThemeToggle: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    onShareClick: (message: String, chooserTitle: String) -> Unit,
    onSupportClick: (email: String, subject: String, body: String) -> Unit,
    onAgreementClick: (url: String) -> Unit
) {
    val shareMessage = stringResource(R.string.share_app_message)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)
    val supportEmail = stringResource(R.string.support_recipient_email)
    val supportSubject = stringResource(R.string.support_email_subject)
    val supportBody = stringResource(R.string.support_email_body)
    val agreementUrl = stringResource(R.string.user_agreement_url)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            AppTopBar(
                title = stringResource(R.string.title_settings),
                onBackClick = onBackClick
            )

            DarkThemeSwitchItem(
                checked = isDarkTheme,
                onCheckedChange = onDarkThemeToggle
            )

            SettingsNavigationItem(
                title = stringResource(R.string.settings_share_app),
                iconRes = R.drawable.ic_share,
                onClick = { onShareClick(shareMessage, shareChooserTitle) }
            )

            SettingsNavigationItem(
                title = stringResource(R.string.settings_contact_support),
                iconRes = R.drawable.ic_support,
                onClick = { onSupportClick(supportEmail, supportSubject, supportBody) }
            )

            SettingsNavigationItem(
                title = stringResource(R.string.settings_user_agreement),
                iconRes = R.drawable.ic_chevron_right,
                onClick = { onAgreementClick(agreementUrl) }
            )
        }
    }
}

@Composable
private fun DarkThemeSwitchItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.settings_row_height))
            .padding(horizontal = dimensionResource(R.dimen.screen_padding_horizontal)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.settings_dark_theme),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = spResource(R.dimen.text_size_body),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorResource(R.color.yp_blue),
                checkedTrackColor = colorResource(R.color.yp_blue_light),
                uncheckedThumbColor = colorResource(R.color.yp_switch_thumb_inactive),
                uncheckedTrackColor = colorResource(R.color.yp_switch_track_inactive)
            )
        )
    }
}

@Composable
private fun SettingsNavigationItem(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.settings_row_height))
            .clickable(onClick = onClick)
            .padding(horizontal = dimensionResource(R.dimen.screen_padding_horizontal)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = spResource(R.dimen.text_size_body),
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_small))
        )
    }
}
