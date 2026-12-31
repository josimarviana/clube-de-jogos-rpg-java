package rpg;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Testes de caracterização: registram o que o protótipo faz HOJE, certo ou errado. */
class JogoTest {

    /** Roda o código e devolve tudo o que ele imprimiu. */
    static String capturar(Runnable codigo) {
        PrintStream original = System.out;
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        System.setOut(new PrintStream(saida, true));
        try {
            codigo.run();
        } finally {
            System.setOut(original);
        }
        return saida.toString().replace("\r\n", "\n");
    }

    static Jogo mesaDoCapitulo() {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(7)));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("maga", "Carla", 1, 2);
        jogo.adicionar("goblin", "G1", 4, 1);
        jogo.adicionar("esqueleto", "E1", 4, 2);
        return jogo;
    }

    // ---- caso normal: a batalha inteira, com o dado fixo
    @Test
    void batalhaDoCapituloTerminaSempreIgual() {
        Jogo jogo = mesaDoCapitulo();
        capturar(() -> { for (int r = 0; r < 3 && !jogo.acabou(); r++) jogo.turno(); });
        assertEquals("== fim: Ana=26 Carla=18 G1=0 E1=0", jogo.resumo());
    }

    @Test
    void primeiroGolpeDaAnaTiraOito() {
        Jogo jogo = mesaDoCapitulo();
        String log = capturar(jogo::turno);
        assertTrue(log.startsWith("Ana (guerreiro) acerta G1 com espada: 8 de dano, vida 4\n"), log);
    }

    // ---- casos de limite
    @Test
    void semMonstrosOJogoJaComecaAcabado() {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(1)));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        assertTrue(jogo.acabou());
    }

    @Test
    void vidaZeroContaComoCaido() {
        Jogo jogo = mesaDoCapitulo();
        jogo.vida.set(2, 0);   // G1
        jogo.vida.set(3, 0);   // E1
        assertTrue(jogo.acabou());
    }

    // ---- casos estranhos: o comportamento de hoje, mesmo que pareça errado
    @Test
    void esqueletoNuncaAtaca() {   // era defeito (aula 1); desde a aula 15, é da campanha: ele segura a coluna
        Jogo jogo = mesaDoCapitulo();
        String log = capturar(jogo::turno);
        assertTrue(log.contains("E1 (esqueleto) ataca Carla e nada acontece"), log);
    }

    @Test
    void tipoDesconhecidoNaoEntraNaMesa() {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(1)));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        var erro = assertThrows(IllegalArgumentException.class, () -> jogo.adicionar("dragao", "D1", 2, 1));
        assertEquals("tipo desconhecido: dragao", erro.getMessage());
        assertEquals(1, jogo.nome.size());   // nada pela metade
        assertEquals(1, jogo.vida.size());
    }

    /** Até a aula 17, ela contava como guardiã e "atacava" a Ana, sem ninguém saber. Agora está do lado dos heróis. */
    @Test
    void aFidalgaNasceComDezDeVidaENaoAtaca() {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(1)));
        jogo.adicionar("guerreiro", "Ana", 5, 1);
        jogo.adicionar("fidalga", "Mariana", 2, 1);
        jogo.adicionar("goblin", "G1", 1, 1);
        assertEquals(10, jogo.vida.get(1));
        String log = capturar(jogo::turno);
        assertFalse(log.contains("Mariana"), log);   // não ataca, e o goblin do lado não a ataca
    }
}
