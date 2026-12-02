package br.edu.clinica.service;

import br.edu.clinica.service.comunicacao.CentralClinicaMediator;
import br.edu.clinica.service.comunicacao.ClinicaMediator;
import br.edu.clinica.service.comunicacao.Farmacia;
import br.edu.clinica.service.comunicacao.Laboratorio;
import br.edu.clinica.service.comunicacao.Recepcao;
import br.edu.clinica.service.comunicacao.Setor;

/**
 * Client do padrão Mediator: registra os setores no mediador e envia as mensagens por ele.
 *
 * <p>Antes, {@code enviar(de, para, msg)} apenas imprimia o texto, sem setores reais. Agora
 * cada setor conversa somente com o {@link ClinicaMediator}, que faz a entrega e concentra
 * as regras de coordenação entre setores. A assinatura original foi mantida.
 *
 * <p>Padrão: Mediator (Client).
 * <br>Responsável: Yuri De Marco
 */
public class ComunicacaoService {
    private final CentralClinicaMediator mediator;

    public ComunicacaoService() {
        this(new CentralClinicaMediator());
        mediator.registrar(new Recepcao());
        mediator.registrar(new Laboratorio());
        mediator.registrar(new Farmacia());
    }

    /** Permite usar um mediador montado por fora (útil nos testes). */
    public ComunicacaoService(CentralClinicaMediator mediator) {
        this.mediator = mediator;
    }

    public void enviar(String de, String para, String msg){
        Setor remetente = mediator.buscar(de);
        if (remetente == null) {
            System.out.printf("[Service] Setor remetente '%s' não registrado.%n", de);
            return;
        }
        remetente.enviar(para, msg);
    }

    public void avisarTodos(String de, String msg){
        Setor remetente = mediator.buscar(de);
        if (remetente == null) {
            System.out.printf("[Service] Setor remetente '%s' não registrado.%n", de);
            return;
        }
        remetente.enviarParaTodos(msg);
    }

    public CentralClinicaMediator getMediator() {
        return mediator;
    }
}
