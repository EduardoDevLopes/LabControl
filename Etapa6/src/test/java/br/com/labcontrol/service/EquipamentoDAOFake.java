package br.com.labcontrol.service;

import br.com.labcontrol.dao.EquipamentoDAO;
import br.com.labcontrol.model.Equipamento;

import java.util.*;

/**
 * Implementação em memória de EquipamentoDAO, usada apenas para testes.
 */
public class EquipamentoDAOFake implements EquipamentoDAO {

    private final Map<Integer, Equipamento> dados = new LinkedHashMap<>();
    private int proximoId = 1;

    @Override
    public Equipamento salvar(Equipamento equipamento) {
        equipamento.setId(proximoId++);
        dados.put(equipamento.getId(), equipamento);
        return equipamento;
    }

    @Override
    public void atualizar(Equipamento equipamento) {
        dados.put(equipamento.getId(), equipamento);
    }

    @Override
    public void excluir(Integer id) {
        dados.remove(id);
    }

    @Override
    public List<Equipamento> listarTodos() {
        return new ArrayList<>(dados.values());
    }

    @Override
    public Optional<Equipamento> buscarPorId(Integer id) {
        return Optional.ofNullable(dados.get(id));
    }

    @Override
    public List<Equipamento> buscarPorNome(String nomeBusca) {
        List<Equipamento> resultado = new ArrayList<>();
        for (Equipamento e : dados.values()) {
            if (e.getNome().toLowerCase().contains(nomeBusca.toLowerCase())) {
                resultado.add(e);
            }
        }
        return resultado;
    }
}
