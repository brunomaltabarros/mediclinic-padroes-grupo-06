package br.edu.clinica.service.comando;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.service.AtendimentoService;

import java.time.LocalDateTime;

public class AlterarConsultaCommand implements ComandoConsulta {

    private final AtendimentoService receiver;
    private final Consulta consulta;
    private final LocalDateTime novaDataHora;
    private LocalDateTime dataHoraAnterior;
    private String estadoAnterior;

    public AlterarConsultaCommand(AtendimentoService receiver, Consulta consulta) {
        this(receiver, consulta, null);
    }

    public AlterarConsultaCommand(AtendimentoService receiver, Consulta consulta, LocalDateTime novaDataHora) {
        this.receiver = receiver;
        this.consulta = consulta;
        this.novaDataHora = novaDataHora;
    }

    @Override
    public void executar() {
        this.dataHoraAnterior = consulta.getDataHora();
        this.estadoAnterior = consulta.getEstado();
        receiver.executarAlteracao(consulta, novaDataHora);
    }

    @Override
    public void desfazer() {
        receiver.desfazerAlteracao(consulta, dataHoraAnterior, estadoAnterior);
    }

    @Override
    public String getDescricao() {
        return "Alterar consulta: " + consulta;
    }
}