package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Aula 11: da página da campanha para a árvore. */
class EsquadroesTest {

    /** Dois heróis e quatro guardiões: L1 e L2 leves, um barro e um solto. */
    static Jogo mesa() {
        Jogo jogo = new Jogo((menor, maior) -> menor);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("maga", "Carla", 1, 2);
        jogo.adicionar("lasca", "L1", 5, 1);
        jogo.adicionar("lasca", "L2", 6, 1);
        jogo.adicionar("barro", "B1", 5, 3);
        jogo.adicionar("cascalho", "C1", 8, 3);
        return jogo;
    }

    static Jogo comEsquadrao() {
        Jogo jogo = mesa();
        jogo.formarGrupo("Batedores", "L1, L2");
        jogo.formarGrupo("Esquadrão", "Batedores, B1");
        return jogo;
    }

    static String recusa(String... linhas) {
        try {
            Path arquivo = Files.createTempFile("campanha", ".txt");
            Files.write(arquivo, List.of(linhas));
            var erro = assertThrows(IllegalArgumentException.class, () -> new Jogo((a, b) -> a).carregarCampanha(arquivo));
            Files.delete(arquivo);
            return erro.getMessage().replaceFirst("^campanha\\d*\\.txt", "campanha");
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    // ---- casos normais
    @Test
    void aPaginaFormaAArvore(@TempDir Path pasta) throws Exception {
        Path arquivo = pasta.resolve("campanha.txt");
        Files.writeString(arquivo, "lasca;L1;1;1\nlasca;L2;2;1\nbarro;B1;3;1\ngrupo;Batedores;L1, L2\ngrupo;Esquadrão;Batedores, B1\n");
        Jogo jogo = new Jogo((menor, maior) -> menor);
        jogo.carregarCampanha(arquivo);
        assertEquals("""
                Esquadrão: 3 de pé, vida 24
                  Batedores: 2 de pé, vida 10
                    L1: 1 de pé, vida 5
                    L2: 1 de pé, vida 5
                  B1: 1 de pé, vida 14""", jogo.tela.arvore(jogo.esquadroes.todos().get(0)));
    }

    @Test
    void oGrupoQueEntraEmOutroDeixaDeSerRaiz() {
        assertEquals(List.of("Esquadrão"), comEsquadrao().esquadroes.todos().stream().map(Parte::nome).toList());
    }

    @Test
    void deQualquerAndarSeChegaAoEsquadraoInteiro() {
        Jogo jogo = comEsquadrao();
        for (int i : new int[] {2, 3, 4}) assertEquals("Esquadrão", jogo.esquadraoDe(i).nome());
    }

    // ---- casos de limite
    @Test
    void quemAndaSozinhoEhUmEsquadraoDeUm() {
        assertEquals(new Um(5, "C1"), comEsquadrao().esquadraoDe(5));
        assertEquals("C1: 1 de pé, vida 8", comEsquadrao().tela.linha(comEsquadrao().esquadraoDe(5)));
    }

    @Test
    void quemCaiuNaoContaENaoDeve() {
        Jogo jogo = comEsquadrao();
        jogo.vida.set(2, -4);
        assertEquals("Esquadrão: 2 de pé, vida 19", jogo.tela.linha(jogo.esquadraoDe(2)));
    }

    @Test
    void osPedacosDoBarroFicamNoLugarDele() {
        Jogo jogo = comEsquadrao();
        Marca giz = new Marca(jogo);
        jogo.vida.set(4, 0);
        JogoTest.capturar(() -> jogo.tipoDe(4).aoCair(new QuedaNaMesa(jogo, 4)));
        assertEquals(List.of(2, 3, 6, 7), ParteTest.pessoas(jogo.esquadraoDe(6)));
        assertEquals("pedaços de B1", ((Grupo) jogo.esquadraoDe(6)).partes().get(1).nome());
        assertEquals(List.of(2, 3, 4), ParteTest.pessoas(giz.voltar().esquadraoDe(4)), "o giz guarda a árvore antiga");
    }

    @Test
    void semGrupoNaPaginaATelaNaoMuda() throws Exception {
        String texto = JogoTest.capturar(() -> { try { SetimaSalaTest.sala(5).batalha(1); } catch (Exception e) { throw new RuntimeException(e); } });
        assertTrue(!texto.contains(" de pé, vida "), texto);
    }

    // ---- casos inválidos
    @Test
    void quemNaoExisteDizALinha() {
        assertEquals("campanha, linha 2: ninguém se chama L9", recusa("lasca;L1;1;1", "grupo;G;L1, L9"));
    }

    @Test
    void ninguemEstaEmDoisGrupos() {
        assertEquals("campanha, linha 4: L1 já está em outro grupo",
                recusa("lasca;L1;1;1", "lasca;L2;2;1", "grupo;A;L1", "grupo;B;L1, L2"));
        assertEquals("campanha, linha 5: A já está em outro grupo",
                recusa("lasca;L1;1;1", "lasca;L2;2;1", "grupo;A;L1", "grupo;B;A", "grupo;C;A, L2"));
        assertEquals("campanha, linha 2: L1 aparece duas vezes em A", recusa("lasca;L1;1;1", "grupo;A;L1, L1"));
    }

    @Test
    void oGrupoNaoCabeNeleMesmo() {
        assertEquals("campanha, linha 2: ninguém se chama A", recusa("lasca;L1;1;1", "grupo;A;L1, A"));
    }

    @Test
    void nomeRepetidoENomeDePessoa() {
        assertEquals("campanha, linha 4: nome repetido: A", recusa("lasca;L1;1;1", "lasca;L2;2;1", "grupo;A;L1", "grupo;A;L2"));
        assertEquals("campanha, linha 2: nome repetido: L1", recusa("lasca;L1;1;1", "grupo;L1;L1"));
    }

    @Test
    void grupoVazioEGrupoMisturado() {
        assertEquals("campanha, linha 1: grupo vazio: A", recusa("grupo;A"));
        assertEquals("campanha, linha 3: A mistura heróis e guardiões", recusa("lasca;L1;1;1", "maga;Carla;2;1", "grupo;A;L1, Carla"));
    }
}
