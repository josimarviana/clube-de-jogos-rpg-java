package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** O motor anota o que aconteceu, e o diário é uma leitura disso. */
class FatosTest {
    static Partida jogada(String sala, long semente) {
        Partida partida = Partida.abrir(Mesas.CADERNO, sala, semente);
        while (!partida.acabou()) partida.rodada();
        return partida;
    }

    static <F extends Fato> List<F> so(Class<F> tipo, List<Fato> fatos) {
        return fatos.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    // ---- caso normal
    @Test
    void aPedraQueDerrubaAAnaNaoTemDono() {
        List<Fato> fatos = jogada("sala-3", 5).fatos();
        assertTrue(fatos.contains(new Fato.Caiu("Ana", "", "pedra do teto")), fatos.toString());
        assertEquals(new Fato.AcabouSala(true, 10), fatos.get(fatos.size() - 1));
    }

    @Test
    void oFogoLembraQuemJogouOOleo() {
        assertTrue(jogada("sala-14", 6).fatos().contains(new Fato.Caiu("G1", "Raizeira", "óleo aceso")));
    }

    @ParameterizedTest
    @CsvSource({"'',7", "sala-3,5", "sala-7,1", "sala-8,4", "sala-11,9", "sala-13,3", "sala-14,14"})
    void oDiarioEhUmaLeituraDosFatos(String sala, long semente) {
        Partida partida = jogada(sala, semente);
        List<String> frases = partida.fatos().stream().map(Frases::de).filter(f -> !f.isEmpty()).toList();
        // as falas do meio da página ficam nos fatos, e o diário segue com a primeira
        List<String> falas = so(Fato.Falou.class, partida.fatos()).stream().map(Fato.Falou::texto).skip(1).toList();
        assertEquals(partida.diario(), frases.stream().filter(f -> !falas.contains(f)).toList());
    }

    @Test
    void aCartaInteiraEstaNosFatos() {
        assertEquals(List.of("Desçam a mina.", "Não procurem ladrão.", "O ouro está no fim, e o morro está cansado.",
                        "Olhem a água, o campo e a estrada.", "Ainda dá tempo."),
                so(Fato.Falou.class, Partida.abrir(Mesas.CADERNO, "", 7).fatos()).stream().map(Fato.Falou::texto).toList());
    }

    // ---- no limite
    @Test
    void antesDaPrimeiraVezJaHaFatos() {
        List<Fato> fatos = Partida.abrir(Mesas.CADERNO, "sala-14", 14).fatos();
        assertEquals(new Fato.AbriuSala("sala-14", 100), fatos.get(0));
        assertEquals(List.of("Ana", "Vaqueira", "Ferreira", "Raizeira"),
                so(Fato.Chegou.class, fatos).stream().filter(Fato.Chegou::heroi).map(Fato.Chegou::quem).toList());
        assertEquals(List.of(), so(Fato.ComecouRodada.class, fatos));
    }

    @Test
    void desfazerTiraOsFatosERefazerPoeOsMesmos() {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-14", 14);
        partida.rodada();
        List<Fato> antes = partida.fatos();
        partida.vez();
        List<Fato> depois = partida.fatos();
        assertTrue(partida.desfazer());
        assertEquals(antes, partida.fatos());
        partida.vez();
        assertEquals(depois, partida.fatos());
    }

    @Test
    void oFimSeAnotaUmaVezSo() {
        Partida partida = jogada("sala-14", 14);
        partida.vez();
        partida.rodada();
        assertEquals(List.of(new Fato.AcabouSala(true, 14)), so(Fato.AcabouSala.class, partida.fatos()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "sala-1", "sala-3", "sala-7", "sala-8", "sala-11", "sala-14"})
    void todaQuedaVemLogoDepoisDoFerimentoQueACausou(String sala) {
        for (long semente = 1; semente <= 40; semente++) {
            Partida partida = Partida.abrir(Mesas.CADERNO, sala, semente);
            for (int r = 0; r < 30 && !partida.acabou(); r++) partida.rodada();
            List<Fato> fatos = partida.fatos();
            for (int i = 0; i < fatos.size(); i++) {
                if (!(fatos.get(i) instanceof Fato.Caiu caiu)) continue;
                Fato.Ferimento antes = (Fato.Ferimento) fatos.get(i - 1);
                assertEquals(new Fato.Caiu(antes.quem(), antes.de(), antes.com()), caiu);
                assertEquals(0, antes.vida());
            }
        }
    }

    // ---- entrada inválida
    @Test
    void ninguemDeForaMexeNaLista() {
        List<Fato> fatos = jogada("sala-14", 14).fatos();
        assertThrows(UnsupportedOperationException.class, () -> fatos.remove(0));
    }

    // ---- o teste que lê o código
    @Test
    void soAsFrasesEscrevemODiario() throws IOException {
        try (Stream<Path> arquivos = Files.list(Path.of("src/main/java/rpg"))) {
            for (Path arquivo : arquivos.toList()) {
                String codigo = Files.readString(arquivo);
                if (!arquivo.endsWith("Jogo.java")) assertFalse(codigo.contains("diario.dizer("), arquivo.toString());
                else assertEquals(1, codigo.split("void batalha\\(")[0].split("diario\\.dizer\\(", -1).length - 1);
            }
        }
    }
}
