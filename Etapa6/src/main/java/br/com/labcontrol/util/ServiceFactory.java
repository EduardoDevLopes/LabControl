package br.com.labcontrol.util;

import br.com.labcontrol.dao.EquipamentoDAO;
import br.com.labcontrol.dao.EquipamentoDAOJdbc;
import br.com.labcontrol.dao.UsuarioDAO;
import br.com.labcontrol.dao.UsuarioDAOJdbc;
import br.com.labcontrol.service.AutorizacaoService;
import br.com.labcontrol.service.EquipamentoService;
import br.com.labcontrol.service.UsuarioService;

/**
 * Ponto único de composição das dependências da aplicação
 * (uma "poor man's" injeção de dependência, sem framework).
 *
 * Isola em um só lugar o "new UsuarioDAO()" / "new EquipamentoDAO()" que,
 * no projeto original, era repetido em cada JFrame. Assim, as telas Swing
 * (e, no futuro, os controllers web) apenas pedem o serviço já pronto,
 * sem conhecer os detalhes de montagem (qual implementação de DAO usar,
 * qual ConnectionFactory etc.).
 */
public final class ServiceFactory {

    private static final ConnectionFactory CONNECTION_FACTORY = new MySqlConnectionFactory();
    private static final UsuarioDAO USUARIO_DAO = new UsuarioDAOJdbc(CONNECTION_FACTORY);
    private static final EquipamentoDAO EQUIPAMENTO_DAO = new EquipamentoDAOJdbc(CONNECTION_FACTORY);

    private static final UsuarioService USUARIO_SERVICE = new UsuarioService(USUARIO_DAO);
    private static final EquipamentoService EQUIPAMENTO_SERVICE = new EquipamentoService(EQUIPAMENTO_DAO);
    private static final AutorizacaoService AUTORIZACAO_SERVICE = new AutorizacaoService();

    private ServiceFactory() {
    }

    public static UsuarioService usuarioService() {
        return USUARIO_SERVICE;
    }

    public static EquipamentoService equipamentoService() {
        return EQUIPAMENTO_SERVICE;
    }

    public static AutorizacaoService autorizacaoService() {
        return AUTORIZACAO_SERVICE;
    }
}
