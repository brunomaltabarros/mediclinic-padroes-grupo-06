package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.SolicitacaoEncaminhamento;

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