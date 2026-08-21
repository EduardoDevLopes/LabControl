package br.com.labcontrol.model;

/**
 * Entidade que representa um equipamento de laboratório.
 * Responsabilidade única (SRP): apenas dados, sem regra de negócio.
 */
public class Equipamento {

    private int id;
    private String nome;
    private String descricao;
    private int quantidade;
    private StatusEquipamento status;

    public Equipamento() {
    }

    public Equipamento(int id, String nome, String descricao, int quantidade, StatusEquipamento status) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.status = status;
    }

    public Equipamento(String nome, String descricao, int quantidade, StatusEquipamento status) {
        this(0, nome, descricao, quantidade, status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    public void setStatus(StatusEquipamento status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Equipamento{id=" + id + ", nome='" + nome + "', quantidade=" + quantidade + ", status=" + status + "}";
    }
}
