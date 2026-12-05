```mermaid
flowchart LR
    operador["Operador da portaria"]

    subgraph app["Vaga Certa"]
        direction TB
        consulta(["Consultar veículo por placa"])
        entrada(["Registrar entrada"])
        saida(["Registrar saída"])
        ocupacao(["Consultar ocupação atual"])
        historico(["Consultar histórico de visitas"])
    end

    operador --- consulta
    operador --- entrada
    operador --- saida
    operador --- ocupacao
    operador --- historico
```
