package br.edu.clinica.model;

import java.util.List;
import java.util.Objects;

public record Encaminhamento(Paciente paciente, String destino, String motivo, List<String> trilha) {

    public Encaminhamento {
        Objects.requireNonNull(paciente, "paciente é obrigatório");
        Objects.requireNonNull(motivo, "motivo é obrigatório");
        trilha = List.copyOf(trilha);
    }

    public static Encaminhamento semDestino(Paciente paciente, List<String> trilha) {
        return new Encaminhamento(paciente, null,
                "Nenhum elo da cadeia tratou a solicitação; requer avaliação manual da coordenação.", trilha);
    }

    public boolean foiAtendido() { return destino != null; }

    public String responsavel() { return foiAtendido() ? trilha.getLast() : null; }
}