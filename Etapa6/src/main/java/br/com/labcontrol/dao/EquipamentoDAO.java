package br.com.labcontrol.dao;

import br.com.labcontrol.model.Equipamento;
import java.util.List;

/**
 * Contrato de persistência específico de Equipamento.
 */
public interface EquipamentoDAO extends CrudDAO<Equipamento, Integer> {

    List<Equipamento> buscarPorNome(String nomeBusca);
}
