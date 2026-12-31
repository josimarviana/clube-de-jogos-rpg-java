package rpg;

import java.util.Random;
import java.util.function.Consumer;

/** A batalha do começo ao fim, sem parar entre as vezes. Quem chama diz o que fazer com cada linha. */
public final class Batalha {
    private Batalha() {}

    /** Até trinta rodadas por tentativa. Quem perde volta para o giz. Devolve o texto da última. */
    public static String inteira(Caderno caderno, String sala, long semente, int tentativas, Consumer<String> mostrar) {
        Jogo jogo = new Jogo(caderno, new Sorteio(new Random(semente)), new Cofre(Cofre.CHEIO), new Diario(mostrar));
        jogo.abrirSala(sala);
        Marca giz = new Marca(jogo);
        jogo.batalha(30);
        for (int t = 2; t <= tentativas && !jogo.venceram(); t++) {
            mostrar.accept("\n== os heróis voltam para o giz: tentativa " + t);
            jogo = giz.voltar();
            jogo.batalha(30);
        }
        return jogo.texto();
    }
}
