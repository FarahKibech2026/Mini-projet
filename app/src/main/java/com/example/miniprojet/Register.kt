package com.example.miniprojet

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNom: EditText
    private lateinit var etPrenom: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTelephone: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var btnBack: Button
    private lateinit var tvGoLogin: TextView

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etNom = findViewById(R.id.et_nom)
        etPrenom = findViewById(R.id.et_prenom)
        etEmail = findViewById(R.id.et_email)
        etTelephone = findViewById(R.id.et_telephone)
        etPassword = findViewById(R.id.et_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        btnRegister = findViewById(R.id.btn_register)
        btnBack = findViewById(R.id.btn_back)
        tvGoLogin = findViewById(R.id.tv_go_login)
    }

    private fun setupListeners() {

        // ✅ Bouton retour
        btnBack.setOnClickListener {
            finish()
        } // ⚠️ ACCOLADE MANQUANTE ICI DANS VOTRE CODE ORIGINAL !

        // ✅ Bouton inscription
        btnRegister.setOnClickListener {
            val nom = etNom.text.toString().trim()
            val prenom = etPrenom.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val telephone = etTelephone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (!validerChamps(nom, prenom, email, password, confirmPassword)) {
                return@setOnClickListener
            }

            // Vérifier si l'email est déjà utilisé
            if (dbHelper.emailExiste(email)) {
                etEmail.error = "Cet email est déjà utilisé"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            // Créer l'objet utilisateur
            val nouvelUtilisateur = Utilisateur(
                nom = nom,
                prenom = prenom,
                email = email,
                motDePasse = password,
                telephone = telephone
            )

            // Sauvegarder dans la base de données
            val idInsere = dbHelper.insererUtilisateur(nouvelUtilisateur)

            if (idInsere > 0) {
                Toast.makeText(
                    this,
                    "Compte créé avec succès ! Bienvenue $prenom !",
                    Toast.LENGTH_LONG
                ).show()

                val utilisateurConnecte = nouvelUtilisateur.copy(id = idInsere.toInt())
                sessionManager.sauvegarderSession(utilisateurConnecte)

                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Erreur lors de la création du compte. Réessayez.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // ✅ Lien vers login
        tvGoLogin.setOnClickListener {
            finish()
        }
    }

    // ✅ Fonction de validation AU NIVEAU DE LA CLASSE (pas dans setupListeners)
    private fun validerChamps(
        nom: String, prenom: String, email: String,
        password: String, confirmPassword: String
    ): Boolean {
        if (TextUtils.isEmpty(nom)) {
            etNom.error = "Le nom est requis"
            etNom.requestFocus()
            return false
        }
        if (TextUtils.isEmpty(prenom)) {
            etPrenom.error = "Le prénom est requis"
            etPrenom.requestFocus()
            return false
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.error = "L'email est requis"
            etEmail.requestFocus()
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Email invalide"
            etEmail.requestFocus()
            return false
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.error = "Le mot de passe est requis"
            etPassword.requestFocus()
            return false
        }
        if (password.length < 6) {
            etPassword.error = "Minimum 6 caractères"
            etPassword.requestFocus()
            return false
        }
        if (password != confirmPassword) {
            etConfirmPassword.error = "Les mots de passe ne correspondent pas"
            etConfirmPassword.requestFocus()
            return false
        }
        return true
    }
} // ✅ Fermeture de la classe