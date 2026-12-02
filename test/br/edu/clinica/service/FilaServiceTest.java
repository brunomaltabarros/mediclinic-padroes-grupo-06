package br.edu.clinica.service;

import br.edu.clinica.model.Paciente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Iterator — integração do FilaService")
class FilaServiceTest {

    @Test
    @DisplayName("FilaService delega a inclusão e preserva a saída original")
    void delegaInclusaoEPreservaSaida() {
        FilaService service = new FilaService();
        service.adicionar(new Paciente("Clara", "222"));
        service.adicionar(new Paciente("Diego", "333"));
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            service.listar();
        } finally {
            System.setOut(original);
        }

        String quebraDeLinha = System.lineSeparator();
        assertEquals("[Service] Na fila: Clara (222)" + quebraDeLinha
                + "[Service] Na fila: Diego (333)" + quebraDeLinha,
                buffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("FilaService delega a rejeição de paciente nulo ao agregado")
    void rejeitaPacienteNulo() {
        FilaService service = new FilaService();

        assertThrows(NullPointerException.class, () -> service.adicionar(null));
    }
}
