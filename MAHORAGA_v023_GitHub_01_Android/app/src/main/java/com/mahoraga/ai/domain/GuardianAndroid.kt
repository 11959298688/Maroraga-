package com.mahoraga.ai.domain

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock

data class AmostraBateria(
    val nivel: Int,
    val carregando: Boolean,
    val tempo: Long
)

class GuardianAndroid(private val context: Context) {

    private val pm = context.packageManager

    @Suppress("DEPRECATION")
    fun appsVisiveis(): List<SinaisApp> =
        pm.getInstalledPackages(PackageManager.GET_PERMISSIONS).map { info ->

            val installer = runCatching {
                if (Build.VERSION.SDK_INT >= 30)
                    pm.getInstallSourceInfo(info.packageName).installingPackageName
                else
                    pm.getInstallerPackageName(info.packageName)
            }.getOrNull()

            val origem = when (installer) {
                null -> Origem.DESCONHECIDA
                "com.android.vending",
                "com.sec.android.app.samsungapps" -> Origem.LOJA_CONHECIDA
                else -> Origem.OUTRA
            }

            val flags = info.requestedPermissionsFlags

            val granted = info.requestedPermissions.orEmpty()
                .filterIndexed { i, _ ->
                    ((flags?.getOrNull(i) ?: 0) and
                        PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                }.toSet()

            SinaisApp(info.packageName, origem, granted)
        }

    fun bateria(): AmostraBateria? {
        val i = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return null

        val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1)

        if (level < 0 || scale <= 0) return null

        return AmostraBateria(
            level * 100 / scale,
            i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0,
            SystemClock.elapsedRealtime()
        )
    }
}
