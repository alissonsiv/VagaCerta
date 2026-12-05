```mermaid
classDiagram
    note "Pacote br.edu.vagacerta"

    class MainActivity {
        PatioDb db
    }

    class PatioDb
    class PatioDao

    class Pessoa {
        Long id
        String nome
        String registro
    }

    class Veiculo {
        Long id
        Long pessoa
        String placa
        String modelo
        String cor
        Boolean temporario
        Boolean ativo
    }

    class Visita {
        Long id
        Long veiculo
        String identificacao
        Long entrada
        Long saida
    }

    MainActivity --> PatioDb
    PatioDb --> PatioDao
    PatioDao --> Pessoa
    PatioDao --> Veiculo
    PatioDao --> Visita
    Veiculo --> Pessoa
    Visita --> Veiculo
```
