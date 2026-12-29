package rpg;

import java.util.List;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;

/** Uma pessoa ou um grupo. Quem pergunta não precisa saber qual dos dois. */
interface Parte {
    String nome();

    /** Soma a conta de cada pessoa que há aqui. */
    int soma(IntUnaryOperator conta);

    /** Passa por cada pessoa, na ordem da página. */
    void cada(IntConsumer acao);

    boolean tem(int quem);

    /** A parte com este nome, em qualquer andar, ou null. */
    Parte achar(String nome);

    /** A mesma árvore com outra parte no lugar dessa pessoa. A antiga continua como era. */
    Parte trocar(int quem, Parte outra);

    /** Uma linha para cada parte, com dois espaços a mais em cada andar. */
    List<String> linhas(Function<Parte, String> texto);
}
