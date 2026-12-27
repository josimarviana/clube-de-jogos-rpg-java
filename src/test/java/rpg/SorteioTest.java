package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** O acaso, sozinho: mil golpes em vez de uma batalha. */
class SorteioTest {

    @Test
    void aEspadaTiraDeQuatroANove() {
        Sorteio sorteio = new Sorteio(new Random(7));
        int menor = 99, maior = 0;
        for (int k = 0; k < 1000; k++) {
            int dano = Tipos.de("guerreiro").golpe(sorteio, "", true).dano();
            menor = Math.min(menor, dano);
            maior = Math.max(maior, dano);
        }
        assertEquals(4, menor);
        assertEquals(9, maior);
    }

    @Test
    void deLongeSoAMagiaAlcanca() {
        Sorteio sorteio = new Sorteio(new Random(7));
        assertEquals(new Golpe("", 0), Tipos.de("guerreiro").golpe(sorteio, "", false));
        assertTrue(Tipos.de("maga").golpe(sorteio, "", false).dano() >= 3);
    }

    /** Quem está longe não gasta número: se gastasse, todas as batalhas gravadas mudariam. */
    @Test
    void golpeQueNaoSaiNaoGastaODado() {
        Sorteio um = new Sorteio(new Random(7)), outro = new Sorteio(new Random(7));
        for (int k = 0; k < 20; k++) {
            Tipos.de("goblin").golpe(um, "", false);
            assertEquals(Tipos.de("maga").golpe(outro, "", true), Tipos.de("maga").golpe(um, "", true));
        }
    }
}
