package br.com.labcontrol.service;

import br.com.labcontrol.exception.ValidacaoException;
import br.com.labcontrol.model.Equipamento;
import br.com.labcontrol.model.StatusEquipamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários (JUnit 5) da camada de serviço de Equipamento.
 *
 * Foco principal (conforme pedido na Etapa 7): os métodos de cálculo
 * puro criados nesta etapa, calcularNivelEstoque(int) e
 * calcularQuantidadeAposBaixa(int, int), que não acessam banco de
 * dados e por isso são ideais para teste unitário isolado.
 *
 * O EquipamentoDAOFake (implementação em memória, criada na Etapa 6)
 * é reaproveitado aqui apenas para satisfazer o construtor de
 * EquipamentoService — os testes de cálculo abaixo não fazem nenhuma
 * chamada ao DAO.
 */
class EquipamentoServiceTest {

    private EquipamentoService service;

    @BeforeEach
    void setUp() {
        service = new EquipamentoService(new EquipamentoDAOFake());
    }

    // ---------- calcularNivelEstoque(int) ----------

    @Test
    @DisplayName("Quantidade zero deve resultar em nível ESGOTADO")
    void quantidadeZeroDeveSerEsgotado() {
        assertEquals(EquipamentoService.NivelEstoque.ESGOTADO, service.calcularNivelEstoque(0));
    }

    @ParameterizedTest(name = "quantidade={0} -> CRITICO")
    @CsvSource({"1", "2"})
    @DisplayName("Quantidades de 1 a 2 devem resultar em nível CRITICO")
    void quantidadeBaixaDeveSerCritico(int quantidade) {
        assertEquals(EquipamentoService.NivelEstoque.CRITICO, service.calcularNivelEstoque(quantidade));
    }

    @ParameterizedTest(name = "quantidade={0} -> BAIXO")
    @CsvSource({"3", "4", "5"})
    @DisplayName("Quantidades de 3 a 5 devem resultar em nível BAIXO")
    void quantidadeIntermediariaDeveSerBaixo(int quantidade) {
        assertEquals(EquipamentoService.NivelEstoque.BAIXO, service.calcularNivelEstoque(quantidade));
    }

    @ParameterizedTest(name = "quantidade={0} -> NORMAL")
    @CsvSource({"6", "10", "100"})
    @DisplayName("Quantidades a partir de 6 devem resultar em nível NORMAL")
    void quantidadeAltaDeveSerNormal(int quantidade) {
        assertEquals(EquipamentoService.NivelEstoque.NORMAL, service.calcularNivelEstoque(quantidade));
    }

    @Test
    @DisplayName("Quantidade negativa deve lançar ValidacaoException")
    void quantidadeNegativaDeveLancarExcecao() {
        ValidacaoException excecao = assertThrows(ValidacaoException.class,
                () -> service.calcularNivelEstoque(-1));
        assertTrue(excecao.getMessage().toLowerCase().contains("negativa"));
    }

    // ---------- calcularQuantidadeAposBaixa(int, int) ----------

    @Test
    @DisplayName("Baixa parcial deve subtrair corretamente do estoque atual")
    void baixaParcialDeveSubtrairCorretamente() {
        int resultado = service.calcularQuantidadeAposBaixa(10, 4);
        assertEquals(6, resultado);
    }

    @Test
    @DisplayName("Baixa que zera o estoque deve retornar zero")
    void baixaQueEsgotaEstoqueDeveRetornarZero() {
        int resultado = service.calcularQuantidadeAposBaixa(5, 5);
        assertEquals(0, resultado);
    }

    @Test
    @DisplayName("Baixa maior que o estoque disponível deve lançar ValidacaoException")
    void baixaMaiorQueEstoqueDeveLancarExcecao() {
        assertThrows(ValidacaoException.class,
                () -> service.calcularQuantidadeAposBaixa(3, 4));
    }

    @Test
    @DisplayName("Baixa com quantidade retirada zero ou negativa deve lançar ValidacaoException")
    void baixaComQuantidadeInvalidaDeveLancarExcecao() {
        assertThrows(ValidacaoException.class,
                () -> service.calcularQuantidadeAposBaixa(10, 0));
        assertThrows(ValidacaoException.class,
                () -> service.calcularQuantidadeAposBaixa(10, -2));
    }

    // ---------- Testes complementares de regras já existentes ----------

    @Test
    @DisplayName("Cadastro de equipamento válido deve receber id gerado")
    void cadastroDeEquipamentoValidoDeveGerarId() {
        Equipamento equipamento = new Equipamento("Microscópio", "Equipamento óptico", 5, StatusEquipamento.DISPONIVEL);
        Equipamento salvo = service.cadastrar(equipamento);
        assertTrue(salvo.getId() > 0);
    }

    @Test
    @DisplayName("Cadastro de equipamento com quantidade negativa deve falhar")
    void cadastroComQuantidadeNegativaDeveFalhar() {
        Equipamento equipamento = new Equipamento("Balança", "Balança digital", -1, StatusEquipamento.DISPONIVEL);
        assertThrows(ValidacaoException.class, () -> service.cadastrar(equipamento));
    }
}
