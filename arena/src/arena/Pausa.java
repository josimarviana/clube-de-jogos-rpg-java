package arena;

import java.time.Duration;

/** Esperar também é uma porta: os testes trocam o relógio por uma lista, e ninguém dorme. */
@FunctionalInterface
public interface Pausa {
    void de(Duration quanto);

    Pausa DE_VERDADE = quanto -> {
        try { Thread.sleep(quanto); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    };
}
