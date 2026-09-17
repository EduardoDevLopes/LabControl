package br.com.labcontrol.service;

import br.com.labcontrol.exception.AutenticacaoException;
import br.com.labcontrol.exception.RegistroNaoEncontradoException;
import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.PerfilUsuario;
import br.com.labcontrol.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários (JUnit 5) da camada de serviço de Usuario.
 * Usa o UsuarioDAOFake (em memória) para isolar os testes de qualquer
 * acesso a banco de dados real, conforme recomendado no roteiro da
 * Etapa 7 ("funcionalidades com acesso ao banco de dados podem ser
 * dispensadas desse teste").
 */
class UsuarioServiceTest {

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(new UsuarioDAOFake());
    }

    @Test
    @DisplayName("Cadastro de usuário válido deve receber id gerado")
    void cadastroDeUsuarioValidoDeveGerarId() {
        Usuario usuario = new Usuario("Maria Silva", "maria@lab.com", PerfilUsuario.OPERADOR, "maria", "123");
        Usuario salvo = service.cadastrar(usuario);
        assertTrue(salvo.getId() > 0);
    }

    @Test
    @DisplayName("Cadastro com nome vazio deve lançar ValidacaoException")
    void cadastroComNomeVazioDeveFalhar() {
        Usuario usuario = new Usuario("", "x@lab.com", PerfilUsuario.OPERADOR, "x", "123");
        assertThrows(ValidacaoException.class, () -> service.cadastrar(usuario));
    }

    @Test
    @DisplayName("Login duplicado não deve ser permitido")
    void loginDuplicadoDeveFalhar() {
        service.cadastrar(new Usuario("Usuário 1", "u1@lab.com", PerfilUsuario.OPERADOR, "duplicado", "123"));
        Usuario segundo = new Usuario("Usuário 2", "u2@lab.com", PerfilUsuario.OPERADOR, "duplicado", "456");
        assertThrows(ValidacaoException.class, () -> service.cadastrar(segundo));
    }

    @Test
    @DisplayName("Autenticação com credenciais corretas deve retornar o usuário")
    void autenticacaoComSucesso() {
        service.cadastrar(new Usuario("Admin", "admin@lab.com", PerfilUsuario.ADMINISTRADOR, "admin", "123"));
        Usuario autenticado = service.autenticar("admin", "123");
        assertEquals(PerfilUsuario.ADMINISTRADOR, autenticado.getPerfil());
    }

    @Test
    @DisplayName("Autenticação com senha incorreta deve lançar AutenticacaoException")
    void autenticacaoComSenhaIncorretaDeveFalhar() {
        service.cadastrar(new Usuario("Admin", "admin@lab.com", PerfilUsuario.ADMINISTRADOR, "admin", "123"));
        assertThrows(AutenticacaoException.class, () -> service.autenticar("admin", "senha-errada"));
    }

    @Test
    @DisplayName("Atualização de usuário inexistente deve lançar RegistroNaoEncontradoException")
    void atualizacaoDeUsuarioInexistenteDeveFalhar() {
        Usuario usuario = new Usuario("Fantasma", "fantasma@lab.com", PerfilUsuario.OPERADOR, "fantasma", "123");
        usuario.setId(999);
        assertThrows(RegistroNaoEncontradoException.class, () -> service.atualizar(usuario));
    }
}
