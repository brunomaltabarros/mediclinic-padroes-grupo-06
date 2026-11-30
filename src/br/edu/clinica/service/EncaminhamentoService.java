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

/**
 * Encaminha pacientes para o setor adequado da clínica.
 *
 * <p>Padrão aplicado: CHAIN OF RESPONSIBILITY. O serviço apenas monta a cadeia e entrega a
 * solicitação ao primeiro elo; a decisão sobre quem atende fica distribuída entre os handlers
 * do pacote {@code br.edu.clinica.service.encaminhamento}.
 *
 * <p>Responsável: Bruno Malta Barros
 */
public class EncaminhamentoService {

    /** Especialidades com ambulatório próprio na unidade. */
    public static final Set<String> ESPECIALIDADES_DISPONIVEIS = Set.of("Cardiologia", "Ortopedia", "Pediatria");

    private final EncaminhamentoHandler cadeia;

    public EncaminhamentoService() {
        this(cadeiaPadrao());
    }

    /** Permite usar outra cadeia, por exemplo em testes ou em uma unidade com outros setores. */
    public EncaminhamentoService(EncaminhamentoHandler cadeia) {
        this.cadeia = Objects.requireNonNull(cadeia, "cadeia é obrigatória");
    }

    /**
     * Cadeia padrão da clínica: Triagem -> Emergência -> Especialista -> Clínico Geral.
     * A ordem define a prioridade entre as regras (ex.: emergência antes de especialista).
     */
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

    /** Mantém a assinatura original: paciente que acabou de chegar, ainda sem triagem. */
    public Encaminhamento encaminhar(Paciente paciente) {
        return encaminhar(SolicitacaoEncaminhamento.semTriagem(paciente, null));
    }
}
