package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// O jogo inteiro. Funciona. Antes de mexer, rode os testes. -- B.
public class Jogo {

    // o cofre do arraial: é um só, todo mundo usa
    static int ouro = 100;

    // cada personagem é uma linha em várias listas paralelas
    List<String> tipo = new ArrayList<>();
    List<String> nome = new ArrayList<>();
    List<Integer> vida = new ArrayList<>();
    List<Integer> vidaCheia = new ArrayList<>();
    List<Integer> x = new ArrayList<>();
    List<Integer> y = new ArrayList<>();
    List<Integer> veneno = new ArrayList<>();
    List<Integer> tonto = new ArrayList<>();
    List<String> item = new ArrayList<>();

    // o mapa: # parede, . chão, ~ água, p poção, f fogo, ^ armadilha, ! teto solto
    List<StringBuilder> mapa = new ArrayList<>();
    Chao chao = new Chao(mapa);

    // tudo o que aconteceu, para gravar no fim
    List<String> diario = new ArrayList<>();
    String fala = "";
    int rodada = 0;
    Random dado;

    Jogo(Random dado) { this.dado = dado; }

    // ------------------------------------------------------------ montar a mesa

    void adicionar(String t, String n, int px, int py) {
        tipo.add(t);
        nome.add(n);
        x.add(px);
        y.add(py);
        veneno.add(0);
        tonto.add(0);
        item.add("");
        if (t.equals("guerreiro")) vida.add(30);
        else if (t.equals("maga")) vida.add(18);
        else if (t.equals("goblin")) vida.add(12);
        else if (t.equals("esqueleto")) vida.add(15);
        else if (t.equals("morcego")) vida.add(6);
        else if (t.equals("barro")) vida.add(14);
        else if (t.equals("barrinho")) vida.add(5);
        else if (t.equals("pedra")) vida.add(20);
        else vida.add(10);
        vidaCheia.add(vida.get(vida.size() - 1));
    }

    void carregarMapa(Path arquivo) throws IOException {
        mapa.clear();
        for (String linha : Files.readAllLines(arquivo)) {
            mapa.add(new StringBuilder(linha));
        }
    }

    void carregarCampanha(Path arquivo) throws IOException {
        for (String linha : Files.readAllLines(arquivo)) {
            if (linha.isBlank() || linha.startsWith("#")) continue;
            if (linha.startsWith(">")) {
                // a primeira fala abre a batalha
                if (fala.equals("")) diario.add(linha.substring(2));
                fala = linha.substring(2);   // não mexa: sem isto a batalha não abre
                continue;
            }
            String[] campos = linha.split(";");
            int px = campos[2].equals("-") ? -1 : Integer.parseInt(campos[2]);
            int py = campos[3].equals("-") ? -1 : Integer.parseInt(campos[3]);
            adicionar(campos[0], campos[1], px, py);
        }
    }

    // ------------------------------------------------------------ perguntas

    boolean heroi(int i) { return tipo.get(i).equals("guerreiro") || tipo.get(i).equals("maga"); }

    /** Menos de um terço da vida: luta com raiva e bebe a poção. */
    boolean malFerido(int i) { return vida.get(i) * 3 < vidaCheia.get(i); }

    String cor(int i) {
        if (vida.get(i) * 3 < vidaCheia.get(i)) return "vermelha";
        if (vida.get(i) * 3 < vidaCheia.get(i) * 2) return "amarela";
        return "verde";
    }

    String barra(int i) {
        StringBuilder s = new StringBuilder("[");
        int cheios = Math.max(0, vida.get(i)) * 10 / vidaCheia.get(i);
        for (int k = 0; k < 10; k++) s.append(k < cheios ? "#" : ".");
        return s.append("] ").append(cor(i)).toString();
    }

    int vivos() {
        int n = 0;
        for (int i = 0; i < tipo.size(); i++) if (vida.get(i) > 0) n++;
        return n;
    }

