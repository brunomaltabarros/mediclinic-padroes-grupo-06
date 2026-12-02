package br.edu.clinica.service.comunicacao;

/**
 * PADRÃO MEDIATOR — interface do mediador.
 * Os setores não se conhecem: toda comunicação passa por aqui.
 *
 * <p>Padrão: Mediator (Mediator (interface)).
 * <br>Responsável: Yuri De Marco
 */
public interface ClinicaMediator {

    /** Cadastra um setor no mediador para que ele possa enviar e receber mensagens. */
    void registrar(Setor setor);

    /** Entrega uma mensagem de um setor para outro, identificado pelo nome. */
    void enviar(Setor remetente, String destino, String mensagem);

    /** Entrega uma mensagem para todos os setores, exceto o remetente. */
    void enviarParaTodos(Setor remetente, String mensagem);
}
