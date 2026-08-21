package br.com.labcontrol.model;

/**
 * Status possíveis de um equipamento.
 * Substitui as Strings livres "Disponível" / "Em uso" do JComboBox original.
 */
public enum StatusEquipamento {
    DISPONIVEL("Disponível"),
    EM_USO("Em uso");

    private final String descricao;

    StatusEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static StatusEquipamento fromDescricao(String descricao) {
        for (StatusEquipamento s : values()) {
            if (s.descricao.equalsIgnoreCase(descricao)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Status inválido: " + descricao);
    }

    @Override
    public String toString() {
        return descricao;
    }
}
