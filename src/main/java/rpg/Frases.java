package rpg;

/** O diário da batalha é uma leitura dos fatos: uma linha para cada um. Nenhuma outra classe do motor escreve frases. */
final class Frases {
    private Frases() {}

    /** A linha do diário, ou "" para o fato que o diário não conta. */
    static String de(Fato fato) {
        return switch (fato) {
            case Fato.Falou f -> f.texto();
            case Fato.Levou f -> f.quem() + " leva " + f.itens();
            case Fato.EsvaziouOCofre f -> "o cofre está vazio: as lamparinas de ouro se apagam";
            case Fato.PerdeuOOuro f -> "o ouro de " + f.quem() + " perde a força";

            case Fato.LevouGolpe f -> ferimento(apresentar(f.de(), f.oficio()) + " acerta " + f.quem() + " com " + f.com(), f);
            case Fato.Queimou f -> ferimento("o fogo queima " + f.quem(), f);
            case Fato.SofreuVeneno f -> ferimento(f.quem() + " sofre com o veneno", f);
            case Fato.PisouNaArmadilha f -> ferimento(f.quem() + " pisa na armadilha", f);
            case Fato.LevouPedra f -> ferimento(f.quem() + " leva uma pedra do teto", f);
            case Fato.Caiu f -> f.quem() + " caiu!";
            case Fato.DividiuSe f -> f.quem() + " se divide em dois";
            case Fato.TremeuOMorro f -> "o morro treme";

            case Fato.AtacouEmVao f -> apresentar(f.quem(), f.oficio()) + " ataca " + f.alvo() + " e nada acontece";
            case Fato.FicouEnvenenado f -> f.quem() + " está com veneno";
            case Fato.PerdeuOEquilibrio f -> f.quem() + " perde o equilíbrio";
            case Fato.FoiEmpurrado f -> "o golpe empurra " + f.quem();
            case Fato.FoiPuxado f -> "o laço puxa " + f.quem();
            case Fato.TeveAjudaDaAgua f -> "a correnteza ajuda " + f.quem();

            case Fato.SaiuDaTocaia f -> f.quem() + " sai da tocaia";
            case Fato.PerdeuAVez f -> f.quem() + " está sem equilíbrio e perde a vez";
            case Fato.BebeuPocao f -> f.quem() + " bebe a poção: vida " + f.vida();
            case Fato.Cuidou f -> f.quem() + " cuida de " + f.alvo() + ": vida " + f.vida();
            case Fato.JogouOleo f -> apresentar(f.quem(), f.oficio()) + " joga o óleo aceso, e o fogo corre: " + f.esquadrao();
            case Fato.EscapouDoFogo f -> "o fogo não pega em " + f.quem();

            case Fato.PegouPocao f -> f.quem() + " pega uma poção";
            case Fato.PegouOleo f -> f.quem() + " pega a jarra de óleo";
            case Fato.AcendeuAEspada f -> f.quem() + " acende a espada no braseiro";
            case Fato.ApagouAEspada f -> "a água apaga a espada de " + f.quem();
            case Fato.DesmontouArmadilha f -> f.quem() + " desmonta a armadilha";
            case Fato.Atolou f -> f.quem() + " atola na lama";
            case Fato.MostrouOndePisar f -> f.quem() + " mostra onde pisar, e a lama firma";

            // o diário não conta: quem joga vê no mapa, nas barras ou no fim
            case Fato.AbriuSala f -> "";
            case Fato.ContouOCofre f -> "";
            case Fato.Chegou f -> "";
            case Fato.ComecouRodada f -> "";
            case Fato.GuardouOuro f -> "";
            case Fato.AcabouSala f -> "";
        };
    }

    private static String ferimento(String oQueHouve, Fato.Ferimento f) {
        return oQueHouve + ": " + f.dano() + " de dano, vida " + f.vida();
    }

    /** Ana (guerreiro). Quem se chama pelo ofício não se repete. */
    private static String apresentar(String nome, String oficio) {
        return nome.equalsIgnoreCase(oficio) ? nome : nome + " (" + oficio + ")";
    }
}
