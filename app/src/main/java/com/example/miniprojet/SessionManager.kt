package com.example.miniprojet

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("session_medirendez", Context.MODE_PRIVATE)

    companion object {
        const val KEY_EST_CONNECTE = "est_connecte"
        const val KEY_USER_ID      = "user_id"
        const val KEY_USER_NOM     = "user_nom"
        const val KEY_USER_PRENOM  = "user_prenom"
        const val KEY_USER_EMAIL   = "user_email"
    }

    fun sauvegarderSession(utilisateur: Utilisateur) {
        prefs.edit().apply {
            putBoolean(KEY_EST_CONNECTE, true)
            putInt(KEY_USER_ID,          utilisateur.id)
            putString(KEY_USER_NOM,      utilisateur.nom)
            putString(KEY_USER_PRENOM,   utilisateur.prenom)
            putString(KEY_USER_EMAIL,    utilisateur.email)
            apply()
        }
    }

    fun estConnecte(): Boolean = prefs.getBoolean(KEY_EST_CONNECTE, false)



}