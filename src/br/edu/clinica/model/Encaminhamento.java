package br.edu.clinica.model;

import java.util.List;
import java.util.Objects;

/**
 * Resultado produzido pela cadeia de encaminhamento.
 *
 * <p>Padrão: Chain of Responsibility (resposta devolvida pelo elo que tratou a solicitação).
 * <br>Responsável: Bruno Malta Barros
 *
 * @param paciente paciente encaminhado
 * @param destino  setor que receberá o paciente; {@code null} se nenhum elo tratou a solicitação
 * @param motivo   justificativa da decisão
 * @param trilha   nomes dos elos visitados, na ordem em que a solicitação passou por eles
 */
public record Encaminhamento(Paciente paciente, String destino, String motivo, List<String> trilha) {

    public Encaminhamento {
        Objects.requireNonNull(paciente, "paciente é obrigatório");
        Objects.requireNonNull(motivo, "motivo é obrigatório");
        trilha = List.copyOf(trilha);
    }

    /** Resultado usado quando a solicitação chega ao fim da cadeia sem que nenhum elo a trate. */
    public static Encaminhamento semDestino(Paciente paciente, List<String> trilha) {
        return new Encaminhamento(paciente, null,
                "Nenhum elo da cadeia tratou a solicitação; requer avaliação manual da coordenação.", trilha);
    }

    public boolean foiAtendido() { return destino != null; }

    /** Nome do elo que tratou a solicitação, ou {@code null} se ela não foi tratada. */
    public String responsavel() { return foiAtendido() ? trilha.getLast() : null; }
}
