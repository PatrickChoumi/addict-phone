package com.patrickchoumi.addictphone.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * La liste des applications ciblees.
 *
 * C'est une interface parce que l'implementation va changer : aujourd'hui de simples
 * SharedPreferences (il ne s'agit que d'un ensemble de chaines), a l'etape 4 une base Room
 * qui portera aussi le type de friction par app et servira de socle aux statistiques.
 * Le service d'accessibilite, lui, ne verra pas la difference.
 *
 * Contrainte importante : [isTargeted] est appele a chaque changement de fenetre, sur le
 * thread principal. Il doit etre synchrone et instantane, jamais une requete disque.
 */
interface TargetAppStore {

    val targetPackages: StateFlow<Set<String>>

    fun isTargeted(packageName: String): Boolean

    suspend fun setTargeted(packageName: String, targeted: Boolean)
}

/**
 * Implementation provisoire sur SharedPreferences.
 *
 * Tout est garde en memoire dans un StateFlow ; le disque n'est touche qu'en ecriture.
 */
class PrefsTargetAppStore(context: Context) : TargetAppStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _targetPackages = MutableStateFlow(
        if (prefs.contains(KEY_TARGETS)) {
            prefs.getStringSet(KEY_TARGETS, emptySet()).orEmpty()
        } else {
            // Premier lancement : on amorce avec les suspects habituels, pour que la detection
            // soit testable avant que l'ecran de configuration existe (etape 4).
            DEFAULT_TARGETS.also { prefs.edit().putStringSet(KEY_TARGETS, it).apply() }
        },
    )

    override val targetPackages: StateFlow<Set<String>> = _targetPackages.asStateFlow()

    override fun isTargeted(packageName: String): Boolean =
        packageName in _targetPackages.value

    override suspend fun setTargeted(packageName: String, targeted: Boolean) {
        val updated = if (targeted) {
            _targetPackages.value + packageName
        } else {
            _targetPackages.value - packageName
        }
        _targetPackages.value = updated
        prefs.edit().putStringSet(KEY_TARGETS, updated).apply()
    }

    private companion object {
        const val PREFS_NAME = "target_apps"
        const val KEY_TARGETS = "packages"

        val DEFAULT_TARGETS = setOf(
            "com.instagram.android",
            "com.zhiliaoapp.musically", // TikTok, version internationale
            "com.ss.android.ugc.trill", // TikTok, autre variante de distribution
            "com.google.android.youtube",
            "com.reddit.frontpage",
            "com.twitter.android",
            "com.snapchat.android",
            "com.facebook.katana",
        )
    }
}
