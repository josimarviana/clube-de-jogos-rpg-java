package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Repetir, quantas vezes e com que pausa. Ninguém dorme aqui: a pausa é uma lista. */
class ArbitroQueInsisteTest {
    private static final Pergunta VAZA = new Pergunta("truco", "mineiro", "4♣ 7♠ 3♥ K♦");
    private static final Parecer NADA = new Parecer.SemResposta("passou de 500 ms");
    private final List<Long> pausas = new ArrayList<>();
    private final List<Pergunta> chegaram = new ArrayList<>(), esperando = new ArrayList<>();

    private Parecer perguntar(Parecer... respostas) {
        Deque<Parecer> fila = new ArrayDeque<>(List.of(respostas));
        Arbitro roteiro = p -> { chegaram.add(p); return fila.remove(); };
        return new ArbitroQueInsiste(roteiro, (Duration d) -> pausas.add(d.toMillis()), esperando::add).conferir(VAZA);
    }

    @Test
    void quemRespondeDePrimeiraNaoEspera() {
        assertEquals(new Parecer.Vale("0"), perguntar(new Parecer.Vale("0")));
        assertEquals(List.of(), pausas);
        assertEquals(List.of(), esperando);
    }

    @Test
    void semRespostaSeRepeteAMesmaPergunta() {
        assertEquals(new Parecer.Vale("0"), perguntar(NADA, NADA, new Parecer.Vale("0")));
        assertEquals(List.of(VAZA, VAZA, VAZA), chegaram);
        assertEquals(List.of(100L, 200L), pausas);
        assertEquals(List.of(VAZA), esperando, "a mesa é avisada uma vez só");
    }

    @Test
    void naPrimeiraRepeticaoJaPodeDarCerto() {
        assertEquals(new Parecer.NaoVale("carta repetida"), perguntar(NADA, new Parecer.NaoVale("carta repetida")));
        assertEquals(List.of(100L), pausas);
    }

    @Test
    void duasRepeticoesENadaMais() {
        assertEquals(new Parecer.SemResposta("a última"), perguntar(NADA, NADA, new Parecer.SemResposta("a última"), new Parecer.Vale("0")));
        assertEquals(3, chegaram.size());
    }

    /** Um não é uma resposta. Insistir não muda a regra. */
    @Test
    void naoEErroNaoSeRepetem() {
        for (Parecer resposta : List.of(new Parecer.NaoVale("carta repetida"), new Parecer.NaoEntendeu("aqui só se joga truco"))) {
            chegaram.clear();
            assertEquals(resposta, perguntar(resposta, new Parecer.Vale("0")));
            assertEquals(1, chegaram.size());
        }
    }
}
