package pl.gotowi

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import pl.gotowi.app.AppContainer
import pl.gotowi.app.AppStores
import pl.gotowi.data.storage.JsonPlanStorage
import pl.gotowi.data.storage.browserTextStore
import pl.gotowi.ui.onboarding.localizedDemoText

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(requireNotNull(document.body)) {
        val scope = rememberCoroutineScope()
        val stores =
            remember {
                val container =
                    AppContainer(
                        JsonPlanStorage(browserTextStore("gotowi.plan")),
                        JsonPlanStorage(browserTextStore("gotowi.demo")),
                        browserTextStore("gotowi.language"),
                        ::localizedDemoText,
                    )
                AppStores(container, scope)
            }
        App(stores)
    }
}
