package com.ifba.sistema.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EventoTest {
    private final Evento evento = new Evento("Feira", 3);
    private final Participante ana = new Participante("Ana", "11111111111", "ana@ifba");

    @Test
    void deveManterVagasQuandoRecusarInscricaoComCpfDuplicado() {
        Participante outraComMesmoCpf = new Participante("Bia", ana.getCpf(), "bia@ifba");
        assertTrue(evento.cadastrarParticipante(ana));
        assertFalse(evento.cadastrarParticipante(outraComMesmoCpf));
        assertEquals(2, evento.getVagasDisponiveis());
        assertArrayEquals(new Participante[]{ana, null, null}, evento.getParticipantes());
    }

    @Test
    void devePreencherUltimaVagaEPreservarInscritosAoRecusarProximo() {
        Evento pequeno = new Evento("Encontro", 1);
        Participante bia = new Participante("Bia", "22222222222", "bia@ifba");
        assertTrue(pequeno.cadastrarParticipante(ana));
        assertEquals(0, pequeno.getVagasDisponiveis());
        assertFalse(pequeno.cadastrarParticipante(bia));
        assertEquals(0, pequeno.getVagasDisponiveis());
        assertArrayEquals(new Participante[]{ana}, pequeno.getParticipantes());
        assertFalse(pequeno.isParticipanteInscrito(bia));
    }

    @Test
    void deveCalcularOcupacaoComInscricoesAtuaisECapacidadePositiva() {
        Evento feira = new Evento("Feira", 4);
        assertEquals(0.0, feira.getPercentualOcupacao());
        assertTrue(feira.cadastrarParticipante(ana));
        assertEquals(25.0, feira.getPercentualOcupacao());
        assertTrue(feira.cadastrarParticipante(new Participante("Bia", "22222222222", "bia@ifba")));
        assertTrue(feira.cadastrarParticipante(new Participante("Leo", "33333333333", "leo@ifba")));
        assertEquals(75.0, feira.getPercentualOcupacao());
    }

    @Test
    void deveRetornarOcupacaoIndisponivelComCapacidadeZero() {
        assertNull(new Evento("Feira", 0).getPercentualOcupacao());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void deveIniciarEventoEAtividadeSemVagasParaCapacidadeNaoPositiva(int capacidade) {
        Evento vazio = new Evento("Feira", capacidade);
        Palestra palestra = new Palestra("Java", "Sala", "09h", 40,
                new Ministrante("Lu", "99999999999", "Java"), vazio, capacidade, 5);
        for (Inscrevivel alvo : new Inscrevivel[]{vazio, palestra}) {
            assertEquals(0, alvo.getVagasDisponiveis());
            assertFalse(alvo.cadastrarParticipante(ana));
            assertFalse(alvo.isParticipanteInscrito(ana));
            assertEquals(0, alvo.getVagasDisponiveis());
        }
    }

    @Test
    void deveRetornarNuloAoBuscarCpfEmEventoVazio() {
        assertNull(evento.buscarParticipante(ana.getCpf()));
    }

    @Test
    void deveLocalizarCpfNoInicioMeioEFimERetornarNuloParaAusente() {
        Participante bia = new Participante("Bia", "22222222222", "bia@ifba");
        Participante leo = new Participante("Leo", "33333333333", "leo@ifba");
        Participante[] inscritos = {ana, bia, leo};
        for (Participante pessoa : inscritos) {
            assertTrue(evento.cadastrarParticipante(pessoa));
        }
        for (Participante pessoa : inscritos) {
            assertSame(pessoa, evento.buscarParticipante(pessoa.getCpf()));
        }
        assertNull(evento.buscarParticipante("44444444444"));
    }

    @Test
    void devePreservarEventoAoRecusarArgumentosNulos() {
        assertFalse(evento.cadastrarParticipante(null));
        assertFalse(evento.isParticipanteInscrito(null));
        assertFalse(evento.adicionarAtividade(null));
        assertEquals(3, evento.getVagasDisponiveis());
        assertArrayEquals(new Participante[3], evento.getParticipantes());
        assertEquals(0, evento.getIndiceAtividade());
        assertArrayEquals(new Atividade[10], evento.getAtividades());
    }
}
