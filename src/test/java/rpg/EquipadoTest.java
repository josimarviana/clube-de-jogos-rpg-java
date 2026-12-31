package rpg;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Aula 10: um item que não faz nada não pode mudar nada. */
class EquipadoTest {

    /** Uma camada que só repassa. */
    static class ComFita extends Equipado {
        ComFita(Tipo dentro) { super(dentro); }

        @Override String nome() { return "fita"; }

        @Override ComFita sobre(Tipo outro) { return new ComFita(outro); }
    }

    static Set<String> nomes() { return Mesas.TIPOS.todos().keySet(); }

    /** Tipo tem resposta padrão para tudo: se Equipado esquecer um método, o compilador não avisa. */
    @Test
    void nenhumMetodoDeTipoFicaSemRepassar() {
        for (Method m : Tipo.class.getDeclaredMethods()) {
            if (m.isSynthetic()) continue;
            assertDoesNotThrow(() -> Equipado.class.getDeclaredMethod(m.getName(), m.getParameterTypes()),
                    "Equipado não repassa " + m.getName());
        }
    }

    @ParameterizedTest
    @MethodSource("nomes")
    void aFitaNaoMudaNada(String nome) {
        Tipo sem = Mesas.TIPOS.de(nome), com = new ComFita(sem);
        assertEquals(sem.heroi(), com.heroi());
        assertEquals(sem.vidaCheia(), com.vidaCheia());
        assertEquals(sem.passo(), com.passo());
        assertEquals(sem.voa(), com.voa());
        assertEquals(sem.desarma(), com.desarma());
        assertEquals(sem.naAgua(), com.naAgua());
        assertEquals(sem.noFogo(), com.noFogo());
        assertEquals(sem.cura(), com.cura());
        assertEquals(sem.item(), com.item());
        assertEquals(sem.golpe(new Sorteio(new Random(7)), 1), com.golpe(new Sorteio(new Random(7)), 1));
        assertEquals(sem.materia(), com.materia());
    }

    // ---- o fogo
    @Test
    void oFogoSomaOQueAArmaSabeUsar() {
        assertEquals(new Golpe("espada de fogo", 6, Elemento.FOGO), new ComFogo(Mesas.TIPOS.de("guerreiro")).golpe(new DadoCombinado(4), 1));
        assertEquals(new Golpe("magia", 4, Elemento.MAGIA), new ComFogo(Mesas.TIPOS.de("maga")).golpe(new DadoCombinado(4), 1));
    }

    @Test
    void golpeQueNaoSaiNaoPegaFogo() {
        assertSame(Golpe.NENHUM, new ComFogo(Mesas.TIPOS.de("guerreiro")).golpe(new DadoCombinado(), 2));
    }

    @Test
    void semNadaPorCimaNaoHaOQueTirar() {
        Tipo ana = Mesas.TIPOS.de("guerreiro");
        assertFalse(ana.leva(item -> true));
        assertSame(ana, ana.sem(item -> true));
    }

    // ---- tirar uma camada
    @Test
    void tirarDoMeioDeixaAsOutrasNaOrdem() {
        Tipo pilha = new ComFita(new ComFogo(new ComFita(Mesas.TIPOS.de("guerreiro"))));
        Tipo resto = pilha.sem(item -> item instanceof ComFogo);
        assertFalse(resto.leva(item -> item instanceof ComFogo));
        Equipado fora = (Equipado) resto, meio = (Equipado) fora.dentro;
        assertTrue(fora instanceof ComFita && meio instanceof ComFita);
        assertSame(Mesas.TIPOS.de("guerreiro"), meio.dentro);
        assertTrue(pilha.leva(item -> item instanceof ComFogo), "a pilha antiga não muda");
    }

    @Test
    void tirarLevaTodasAsQueCombinam() {
        Tipo pilha = new ComFita(new ComFogo(new ComFita(Mesas.TIPOS.de("guerreiro"))));
        assertSame(Mesas.TIPOS.de("guerreiro"), ((Equipado) pilha.sem(item -> item instanceof ComFita)).dentro);
    }

    @Test
    void quemNaoLevaOItemContinuaOMesmoObjeto() {
        Tipo pilha = new ComFita(Mesas.TIPOS.de("guerreiro"));
        assertSame(pilha, pilha.sem(item -> item instanceof ComFogo));
    }

    // ---- na mesa
    @Test
    void aAguaApagaAEspadaEAMaoFicaLivre() {
        Jogo jogo = RegrasTest.mesa("######", "#~...#", "######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 2, 1);
        Tipo ana = jogo.tipoDe(0);
        jogo.regra.set(0, new ComFogo(ana));
        assertFalse(jogo.maoLivre(0));
        assertTrue(RegrasTest.turno(jogo).contains("a água apaga a espada de Ana\n"));
        assertTrue(jogo.maoLivre(0));
        assertSame(ana, jogo.tipoDe(0));
    }
}
