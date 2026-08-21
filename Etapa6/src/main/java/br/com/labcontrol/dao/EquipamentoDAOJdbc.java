package br.com.labcontrol.dao;

import br.com.labcontrol.model.Equipamento;
import br.com.labcontrol.model.StatusEquipamento;
import br.com.labcontrol.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de EquipamentoDAO (MySQL).
 * Mesma responsabilidade única aplicada em UsuarioDAOJdbc: apenas acesso
 * a dados, nenhuma validação de negócio.
 */
public class EquipamentoDAOJdbc implements EquipamentoDAO {

    private final ConnectionFactory connectionFactory;

    public EquipamentoDAOJdbc(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Equipamento salvar(Equipamento equipamento) {
        String sql = "INSERT INTO equipamentos (nome, descricao, quantidade, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, equipamento);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    equipamento.setId(keys.getInt(1));
                }
            }
            return equipamento;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar equipamento: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Equipamento equipamento) {
        String sql = "UPDATE equipamentos SET nome=?, descricao=?, quantidade=?, status=? WHERE id=?";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            preencherParametros(stmt, equipamento);
            stmt.setInt(5, equipamento.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar equipamento: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Integer id) {
        String sql = "DELETE FROM equipamentos WHERE id=?";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir equipamento: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Equipamento> listarTodos() {
        List<Equipamento> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipamentos";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar equipamentos: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public Optional<Equipamento> buscarPorId(Integer id) {
        String sql = "SELECT * FROM equipamentos WHERE id=?";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar equipamento: " + e.getMessage(), e);
        }

        return Optional.empty();
    }

    @Override
    public List<Equipamento> buscarPorNome(String nomeBusca) {
        List<Equipamento> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipamentos WHERE nome LIKE ?";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nomeBusca + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar equipamento por nome: " + e.getMessage(), e);
        }

        return lista;
    }

    private void preencherParametros(PreparedStatement stmt, Equipamento equipamento) throws SQLException {
        stmt.setString(1, equipamento.getNome());
        stmt.setString(2, equipamento.getDescricao());
        stmt.setInt(3, equipamento.getQuantidade());
        stmt.setString(4, equipamento.getStatus().getDescricao());
    }

    private Equipamento mapear(ResultSet rs) throws SQLException {
        return new Equipamento(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getInt("quantidade"),
            StatusEquipamento.fromDescricao(rs.getString("status"))
        );
    }
}
