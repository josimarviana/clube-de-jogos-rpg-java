package tela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.Cronicas;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rpg.Fato;
import rpg.Partida;
import rpg.Situacao;

/** A história contada a partir dos fatos, e a batalha que entra na crônica. */
class CronicaTest {
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    final PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    String ultimaLinha() {
        List<String> linhas = bytes.toString(StandardCharsets.UTF_8).lines().toList();
        return linhas.get(linhas.size() - 1);
    }

    static List<Fato> jogar(String sala, long semente) {
        Partida partida = Partida.abrir(PainelTest.CADERNO, sala, semente);
        while (!partida.acabou()) partida.rodada();
        return partida.fatos();
    }

    // ---- caso normal
    @Test
    void aSala3InteiraEmDezLinhas() {
        assertEquals("""
                == sala-3
                "A porta range. Ninguém passou por ela."
                Desceram Ana e Carla.
                Carla derrubou G2 com magia, na rodada 2.
                Carla derrubou G1 com magia, na rodada 3.
                Ana derrubou F1 com espada, na rodada 9.
                O morro tremeu.
                Ana derrubou F2 com espada, na rodada 10.
                O morro tremeu.
                Ana caiu sem que ninguém encostasse: pedra do teto, na rodada 10.
                A sala ficou com os heróis.""", String.join("\n", Cronica.contar(jogar("sala-3", 5))));
    }

    @Test
    void aNoiteEscuraEOCuidadoEntramNaHistoria() {
        List<String> historia = Cronica.contar(jogar("sala-14", 14));
        assertTrue(historia.contains("Na rodada 12, o arraial ficou sem ouro para as lamparinas."), historia.toString());
        assertTrue(historia.contains("Raizeira cuidou de Vaqueira."), historia.toString());
        assertEquals("A sala ficou com os heróis.", historia.get(historia.size() - 1));
    }

    @Test
    void aCartaSaiInteira() {
        List<String> historia = Cronica.contar(jogar("", 7));
        assertEquals(List.of("== a entrada da mina", "\"Desçam a mina.\"", "\"Não procurem ladrão.\"",
                "\"O ouro está no fim, e o morro está cansado.\"", "\"Olhem a água, o campo e a estrada.\"", "\"Ainda dá tempo.\"",
                "Desceram Ana e Carla."), historia.subList(0, 7));
    }

    // ---- no limite
    @Test
    void duasSalasUmaLinhaEmBrancoEntreElas() {
        List<Fato> campanha = new ArrayList<>(jogar("sala-3", 5));
        campanha.addAll(jogar("sala-14", 6));
        List<String> historia = Cronica.contar(campanha);
        assertEquals("== sala-14", historia.get(historia.indexOf("") + 1));
        assertEquals("O grupo caiu.", historia.get(historia.size() - 1));
        assertEquals("Até aqui: vencidas sala-3; ouro no cofre: " + Situacao.de(campanha).ouro(), Cronica.ateAqui(Situacao.de(campanha)));
    }

    @Test
    void semFatosNaoHaHistoria() {
        assertEquals(List.of(), Cronica.contar(List.of()));
        assertEquals("Até aqui: nenhuma sala vencida; ouro no cofre: 0", Cronica.ateAqui(Situacao.de(List.of())));
    }

    @Test
    void quemDesceSozinhoVaiNoSingular() {
        assertEquals(List.of("== sala-2", "Desceu Ana."), Cronica.contar(List.of(new Fato.AbriuSala("sala-2", 100),
                new Fato.Chegou("Ana", true, 30), new Fato.Chegou("G1", false, 12), new Fato.ComecouRodada(1, 99), new Fato.ComecouRodada(2, 98))));
    }

    // ---- guardar, no painel
    @Test
    void aBatalhaQueAcabouEntraUmaVezSo(@TempDir Path pasta) throws IOException {
        Path arquivo = pasta.resolve("c.fatos");
        Partida partida = Partida.abrir(PainelTest.CADERNO, "sala-3", 5);
        Painel painel = new Painel(partida, saida);
        painel.jogar(new Scanner(PainelTest.ATE_O_FIM));
        painel.guardar(arquivo);
        assertEquals("a batalha entrou na crônica", ultimaLinha());
        painel.guardar(arquivo);
        assertEquals("esta batalha já está na crônica", ultimaLinha());
        assertEquals(partida.fatos(), Cronicas.ler(arquivo));
    }

    // ---- entrada inválida
    @Test
    void aBatalhaNoMeioNaoEntra(@TempDir Path pasta) throws IOException {
        Painel painel = new Painel(Partida.abrir(PainelTest.CADERNO, "sala-3", 5), saida);
        painel.jogar(new Scanner("\n"));
        painel.guardar(pasta.resolve("c.fatos"));
        assertEquals("a batalha ainda não acabou", ultimaLinha());
        assertFalse(Files.exists(pasta.resolve("c.fatos")));
    }

    @Test
    void aPastaQueNaoExisteAvisaENaoMarcaComoGuardada(@TempDir Path pasta) throws IOException {
        Painel painel = new Painel(Partida.abrir(PainelTest.CADERNO, "sala-3", 5), saida);
        painel.jogar(new Scanner(PainelTest.ATE_O_FIM));
        painel.guardar(pasta.resolve("nada/c.fatos"));
        assertTrue(ultimaLinha().startsWith("não deu para guardar: "), ultimaLinha());
        painel.guardar(pasta.resolve("c.fatos"));
        assertEquals("a batalha entrou na crônica", ultimaLinha());
    }
}
