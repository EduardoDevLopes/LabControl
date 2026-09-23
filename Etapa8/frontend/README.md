# LabControl — Front-end (Etapa 8)

Front-end estático do sistema LabControl, desenvolvido na **Etapa 8**
do Projeto Integrador (curso Técnico em Desenvolvimento de Sistemas —
Senac), a partir dos wireframes criados no Figma e das regras de
negócio já implementadas e testadas nas Etapas 6 e 7.

Conforme pedido no enunciado, esta etapa cobre **apenas o front-end**
(HTML + CSS + JavaScript), sem conexão com banco de dados. Os dados
são simulados em memória (`sessionStorage`) para permitir navegar
entre as telas com informações consistentes durante a sessão do
navegador.

## Wireframes

Os wireframes de baixa fidelidade foram criados no Figma, a partir de
guias de referência geradas para cada uma das 6 telas:

**[LabControl - Wireframes Etapa 8](https://www.figma.com/design/8XfRpGeujXJfhXKHm5hy0z)**

## Como abrir

Não é necessário nenhum servidor especial — basta abrir
`pages/index.html` em um navegador. Como as páginas usam
`sessionStorage` e caminhos relativos, funciona tanto abrindo o
arquivo diretamente (duplo clique) quanto servindo a pasta com
qualquer servidor HTTP estático (ex.: extensão "Live Server" do
VS Code, ou `python3 -m http.server` dentro da pasta `frontend/`).

**Usuários de teste** (login / senha):
- `ana.souza` / `123456` — perfil Administrador
- `carlos.lima` / `123456` — perfil Técnico de laboratório
- `fernanda.ribeiro` / `123456` — perfil Operador

## Estrutura

```
frontend/
├── pages/
│   ├── index.html              (login — única tela sem sidebar)
│   ├── dashboard.html
│   ├── usuarios.html           (listagem)
│   ├── usuario-form.html       (cadastro e edição, mesma página)
│   ├── equipamentos.html       (listagem)
│   └── equipamento-form.html   (cadastro e edição, mesma página)
├── css/
│   ├── variables.css   (tokens de cor, tipografia, espaçamento)
│   ├── base.css        (reset, botões, campos, etiquetas — global)
│   ├── layout.css      (sidebar + topo, usado nas 5 telas internas)
│   ├── login.css       (específico da tela de login)
│   ├── tabela.css      (tabelas de listagem)
│   ├── listagem.css    (busca + modal de exclusão)
│   ├── formulario.css  (formulários de usuário/equipamento)
│   └── dashboard.css   (indicadores do dashboard)
└── js/
    ├── mock-data.js       (dados simulados + regras de negócio)
    ├── layout.js          (monta sidebar/topo, exige sessão ativa)
    ├── login.js
    ├── dashboard.js
    ├── usuarios.js
    ├── usuario-form.js
    ├── equipamentos.js
    └── equipamento-form.js
```

## Decisões de design

- **Paleta**: verde-mata (`#2F5233`) como cor de identidade, em vez
  do verde-SaaS genérico — remete a bancada/instrumentação de
  laboratório. Âmbar e vermelho são reservados exclusivamente para
  estados de estoque (crítico/esgotado) e erros de validação.
- **Tipografia**: Space Grotesk para títulos, Inter para corpo e
  formulários — duas famílias com papéis distintos.
- **Layout**: sidebar fixa à esquerda nas 5 telas internas; a tela de
  login é a única exceção, com layout centralizado em tela cheia.
- Todas as telas são responsivas: em telas estreitas (≤860px), a
  sidebar vira uma barra horizontal com rolagem.

## Regras de negócio replicadas do back-end (Etapas 6/7)

Para que as telas already reflitam o comportamento real do sistema,
`mock-data.js` replica em JavaScript a mesma regra de
`EquipamentoService.calcularNivelEstoque(int)` (Etapa 6/7, coberta
pelos testes JUnit `EquipamentoServiceTest`):

- quantidade 0 → **Esgotado**
- quantidade 1–2 → **Crítico**
- quantidade 3–5 → **Baixo**
- quantidade 6+ → **Normal**

O formulário de equipamento mostra essa classificação **em tempo
real** enquanto o usuário digita a quantidade (ver `equipamento-form.js`),
demonstrando a funcionalidade dinâmica pedida no enunciado da etapa.

As validações de formulário (campos obrigatórios, e-mail em formato
válido, login duplicado, senha mínima de 6 caracteres, quantidade
não-negativa) também espelham as regras já validadas por
`UsuarioServiceTest` e `EquipamentoServiceTest` na Etapa 7.

## Preparação para a Etapa 9

A estrutura de arquivos foi pensada para facilitar a migração para
Spring MVC/Thymeleaf na Etapa 9, seguindo o mesmo padrão já usado
no projeto Casa Cultural Cinema:

- Cada página HTML pode virar um template Thymeleaf quase sem
  alterações de marcação (a sidebar/topo, hoje montados via
  `layout.js`, podem virar um fragment Thymeleaf reutilizável).
- `mock-data.js` concentra toda a "camada de dados" simulada — na
  Etapa 9, suas funções (`listarUsuarios`, `salvarEquipamento`,
  `autenticar` etc.) serão substituídas por chamadas `fetch()` a
  endpoints REST, mantendo a mesma interface para o restante do
  código (`dashboard.js`, `usuarios.js` etc. não precisam mudar).
- `calcularNivelEstoque()` em JS deixa de ser necessário assim que o
  back-end passar a devolver o nível já calculado — a função pode ser
  removida com uma única alteração pontual.
