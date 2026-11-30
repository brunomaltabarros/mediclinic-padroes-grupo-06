package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.SolicitacaoEncaminhamento;

/**
 * Elo da Triagem de Enfermagem: trata pacientes que ainda não têm classificação de risco,
 * porque nenhum outro setor consegue decidir o destino sem essa informação.
 *
 * <p>Padrão: Chain of Responsibility (ConcreteHandler).
 * <br>Responsável: Bruno Malta Barros
 */
public class TriagemHandler extends EncaminhamentoHandler {

    @Override
    protected String nome() { return "Triagem"; }

    @Override
    protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
        return !solicitacao.foiTriada();
    }

    @Override
    protected String destino(SolicitacaoEncaminhamento solicitacao) { return "Triagem de Enfermagem"; }

    @Override
    protected String motivo(SolicitacaoEncaminhamento solicitacao) {
        return "Paciente sem classificação de risco; precisa ser triado antes de qualquer atendimento.";
    }
}
