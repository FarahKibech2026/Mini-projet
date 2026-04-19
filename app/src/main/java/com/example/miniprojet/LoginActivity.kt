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

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail    : EditText
    private lateinit var etPassword : EditText
    private lateinit var btnLogin   : Button
    private lateinit var btnBack    : Button
    private lateinit var btnGoogle  : Button
    private lateinit var tvForgot   : TextView
    private lateinit var tvRegister : TextView

    private lateinit var dbHelper      : DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper       = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        if (sessionManager.estConnecte()) {
            allerAuDashboard()
            return
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etEmail    = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        btnLogin   = findViewById(R.id.btn_login)
        btnBack    = findViewById(R.id.btn_back)
        btnGoogle  = findViewById(R.id.btn_google)
        tvForgot   = findViewById(R.id.tv_forgot)
        tvRegister = findViewById(R.id.tv_register)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            if (!validerChamps(email, password)) return@setOnClickListener

            val utilisateur = dbHelper.verifierConnexion(email, password)
            if (utilisateur != null) {
                sessionManager.sauvegarderSession(utilisateur)
                Toast.makeText(this, "Bienvenue ${utilisateur.prenom} !", Toast.LENGTH_SHORT).show()
                allerAuDashboard()
            } else {
                etEmail.error    = "Email ou mot de passe incorrect"
                etPassword.error = "Email ou mot de passe incorrect"
            }
        }

        tvForgot.setOnClickListener {
            Toast.makeText(this, "Contactez l'administrateur", Toast.LENGTH_SHORT).show()
        }

        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Connexion Google bientôt disponible", Toast.LENGTH_SHORT).show()
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validerChamps(email: String, password: String): Boolean {
        if (TextUtils.isEmpty(email)) { etEmail.error = "L'email est requis"; etEmail.requestFocus(); return false }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.error = "Email invalide"; etEmail.requestFocus(); return false }
        if (TextUtils.isEmpty(password)) { etPassword.error = "Le mot de passe est requis"; etPassword.requestFocus(); return false }
        if (password.length < 6) { etPassword.error = "Minimum 6 caractères"; etPassword.requestFocus(); return false }
        return true
    }

    private fun allerAuDashboard() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

}