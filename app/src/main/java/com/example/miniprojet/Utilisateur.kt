package com.example.miniprojet

data class Utilisateur(
    val id        : Int    = 0,
    val nom       : String = "",
    val prenom    : String = "",
    val email     : String = "",
    val motDePasse: String = "",
    val telephone : String = ""
)