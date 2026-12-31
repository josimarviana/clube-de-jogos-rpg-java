package rpg;

/** Vai para a casa mais longe do adversário mais perto. Encurralado, com alguém do lado, bate. */
record Foge() implements Jeito {
    @Override public Plano decidir(Olhar olhar) {
        Casa melhor = olhar.eu();
        for (Casa casa : olhar.aoAlcance()) if (folga(casa, olhar) > folga(melhor, olhar)) melhor = casa;
        return Plano.ir(melhor, Caca.maisPerto(olhar));
    }

    /** A distância até o adversário mais perto daquela casa: quanto maior, melhor. */
    private static int folga(Casa casa, Olhar olhar) {
        return olhar.adversarios().stream().mapToInt(v -> v.casa().ate(casa)).min().orElseThrow();
    }
}
