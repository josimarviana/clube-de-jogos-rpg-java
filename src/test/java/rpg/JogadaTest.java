package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Aula 15: a vez de alguém num objeto, com os números do dado. Sem partida, só a mesa. */
class JogadaTest {
    /** A Ana do lado do goblin, e a Carla longe: a primeira vez é da Ana, que joga um dado só. */
    static Jogo mesa(Dado dado) {
        Jogo jogo = Mesas.nova(dado, new Cofre(Cofre.CHEIO), new Diario(linha -> { }));
        jogo.chao = new ChaoDeTexto(List.of("#######", "#.....#", "#.....#", "#######"));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 2, 1);
        jogo.adicionar("maga", "Carla", 1, 2);
        return jogo;
    }

    static String foto(Jogo jogo) {
        return jogo.diario.linhas + " " + jogo.vida + " " + jogo.x + " " + jogo.y + " " + jogo.estado
                + " " + jogo.rodada + " " + jogo.proxima + " " + jogo.cofre.ouro();
    }

    // ---- caso normal
    @Test
    void aJogadaNovaAnotaOsNumerosDoDado() {
        Jogo jogo = mesa(new DadoCombinado(7));
        Jogada jogada = Jogada.nova(jogo, new DadoCombinado(7));
        assertEquals("Ana", jogada.quem());
        assertEquals(List.of(7), jogada.numeros());
        assertEquals(12 - 7, jogo.vida.get(1));
    }

    @Test
    void desfeitaEFeitaDeNovoDaAMesmaMesa() {
        Jogo jogo = mesa(new DadoCombinado());
        String antes = foto(jogo);
        Jogada jogada = Jogada.nova(jogo, new DadoCombinado(4));
        String depois = foto(jogo);
        Jogo voltou = jogada.desfazer();
        assertEquals(antes, foto(voltou));
        jogada.fazer(voltou);
        assertEquals(depois, foto(voltou));
    }

    @Test
    void desfazerDuasVezesDaDuasMesasSeparadas() {
        Jogo jogo = mesa(new DadoCombinado());
        Jogada jogada = Jogada.nova(jogo, new DadoCombinado(4));
        Jogo uma = jogada.desfazer();
        Jogo outra = jogada.desfazer();
        jogada.fazer(uma);
        assertEquals(12, outra.vida.get(1));   // a outra continua como era antes
    }

    // ---- casos de limite
    @Test
    void quemNaoJogaODadoFicaComAJogadaVazia() {
        Jogo jogo = mesa(new DadoCombinado());
        jogo.estado.set(0, new Atordoado(new Pronto()));
        Jogada jogada = Jogada.nova(jogo, new DadoCombinado());
        assertEquals("Ana", jogada.quem());
        assertEquals(List.of(), jogada.numeros());
    }

    @Test
    void aPrimeiraVezDaRodadaLevaAsLamparinas() {
        Jogo jogo = mesa(new DadoCombinado());
        int ouro = jogo.cofre.ouro();
        Jogada jogada = Jogada.nova(jogo, new DadoCombinado(4));
        assertEquals(ouro - 1, jogo.cofre.ouro());
        assertEquals(1, jogo.rodada);
        Jogo voltou = jogada.desfazer();
        assertEquals(ouro, voltou.cofre.ouro());
        assertEquals(0, voltou.rodada);
    }

    @Test
    void aVezSeguinteSegueAOrdemDaListaEFechaARodada() {
        Jogo jogo = mesa(new DadoCombinado(4, 4, 6));
        assertEquals("Ana", jogo.vezSeguinte((menor, maior) -> 4));
        assertEquals(1, jogo.proxima);
        assertEquals("G1", jogo.vezSeguinte((menor, maior) -> 4));
        assertEquals("Carla", jogo.vezSeguinte((menor, maior) -> 6));
        assertEquals(0, jogo.proxima);   // a rodada fechou
        assertEquals(1, jogo.rodada);
    }

    // ---- casos inválidos
    @Test
    void aJogadaDeOutraPessoaNaoServe() {
        Jogo jogo = mesa(new DadoCombinado());
        var erro = assertThrows(IllegalStateException.class, () -> new Jogada("Carla", List.of(5)).fazer(jogo));
        assertEquals("a vez era de Ana, e a jogada é de Carla", erro.getMessage());
    }

    @Test
    void umNumeroQueODadoNaoDa() {
        Jogo jogo = mesa(new DadoCombinado());
        var erro = assertThrows(IllegalStateException.class, () -> new Jogada("Ana", List.of(99)).fazer(jogo));
        assertEquals("a jogada de Ana tem 99 onde o dado vai de 4 a 9", erro.getMessage());
    }

    @Test
    void numerosDeMenosOuDeMais() {
        var falta = assertThrows(IllegalStateException.class, () -> new Jogada("Ana", List.of()).fazer(mesa(new DadoCombinado())));
        assertEquals("a jogada de Ana pediu mais números do que tem", falta.getMessage());
        var sobra = assertThrows(IllegalStateException.class, () -> new Jogada("Ana", List.of(5, 5)).fazer(mesa(new DadoCombinado())));
        assertEquals("sobraram números na jogada de Ana", sobra.getMessage());
    }

    @Test
    void naoSeDesfazOQueNaoFoiFeito() {
        var erro = assertThrows(IllegalStateException.class, () -> new Jogada("Ana", List.of(5)).desfazer());
        assertEquals("a jogada de Ana ainda não foi feita", erro.getMessage());
    }
}
