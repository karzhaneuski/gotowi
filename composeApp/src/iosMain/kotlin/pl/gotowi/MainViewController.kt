package pl.gotowi

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.io.files.Path
import pl.gotowi.app.AppStores
import pl.gotowi.app.fileAppContainer
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

fun mainViewController(): UIViewController =
    ComposeUIViewController {
        val scope = rememberCoroutineScope()
        val store =
            remember {
                val directories =
                    NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true)
                AppStores(fileAppContainer(Path(directories.first() as String)), scope)
            }
        App(store)
    }
