package br.edu.clinica.service.comando;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.service.AtendimentoService;

public class CriarConsultaCommand implements ComandoConsulta {

    private final AtendimentoService receiver;
    private final Consulta consulta;
    private String estadoAnterior;

    public CriarConsultaCommand(AtendimentoService receiver, Consulta consulta) {
        this.receiver = receiver;
        this.consulta = consulta;
    }

    @Override
    public void executar() {
        this.estadoAnterior = consulta.getEstado();
        receiver.executarCriacao(consulta);
    }

    @Override
    public void desfazer() {
        receiver.desfazerCriacao(consulta, estadoAnterior);
    }

    @Override
    public String getDescricao() {
        return "Criar consulta: " + consulta;
    }
}