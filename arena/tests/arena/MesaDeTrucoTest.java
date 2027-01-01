package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MesaDeTrucoTest {
    private final Fila avisos = new FilaNaMemoria();
    private final List<Pergunta> perguntas = new ArrayList<>();
    private Parecer resposta = new Parecer.Vale("0");
    private final MesaDeTruco mesa = new MesaDeTruco("sexta/mesa-1", "paulista 6♥", p -> { perguntas.add(p); return resposta; }, avisos);

    @Test
    void aVazaQueValeFicaAnotada() {
        assertEquals(new Parecer.Vale("0"), mesa.jogar("4♣ 7♠ 3♥ K♦"));
        assertEquals(List.of("4♣ 7♠ 3♥ K♦ -> 0"), mesa.vazas());
        assertEquals(List.of(new Pergunta("truco", "paulista 6♥", "4♣ 7♠ 3♥ K♦")), perguntas);
    }

    @Test
    void semRespostaAMesaEsperaENadaSePerde() {
        mesa.jogar("4♣ 7♠ 3♥ K♦");
        resposta = new Parecer.SemResposta("a ligação caiu");
        assertEquals(resposta, mesa.jogar("3♠ 5♥ 2♣ 6♦"));
        assertEquals(Optional.of("3♠ 5♥ 2♣ 6♦"), mesa.esperando());
        assertEquals(List.of("4♣ 7♠ 3♥ K♦ -> 0"), mesa.vazas());
        assertEquals("esperando o juiz: 3♠ 5♥ 2♣ 6♦", assertThrows(IllegalStateException.class, () -> mesa.jogar("K♦ A♥ 4♠ 5♣")).getMessage());
        assertEquals("esperando o juiz: 3♠ 5♥ 2♣ 6♦", assertThrows(IllegalStateException.class, () -> mesa.acabou("Ana e Carla")).getMessage());
        assertEquals(0, avisos.tamanho());
        resposta = new Parecer.Vale("2");
        mesa.perguntarDeNovo();
        assertEquals(List.of("4♣ 7♠ 3♥ K♦ -> 0", "3♠ 5♥ 2♣ 6♦ -> 2"), mesa.vazas());
        assertEquals(Optional.empty(), mesa.esperando());
    }

    @Test
    void oNaoEUmaRespostaEAMesaPodeJogarOutra() {
        resposta = new Parecer.NaoVale("carta repetida: 4♣");
        assertEquals(resposta, mesa.jogar("4♣ 4♣ 3♥ K♦"));
        assertEquals(List.of(), mesa.vazas());
        assertEquals(Optional.empty(), mesa.esperando());
        assertThrows(IllegalStateException.class, mesa::perguntarDeNovo);
    }

    @Test
    void oFimViraUmAvisoSo() {
        mesa.acabou("Ana e Carla");
        mesa.acabou("Ana e Carla");
        assertEquals(1, avisos.tamanho());
        assertEquals(Optional.of(new Mensagem("sexta/mesa-1/fim", "Ana e Carla")), avisos.proxima());
        assertThrows(IllegalStateException.class, () -> mesa.jogar("4♣ 7♠ 3♥ K♦"));
    }

    /** O disco encheu na hora de guardar. A mesa não pode jurar que avisou. */
    @Test
    void seAFilaFalhaOFimPodeSerDitoDeNovo() {
        Fila cheia = new FilaNaMemoria();
        cheia.close();
        boolean[] falha = {true};
        Fila teimosa = new Fila() {
            @Override public void guardar(Mensagem m) { if (falha[0]) throw new java.io.UncheckedIOException(new java.io.IOException("disco cheio")); cheia.guardar(m); }
            @Override public Optional<Mensagem> proxima() { return cheia.proxima(); }
            @Override public void confirmar(Mensagem m) { cheia.confirmar(m); }
            @Override public int tamanho() { return cheia.tamanho(); }
            @Override public void close() {}
        };
        MesaDeTruco outra = new MesaDeTruco("sexta/mesa-2", "mineiro", p -> resposta, teimosa);
        assertThrows(java.io.UncheckedIOException.class, () -> outra.acabou("Bruno e Davi"));
        falha[0] = false;
        outra.acabou("Bruno e Davi");
        assertEquals(1, teimosa.tamanho());
    }
}
