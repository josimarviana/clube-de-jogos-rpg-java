package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LinhaTest {
    @Test
    void oPedidoTemCincoCampos() {
        assertEquals("1;7;damas;;22-18", Linha.pedido(7, new Pergunta("damas", "", "22-18")));
    }

    @Test
    void oQueQuebrariaALinhaNaoPassa() {
        for (String ruim : new String[] {"22;18", "22-18\n1;8;damas;;21-17", "22-18\r"}) {
            assertThrows(IllegalArgumentException.class, () -> Linha.pedido(1, new Pergunta("damas", "", ruim)));
            assertThrows(IllegalArgumentException.class, () -> Linha.pedido(1, new Pergunta("damas", ruim, "22-18")));
            assertThrows(IllegalArgumentException.class, () -> Linha.pedido(1, new Pergunta(ruim, "", "22-18")));
        }
    }

    @Test
    void aRespostaDeOutraPerguntaNaoServe() {
        assertEquals(new Parecer.SemResposta("veio a resposta de outra pergunta: 1;6;sim;pretas"), Linha.resposta(7, "1;6;sim;pretas"));
    }

    @Test
    void respostaEstranhaNaoViraSimNemNao() {
        for (String linha : new String[] {"", "sim", "1;7;sim", "1;7;sim;a;b", "2;7;sim;pretas", "1;7;talvez;", "1;7;SIM;pretas", "1;7;nao;x"})
            assertInstanceOf(Parecer.SemResposta.class, Linha.resposta(7, linha), linha);
    }
}
