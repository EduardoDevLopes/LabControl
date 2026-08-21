# LabControl — Etapa 6 (Refatoração)

## Status do Projeto
Refatorado — pronto para reutilização em uma futura camada web.

## Tecnologias Aplicadas
- Java 17
- Java Swing
- MySQL + JDBC
- NetBeans
- Git / GitHub

## Objetivo desta etapa
Reorganizar o código do sistema desktop LabControl (Etapas 4 e 5),
separando claramente:

- **model**: entidades de domínio (`Usuario`, `Equipamento`, e os enums
  `PerfilUsuario`/`StatusEquipamento`).
- **dao**: acesso a dados via JDBC, escondido atrás de interfaces
  (`UsuarioDAO`, `EquipamentoDAO`, `CrudDAO<T, ID>`).
- **service**: regras de negócio e validações (`UsuarioService`,
  `EquipamentoService`, `AutorizacaoService`) — 100% livre de
  `javax.swing.*`, podendo ser reaproveitada por uma futura API REST.
- **exception**: exceções de domínio (`ValidacaoException`,
  `RegistroNaoEncontradoException`, `AutenticacaoException`).
- **view**: telas Swing, que agora apenas leem/exibem componentes e
  delegam toda decisão de negócio para a camada de serviço.
- **util**: `ConnectionFactory`/`MySqlConnectionFactory` (acesso ao
  banco) e `ServiceFactory` (composição das dependências).

## Como executar
1. Rode o script `UC_15_Etapa6.sql` em um MySQL local (cria o banco
   `labcontrol` e a carga inicial de dados).
2. Opcionalmente, configure as variáveis de ambiente `DB_URL`,
   `DB_USER` e `DB_PASSWORD` (por padrão aponta para
   `jdbc:mysql://localhost:3306/labcontrol`, usuário `root`, sem senha).
3. Abra o projeto no NetBeans e execute a classe
   `br.com.labcontrol.main.Main` (tela de login), **ou**:
   ```
   javac -cp lib/mysql-connector-j-9.6.0.jar -d build/classes $(find src/main -name "*.java")
   java -cp build/classes:lib/mysql-connector-j-9.6.0.jar br.com.labcontrol.main.Main
   ```
4. Para rodar os testes manuais da camada de serviço (não exigem banco
   de dados, usam DAOs fake em memória):
   ```
   javac -cp build/classes -d build/test-classes $(find src/test -name "*.java")
   java -cp build/classes:build/test-classes br.com.labcontrol.service.TesteServicos
   ```

## Usuários de teste (carga inicial do SQL)
| Login    | Senha | Perfil                  |
|----------|-------|--------------------------|
| admin    | 123   | Administrador            |
| tecnico  | 123   | Técnico de Laboratório   |
| operador | 123   | Operador                 |

## Funcionalidades do Sistema
- Login de usuários
- Controle de acesso por perfil
- Cadastro, edição e exclusão de usuários
- Cadastro, edição e exclusão de equipamentos
- Consulta e busca de equipamentos por nome
- Navegação entre telas do sistema

## Time de Desenvolvedores
- Eduardo Lopes

## Observações
Ver o relatório da Etapa 6 (`Relatorio_Etapa6.docx`) para o detalhamento
dos princípios SOLID aplicados, das refatorações realizadas e das
evidências do repositório GitHub.
