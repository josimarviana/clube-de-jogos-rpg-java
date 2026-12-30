package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A décima primeira página, a da tocaia na boca da mina. */
class DecimaPrimeiraSalaTest {
    static final Path PASTA = Path.of("campanha/sala-11");

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(PASTA.resolve("campanha.txt"));
        return jogo;
    }

    @Test
    void decimaPrimeiraSalaComSementeNove() throws Exception {
        Jogo jogo = sala(9);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-11-semente-9", Aprovacao.semRelogio(texto));
    }

    @Test
    void osQuatroComecamDeTocaia() throws Exception {
        Jogo jogo = sala(2);
        for (String n : new String[] {"Vaqueira", "Tropeiro", "Ana", "Raizeira"}) {
            assertEquals(new DeTocaia(), jogo.estado.get(jogo.quem(n)), n);
        }
        assertEquals(new Pronto(), jogo.estado.get(jogo.quem("P1")));
    }

    @Test
    void quemEstaAtordoadoDeTocaiaPerdeAVezEContinuaEscondido() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("vaqueira", "Vaqueira", 1, 1);
        jogo.adicionar("esqueleto", "E1", 2, 1);          // do lado, e não ataca
        jogo.estado.set(0, new DeTocaia());
        jogo.atordoar(0);
        String log = RegrasTest.turno(jogo);
        assertTrue(log.contains("Vaqueira está sem equilíbrio e perde a vez"), log);
        assertFalse(log.contains("sai da tocaia"), log);
        assertEquals(new DeTocaia(), jogo.estado.get(0));
    }

    @Test
    void quemVemDeLongeNaoVeQuemEstaDeTocaia() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("vaqueira", "Vaqueira", 3, 1);     // a duas casas do goblin
        jogo.adicionar("guerreiro", "Ana", 9, 1);         // a quatro
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.estado.set(0, new DeTocaia());
        assertEquals(1, jogo.alvoMaisPerto(2));
        jogo.x.set(2, 4);                                 // agora do lado
        assertEquals(0, jogo.alvoMaisPerto(2));
    }

    @Test
    void soSobrouQuemSeEscondeEOGuardiaoVaiAssimMesmo() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("vaqueira", "Vaqueira", 1, 1);
        jogo.adicionar("goblin", "G1", 6, 1);
        jogo.estado.set(0, new DeTocaia());
        assertEquals(0, jogo.alvoMaisPerto(1));
    }

    @Test
    void quemSaltaNaoBateEmQuemJaCaiu() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 2, 1);
        jogo.adicionar("goblin", "G2", 9, 1);   // ainda há adversário: a batalha não acaba
        jogo.vida.set(1, 1);
        jogo.estado.set(0, new DeTocaia());
        String log = JogoTest.capturar(() -> new VezNaMesa(jogo, 0).saltar());
        assertEquals(1, log.split("Ana \\(guerreiro\\) acerta G1", -1).length - 1, log);
    }

    @Test
    void quemCaiNaoJogaMais() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 2, 1);
        jogo.estado.set(0, new Caido());
        String log = RegrasTest.turno(jogo);
        assertFalse(log.contains("Ana (guerreiro) acerta"), log);
    }

    @Test
    void tocaiaDeQuemNaoExiste(@TempDir Path pasta) throws Exception {
        Path campanha = pasta.resolve("campanha.txt");
        Files.writeString(campanha, "vaqueira;Vaqueira;1;1\ntocaia;Vaqueira, Ninguém\n");
        Jogo jogo = RegrasTest.mesa();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> jogo.carregarCampanha(campanha));
        assertEquals("campanha.txt, linha 2: ninguém se chama Ninguém", e.getMessage());
    }

    @Test
    void ninguemComecaNaParede() throws Exception {
        Jogo jogo = sala(2);
        for (int i = 0; i < jogo.nome.size(); i++) {
            assertFalse(jogo.chao.fechado(jogo.x.get(i), jogo.y.get(i)), jogo.nome.get(i));
        }
    }
}
