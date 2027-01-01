package arena;

/** O contrato, do lado da Arena: a pergunta vira uma linha, e a linha que volta vira um parecer. */
final class Linha {
    static final String VERSAO = "1";

    private Linha() {}

    static String pedido(int numero, Pergunta p) {
        for (String campo : new String[] {p.jogo(), p.mesa(), p.jogada()})
            if (campo.matches("(?s).*[;\\r\\n].*")) throw new IllegalArgumentException("não cabe numa linha: " + campo);
        return String.join(";", VERSAO, "" + numero, p.jogo(), p.mesa(), p.jogada());
    }

    static Parecer resposta(int numero, String linha) {
        String[] campos = linha.split(";", -1);
        if (campos.length != 4 || !campos[0].equals(VERSAO)) return new Parecer.SemResposta("resposta estranha: " + linha);
        if (!campos[1].equals("" + numero)) return new Parecer.SemResposta("veio a resposta de outra pergunta: " + linha);
        return switch (campos[2]) {
            case "sim" -> new Parecer.Vale(campos[3]);
            case "não" -> new Parecer.NaoVale(campos[3]);
            case "erro" -> new Parecer.NaoEntendeu(campos[3]);
            default -> new Parecer.SemResposta("resposta estranha: " + linha);
        };
    }
}
