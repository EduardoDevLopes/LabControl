/**
 * LabControl — Formulário de usuário (cadastro e edição)
 *
 * A mesma página atende cadastro e edição: se a URL trouxer
 * ?id=<n>, carrega o usuário existente; caso contrário, é um
 * cadastro novo. Validações replicam as regras já cobertas pelos
 * testes JUnit de UsuarioService (Etapa 7): nome obrigatório,
 * e-mail em formato válido, login obrigatório e sem duplicidade,
 * senha obrigatória no cadastro, perfil obrigatório.
 */

document.addEventListener("DOMContentLoaded", () => {
  const sessao = LabControlLayout.iniciarPagina("usuarios");
  if (!sessao) return;

  const parametros = new URLSearchParams(window.location.search);
  const idEdicao = parametros.get("id");

  const form = document.getElementById("form-usuario");
  const campoId = document.getElementById("id");
  const campoNome = document.getElementById("nome");
  const campoEmail = document.getElementById("email");
  const campoLogin = document.getElementById("login");
  const campoSenha = document.getElementById("senha");
  const campoPerfil = document.getElementById("perfil");
  const tituloPagina = document.getElementById("titulo-pagina");

  const erros = {
    nome: document.getElementById("erro-nome"),
    email: document.getElementById("erro-email"),
    login: document.getElementById("erro-login"),
    senha: document.getElementById("erro-senha"),
    perfil: document.getElementById("erro-perfil"),
  };

  const camposComErro = {
    nome: campoNome,
    email: campoEmail,
    login: campoLogin,
    senha: campoSenha,
    perfil: campoPerfil,
  };

  let modoEdicao = false;

  if (idEdicao) {
    const usuario = LabControlDados.buscarUsuarioPorId(idEdicao);
    if (usuario) {
      modoEdicao = true;
      tituloPagina.textContent = "Editar usuário";
      campoId.value = usuario.id;
      campoNome.value = usuario.nome;
      campoEmail.value = usuario.email;
      campoLogin.value = usuario.login;
      campoPerfil.value = usuario.perfil;
      campoSenha.placeholder = "Deixe em branco para manter a senha atual";
    }
  }

  function limparErros() {
    Object.values(erros).forEach((elemento) => (elemento.textContent = ""));
    Object.values(camposComErro).forEach((campo) => campo.classList.remove("campo-invalido"));
  }

  function marcarErro(chave, mensagem) {
    erros[chave].textContent = mensagem;
    camposComErro[chave].classList.add("campo-invalido");
  }

  function emailValido(valor) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(valor);
  }

  function validar() {
    let valido = true;

    if (!campoNome.value.trim()) {
      marcarErro("nome", "Informe o nome completo.");
      valido = false;
    }

    if (!campoEmail.value.trim()) {
      marcarErro("email", "Informe o e-mail.");
      valido = false;
    } else if (!emailValido(campoEmail.value.trim())) {
      marcarErro("email", "Informe um e-mail em formato válido.");
      valido = false;
    }

    if (!campoLogin.value.trim()) {
      marcarErro("login", "Informe o login.");
      valido = false;
    } else {
      const idAtual = modoEdicao ? Number(campoId.value) : null;
      if (LabControlDados.existeLogin(campoLogin.value.trim(), idAtual)) {
        marcarErro("login", "Já existe um usuário com este login.");
        valido = false;
      }
    }

    if (!modoEdicao && !campoSenha.value) {
      marcarErro("senha", "Informe uma senha para o novo usuário.");
      valido = false;
    } else if (campoSenha.value && campoSenha.value.length < 6) {
      marcarErro("senha", "A senha deve ter ao menos 6 caracteres.");
      valido = false;
    }

    if (!campoPerfil.value) {
      marcarErro("perfil", "Selecione um perfil.");
      valido = false;
    }

    return valido;
  }

  form.addEventListener("submit", (evento) => {
    evento.preventDefault();
    limparErros();

    if (!validar()) return;

    const dadosUsuario = {
      nome: campoNome.value.trim(),
      email: campoEmail.value.trim(),
      login: campoLogin.value.trim(),
      perfil: campoPerfil.value,
    };

    if (modoEdicao) {
      dadosUsuario.id = Number(campoId.value);
      if (campoSenha.value) {
        dadosUsuario.senha = campoSenha.value;
      }
    } else {
      dadosUsuario.senha = campoSenha.value;
    }

    LabControlDados.salvarUsuario(dadosUsuario);
    window.location.href = "usuarios.html";
  });
});
