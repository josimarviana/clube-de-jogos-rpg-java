package arena;

import arena.juiz.Juiz;
import arena.juiz.LanceXadrez;
import arena.juiz.PartidaJulgada;
import java.util.List;
import java.util.ServiceLoader;

/** O xadrez mora aqui dentro: é Java, e vem no mesmo .jar que a Arena usa desde o livro 4. */
public final class ArbitroDeXadrez implements Arbitro {
    private final Juiz juiz = ServiceLoader.load(Juiz.class).stream().map(ServiceLoader.Provider::get)
            .filter(j -> j.jogo().equals("xadrez")).findFirst().orElseThrow();

    @Override public Parecer conferir(Pergunta pergunta) {
        PartidaJulgada partida = juiz.nova("padrao", "padrao", 0, 2);
        for (String antes : pergunta.mesa().isEmpty() ? List.<String>of() : List.of(pergunta.mesa().split(" ")))
            if (!(tentar(partida, antes) instanceof Parecer.Vale))
                return new Parecer.NaoEntendeu("a história não fecha: " + antes);
        return tentar(partida, pergunta.jogada());
    }

    private static Parecer tentar(PartidaJulgada partida, String texto) {
        if (!texto.matches("[a-h][1-8][a-h][1-8]")) return new Parecer.NaoEntendeu("não é um lance: " + texto);
        LanceXadrez lance = new LanceXadrez(texto.substring(0, 2), texto.substring(2));
        if (!partida.ehLegal(partida.vez(), lance)) return new Parecer.NaoVale("não vale: " + texto);
        partida.jogar(partida.vez(), lance);
        if (partida.situacao().terminou()) return new Parecer.Vale("acabou");
        return new Parecer.Vale(partida.vez() == 0 ? "brancas" : "pretas");
    }
}
