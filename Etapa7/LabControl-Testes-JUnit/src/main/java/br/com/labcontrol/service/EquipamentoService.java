package br.com.labcontrol.service;

import br.com.labcontrol.dao.EquipamentoDAO;
import br.com.labcontrol.exception.RegistroNaoEncontradoException;
import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.Equipamento;

import java.util.List;

/**
 * Regras de negócio relacionadas a Equipamento.
 * Ver justificativa detalhada em UsuarioService — o mesmo princípio
 * (SRP: separar regra de negócio de interface e de persistência) é
 * aplicado aqui.
 */
public class EquipamentoService {

    private final EquipamentoDAO equipamentoDAO;

    public EquipamentoService(EquipamentoDAO equipamentoDAO) {
        this.equipamentoDAO = equipamentoDAO;
    }

    public Equipamento cadastrar(Equipamento equipamento) {
        validar(equipamento);
        return equipamentoDAO.salvar(equipamento);
    }

    public void atualizar(Equipamento equipamento) {
        validar(equipamento);
        buscarPorIdOuFalhar(equipamento.getId());
        equipamentoDAO.atualizar(equipamento);
    }

    public void excluir(int id) {
        buscarPorIdOuFalhar(id);
        equipamentoDAO.excluir(id);
    }

    public List<Equipamento> listarTodos() {
        return equipamentoDAO.listarTodos();
    }

    public List<Equipamento> buscarPorNome(String nomeBusca) {
        return equipamentoDAO.buscarPorNome(nomeBusca == null ? "" : nomeBusca.trim());
    }

    public Equipamento buscarPorIdOuFalhar(int id) {
        return equipamentoDAO.buscarPorId(id)
            .orElseThrow(() -> new RegistroNaoEncontradoException("Equipamento não encontrado (id=" + id + ")."));
    }

    private void validar(Equipamento equipamento) {
        if (equipamento == null) {
            throw new ValidacaoException("Equipamento não pode ser nulo.");
        }
        if (isVazio(equipamento.getNome())) {
            throw new ValidacaoException("O nome é obrigatório.");
        }
        if (isVazio(equipamento.getDescricao())) {
            throw new ValidacaoException("A descrição é obrigatória.");
        }
        if (equipamento.getStatus() == null) {
            throw new ValidacaoException("O status é obrigatório.");
        }
        // No código desktop original, o valor digitado em txtQuantidade era
        // convertido com Integer.parseInt() diretamente no actionPerformed,
        // sem qualquer tratamento — um NumberFormatException derrubava a
        // interface com uma tela de erro genérica. Além disso, nenhuma
        // regra impedia quantidades negativas.
        if (equipamento.getQuantidade() < 0) {
            throw new ValidacaoException("A quantidade não pode ser negativa.");
        }
    }

    private boolean isVazio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    /**
     * Regra de negócio nova, criada nesta etapa para servir de alvo aos
     * testes unitários com JUnit: classifica o nível de estoque de um
     * equipamento a partir da quantidade cadastrada.
     *
     * Extraída como método próprio (SRP) justamente para poder ser
     * testada isoladamente, sem depender de banco de dados — a regra é
     * um cálculo puro, sem efeitos colaterais.
     *
     * Faixas adotadas:
     *  - quantidade == 0                -> ESGOTADO
     *  - quantidade entre 1 e 2         -> CRITICO   (estoque muito baixo)
     *  - quantidade entre 3 e 5         -> BAIXO
     *  - quantidade a partir de 6       -> NORMAL
     */
    public NivelEstoque calcularNivelEstoque(int quantidade) {
        if (quantidade < 0) {
            throw new ValidacaoException("A quantidade não pode ser negativa.");
        }
        if (quantidade == 0) {
            return NivelEstoque.ESGOTADO;
        }
        if (quantidade <= 2) {
            return NivelEstoque.CRITICO;
        }
        if (quantidade <= 5) {
            return NivelEstoque.BAIXO;
        }
        return NivelEstoque.NORMAL;
    }

    /**
     * Calcula a quantidade restante após a baixa (retirada) de um número
     * de unidades de um equipamento, validando que não é possível
     * retirar mais unidades do que as disponíveis em estoque.
     *
     * Assim como calcularNivelEstoque, é um cálculo puro (sem acesso a
     * DAO), extraído especificamente para ser coberto por testes
     * unitários JUnit nesta etapa.
     */
    public int calcularQuantidadeAposBaixa(int quantidadeAtual, int quantidadeRetirada) {
        if (quantidadeRetirada <= 0) {
            throw new ValidacaoException("A quantidade a retirar deve ser maior que zero.");
        }
        if (quantidadeRetirada > quantidadeAtual) {
            throw new ValidacaoException("Quantidade insuficiente em estoque para essa retirada.");
        }
        return quantidadeAtual - quantidadeRetirada;
    }

    /**
     * Níveis de estoque possíveis para um equipamento, usados por
     * calcularNivelEstoque(int).
     */
    public enum NivelEstoque {
        ESGOTADO,
        CRITICO,
        BAIXO,
        NORMAL
    }
}
