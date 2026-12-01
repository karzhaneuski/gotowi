package pl.gotowi

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.io.files.Path
import pl.gotowi.app.AppStores
import pl.gotowi.app.fileAppContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = ViewModelProvider(this)[HouseholdViewModel::class.java].store
        setContent {
            BackHandler(enabled = store.canBack || store.session.busy) { store.back() }
            App(store)
        }
    }
}

class HouseholdViewModel(
    application: Application,
) : AndroidViewModel(application) {
    val store = AppStores(fileAppContainer(Path(application.filesDir.absolutePath)), viewModelScope)
}
