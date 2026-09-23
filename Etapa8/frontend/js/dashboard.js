/**
 * LabControl — Dashboard
 * Calcula indicadores a partir dos dados simulados e lista os
 * equipamentos cujo nível de estoque é BAIXO ou CRITICO/ESGOTADO,
 * usando a mesma regra de LabControlDados.calcularNivelEstoque().
 */

document.addEventListener("DOMContentLoaded", () => {
  const sessao = LabControlLayout.iniciarPagina("dashboard");
  if (!sessao) return;

  const equipamentos = LabControlDados.listarEquipamentos();
  const usuarios = LabControlDados.listarUsuarios();

  const equipamentosComNivel = equipamentos.map((equipamento) => ({
    ...equipamento,
    nivel: LabControlDados.calcularNivelEstoque(equipamento.quantidade),
  }));

  const totalEquipamentos = equipamentos.length;
  const emAlerta = equipamentosComNivel.filter(
    (equipamento) => equipamento.nivel === "CRITICO" || equipamento.nivel === "ESGOTADO" || equipamento.nivel === "BAIXO"
  );

  document.getElementById("indicadores").innerHTML = `
    <div class="indicador">
      <p class="indicador__rotulo">Total de equipamentos</p>
      <p class="indicador__valor">${totalEquipamentos}</p>
    </div>
    <div class="indicador indicador--alerta">
      <p class="indicador__rotulo">Estoque baixo ou crítico</p>
      <p class="indicador__valor">${emAlerta.length}</p>
    </div>
    <div class="indicador">
      <p class="indicador__rotulo">Usuários cadastrados</p>
      <p class="indicador__valor">${usuarios.length}</p>
    </div>
  `;

  const corpoTabela = document.getElementById("corpo-tabela-alerta");
  const mensagemSemAlertas = document.getElementById("mensagem-sem-alertas");
  const tabela = document.getElementById("tabela-alerta-estoque");

  if (emAlerta.length === 0) {
    tabela.hidden = true;
    mensagemSemAlertas.hidden = false;
    return;
  }

  corpoTabela.innerHTML = emAlerta
    .sort((a, b) => a.quantidade - b.quantidade)
    .map((equipamento) => {
      const classeEtiqueta = "etiqueta-" + equipamento.nivel.toLowerCase();
      const rotuloNivel = LabControlDados.NIVEL_ROTULO[equipamento.nivel];
      return `
        <tr>
          <td class="celula-principal">${equipamento.nome}</td>
          <td>${equipamento.quantidade}</td>
          <td><span class="etiqueta ${classeEtiqueta}">${rotuloNivel}</span></td>
        </tr>
      `;
    })
    .join("");
});
