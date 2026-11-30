package br.edu.clinica.model;

/**
 * Classificação de risco atribuída na triagem, inspirada no Protocolo de Manchester.
 * Cada cor define o tempo máximo de espera recomendado até o primeiro atendimento.
 *
 * <p>Padrão: Chain of Responsibility (informação consultada pelos elos da cadeia).
 * <br>Responsável: Bruno Malta Barros
 */
public enum ClassificacaoRisco {
    VERMELHO("Emergência", 0),
    LARANJA("Muito urgente", 10),
    AMARELO("Urgente", 60),
    VERDE("Pouco urgente", 120),
    AZUL("Não urgente", 240);

    private final String descricao;
    private final int tempoMaximoEsperaMinutos;

    ClassificacaoRisco(String descricao, int tempoMaximoEsperaMinutos) {
        this.descricao = descricao;
        this.tempoMaximoEsperaMinutos = tempoMaximoEsperaMinutos;
    }

    public String getDescricao() { return descricao; }
    public int getTempoMaximoEsperaMinutos() { return tempoMaximoEsperaMinutos; }

    /** Texto do prazo de atendimento, por exemplo "imediato" ou "em até 60 min". */
    public String getPrazoAtendimento() {
        return tempoMaximoEsperaMinutos == 0 ? "imediato" : "em até " + tempoMaximoEsperaMinutos + " min";
    }

    @Override public String toString() { return name() + " (" + descricao + ")"; }
}
