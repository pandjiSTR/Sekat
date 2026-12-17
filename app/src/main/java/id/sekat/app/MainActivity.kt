package id.sekat.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import id.sekat.app.ui.SekatApp

class MainActivity : ComponentActivity() {
    private val model: BrowserModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContent { SekatApp(model) }
    }

    override fun onStart() {
        // ActivityResultRegistry may deliver the document picker result inside super.onStart().
        model.visibility(true)
        super.onStart()
    }

    override fun onStop() {
        model.visibility(false)
        super.onStop()
    }
}
