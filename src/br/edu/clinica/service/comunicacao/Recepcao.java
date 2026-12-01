package br.edu.clinica.service.comunicacao;

/** Setor concreto: Recepção. *
 * <p>Padrão: Mediator (ConcreteColleague).
 * <br>Responsável: Yuri De Marco
 */
public class Recepcao extends Setor {

    public Recepcao() {
        super("Recepcao");
    }

    @Override
    protected void reagir(String remetente, String mensagem) {
        System.out.println("  -> Recepção atualiza o painel de chamada do paciente.");
    }
}
