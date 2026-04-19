package com.example.miniprojet

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME    = "medirendez.db"
        const val DATABASE_VERSION = 1

        // Table utilisateurs
        const val TABLE_USERS      = "utilisateurs"
        const val COL_ID           = "id"
        const val COL_NOM          = "nom"
        const val COL_PRENOM       = "prenom"
        const val COL_EMAIL        = "email"
        const val COL_MOT_DE_PASSE = "mot_de_passe"
        const val COL_TELEPHONE    = "telephone"
        const val COL_DATE_CREATION = "date_creation"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_ID            INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOM           TEXT NOT NULL,
                $COL_PRENOM        TEXT NOT NULL,
                $COL_EMAIL         TEXT NOT NULL UNIQUE,
                $COL_MOT_DE_PASSE  TEXT NOT NULL,
                $COL_TELEPHONE     TEXT,
                $COL_DATE_CREATION TEXT DEFAULT (datetime('now'))
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    fun insererUtilisateur(utilisateur: Utilisateur): Long {
        writableDatabase.use { db ->
            val values = ContentValues().apply {
                put(COL_NOM,           utilisateur.nom)
                put(COL_PRENOM,        utilisateur.prenom)
                put(COL_EMAIL,         utilisateur.email.lowercase().trim())
                put(COL_MOT_DE_PASSE,  utilisateur.motDePasse)
                put(COL_TELEPHONE,     utilisateur.telephone)
            }
            return try {
                db.insertOrThrow(TABLE_USERS, null, values)
            } catch (_: Exception) {
                -1L
            }
        }
    }

    fun verifierConnexion(email: String, motDePasse: String): Utilisateur? {
        readableDatabase.use { db ->
            val cursor = db.query(
                TABLE_USERS,
                null,
                "$COL_EMAIL = ? AND $COL_MOT_DE_PASSE = ?",
                arrayOf(email.lowercase().trim(), motDePasse),
                null, null, null
            )
            return cursor.use {
                if (it.moveToFirst()) {
                    Utilisateur(
                        id         = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        nom        = it.getString(it.getColumnIndexOrThrow(COL_NOM)),
                        prenom     = it.getString(it.getColumnIndexOrThrow(COL_PRENOM)),
                        email      = it.getString(it.getColumnIndexOrThrow(COL_EMAIL)),
                        motDePasse = it.getString(it.getColumnIndexOrThrow(COL_MOT_DE_PASSE)),
                        telephone  = it.getString(it.getColumnIndexOrThrow(COL_TELEPHONE)) ?: ""
                    )
                } else {
                    null
                }
            }
        }
    }

    fun emailExiste(email: String): Boolean {
        readableDatabase.use { db ->
            val cursor = db.query(
                TABLE_USERS,
                arrayOf(COL_ID),
                "$COL_EMAIL = ?",
                arrayOf(email.lowercase().trim()),
                null, null, null
            )
            return cursor.use {
                it.count > 0
            }
        }
    }

    @Suppress("unused")
    fun obtenirUtilisateurParId(id: Int): Utilisateur? {
        readableDatabase.use { db ->
            val cursor = db.query(
                TABLE_USERS,
                null,
                "$COL_ID = ?",
                arrayOf(id.toString()),
                null, null, null
            )
            return cursor.use {
                if (it.moveToFirst()) {
                    Utilisateur(
                        id         = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        nom        = it.getString(it.getColumnIndexOrThrow(COL_NOM)),
                        prenom     = it.getString(it.getColumnIndexOrThrow(COL_PRENOM)),
                        email      = it.getString(it.getColumnIndexOrThrow(COL_EMAIL)),
                        motDePasse = it.getString(it.getColumnIndexOrThrow(COL_MOT_DE_PASSE)),
                        telephone  = it.getString(it.getColumnIndexOrThrow(COL_TELEPHONE)) ?: ""
                    )
                } else {
                    null
                }
            }
        }
    }

    @Suppress("unused")
    fun mettreAJourUtilisateur(utilisateur: Utilisateur): Boolean {
        writableDatabase.use { db ->
            val values = ContentValues().apply {
                put(COL_NOM,       utilisateur.nom)
                put(COL_PRENOM,    utilisateur.prenom)
                put(COL_TELEPHONE, utilisateur.telephone)
            }
            val lignesMisesAJour = db.update(
                TABLE_USERS,
                values,
                "$COL_ID = ?",
                arrayOf(utilisateur.id.toString())
            )
            return lignesMisesAJour > 0
        }
    }

    @Suppress("unused")
    fun supprimerUtilisateur(id: Int): Boolean {
        writableDatabase.use { db ->
            val lignesSupprimees = db.delete(
                TABLE_USERS,
                "$COL_ID = ?",
                arrayOf(id.toString())
            )
            return lignesSupprimees > 0
        }
    }

    @Suppress("unused")
    fun obtenirTousLesUtilisateurs(): List<Utilisateur> {
        readableDatabase.use { db ->
            val liste = mutableListOf<Utilisateur>()
            db.query(TABLE_USERS, null, null, null, null, null, "$COL_NOM ASC").use { cursor ->
                while (cursor.moveToNext()) {
                    liste.add(
                        Utilisateur(
                            id         = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                            nom        = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM)),
                            prenom     = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRENOM)),
                            email      = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                            motDePasse = cursor.getString(cursor.getColumnIndexOrThrow(COL_MOT_DE_PASSE)),
                            telephone  = cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEPHONE)) ?: ""
                        )
                    )
                }
            }
            return liste
        }
    }
}