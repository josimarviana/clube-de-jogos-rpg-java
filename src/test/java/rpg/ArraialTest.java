package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** O arraial da página 16: quem tem luz, e por quê. */
class ArraialTest {
    static final List<String> RUA = List.of("# comentário", "", "igreja;ouro", "sobrado;óleo");

    static List<String> acesas(Quadro quadro) {
        return quadro.casas().stream().filter(Quadro.Casa::acesa).map(Quadro.Casa::nome).toList();
    }

    static Partida ate(String sala, long semente, int rodada) throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, sala, semente);
        while (partida.quadro().rodada() < rodada) partida.rodada();
        return partida;
    }

    // ---- caso normal
    @Test
    void naNoiteDaUltimaParedeSobraUmaJanela() throws Exception {
        assertEquals(6, acesas(ate("sala-14", 14, 11).quadro()).size());
        assertEquals(List.of("sobrado"), acesas(ate("sala-14", 14, 12).quadro()));
    }

    @Test
    void nasOutrasNoitesTodasCaemJuntas() throws Exception {
        assertEquals(List.of("igreja", "venda", "rancho", "sobrado", "forja", "moinho"), acesas(ate("sala-10", 12, 1).quadro()));
        Jogo semOuro = Mesas.nova(new Sorteio(new java.util.Random(1)), new Cofre(0));
        assertTrue(Arraial.daSala(Mesas.CADERNO, "sala-10").casas(new Noite(1, semOuro.cofre.ouro())).stream()
                .noneMatch(Quadro.Casa::acesa));
    }

    @Test
    void aPedraDeixaOuroEAsLuzesVoltam() throws Exception {
        Partida partida = ate("sala-14", 14, 14);
        assertTrue(partida.venceram());
        assertEquals(12, partida.quadro().ouro());
        assertEquals(6, acesas(partida.quadro()).size());
    }

    @Test
    void desfazerDevolveALuz() throws Exception {
        Partida partida = ate("sala-14", 14, 11);
        partida.vez();   // a primeira vez da rodada 12 gasta a última peça
        assertEquals(1, acesas(partida.quadro()).size());
        assertTrue(partida.desfazer());
        assertEquals(6, acesas(partida.quadro()).size());
    }

    // ---- casos de limite
    @Test
    void umaPecaDeOuroAindaAcendeTodas() {
        assertEquals(List.of(new Quadro.Casa("igreja", true), new Quadro.Casa("sobrado", true)), Arraial.ler(RUA).casas(new Noite(1, 1)));
        assertEquals(List.of(new Quadro.Casa("igreja", false), new Quadro.Casa("sobrado", true)), Arraial.ler(RUA).casas(new Noite(1, 0)));
    }

    @Test
    void arraialSemCasas() { assertEquals(List.of(), Arraial.ler(List.of("# ninguém")).casas(new Noite(1, 5))); }

    @Test
    void espacosEmVoltaNaoContam() {
        assertEquals(List.of(new Quadro.Casa("forja", true)), Arraial.ler(List.of(" forja ; óleo ")).casas(new Noite(1, 0)));
    }

    // ---- casos inválidos: a linha do defeito aparece
    @ParameterizedTest
    @CsvSource({"forja;vento, 'não conheço a palavra \"vento\"'", "forja;oleo, 'não conheço a palavra \"oleo\"'",
        "forja, esperava casa;fonte", ";ouro, esperava casa;fonte", "forja;ouro;óleo, esperava casa;fonte"})
    void linhaErradaNaoAbre(String linha, String motivo) {
        Exception e = assertThrows(IllegalArgumentException.class, () -> Arraial.ler(List.of("# rua", "igreja;ouro", linha)));
        assertEquals("arraial.txt, linha 3: " + motivo, e.getMessage());
    }
}
