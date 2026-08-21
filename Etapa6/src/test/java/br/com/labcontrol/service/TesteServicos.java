package br.com.labcontrol.service;

import br.com.labcontrol.exception.AutenticacaoException;
import br.com.labcontrol.exception.RegistroNaoEncontradoException;
import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.Equipamento;
import br.com.labcontrol.model.PerfilUsuario;
import br.com.labcontrol.model.StatusEquipamento;
import br.com.labcontrol.model.Usuario;

import java.util.List;

/**
 * Classe de testes manuais (sem framework de testes) executada via
 * método main(), conforme solicitado no roteiro da Etapa 6:
 * "Procure implementar testes no método main() do projeto para
 * certificar-se de que tudo está funcionando."
 *
 * Usa os DAOs fake (em memória) para validar toda a camada de serviço
 * sem depender de um banco MySQL configurado, o que também comprova, na
 * prática, o benefício do Dependency Inversion Principle aplicado no
 * projeto: a mesma UsuarioService/EquipamentoService funciona tanto com
 * o DAO JDBC real quanto com esta implementação de teste.
 */
public class TesteServicos {

    private static int testesExecutados = 0;
    private static int testesComFalha = 0;

    public static void main(String[] args) {
        testarCadastroDeUsuarioValido();
        testarCadastroDeUsuarioComCampoObrigatorioVazio();
        testarLoginDuplicadoNaoPermitido();
        testarAutenticacaoComSucesso();
        testarAutenticacaoComCredenciaisInvalidas();
        testarAtualizacaoDeUsuarioInexistente();

        testarCadastroDeEquipamentoValido();
        testarCadastroDeEquipamentoComQuantidadeNegativa();
        testarBuscaDeEquipamentoPorNome();
        testarExclusaoDeEquipamentoInexistente();

        testarRegrasDeAutorizacaoPorPerfil();

        System.out.println();
        System.out.println("======================================");
        System.out.println("Testes executados: " + testesExecutados);
        System.out.println("Testes com falha : " + testesComFalha);
        System.out.println(testesComFalha == 0 ? "RESULTADO: TODOS OS TESTES PASSARAM" : "RESULTADO: HÁ TESTES FALHANDO");
        System.out.println("======================================");
    }

    // ---------- Testes de UsuarioService ----------

    private static void testarCadastroDeUsuarioValido() {
        iniciar("Cadastro de usuário válido");
        UsuarioService service = new UsuarioService(new UsuarioDAOFake());

        Usuario usuario = new Usuario("Maria Silva", "maria@lab.com", PerfilUsuario.OPERADOR, "maria", "123");
        Usuario salvo = service.cadastrar(usuario);

        checar(salvo.getId() > 0, "Usuário deveria receber um id gerado.");
        checar(service.listarTodos().size() == 1, "Deveria existir 1 usuário cadastrado.");
    }

    private static void testarCadastroDeUsuarioComCampoObrigatorioVazio() {
        iniciar("Cadastro de usuário com nome vazio deve falhar");
        UsuarioService service = new UsuarioService(new UsuarioDAOFake());

        try {
            service.cadastrar(new Usuario("", "x@lab.com", PerfilUsuario.OPERADOR, "x", "123"));
            falhar("Deveria ter lançado ValidacaoException para nome vazio.");
        } catch (ValidacaoException e) {
            checar(true, "");
        }
    }

    private static void testarLoginDuplicadoNaoPermitido() {
        iniciar("Login duplicado não deve ser permitido");
        UsuarioService service = new UsuarioService(new UsuarioDAOFake());

        service.cadastrar(new Usuario("Usuário 1", "u1@lab.com", PerfilUsuario.OPERADOR, "duplicado", "123"));
        try {
            service.cadastrar(new Usuario("Usuário 2", "u2@lab.com", PerfilUsuario.OPERADOR, "duplicado", "456"));
            falhar("Deveria ter lançado ValidacaoException para login duplicado.");
        } catch (ValidacaoException e) {
            checar(true, "");
        }
    }

    private static void testarAutenticacaoComSucesso() {
        iniciar("Autenticação com credenciais corretas");
        UsuarioService service = new UsuarioService(new UsuarioDAOFake());
        service.cadastrar(new Usuario("Admin", "admin@lab.com", PerfilUsuario.ADMINISTRADOR, "admin", "123"));

        Usuario autenticado = service.autenticar("admin", "123");
        checar(autenticado.getPerfil() == PerfilUsuario.ADMINISTRADOR, "Perfil autenticado deveria ser ADMINISTRADOR.");
    }

