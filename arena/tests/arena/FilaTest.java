package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/** O que toda fila promete, more ela onde morar. Uma implementação nova estende esta classe e herda os testes. */
abstract class FilaTest {
    static final Mensagem UM = new Mensagem("sexta/mesa-1/fim", "Ana e Carla"), DOIS = new Mensagem("sexta/mesa-2/fim", "João e Zé");

    abstract Fila nova();

    @Test
    void saiNaOrdemEmQueEntrou() {
        try (Fila fila = nova()) {
            assertEquals(Optional.empty(), fila.proxima());
            fila.guardar(UM);
            fila.guardar(DOIS);
            assertEquals(2, fila.tamanho());
            assertEquals(Optional.of(UM), fila.proxima());
            fila.confirmar(UM);
            assertEquals(Optional.of(DOIS), fila.proxima());
            fila.confirmar(DOIS);
            assertEquals(Optional.empty(), fila.proxima());
            assertEquals(0, fila.tamanho());
        }
    }

    @Test
    void semConfirmarEAMesma() {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            for (int vez = 0; vez < 3; vez++) assertEquals(Optional.of(UM), fila.proxima());
            assertEquals(1, fila.tamanho());
        }
    }

    /** A fila não descobre repetidas. Quem recebe é que sabe. */
    @Test
    void aMesmaMensagemEntraDuasVezes() {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            fila.guardar(UM);
            fila.confirmar(UM);
            assertEquals(Optional.of(UM), fila.proxima());
        }
    }

    @Test
    void soSeConfirmaAProxima() {
        try (Fila fila = nova()) {
            assertThrows(IllegalStateException.class, () -> fila.confirmar(UM));
            fila.guardar(UM);
            fila.guardar(DOIS);
            assertThrows(IllegalStateException.class, () -> fila.confirmar(DOIS));
            assertEquals(2, fila.tamanho());
        }
    }

    @Test
    void mensagemQueNaoCabeNumaLinha() {
        for (String ruim : new String[] {"a;b", "a\nb", "a\rb"}) {
            assertThrows(IllegalArgumentException.class, () -> new Mensagem(ruim, "Ana"));
            assertThrows(IllegalArgumentException.class, () -> new Mensagem("1", ruim));
        }
        assertThrows(IllegalArgumentException.class, () -> new Mensagem(" ", "Ana"));
    }
}
