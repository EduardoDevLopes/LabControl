/**
 * LabControl — Tela de login
 * Validação de campos obrigatórios e autenticação simulada via
 * LabControlDados.autenticar() (Etapa 9 substituirá por uma chamada
 * de API real, mantendo a mesma estrutura de validação).
 */

document.addEventListener("DOMContentLoaded", () => {
  // Se já existe sessão ativa, pula direto para o dashboard.
  if (LabControlDados.sessaoAtual()) {
    window.location.href = "dashboard.html";
    return;
  }

  const form = document.getElementById("form-login");
  const campoLogin = document.getElementById("login");
  const campoSenha = document.getElementById("senha");
  const erroLogin = document.getElementById("erro-login");
  const erroSenha = document.getElementById("erro-senha");
  const alerta = document.getElementById("alerta-login");

  function limparErros() {
    campoLogin.classList.remove("campo-invalido");
    campoSenha.classList.remove("campo-invalido");
    erroLogin.textContent = "";
    erroSenha.textContent = "";
    alerta.hidden = true;
    alerta.textContent = "";
  }

  function validar() {
    let valido = true;

    if (!campoLogin.value.trim()) {
      campoLogin.classList.add("campo-invalido");
      erroLogin.textContent = "Informe o login.";
      valido = false;
    }

    if (!campoSenha.value) {
      campoSenha.classList.add("campo-invalido");
      erroSenha.textContent = "Informe a senha.";
      valido = false;
    }

    return valido;
  }

  form.addEventListener("submit", (evento) => {
    evento.preventDefault();
    limparErros();

    if (!validar()) return;

    const sessao = LabControlDados.autenticar(campoLogin.value.trim(), campoSenha.value);

    if (!sessao) {
      alerta.hidden = false;
      alerta.textContent = "Login ou senha inválidos.";
      return;
    }

    window.location.href = "dashboard.html";
  });
});
