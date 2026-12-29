package rpg;

import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

/** Joga uma rodada por vez e mostra a ficha de quem a Carla quiser. Escrito no recreio. -- B. */
public class Painel {
    static Jogo jogo;
    static Marca giz;
    static Sorteio dado;

    public static void main(String[] args) throws Exception {
        Path pasta = Path.of("campanha", args[0]);
        dado = new Sorteio(args.length < 2 ? new Random() : new Random(Long.parseLong(args[1])));
        Cofre cofre = new Cofre(Cofre.CHEIO);
        jogo = new Jogo(dado, cofre);
        Chao chao = Mapas.daSala(pasta);
        jogo.chao = chao;
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));   // depois do cofre, que a página pode mudar
        giz = new Marca(jogo);
        Diario diario = jogo.diario;
        diario.abrir();
        System.out.println(jogo.tela.desenho());
        Scanner teclado = new Scanner(System.in);
        while (!jogo.acabou() && teclado.hasNextLine()) {
            String pedido = teclado.nextLine().strip();
            if (pedido.equals("")) rodada();
            else if (pedido.equals("giz")) giz = new Marca(jogo);
            else if (pedido.equals("voltar")) jogo = giz.voltar();
            else if (jogo.nome.contains(pedido)) System.out.println(ficha(jogo.nome.indexOf(pedido)));
        }
        System.out.println(jogo.resumo());
    }

    static void rodada() {
        jogo.turno();
        System.out.println(jogo.tela.desenho());
        for (Parte esquadrao : jogo.esquadroes.todos()) System.out.println(jogo.tela.linha(esquadrao));
        System.out.println("ouro: " + jogo.cofre.ouro());
    }

    static String ficha(int i) {
        Tipo tipo = jogo.regra.get(i);
        String s = jogo.nome.get(i) + ": vida " + jogo.vida.get(i) + " de " + jogo.vidaCheia.get(i);
        if (tipo.leva(item -> item instanceof ComAnel)) s += ", anel";
        if (tipo.leva(item -> item instanceof ComBencao)) s += ", bênção";
        if (tipo.leva(item -> item instanceof ComFogo)) s += ", fogo";
        if (!jogo.item.get(i).equals("")) s += ", na mão: " + jogo.item.get(i);
        int alvo = jogo.alvoMaisPerto(i);
        if (alvo == -1) return s;
        Golpe golpe = tipo.golpe(dado, jogo.distancia(i, alvo));
        int dano = Regras.dano(golpe, jogo.malFerido(i), jogo.regra.get(alvo));
        if (dano == 0) return s + "; longe de " + jogo.nome.get(alvo);
        return s + "; deve tirar " + dano + " de " + jogo.nome.get(alvo) + " com " + golpe.arma();
    }
}
