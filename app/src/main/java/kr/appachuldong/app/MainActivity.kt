package kr.appachuldong.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kr.appachuldong.app.data.JournalStore
import kr.appachuldong.app.ui.App
import kr.appachuldong.app.ui.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = JournalStore(applicationContext)
        setContent { AppTheme { App(store) } }
    }
}
