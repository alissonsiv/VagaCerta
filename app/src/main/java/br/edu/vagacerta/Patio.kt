package br.edu.vagacerta

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Locale
import java.time.LocalTime

fun placa(raw: String): String {
    val value = raw.trim().uppercase(Locale.ROOT)
    require(Regex("[A-Z]{3}-?[0-9][A-Z0-9][0-9]{2}").matches(value)) {
        "Informe uma placa como ABC1234 ou ABC1D23."
    }
    return value.replace("-", "")
}

fun turno(time: LocalTime) = when (time.hour) {
    in 6..11 -> "Manhã"
    in 12..17 -> "Tarde"
    else -> "Noite"
}

@Entity(indices = [Index(value = ["registro"], unique = true)])
data class Pessoa(@PrimaryKey(autoGenerate = true) val id: Long = 0, val nome: String, val registro: String)

@Entity(foreignKeys = [ForeignKey(entity = Pessoa::class, parentColumns = ["id"], childColumns = ["pessoa"])],
    indices = [Index("pessoa"), Index(value = ["placa"], unique = true)])
data class Veiculo(@PrimaryKey(autoGenerate = true) val id: Long = 0, val pessoa: Long,
    val placa: String, val modelo: String, val cor: String, val temporario: Boolean, val ativo: Boolean)

@Entity(foreignKeys = [ForeignKey(entity = Veiculo::class, parentColumns = ["id"], childColumns = ["veiculo"])],
    indices = [Index("veiculo")])
data class Visita(@PrimaryKey(autoGenerate = true) val id: Long = 0, val veiculo: Long,
    val identificacao: String, val entrada: Long, val saida: Long? = null)

@Dao
abstract class PatioDao {
    @Query("SELECT * FROM Pessoa ORDER BY nome COLLATE NOCASE") abstract fun pessoas(): Flow<List<Pessoa>>
    @Query("SELECT * FROM Veiculo ORDER BY placa") abstract fun veiculos(): Flow<List<Veiculo>>
    @Query("SELECT * FROM Visita ORDER BY entrada DESC, id DESC") abstract fun visitas(): Flow<List<Visita>>
    @Upsert protected abstract suspend fun gravar(pessoa: Pessoa)
    @Upsert protected abstract suspend fun gravar(veiculo: Veiculo)
    @Insert protected abstract suspend fun inserir(visita: Visita)
    @Query("SELECT * FROM Veiculo WHERE id=:id") protected abstract suspend fun buscar(id: Long): Veiculo?
    @Query("SELECT * FROM Visita WHERE veiculo=:id AND saida IS NULL LIMIT 1") protected abstract suspend fun aberta(id: Long): Visita?
    @Query("UPDATE Visita SET saida=:hora WHERE id=:id") protected abstract suspend fun encerrar(id: Long, hora: Long)
    @Query("SELECT COUNT(*) FROM Pessoa WHERE registro=:registro AND id!=:id") protected abstract suspend fun registroUsado(registro: String,id: Long): Int
    @Query("SELECT COUNT(*) FROM Veiculo WHERE placa=:valor AND id!=:id") protected abstract suspend fun placaUsada(valor: String,id: Long): Int

    @Transaction
    open suspend fun salvar(p: Pessoa) {
        val nome = p.nome.trim()
        val registro = p.registro.trim().uppercase(Locale.ROOT)
        require(nome.isNotEmpty() && registro.isNotEmpty()) { "Preencha nome e identificação funcional." }
        require(registroUsado(registro,p.id) == 0) { "Identificação funcional já cadastrada." }
        gravar(p.copy(nome = nome, registro = registro))
    }

    @Transaction
    open suspend fun salvar(v: Veiculo) {
        val valor = placa(v.placa)
        require(v.pessoa > 0 && v.modelo.isNotBlank() && v.cor.isNotBlank()) { "Selecione o responsável e preencha modelo e cor." }
        require(placaUsada(valor,v.id) == 0) { "Placa já cadastrada." }
        require(aberta(v.id) == null) { "Registre a saída antes de editar este veículo." }
        gravar(v.copy(placa = valor, modelo = v.modelo.trim(), cor = v.cor.trim()))
    }

    @Transaction
    open suspend fun movimentar(id: Long, entrada: Boolean) {
        val v = requireNotNull(buscar(id)) { "Veículo não encontrado." }
        val visita = aberta(id)
        val agora = System.currentTimeMillis()
        if (entrada) {
            require(v.ativo) { "O cadastro está inativo." }
            require(visita == null) { "Entrada já registrada." }
            inserir(Visita(veiculo = id, identificacao = v.placa, entrada = agora))
        } else {
            requireNotNull(visita) { "Não há entrada em aberto." }
            require(agora >= visita.entrada) { "Confira a data e a hora do aparelho." }
            encerrar(visita.id, agora)
        }
    }
}

@Database(entities = [Pessoa::class, Veiculo::class, Visita::class], version = 1, exportSchema = false)
abstract class PatioDb : RoomDatabase() { abstract fun patio(): PatioDao }
