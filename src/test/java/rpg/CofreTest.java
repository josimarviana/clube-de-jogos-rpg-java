package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** Aula 9: o cofre deixou de ser um só para o programa inteiro. */
class CofreTest {
    static final String ESCURO = "o cofre está vazio: as lamparinas de ouro se apagam\n";

    static Jogo mesa(Cofre cofre) {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(7)), cofre);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        return jogo;
    }

    // ---- casos normais
    @Test
    void cadaRodadaGastaUm() {
        Jogo jogo = mesa(new Cofre(10));
        RegrasTest.turno(jogo);
        assertEquals(9, jogo.cofre.ouro());
    }

    @Test
    void voltarParaOGizDevolveOOuro() {
        Jogo jogo = mesa(new Cofre(10));
        Marca giz = new Marca(jogo);
        RegrasTest.turno(jogo);
        assertEquals(10, giz.voltar().cofre.ouro());
    }

    @Test
    void duasMesasDividemOCofreQuandoAlguemEntregaOMesmo() {
        Cofre doArraial = new Cofre(10);
        Jogo sala = mesa(doArraial), galeria = mesa(doArraial);
        RegrasTest.turno(sala);
        RegrasTest.turno(galeria);
        assertEquals(8, doArraial.ouro());
    }

    // ---- casos de limite
    @Test
    void aEscuridaoEhAnunciadaUmaVezSo() {
        Jogo jogo = mesa(new Cofre(2));
        assertEquals("", RegrasTest.turno(jogo));
        assertEquals(ESCURO, RegrasTest.turno(jogo));
        assertEquals("", RegrasTest.turno(jogo));
        assertEquals(0, jogo.cofre.ouro());
    }

    @Test
    void oOuroDeUmGuardiaoReacendeAsLamparinas() {
        Cofre cofre = new Cofre(1);
        assertTrue(cofre.acenderLamparinas());
        cofre.guardar(1);
        assertTrue(cofre.acenderLamparinas());
        assertFalse(cofre.acenderLamparinas());
    }

    @Test
    void aCopiaDoCofreEhOutroCofre() {
        Cofre cofre = new Cofre(5);
        Cofre copia = cofre.copia();
        copia.guardar(3);
        assertEquals(5, cofre.ouro());
        assertEquals(8, copia.ouro());
    }

    // ---- caso inválido
    @Test
    void naoHaCofreComOuroNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Cofre(-1));
    }
}
