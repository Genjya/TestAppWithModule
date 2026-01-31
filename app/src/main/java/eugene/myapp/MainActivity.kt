package eugene.myapp

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        statusText.text = "Downloading..."

        Thread {
            ModuleManager(this).runModule { displayString ->
                runOnUiThread {
                    statusText.text = displayString
                }
            }
        }.start()

    }
}