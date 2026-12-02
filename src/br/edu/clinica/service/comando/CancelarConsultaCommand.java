package br.edu.clinica.service.comando;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.service.AtendimentoService;

public class CancelarConsultaCommand implements ComandoConsulta {

    private final AtendimentoService receiver;
    private final Consulta consulta;
    private String estadoAnterior;

    public CancelarConsultaCommand(AtendimentoService receiver, Consulta consulta) {
        this.receiver = receiver;
        this.consulta = consulta;
    }

    @Override
    public void executar() {
        this.estadoAnterior = consulta.getEstado();
        receiver.executarCancelamento(consulta);
    }

    @Override
    public void desfazer() {
        receiver.desfazerCancelamento(consulta, estadoAnterior);
    }

    @Override
    public String getDescricao() {
        return "Cancelar consulta: " + consulta;
    }
}