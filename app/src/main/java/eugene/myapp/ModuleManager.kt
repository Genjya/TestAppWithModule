package eugene.myapp

import android.content.Context
import android.util.Log
import java.io.File
import androidx.core.content.edit
import dalvik.system.DexClassLoader
import java.net.URL

class ModuleManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("modules", Context.MODE_PRIVATE)

    fun runModule(callback: (String) -> Unit) {

        if (prefs.getBoolean("module_executed", false)) {
            callback("Module already executed")
            return
        }

        val moduleFile = File(context.codeCacheDir, "classes.jar")

        val displayString = executeModule()

        moduleFile.delete()
        prefs.edit { putBoolean("module_executed", true) }
        callback(displayString)
    }

    private fun executeModule(): String {
        val jarFile = downloadModule(context, "https://github.com/Genjya/runtimemodule/releases/download/test/module_dex.jar")

        jarFile.setReadOnly()
        Log.d("MODULE", "Jar exists=${jarFile.exists()} size=${jarFile.length()}")

        val optimizedDir = File(context.codeCacheDir, "dex_opt").apply {
            if (!exists()) mkdirs()
        }


        val classLoader = DexClassLoader(
            jarFile.absolutePath,
            optimizedDir.absolutePath,
            null,
            javaClass.classLoader
        )

        val clazz = classLoader.loadClass("eugene.runtimemodule.ModuleExecutor")
        val instance = clazz.getDeclaredConstructor().newInstance()
        val method = clazz.getMethod("getDisplayString", Context::class.java)

        return method.invoke(instance, context) as String
    }

    private fun downloadModule(context: Context, url: String): File {
        val jarFile = File(context.codeCacheDir, "classes.jar")

        URL(url).openStream().use { input ->
            jarFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return jarFile
    }
}