package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Cada jeito sozinho: sem mesa, sem mapa e sem dado, só com o que ele enxerga. */
class JeitoTest {
    /** Dublê do olhar: responde o que o teste combinou. */
    record OlharCombinado(Casa eu, boolean malFerido, List<Visto> adversarios, List<Casa> aoAlcance) implements Olhar {}

    static Olhar.Visto visto(int quem, int x, int y, int vida) { return new Olhar.Visto(quem, new Casa(x, y), vida); }

    static Olhar olhar(Casa eu, Olhar.Visto... adversarios) {
        return new OlharCombinado(eu, false, List.of(adversarios), List.of(eu));
    }

    @Test
    void cacaVaiNoMaisPerto() {
        Olhar.Visto longe = visto(0, 1, 1, 5), perto = visto(1, 4, 1, 30);
        assertEquals(Plano.atacar(perto), new Caca().decidir(olhar(new Casa(6, 1), longe, perto)));
    }

    @Test
    void cacaNoEmpateFicaComOPrimeiroDaLista() {
        Olhar.Visto a = visto(0, 4, 1, 30), b = visto(1, 8, 1, 5);
        assertEquals(Plano.atacar(a), new Caca().decidir(olhar(new Casa(6, 1), a, b)));
    }

    @Test
    void miraVaiNoMaisFracoMesmoLonge() {
        Olhar.Visto fraco = visto(0, 1, 1, 5), perto = visto(1, 4, 1, 30);
        assertEquals(Plano.atacar(fraco), new Mira().decidir(olhar(new Casa(6, 1), perto, fraco)));
    }

    @Test
    void miraNoEmpateDeVidaVaiNoMaisPerto() {
        Olhar.Visto longe = visto(0, 1, 1, 5), perto = visto(1, 4, 1, 5);
        assertEquals(Plano.atacar(perto), new Mira().decidir(olhar(new Casa(6, 1), longe, perto)));
    }

    @Test
    void fogeEscolheACasaMaisLongeDoMaisPerto() {
        Casa eu = new Casa(5, 3);
        Olhar.Visto deLado = visto(0, 4, 3, 10);
        Olhar olhar = new OlharCombinado(eu, true, List.of(deLado), List.of(eu, new Casa(5, 2), new Casa(7, 3), new Casa(6, 3)));
        assertEquals(Plano.ir(new Casa(7, 3), deLado), new Foge().decidir(olhar));
    }

    @Test
    void fogeDeTodosENaoSoDeUm() {
        Casa eu = new Casa(5, 3);
        Olhar.Visto a = visto(0, 4, 3, 10), b = visto(1, 8, 3, 10);
        // para a direita, foge do primeiro e cai em cima do segundo
        Olhar olhar = new OlharCombinado(eu, true, List.of(a, b), List.of(eu, new Casa(7, 3), new Casa(5, 1)));
        assertEquals(new Casa(5, 1), new Foge().decidir(olhar).destino());
    }

    @Test
    void encurraladoFicaEBate() {
        Olhar.Visto deLado = visto(3, 4, 3, 10);
        Plano plano = new Foge().decidir(olhar(new Casa(5, 3), deLado));
        assertEquals(new Casa(5, 3), plano.destino());
        assertEquals(3, plano.alvo());
    }

    @Test
    void ateFerirTrocaDeJeitoEVoltaDepoisDaCura() {
        Jeito medroso = new AteFerir(olhar -> Plano.ir(new Casa(1, 1)), olhar -> Plano.ir(new Casa(9, 9)));
        Casa eu = new Casa(5, 3);
        Olhar inteiro = new OlharCombinado(eu, false, List.of(), List.of(eu)), ferido = new OlharCombinado(eu, true, List.of(), List.of(eu));
        assertEquals(new Casa(1, 1), medroso.decidir(inteiro).destino());
        assertEquals(new Casa(9, 9), medroso.decidir(ferido).destino());
        assertEquals(new Casa(1, 1), medroso.decidir(inteiro).destino());
    }

    @Test
    void guardaVaiEmQuemChegaPertoDoPosto() {
        Olhar.Visto intruso = visto(0, 7, 3, 10);   // a duas casas do posto
        assertEquals(Plano.atacar(intruso), new Guarda(new Casa(9, 3)).decidir(olhar(new Casa(9, 3), intruso)));
    }

    @Test
    void guardaNaoPersegueQuemEstaATresCasasDoPosto() {
        Casa posto = new Casa(9, 3);
        Plano plano = new Guarda(posto).decidir(olhar(posto, visto(0, 6, 3, 10)));
        assertEquals(Plano.ir(posto), plano);
        assertFalse(plano.temAlvo());
    }

    @Test
    void quemContaEhOPostoENaoOLugarDoGuarda() {
        Casa posto = new Casa(9, 3);
        // o guarda foi puxado para longe: o adversário do lado dele está longe do posto
        Plano plano = new Guarda(posto).decidir(olhar(new Casa(5, 3), visto(0, 4, 3, 1)));
        assertEquals(Plano.ir(posto), plano);
    }

    @Test
    void entreDoisIntrusosOGuardaVaiNoMaisPertoDele() {
        Olhar.Visto a = visto(0, 9, 1, 10), b = visto(1, 10, 3, 10);
        assertEquals(1, new Guarda(new Casa(9, 3)).decidir(olhar(new Casa(9, 3), a, b)).alvo());
    }
}
