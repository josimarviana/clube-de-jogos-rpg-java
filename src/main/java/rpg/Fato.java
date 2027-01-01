package rpg;

/**
 * O que aconteceu na batalha, com as palavras do jogo e no passado. Um fato não muda e não se apaga.
 * O diário, a crônica e a situação são três leituras da mesma lista.
 * Por que os fatos: decisoes/0008-o-diario-sai-dos-fatos.md
 */
public sealed interface Fato {

    // ---- a sala e o arraial
    record AbriuSala(String sala, int ouro) implements Fato {}
    record ContouOCofre(int ouro) implements Fato {}
    record Falou(String texto) implements Fato {}
    record Chegou(String quem, boolean heroi, int vida) implements Fato {}
    record Levou(String quem, String itens) implements Fato {}
    record ComecouRodada(int rodada, int ouro) implements Fato {}
    record GuardouOuro(int quanto) implements Fato {}
    record EsvaziouOCofre() implements Fato {}
    record PerdeuOOuro(String quem) implements Fato {}
    record AcabouSala(boolean venceram, int rodada) implements Fato {}

    // ---- quem se feriu e quem caiu
    /** Todo jeito de perder vida diz quanto saiu, quanto ficou, quem fez (ou ninguém) e com quê. */
    sealed interface Ferimento extends Fato {
        String quem();
        int dano();
        int vida();
        default String de() { return ""; }
        String com();
    }
    record LevouGolpe(String quem, String de, String oficio, String com, int dano, int vida) implements Ferimento {}
    record Queimou(String quem, String de, int dano, int vida) implements Ferimento {
        @Override public String com() { return "óleo aceso"; }
    }
    record SofreuVeneno(String quem, int dano, int vida) implements Ferimento {
        @Override public String com() { return "veneno"; }
    }
    record PisouNaArmadilha(String quem, int dano, int vida) implements Ferimento {
        @Override public String com() { return "armadilha"; }
    }
    record LevouPedra(String quem, int dano, int vida) implements Ferimento {
        @Override public String com() { return "pedra do teto"; }
    }
    /** Quem caiu, pela mão de quem e com quê. Se ninguém derrubou, "de" fica vazio. */
    record Caiu(String quem, String de, String com) implements Fato {}
    record DividiuSe(String quem) implements Fato {}
    record TremeuOMorro() implements Fato {}

    // ---- o que o golpe faz além de ferir
    record AtacouEmVao(String quem, String oficio, String alvo) implements Fato {}
    record FicouEnvenenado(String quem) implements Fato {}
    record PerdeuOEquilibrio(String quem) implements Fato {}
    record FoiEmpurrado(String quem) implements Fato {}
    record FoiPuxado(String quem) implements Fato {}
    record TeveAjudaDaAgua(String quem) implements Fato {}

    // ---- a vez de cada um
    record SaiuDaTocaia(String quem) implements Fato {}
    record PerdeuAVez(String quem) implements Fato {}
    record BebeuPocao(String quem, int vida) implements Fato {}
    record Cuidou(String quem, String alvo, int vida) implements Fato {}
    record JogouOleo(String quem, String oficio, String esquadrao) implements Fato {}
    record EscapouDoFogo(String quem) implements Fato {}

    // ---- o chão
    record PegouPocao(String quem) implements Fato {}
    record PegouOleo(String quem) implements Fato {}
    record AcendeuAEspada(String quem) implements Fato {}
    record ApagouAEspada(String quem) implements Fato {}
    record DesmontouArmadilha(String quem) implements Fato {}
    record Atolou(String quem) implements Fato {}
    record MostrouOndePisar(String quem) implements Fato {}
}
