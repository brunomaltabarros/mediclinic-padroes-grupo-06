package br.edu.clinica.service;

import br.edu.clinica.model.ClassificacaoRisco;
import br.edu.clinica.model.Encaminhamento;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.service.encaminhamento.ClinicoGeralHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integração do EncaminhamentoService com a cadeia (Chain of Responsibility).
 * Responsável: Bruno Malta Barros
 */
@DisplayName("Chain of Responsibility — EncaminhamentoService")
class EncaminhamentoServiceTest {

    private static final Paciente PACIENTE = new Paciente("Paciente Teste", "000.000.000-00");

    @Test
    @DisplayName("A assinatura original encaminhar(Paciente) continua funcionando e envia à Triagem")
    void assinaturaOriginalContinuaFuncionando() {
        Encaminhamento e = new EncaminhamentoService().encaminhar(new Paciente("Bruno", "111.222.333-44"));

        assertEquals("Triagem de Enfermagem", e.destino());
    }

    @Test
    @DisplayName("O serviço delega toda a decisão para a cadeia que recebe")
    void servicoDelegaParaCadeiaInjetada() {
        // Cadeia de um único elo: o Clínico Geral não assume emergências e não há próximo elo.
        var service = new EncaminhamentoService(new ClinicoGeralHandler());

        Encaminhamento e = service.encaminhar(
                new SolicitacaoEncaminhamento(PACIENTE, "dor intensa", ClassificacaoRisco.VERMELHO, null));

        assertFalse(e.foiAtendido());
        assertEquals(List.of("Clínico Geral"), e.trilha());
    }

    @Test
    @DisplayName("O serviço exibe o percurso e o destino no console")
    void servicoExibePercursoNoConsole() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            new EncaminhamentoService().encaminhar(
                    new SolicitacaoEncaminhamento(PACIENTE, "febre", ClassificacaoRisco.VERDE, "Pediatria"));
        } finally {
            System.setOut(original);
        }

        String saida = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(saida.contains("Percurso: Triagem -> Emergência -> Especialista"), saida);
        assertTrue(saida.contains("Destino: Ambulatório de Pediatria"), saida);
    }
}
