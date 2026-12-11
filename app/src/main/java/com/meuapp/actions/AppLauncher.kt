package com.meuapp.actions

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import java.text.Normalizer

data class InstalledApp(val label: String, val packageName: String)

/**
 * Opening apps is the headline action of Synapse v1.
 *
 * The launcher lists the apps the system allows us to open (launcher apps)
 * and matches a spoken or typed name with accent-insensitive fuzzy matching.
 * No root, no special permission: it only starts the app's normal launch
 * intent, exactly as if the user had tapped its icon.
 */
class AppLauncher(private val context: Context) {

    fun installedApps(): List<InstalledApp> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
        return resolveInfos.mapNotNull { info ->
            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
            val pkg = info.activityInfo?.packageName.orEmpty()
            if (label.isEmpty() || pkg.isEmpty()) null else InstalledApp(label, pkg)
        }.sortedBy { it.label.lowercase() }
    }

    /** Returns a short human-readable result; empty string means success is reported by the caller. */
    fun openByName(name: String): String {
        val apps = installedApps()
        val target = normalize(name)
        if (target.isEmpty()) return "Me diga o nome do app que você quer abrir."
        val exact = apps.firstOrNull { normalize(it.label) == target }
        val starts = apps.firstOrNull { normalize(it.label).startsWith(target) }
        val contains = apps.firstOrNull { normalize(it.label).contains(target) }
        val found = exact ?: starts ?: contains
            ?: return "Não encontrei um app chamado \"$name\" instalado. Abra o menu de 3 riscos e toque em Apps para escolher um da lista."
        return openPackage(found.packageName, found.label)
    }

    fun openPackage(packageName: String, label: String = packageName): String {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent == null) {
                "O app $label não tem uma tela inicial para abrir."
            } else {
                context.startActivity(intent)
                "Abrindo $label."
            }
        } catch (_: Exception) {
            "Não consegui abrir $label agora."
        }
    }

    companion object {
        fun normalize(text: String): String {
            val noAccents = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            return noAccents.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()
        }
    }
}
