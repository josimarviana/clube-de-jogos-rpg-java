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

    String quem() { return quem; }

    List<Integer> numeros() { return numeros; }
}
