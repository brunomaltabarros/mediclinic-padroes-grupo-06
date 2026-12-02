package br.edu.clinica.service.comunicacao;

/** Setor concreto: Farmácia. *
 * <p>Padrão: Mediator (ConcreteColleague).
 * <br>Responsável: Yuri De Marco
 */
public class Farmacia extends Setor {

    public Farmacia() {
        super("Farmacia");
    }

    @Override
    protected void reagir(String remetente, String mensagem) {
        System.out.println("  -> Farmácia separa a medicação.");
    }
}
