package br.edu.clinica.service.comando;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.AtendimentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AtendimentoCommandTest {

    private ConsultaInvoker invoker;
    private AtendimentoService atendimentoService;
    private Consulta consulta;
    private LocalDateTime dataOriginal;

    @BeforeEach
    void setUp() {
        invoker = new ConsultaInvoker();
        atendimentoService = new AtendimentoService(invoker);

        Paciente paciente = new Paciente("Ana", "000.111.222-33");
        Medico medico = new Medico("Carlos", "CRM-1234", "Clínico");
        dataOriginal = LocalDateTime.of(2026, 12, 10, 14, 0);
        consulta = new Consulta(paciente, medico, dataOriginal);
    }

    @Test
    void deveEnfileirarEProcessarComandosNoInvoker() {
        LocalDateTime novaData = dataOriginal.plusDays(1);

        invoker.enfileirarComando(new CriarConsultaCommand(atendimentoService, consulta));
        invoker.enfileirarComando(new AlterarConsultaCommand(atendimentoService, consulta, novaData));
        invoker.enfileirarComando(new CancelarConsultaCommand(atendimentoService, consulta));

        assertEquals(3, invoker.getTamanhoFilaPendente());

        invoker.processarFila();

        assertEquals(0, invoker.getTamanhoFilaPendente());
        assertEquals(3, invoker.getTotalExecutados());
        assertEquals("CANCELADA", consulta.getEstado());
        assertEquals(novaData, consulta.getDataHora());
    }

    @Test
    void deveExecutarEDesfazerOperacoesViaAtendimentoService() {
        LocalDateTime novaData = dataOriginal.plusDays(2);

        atendimentoService.criarConsulta(consulta);
        assertEquals("AGENDADA", consulta.getEstado());
        assertEquals(1, atendimentoService.listarConsultasAtivas().size());

        atendimentoService.alterarConsulta(consulta, novaData);
        assertEquals("REAGENDADA", consulta.getEstado());
        assertEquals(novaData, consulta.getDataHora());

        atendimentoService.cancelarConsulta(consulta);
        assertEquals("CANCELADA", consulta.getEstado());
        assertTrue(atendimentoService.listarConsultasAtivas().isEmpty());

        // Desfaz o cancelamento -> volta para REAGENDADA e retorna às consultas ativas
        assertTrue(atendimentoService.desfazerUltimaOperacao());
        assertEquals("REAGENDADA", consulta.getEstado());
        assertEquals(1, atendimentoService.listarConsultasAtivas().size());

        // Desfaz a alteração -> volta para AGENDADA e restaura a data/hora original
        assertTrue(atendimentoService.desfazerUltimaOperacao());
        assertEquals("AGENDADA", consulta.getEstado());
        assertEquals(dataOriginal, consulta.getDataHora());
    }

    @Test
    void deveRetornarFalsoAoDesfazerComHistoricoVazio() {
        assertFalse(atendimentoService.desfazerUltimaOperacao());
    }
}