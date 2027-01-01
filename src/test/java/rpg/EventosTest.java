package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.LogRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** O que a mesa publica durante uma batalha de verdade. */
class EventosTest {

    /** As vidas de quem só escuta: o quadro do começo e, depois, os eventos. */
    static class Memoria implements Ouvinte {
        final Map<String, Integer> vidas = new HashMap<>();
        Memoria(Quadro comeco) { copiar(comeco); }

        @Override public void ouvir(Evento evento) {
            if (evento instanceof Evento.Vida v) vidas.put(v.quem(), v.agora());
            if (evento instanceof Evento.Voltou v) copiar(v.quadro());
        }

        void copiar(Quadro quadro) { vidas.clear(); vidas.putAll(vidasDe(quadro)); }
    }

    static Map<String, Integer> vidasDe(Quadro quadro) {
        Map<String, Integer> vidas = new HashMap<>();
        for (Quadro.Pessoa p : quadro.pessoas()) vidas.put(p.nome(), p.vida());
        return vidas;
    }

    // ---- caso normal: o golpe, o veneno, a armadilha, a pedra, o óleo, a poção, a cura e quem chega
    @ParameterizedTest
    @ValueSource(strings = {"", "sala-1", "sala-2", "sala-3", "sala-4", "sala-5", "sala-6", "sala-7", "sala-8", "sala-9",
        "sala-10", "sala-11", "sala-12"})
    void quemSoEscutaSabeAVidaDeTodosDepoisDeCadaVez(String sala) throws Exception {
        for (int semente = 1; semente <= 20; semente++) {
            Partida partida = Partida.abrir(Mesas.CADERNO, sala, semente);
            Memoria memoria = new Memoria(partida.quadro());
            partida.assinar(memoria);
            for (int vez = 0; vez < 400 && !partida.acabou(); vez++) {
                partida.vez();
                assertEquals(vidasDe(partida.quadro()), memoria.vidas, sala + ", semente " + semente + ", vez " + vez);
            }
        }
    }

    @Test
    void umGolpeUmEvento() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-12", 2);
        List<Evento> ouvido = new ArrayList<>();
        partida.assinar(ouvido::add);
        partida.rodada();
        assertEquals(List.of(), ouvido.stream().filter(e -> !(e instanceof Evento.Vez)).toList());   // todos só andaram
        assertEquals(partida.quadro().pessoas().size(), ouvido.size());   // e a tela ficou sabendo de cada vez
        ouvido.clear();
        assertTrue(partida.rodada().contains("Vaqueira acerta M1 com laço: 6 de dano, vida 0"));
        assertEquals(List.of(new Evento.Vida("M1", 0, 6)), ouvido.stream().filter(e -> !(e instanceof Evento.Vez)).toList());
    }

    @Test
    void osBarrinhosChegamComAVidaCheia() throws Exception {
        Jogo jogo = Mesas.nova((menor, maior) -> maior, new Cofre(1), new Diario(linha -> { }));
        List<Evento> ouvido = new ArrayList<>();
        jogo.avisar = ouvido::add;
        jogo.adicionar("barro", "B1", 3, 3);
        jogo.ferir(0, 99, resta -> new Fato.LevouPedra("B1", 99, resta));
        jogo.tipoDe(0).aoCair(new QuedaNaMesa(jogo, 0));
        int cheia = jogo.vidaCheia.get(1);
        assertEquals(List.of(new Evento.Vida("B1", 0, jogo.vidaCheia.get(0)),   // nunca abaixo de zero
                new Evento.Vida("B1a", cheia, cheia), new Evento.Vida("B1b", cheia, cheia)), ouvido);
    }

    @Test
    void ouvirNaoMudaABatalha() throws Exception {
        for (int semente = 1; semente <= 30; semente++) {
            Partida sem = Partida.abrir(Mesas.CADERNO, "sala-12", semente), com = Partida.abrir(Mesas.CADERNO, "sala-12", semente);
            com.assinar(evento -> com.quadro());
            for (int r = 0; r < 30 && !sem.acabou(); r++) assertEquals(sem.rodada(), com.rodada());
            assertEquals(sem.quadro(), com.quadro());
        }
    }

    // ---- desfazer, refazer e o giz
    @Test
    void desfazerAvisaUmaVezSoComOQuadroDeAntes() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-12", 2);
        partida.rodada();
        Quadro antes = partida.quadro();
        partida.vez();
        List<Evento> ouvido = new ArrayList<>();
        partida.assinar(ouvido::add);
        assertTrue(partida.desfazer());
        assertEquals(List.of(new Evento.Voltou(antes)), ouvido);
    }

    @Test
    void depoisDeDesfazerEDoGizAMesaNovaContinuaAvisando() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-12", 2);
        Memoria memoria = new Memoria(partida.quadro());
        partida.assinar(memoria);
        for (int r = 0; r < 4; r++) partida.rodada();
        for (int n = 0; n < 9; n++) assertTrue(partida.desfazer());
        assertEquals(vidasDe(partida.quadro()), memoria.vidas);
        partida.riscarGiz();
        for (int r = 0; r < 3; r++) partida.rodada();
        partida.voltarAoGiz();
        assertEquals(vidasDe(partida.quadro()), memoria.vidas);
        for (int r = 0; r < 3; r++) partida.rodada();
        assertEquals(vidasDe(partida.quadro()), memoria.vidas);
    }

    @Test
    void semNadaParaDesfazerNinguemEhAvisado() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-12", 2);
        List<Evento> ouvido = new ArrayList<>();
        partida.assinar(ouvido::add);
        assertFalse(partida.desfazer());
        assertEquals(List.of(), ouvido);
    }

    // ---- as cópias
    @Test
    void aCopiaNasceSemNinguemOuvindo() throws Exception {
        Jogo jogo = DecimaSegundaSalaTest.sala(2);
        List<Evento> ouvido = new ArrayList<>();
        jogo.avisar = ouvido::add;
        Jogo copia = jogo.copia();
        while (!copia.acabou()) copia.turno();
        assertEquals(List.of(), ouvido);
    }

    @Test
    void aProvaDaGravacaoNaoVazaParaOMural() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-12", 2);
        for (int r = 0; r < 5; r++) partida.rodada();
        Partida revista = Partida.rever(Mesas.CADERNO, "sala-12", partida.jogadas());
        assertEquals(List.of(new Evento.Fala("Olhem onde eles param.")), revista.sobras());
    }

    // ---- as falas da página
    @Test
    void asFalasSaemAntesDeAlguemPoderAssinar() throws Exception {
        assertEquals(List.of(new Evento.Fala("Desçam a mina."), new Evento.Fala("Não procurem ladrão."),
                        new Evento.Fala("O ouro está no fim, e o morro está cansado."), new Evento.Fala("Olhem a água, o campo e a estrada."),
                        new Evento.Fala("Ainda dá tempo.")),
                Partida.abrir(Mesas.CADERNO, "", 7).sobras());
    }

    // ---- caso inválido
    @Test
    void umOuvinteQuebradoNaoMudaABatalha() throws Exception {
        Partida inteira = Partida.abrir(Mesas.CADERNO, "sala-12", 2), comDefeito = Partida.abrir(Mesas.CADERNO, "sala-12", 2);
        comDefeito.assinar(evento -> { throw new IllegalStateException("tela quebrada"); });
        List<LogRecord> registros = MuralTest.registrando(() -> {
            while (!comDefeito.acabou()) comDefeito.rodada();
        });
        while (!inteira.acabou()) inteira.rodada();
        assertEquals(inteira.diario(), comDefeito.diario());
        assertTrue(registros.size() > 10);
    }
}
