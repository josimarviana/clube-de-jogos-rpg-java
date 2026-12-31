package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A décima quarta sala, a da última parede. */
class DecimaQuartaSalaTest {
    static final Path PASTA = Path.of("campanha/sala-14");

    static Jogo sala(Path campanha, long semente, Diario diario) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)), new Cofre(Cofre.CHEIO), diario);
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(campanha);
        return jogo;
    }

    /** A mesma página, com o gelo no martelo e a pedra no laço. */
    static Path trocada(Path pasta) throws Exception {
        String texto = Files.readString(PASTA.resolve("campanha.txt"))
                .replace("Vaqueira;1;4;gelo", "Vaqueira;1;4;pedra").replace("Ferreira;2;3;pedra", "Ferreira;2;3;gelo");
        return Files.writeString(pasta.resolve("campanha.txt"), texto);
    }

    static String batalha(Path campanha, long semente) {
        return Aprovacao.semRelogio(JogoTest.capturar(() -> {
            try {
                sala(campanha, semente, new Diario()).batalha(30);
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        }));
    }

    @Test
    void decimaQuartaSalaComSementeSeis() throws Exception {
        Aprovacao.confere("sala-14-semente-6", batalha(PASTA.resolve("campanha.txt"), 6));
    }

    @Test
    void comAsTemperasTrocadasDeMao(@TempDir Path pasta) throws Exception {
        String texto = batalha(trocada(pasta), 6);
        Aprovacao.confere("sala-14-trocada-semente-6", texto);
        assertTrue(texto.contains("o fogo queima G1: 8 de dano"));
        assertTrue(texto.contains("Vaqueira acerta L2 com laço de pedra: 16 de dano"));
    }

    @Test
    void trocarAsTemperasMudaASala(@TempDir Path pasta) throws Exception {
        int naPagina = 0, comATroca = 0;
        Path outra = trocada(pasta);
        for (int semente = 1; semente <= 200; semente++) {
            Jogo um = sala(PASTA.resolve("campanha.txt"), semente, new Diario(linha -> { }));
            um.batalha(30);
            if (um.venceram()) naPagina++;
            Jogo dois = sala(outra, semente, new Diario(linha -> { }));
            dois.batalha(30);
            if (dois.venceram()) comATroca++;
        }
        assertTrue(comATroca > naPagina + 20, naPagina + " e " + comATroca);
    }

    @Test
    void aBatalhaDaSalaSeGravaESeReve(@TempDir Path pasta) throws Exception {
        Partida partida = Partida.abrir("sala-14", 6);
        while (!partida.acabou()) partida.rodada();
        Path gravacao = pasta.resolve("batalha.jogadas");
        partida.gravar(gravacao);
        Partida revista = Partida.rever("sala-14", gravacao);
        while (!revista.vez().isEmpty() || !revista.acabou()) { }
        assertEquals(partida.diario(), revista.diario());
    }

    @Test
    void aFichaContaComAMateriaDoAlvo() throws Exception {
        Partida partida = Partida.abrir("sala-14", 6);
        assertEquals(List.of("gelo"), partida.quadro().pessoas().get(1).leva());
        assertEquals("laço de gelo", daVaqueiraDePerto().arma());
        assertEquals(6, daVaqueiraDePerto().menor());
        assertEquals(14, daVaqueiraDePerto().maior());
    }

    static Previsao daVaqueiraDePerto() {
        Jogo jogo = RegrasTest.mesa("######", "#....#", "######");
        jogo.adicionar("vaqueira", "Vaqueira", 1, 1);
        jogo.adicionar("granito", "P1", 3, 1);
        jogo.vestir(0, "gelo");
        return jogo.prever(0);
    }

    @Test
    void ninguemComecaNaParede() throws Exception {
        Jogo jogo = sala(PASTA.resolve("campanha.txt"), 6, new Diario(linha -> { }));
        for (int i = 0; i < jogo.nome.size(); i++) {
            assertFalse(jogo.chao.fechado(jogo.x.get(i), jogo.y.get(i)), jogo.nome.get(i));
        }
    }
}
