package br.edu.clinica.service.comunicacao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PADRÃO MEDIATOR — colega (Colleague).
 * Cada setor conhece apenas o mediador, nunca os outros setores.
 *
 * <p>Padrão: Mediator (Colleague (abstrato)).
 * <br>Responsável: Yuri De Marco
 */
public abstract class Setor {
    private final String nome;
    private final List<String> mensagensRecebidas = new ArrayList<>();
    protected ClinicaMediator mediator;

    protected Setor(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    /** Chamado pelo mediador no momento do registro. */
    void setMediator(ClinicaMediator mediator) {
        this.mediator = mediator;
    }

    /** O setor pede ao mediador que entregue a mensagem; não sabe quem é o destinatário. */
    public void enviar(String destino, String mensagem) {
        if (mediator == null) {
            throw new IllegalStateException("Setor " + nome + " não está registrado em um mediador.");
        }
        mediator.enviar(this, destino, mensagem);
    }

    public void enviarParaTodos(String mensagem) {
        if (mediator == null) {
            throw new IllegalStateException("Setor " + nome + " não está registrado em um mediador.");
        }
        mediator.enviarParaTodos(this, mensagem);
    }

    /** Chamado pelo mediador quando chega uma mensagem para este setor. */
    public void receber(String remetente, String mensagem) {
        mensagensRecebidas.add(remetente + ": " + mensagem);
        System.out.printf("[%s] recebeu de %s: %s%n", nome, remetente, mensagem);
        reagir(remetente, mensagem);
    }

    /** Cada setor concreto decide o que fazer ao receber uma mensagem. */
    protected abstract void reagir(String remetente, String mensagem);

    public List<String> getMensagensRecebidas() {
        return Collections.unmodifiableList(mensagensRecebidas);
    }
}
