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
        String entradas = String.join("\n",
                "1", "1", "Feira", "2", "1", "Congresso", "3", "0",
                "3", "Ana", cpf, "ana@ifba", "7", cpf,
                "2", "2", "7", cpf, "0") + "\n";
        Path entrada = Files.writeString(pasta.resolve("entrada.txt"), entradas, UTF_8);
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
            int troca = texto.indexOf("Evento 'Congresso' selecionado!");
            assertTrue(troca >= 0, texto);
            String feira = texto.substring(0, troca);
            String congresso = texto.substring(troca);
            assertTrue(feira.contains("Participante inscrito no evento com sucesso!"), feira);
            assertTrue(feira.contains("Evento Selecionado: Feira | Vagas: 1"), feira);
            assertTrue(feira.contains("Participante: Ana | CPF: " + cpf + " | E-mail: ana@ifba"), feira);
            assertTrue(congresso.contains("Participante não encontrado."), congresso);
            assertTrue(congresso.contains("Encerrando sistema..."), congresso);
        } finally {
            processo.destroyForcibly().waitFor();
        }
    }
}