    boolean acabou() {
        boolean herois = false, monstros = false;
        for (int i = 0; i < tipo.size(); i++) {
            if (x.get(i) < 0) continue;   // quem não entrou não conta
            if (vida.get(i) > 0 && heroi(i)) herois = true;
            if (vida.get(i) > 0 && !heroi(i)) monstros = true;
        }
        return !herois || !monstros;
    }

    String resumo() {
        StringBuilder s = new StringBuilder("== fim:");
        for (int i = 0; i < tipo.size(); i++) {
            if (x.get(i) < 0) continue;
            s.append(" ").append(nome.get(i)).append("=").append(Math.max(0, vida.get(i)));
        }
        return s.toString();
    }

    String desenho() {
        List<StringBuilder> d = new ArrayList<>();
        for (StringBuilder linha : mapa) d.add(new StringBuilder(linha));
        for (int i = 0; i < tipo.size(); i++) {
            if (vida.get(i) <= 0 || x.get(i) < 0) continue;
            if (y.get(i) < d.size() && x.get(i) < d.get(y.get(i)).length()) {
                d.get(y.get(i)).setCharAt(x.get(i), nome.get(i).charAt(0));
            }
        }
        for (int i = 0, linha = 0; i < tipo.size(); i++) {
            if (vida.get(i) <= 0 || x.get(i) < 0) continue;
            String barra = nome.get(i) + " " + barra(i);
            if (linha < d.size()) d.get(linha).append("  ").append(barra);
            else d.add(new StringBuilder(barra));
            linha++;
        }
        return String.join("\n", d);
    }

    int distancia(int i, int j) {
        return Math.abs(x.get(i) - x.get(j)) + Math.abs(y.get(i) - y.get(j));
    }

    /** O adversário mais perto, ou -1 se não há nenhum de pé. */
    int alvoMaisPerto(int i) {
        int alvo = -1, menor = 999;
        for (int j = 0; j < tipo.size(); j++) {
            if (vida.get(j) <= 0 || x.get(j) < 0 || heroi(j) == heroi(i)) continue;
            int d = distancia(i, j);
            if (d < menor) { menor = d; alvo = j; }
        }
        return alvo;
    }

    // ------------------------------------------------------------ a batalha

    void dizer(String texto) {
        System.out.println(texto);
        diario.add(texto);
    }

    void batalha(int maximo) {
        String quando = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        diario.add(0, "RPG do clube, batalha de " + quando);
        for (String linha : diario) System.out.println(linha);
        dizer(desenho());
        while (rodada < maximo && !acabou()) {
            dizer("-- rodada " + (rodada + 1));
            turno();
            dizer(desenho());
            dizer("vivos: " + vivos() + ", ouro: " + ouro);
        }
        if (!acabou()) dizer("ninguém venceu em " + maximo + " rodadas");
        dizer(resumo());
    }

    void gravar(Path arquivo) throws IOException {
        Files.writeString(arquivo, String.join("\n", diario) + "\n" + fala + "\n");
    }

    void turno() {
        rodada++;
        gastarLamparinas();
        for (int i = 0; i < tipo.size(); i++) {
            if (vida.get(i) <= 0 || x.get(i) < 0) continue;
            sofrerVeneno(i);
            if (!perdeAVez(i) && !bebePocao(i)) {
                int alvo = alvoMaisPerto(i);
                if (alvo == -1) return;   // a batalha acabou no meio da rodada
                andar(i, alvo);
                atacar(i, alvo);
            }
            cairPedra(i);
        }
    }

    void gastarLamparinas() {
        if (ouro > 0) ouro = ouro - 1;
    }

    /** Tira vida e conta o que houve. O golpe, o veneno e a armadilha passam por aqui. */
    void ferir(int i, int dano, String oQueHouve) {
        vida.set(i, vida.get(i) - dano);
        dizer(oQueHouve + ": " + dano + " de dano, vida " + Math.max(0, vida.get(i)));
        if (vida.get(i) <= 0) dizer(nome.get(i) + " caiu!");
    }

