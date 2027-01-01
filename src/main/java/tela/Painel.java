package tela;

import arquivos.Cadernos;
import arquivos.Cronicas;
import controle.Controle;
import controle.Pedido;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import rpg.Assinatura;
import rpg.Evento;
import rpg.Fato;
import rpg.Partida;
import rpg.Previsao;
import rpg.Quadro;

/** Joga uma rodada por vez, no terminal. Do motor, só conhece a porta e o que sai por ela. */
public class Painel {
    static final String AJUDA = "Enter: mais uma rodada · vez: só a próxima · desfazer · gravar · guardar · sobras · um nome: a ficha · giz · voltar · sair";
    private final Partida partida;
    private final Controle controle;
    private final PrintStream saida;
    private final Barras barras;
    private List<Fato> guardada = List.of();   // a mesma batalha entra na crônica uma vez só

    Painel(Partida partida, PrintStream saida) {
        this.partida = partida;
        this.controle = new Controle(partida);
        this.saida = saida;
        this.barras = new Barras(saida, partida.quadro());
    }

    public static void main(String[] args) throws Exception {
        // para rever uma gravação: java tela.Painel rever sala-11 batalha.jogadas
        if (args.length == 3 && args[0].equals("rever")) {
            new Painel(rever(args[1], Path.of(args[2])), System.out).jogar(new Scanner(System.in));
            return;
        }
        String sala = args.length == 0 ? "" : args[0];
        long semente = args.length < 2 ? new Random().nextLong() : Long.parseLong(args[1]);
        new Painel(Partida.abrir(Cadernos.daqui(), sala, semente), System.out).jogar(new Scanner(System.in));
    }

    /** Quem sabe o nome do arquivo é a tela: o motor diz a linha, e ela completa. */
    static Partida rever(String sala, Path arquivo) throws IOException {
        List<String> jogadas = Files.readAllLines(arquivo);
        try {
            return Partida.rever(Cadernos.daqui(), sala, jogadas);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(arquivo.getFileName() + ", " + e.getMessage(), e);
        }
    }

    /** Devolve true se quem joga pediu para seguir adiante, e false se foi embora. */
    boolean jogar(Scanner teclado) {
        try (Assinatura asBarras = partida.assinar(barras);
                Assinatura oSino = partida.assinar(new Sino(saida, partida.quadro()))) {   // quem sai do jogo para de ouvir
            return conversar(teclado);
        }
    }

    private boolean conversar(Scanner teclado) {
        partida.diario().forEach(saida::println);
        desenhar();
        saida.println(AJUDA);
        boolean avisou = false;
        while (teclado.hasNextLine()) {
            String pedido = teclado.nextLine().strip();
            if (pedido.equals("sair")) return false;
            if (pedido.equals("seguir") && partida.acabou()) return true;
            if (pedido.isEmpty() && partida.acabou()) continue;   // depois do fim, o Enter não joga nada
            atender(pedido);
            if (partida.acabou() && !avisou) saida.println(partida.venceram() ? "A sala é de vocês." : "O grupo caiu.");
            avisou = partida.acabou();   // quem desfaz depois do fim ouve o aviso de novo
        }
        return false;
    }

    private void atender(String pedido) {
        switch (pedido) {
            case "" -> { controle.fazer(Pedido.RODADA).forEach(saida::println); desenhar(); }
            case "vez" -> { controle.fazer(Pedido.VEZ).forEach(saida::println); desenhar(); }
            case "desfazer" -> {
                if (!controle.pode(Pedido.DESFAZER)) { saida.println("não há o que desfazer"); return; }
                controle.fazer(Pedido.DESFAZER);
                desenhar();
            }
            case "seguir" -> saida.println("a batalha ainda não acabou");
            case "sobras" -> { for (Evento e : partida.sobras()) saida.println(e); }
            case "gravar" -> gravar(Path.of("batalha.jogadas"));
            case "guardar" -> guardar(Cronica.ARQUIVO);
            case "giz" -> { controle.fazer(Pedido.GIZ); saida.println("a porta está riscada"); }
            case "voltar" -> { controle.fazer(Pedido.VOLTAR); desenhar(); }
            default -> saida.println(ficha(pedido));
        }
    }

    private void gravar(Path arquivo) {
        try {
            Files.write(arquivo, partida.jogadas());
            saida.println("as jogadas ficaram gravadas em " + arquivo);
        } catch (IOException e) {
            saida.println("não deu para gravar: " + e.getMessage());
        }
    }

    /** O que se joga no painel é rascunho: dá para desfazer. Na crônica só entra a batalha que acabou. */
    void guardar(Path arquivo) {
        if (!partida.acabou()) { saida.println("a batalha ainda não acabou"); return; }
        if (partida.fatos().equals(guardada)) { saida.println("esta batalha já está na crônica"); return; }
        try {
            Cronicas.acrescentar(arquivo, partida.fatos());
            guardada = partida.fatos();
            saida.println("a batalha entrou na crônica");
        } catch (IOException e) {
            saida.println("não deu para guardar: " + e.getMessage());
        }
    }

    private void desenhar() {
        Quadro quadro = partida.quadro();
        saida.println("-- rodada " + quadro.rodada() + ", ouro " + quadro.ouro());
        saida.println("arraial " + rua(quadro.casas()));
        quadro.mapa().forEach(saida::println);
        barras.linhas().forEach(saida::println);
    }

    /** O arraial no terminal: uma janela para cada casa, com luz ou sem. */
    static String rua(List<Quadro.Casa> casas) {
        StringBuilder s = new StringBuilder();
        for (Quadro.Casa c : casas) s.append(c.acesa() ? "[*]" : "[ ]");
        return s.toString();
    }

    private String ficha(String nome) {
        List<Quadro.Pessoa> pessoas = partida.quadro().pessoas();
        for (Quadro.Pessoa p : pessoas) if (p.nome().equalsIgnoreCase(nome)) return ficha(p);
        return "ninguém aqui se chama " + nome;
    }

    private String ficha(Quadro.Pessoa p) {
        StringBuilder s = new StringBuilder(p.nome() + ": vida " + p.vida() + " de " + p.vidaCheia());
        if (!p.leva().isEmpty()) s.append(", leva ").append(String.join(" e ", p.leva()));
        if (!p.naMao().isEmpty()) s.append(", na mão: ").append(p.naMao());
        Previsao golpe = partida.previsao(p.nome());
        if (golpe.alcanca()) {
            String quanto = golpe.menor() == golpe.maior() ? "" + golpe.menor() : "de " + golpe.menor() + " a " + golpe.maior();
            s.append("; ").append(golpe.arma()).append(" em ").append(golpe.alvo()).append(": ").append(quanto);
        }
        return s.toString();
    }
}
