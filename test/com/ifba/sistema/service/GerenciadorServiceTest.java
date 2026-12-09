package com.ifba.sistema.service;

import com.ifba.sistema.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GerenciadorServiceTest {
    private final GerenciadorService service = new GerenciadorService();
    private final Evento evento = new Evento("Feira", 3);
    private final Ministrante lu = new Ministrante("Lu", "99999999999", "Java");
    private final Participante ana = new Participante("Ana", "11111111111", "ana@ifba");
    private final Participante bia = new Participante("Bia", "22222222222", "bia@ifba");

    private Palestra palestra(String local, String horario, Ministrante ministrante, int vagas) {
        return new Palestra("Java", local, horario, 50, ministrante, evento, vagas, 10);
    }

    @Test
    void deveManterOsDezEventosAoRecusarODecimoPrimeiro() {
        Evento[] esperados = new Evento[10];
        for (int i = 0; i < esperados.length; i++) {
            esperados[i] = new Evento("Evento " + i, 1);
            assertTrue(service.criarEvento(esperados[i]));
        }
        assertFalse(service.criarEvento(evento));
        assertEquals(List.of(esperados), service.getEventos());
    }

    @Test
    void devePreservarDezAtividadesAoRecusarADecimaPrimeiraSemConflito() {
        Atividade[] esperadas = new Atividade[10];
        for (int i = 0; i < esperadas.length; i++) {
            esperadas[i] = palestra("Auditório", (8 + i) + "h", lu, 2);
            assertTrue(service.adicionarAtividade(esperadas[i]));
        }
        assertFalse(service.adicionarAtividade(palestra("Auditório", "18h", lu, 2)));
        assertEquals(10, evento.getAtividades().size());
        assertEquals(List.of(esperadas), evento.getAtividades());
    }

    @Test
    void deveRecusarMesmoLocalEHorarioComMinistrantesDiferentes() {
        Palestra primeira = palestra("Sala A", "09h", lu, 2);
        Ministrante outro = new Ministrante("Rui", "88888888888", "Redes");
        assertTrue(service.adicionarAtividade(primeira));
        assertFalse(service.adicionarAtividade(palestra("sala a", "09H", outro, 2)));
        conferirAtividades(primeira);
    }

    @Test
    void deveRecusarMesmoCpfDeMinistranteNoMesmoHorarioEmOutroLocal() {
        Palestra primeira = palestra("Sala A", "09h", lu, 2);
        Ministrante mesmoCpf = new Ministrante("Luciana", lu.getCpf(), "Redes");
        assertTrue(service.adicionarAtividade(primeira));
        assertFalse(service.adicionarAtividade(palestra("Sala B", "09h", mesmoCpf, 2)));
        conferirAtividades(primeira);
    }

    @Test
    void devePermitirPalestraMinicursoEWorkshopNoMesmoLocalEmHorariosDiferentes() {
        Palestra primeira = palestra("Sala", "09h", lu, 2);
        Minicurso curso = new Minicurso("Redes", "Sala", "10h", 50, lu, evento, 2, true);
        Workshop oficina = new Workshop("Prática", "Sala", "11h", 50, lu, evento, 2, "IDE");
        assertTrue(service.adicionarAtividade(primeira));
        assertTrue(service.adicionarAtividade(curso));
        assertTrue(service.adicionarAtividade(oficina));
        conferirAtividades(primeira, curso, oficina);
    }

    private void conferirAtividades(Atividade... esperadas) {
        assertEquals(esperadas.length, evento.getAtividades().size());
        assertEquals(List.of(esperadas), evento.getAtividades());
    }

    @Test
    void deveInscreverPorCpfNaAtividadeEPreservarVagasDoEvento() {
        Palestra atividade = palestra("Sala", "09h", lu, 2);
        assertTrue(service.criarEvento(evento));
        assertSame(evento, service.getEventos().get(0));
        assertTrue(service.realizarInscricao(evento, ana));
        assertTrue(service.adicionarAtividade(atividade));
        assertTrue(service.inscreverParticipanteEmAtividade(atividade, ana.getCpf()));
        conferirAtividades(atividade);
        assertTrue(evento.isParticipanteInscrito(ana));
        assertTrue(atividade.isParticipanteInscrito(ana));
        assertEquals(List.of(ana), evento.getParticipantes());
        assertEquals(List.of(ana), atividade.getInscritos());
        assertEquals(2, evento.getVagasDisponiveis());
        assertEquals(1, atividade.getVagasDisponiveis());
    }

    @Test
    void deveRecusarCpfInscritoSomenteEmOutroEvento() {
        Evento outro = new Evento("Congresso", 2);
        assertTrue(service.criarEvento(outro));
        assertTrue(service.criarEvento(evento));
        assertTrue(service.realizarInscricao(outro, ana));
        assertTrue(service.realizarInscricao(evento, bia));
        Palestra atividade = palestra("Sala", "09h", lu, 2);
        assertTrue(service.adicionarAtividade(atividade));
        assertFalse(service.inscreverParticipanteEmAtividade(atividade, ana.getCpf()));
        assertEquals(List.of(), atividade.getInscritos());
        assertEquals(2, atividade.getVagasDisponiveis());
        assertTrue(outro.isParticipanteInscrito(ana));
        assertFalse(evento.isParticipanteInscrito(ana));
    }

    @Test
    void devePreservarVagaLivreAoRecusarSegundaInscricaoNaAtividade() {
        Palestra atividade = palestra("Sala", "09h", lu, 2);
        assertTrue(service.adicionarAtividade(atividade));
        assertTrue(service.realizarInscricao(evento, ana));
        assertTrue(service.inscreverParticipanteEmAtividade(atividade, ana.getCpf()));
        assertFalse(service.inscreverParticipanteEmAtividade(atividade, ana.getCpf()));
        assertEquals(List.of(ana), atividade.getInscritos());
        assertEquals(1, atividade.getVagasDisponiveis());
    }

    @Test
    void deveRecusarOutroParticipanteDoEventoQuandoAtividadeEstaLotada() {
        Palestra atividade = palestra("Sala", "09h", lu, 1);
        assertTrue(service.adicionarAtividade(atividade));
        assertTrue(service.realizarInscricao(evento, ana));
        assertTrue(service.realizarInscricao(evento, bia));
        assertTrue(service.inscreverParticipanteEmAtividade(atividade, ana.getCpf()));
        assertFalse(service.inscreverParticipanteEmAtividade(atividade, bia.getCpf()));
        assertEquals(List.of(ana), atividade.getInscritos());
        assertEquals(0, atividade.getVagasDisponiveis());
        assertTrue(evento.isParticipanteInscrito(bia));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1234567890", "123456789012", "1234567890a"})
    void deveRecusarCpfQueNaoContemExatamenteOnzeDigitos(String cpf) {
        assertFalse(service.realizarInscricao(evento, new Participante("Ana", cpf, ana.getEmail())));
        conferirEventoSemParticipantes();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "ana.ifba"})
    void deveRecusarEmailSemArroba(String email) {
        assertFalse(service.realizarInscricao(evento, new Participante("Ana", ana.getCpf(), email)));
        conferirEventoSemParticipantes();
    }

    private void conferirEventoSemParticipantes() {
        assertEquals(3, evento.getVagasDisponiveis());
        assertEquals(List.of(), evento.getParticipantes());
    }

    @Test
    void deveRecusarMinistranteComCpfInvalidoNaAtividadeENaSubatividade() {
        Palestra pai = palestra("Sala", "09h", lu, 1);
        assertTrue(service.adicionarAtividade(pai));
        Ministrante invalido = new Ministrante("Rui", "123", "Redes");
        Palestra candidata = palestra("Lab", "11h", invalido, 1);
        assertFalse(service.adicionarAtividade(candidata));
        conferirAtividades(pai);
        assertFalse(service.adicionarSubAtividade(pai, candidata));
        assertEquals(List.of(), pai.getSubAtividades());
    }

    @Test
    void deveRecusarCicloEmHierarquiaComQuatroAtividadesEPreservarVinculos() {
        Atividade raiz = palestra("Auditório", "09h", lu, 2);
        Atividade outroRamo = palestra("Sala A", "10h", lu, 2);
        Atividade segundoNivel = palestra("Sala B", "10h", lu, 2);
        Atividade terceiroNivel = palestra("Sala B", "11h", lu, 2);
        Atividade quartoNivel = palestra("Sala B", "12h", lu, 2);
        Atividade filhaExistente = palestra("Sala B", "13h", lu, 2);
        Atividade novaFilha = palestra("Sala B", "14h", lu, 2);
        assertTrue(service.adicionarAtividade(raiz));
        assertTrue(service.adicionarSubAtividade(raiz, outroRamo));
        assertTrue(service.adicionarSubAtividade(raiz, segundoNivel));
        assertTrue(service.adicionarSubAtividade(segundoNivel, terceiroNivel));
        assertTrue(service.adicionarSubAtividade(terceiroNivel, quartoNivel));
        assertTrue(service.adicionarSubAtividade(quartoNivel, filhaExistente));

        assertFalse(service.adicionarSubAtividade(quartoNivel, raiz));
        assertEquals(List.of(outroRamo, segundoNivel), raiz.getSubAtividades());
        assertEquals(List.of(terceiroNivel), segundoNivel.getSubAtividades());
        assertEquals(List.of(quartoNivel), terceiroNivel.getSubAtividades());
        assertEquals(List.of(filhaExistente), quartoNivel.getSubAtividades());
        assertEquals(List.of(), outroRamo.getSubAtividades());
        conferirAtividades(raiz);

        assertTrue(service.adicionarSubAtividade(quartoNivel, novaFilha));
        assertEquals(List.of(filhaExistente, novaFilha), quartoNivel.getSubAtividades());
    }

    @Test
    void deveRecusarVinculoSeFaltarEventoDoPaiOuDaFilha() {
        Atividade pai = palestra("Sala", "09h", lu, 2);
        Atividade filha = palestra("Lab", "10h", lu, 2);
        Atividade paiSemEvento = new Palestra("Java", "Sala", "09h", 50, lu, null, 2, 10);
        Atividade filhaSemEvento = new Palestra("Redes", "Lab", "10h", 50, lu, null, 2, 10);

        assertFalse(service.adicionarSubAtividade(pai, filhaSemEvento));
        assertFalse(service.adicionarSubAtividade(paiSemEvento, filha));
        assertFalse(service.adicionarSubAtividade(paiSemEvento, filhaSemEvento));
        assertEquals(List.of(), pai.getSubAtividades());
        assertEquals(List.of(), paiSemEvento.getSubAtividades());

        assertTrue(service.adicionarSubAtividade(pai, filha));
        assertEquals(List.of(filha), pai.getSubAtividades());
    }

    @Test
    void deveRecusarVinculoEntreEventosDistintosMesmoComDadosIguais() {
        Evento outroEvento = new Evento(evento.getNome(), evento.getCapacidadeMaxima());
        Atividade pai = palestra("Sala", "09h", lu, 2);
        Atividade filha = palestra("Sala", "10h", lu, 2);
        Atividade filhaDeOutroEvento = new Palestra("Java", "Lab", "11h", 50, lu, outroEvento, 2, 10);
        assertTrue(service.adicionarSubAtividade(pai, filha));

        assertFalse(service.adicionarSubAtividade(pai, filhaDeOutroEvento));
        assertEquals(List.of(filha), pai.getSubAtividades());
    }

    @Test
    void deveRecusarArgumentosNulosSemConsumirPosicoes() {
        Palestra pai = palestra("Sala", "09h", lu, 1);
        Palestra filha = palestra("Lab", "11h", lu, 1);
        assertFalse(service.criarEvento(null));
        assertTrue(service.criarEvento(evento));
        assertSame(evento, service.getEventos().get(0));
        assertFalse(service.adicionarAtividade(null));
        assertTrue(service.adicionarAtividade(pai));
        conferirAtividades(pai);
        assertFalse(service.realizarInscricao(null, ana));
        assertFalse(service.realizarInscricao(evento, null));
        conferirEventoSemParticipantes();
        assertTrue(service.realizarInscricao(evento, ana));
        assertFalse(service.inscreverParticipanteEmAtividade(null, ana.getCpf()));
        assertFalse(service.inscreverParticipanteEmAtividade(pai, null));
        assertEquals(1, pai.getVagasDisponiveis());
        assertEquals(List.of(), pai.getInscritos());
        assertFalse(service.adicionarSubAtividade(null, filha));
        assertFalse(service.adicionarSubAtividade(pai, null));
        assertTrue(service.adicionarSubAtividade(pai, filha));
        assertSame(filha, pai.getSubAtividades().get(0));
    }
}
