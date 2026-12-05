```mermaid
flowchart LR
    responsavel["Responsável pelos cadastros"]

    subgraph app["Vaga Certa"]
        direction TB
        pessoa(["Cadastrar ou editar pessoa"])
        veiculo(["Cadastrar ou editar veículo"])
        temporario(["Configurar veículo temporário"])
        ativar(["Ativar ou desativar veículo"])
        previa(["Visualizar cor da carroceria"])

        temporario -.->|«extend»| veiculo
        ativar -.->|«extend»| veiculo
        veiculo -.->|«include»| previa
    end

    responsavel --- pessoa
    responsavel --- veiculo
```
