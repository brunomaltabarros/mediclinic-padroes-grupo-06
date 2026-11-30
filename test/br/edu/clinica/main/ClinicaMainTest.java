package br.edu.clinica.main;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de integração do grupo: garante que a demonstração completa do MediClinic
 * continua executando de ponta a ponta depois das alterações de cada padrão.
 */
@DisplayName("Integração — demonstração completa do MediClinic")
class ClinicaMainTest {

    @Test
    @DisplayName("ClinicaMain executa as seções de todos os padrões sem erros")
    void demonstracaoCompletaExecutaTodasAsSecoes() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            assertDoesNotThrow(() -> ClinicaMain.main(new String[0]));
        } finally {
            System.setOut(original);
        }

        String saida = buffer.toString(StandardCharsets.UTF_8);
        String[] secoes = {
                "Command", "Chain of Responsibility", "Interpreter", "Iterator",
                "Mediator", "Memento", "Observer", "State", "Strategy",
                "Template Method", "Visitor"
        };
        for (String secao : secoes) {
            assertTrue(saida.contains("== " + secao), "Seção ausente na demonstração: " + secao);
        }
    }
}
