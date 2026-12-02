package br.edu.clinica.service.comunicacao;

import br.edu.clinica.service.ComunicacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes do padrão Mediator na comunicação entre setores.
 * Responsável: Yuri De Marco
 */
@DisplayName("Mediator — comunicação entre setores")
class MediatorComunicacaoTest {

    private CentralClinicaMediator mediator;
    private Recepcao recepcao;
    private Laboratorio laboratorio;
    private Farmacia farmacia;

    @BeforeEach
    void montarClinica() {
        mediator = new CentralClinicaMediator();
        recepcao = new Recepcao();
        laboratorio = new Laboratorio();
        farmacia = new Farmacia();
        mediator.registrar(recepcao);
        mediator.registrar(laboratorio);
        mediator.registrar(farmacia);
    }

    @Test
    @DisplayName("A mensagem chega somente ao setor de destino")
    void mensagemChegaSomenteAoDestino() {
        recepcao.enviar("Laboratorio", "Paciente aguardando coleta.");

        assertEquals(1, laboratorio.getMensagensRecebidas().size());
        assertEquals("Recepcao: Paciente aguardando coleta.", laboratorio.getMensagensRecebidas().get(0));
        assertTrue(farmacia.getMensagensRecebidas().isEmpty());
        assertTrue(recepcao.getMensagensRecebidas().isEmpty());
    }

    @Test
    @DisplayName("Laboratório → Farmácia: o mediador também avisa a Recepção (regra centralizada)")
    void regraDeCoordenacaoAvisaRecepcao() {
        laboratorio.enviar("Farmacia", "Exame liberado.");

        assertEquals(1, farmacia.getMensagensRecebidas().size());
        assertEquals(1, recepcao.getMensagensRecebidas().size());
        assertTrue(recepcao.getMensagensRecebidas().get(0).startsWith("Mediator:"));
    }

    @Test
    @DisplayName("Aviso geral chega a todos os setores, menos ao remetente")
    void avisoGeralNaoVoltaParaRemetente() {
        recepcao.enviarParaTodos("Clínica fecha às 18h.");

        assertEquals(1, laboratorio.getMensagensRecebidas().size());
        assertEquals(1, farmacia.getMensagensRecebidas().size());
        assertTrue(recepcao.getMensagensRecebidas().isEmpty());
    }

    @Test
    @DisplayName("Destino inexistente é ignorado sem lançar erro")
    void destinoInexistenteNaoQuebra() {
        assertDoesNotThrow(() -> recepcao.enviar("Radiologia", "Teste."));
        assertTrue(laboratorio.getMensagensRecebidas().isEmpty());
        assertTrue(farmacia.getMensagensRecebidas().isEmpty());
    }

    @Test
    @DisplayName("Setor fora de um mediador não consegue enviar mensagens")
    void setorSemMediadorLancaErro() {
        Farmacia avulsa = new Farmacia();

        assertThrows(IllegalStateException.class, () -> avulsa.enviar("Recepcao", "Oi"));
    }

    @Test
    @DisplayName("Novo setor entra na comunicação só com registrar(), sem mudar os outros setores")
    void novoSetorSoPrecisaSerRegistrado() {
        Setor radiologia = new Setor("Radiologia") {
            @Override
            protected void reagir(String remetente, String mensagem) { }
        };
        mediator.registrar(radiologia);

        recepcao.enviar("Radiologia", "Raio-X solicitado.");

        assertEquals(1, radiologia.getMensagensRecebidas().size());
        assertSame(radiologia, mediator.buscar("Radiologia"));
    }

    @Test
    @DisplayName("ComunicacaoService mantém a assinatura enviar(de, para, msg) e usa o mediador")
    void servicoUsaMediador() {
        ComunicacaoService service = new ComunicacaoService(mediator);

        service.enviar("Recepcao", "Farmacia", "Receita a caminho.");
        service.avisarTodos("Farmacia", "Estoque atualizado.");

        assertEquals(1, farmacia.getMensagensRecebidas().size());
        assertEquals(1, laboratorio.getMensagensRecebidas().size());
        assertEquals(1, recepcao.getMensagensRecebidas().size());
    }

    @Test
    @DisplayName("Remetente desconhecido no service é ignorado sem erro")
    void remetenteDesconhecidoNoService() {
        ComunicacaoService service = new ComunicacaoService(mediator);

        assertDoesNotThrow(() -> service.enviar("Radiologia", "Recepcao", "Oi"));
        assertTrue(recepcao.getMensagensRecebidas().isEmpty());
    }
}
