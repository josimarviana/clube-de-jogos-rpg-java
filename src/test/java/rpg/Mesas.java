package rpg;

import arquivos.CadernoEmPasta;
import java.nio.file.Path;

/** O que quase todo teste pede: o caderno da Carla, já lido, e uma mesa que escreve no terminal. */
final class Mesas {
    static final Caderno CADERNO = new CadernoEmPasta(Path.of("campanha"));
    static final Tipos TIPOS = Tipos.doCaderno(CADERNO);
    static final Danos DANOS = Danos.doCaderno(CADERNO);

    private Mesas() { }

    static Jogo nova(Dado dado) { return nova(dado, new Cofre(Cofre.CHEIO)); }

    static Jogo nova(Dado dado, Cofre cofre) { return nova(dado, cofre, falante()); }

    static Jogo nova(Dado dado, Cofre cofre, Diario diario) { return new Jogo(CADERNO, dado, cofre, diario); }

    /** Mostra cada linha no terminal, como o jogo do protótipo. */
    static Diario falante() { return new Diario(linha -> System.out.println(linha)); }
}
