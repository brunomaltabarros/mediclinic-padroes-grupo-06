package br.edu.clinica.model;

import java.util.Objects;

/**
 * Pedido que percorre a cadeia de encaminhamento. Reúne o paciente e as informações
 * clínicas que cada elo consulta para decidir se trata o caso ou o repassa adiante.
 *
 * <p>Padrão: Chain of Responsibility (requisição que circula pela cadeia).
 * <br>Responsável: Bruno Malta Barros
 *
 * @param paciente      paciente a ser encaminhado (obrigatório)
 * @param queixa        queixa principal relatada
 * @param risco         classificação de risco; {@code null} enquanto o paciente não passou pela triagem
 * @param especialidade especialidade indicada; {@code null} quando não há indicação
 */
public record SolicitacaoEncaminhamento(Paciente paciente, String queixa,
                                        ClassificacaoRisco risco, String especialidade) {

    public SolicitacaoEncaminhamento {
        Objects.requireNonNull(paciente, "paciente é obrigatório");
        queixa = (queixa == null || queixa.isBlank()) ? "não informada" : queixa.strip();
        especialidade = (especialidade == null || especialidade.isBlank()) ? null : especialidade.strip();
    }

    /** Paciente que acabou de chegar à clínica e ainda não recebeu classificação de risco. */
    public static SolicitacaoEncaminhamento semTriagem(Paciente paciente, String queixa) {
        return new SolicitacaoEncaminhamento(paciente, queixa, null, null);
    }

    public boolean foiTriada() { return risco != null; }
    public boolean temIndicacaoDeEspecialista() { return especialidade != null; }

    @Override public String toString() {
        return paciente + " | queixa: " + queixa
                + " | risco: " + (foiTriada() ? risco : "sem classificação")
                + (temIndicacaoDeEspecialista() ? " | especialidade: " + especialidade : "");
    }
}
