package rpg;

import java.util.List;
import java.util.stream.Stream;

/** Os heróis das Crônicas, da página 6 do caderno da Carla. Cada método começa uma montagem nova. */
class Oficios {
    private Oficios() {}

    static Heroi.Montagem guerreiro() {
        return Heroi.montar("guerreiro").vida(30).arma("espada", 4, 9).empurraCom(9).comFogo(2);
    }

    static Heroi.Montagem maga() {
        return Heroi.montar("maga").vida(18).arma("magia", 3, 10).elemento(Elemento.MAGIA).alcance(Heroi.O_MAPA_INTEIRO);
    }

    static Heroi.Montagem vaqueira() {
        return Heroi.montar("vaqueira").vida(26).passo(3).arma("laço", 3, 7).alcance(3).puxa();
    }

    static Heroi.Montagem tropeiro() {
        return Heroi.montar("tropeiro").vida(28).arma("facão", 4, 8).traz("poção");
    }

    static Heroi.Montagem ferreira() {
        return Heroi.montar("ferreira").vida(30).passo(1).arma("martelo", 5, 10).desarma();
    }

    static Heroi.Montagem faiscadora() {
        return Heroi.montar("faiscadora").vida(20).arma("bateia", 3, 6).naAgua(4);
    }

    static Heroi.Montagem raizeira() {
        return Heroi.montar("raizeira").vida(20).arma("cajado", 2, 5).alcance(2).cura(6);
    }

    static List<Heroi> todos() {
        return Stream.of(guerreiro(), maga(), vaqueira(), tropeiro(), ferreira(), faiscadora(), raizeira())
                .map(Heroi.Montagem::pronto).toList();
    }
}
