package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;

/** O terceiro serviço, o que o Bruno fez e a decisão 0010 deixou de fora. Fica aqui para a conta poder ser refeita. */
final class ServicoDeXadrez {
    private ServicoDeXadrez() {}

    public static void main(String[] args) throws IOException {
        Arbitro xadrez = new ArbitroDeXadrez();
        PrintStream saida = new PrintStream(System.out, true, UTF_8);
        BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, UTF_8));
        for (String linha; (linha = entrada.readLine()) != null; ) {
            String[] p = linha.split(";", -1);
            saida.println("1;" + p[1] + ";" + switch (xadrez.conferir(new Pergunta(p[2], p[3], p[4]))) {
                case Parecer.Vale v -> "sim;" + v.detalhe();
                case Parecer.NaoVale n -> "não;" + n.motivo();
                case Parecer.NaoEntendeu e -> "erro;" + e.motivo();
                case Parecer.SemResposta s -> throw new IllegalStateException("o xadrez daqui de dentro sempre responde");
            });
        }
    }
}
