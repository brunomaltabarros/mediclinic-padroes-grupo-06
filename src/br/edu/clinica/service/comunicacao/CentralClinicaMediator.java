package br.edu.clinica.service.comunicacao;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * PADRÃO MEDIATOR — mediador concreto.
 * Guarda os setores registrados e decide para quem cada mensagem vai.
 * Também concentra a regra de coordenação: quando o Laboratório avisa a
 * Farmácia, a Recepção é informada automaticamente.
 *
 * <p>Padrão: Mediator (ConcreteMediator).
 * <br>Responsável: Yuri De Marco
 */
public class CentralClinicaMediator implements ClinicaMediator {
    private final Map<String, Setor> setores = new LinkedHashMap<>();

    @Override
    public void registrar(Setor setor) {
        setores.put(setor.getNome(), setor);
        setor.setMediator(this);
    }

    @Override
    public void enviar(Setor remetente, String destino, String mensagem) {
        Setor destinatario = setores.get(destino);
        if (destinatario == null) {
            System.out.printf("[Mediator] Setor '%s' não encontrado. Mensagem de %s não entregue.%n",
                    destino, remetente.getNome());
            return;
        }
        System.out.printf("[Mediator] %s -> %s%n", remetente.getNome(), destino);
        destinatario.receber(remetente.getNome(), mensagem);

        // Regra de coordenação centralizada (os setores não sabem dela).
        if (remetente instanceof Laboratorio && destinatario instanceof Farmacia) {
            Setor recepcao = setores.get("Recepcao");
            if (recepcao != null) {
                recepcao.receber("Mediator", "Exame do paciente concluído; medicação em preparo.");
            }
        }
    }

    @Override
    public void enviarParaTodos(Setor remetente, String mensagem) {
        System.out.printf("[Mediator] %s -> todos os setores%n", remetente.getNome());
        for (Setor setor : setores.values()) {
            if (setor != remetente) {
                setor.receber(remetente.getNome(), mensagem);
            }
        }
    }

    public Setor buscar(String nome) {
        return setores.get(nome);
    }

    public Collection<Setor> getSetores() {
        return Collections.unmodifiableCollection(setores.values());
    }
}
