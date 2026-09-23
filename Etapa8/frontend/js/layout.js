/**
 * LabControl — Layout compartilhado (sidebar + topo)
 *
 * Gera o HTML da sidebar e da barra de topo, evitando duplicar essa
 * marcação nas 5 páginas internas. Recebe a página ativa para marcar
 * o link correspondente no menu.
 */

const LabControlLayout = (() => {
  function montarSidebar(paginaAtiva) {
    const links = [
      { chave: "dashboard", href: "dashboard.html", rotulo: "Dashboard" },
      { chave: "usuarios", href: "usuarios.html", rotulo: "Usuários" },
      { chave: "equipamentos", href: "equipamentos.html", rotulo: "Equipamentos" },
    ];

    const itensHtml = links
      .map((link) => {
        const classeAtiva = link.chave === paginaAtiva ? " ativo" : "";
        return `<a class="sidebar__link${classeAtiva}" href="${link.href}">${link.rotulo}</a>`;
      })
      .join("\n");

    return `
      <aside class="sidebar">
        <div class="sidebar__marca">
          <span class="sidebar__marca-icone">◈</span>
          <span class="sidebar__marca-nome">LabControl</span>
        </div>
        <nav class="sidebar__nav">
          ${itensHtml}
        </nav>
        <div class="sidebar__rodape">
          <button type="button" class="sidebar__sair" id="botao-sair">Sair</button>
        </div>
      </aside>
    `;
  }

  function montarTopo(sessao) {
    const rotuloPerfil = LabControlDados.PERFIL_ROTULO[sessao.perfil] || sessao.perfil;
    return `
      <header class="topo">
        <div></div>
        <div class="topo__usuario">
          <span class="topo__usuario-nome">${sessao.nome}</span>
          <span class="topo__usuario-perfil">${rotuloPerfil}</span>
        </div>
      </header>
    `;
  }

  /**
   * Monta o esqueleto completo (sidebar + topo) dentro do elemento
   * #app, exige sessão ativa e devolve a sessão para a página usar.
   * A página deve conter <div id="app"><main class="pagina" id="conteudo-pagina">...</main></div>
   */
  function iniciarPagina(paginaAtiva) {
    const sessao = LabControlDados.exigirSessao();
    if (!sessao) return null;

    const app = document.getElementById("app");
    const conteudoOriginal = document.getElementById("conteudo-pagina");
    const conteudoHtml = conteudoOriginal ? conteudoOriginal.outerHTML : "";

    app.innerHTML = `
      ${montarSidebar(paginaAtiva)}
      <div class="conteudo">
        ${montarTopo(sessao)}
        ${conteudoHtml}
      </div>
    `;

    document.getElementById("botao-sair").addEventListener("click", () => {
      LabControlDados.encerrarSessao();
      window.location.href = "index.html";
    });

    return sessao;
  }

  return { iniciarPagina };
})();
