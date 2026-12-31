package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A décima terceira sala, a galeria da lama, em que a Mariana desce com o grupo. */
class DecimaTerceiraSalaTest {
    static final Path PASTA = Path.of("campanha/sala-13");

    static Jogo sala(long semente, Diario diario) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)), new Cofre(Cofre.CHEIO), diario);
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(PASTA.resolve("campanha.txt"));
        return jogo;
    }

    @Test
    void decimaTerceiraSalaComSementeTres() throws Exception {
        String texto = JogoTest.capturar(() -> {
            try {
                sala(3, new Diario()).batalha(30);
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
        Aprovacao.confere("sala-13-semente-3", Aprovacao.semRelogio(texto));
    }

    /** O teste que faltava ao Bruno: não pergunta quem é, só onde a vez começou. */
    @Test
    void ninguemSaiDaLamaNaVezEmQueComecouNela() throws Exception {
        for (int semente = 1; semente <= 100; semente++) {
            Jogo jogo = sala(semente, new Diario(linha -> { }));
            while (jogo.rodada < 30 && !jogo.acabou()) {
                Jogo antes = jogo.copia();
                String n = jogo.vezSeguinte(jogo::jogarDado);
                if (n.isEmpty()) continue;
                int i = jogo.quem(n);
                Casa casa = antes.casa(i);
                if (antes.chao.em(casa.x(), casa.y()) != ',' || antes.tipoDe(i).voa()) continue;
                assertEquals(casa, jogo.casa(i), n + ", semente " + semente + ", rodada " + jogo.rodada);
            }
        }
    }

    @Test
    void ninguemFereAMarianaEElaNaoFereNinguem() throws Exception {
        for (int semente = 1; semente <= 100; semente++) {
            Diario diario = new Diario(linha -> { });
            Jogo jogo = sala(semente, diario);
            jogo.batalha(30);
            assertEquals(10, jogo.vida.get(jogo.quem("Mariana")));
            assertFalse(diario.linhas.stream().anyMatch(l -> l.startsWith("Mariana") && l.contains(" de dano")));
        }
    }

    @Test
    void aBatalhaDaSalaSeGravaESeReve(@TempDir Path pasta) throws Exception {
        Partida partida = Partida.abrir("sala-13", 3);
        while (!partida.acabou()) partida.rodada();
        Path gravacao = pasta.resolve("batalha.jogadas");
        partida.gravar(gravacao);
        Partida revista = Partida.rever("sala-13", gravacao);
        while (!revista.vez().isEmpty() || !revista.acabou()) { }
        assertEquals(partida.diario(), revista.diario());
    }

    @Test
    void ninguemComecaNaParede() throws Exception {
        Jogo jogo = sala(3, new Diario(linha -> { }));
        for (int i = 0; i < jogo.nome.size(); i++) {
            assertFalse(jogo.chao.fechado(jogo.x.get(i), jogo.y.get(i)), jogo.nome.get(i));
        }
    }
}
