package arena;

import java.util.Arrays;
import java.util.List;

/** Quanto custa perguntar? A mesma pergunta de xadrez, aqui dentro e pela rede, e as dos outros dois motores. Não é teste. */
final class Medida {
    private static final int AQUECER = 3000, VEZES = 3000;

    private Medida() {}

    public static void main(String[] args) throws Exception {
        String java = ProcessHandle.current().info().command().orElse("java");
        Pergunta mate = new Pergunta("xadrez", "f2f3 e7e5 g2g4", "d8h4");
        medir("xadrez, aqui dentro", new ArbitroDeXadrez(), mate);
        medirNaRede("xadrez, pela rede", List.of(java, "-cp", System.getProperty("java.class.path"), "arena.ServicoDeXadrez"), mate);
        medirNaRede("damas em C++, pela rede", Motores.damas(), new Pergunta("damas", "22-18 11-15", "18x11"));
        medirNaRede("truco em Python, pela rede", Motores.truco(), new Pergunta("truco", "mineiro", "4♣ 7♠ 3♥ K♦"));
    }

    private static void medirNaRede(String nome, List<String> comando, Pergunta p) throws Exception {
        long antes = System.nanoTime();
        try (Porteiro porteiro = Motores.abrir(comando)) {
            System.out.printf("%-28s abriu em %d ms%n", nome, (System.nanoTime() - antes) / 1_000_000);
            medir(nome, new ArbitroNaRede(porteiro.porta(), Motores.FOLGA), p);
        }
    }

    private static void medir(String nome, Arbitro arbitro, Pergunta p) {
        long[] tempos = new long[VEZES];
        for (int i = -AQUECER; i < VEZES; i++) {
            long antes = System.nanoTime();
            if (!(arbitro.conferir(p) instanceof Parecer.Vale)) throw new IllegalStateException(nome);
            if (i >= 0) tempos[i] = System.nanoTime() - antes;
        }
        Arrays.sort(tempos);
        System.out.printf("%-28s metade até %d µs; 99 em 100 até %d µs%n", nome, tempos[VEZES / 2] / 1000, tempos[VEZES * 99 / 100] / 1000);
    }
}
