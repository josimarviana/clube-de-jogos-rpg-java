package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Aula 9: a cópia mostra a mesma mesa, e o que acontece numa não aparece na outra. */
class CopiaTest {

    /** Uma mesa em que nenhuma lista está no valor de sempre. */
    static Jogo mexida() {
        Jogo jogo = RegrasTest.mesa("#######", "#.p.^.#", "#######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.formarGrupo("Guarda", "G1");
        jogo.vida.set(0, 17);
        jogo.veneno.set(0, 2);
        jogo.tonto.set(1, 1);
        jogo.regra.set(0, new ComFogo(jogo.tipoDe(0)));
        jogo.item.set(1, "poção");
        jogo.diario.anotar("a porta range");
        jogo.fala = "Ainda dá tempo.";
        jogo.rodada = 4;
        return jogo;
    }

    static List<Object> retrato(Jogo j) {
        return List.of(j.tipo.toString(), j.regra.toString(), j.nome.toString(), j.vida.toString(), j.vidaCheia.toString(),
                j.x.toString(), j.y.toString(), j.veneno.toString(), j.tonto.toString(), j.item.toString(),
                j.chao.linhas().toString(), j.esquadroes.todos().toString(), j.diario.linhas.toString(), j.fala, j.rodada, j.tela.desenho());
    }

    // ---- casos normais
    @Test
    void aCopiaMostraAMesmaMesa() {
        Jogo jogo = mexida();
        assertEquals(retrato(jogo), retrato(jogo.copia()));
    }

    @Test
    void oQueACopiaSofreNaoDoiNoOriginal() {
        Jogo jogo = mexida();
        List<Object> antes = retrato(jogo);
        Jogo copia = jogo.copia();
        JogoTest.capturar(() -> { for (int r = 0; r < 5; r++) copia.turno(); });
        assertEquals(antes, retrato(jogo));
    }

    @Test
    void oQueOOriginalSofreNaoDoiNaCopia() {
        Jogo jogo = mexida();
        Jogo copia = jogo.copia();
        List<Object> antes = retrato(copia);
        JogoTest.capturar(() -> { for (int r = 0; r < 5; r++) jogo.turno(); });
        assertEquals(antes, retrato(copia));
    }

    @Test
    void aCopiaJogaAMesmaBatalha() throws Exception {
        Jogo original = BatalhaInteiraTest.campanha(7);
        Jogo copia = BatalhaInteiraTest.campanha(7).copia();
        assertEquals(Aprovacao.semRelogio(JogoTest.capturar(() -> original.batalha(30))),
                Aprovacao.semRelogio(JogoTest.capturar(() -> copia.batalha(30))));
    }

    // ---- casos de limite
    @Test
    void aPocaoPegaNumaTentativaEstaLaNaOutra() {
        Jogo jogo = RegrasTest.mesa("#######", "#.p...#", "#######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 5, 1);
        Marca giz = new Marca(jogo);
        RegrasTest.turno(jogo);
        assertEquals("#.....#", jogo.chao.linhas().get(1));
        assertEquals("#.p...#", giz.voltar().chao.linhas().get(1));
    }

    @Test
    void oGizServeMaisDeUmaVez() {
        Marca giz = new Marca(mexida());
        List<Object> antes = retrato(giz.voltar());
        Jogo segunda = giz.voltar();
        JogoTest.capturar(() -> { for (int r = 0; r < 5; r++) segunda.turno(); });
        assertEquals(antes, retrato(giz.voltar()));
    }

    @Test
    void quemNasceNumaMesaNaoNasceNaOutra() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("barro", "B1", 2, 1);
        jogo.vida.set(1, 1);
        Jogo copia = jogo.copia();
        RegrasTest.turno(jogo);
        assertEquals(4, jogo.nome.size());
        assertEquals(2, copia.nome.size());
    }

    @Test
    void semMapaACopiaTambemEhCampoAberto() {
        assertEquals('.', new Jogo(new Sorteio(new Random(1))).copia().chao.em(3, 3));
    }

    // ---- quem venceu?
    @Test
    void soVenceQuemFicaDePe() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 2, 1);
        assertFalse(jogo.venceram(), "a batalha nem acabou");
        jogo.vida.set(1, 0);
        assertTrue(jogo.venceram());
        jogo.vida.set(0, 0);
        assertFalse(jogo.venceram(), "caíram todos");
    }
}
