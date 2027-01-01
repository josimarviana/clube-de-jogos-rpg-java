package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** As quedas acontecem onde o teste manda, e ninguém dorme. */
class EntregadorTest {
    static final Mensagem UM = FilaTest.UM, DOIS = FilaTest.DOIS;
    private final List<Long> pausas = new ArrayList<>();
    private final Pausa pausa = (Duration d) -> pausas.add(d.toMillis());
    private final List<Mensagem> chegaram = new ArrayList<>();
    private final Fila fila = new FilaNaMemoria(), recusadas = new FilaNaMemoria();
    @TempDir Path pasta;

    /** Não é um Exception: ninguém pega, como ninguém pega a falta de luz. */
    static final class Queda extends Error {}

    private Entregador com(Destino.Recibo... recibos) {
        Deque<Destino.Recibo> roteiro = new ArrayDeque<>(List.of(recibos));
        return new Entregador(fila, recusadas, m -> { chegaram.add(m); return roteiro.remove(); }, pausa);
    }

    @Test
    void entregaTudoNaOrdem() {
        fila.guardar(UM);
        fila.guardar(DOIS);
        assertEquals(2, com(Destino.Recibo.FEITO, Destino.Recibo.FEITO).entregar());
        assertEquals(List.of(UM, DOIS), chegaram);
        assertEquals(0, fila.tamanho());
        assertEquals(0, recusadas.tamanho());
        assertEquals(List.of(), pausas);
        assertEquals(0, com().entregar(), "fila vazia, nada a fazer");
    }

    @Test
    void semReciboTentaDeNovoComAMesmaMensagem() {
        fila.guardar(UM);
        assertEquals(1, com(Destino.Recibo.SEM_RESPOSTA, Destino.Recibo.SEM_RESPOSTA, Destino.Recibo.FEITO).entregar());
        assertEquals(List.of(UM, UM, UM), chegaram);
        assertEquals(List.of(200L, 400L), pausas);
    }

    /** Acabaram as tentativas. A mensagem não tem culpa: fica na fila, e a seguinte não passa na frente. */
    @Test
    void destinoForaDoArNaoPerdeNada() {
        fila.guardar(UM);
        fila.guardar(DOIS);
        Destino.Recibo nada = Destino.Recibo.SEM_RESPOSTA;
        assertEquals(0, com(nada, nada, nada, nada, Destino.Recibo.FEITO).entregar());
        assertEquals(List.of(UM, UM, UM, UM), chegaram);
        assertEquals(List.of(200L, 400L, 800L), pausas);
        assertEquals(2, fila.tamanho());
        assertEquals(0, recusadas.tamanho());
        assertEquals(2, com(Destino.Recibo.FEITO, Destino.Recibo.FEITO).entregar(), "na ronda seguinte, vão as duas");
    }

    @Test
    void aRecusadaSaiDaFrenteENaoSePerde() {
        fila.guardar(UM);
        fila.guardar(DOIS);
        assertEquals(2, com(Destino.Recibo.RECUSADA, Destino.Recibo.FEITO).entregar());
        assertEquals(List.of(UM, DOIS), chegaram, "recusada não se repete");
        assertEquals(Optional.of(UM), recusadas.proxima());
        assertEquals(1, recusadas.tamanho());
    }

    /** Guarda nas recusadas antes de tirar da fila. Ao contrário, uma queda entre os dois perderia a mensagem. */
    @Test
    void aQuedaAoSepararNaoPerde() {
        fila.guardar(UM);
        Fila quebrada = new Fila() {
            @Override public void guardar(Mensagem m) { throw new Queda(); }
            @Override public Optional<Mensagem> proxima() { return Optional.empty(); }
            @Override public void confirmar(Mensagem m) {}
            @Override public int tamanho() { return 0; }
            @Override public void close() {}
        };
        assertThrows(Queda.class, () -> new Entregador(fila, quebrada, m -> Destino.Recibo.RECUSADA, pausa).entregar());
        assertEquals(1, fila.tamanho());
    }

    /** O buraco do capítulo: o placar anotou, e a Arena caiu antes de saber. */
    @Test
    void aQuedaEntreFazerEConfirmar() {
        Path arquivo = pasta.resolve("fila.txt");
        List<Placar.Nota> notas = new ArrayList<>();
        try (Placar placar = new Placar(pasta.resolve("placar.txt"))) {
            boolean[] cai = {true};
            Destino destino = m -> {
                notas.add(placar.anotar(m));
                if (cai[0]) throw new Queda();
                return Destino.Recibo.FEITO;
            };
            try (Fila antes = new FilaEmArquivo(arquivo)) {
                antes.guardar(UM);
                antes.guardar(DOIS);
                assertThrows(Queda.class, () -> new Entregador(antes, recusadas, destino, pausa).entregar());
            }
            cai[0] = false;
            try (Fila depois = new FilaEmArquivo(arquivo)) {
                assertEquals(2, new Entregador(depois, recusadas, destino, pausa).entregar());
            }
            assertEquals(List.of(Placar.Nota.ANOTADO, Placar.Nota.REPETIDO, Placar.Nota.ANOTADO), notas);
            assertEquals(1, placar.vitorias(UM.texto()));
        }
    }

    @Test
    void oReciboDoPlacarNaRede() {
        Parecer[] resposta = new Parecer[1];
        List<Pergunta> perguntas = new ArrayList<>();
        Destino placar = new PlacarNaRede(p -> { perguntas.add(p); return resposta[0]; });
        resposta[0] = new Parecer.Vale("anotado");
        assertEquals(Destino.Recibo.FEITO, placar.entregar(UM));
        resposta[0] = new Parecer.Vale("repetido");
        assertEquals(Destino.Recibo.FEITO, placar.entregar(UM));
        resposta[0] = new Parecer.NaoVale("este número já tem outro ganhador");
        assertEquals(Destino.Recibo.RECUSADA, placar.entregar(UM));
        resposta[0] = new Parecer.NaoEntendeu("o pedido tem 5 campos");
        assertEquals(Destino.Recibo.RECUSADA, placar.entregar(UM));
        resposta[0] = new Parecer.SemResposta("a ligação caiu");
        assertEquals(Destino.Recibo.SEM_RESPOSTA, placar.entregar(UM));
        assertEquals(new Pergunta("fim", "sexta/mesa-1/fim", "Ana e Carla"), perguntas.get(0));
    }
}