    void sofrerVeneno(int i) {
        if (veneno.get(i) == 0) return;
        veneno.set(i, veneno.get(i) - 1);
        ferir(i, 1, nome.get(i) + " sofre com o veneno");
    }

    boolean perdeAVez(int i) {
        if (tonto.get(i) == 0) return false;
        tonto.set(i, tonto.get(i) - 1);
        dizer(nome.get(i) + " está sem equilíbrio e perde a vez");
        return true;
    }

    /** Quem está mal e tem uma poção gasta a vez para beber. */
    boolean bebePocao(int i) {
        if (!item.get(i).equals("poção") || !malFerido(i)) return false;
        int cura = Math.min(8, vidaCheia.get(i) - vida.get(i));
        vida.set(i, vida.get(i) + cura);
        veneno.set(i, 0);
        item.set(i, "");
        dizer(nome.get(i) + " bebe a poção: vida " + vida.get(i));
        return true;
    }

    /** Anda até ficar do lado do alvo: herói, 2 casas; monstro, 1; morcego, 3. */
    void andar(int i, int alvo) {
        int passo = heroi(i) ? 2 : 1;
        if (tipo.get(i).equals("morcego")) passo = 3;
        while (distancia(i, alvo) > 1 && passo > 0) {
            int nx = x.get(i), ny = y.get(i);
            if (x.get(i) < x.get(alvo)) nx = nx + 1;
            else if (x.get(i) > x.get(alvo)) nx = nx - 1;
            else if (y.get(i) < y.get(alvo)) ny = ny + 1;
            else ny = ny - 1;
            if (chao.em(nx, ny) == '#') {
                // bateu na parede: tenta pelo outro lado
                nx = x.get(i);
                ny = y.get(i);
                if (y.get(i) < y.get(alvo)) ny = ny + 1;
                else if (y.get(i) > y.get(alvo)) ny = ny - 1;
                else if (chao.em(x.get(i), y.get(i) + 1) != '#') ny = ny + 1;
                else ny = ny - 1;
                if (chao.em(nx, ny) == '#') break;   // encurralado
            }
            x.set(i, nx);
            y.set(i, ny);
            passo--;
            // a água cansa, menos quem voa
            if (chao.em(nx, ny) == '~' && !tipo.get(i).equals("morcego")) passo--;
            if (!pisar(i)) break;
        }
    }

    /** O que há no chão age sobre quem chegou. Devolve false se a armadilha derrubou. */
    boolean pisar(int i) {
        int cx = x.get(i), cy = y.get(i);
        if (chao.em(cx, cy) == '^' && !tipo.get(i).equals("morcego")) {
            ferir(i, 3, nome.get(i) + " pisa na armadilha");
            chao.limpar(cx, cy);
            return vida.get(i) > 0;
        }
        if (chao.em(cx, cy) == 'p' && heroi(i) && item.get(i).equals("")) {
            item.set(i, "poção");
            dizer(nome.get(i) + " pega uma poção");
            chao.limpar(cx, cy);
        }
        if (chao.em(cx, cy) == 'f' && heroi(i) && item.get(i).equals("")) {
            item.set(i, "fogo");
            dizer(nome.get(i) + " acende a espada no braseiro");
            chao.limpar(cx, cy);
        }
        return true;
    }

    /** Teto solto: quem termina a vez embaixo dele leva 2. O teto continua solto. */
    void cairPedra(int i) {
        if (vida.get(i) <= 0 || chao.em(x.get(i), y.get(i)) != '!') return;
        ferir(i, 2, nome.get(i) + " leva uma pedra do teto");
    }

    /** O que saiu do sorteio: a arma e a força. */
    record Golpe(String arma, int dano) {}

