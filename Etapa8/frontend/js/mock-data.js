/**
 * LabControl — Dados simulados (mock)
 *
 * Etapa 8 pede apenas o front-end, sem conexão com banco de dados.
 * Este arquivo simula o que viria de uma API/JDBC na Etapa 9,
 * guardando os dados em memória (sessionStorage) para que a
 * navegação entre páginas preserve o estado durante a sessão.
 *
 * As regras aqui replicam deliberadamente a lógica já implementada e
 * testada em EquipamentoService.java (Etapa 6/7), para que a migração
 * para chamadas reais de API na Etapa 9 não exija reescrever a
 * lógica de exibição — apenas trocar a origem dos dados.
 */

const LabControlDados = (() => {
  const CHAVE_USUARIOS = "labcontrol_usuarios";
  const CHAVE_EQUIPAMENTOS = "labcontrol_equipamentos";
  const CHAVE_SESSAO = "labcontrol_sessao";

  const usuariosIniciais = [
    { id: 1, nome: "Ana Beatriz Souza", email: "ana.souza@labcontrol.com", login: "ana.souza", senha: "123456", perfil: "ADMINISTRADOR" },
    { id: 2, nome: "Carlos Eduardo Lima", email: "carlos.lima@labcontrol.com", login: "carlos.lima", senha: "123456", perfil: "TECNICO_LABORATORIO" },
    { id: 3, nome: "Fernanda Ribeiro", email: "fernanda.ribeiro@labcontrol.com", login: "fernanda.ribeiro", senha: "123456", perfil: "OPERADOR" },
  ];

  const equipamentosIniciais = [
    { id: 1, nome: "Microscópio óptico binocular", descricao: "Microscópio para aulas práticas de biologia.", quantidade: 8, status: "DISPONIVEL" },
    { id: 2, nome: "Balança analítica 0,1mg", descricao: "Balança de precisão para química analítica.", quantidade: 2, status: "DISPONIVEL" },
    { id: 3, nome: "Pipeta automática 1000µl", descricao: "Pipeta volumétrica ajustável.", quantidade: 0, status: "MANUTENCAO" },
    { id: 4, nome: "Estufa de secagem e esterilização", descricao: "Estufa para secagem de vidraria.", quantidade: 4, status: "DISPONIVEL" },
    { id: 5, nome: "Agitador magnético com aquecimento", descricao: "Agitador para soluções em bancada.", quantidade: 1, status: "EM_USO" },
    { id: 6, nome: "Kit de vidraria volumétrica", descricao: "Conjunto de béqueres e provetas.", quantidade: 15, status: "DISPONIVEL" },
  ];

  function carregar(chave, valorInicial) {
    const bruto = sessionStorage.getItem(chave);
    if (bruto) {
      try {
        return JSON.parse(bruto);
      } catch (erro) {
        console.warn("Não foi possível ler " + chave + ", restaurando valor inicial.", erro);
      }
    }
    sessionStorage.setItem(chave, JSON.stringify(valorInicial));
    return JSON.parse(JSON.stringify(valorInicial));
  }

  function salvar(chave, dados) {
    sessionStorage.setItem(chave, JSON.stringify(dados));
  }

  function proximoId(lista) {
    return lista.reduce((max, item) => Math.max(max, item.id), 0) + 1;
  }

  /**
   * Espelha EquipamentoService.calcularNivelEstoque(int) da Etapa 7.
   * Mantido em JS puro para facilitar a futura substituição por uma
   * chamada de API que devolva o nível já calculado no back-end.
   */
  function calcularNivelEstoque(quantidade) {
    if (quantidade === 0) return "ESGOTADO";
    if (quantidade <= 2) return "CRITICO";
    if (quantidade <= 5) return "BAIXO";
    return "NORMAL";
  }

  const NIVEL_ROTULO = {
    ESGOTADO: "Esgotado",
    CRITICO: "Crítico",
    BAIXO: "Baixo",
    NORMAL: "Normal",
  };

  const STATUS_ROTULO = {
    DISPONIVEL: "Disponível",
    EM_USO: "Em uso",
    MANUTENCAO: "Em manutenção",
  };

  const PERFIL_ROTULO = {
    ADMINISTRADOR: "Administrador",
    TECNICO_LABORATORIO: "Técnico de laboratório",
    OPERADOR: "Operador",
  };

  // ---- Usuários ----

  function listarUsuarios() {
    return carregar(CHAVE_USUARIOS, usuariosIniciais);
  }

  function buscarUsuarioPorId(id) {
    return listarUsuarios().find((usuario) => usuario.id === Number(id)) || null;
  }

  function existeLogin(login, ignorarId) {
    return listarUsuarios().some(
      (usuario) => usuario.login.toLowerCase() === login.toLowerCase() && usuario.id !== ignorarId
    );
  }

  function salvarUsuario(dadosUsuario) {
    const usuarios = listarUsuarios();
    if (dadosUsuario.id) {
      const indice = usuarios.findIndex((usuario) => usuario.id === dadosUsuario.id);
      if (indice === -1) throw new Error("Usuário não encontrado.");
      usuarios[indice] = { ...usuarios[indice], ...dadosUsuario };
    } else {
      dadosUsuario.id = proximoId(usuarios);
      usuarios.push(dadosUsuario);
    }
    salvar(CHAVE_USUARIOS, usuarios);
    return dadosUsuario;
  }

  function excluirUsuario(id) {
    const usuarios = listarUsuarios().filter((usuario) => usuario.id !== Number(id));
    salvar(CHAVE_USUARIOS, usuarios);
  }

  // ---- Equipamentos ----

  function listarEquipamentos() {
    return carregar(CHAVE_EQUIPAMENTOS, equipamentosIniciais);
  }

  function buscarEquipamentoPorId(id) {
    return listarEquipamentos().find((equipamento) => equipamento.id === Number(id)) || null;
  }

  function salvarEquipamento(dadosEquipamento) {
    const equipamentos = listarEquipamentos();
    if (dadosEquipamento.id) {
      const indice = equipamentos.findIndex((equipamento) => equipamento.id === dadosEquipamento.id);
      if (indice === -1) throw new Error("Equipamento não encontrado.");
      equipamentos[indice] = { ...equipamentos[indice], ...dadosEquipamento };
    } else {
      dadosEquipamento.id = proximoId(equipamentos);
      equipamentos.push(dadosEquipamento);
    }
    salvar(CHAVE_EQUIPAMENTOS, equipamentos);
    return dadosEquipamento;
  }

  function excluirEquipamento(id) {
    const equipamentos = listarEquipamentos().filter((equipamento) => equipamento.id !== Number(id));
    salvar(CHAVE_EQUIPAMENTOS, equipamentos);
  }

  // ---- Sessão (login simulado) ----

  function autenticar(login, senha) {
    const usuario = listarUsuarios().find(
      (candidato) => candidato.login.toLowerCase() === login.toLowerCase()
    );
    if (!usuario || usuario.senha !== senha) {
      return null;
    }
    const sessao = { id: usuario.id, nome: usuario.nome, perfil: usuario.perfil };
    sessionStorage.setItem(CHAVE_SESSAO, JSON.stringify(sessao));
    return sessao;
  }

  function sessaoAtual() {
    const bruto = sessionStorage.getItem(CHAVE_SESSAO);
    return bruto ? JSON.parse(bruto) : null;
  }

  function encerrarSessao() {
    sessionStorage.removeItem(CHAVE_SESSAO);
  }

  /**
   * Garante que existe uma sessão ativa; caso contrário, redireciona
   * para a tela de login. Chamado no topo de todas as páginas
   * internas (dashboard, usuários, equipamentos).
   */
  function exigirSessao() {
    const sessao = sessaoAtual();
    if (!sessao) {
      window.location.href = "index.html";
    }
    return sessao;
  }

  return {
    calcularNivelEstoque,
    NIVEL_ROTULO,
    STATUS_ROTULO,
    PERFIL_ROTULO,
    listarUsuarios,
    buscarUsuarioPorId,
    existeLogin,
    salvarUsuario,
    excluirUsuario,
    listarEquipamentos,
    buscarEquipamentoPorId,
    salvarEquipamento,
    excluirEquipamento,
    autenticar,
    sessaoAtual,
    encerrarSessao,
    exigirSessao,
  };
})();
