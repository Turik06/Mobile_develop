package com.example.peoplelistk

import org.junit.Assert.assertEquals
import org.junit.Test

class PersonTest {

    @Test
    fun fullName_combinesFirstAndLastName() {
        val person = Person("Иван", "Петров")
        assertEquals("Иван Петров", person.fullName)
        assertEquals("Иван Петров", person.toString())
    }

    @Test
    fun fullName_handlesEmptyLastName() {
        val person = Person("Мария", "")
        assertEquals("Мария", person.fullName)
    }
}
