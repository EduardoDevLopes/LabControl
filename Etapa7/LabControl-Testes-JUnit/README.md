# LabControl-Testes-JUnit

Projeto de testes unitários com **JUnit 5**, criado na **Etapa 7** do
Projeto Integrador (curso Técnico em Desenvolvimento de Sistemas –
Senac), a partir do projeto principal `projeto_refatorado_etapa6`.

## Objetivo da etapa

A Etapa 7 pede a criação de um projeto de testes JUnit cobrindo
funcionalidades de **cálculo/regra de negócio simples**, dispensando
funcionalidades com acesso a banco de dados. Para isso:

1. Foi criada uma **nova regra de negócio** em `EquipamentoService`,
   extraída em métodos próprios (SRP), sem qualquer acesso a DAO/banco:
   - `calcularNivelEstoque(int quantidade)` — classifica o nível de
     estoque de um equipamento em `ESGOTADO`, `CRITICO`, `BAIXO` ou
     `NORMAL`, conforme a quantidade cadastrada.
   - `calcularQuantidadeAposBaixa(int quantidadeAtual, int quantidadeRetirada)`
     — calcula a quantidade restante após uma retirada de itens do
     estoque, validando que não é possível retirar mais do que o
     disponível.
2. Foram criados **testes unitários JUnit 5** para essas duas regras
   (`EquipamentoServiceTest`), cobrindo casos de borda (quantidade 0,
   faixas de cada nível, quantidade negativa, retirada maior que o
   estoque, retirada inválida).
3. Também foram incluídos testes complementares para regras já
   existentes desde a Etapa 6 (`AutorizacaoServiceTest`,
   `UsuarioServiceTest`, e mais casos em `EquipamentoServiceTest`),
   para ampliar a cobertura da suíte.

## Estrutura do projeto

Este é um projeto **Maven** (compatível com "Abrir Projeto" no
NetBeans, que reconhece `pom.xml` automaticamente).

```
LabControl-Testes-JUnit/
├── pom.xml
├── src/
│   ├── main/java/br/com/labcontrol/
│   │   ├── model/        (Usuario, Equipamento, PerfilUsuario, StatusEquipamento)
│   │   ├── exception/    (ValidacaoException, AutenticacaoException, RegistroNaoEncontradoException)
│   │   ├── dao/          (interfaces CrudDAO, UsuarioDAO, EquipamentoDAO)
│   │   └── service/      (UsuarioService, EquipamentoService, AutorizacaoService,
│   │                      UsuarioDAOFake, EquipamentoDAOFake)
│   └── test/java/br/com/labcontrol/service/
│       ├── EquipamentoServiceTest.java
│       ├── AutorizacaoServiceTest.java
│       └── UsuarioServiceTest.java
```

As classes em `src/main` são cópias das classes de modelo/exceção/
serviço do projeto principal (`projeto_refatorado_etapa6`), mais os
DAOs fake (em memória) já usados na Etapa 6 para testar a camada de
serviço sem um banco MySQL real. Isso deixa este projeto de testes
autossuficiente, sem depender das telas Swing nem do driver JDBC do
projeto principal.

> Qualquer alteração feita nas classes de serviço do projeto principal
> deve ser replicada aqui (ou, futuramente, os dois projetos podem ser
> unificados em um único módulo Maven multi-projeto).

## Como executar os testes

**Via NetBeans:**
Abrir o projeto (`Arquivo > Abrir Projeto`, selecionando esta pasta) e
usar `Executar > Testar Projeto` (ou botão direito no projeto >
`Test`).

**Via linha de comando (com Maven instalado):**
```bash
cd LabControl-Testes-JUnit
mvn test
```

## Observação sobre o ambiente de geração deste projeto

Este projeto de testes foi montado em um ambiente sem acesso ao
Maven Central e sem JDK completo instalado (apenas JRE), portanto os
testes **não puderam ser executados automaticamente** no momento da
geração deste pacote. O código foi revisado manualmente (assinaturas
de métodos, imports, balanceamento de chaves/parênteses) e segue
fielmente a API já validada e testada manualmente na Etapa 6
(`TesteServicos.java`). Recomenda-se rodar `mvn test` (ou executar
pelo NetBeans) assim que possível para confirmar a execução — o
`pom.xml` já baixará o JUnit 5 automaticamente do Maven Central na
primeira execução.
