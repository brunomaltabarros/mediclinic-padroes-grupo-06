package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.Encaminhamento;
import br.edu.clinica.model.SolicitacaoEncaminhamento;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Handler abstrato do padrão Chain of Responsibility.
 *
 * <p>Cada elo concreto responde apenas a uma pergunta: "esta solicitação é minha?"
 * ({@link #podeTratar}). Se for, ele informa o destino e o motivo; se não for, a própria
 * classe base repassa a solicitação ao próximo elo. Nenhum elo conhece os demais nem a
 * ordem da cadeia: quem monta a cadeia é o {@code EncaminhamentoService}.
 *
 * <p>Padrão: Chain of Responsibility (Handler).
 * <br>Responsável: Bruno Malta Barros
 */
public abstract class EncaminhamentoHandler {

    private EncaminhamentoHandler proximo;

    /**
     * Define o próximo elo e o devolve, permitindo encadear chamadas:
     * {@code triagem.setProximo(emergencia).setProximo(clinico)}.
     */
    public EncaminhamentoHandler setProximo(EncaminhamentoHandler proximo) {
        this.proximo = proximo;
        return proximo;
    }

    /** Liga os elos na ordem dos argumentos e devolve o primeiro, que é a entrada da cadeia. */
    public static EncaminhamentoHandler encadear(EncaminhamentoHandler primeiro, EncaminhamentoHandler... demais) {
        EncaminhamentoHandler atual = Objects.requireNonNull(primeiro, "primeiro elo é obrigatório");
        for (EncaminhamentoHandler elo : demais) {
            atual = atual.setProximo(Objects.requireNonNull(elo, "elo da cadeia não pode ser nulo"));
        }
        return primeiro;
    }

    /** Ponto de entrada: entrega a solicitação a este elo e devolve a decisão da cadeia. */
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

    /** Nome do elo, registrado na trilha do encaminhamento. */
    protected abstract String nome();

    /** Decide se este elo é responsável pela solicitação. */
    protected abstract boolean podeTratar(SolicitacaoEncaminhamento solicitacao);

    /** Setor de destino; só é chamado quando {@link #podeTratar} devolve {@code true}. */
    protected abstract String destino(SolicitacaoEncaminhamento solicitacao);

    /** Justificativa da decisão; só é chamado quando {@link #podeTratar} devolve {@code true}. */
    protected abstract String motivo(SolicitacaoEncaminhamento solicitacao);
}
