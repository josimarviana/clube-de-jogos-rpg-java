package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** O que a batalha espera de QUALQUER tipo. Quem entra em Tipos.TODOS já entra aqui. */
class ContratoDosTiposTest {
    static final List<String> ARMAS = List.of("espada", "espada de fogo", "magia", "adaga", "punho");

    static Set<String> nomes() {
        Set<String> nomes = new TreeSet<>(Tipos.TODOS.keySet());
        nomes.add("fidalga");   // e um que ninguém escreveu
        return nomes;
    }

    @ParameterizedTest
    @MethodSource("nomes")
    void sempreDevolveUmGolpeQueNaoCura(String nome) {
        Sorteio sorteio = new Sorteio(new Random(7));
        for (int k = 0; k < 200; k++) {
            Golpe golpe = Tipos.de(nome).golpe(sorteio, "", k % 2 == 0);
            assertNotNull(golpe);
            assertTrue(golpe.dano() >= 0);
        }
    }

    @ParameterizedTest
    @MethodSource("nomes")
    void golpeQueNaoSaiNaoGastaODado(String nome) {
        Sorteio um = new Sorteio(new Random(7)), outro = new Sorteio(new Random(7));
        Golpe golpe = Tipos.de(nome).golpe(um, "", false);
        if (golpe.equals(Golpe.NENHUM)) assertEquals(outro.entre(1, 1000), um.entre(1, 1000));
    }

    @ParameterizedTest
    @MethodSource("nomes")
    void sofrerNuncaDevolveVida(String nome) {
        for (String arma : ARMAS) {
            for (int dano = 0; dano <= 12; dano++) {
                int sofrido = Tipos.de(nome).sofre(new Golpe(arma, dano), dano);
                assertTrue(sofrido >= 0, nome + " com " + arma + ": " + sofrido);
                if (dano == 0) assertEquals(0, sofrido, "golpe que não acertou não fere");
            }
        }
    }

    @ParameterizedTest
    @MethodSource("nomes")
    void nasceDePeENaoAndaParaTras(String nome) {
        assertTrue(Tipos.de(nome).vidaCheia() > 0);
        assertTrue(Tipos.de(nome).passo() >= 0);
    }

    /** Quem se divide precisa que as metades também estejam na lista. */
    @ParameterizedTest
    @MethodSource("nomes")
    void sabeCair(String nome) {
        Jogo jogo = RegrasTest.mesa("#####", "#...#", "#####");
        jogo.adicionar(nome, "X", 2, 1);
        JogoTest.capturar(() -> jogo.tipoDe(0).aoCair(new QuedaNaMesa(jogo, 0)));
        assertTrue(jogo.tipo.stream().allMatch(Tipos.TODOS::containsKey) || nome.equals("fidalga"), jogo.tipo.toString());
    }
}
