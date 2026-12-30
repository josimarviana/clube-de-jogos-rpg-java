package rpg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A vez de alguém, guardada num objeto: quem jogou e os números que o dado deu, na ordem.
 * Como a comanda da cantina, dá para guardar numa lista, desfazer, fazer de novo igual e gravar.
 */
final class Jogada {
    private final String quem;
    private final List<Integer> numeros;
    private Jogo antes;   // a mesa de antes da última vez que esta jogada foi feita

    Jogada(String quem, List<Integer> numeros) {
        this.quem = quem;
        this.numeros = List.copyOf(numeros);
    }

    /** A próxima vez da mesa, com o dado de verdade. Cada número que ele dá fica anotado na jogada. */
    static Jogada nova(Jogo mesa, Dado dado) {
        Jogo antes = mesa.copia();
        List<Integer> anotados = new ArrayList<>();
        String quem = mesa.vezSeguinte((menor, maior) -> {
            int n = dado.entre(menor, maior);
            anotados.add(n);
            return n;
        });
        Jogada jogada = new Jogada(quem, anotados);
        jogada.antes = antes;
        return jogada;
    }

    /** A mesma vez, de novo, igual: com os números anotados, e não com o dado. */
    void fazer(Jogo mesa) {
        Jogo copia = mesa.copia();
        Iterator<Integer> fita = numeros.iterator();
        String jogou = mesa.vezSeguinte((menor, maior) -> {
            if (!fita.hasNext()) throw new IllegalStateException("a jogada de " + quem + " pediu mais números do que tem");
            int n = fita.next();
            if (n < menor || n > maior) {
                throw new IllegalStateException("a jogada de " + quem + " tem " + n + " onde o dado vai de " + menor + " a " + maior);
            }
            return n;
        });
        if (!jogou.equals(quem)) throw new IllegalStateException("a vez era de " + jogou + ", e a jogada é de " + quem);
        if (fita.hasNext()) throw new IllegalStateException("sobraram números na jogada de " + quem);
        antes = copia;
    }

    /** A mesa como estava antes desta vez. */
    Jogo desfazer() {
        if (antes == null) throw new IllegalStateException("a jogada de " + quem + " ainda não foi feita");
        return antes.copia();
    }

    /** Uma linha para o arquivo: quem jogou e os números, como "Vaqueira;3,1". Quem não jogou o dado fica com "Vaqueira;". */
    String linha() {
        StringBuilder s = new StringBuilder(quem).append(';');
        for (int n = 0; n < numeros.size(); n++) s.append(n == 0 ? "" : ",").append(numeros.get(n));
        return s.toString();
    }

    /** O contrário de linha(). */
    static Jogada daLinha(String linha) {
        int ponto = linha.indexOf(';');
        if (ponto <= 0) throw new IllegalArgumentException("a jogada precisa de quem e dos números: " + linha);
        List<Integer> numeros = new ArrayList<>();
        String resto = linha.substring(ponto + 1).strip();
        try {
            if (!resto.isEmpty()) for (String n : resto.split(",")) numeros.add(Integer.parseInt(n.strip()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("número que não é número: " + resto);
        }
        return new Jogada(linha.substring(0, ponto).strip(), numeros);
    }

    String quem() { return quem; }

    List<Integer> numeros() { return numeros; }
}
