package rpg;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** A ordem das salas e o que se lê entre uma e outra. Não sabe onde o grupo está: pergunta aos fatos. */
public final class Enredo {
    /** O que se lê, e a sala que se joga depois. */
    public record Pagina(String ato, List<String> falas, String sala) {}

    /** A última cena não tem batalha: tem a rua. */
    public record Fim(String ato, List<String> falas, List<Quadro.Casa> rua) {}

    private final List<Pagina> paginas;
    private final Fim fim;

    private Enredo(List<Pagina> paginas, Fim fim) {
        this.paginas = List.copyOf(paginas);
        this.fim = fim;
    }

    /** Lê tudo antes de o jogo começar: a sala que falta aparece agora, e não depois de três noites. */
    public static Enredo doCaderno(Caderno caderno) {
        List<String> linhas = caderno.exigir("", "enredo.txt");
        List<Pagina> paginas = new ArrayList<>();
        List<String> falas = new ArrayList<>();
        Fim fim = null;
        String ato = "";
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            try {
                if (fim != null) throw new IllegalArgumentException("a rua é a última cena");
                if (linha.startsWith("> ")) {
                    falas.add(linha.substring(2));
                    continue;
                }
                String[] c = linha.split(";", -1);
                if (c.length != 2) throw new IllegalArgumentException("esperava ato;nome, sala;pasta ou rua;pasta");
                switch (c[0]) {
                    case "ato" -> ato = c[1];
                    case "sala" -> paginas.add(pagina(caderno, ato, falas, c[1], paginas));
                    case "rua" -> fim = new Fim(ato, List.copyOf(falas), rua(caderno, c[1]));
                    default -> throw new IllegalArgumentException("não conheço a palavra \"" + c[0] + "\"");
                }
                if (!c[0].equals("ato")) falas.clear();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("enredo.txt, linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
        if (paginas.isEmpty() || fim == null) throw new IllegalArgumentException("enredo.txt: falta uma sala ou a rua do fim");
        return new Enredo(paginas, fim);
    }

    private static Pagina pagina(Caderno caderno, String ato, List<String> falas, String sala, List<Pagina> antes) {
        caderno.exigir(sala, "campanha.txt");
        if (antes.stream().anyMatch(p -> p.sala().equals(sala))) throw new IllegalArgumentException("sala repetida: " + sala);
        return new Pagina(ato, List.copyOf(falas), sala);
    }

    /** As casas com o cofre vazio: o que continuar aceso não depende do ouro. */
    private static List<Quadro.Casa> rua(Caderno caderno, String pasta) {
        return Arraial.ler(caderno.exigir(pasta, "arraial.txt")).casas(new Noite(0, 0));
    }

    /** A primeira sala que ainda não foi vencida, ou nada, se a campanha acabou. */
    public Optional<Pagina> proxima(Situacao agora) {
        return paginas.stream().filter(p -> !agora.vencidas().contains(p.sala())).findFirst();
    }

    public List<String> salas() { return paginas.stream().map(Pagina::sala).toList(); }

    public Fim fim() { return fim; }
}
