package rpg;

/** O que se recebe ao assinar. Fechar é parar de ouvir; fechar duas vezes não faz mal. */
public interface Assinatura extends AutoCloseable {
    @Override void close();
}
