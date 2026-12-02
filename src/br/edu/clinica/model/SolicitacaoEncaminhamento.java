package br.edu.clinica.model;

import java.util.Objects;

public record SolicitacaoEncaminhamento(Paciente paciente, String queixa,
                                        ClassificacaoRisco risco, String especialidade) {

    public SolicitacaoEncaminhamento {
        Objects.requireNonNull(paciente, "paciente é obrigatório");
        queixa = (queixa == null || queixa.isBlank()) ? "não informada" : queixa.strip();
        especialidade = (especialidade == null || especialidade.isBlank()) ? null : especialidade.strip();
    }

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