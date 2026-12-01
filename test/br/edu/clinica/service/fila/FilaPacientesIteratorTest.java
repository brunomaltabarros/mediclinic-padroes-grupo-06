package br.edu.clinica.service.fila;

import br.edu.clinica.model.Paciente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Iterator — percurso da fila de pacientes")
class FilaPacientesIteratorTest {

    @Test
    @DisplayName("Fila vazia não possui próximo paciente")
    void filaVazia() {
        Iterator<Paciente> iterator = new FilaPacientes().iterator();

        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("Percorre uma fila com um paciente")
    void percorrePacienteUnico() {
        FilaPacientes fila = new FilaPacientes();
        Paciente paciente = paciente("Clara");
        fila.adicionar(paciente);
        Iterator<Paciente> iterator = fila.iterator();

        assertTrue(iterator.hasNext());
        assertSame(paciente, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("Percorre todos os pacientes da fila")
    void percorreMultiplosPacientes() {
        FilaPacientes fila = filaComTresPacientes();
        Iterator<Paciente> iterator = fila.iterator();

        assertEquals("Ana", iterator.next().getNome());
        assertEquals("Bia", iterator.next().getNome());
        assertEquals("Caio", iterator.next().getNome());
        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("Preserva a ordem FIFO de inserção")
    void preservaOrdemFifo() {
        FilaPacientes fila = filaComTresPacientes();
        Iterator<Paciente> iterator = fila.iterator();

        assertEquals("Ana", iterator.next().getNome());
        assertEquals("Bia", iterator.next().getNome());
        assertEquals("Caio", iterator.next().getNome());
    }

    @Test
    @DisplayName("hasNext retorna falso após esgotar o iterador")
    void indicaEsgotamento() {
        FilaPacientes fila = new FilaPacientes();
        fila.adicionar(paciente("Duda"));
        Iterator<Paciente> iterator = fila.iterator();
        iterator.next();

        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("next lança NoSuchElementException após o esgotamento")
    void nextAposEsgotamentoLancaExcecao() {
        Iterator<Paciente> iterator = new FilaPacientes().iterator();

        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    @DisplayName("Cada iterador mantém uma posição independente")
    void iteradoresSaoIndependentes() {
        FilaPacientes fila = filaComTresPacientes();
        Iterator<Paciente> primeiro = fila.iterator();
        Iterator<Paciente> segundo = fila.iterator();

        assertNotSame(primeiro, segundo);
        assertEquals("Ana", primeiro.next().getNome());
        assertEquals("Ana", segundo.next().getNome());
        assertEquals("Bia", primeiro.next().getNome());
    }

    @Test
    @DisplayName("Adições posteriores não alteram a fotografia do iterador existente")
    void fotografiaPermaneceEstavelAposAdicao() {
        FilaPacientes fila = new FilaPacientes();
        fila.adicionar(paciente("Ana"));
        Iterator<Paciente> iterator = fila.iterator();
        fila.adicionar(paciente("Bia"));

        assertEquals("Ana", iterator.next().getNome());
        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("Um novo iterador inclui pacientes adicionados posteriormente")
    void novoIteradorVeAdicoesPosteriores() {
        FilaPacientes fila = new FilaPacientes();
        fila.adicionar(paciente("Ana"));
        fila.iterator();
        fila.adicionar(paciente("Bia"));
        Iterator<Paciente> novoIterator = fila.iterator();

        assertEquals("Ana", novoIterator.next().getNome());
        assertEquals("Bia", novoIterator.next().getNome());
        assertFalse(novoIterator.hasNext());
    }

    @Test
    @DisplayName("Percorrer a fila não remove os pacientes armazenados")
    void percursoNaoRemovePacientes() {
        FilaPacientes fila = new FilaPacientes();
        fila.adicionar(paciente("Ana"));
        fila.adicionar(paciente("Bia"));
        Iterator<Paciente> iterator = fila.iterator();
        iterator.next();
        iterator.next();

        Iterator<Paciente> novoIterator = fila.iterator();
        assertEquals("Ana", novoIterator.next().getNome());
        assertEquals("Bia", novoIterator.next().getNome());
    }

    @Test
    @DisplayName("Rejeita paciente nulo ao adicionar à fila")
    void rejeitaPacienteNulo() {
        FilaPacientes fila = new FilaPacientes();

        assertThrows(NullPointerException.class, () -> fila.adicionar(null));
    }

    @Test
    @DisplayName("remove não é suportado pelo iterador da fila")
    void removeNaoSuportado() {
        FilaPacientes fila = new FilaPacientes();
        fila.adicionar(paciente("Ana"));
        Iterator<Paciente> iterator = fila.iterator();

        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertEquals("Ana", fila.iterator().next().getNome());
    }

    private static FilaPacientes filaComTresPacientes() {
        FilaPacientes fila = new FilaPacientes();
        fila.adicionar(paciente("Ana"));
        fila.adicionar(paciente("Bia"));
        fila.adicionar(paciente("Caio"));
        return fila;
    }

    private static Paciente paciente(String nome) {
        return new Paciente(nome, "000");
    }
}
