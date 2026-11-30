package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.Optional;
import java.util.Set;

/**
 * Elo do Especialista: trata casos com indicação de uma especialidade que a unidade oferece,
 * enviando o paciente ao ambulatório correspondente. Se a especialidade não existe na unidade,
 * a solicitação segue para o próximo elo.
 *
 * <p>Padrão: Chain of Responsibility (ConcreteHandler).
 * <br>Responsável: Bruno Malta Barros
 */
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

    /** Procura a especialidade sem diferenciar maiúsculas de minúsculas e devolve o nome cadastrado. */
    private Optional<String> buscar(String especialidade) {
        return especialidadesDisponiveis.stream()
                .filter(disponivel -> disponivel.equalsIgnoreCase(especialidade))
                .findFirst();
    }
}
