package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** O que esperar do golpe, sem bater. */
class PrevisaoTest {
    /** Uma mesa sem nenhum número combinado: quem jogar o dado leva um erro. */
    static Jogo mesa(String... chao) {
        Jogo jogo = Mesas.nova(new DadoCombinado());
        jogo.chao = new ChaoDeTexto(List.of(chao));
        return jogo;
    }

    // ---- caso normal
    @Test
    void doMenorAoMaior() {
        Jogo jogo = mesa(".....");
        jogo.adicionar("guerreiro", "Ana", 0, 0);
        jogo.adicionar("goblin", "G1", 1, 0);
        assertEquals(new Previsao("Ana", "G1", "espada", 4, 9), jogo.prever(0));
        assertEquals(new Previsao("G1", "Ana", "adaga", 2, 5), jogo.prever(1));
    }

    @Test
    void aPrevisaoContaTudoOQueContaNoGolpe() {
        Jogo jogo = mesa("~....");
        jogo.adicionar("faiscadora", "Faiscadora", 0, 0);
        jogo.adicionar("goblin", "G1", 1, 0);
        jogo.vestir(0, "bênção");
        assertEquals(new Previsao("Faiscadora", "G1", "bateia", 10, 16), jogo.prever(0));   // 3 a 6, em dobro, mais 4 da água
        jogo.vida.set(0, 5);
        assertEquals(new Previsao("Faiscadora", "G1", "bateia", 12, 18), jogo.prever(0));   // mais 2 da raiva
    }

    /** Na campanha inteira, o golpe da Ana sai sempre dentro do prometido. */
    @Test
    void oGolpeCabeNaPrevisao() throws Exception {
        Pattern golpe = Pattern.compile("Ana \\(guerreiro\\) acerta (\\S+) com (.+): (\\d+) de dano.*");
        int conferidos = 0;
        for (int semente = 1; semente <= 200; semente++) {
            Partida partida = Partida.abrir(Mesas.CADERNO, "sala-10", semente);
            for (int r = 0; r < 30 && !partida.acabou(); r++) {
                Previsao antes = partida.previsao("Ana");
                List<String> linhas = partida.rodada();
                boolean mudou = !linhas.isEmpty() && linhas.get(0).startsWith("Ana sofre");   // o veneno pode trazer a raiva
                for (String linha : linhas) {
                    Matcher m = golpe.matcher(linha);
                    if (!m.matches() || !antes.alcanca() || mudou) continue;
                    int dano = Integer.parseInt(m.group(3));
                    assertEquals(antes.alvo(), m.group(1));
                    assertTrue(dano >= antes.menor() && dano <= antes.maior(), antes + " e saiu " + dano);
                    conferidos++;
                }
            }
        }
        assertTrue(conferidos > 200, "só " + conferidos);
    }

    // ---- casos de limite
    @Test
    void deLongeNaoAlcanca() {
        Jogo jogo = mesa(".....");
        jogo.adicionar("guerreiro", "Ana", 0, 0);
        jogo.adicionar("goblin", "G1", 2, 0);
        assertFalse(jogo.prever(0).alcanca());
        assertEquals("G1", jogo.prever(0).alvo());
    }

    @Test
    void quemSoSofreComMagiaNaoSenteAEspada() {
        Jogo jogo = mesa(".....");
        jogo.adicionar("guerreiro", "Ana", 0, 0);
        jogo.adicionar("esqueleto", "E1", 1, 0);
        assertFalse(jogo.prever(0).alcanca());
    }

    @Test
    void semAdversarioOuCaidoNaoHaGolpe() {
        Jogo jogo = mesa(".....");
        jogo.adicionar("guerreiro", "Ana", 0, 0);
        assertEquals(new Previsao("Ana", "", "", 0, 0), jogo.prever(0));
        jogo.adicionar("goblin", "G1", 1, 0);
        jogo.vida.set(0, 0);
        assertEquals(new Previsao("Ana", "", "", 0, 0), jogo.prever(0));
    }
}
