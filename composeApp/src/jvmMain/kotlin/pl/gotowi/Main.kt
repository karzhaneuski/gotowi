package pl.gotowi

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.io.files.Path
import pl.gotowi.app.AppStore
import pl.gotowi.app.fileAppContainer

fun main() =
    application {
        val scope = rememberCoroutineScope()
        val store = remember { AppStore(fileAppContainer(Path(System.getProperty("user.home"), ".gotowi")), scope) }
        Window(
            onCloseRequest = { if (!store.busy) exitApplication() },
            title = AppInfo.NAME,
            state = rememberWindowState(width = 440.dp, height = 800.dp),
        ) {
            App(store)
        }
    }
