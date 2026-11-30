package br.edu.clinica.service.encaminhamento;

import br.edu.clinica.model.ClassificacaoRisco;
import br.edu.clinica.model.Encaminhamento;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.SolicitacaoEncaminhamento;
import br.edu.clinica.service.EncaminhamentoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Set;

import static br.edu.clinica.model.ClassificacaoRisco.AZUL;
import static br.edu.clinica.model.ClassificacaoRisco.VERDE;
import static br.edu.clinica.model.ClassificacaoRisco.VERMELHO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes do padrão Chain of Responsibility (encaminhamento de pacientes).
 * Responsável: Bruno Malta Barros
 */
@DisplayName("Chain of Responsibility — cadeia de encaminhamento")
class CadeiaEncaminhamentoTest {

    private static final Paciente PACIENTE = new Paciente("Paciente Teste", "000.000.000-00");

    private final EncaminhamentoHandler cadeia = EncaminhamentoService.cadeiaPadrao();

    private static SolicitacaoEncaminhamento triada(ClassificacaoRisco risco, String especialidade) {
        return new SolicitacaoEncaminhamento(PACIENTE, "queixa de teste", risco, especialidade);
    }

    @Test
    @DisplayName("Paciente sem classificação de risco é tratado pelo 1º elo (Triagem)")
    void pacienteSemTriagemFicaNaTriagem() {
        Encaminhamento e = cadeia.encaminhar(SolicitacaoEncaminhamento.semTriagem(PACIENTE, "mal-estar"));

        assertEquals("Triagem de Enfermagem", e.destino());
        assertEquals(List.of("Triagem"), e.trilha());
    }

    @ParameterizedTest(name = "Risco {0} vai para o Pronto-Socorro")
    @EnumSource(value = ClassificacaoRisco.class, names = {"VERMELHO", "LARANJA"})
    void casosEmergenciaisVaoParaProntoSocorro(ClassificacaoRisco risco) {
        Encaminhamento e = cadeia.encaminhar(triada(risco, null));

        assertEquals("Pronto-Socorro", e.destino());
        assertEquals(List.of("Triagem", "Emergência"), e.trilha());
    }

    @Test
    @DisplayName("Emergência tem prioridade sobre a indicação de especialista")
    void emergenciaTemPrioridadeSobreEspecialista() {
        Encaminhamento e = cadeia.encaminhar(triada(VERMELHO, "Cardiologia"));

        assertEquals("Pronto-Socorro", e.destino());
        assertEquals("Emergência", e.responsavel());
    }

    @Test
    @DisplayName("Caso não emergencial com especialidade disponível vai ao ambulatório (sem diferenciar maiúsculas)")
    void casoComEspecialidadeDisponivelVaiParaEspecialista() {
        Encaminhamento e = cadeia.encaminhar(triada(VERDE, "ortopedia"));

        assertEquals("Ambulatório de Ortopedia", e.destino());
        assertEquals(List.of("Triagem", "Emergência", "Especialista"), e.trilha());
    }

    @ParameterizedTest(name = "Risco {0} sem especialidade vai para o Clínico Geral")
    @EnumSource(value = ClassificacaoRisco.class, names = {"AMARELO", "VERDE", "AZUL"})
    void casoSemEspecialidadeVaiParaClinicoGeral(ClassificacaoRisco risco) {
        Encaminhamento e = cadeia.encaminhar(triada(risco, null));

        assertEquals("Clínico Geral", e.destino());
        assertEquals(List.of("Triagem", "Emergência", "Especialista", "Clínico Geral"), e.trilha());
    }

    @Test
    @DisplayName("Especialidade indisponível: o Especialista repassa e o Clínico Geral trata")
    void especialidadeIndisponivelCaiNoClinicoGeral() {
        Encaminhamento e = cadeia.encaminhar(triada(AZUL, "Dermatologia"));

        assertEquals("Clínico Geral", e.responsavel());
        assertTrue(e.motivo().contains("Dermatologia"));
    }

    @Test
    @DisplayName("Cadeia sem elo final devolve 'sem destino' em vez de perder o paciente")
    void cadeiaIncompletaDevolveSemDestino() {
        EncaminhamentoHandler parcial = EncaminhamentoHandler.encadear(new TriagemHandler(), new EmergenciaHandler());

        Encaminhamento e = parcial.encaminhar(triada(VERDE, null));

        assertFalse(e.foiAtendido());
        assertNull(e.destino());
        assertNull(e.responsavel());
        assertEquals(List.of("Triagem", "Emergência"), e.trilha());
    }

    @Test
    @DisplayName("Novo elo pode ser inserido na cadeia sem alterar os elos existentes")
    void novoEloInseridoSemAlterarExistentes() {
        EncaminhamentoHandler odontologia = new EncaminhamentoHandler() {
            @Override protected String nome() { return "Odontologia"; }
            @Override protected boolean podeTratar(SolicitacaoEncaminhamento s) {
                return "Odontologia".equalsIgnoreCase(s.especialidade());
            }
            @Override protected String destino(SolicitacaoEncaminhamento s) { return "Consultório Odontológico"; }
            @Override protected String motivo(SolicitacaoEncaminhamento s) { return "Queixa odontológica."; }
        };
        EncaminhamentoHandler estendida = EncaminhamentoHandler.encadear(
                new TriagemHandler(), new EmergenciaHandler(), odontologia,
                new EspecialistaHandler(Set.of("Cardiologia")), new ClinicoGeralHandler());

        assertEquals("Consultório Odontológico", estendida.encaminhar(triada(VERDE, "Odontologia")).destino());
        assertEquals("Ambulatório de Cardiologia", estendida.encaminhar(triada(VERDE, "Cardiologia")).destino());
    }

    @Test
    @DisplayName("A ordem dos elos define a prioridade entre as regras")
    void ordemDosElosDefinePrioridade() {
        // Com o Especialista antes da Emergência, um caso VERMELHO com indicação de cardiologia
        // iria para o ambulatório. Por isso a ordem fica centralizada em cadeiaPadrao().
        EncaminhamentoHandler invertida = EncaminhamentoHandler.encadear(
                new TriagemHandler(), new EspecialistaHandler(Set.of("Cardiologia")),
                new EmergenciaHandler(), new ClinicoGeralHandler());

        assertEquals("Ambulatório de Cardiologia", invertida.encaminhar(triada(VERMELHO, "Cardiologia")).destino());
        assertEquals("Pronto-Socorro", cadeia.encaminhar(triada(VERMELHO, "Cardiologia")).destino());
    }

    @Test
    @DisplayName("Solicitação nula é rejeitada na entrada da cadeia")
    void solicitacaoNulaEhRejeitada() {
        assertThrows(NullPointerException.class, () -> cadeia.encaminhar(null));
    }
}
