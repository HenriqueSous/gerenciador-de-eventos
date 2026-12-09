package com.ifba.sistema.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    @Test
    void deveAlternarEventoEBuscarParticipanteSomenteNoEventoSelecionado(@TempDir Path pasta) throws Exception {
        String cpf = "11111111111";
        String texto = executarMenu(pasta,
                "1", "1", "Feira", "2", "1", "Congresso", "3", "0",
                "3", "Ana", cpf, "ana@ifba", "7", cpf,
                "2", "2", "7", cpf, "0");
        int troca = texto.indexOf("Evento 'Congresso' selecionado!");
        assertTrue(troca >= 0, texto);
        String feira = texto.substring(0, troca);
        String congresso = texto.substring(troca);
        assertTrue(feira.contains("Participante inscrito no evento com sucesso!"), feira);
        assertTrue(feira.contains("Evento Selecionado: Feira | Vagas: 1"), feira);
        assertTrue(feira.contains("Participante: Ana | CPF: " + cpf + " | E-mail: ana@ifba"), feira);
        assertTrue(congresso.contains("Participante não encontrado."), congresso);
        assertTrue(congresso.contains("Encerrando sistema..."), congresso);
    }

    @Test
    void deveExibirOcupacaoNaListagemDeEventos(@TempDir Path pasta) throws Exception {
        String texto = executarMenu(pasta,
                "1", "1", "Feira", "4", "1", "Congresso", "0", "1", "Oficina", "3", "0",
                "3", "Ana", "11111111111", "ana@ifba",
                "3", "Bia", "22222222222", "bia@ifba",
                "3", "Leo", "33333333333", "leo@ifba",
                "2", "3", "3", "Ana", "11111111111", "ana@ifba",
                "1", "2", "0", "0");

        assertTrue(texto.contains("1. Feira [Vagas: 1/4] [Ocupação: 75%]"), texto);
        assertTrue(texto.contains("2. Congresso [Vagas: 0/0] [Ocupação indisponível]"), texto);
        assertTrue(texto.contains("3. Oficina [Vagas: 2/3] [Ocupação: 33,33%] (SELECIONADO)"), texto);
    }

    private String executarMenu(Path pasta, String... opcoes) throws Exception {
        Path entrada = Files.writeString(pasta.resolve("entrada.txt"), String.join("\n", opcoes) + "\n", UTF_8);
        Path saida = pasta.resolve("saida.txt");
        String java = ProcessHandle.current().info().command().orElseThrow();
        Path classes = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Process processo = new ProcessBuilder(java, "-Dstdout.encoding=UTF-8", "-cp",
                classes.toString(), Main.class.getName())
                .redirectInput(entrada.toFile()).redirectErrorStream(true)
                .redirectOutput(saida.toFile()).start();
        try {
            assertTrue(processo.waitFor(10, TimeUnit.SECONDS), "O menu não encerrou após a opção 0");
            String texto = Files.readString(saida, UTF_8);
            assertEquals(0, processo.exitValue(), texto);
            return texto;
        } finally {
            processo.destroyForcibly().waitFor();
        }
    }
}
