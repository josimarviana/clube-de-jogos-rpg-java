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
            int dano = Mesas.TIPOS.de("guerreiro").golpe(sorteio, 1).dano();
            menor = Math.min(menor, dano);
            maior = Math.max(maior, dano);
        }
        assertEquals(4, menor);
        assertEquals(9, maior);
    }

    @Test
    void deLongeSoAMagiaAlcanca() {
        Sorteio sorteio = new Sorteio(new Random(7));
        assertEquals(new Golpe("", 0, Elemento.COMUM), Mesas.TIPOS.de("guerreiro").golpe(sorteio, 2));
        assertTrue(Mesas.TIPOS.de("maga").golpe(sorteio, 2).dano() >= 3);
    }

    /** Quem está longe não gasta número: se gastasse, todas as batalhas gravadas mudariam. */
    @Test
    void golpeQueNaoSaiNaoGastaODado() {
        Sorteio um = new Sorteio(new Random(7)), outro = new Sorteio(new Random(7));
        for (int k = 0; k < 20; k++) {
            Mesas.TIPOS.de("goblin").golpe(um, 2);
            assertEquals(Mesas.TIPOS.de("maga").golpe(outro, 1), Mesas.TIPOS.de("maga").golpe(um, 1));
        }
    }
}
