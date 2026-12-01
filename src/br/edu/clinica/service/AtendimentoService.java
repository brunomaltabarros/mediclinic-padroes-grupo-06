package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.service.comando.AlterarConsultaCommand;
import br.edu.clinica.service.comando.CancelarConsultaCommand;
import br.edu.clinica.service.comando.ComandoConsulta;
import br.edu.clinica.service.comando.ConsultaInvoker;
import br.edu.clinica.service.comando.CriarConsultaCommand;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AtendimentoService {

    private final ConsultaInvoker invoker;
    private final List<Consulta> consultasAtivas = new ArrayList<>();

    public AtendimentoService() {
        this.invoker = new ConsultaInvoker();
    }

    public AtendimentoService(ConsultaInvoker invoker) {
        this.invoker = invoker;
    }

    
    // MÉTODOS PÚBLICOS
    

    public void criarConsulta(Consulta consulta) {
        ComandoConsulta comando = new CriarConsultaCommand(this, consulta);
        invoker.enfileirarComando(comando);
        invoker.processarFila();
    }

    public void alterarConsulta(Consulta consulta) {
        ComandoConsulta comando = new AlterarConsultaCommand(this, consulta);
        invoker.enfileirarComando(comando);
        invoker.processarFila();
    }

    public void alterarConsulta(Consulta consulta, LocalDateTime novaDataHora) {
        ComandoConsulta comando = new AlterarConsultaCommand(this, consulta, novaDataHora);
        invoker.enfileirarComando(comando);
        invoker.processarFila();
    }

    public void cancelarConsulta(Consulta consulta) {
        ComandoConsulta comando = new CancelarConsultaCommand(this, consulta);
        invoker.enfileirarComando(comando);
        invoker.processarFila();
    }

    public boolean desfazerUltimaOperacao() {
        return invoker.desfazerUltimoComando();
    }

    public List<String> consultarHistoricoComandos() {
        return invoker.listarHistorico();
    }

    public List<Consulta> listarConsultasAtivas() {
        return Collections.unmodifiableList(consultasAtivas);
    }

    
    // MÉTODOS DO RECEIVER 
    

    public void executarCriacao(Consulta consulta) {
        consulta.setEstado("AGENDADA");
        if (!consultasAtivas.contains(consulta)) {
            consultasAtivas.add(consulta);
        }
        System.out.println("[Service] Criando consulta: " + consulta);
    }

    public void desfazerCriacao(Consulta consulta, String estadoAnterior) {
        consultasAtivas.remove(consulta);
        if (estadoAnterior != null) {
            consulta.setEstado(estadoAnterior);
        }
        System.out.println("[Service] Desfazendo criação da consulta: " + consulta);
    }

    public void executarAlteracao(Consulta consulta, LocalDateTime novaDataHora) {
        if (novaDataHora != null) {
            consulta.setDataHora(novaDataHora);
        }
        consulta.setEstado("REAGENDADA");
        if (!consultasAtivas.contains(consulta)) {
            consultasAtivas.add(consulta);
        }
        System.out.println("[Service] Alterando consulta: " + consulta);
    }

    public void desfazerAlteracao(Consulta consulta, LocalDateTime dataHoraAnterior, String estadoAnterior) {
        if (dataHoraAnterior != null) {
            consulta.setDataHora(dataHoraAnterior);
        }
        if (estadoAnterior != null) {
            consulta.setEstado(estadoAnterior);
        }
        System.out.println("[Service] Desfazendo alteração da consulta: " + consulta);
    }

    public void executarCancelamento(Consulta consulta) {
        consulta.setEstado("CANCELADA");
        consultasAtivas.remove(consulta);
        System.out.println("[Service] Cancelando consulta: " + consulta);
    }

    public void desfazerCancelamento(Consulta consulta, String estadoAnterior) {
        consulta.setEstado(estadoAnterior != null ? estadoAnterior : "AGENDADA");
        if (!consultasAtivas.contains(consulta)) {
            consultasAtivas.add(consulta);
        }
        System.out.println("[Service] Desfazendo cancelamento da consulta: " + consulta);
    }
}