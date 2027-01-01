package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CadernoEmPasta;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A ordem das salas, e o que se lê entre uma e outra. */
class EnredoTest {
    static final Caderno DA_CARLA = new CadernoEmPasta(Path.of("campanha"));

    static CadernoCombinado caderno(String... enredo) {
        return new CadernoCombinado().com("", "enredo.txt", enredo).com("x", "campanha.txt", "guerreiro;Ana;0;0")
                .com("festa", "arraial.txt", "igreja;ouro", "moinho;água");
    }

    static Situacao vencidas(String... salas) {
        return Situacao.de(java.util.Arrays.stream(salas).<Fato>mapMulti((s, sai) -> {
            sai.accept(new Fato.AbriuSala(s, 1));
            sai.accept(new Fato.AcabouSala(true, 1));
        }).toList());
    }

    static void recusa(String mensagem, String... enredo) {
        assertEquals(mensagem, assertThrows(IllegalArgumentException.class, () -> Enredo.doCaderno(caderno(enredo))).getMessage());
    }

    // ---- caso normal
    @Test
    void aCampanhaDaCarlaTemQuinzeSalasETresAtos() {
        Enredo enredo = Enredo.doCaderno(DA_CARLA);
        assertEquals(List.of("", "sala-1", "sala-2", "sala-3", "sala-4", "sala-5", "sala-6", "sala-7", "sala-8", "sala-9",
                "sala-10", "sala-11", "sala-12", "sala-13", "sala-14"), enredo.salas());
        assertEquals("A bateia vazia", enredo.proxima(vencidas()).orElseThrow().ato());
        assertEquals("O que acende uma cidade", enredo.fim().ato());
    }

    @Test
    void aFalaVaiComASalaQueVemDepoisEOAtoContinua() {
        Enredo enredo = Enredo.doCaderno(caderno("# nota", "ato;Um", "> Oi.", "> Tchau.", "sala;", "", "sala;x", "ato;Dois", "> Fim.", "rua;festa"));
        assertEquals(new Enredo.Pagina("Um", List.of("Oi.", "Tchau."), ""), enredo.proxima(vencidas()).orElseThrow());
        assertEquals(new Enredo.Pagina("Um", List.of(), "x"), enredo.proxima(vencidas("")).orElseThrow());
        assertEquals(new Enredo.Fim("Dois", List.of("Fim."), List.of(new Quadro.Casa("igreja", false), new Quadro.Casa("moinho", true))), enredo.fim());
        assertTrue(enredo.proxima(vencidas("", "x")).isEmpty());
    }

    @Test
    void aFalaEscritaAntesDoAtoTambemVaiComASala() {
        Enredo enredo = Enredo.doCaderno(caderno("> Antes.", "ato;Um", "> Depois.", "sala;", "rua;festa"));
        assertEquals(new Enredo.Pagina("Um", List.of("Antes.", "Depois."), ""), enredo.proxima(vencidas()).orElseThrow());
    }

    /** O cofre está vazio na última cena: nenhuma casa pode depender dele. */
    @Test
    void naNoiteDaFeiraARuaInteiraTemLuzSemOuro() {
        List<Quadro.Casa> rua = Enredo.doCaderno(DA_CARLA).fim().rua();
        assertEquals(6, rua.size());
        assertTrue(rua.stream().allMatch(Quadro.Casa::acesa));
    }

    // ---- casos de limite
    @Test
    void quemVenceuUmaSalaDaFrenteVoltaParaAQueFalta() {
        Enredo enredo = Enredo.doCaderno(DA_CARLA);
        assertEquals("sala-1", enredo.proxima(vencidas("", "sala-2", "sala-14")).orElseThrow().sala());
    }

    /** Com um número guardado, a página nova empurraria o grupo para a sala errada. */
    @Test
    void aPaginaNovaNoMeioNaoMudaOQueJaFoiVencido() {
        Situacao agora = vencidas("");
        assertTrue(Enredo.doCaderno(caderno("sala;", "rua;festa")).proxima(agora).isEmpty());
        assertEquals("x", Enredo.doCaderno(caderno("sala;x", "sala;", "rua;festa")).proxima(agora).orElseThrow().sala());
    }

    @Test
    void salaVencidaQueNaoEstaNoEnredoNaoAtrapalha() {
        assertEquals("", Enredo.doCaderno(DA_CARLA).proxima(vencidas("sala-99")).orElseThrow().sala());
    }

    // ---- casos inválidos
    @Test
    void oDefeitoApareceAntesDaPrimeiraSala() {
        recusa("enredo.txt, linha 2: o caderno não tem a página campanha.txt da y", "sala;", "sala;y", "rua;festa");
        recusa("enredo.txt, linha 2: o caderno não tem a página arraial.txt da baile", "sala;", "rua;baile");
        recusa("enredo.txt, linha 3: sala repetida: x", "sala;x", "sala;", "sala;x", "rua;festa");
        recusa("enredo.txt, linha 1: não conheço a palavra \"porta\"", "porta;x");
        recusa("enredo.txt, linha 1: esperava ato;nome, sala;pasta ou rua;pasta", "sala");
        recusa("enredo.txt, linha 3: a rua é a última cena", "sala;", "rua;festa", "sala;x");
        recusa("enredo.txt: falta uma sala ou a rua do fim", "sala;");
        recusa("enredo.txt: falta uma sala ou a rua do fim", "rua;festa");
    }
}
