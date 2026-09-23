/**
 * LabControl — Formulário de equipamento (cadastro e edição)
 *
 * Além das validações padrão, esta tela mostra em tempo real o
 * nível de estoque que resultaria da quantidade digitada, usando a
 * mesma regra testada em EquipamentoServiceTest (Etapa 7):
 * 0 = esgotado, 1–2 = crítico, 3–5 = baixo, 6+ = normal.
 */

document.addEventListener("DOMContentLoaded", () => {
  const sessao = LabControlLayout.iniciarPagina("equipamentos");
  if (!sessao) return;

  const parametros = new URLSearchParams(window.location.search);
  const idEdicao = parametros.get("id");

  const form = document.getElementById("form-equipamento");
  const campoId = document.getElementById("id");
  const campoNome = document.getElementById("nome");
  const campoDescricao = document.getElementById("descricao");
  const campoQuantidade = document.getElementById("quantidade");
  const campoStatus = document.getElementById("status");
  const tituloPagina = document.getElementById("titulo-pagina");

  const previaNivel = document.getElementById("previa-nivel");
  const etiquetaPreviaNivel = document.getElementById("etiqueta-previa-nivel");

  const erros = {
    nome: document.getElementById("erro-nome"),
    descricao: document.getElementById("erro-descricao"),
    quantidade: document.getElementById("erro-quantidade"),
    status: document.getElementById("erro-status"),
  };

  const camposComErro = {
    nome: campoNome,
    descricao: campoDescricao,
    quantidade: campoQuantidade,
    status: campoStatus,
  };

  let modoEdicao = false;

  if (idEdicao) {
    const equipamento = LabControlDados.buscarEquipamentoPorId(idEdicao);
    if (equipamento) {
      modoEdicao = true;
      tituloPagina.textContent = "Editar equipamento";
      campoId.value = equipamento.id;
      campoNome.value = equipamento.nome;
      campoDescricao.value = equipamento.descricao || "";
      campoQuantidade.value = equipamento.quantidade;
      campoStatus.value = equipamento.status;
    }
  }

  function atualizarPreviaNivel() {
    const valor = campoQuantidade.value;
    if (valor === "" || Number(valor) < 0 || Number.isNaN(Number(valor))) {
      previaNivel.hidden = true;
      return;
    }

    const nivel = LabControlDados.calcularNivelEstoque(Number(valor));
    const rotulo = LabControlDados.NIVEL_ROTULO[nivel];

    etiquetaPreviaNivel.textContent = rotulo;
    etiquetaPreviaNivel.className = "etiqueta etiqueta-" + nivel.toLowerCase();
    previaNivel.hidden = false;
  }

  campoQuantidade.addEventListener("input", atualizarPreviaNivel);
  atualizarPreviaNivel();

  function limparErros() {
    Object.values(erros).forEach((elemento) => (elemento.textContent = ""));
    Object.values(camposComErro).forEach((campo) => campo.classList.remove("campo-invalido"));
  }

  function marcarErro(chave, mensagem) {
    erros[chave].textContent = mensagem;
    camposComErro[chave].classList.add("campo-invalido");
  }

  function validar() {
    let valido = true;

    if (!campoNome.value.trim()) {
      marcarErro("nome", "Informe o nome do equipamento.");
      valido = false;
    }

    const quantidade = campoQuantidade.value;
    if (quantidade === "") {
      marcarErro("quantidade", "Informe a quantidade em estoque.");
      valido = false;
    } else if (Number(quantidade) < 0 || !Number.isInteger(Number(quantidade))) {
      marcarErro("quantidade", "A quantidade deve ser um número inteiro igual ou maior que zero.");
      valido = false;
    }

    if (!campoStatus.value) {
      marcarErro("status", "Selecione o status do equipamento.");
      valido = false;
    }

    return valido;
  }

  form.addEventListener("submit", (evento) => {
    evento.preventDefault();
    limparErros();

    if (!validar()) return;

    const dadosEquipamento = {
      nome: campoNome.value.trim(),
      descricao: campoDescricao.value.trim(),
      quantidade: Number(campoQuantidade.value),
      status: campoStatus.value,
    };

    if (modoEdicao) {
      dadosEquipamento.id = Number(campoId.value);
    }

    LabControlDados.salvarEquipamento(dadosEquipamento);
    window.location.href = "equipamentos.html";
  });
});