    void atacar(int i, int alvo) {
        boolean perto = distancia(i, alvo) <= 1;
        Golpe golpe = sortearGolpe(i, perto);
        int dano = danoNoAlvo(i, alvo, golpe);
        // água apaga o fogo
        if (golpe.arma().equals("espada de fogo") && chao.em(x.get(i), y.get(i)) == '~') {
            item.set(i, "");
            dizer("a água apaga a espada de " + nome.get(i));
        }
        String quem = nome.get(i) + " (" + tipo.get(i) + ")";
        if (dano > 0) {
            ferir(alvo, dano, quem + " acerta " + nome.get(alvo) + " com " + golpe.arma());
            if (vida.get(alvo) > 0) deixarEfeito(i, alvo, dano);
            else deixarCair(alvo);
        } else if (perto) {
            dizer(quem + " ataca " + nome.get(alvo) + " e nada acontece");
        }
    }

    // cada golpe gasta um número do sorteio: mudar a ordem muda todas as batalhas gravadas
    Golpe sortearGolpe(int i, boolean perto) {
        int dano = 0;
        String arma = "";
        if (tipo.get(i).equals("guerreiro")) {
            if (perto) {
                dano = 4 + dado.nextInt(6);
                arma = "espada";
                if (item.get(i).equals("fogo")) {
                    dano = dano + 2;
                    arma = "espada de fogo";
                }
            }
        } else if (tipo.get(i).equals("maga")) {
            dano = 3 + dado.nextInt(8);   // magia alcança longe
            arma = "magia";
        } else if (tipo.get(i).equals("goblin")) {
            if (perto) {
                dano = 2 + dado.nextInt(4);
                arma = "adaga";
            }
        } else if (tipo.get(i).equals("morcego")) {
            if (perto) {
                dano = 1 + dado.nextInt(3);
                arma = "mordida";
            }
        } else if (tipo.get(i).equals("barro")) {
            if (perto) {
                dano = 2 + dado.nextInt(3);
                arma = "lama";
            }
        } else if (tipo.get(i).equals("barrinho")) {
            if (perto) {
                dano = 1;
                arma = "lama";
            }
        } else if (tipo.get(i).equals("pedra")) {
            if (perto) {
                dano = 3 + dado.nextInt(5);
                arma = "punho";
            }
        }
        return new Golpe(arma, dano);
    }

    int danoNoAlvo(int i, int alvo, Golpe golpe) {
        int dano = golpe.dano();
        // quem está mal ferido luta com raiva
        if (dano > 0 && malFerido(i)) dano = dano + 2;
        if (golpe.arma().equals("magia")) return dano;
        // esqueleto: só toma dano de magia
        if (tipo.get(alvo).equals("esqueleto")) return 0;
        // pedra: arma comum tira metade
        if (tipo.get(alvo).equals("pedra")) return dano / 2;
        return dano;
    }

    void deixarEfeito(int i, int alvo, int dano) {
        if (tipo.get(i).equals("morcego") && veneno.get(alvo) == 0) {
            veneno.set(alvo, 3);
            dizer(nome.get(alvo) + " está com veneno");
        }
        if (tipo.get(i).equals("pedra") && dano >= 6) {
            tonto.set(alvo, 1);
            dizer(nome.get(alvo) + " perde o equilíbrio");
        }
    }

    /** O que cada um deixa quando cai. */
    void deixarCair(int alvo) {
        if (tipo.get(alvo).equals("goblin")) {
            ouro = ouro + 5;
        } else if (tipo.get(alvo).equals("esqueleto")) {
            ouro = ouro + 3;
        } else if (tipo.get(alvo).equals("pedra")) {
            ouro = ouro + 10;
        } else if (tipo.get(alvo).equals("barro")) {
            // o barro se divide em dois
            adicionar("barrinho", nome.get(alvo) + "a", x.get(alvo), y.get(alvo));
            adicionar("barrinho", nome.get(alvo) + "b", x.get(alvo), y.get(alvo));
            dizer(nome.get(alvo) + " se divide em dois");
        }
    }
}
