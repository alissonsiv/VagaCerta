package br.edu.vagacerta

import java.time.LocalTime
import org.junit.Assert.*
import org.junit.Test

class RegrasTest {
    @Test fun normalizaPlacas() {
        assertEquals("ABC1234", placa(" abc-1234 "))
        assertEquals("ABC1D23", placa("abc1d23"))
    }
    @Test fun rejeitaPlacasInvalidas() {
        listOf("", "ABC--1234", "AB12345", "ABC1DD3").forEach {
            assertThrows(IllegalArgumentException::class.java) { placa(it) }
        }
    }
    @Test fun identificaLimitesDosTurnos() {
        listOf(5 to "Noite", 6 to "Manhã", 11 to "Manhã", 12 to "Tarde",
            17 to "Tarde", 18 to "Noite", 0 to "Noite").forEach { (hora, esperado) ->
            assertEquals(esperado, turno(LocalTime.of(hora, 0)))
        }
    }
}
