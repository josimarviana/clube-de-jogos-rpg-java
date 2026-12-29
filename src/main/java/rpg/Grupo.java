package rpg;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;

/** Um grupo de partes, e cada parte pode ser outro grupo. Ele só repassa e junta as respostas. */
record Grupo(String nome, List<Parte> partes) implements Parte {
    Grupo {
        if (partes.isEmpty()) throw new IllegalArgumentException("grupo vazio: " + nome);
        partes = List.copyOf(partes);   // ninguém muda a lista por fora
    }

    @Override public int soma(IntUnaryOperator conta) {
        int total = 0;
        for (Parte parte : partes) total += parte.soma(conta);
        return total;
    }

    @Override public void cada(IntConsumer acao) {
        for (Parte parte : partes) parte.cada(acao);
    }

    @Override public boolean tem(int quem) {
        for (Parte parte : partes) if (parte.tem(quem)) return true;
        return false;
    }

    @Override public Parte achar(String outro) {
        if (outro.equals(nome)) return this;
        for (Parte parte : partes) {
            Parte achada = parte.achar(outro);
            if (achada != null) return achada;
        }
        return null;
    }

    @Override public Parte trocar(int quem, Parte outra) {
        if (!tem(quem)) return this;
        List<Parte> novas = new ArrayList<>();
        for (Parte parte : partes) novas.add(parte.trocar(quem, outra));
        return new Grupo(nome, novas);
    }

    @Override public List<String> linhas(Function<Parte, String> texto) {
        List<String> linhas = new ArrayList<>();
        linhas.add(texto.apply(this));
        for (Parte parte : partes) {
            for (String linha : parte.linhas(texto)) linhas.add("  " + linha);
        }
        return linhas;
    }
}
