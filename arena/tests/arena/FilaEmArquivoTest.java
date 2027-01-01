package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Fechar o arquivo e abrir de novo é o que sobra de um programa que caiu: só o que estava no disco. */
class FilaEmArquivoTest extends FilaTest {
    @TempDir Path pasta;

    private Path arquivo() { return pasta.resolve("fila.txt"); }

    @Override Fila nova() { return new FilaEmArquivo(arquivo()); }

    @Test
    void oQueNaoFoiConfirmadoVolta() {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            fila.guardar(DOIS);
            fila.confirmar(UM);
        }
        try (Fila fila = nova()) {
            assertEquals(1, fila.tamanho());
            assertEquals(Optional.of(DOIS), fila.proxima());
            fila.guardar(UM);
        }
        try (Fila fila = nova()) { assertEquals(2, fila.tamanho(), "o que entrou depois de abrir também fica"); }
    }

    @Test
    void oArquivoSeLeComOsOlhos() throws IOException {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            fila.guardar(DOIS);
            fila.confirmar(UM);
        }
        assertEquals("+;sexta/mesa-1/fim;Ana e Carla\n+;sexta/mesa-2/fim;João e Zé\n-;sexta/mesa-1/fim\n", Files.readString(arquivo()));
    }

    @Test
    void filaVaziaArquivoVazio() throws IOException {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            fila.confirmar(UM);
            fila.guardar(DOIS);
            fila.confirmar(DOIS);
        }
        assertEquals(0, Files.size(arquivo()));
        try (Fila fila = nova()) {
            fila.guardar(UM);
            fila.confirmar(UM);
            fila.guardar(DOIS);
        }
        assertEquals("+;sexta/mesa-2/fim;João e Zé\n", Files.readString(arquivo()), "nem sobra buraco no começo");
    }

    /** O programa caiu no meio da escrita, até no meio de uma letra. Quem guardava não teve resposta, e vai guardar de novo. */
    @Test
    void aLinhaPelaMetadeNaoConta() throws IOException {
        try (Fila fila = nova()) { fila.guardar(UM); }
        byte[] inteira = "+;sexta/mesa-2/fim;João e Zé".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        for (int ate = 1; ate <= inteira.length; ate++) {
            Files.write(arquivo(), java.util.Arrays.copyOf(inteira, ate), StandardOpenOption.APPEND);
            try (Fila fila = nova()) { assertEquals(1, fila.tamanho(), ate + " bytes"); }
        }
        try (Fila fila = nova()) { fila.guardar(DOIS); }
        try (Fila fila = nova()) { assertEquals(2, fila.tamanho(), "a meia linha não estragou a seguinte"); }
    }

    @Test
    void umDonoPorVez() {
        try (Fila fila = nova()) {
            assertEquals("outro programa está usando fila.txt", assertThrows(IllegalStateException.class, this::nova).getMessage());
            fila.guardar(UM);
        }
        try (Fila fila = nova()) { assertEquals(1, fila.tamanho()); }
    }

    @Test
    void linhaQueNinguemEscreveuAssim() throws IOException {
        for (String ruim : new String[] {"oi", "+;1", "-;sexta/mesa-1/fim", "+;1;Ana\n-;2", ""}) {
            Files.writeString(arquivo(), ruim + "\n");
            var erro = assertThrows(IllegalArgumentException.class, this::nova, ruim);
            assertEquals("a fila não entende a linha: " + ruim.substring(ruim.indexOf('\n') + 1), erro.getMessage());
        }
        Files.delete(arquivo());      // no Windows, só se apaga o que ninguém deixou aberto
    }
}
