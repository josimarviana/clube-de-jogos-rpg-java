package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** O olhar de verdade: o que cada um enxerga da mesa. */
class OlharNaMesaTest {
    /** Uma sala de 7 por 5, com uma coluna no meio, e um dado que não pode ser jogado. */
    static Jogo mesa() {
        Jogo jogo = Mesas.nova(new DadoCombinado(), new Cofre(Cofre.CHEIO), new Diario(linha -> { }));
        jogo.chao = new ChaoDeTexto(List.of("#######", "#.....#", "#..#..#", "#.....#", "#######"));
        return jogo;
    }

    @Test
    void veOsAdversariosDePeNaOrdemDaLista() {
        Jogo jogo = mesa();
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("maga", "Carla", 1, 3);
        jogo.adicionar("vaqueira", "Vaqueira", 2, 3);
        jogo.vida.set(2, 0);                                  // a Carla caiu
        assertEquals(List.of(new Olhar.Visto(1, new Casa(1, 1), jogo.vida.get(1)), new Olhar.Visto(3, new Casa(2, 3), jogo.vida.get(3))),
                new OlharNaMesa(jogo, 0).adversarios());
    }

    @Test
    void naoMiraEmQuemEstaDeTocaia() {
        Jogo jogo = mesa();
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("vaqueira", "Vaqueira", 1, 3);
        jogo.vida.set(2, 1);                                  // a mais fraca, escondida
        jogo.estado.set(2, new DeTocaia());
        jogo.mudarJeito(0, "mira", "mira");
        assertEquals(1, jogo.plano(0).alvo());
    }

    @Test
    void aoAlcanceComecaPelaPropriaCasaEContaOsPassos() {
        Jogo jogo = mesa();
        jogo.adicionar("goblin", "G1", 3, 1);                 // um passo; embaixo, a coluna
        jogo.adicionar("guerreiro", "Ana", 2, 1);             // a casa da esquerda está ocupada
        assertEquals(List.of(new Casa(3, 1), new Casa(4, 1)), new OlharNaMesa(jogo, 0).aoAlcance());
        jogo.adicionar("seixo", "S1", 5, 3);                  // dois passos
        assertEquals(Set.of(new Casa(5, 3), new Casa(4, 3), new Casa(3, 3), new Casa(5, 2), new Casa(5, 1), new Casa(4, 2)),
                Set.copyOf(new OlharNaMesa(jogo, 2).aoAlcance()));
    }

    @Test
    void quemNaoAndaSoTemAPropriaCasa() {
        Jogo jogo = mesa();
        jogo.adicionar("ferro", "F1", 5, 3);
        assertEquals(List.of(new Casa(5, 3)), new OlharNaMesa(jogo, 0).aoAlcance());
    }

    @Test
    void decidirNaoMudaAMesaNemJogaODado() {
        for (String jeito : List.of("caça", "mira", "foge", "guarda")) {
            Jogo jogo = mesa();
            jogo.adicionar("goblin", "G1", 5, 1);
            jogo.adicionar("guerreiro", "Ana", 4, 1);
            jogo.mudarJeito(0, jeito, jeito);
            List<Integer> x = List.copyOf(jogo.x), y = List.copyOf(jogo.y), vida = List.copyOf(jogo.vida);
            Plano plano = jogo.plano(0);                      // o DadoCombinado vazio reclamaria
            assertEquals(plano, jogo.plano(0), jeito);
            assertTrue(x.equals(jogo.x) && y.equals(jogo.y) && vida.equals(jogo.vida), jeito);
        }
    }
}