    private static void testarAutenticacaoComCredenciaisInvalidas() {
        iniciar("Autenticação com credenciais inválidas deve falhar");
        UsuarioService service = new UsuarioService(new UsuarioDAOFake());
        service.cadastrar(new Usuario("Admin", "admin@lab.com", PerfilUsuario.ADMINISTRADOR, "admin", "123"));

        try {
            service.autenticar("admin", "senha-errada");
            falhar("Deveria ter lançado AutenticacaoException.");
        } catch (AutenticacaoException e) {
            checar(true, "");
        }
    }

    private static void testarAtualizacaoDeUsuarioInexistente() {
        iniciar("Atualização de usuário inexistente deve falhar");
        UsuarioService service = new UsuarioService(new UsuarioDAOFake());

        Usuario usuario = new Usuario("Fantasma", "fantasma@lab.com", PerfilUsuario.OPERADOR, "fantasma", "123");
        usuario.setId(999);

        try {
            service.atualizar(usuario);
            falhar("Deveria ter lançado RegistroNaoEncontradoException.");
        } catch (RegistroNaoEncontradoException e) {
            checar(true, "");
        }
    }

    // ---------- Testes de EquipamentoService ----------

    private static void testarCadastroDeEquipamentoValido() {
        iniciar("Cadastro de equipamento válido");
        EquipamentoService service = new EquipamentoService(new EquipamentoDAOFake());

        Equipamento equipamento = new Equipamento("Microscópio", "Equipamento óptico", 5, StatusEquipamento.DISPONIVEL);
        Equipamento salvo = service.cadastrar(equipamento);

        checar(salvo.getId() > 0, "Equipamento deveria receber um id gerado.");
    }

    private static void testarCadastroDeEquipamentoComQuantidadeNegativa() {
        iniciar("Cadastro de equipamento com quantidade negativa deve falhar");
        EquipamentoService service = new EquipamentoService(new EquipamentoDAOFake());

        try {
            service.cadastrar(new Equipamento("Balança", "Balança digital", -1, StatusEquipamento.DISPONIVEL));
            falhar("Deveria ter lançado ValidacaoException para quantidade negativa.");
        } catch (ValidacaoException e) {
            checar(true, "");
        }
    }

    private static void testarBuscaDeEquipamentoPorNome() {
        iniciar("Busca de equipamento por nome (parcial)");
        EquipamentoService service = new EquipamentoService(new EquipamentoDAOFake());

        service.cadastrar(new Equipamento("Centrífuga", "Equipamento de separação", 2, StatusEquipamento.DISPONIVEL));
        service.cadastrar(new Equipamento("Microscópio", "Equipamento óptico", 5, StatusEquipamento.EM_USO));

        List<Equipamento> resultado = service.buscarPorNome("micro");
        checar(resultado.size() == 1, "Busca por 'micro' deveria retornar 1 resultado.");
    }

    private static void testarExclusaoDeEquipamentoInexistente() {
        iniciar("Exclusão de equipamento inexistente deve falhar");
        EquipamentoService service = new EquipamentoService(new EquipamentoDAOFake());

        try {
            service.excluir(999);
            falhar("Deveria ter lançado RegistroNaoEncontradoException.");
        } catch (RegistroNaoEncontradoException e) {
            checar(true, "");
        }
    }

    // ---------- Testes de AutorizacaoService ----------

    private static void testarRegrasDeAutorizacaoPorPerfil() {
        iniciar("Regras de autorização por perfil");
        AutorizacaoService autorizacao = new AutorizacaoService();

        checar(autorizacao.podeGerenciarUsuarios(PerfilUsuario.ADMINISTRADOR), "Administrador deveria gerenciar usuários.");
        checar(!autorizacao.podeGerenciarUsuarios(PerfilUsuario.OPERADOR), "Operador não deveria gerenciar usuários.");
        checar(autorizacao.podeGerenciarEquipamentos(PerfilUsuario.TECNICO_LABORATORIO), "Técnico deveria gerenciar equipamentos.");
        checar(!autorizacao.podeGerenciarEquipamentos(PerfilUsuario.OPERADOR), "Operador não deveria gerenciar equipamentos.");
        checar(autorizacao.podeConsultarEquipamentos(PerfilUsuario.OPERADOR), "Operador deveria poder consultar equipamentos.");
    }

    // ---------- Infraestrutura mínima de teste ----------

    private static void iniciar(String nomeDoTeste) {
        testesExecutados++;
        System.out.println("[TESTE] " + nomeDoTeste);
    }

    private static void checar(boolean condicao, String mensagemSeFalhar) {
        if (condicao) {
            System.out.println("   OK");
        } else {
            testesComFalha++;
            System.out.println("   FALHOU: " + mensagemSeFalhar);
        }
    }

    private static void falhar(String mensagem) {
        testesComFalha++;
        System.out.println("   FALHOU: " + mensagem);
    }
}
