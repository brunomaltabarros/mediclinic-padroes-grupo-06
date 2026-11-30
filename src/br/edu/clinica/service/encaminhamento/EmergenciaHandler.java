package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.ClassificacaoRisco;
import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.EnumSet;
import java.util.Set;

/**
 * Elo da Emergência: trata os casos classificados como VERMELHO ou LARANJA,
 * enviando o paciente ao Pronto-Socorro.
 *
 * <p>Padrão: Chain of Responsibility (ConcreteHandler).
 * <br>Responsável: Bruno Malta Barros
 */
public class EmergenciaHandler extends EncaminhamentoHandler {

    private static final Set<ClassificacaoRisco> RISCOS_EMERGENCIAIS =
            EnumSet.of(ClassificacaoRisco.VERMELHO, ClassificacaoRisco.LARANJA);

    @Override
    protected String nome() { return "Emergência"; }

    @Override
    protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
        return RISCOS_EMERGENCIAIS.contains(solicitacao.risco());
    }

    @Override
    protected String destino(SolicitacaoEncaminhamento solicitacao) { return "Pronto-Socorro"; }

    @Override
    protected String motivo(SolicitacaoEncaminhamento solicitacao) {
        return "Classificação " + solicitacao.risco() + ": atendimento "
                + solicitacao.risco().getPrazoAtendimento() + ".";
    }
}
