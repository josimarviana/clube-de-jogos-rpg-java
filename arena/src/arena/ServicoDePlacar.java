package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.file.Path;

/** O placar num programa só dele. Uma linha entra, uma linha sai: contrato/placar.md. Uso: arena.ServicoDePlacar ARQUIVO */
public final class ServicoDePlacar {
    private ServicoDePlacar() {}

    public static void main(String[] args) throws IOException {
        PrintStream saida = new PrintStream(System.out, true, UTF_8);
        BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, UTF_8));
        try (Placar placar = new Placar(Path.of(args[0]))) {
            for (String linha; (linha = entrada.readLine()) != null; ) saida.println(responder(placar, linha.split(";", -1)));
        }
    }

    static String responder(Placar placar, String[] p) {
        String volta = "1;" + (p.length > 1 ? p[1] : "0") + ";";
        if (!p[0].equals("1")) return volta + "erro;só falo a versão 1";
        if (p.length != 5) return volta + "erro;o pedido tem 5 campos";
        return volta + switch (p[2]) {
            case "oi" -> "sim;placar";
            case "vitorias" -> "sim;" + placar.vitorias(p[4]);
            case "fim" -> p[3].isBlank() || p[4].isBlank() ? "erro;o fim tem número e quem ganhou"
                    : switch (placar.anotar(new Mensagem(p[3], p[4]))) {
                        case ANOTADO -> "sim;anotado";
                        case REPETIDO -> "sim;repetido";
                        case OUTRO_GANHADOR -> "não;este número já tem outro ganhador";
                    };
            default -> "erro;aqui só se anota o fim das partidas";
        };
    }
}
