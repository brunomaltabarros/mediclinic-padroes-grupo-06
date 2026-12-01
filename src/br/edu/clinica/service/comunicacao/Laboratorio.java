package br.edu.clinica.service.comunicacao;

/** Setor concreto: Laboratório. *
 * <p>Padrão: Mediator (ConcreteColleague).
 * <br>Responsável: Yuri De Marco
 */
public class Laboratorio extends Setor {

    public Laboratorio() {
        super("Laboratorio");
    }

    @Override
    protected void reagir(String remetente, String mensagem) {
        System.out.println("  -> Laboratório agenda a coleta.");
    }
}
