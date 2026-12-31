package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O motor sozinho: sem pasta, sem terminal e sem janela. As páginas vêm de um caderno escrito aqui. */
class HexagonoTest {
    static List<String> ateOFim(Partida partida) {
        while (!partida.acabou()) partida.rodada();
        return partida.diario();
    }

    // ---- casos normais
    @Test
    void umaBatalhaInteiraSemArquivoNenhum() {
        Partida partida = Partida.abrir(new CadernoCombinado(), "", 7);
        List<String> diario = ateOFim(partida);
        assertTrue(partida.venceram());
        assertEquals("Boa noite.", diario.get(0));
        assertEquals("G1 caiu!", diario.get(diario.size() - 1));
    }

    /** Com as tabelas guardadas em static, a segunda campanha usaria as regras da primeira. */
    @Test
    void duasCampanhasAoMesmoTempo() {
        Partida uma = Partida.abrir(new CadernoCombinado(), "", 7);
        Partida outra = Partida.abrir(new CadernoCombinado().com("", "tipos.txt", "goblin;comum;40;2;porrete;2;5;1"), "", 7);
        assertEquals(12, uma.quadro().pessoas().get(1).vidaCheia());
        assertEquals(40, outra.quadro().pessoas().get(1).vidaCheia());
    }

    @Test
    void aTabelaDosDanosTambemEDeCadaUma() {
        List<String> tabela = new ArrayList<>(new CadernoCombinado().exigir("", "danos.txt"));
        tabela.set(1, "comum;dobro;normal;normal;normal;normal;normal");
        String[] lado = {"guerreiro;Ana;1;1", "goblin;G1;2;1"};
        Partida normal = Partida.abrir(new CadernoCombinado().com("", "campanha.txt", lado), "", 7);
        Partida dobro = Partida.abrir(new CadernoCombinado().com("", "campanha.txt", lado)
                .com("", "danos.txt", tabela.toArray(new String[0])), "", 7);
        assertEquals(2, normal.previsao("G1").menor());
        assertEquals(2 * normal.previsao("G1").menor(), dobro.previsao("G1").menor());
        assertEquals(2 * normal.previsao("G1").maior(), dobro.previsao("G1").maior());
    }

    @Test
    void aSalaTrazASuaNoite() {
        Caderno caderno = new CadernoCombinado().com("x", "mapa.txt", "....").com("x", "campanha.txt", "guerreiro;Ana;0;0", "goblin;G1;3;0")
                .com("x", "arraial.txt", "moinho;água", "igreja;ouro");
        assertEquals(List.of("moinho", "igreja"), Partida.abrir(caderno, "x", 1).quadro().casas().stream().map(Quadro.Casa::nome).toList());
        assertEquals(List.of("igreja"), Partida.abrir(caderno, "", 1).quadro().casas().stream().map(Quadro.Casa::nome).toList());
    }

    @Test
    void aBatalhaInteiraEntregaOTextoAQuemPediu() {
        List<String> tela = new ArrayList<>();
        String texto = Batalha.inteira(new CadernoCombinado(), "", 7, 1, tela::add);
        assertTrue(texto.endsWith("Boa noite.\n"), texto);
        assertTrue(tela.contains("G1 caiu!"));
        assertEquals(String.join("\n", tela) + "\nBoa noite.\n", texto);
    }

    /** A segunda tentativa começa do giz, e não de onde a primeira caiu. */
    @Test
    void quemPerdeTentaDeNovo() {
        Caderno dificil = new CadernoCombinado().com("", "tipos.txt", "goblin;comum;60;2;porrete;4;9;1");
        List<String> tela = new ArrayList<>();
        String texto = Batalha.inteira(dificil, "", 1, 3, tela::add);
        assertEquals(List.of("\n== os heróis voltam para o giz: tentativa 2", "\n== os heróis voltam para o giz: tentativa 3"),
                tela.stream().filter(l -> l.contains("tentativa")).toList());
        assertEquals(2, texto.split("RPG do clube, batalha de", -1).length);   // o texto é só o da última
    }

    @Test
    void quemVenceNaoTentaDeNovo() {
        List<String> tela = new ArrayList<>();
        Batalha.inteira(new CadernoCombinado(), "", 7, 3, tela::add);
        assertFalse(tela.stream().anyMatch(l -> l.contains("tentativa")));
    }

    // ---- casos de limite
    @Test
    void oMapaAntigoTemAPreferencia() {
        Caderno caderno = new CadernoCombinado().com("", "mapa-antigo.txt", Mesas.CADERNO.exigir("sala-9", "mapa-antigo.txt").toArray(new String[0]));
        assertEquals(MapaAntigo.class, Mapas.daSala(caderno, "").getClass());
        assertEquals(ChaoDeTexto.class, Mapas.daSala(new CadernoCombinado(), "").getClass());
    }

    @Test
    void quemMexeNasJogadasNaoMexeNaPartida() {
        Partida partida = Partida.abrir(new CadernoCombinado(), "", 7);
        partida.vez();
        try { partida.jogadas().clear(); } catch (UnsupportedOperationException e) { /* também serve */ }
        assertEquals(1, partida.jogadas().size());
    }

    // ---- casos inválidos: o que falta aparece pelo nome, antes da batalha
    @Test
    void salaQueNaoExiste() {
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.abrir(new CadernoCombinado(), "sala-99", 1));
        assertEquals("o caderno não tem a página mapa.txt da sala-99", erro.getMessage());
    }

    @Test
    void cadernoSemUmaDasPaginas() {
        for (String nome : List.of("tipos.txt", "danos.txt", "arraial.txt", "mapa.txt", "campanha.txt")) {
            var erro = assertThrows(IllegalArgumentException.class, () -> Partida.abrir(new CadernoCombinado().sem("", nome), "", 1));
            assertEquals("o caderno não tem a página " + nome, erro.getMessage());
        }
    }

    // ---- o que acende uma lamparina
    @Test
    void aAguaCabeNaLamparina() {
        Arraial rua = Arraial.ler(List.of("igreja;ouro", "sobrado;óleo", "moinho;água"));
        assertEquals(List.of(true, true, true), rua.casas(new Noite(1, 5)).stream().map(Quadro.Casa::acesa).toList());
        assertEquals(List.of(false, true, true), rua.casas(new Noite(12, 0)).stream().map(Quadro.Casa::acesa).toList());
    }

    /** O diário fala só do que o cofre sabe. Quem acende as outras é outra história. */
    @Test
    void oDiarioNaoDizMaisQueTodasSeApagam() {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-14", 14);
        List<String> diario = ateOFim(partida);
        assertTrue(diario.contains("o cofre está vazio: as lamparinas de ouro se apagam"));
        assertFalse(diario.stream().anyMatch(l -> l.contains("todas as lamparinas")));
    }
}
