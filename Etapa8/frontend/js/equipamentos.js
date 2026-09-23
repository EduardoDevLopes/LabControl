/**
 * LabControl — Listagem de equipamentos
 * Busca por nome, exibição do nível de estoque calculado
 * (LabControlDados.calcularNivelEstoque) e exclusão com confirmação.
 */

document.addEventListener("DOMContentLoaded", () => {
  const sessao = LabControlLayout.iniciarPagina("equipamentos");
  if (!sessao) return;

  const corpoTabela = document.getElementById("corpo-tabela-equipamentos");
  const mensagemSemResultados = document.getElementById("mensagem-sem-resultados");
  const campoBusca = document.getElementById("campo-busca");
  const modalExclusao = document.getElementById("modal-exclusao");
  const textoModal = document.getElementById("modal-exclusao-texto");
  const botaoCancelar = document.getElementById("botao-cancelar-exclusao");
  const botaoConfirmar = document.getElementById("botao-confirmar-exclusao");

  let idParaExcluir = null;

  function renderizar(termo) {
    const termoNormalizado = (termo || "").trim().toLowerCase();
    const equipamentos = LabControlDados.listarEquipamentos().filter((equipamento) => {
      if (!termoNormalizado) return true;
      return equipamento.nome.toLowerCase().includes(termoNormalizado);
    });

    if (equipamentos.length === 0) {
      corpoTabela.innerHTML = "";
      mensagemSemResultados.hidden = false;
      return;
    }

    mensagemSemResultados.hidden = true;
    corpoTabela.innerHTML = equipamentos
      .map((equipamento) => {
        const nivel = LabControlDados.calcularNivelEstoque(equipamento.quantidade);
        const classeEtiqueta = "etiqueta-" + nivel.toLowerCase();
        const rotuloNivel = LabControlDados.NIVEL_ROTULO[nivel];
        const rotuloStatus = LabControlDados.STATUS_ROTULO[equipamento.status] || equipamento.status;

        return `
          <tr>
            <td class="celula-principal">${equipamento.nome}</td>
            <td>${equipamento.quantidade}</td>
            <td><span class="etiqueta ${classeEtiqueta}">${rotuloNivel}</span></td>
            <td>${rotuloStatus}</td>
            <td class="coluna-acoes">
              <a class="btn btn-secundario" href="equipamento-form.html?id=${equipamento.id}">Editar</a>
              <button type="button" class="btn btn-perigo" data-excluir="${equipamento.id}" data-nome="${equipamento.nome}">Excluir</button>
            </td>
          </tr>
        `;
      })
      .join("");
  }

  campoBusca.addEventListener("input", (evento) => renderizar(evento.target.value));

  corpoTabela.addEventListener("click", (evento) => {
    const botao = evento.target.closest("[data-excluir]");
    if (!botao) return;

    idParaExcluir = botao.getAttribute("data-excluir");
    const nome = botao.getAttribute("data-nome");
    textoModal.textContent = `Tem certeza de que deseja excluir o equipamento "${nome}"? Esta ação não pode ser desfeita.`;
    modalExclusao.hidden = false;
  });

  botaoCancelar.addEventListener("click", () => {
    idParaExcluir = null;
    modalExclusao.hidden = true;
  });

  botaoConfirmar.addEventListener("click", () => {
    if (idParaExcluir === null) return;
    LabControlDados.excluirEquipamento(idParaExcluir);
    idParaExcluir = null;
    modalExclusao.hidden = true;
    renderizar(campoBusca.value);
  });

  renderizar("");
});
