package br.edu.clinica.service.fila;

import br.edu.clinica.model.Paciente;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate que encapsula os pacientes aguardando e os percorre em ordem FIFO.
 * Cada iterador recebe uma fotografia estrutural da fila no momento da criação.
 * Responsável pela implementação: Luís Guilherme Aragão de Albuquerque.
 */
public class FilaPacientes implements Iterable<Paciente> {
    private final List<Paciente> pacientes = new ArrayList<>();

    /** Adiciona um paciente ao final da fila; pacientes nulos são rejeitados. */
    public void adicionar(Paciente paciente) {
        pacientes.add(Objects.requireNonNull(paciente, "paciente não pode ser nulo"));
    }

    /** Cria um iterador independente sobre a fotografia atual da fila. */
    @Override
    public Iterator<Paciente> iterator() {
        return new FilaPacientesIterator(pacientes);
    }
}
