package rpg;

import java.util.ArrayDeque;
import java.util.Deque;

/** Dublê do dado: devolve os números combinados, na ordem. Reclama se o jogo pedir outro golpe. */
class DadoCombinado implements Dado {
    private final Deque<Integer> numeros = new ArrayDeque<>();

    DadoCombinado(int... numeros) {
        for (int n : numeros) this.numeros.add(n);
    }

    @Override public int entre(int menor, int maior) {
        if (numeros.isEmpty()) {
            throw new AssertionError("o jogo pediu mais um número, de " + menor + " a " + maior);
        }
        int n = numeros.remove();
        if (n < menor || n > maior) {
            throw new AssertionError("combinado " + n + ", mas o jogo pediu de " + menor + " a " + maior);
        }
        return n;
    }

    int sobraram() { return numeros.size(); }
}
