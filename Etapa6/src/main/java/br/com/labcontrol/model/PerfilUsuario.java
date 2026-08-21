package br.com.labcontrol.model;

/**
 * Perfis de acesso do sistema.
 *
 * No projeto desktop original, o perfil era tratado como String livre
 * ("Administrador", "Técnico de Laboratório", "Operador"), comparada em
 * vários pontos da interface com if/else (magic strings — code smell).
 * Um enum elimina erros de digitação, centraliza os valores válidos e
 * facilita a serialização em uma futura API REST/JSON.
 */
public enum PerfilUsuario {
    ADMINISTRADOR("Administrador"),
    TECNICO_LABORATORIO("Técnico de Laboratório"),
    OPERADOR("Operador");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * Converte a descrição textual (ex.: vinda de um JComboBox ou de um
     * formulário web) para o enum correspondente.
     */
    public static PerfilUsuario fromDescricao(String descricao) {
        for (PerfilUsuario p : values()) {
            if (p.descricao.equalsIgnoreCase(descricao)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Perfil inválido: " + descricao);
    }

    @Override
    public String toString() {
        return descricao;
    }
}
