package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.Encaminhamento;
import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class EncaminhamentoHandler {

    private EncaminhamentoHandler proximo;

    public EncaminhamentoHandler setProximo(EncaminhamentoHandler proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public static EncaminhamentoHandler encadear(EncaminhamentoHandler primeiro, EncaminhamentoHandler... demais) {
        EncaminhamentoHandler atual = Objects.requireNonNull(primeiro, "primeiro elo é obrigatório");
        for (EncaminhamentoHandler elo : demais) {
            atual = atual.setProximo(Objects.requireNonNull(elo, "elo da cadeia não pode ser nulo"));
        }
        return primeiro;
    }

    public final Encaminhamento encaminhar(SolicitacaoEncaminhamento solicitacao) {
        Objects.requireNonNull(solicitacao, "solicitação é obrigatória");
        return processar(solicitacao, new ArrayList<>());
    }

    private Encaminhamento processar(SolicitacaoEncaminhamento solicitacao, List<String> trilha) {
        trilha.add(nome());
        if (podeTratar(solicitacao)) {
            return new Encaminhamento(solicitacao.paciente(), destino(solicitacao), motivo(solicitacao), trilha);
        }
        if (proximo != null) {
            return proximo.processar(solicitacao, trilha);
        }
        return Encaminhamento.semDestino(solicitacao.paciente(), trilha);
    }

    protected abstract String nome();

    protected abstract boolean podeTratar(SolicitacaoEncaminhamento solicitacao);

    protected abstract String destino(SolicitacaoEncaminhamento solicitacao);

    protected abstract String motivo(SolicitacaoEncaminhamento solicitacao);
}