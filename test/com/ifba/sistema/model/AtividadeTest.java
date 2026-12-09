package com.ifba.sistema.model;

import com.ifba.sistema.service.GerenciadorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class AtividadeTest {
    private final Evento evento = new Evento("Feira", 2);
    private final Ministrante lu = new Ministrante("Lu", "99999999999", "Java");
    private final GerenciadorService service = new GerenciadorService();

    private Palestra palestra(String nome) {
        return new Palestra(nome, nome, "09h", 40, lu, evento, 2, 5);
    }

    @Test
    void devePreservarPrimeiroInscritoAoRecusarOutroObjetoComMesmoCpf() {
        Atividade atividade = palestra("Redes");
        Participante ana = new Participante("Ana", "11111111111", "ana@ifba");
        Participante outra = new Participante("Bia", ana.getCpf(), "bia@ifba");
        assertTrue(atividade.cadastrarParticipante(ana));
        assertTrue(atividade.isParticipanteInscrito(outra));
        assertFalse(atividade.cadastrarParticipante(outra));
        assertEquals(1, atividade.getVagasDisponiveis());
        assertArrayEquals(new Participante[]{ana, null}, atividade.getInscritos());
    }

    @Test
    void deveRecusarParticipanteESubatividadeNulosSemAlterarAtividade() {
        Atividade atividade = palestra("Redes");
        assertFalse(atividade.cadastrarParticipante(null));
        assertFalse(atividade.isParticipanteInscrito(null));
        assertFalse(atividade.adicionarSubAtividade(null));
        assertEquals(2, atividade.getVagasDisponiveis());
        assertArrayEquals(new Participante[2], atividade.getInscritos());
        assertArrayEquals(new Atividade[5], atividade.getSubAtividades());
    }

    @Test
    void deveRecusarPropriaInstanciaComoFilhaSemConsumirPosicao() {
        Atividade pai = palestra("Redes");
        Atividade primeira = palestra("Introdução");
        Atividade segunda = palestra("Prática");
        assertTrue(pai.adicionarSubAtividade(primeira));

        assertFalse(pai.adicionarSubAtividade(pai));
        assertArrayEquals(new Atividade[]{primeira, null, null, null, null}, pai.getSubAtividades());
        assertTrue(pai.adicionarSubAtividade(segunda));
        assertSame(segunda, pai.getSubAtividades()[1]);
    }

    @Test
    void deveRecusarCicloDeDuasAtividadesEmChamadaDireta() {
        Atividade pai = palestra("Redes");
        Atividade filha = palestra("Introdução");
        assertTrue(pai.adicionarSubAtividade(filha));

        assertFalse(filha.adicionarSubAtividade(pai));
        assertArrayEquals(new Atividade[]{filha, null, null, null, null}, pai.getSubAtividades());
        assertArrayEquals(new Atividade[5], filha.getSubAtividades());
    }

    @Test
    void deveManterCincoSubatividadesSobOMesmoPaiAoRecusarASexta() {
        Atividade pai = palestra("Redes");
        assertTrue(service.adicionarAtividade(pai));
        Atividade[] esperadas = new Atividade[5];
        for (int i = 0; i < esperadas.length; i++) {
            esperadas[i] = palestra("Sessão " + i);
            assertTrue(service.adicionarSubAtividade(pai, esperadas[i]));
        }
        assertFalse(service.adicionarSubAtividade(pai, palestra("Extra")));
        assertArrayEquals(esperadas, pai.getSubAtividades());
        assertEquals(1, evento.getIndiceAtividade());
        assertSame(pai, evento.getAtividades()[0]);
    }

    @Test
    @ResourceLock(Resources.SYSTEM_OUT)
    void deveListarCadaSubatividadeAbaixoDoPaiNaProfundidadeCorreta() {
        Atividade abertura = palestra("Abertura");
        Atividade trilha = new Minicurso("Trilha", "Lab", "10h", 60, lu, evento, 2, true);
        Atividade pratica = new Workshop("Prática", "Lab", "11h", 50, lu, evento, 2, "IDE");
        Atividade debate = palestra("Debate");
        Atividade encerramento = new Palestra("Encerramento", "Sala", "17h", 40, lu, evento, 2, 5);
        assertTrue(service.adicionarAtividade(abertura));
        assertTrue(service.adicionarAtividade(encerramento));
        assertTrue(service.adicionarSubAtividade(abertura, trilha));
        assertTrue(service.adicionarSubAtividade(trilha, pratica));
        assertTrue(service.adicionarSubAtividade(encerramento, debate));

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream anterior = System.out;
        try (PrintStream captura = new PrintStream(bytes, true, UTF_8)) {
            System.setOut(captura);
            evento.listarAtividadesRecursivo(0);
        } finally {
            System.setOut(anterior);
        }
        String saida = bytes.toString(UTF_8);
        List<String> titulos = saida.lines().filter(linha -> linha.stripLeading().startsWith("[")).toList();
        assertEquals(List.of("[PALESTRA] Abertura", "   [MINICURSO] Trilha",
                "      [WORKSHOP] Prática", "[PALESTRA] Encerramento", "   [PALESTRA] Debate"), titulos);
        assertTrue(saida.contains("Tempo para perguntas: 5 min"));
        assertTrue(saida.contains("Inclui certificado: Sim"));
        assertTrue(saida.contains("Ferramenta requisitada: IDE"));
    }
}
