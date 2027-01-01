package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CadernoNoPacote;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rpg.Caderno;
import rpg.Enredo;
import rpg.Fato;

/** Da última sala até o placar. O RPG não aparece: só os fatos que ele deixou. */
class FimDaCampanhaTest {
    static final Caderno CADERNO = new CadernoNoPacote();
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final PrintStream tela = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    String saida() { return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"); }

    static List<Fato> vencidas(int quantas) {
        List<Fato> fatos = new ArrayList<>();
        for (String sala : Enredo.doCaderno(CADERNO).salas().subList(0, quantas)) {
            fatos.add(new Fato.AbriuSala(sala, 1));
            fatos.add(new Fato.AcabouSala(true, 9));
        }
        return fatos;
    }

    // ---- caso normal
    @Test
    void oPlacarDeVerdadeAnotaUmPontoSo(@TempDir Path pasta) throws Exception {
        try (Fila fila = new FilaEmArquivo(pasta.resolve("fila.txt")); Fila recusadas = new FilaNaMemoria();
                Porteiro placar = Motores.abrir(Motores.placar(pasta.resolve("placar.txt")))) {
            FimDaCampanha.guardar(tela, CADERNO, vencidas(15), fila, "sexta", "Ana e Carla");
            FimDaCampanha.guardar(tela, CADERNO, vencidas(15), fila, "sexta", "Ana e Carla");   // quem esqueceu que já guardou
            Destino rede = new PlacarNaRede(new ArbitroNaRede(placar.porta(), Motores.FOLGA));
            FimDaCampanha.entregar(tela, fila, recusadas, rede, espera -> { });
        }
        assertEquals("avisos na fila: 1\navisos na fila: 2\navisos que saíram: 2\n", saida());
        assertEquals(List.of("campanha/sexta;Ana e Carla"), Files.readAllLines(pasta.resolve("placar.txt")));
    }

    // ---- casos de limite
    @Test
    void semPlacarOAvisoEsperaNoArquivo(@TempDir Path pasta) {
        Path arquivo = pasta.resolve("fila.txt");
        try (Fila fila = new FilaEmArquivo(arquivo); Fila recusadas = new FilaNaMemoria()) {
            FimDaCampanha.guardar(tela, CADERNO, vencidas(15), fila, "sexta", "Ana e Carla");
            FimDaCampanha.entregar(tela, fila, recusadas, m -> Destino.Recibo.SEM_RESPOSTA, espera -> { });
        }
        assertTrue(saida().endsWith("avisos que saíram: 0\no placar não respondeu, e ainda esperam: 1\n"), saida());
        try (Fila fila = new FilaEmArquivo(arquivo)) {
            assertEquals(new Mensagem("campanha/sexta", "Ana e Carla"), fila.proxima().orElseThrow());
        }
    }

    @Test
    void campanhaPelaMetadeNaoDaPonto() {
        try (Fila fila = new FilaNaMemoria()) {
            FimDaCampanha.guardar(tela, CADERNO, vencidas(0), fila, "sexta", "Ana e Carla");
            FimDaCampanha.guardar(tela, CADERNO, vencidas(14), fila, "sexta", "Ana e Carla");
            assertEquals(0, fila.tamanho());
        }
        assertEquals("a campanha ainda não acabou: falta vencer a entrada da mina\na campanha ainda não acabou: falta vencer sala-14\n", saida());
    }

    @Test
    void oQueOPlacarRecusaFicaSeparado() {
        try (Fila fila = new FilaNaMemoria(); Fila recusadas = new FilaNaMemoria()) {
            FimDaCampanha.guardar(tela, CADERNO, vencidas(15), fila, "sexta", "Ana e Carla");
            FimDaCampanha.entregar(tela, fila, recusadas, m -> Destino.Recibo.RECUSADA, espera -> { });
            assertEquals(1, recusadas.tamanho());
        }
        assertTrue(saida().endsWith("avisos que saíram: 1\nrecusados, para alguém olhar: 1\n"), saida());
    }
}
