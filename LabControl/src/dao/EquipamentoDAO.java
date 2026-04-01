package dao;

import java.sql.*;
import java.util.ArrayList;
import model.Equipamento;
import util.Conexao;

public class EquipamentoDAO {

    public void inserir(Equipamento equipamento) {
        String sql = "INSERT INTO equipamentos (nome, descricao, quantidade, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, equipamento.getNome());
            stmt.setString(2, equipamento.getDescricao());
            stmt.setInt(3, equipamento.getQuantidade());
            stmt.setString(4, equipamento.getStatus());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Equipamento> listar() {
        ArrayList<Equipamento> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipamentos";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Equipamento e = new Equipamento(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("descricao"),
                    rs.getInt("quantidade"),
                    rs.getString("status")
                );
                lista.add(e);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void atualizar(Equipamento equipamento) {
        String sql = "UPDATE equipamentos SET nome=?, descricao=?, quantidade=?, status=? WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, equipamento.getNome());
            stmt.setString(2, equipamento.getDescricao());
            stmt.setInt(3, equipamento.getQuantidade());
            stmt.setString(4, equipamento.getStatus());
            stmt.setInt(5, equipamento.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM equipamentos WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Equipamento> buscarPorNome(String nomeBusca) {
        ArrayList<Equipamento> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipamentos WHERE nome LIKE ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nomeBusca + "%");

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Equipamento e = new Equipamento(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("descricao"),
                    rs.getInt("quantidade"),
                    rs.getString("status")
                );
                lista.add(e);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
}