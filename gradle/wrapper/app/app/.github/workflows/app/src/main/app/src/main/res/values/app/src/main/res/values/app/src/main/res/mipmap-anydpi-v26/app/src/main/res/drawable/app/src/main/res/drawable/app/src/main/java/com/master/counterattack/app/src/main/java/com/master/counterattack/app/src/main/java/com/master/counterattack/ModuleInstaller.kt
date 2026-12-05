package com.master.counterattack

import android.content.Context
import java.io.File
import java.util.concurrent.TimeUnit

object ModuleInstaller {

    sealed class Result {
        data class Success(val count: Int) : Result()
        data class Failed(val reason: String) : Result()
        object NoModule : Result()
    }

    fun installAll(context: Context): Result {
        val zips = context.assets.list("")?.filter { it.endsWith(".zip", ignoreCase = true) } ?: emptyList()
        if (zips.isEmpty()) return Result.NoModule

        var success = 0
        for (name in zips) {
            val ok = try {
                installOne(context, name)
            } catch (e: Exception) {
                false
            }
            if (ok) success++
        }
        return if (success == zips.size) Result.Success(success)
        else Result.Failed("成功 $success/${zips.size}")
    }

    private fun installOne(context: Context, assetName: String): Boolean {
        val cacheZip = File(context.cacheDir, assetName)
        context.assets.open(assetName).use { input ->
            cacheZip.outputStream().use { output -> input.copyTo(output) }
        }

        if (runSu("magisk --install-module ${cacheZip.absolutePath}") == 0) return true

        val moduleName = assetName.removeSuffix(".zip")
        val targetDir = "/data/adb/modules_update/$moduleName"
        runSu("mkdir -p $targetDir")
        runSu("cp ${cacheZip.absolutePath} $targetDir/module.zip")
        val unzipRet = runSu("unzip -o ${cacheZip.absolutePath} -d $targetDir")
        return unzipRet == 0
    }

    private fun runSu(cmd: String): Int {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val finished = process.waitFor(30, TimeUnit.SECONDS)
            if (!finished) {
                process.destroy()
                return -1
            }
            process.exitValue()
        } catch (e: Exception) {
            -1
        } finally {
            process?.destroy()
        }
    }
}
