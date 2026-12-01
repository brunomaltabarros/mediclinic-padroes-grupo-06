package br.edu.clinica.service.comando;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ConsultaInvoker {

    private final Queue<ComandoConsulta> filaComandos = new LinkedList<>();
    private final Deque<ComandoConsulta> historicoExecutados = new ArrayDeque<>();

    public void enfileirarComando(ComandoConsulta comando) {
        filaComandos.offer(comando);
    }

    public void processarFila() {
        while (!filaComandos.isEmpty()) {
            ComandoConsulta comando = filaComandos.poll();
            comando.executar();
            historicoExecutados.push(comando);
        }
    }

    public boolean desfazerUltimoComando() {
        if (historicoExecutados.isEmpty()) {
            return false;
        }
        ComandoConsulta ultimo = historicoExecutados.pop();
        ultimo.desfazer();
        return true;
    }

    public List<String> listarHistorico() {
        List<String> registros = new ArrayList<>();
        for (ComandoConsulta cmd : historicoExecutados) {
            registros.add(cmd.getDescricao());
        }
        return registros;
    }

    public int getTamanhoFilaPendente() {
        return filaComandos.size();
    }

    public int getTotalExecutados() {
        return historicoExecutados.size();
    }
}