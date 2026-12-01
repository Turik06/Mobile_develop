package com.example.peoplelistk

data class Person(
    val firstName: String,
    val lastName: String
) {
    val fullName: String
        get() = if (lastName.isBlank()) firstName else "$firstName $lastName"

    override fun toString(): String = fullName
}
