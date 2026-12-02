package br.edu.clinica.service.fila;

import br.edu.clinica.model.Paciente;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * ConcreteIterator que percorre uma fotografia imutável da fila em ordem de chegada.
 * A fotografia é criada uma única vez neste construtor; adições posteriores à fila
 * não afetam este percurso e a navegação não remove pacientes.
 * Responsável pela implementação: Luís Guilherme Aragão de Albuquerque.
 */
public class FilaPacientesIterator implements Iterator<Paciente> {
    private final List<Paciente> fotografia;
    private int posicao;

    FilaPacientesIterator(List<Paciente> pacientes) {
        this.fotografia = List.copyOf(pacientes);
    }

    @Override
    public boolean hasNext() {
        return posicao < fotografia.size();
    }

    @Override
    public Paciente next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais pacientes na fila");
        }
        return fotografia.get(posicao++);
    }

    /** A remoção não faz parte da navegação desta fila. */
    @Override
    public void remove() {
        throw new UnsupportedOperationException("O iterador não remove pacientes da fila");
    }
}
