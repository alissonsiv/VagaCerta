package br.edu.vagacerta

import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PatioDaoTest {
    private val db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), PatioDb::class.java)
        .allowMainThreadQueries().build()
    private val dao = db.patio()

    @After fun fechar() = db.close()

    @Test fun rejeitaDuplicatasSemAlterarCadastro() = runBlocking {
        dao.salvar(Pessoa(nome = "Lia", registro = "Demo01"))
        val pessoa = dao.pessoas().first().single()
        assertTrue(runCatching { dao.salvar(Pessoa(nome = "Rui", registro = "demo01")) }
            .exceptionOrNull() is IllegalArgumentException)
        val carro = Veiculo(pessoa = pessoa.id, placa = "ABC1234", modelo = "Compacto",
            cor = "Azul", temporario = false, ativo = true)
        dao.salvar(carro)
        assertTrue(runCatching { dao.salvar(carro.copy(placa = "abc-1234", cor = "Verde")) }
            .exceptionOrNull() is IllegalArgumentException)
        assertEquals("Azul", dao.veiculos().first().single().cor)
        assertEquals("Lia", dao.pessoas().first().single().nome)
    }

    @Test fun fluxoDePortaria() = runBlocking {
        dao.salvar(Pessoa(nome = "Lia Exemplo", registro = "demo01"))
        val pessoa = dao.pessoas().first().single()
        assertEquals("DEMO01", pessoa.registro)
        dao.salvar(Veiculo(pessoa = pessoa.id, placa = "abc-1d23", modelo = "Compacto",
            cor = "Azul", temporario = true, ativo = true))
        val v = dao.veiculos().first().single()
        dao.movimentar(v.id, true)
        assertTrue(runCatching { dao.movimentar(v.id, true) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching { dao.salvar(v.copy(ativo = false)) }.exceptionOrNull() is IllegalArgumentException)
        assertNull(dao.visitas().first().single().saida)
        dao.movimentar(v.id, false)
        dao.salvar(v.copy(ativo = false, placa = "XYZ1234"))
        assertTrue(runCatching { dao.movimentar(v.id, true) }.exceptionOrNull() is IllegalArgumentException)
        val visita = dao.visitas().first().single()
        assertNotNull(visita.saida)
        assertEquals("ABC1D23", visita.identificacao)
    }
}
