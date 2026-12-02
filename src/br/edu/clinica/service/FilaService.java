package br.edu.clinica.service;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.fila.FilaPacientes;

import java.util.Iterator;

/**
 * Serviço cliente do iterador que apresenta os pacientes aguardando.
 * Responsável pela implementação: Luís Guilherme Aragão de Albuquerque.
 */
public class FilaService {
    private final FilaPacientes fila = new FilaPacientes();

    public void adicionar(Paciente p){ fila.adicionar(p); }

    public void listar(){
        Iterator<Paciente> it = fila.iterator();
        while (it.hasNext()) {
            System.out.println("[Service] Na fila: " + it.next());
        }
    }
}
