package tela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CadernoEmPasta;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import rpg.Caderno;
import rpg.Evento;
import rpg.Partida;
import rpg.Quadro;

/** As telas que escutam, com eventos combinados e com o painel inteiro. */
class BarrasTest {
    static final Caderno CADERNO = new CadernoEmPasta(Path.of("campanha"));
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    private String escrito() { return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"); }

    static Quadro quadro(Quadro.Pessoa... pessoas) { return new Quadro(0, 0, List.of(), List.of(pessoas), List.of(), List.of()); }

    static Quadro.Pessoa pessoa(String nome, boolean heroi, int vida, int cheia) {
        return new Quadro.Pessoa(nome, heroi, vida, cheia, "", List.of(), 0, 0);
    }

    private final Quadro comeco = quadro(pessoa("Ana", true, 30, 30), pessoa("B1", false, 14, 14));

    // ---- caso normal
    @Test
    void aBarraMudaNaHoraDoGolpe() {
        Barras barras = new Barras(saida, comeco);
        assertEquals("", escrito());   // nascer não escreve
        barras.ouvir(new Evento.Vida("Ana", 15, 30));
        assertEquals("    Ana        [#####.....] 15/30\n", escrito());
        assertEquals(List.of("Ana        [#####.....] 15/30", "B1         [##########] 14/14"), barras.linhas());
    }

    @Test
    void quemChegaNoMeioGanhaBarraEQuemCaiPerde() {
        Barras barras = new Barras(saida, comeco);
        barras.ouvir(new Evento.Vida("B1", 0, 14));
        barras.ouvir(new Evento.Vida("B1a", 5, 5));
        assertEquals(List.of("Ana        [##########] 30/30", "B1a        [##########] 5/5"), barras.linhas());
    }

    @Test
    void voltarTrocaTudoSemEscrever() {
        Barras barras = new Barras(saida, comeco);
        barras.ouvir(new Evento.Vida("B1a", 5, 5));
        int antes = escrito().length();
        barras.ouvir(new Evento.Voltou(quadro(pessoa("Ana", true, 3, 30))));
        assertEquals(List.of("Ana        [#.........] 3/30"), barras.linhas());
        assertEquals(antes, escrito().length());
    }

    @Test
    void oSinoTocaUmaVezPorSusto() {
        Sino sino = new Sino(saida, comeco);
        for (int vida : new int[] {10, 9, 4, 18, 8}) sino.ouvir(new Evento.Vida("Ana", vida, 30));
        assertEquals("    (sino) Ana está mal: 9 de 30\n    (sino) Ana está mal: 8 de 30\n", escrito());
    }

    // ---- casos de limite
    @Test
    void quemEstaDePeTemPeloMenosUmTraco() {
        assertEquals("P1         [#.........] 1/99", Barras.linha(new Evento.Vida("P1", 1, 99)));
        assertEquals("P1         [#########.] 89/99", Barras.linha(new Evento.Vida("P1", 89, 99)));
        assertEquals("P1         [..........] 0/99", Barras.linha(new Evento.Vida("P1", 0, 99)));
    }

    @Test
    void oSinoNaoTocaParaGuardiaoNemParaQuemJaEstavaMal() {
        Sino sino = new Sino(saida, quadro(pessoa("Ana", true, 5, 30), pessoa("B1", false, 14, 14)));
        sino.ouvir(new Evento.Vida("B1", 1, 14));
        sino.ouvir(new Evento.Vida("Ana", 4, 30));
        assertEquals("", escrito());
        sino.ouvir(new Evento.Voltou(comeco));   // voltou para quando ela estava bem
        sino.ouvir(new Evento.Vida("Ana", 4, 30));
        assertEquals("    (sino) Ana está mal: 4 de 30\n", escrito());
    }

    // ---- o defeito da barra do Bruno
    @Test
    void aAnaNaoCaiComABarraCheia() throws Exception {
        new Painel(Partida.abrir(CADERNO, "sala-12", 2), saida).jogar(new Scanner("\n".repeat(7)));
        String ultimo = escrito().substring(escrito().lastIndexOf("-- rodada 7,"));
        assertTrue(ultimo.contains("Ana        [###.......] 8/30\n"), ultimo);
        assertEquals(1, escrito().split("\\(sino\\) Ana está mal: 8 de 30", -1).length - 1);
    }

    // ---- o vazamento
    @Test
    void depoisDeDesfazerCadaGolpeApareceUmaVezSo() throws Exception {
        new Painel(Partida.abrir(CADERNO, "sala-12", 2), saida).jogar(new Scanner("\n" + "\nvez\ndesfazer\n".repeat(3) + "sair\n"));
        String texto = escrito();
        String golpe = "    M1         [..........] 0/6\n";
        assertEquals(1, texto.split(java.util.regex.Pattern.quote(golpe), -1).length - 1, texto);
    }

    @Test
    void quemSaiDoPainelParaDeOuvir() throws Exception {
        Partida partida = Partida.abrir(CADERNO, "sala-12", 2);
        new Painel(partida, saida).jogar(new Scanner("\nsair\n"));
        int antes = escrito().length();
        partida.rodada();   // aqui o M1 cai
        assertEquals(antes, escrito().length());
        assertTrue(partida.sobras().contains(new Evento.Vida("M1", 0, 6)));
    }

    // ---- o comando sobras
    @Test
    void asSobrasMostramAFalaQueNinguemOuviu() throws Exception {
        new Painel(Partida.abrir(CADERNO, "", 7), saida).jogar(new Scanner("\nsobras\nsair\n"));
        assertTrue(escrito().endsWith("Fala[texto=Desçam a mina.]\nFala[texto=Não procurem ladrão.]\n"
                + "Fala[texto=O ouro está no fim, e o morro está cansado.]\nFala[texto=Olhem a água, o campo e a estrada.]\n"
                + "Fala[texto=Ainda dá tempo.]\n"), escrito());
        assertFalse(escrito().contains("Vida["));
    }
}
