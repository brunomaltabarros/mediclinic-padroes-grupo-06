package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.ClassificacaoRisco;
import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.EnumSet;
import java.util.Set;

public class ClinicoGeralHandler extends EncaminhamentoHandler {

    private static final Set<ClassificacaoRisco> RISCOS_AMBULATORIAIS =
            EnumSet.of(ClassificacaoRisco.AMARELO, ClassificacaoRisco.VERDE, ClassificacaoRisco.AZUL);

    @Override
    protected String nome() { return "Clínico Geral"; }

    @Override
    protected boolean podeTratar(SolicitacaoEncaminhamento solicitacao) {
        return RISCOS_AMBULATORIAIS.contains(solicitacao.risco());
    }

    @Override
    protected String destino(SolicitacaoEncaminhamento solicitacao) { return "Clínico Geral"; }

    @Override
    protected String motivo(SolicitacaoEncaminhamento solicitacao) {
        if (solicitacao.temIndicacaoDeEspecialista()) {
            return "Especialidade " + solicitacao.especialidade() + " indisponível na unidade; "
                    + "o clínico geral avalia e, se necessário, solicita encaminhamento externo.";
        }
        return "Caso " + solicitacao.risco() + " sem indicação de especialista; atendimento "
                + solicitacao.risco().getPrazoAtendimento() + ".";
    }
}