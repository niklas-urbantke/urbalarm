package de.urbalarm.ui.screens.licenses

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import de.urbalarm.R
import de.urbalarm.ui.components.AppScreenScaffold
import de.urbalarm.ui.components.InfoCard
import de.urbalarm.ui.theme.Dimens

// Lizenz der App und aller eingebauten Bibliotheken. Die Liste erzeugt das AboutLibraries-Plugin
// beim Build aus den Abhängigkeiten (res/raw/aboutlibraries.json).
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val libraries by produceLibraries(R.raw.aboutlibraries)
    AppScreenScaffold(
        title = stringResource(R.string.licenses_title),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            InfoCard(
                icon = Icons.Outlined.Gavel,
                text = stringResource(R.string.licenses_app_notice),
                modifier = Modifier.padding(Dimens.screenPadding),
            )
            LibrariesContainer(libraries = libraries, modifier = Modifier.weight(1f))
        }
    }
}
