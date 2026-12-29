package rpg;

import java.util.List;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;

/** A ponta da árvore: uma pessoa da mesa, pelo número dela nas listas. */
record Um(int quem, String nome) implements Parte {
    @Override public int soma(IntUnaryOperator conta) { return conta.applyAsInt(quem); }

    @Override public void cada(IntConsumer acao) { acao.accept(quem); }

    @Override public boolean tem(int outro) { return outro == quem; }

    @Override public Parte achar(String outro) { return outro.equals(nome) ? this : null; }

    @Override public Parte trocar(int sai, Parte outra) { return sai == quem ? outra : this; }

    @Override public List<String> linhas(Function<Parte, String> texto) { return List.of(texto.apply(this)); }
}
