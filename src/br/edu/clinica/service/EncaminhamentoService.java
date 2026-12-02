package br.edu.clinica.service;

import br.edu.clinica.model.Encaminhamento;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.service.encaminhamento.ClinicoGeralHandler;
import br.edu.clinica.service.encaminhamento.EmergenciaHandler;
import br.edu.clinica.service.encaminhamento.EncaminhamentoHandler;
import br.edu.clinica.service.encaminhamento.EspecialistaHandler;
import br.edu.clinica.service.encaminhamento.TriagemHandler;

import java.util.Objects;
import java.util.Set;

public class EncaminhamentoService {

    public static final Set<String> ESPECIALIDADES_DISPONIVEIS = Set.of("Cardiologia", "Ortopedia", "Pediatria");

    private final EncaminhamentoHandler cadeia;

    public EncaminhamentoService() {
        this(cadeiaPadrao());
    }

    public EncaminhamentoService(EncaminhamentoHandler cadeia) {
        this.cadeia = Objects.requireNonNull(cadeia, "cadeia é obrigatória");
    }

    public static EncaminhamentoHandler cadeiaPadrao() {
        return EncaminhamentoHandler.encadear(
                new TriagemHandler(),
                new EmergenciaHandler(),
                new EspecialistaHandler(ESPECIALIDADES_DISPONIVEIS),
                new ClinicoGeralHandler());
    }

    public Encaminhamento encaminhar(SolicitacaoEncaminhamento solicitacao) {
        System.out.println("[Service] Encaminhando paciente: " + solicitacao);
        Encaminhamento resultado = cadeia.encaminhar(solicitacao);
        System.out.println("[Chain]   Percurso: " + String.join(" -> ", resultado.trilha()));
        System.out.println("[Chain]   " + (resultado.foiAtendido() ? "Destino: " + resultado.destino() : "SEM DESTINO")
                + " | " + resultado.motivo());
        return resultado;
    }

    public Encaminhamento encaminhar(Paciente paciente) {
        return encaminhar(SolicitacaoEncaminhamento.semTriagem(paciente, null));
    }
}