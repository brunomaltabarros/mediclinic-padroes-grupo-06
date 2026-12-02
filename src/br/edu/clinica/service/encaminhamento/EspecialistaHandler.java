package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.Optional;
import java.util.Set;

public class EspecialistaHandler extends EncaminhamentoHandler {

    private final Set<String> especialidadesDisponiveis;

    public EspecialistaHandler(Set<String> especialidadesDisponiveis) {
        this.especialidadesDisponiveis = Set.copyOf(especialidadesDisponiveis);
    }

    @Override
    protected String nome() { return "Especialista"; }

    @Override
    protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
        return solicitacao.temIndicacaoDeEspecialista()
                && buscar(solicitacao.especialidade()).isPresent();
    }

    @Override
    protected String destino(SolicitacaoEncaminhamento solicitacao) {
        return "Ambulatório de " + buscar(solicitacao.especialidade()).orElseThrow();
    }

    @Override
    protected String motivo(SolicitacaoEncaminhamento solicitacao) {
        return "Caso " + solicitacao.risco() + " com indicação de "
                + buscar(solicitacao.especialidade()).orElseThrow() + ", especialidade disponível na unidade.";
    }

    private Optional<String> buscar(String especialidade) {
        return especialidadesDisponiveis.stream()
                .filter(disponivel -> disponivel.equalsIgnoreCase(especialidade))
                .findFirst();
    }
}