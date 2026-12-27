package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// O jogo inteiro. Funciona. Não mexa no turno() sem falar comigo. -- B.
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

    // o mapa: # parede, . chão, ~ água, p poção, f fogo, ^ armadilha
    List<StringBuilder> mapa = new ArrayList<>();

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

    char casa(int cx, int cy) {
        if (mapa.isEmpty()) return '.';   // sem mapa, o mundo é um campo aberto
        if (cy < 0 || cy >= mapa.size() || cx < 0 || cx >= mapa.get(cy).length()) return '#';
        return mapa.get(cy).charAt(cx);
    }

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

    // não mexa aqui. sério. -- B.
    void turno() {
        rodada++;
        gastarLamparinas();
        for (int i = 0; i < tipo.size(); i++) {
            if (vida.get(i) <= 0) continue;
            if (x.get(i) < 0) continue;

            // veneno
            if (veneno.get(i) > 0) {
                veneno.set(i, veneno.get(i) - 1);
                vida.set(i, vida.get(i) - 1);
                dizer(nome.get(i) + " sofre com o veneno: 1 de dano, vida " + Math.max(0, vida.get(i)));
                if (vida.get(i) <= 0) dizer(nome.get(i) + " caiu!");
            }

            // tonto perde a vez
            if (tonto.get(i) > 0) {
                tonto.set(i, tonto.get(i) - 1);
                dizer(nome.get(i) + " está sem equilíbrio e perde a vez");
                continue;
            }

            // quem está mal bebe a poção
            if (item.get(i).equals("poção") && cor(i).equals("vermelha")) {
                int cura = 8;
                if (vida.get(i) + cura > vidaCheia.get(i)) cura = vidaCheia.get(i) - vida.get(i);
                vida.set(i, vida.get(i) + cura);
                veneno.set(i, 0);
                item.set(i, "");
                dizer(nome.get(i) + " bebe a poção: vida " + vida.get(i));
                continue;
            }

            // procura o alvo mais perto do outro lado
            int alvo = -1, distancia = 999;
            for (int j = 0; j < tipo.size(); j++) {
                if (vida.get(j) <= 0 || x.get(j) < 0 || heroi(j) == heroi(i)) continue;
                int d = Math.abs(x.get(i) - x.get(j)) + Math.abs(y.get(i) - y.get(j));
                if (d < distancia) { distancia = d; alvo = j; }
            }
            if (alvo == -1) return;

            // anda até ficar do lado (heróis andam 2, monstros 1, morcego 3)
            int passo = heroi(i) ? 2 : 1;
            if (tipo.get(i).equals("morcego")) passo = 3;
            while (distancia > 1 && passo > 0) {
                int nx = x.get(i), ny = y.get(i);
                if (x.get(i) < x.get(alvo)) nx = nx + 1;
                else if (x.get(i) > x.get(alvo)) nx = nx - 1;
                else if (y.get(i) < y.get(alvo)) ny = ny + 1;
                else ny = ny - 1;
                if (casa(nx, ny) == '#') {
                    // bateu na parede: tenta pelo outro lado
                    nx = x.get(i);
                    ny = y.get(i);
                    if (y.get(i) < y.get(alvo)) ny = ny + 1;
                    else if (y.get(i) > y.get(alvo)) ny = ny - 1;
                    else if (casa(x.get(i), y.get(i) + 1) != '#') ny = ny + 1;
                    else ny = ny - 1;
                    if (casa(nx, ny) == '#') break;   // encurralado
                }
                x.set(i, nx);
                y.set(i, ny);
                distancia = Math.abs(x.get(i) - x.get(alvo)) + Math.abs(y.get(i) - y.get(alvo));
                passo--;
                // a água cansa, menos quem voa
                if (casa(nx, ny) == '~' && !tipo.get(i).equals("morcego")) passo--;
                // o que tem no chão
                if (casa(nx, ny) == '^' && !tipo.get(i).equals("morcego")) {
                    vida.set(i, vida.get(i) - 3);
                    dizer(nome.get(i) + " pisa na armadilha: 3 de dano, vida " + Math.max(0, vida.get(i)));
                    mapa.get(ny).setCharAt(nx, '.');
                    if (vida.get(i) <= 0) {
                        dizer(nome.get(i) + " caiu!");
                        break;
                    }
                }
                if (casa(nx, ny) == 'p' && heroi(i) && item.get(i).equals("")) {
                    item.set(i, "poção");
                    dizer(nome.get(i) + " pega uma poção");
                    mapa.get(ny).setCharAt(nx, '.');
                }
                if (casa(nx, ny) == 'f' && heroi(i) && item.get(i).equals("")) {
                    item.set(i, "fogo");
                    dizer(nome.get(i) + " acende a espada no braseiro");
                    mapa.get(ny).setCharAt(nx, '.');
                }
            }

            // ataca. não mexa na ordem dos dados. -- B.
            int dano = 0;
            String arma = "";
            if (tipo.get(i).equals("guerreiro")) {
                if (distancia <= 1) {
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
                if (distancia <= 1) {
                    dano = 2 + dado.nextInt(4);
                    arma = "adaga";
                }
            } else if (tipo.get(i).equals("morcego")) {
                if (distancia <= 1) {
                    dano = 1 + dado.nextInt(3);
                    arma = "mordida";
                }
            } else if (tipo.get(i).equals("barro")) {
                if (distancia <= 1) {
                    dano = 2 + dado.nextInt(3);
                    arma = "lama";
                }
            } else if (tipo.get(i).equals("barrinho")) {
                if (distancia <= 1) {
                    dano = 1;
                    arma = "lama";
                }
            } else if (tipo.get(i).equals("pedra")) {
                if (distancia <= 1) {
                    dano = 3 + dado.nextInt(5);
                    arma = "punho";
                }
            }

            // quem está no vermelho luta com raiva
            if (dano > 0 && cor(i).equals("vermelha")) dano = dano + 2;

            // esqueleto: só toma dano de magia
            if (tipo.get(alvo).equals("esqueleto") && !arma.equals("magia")) dano = 0;
            // pedra: arma comum tira metade
            if (tipo.get(alvo).equals("pedra") && !arma.equals("magia")) dano = dano / 2;
            // água apaga o fogo
            if (arma.equals("espada de fogo") && casa(x.get(i), y.get(i)) == '~') {
                item.set(i, "");
                dizer("a água apaga a espada de " + nome.get(i));
            }

            if (dano > 0) {
                vida.set(alvo, vida.get(alvo) - dano);
                dizer(String.format("%s (%s) acerta %s com %s: %d de dano, vida %d",
                        nome.get(i), tipo.get(i), nome.get(alvo), arma, dano, Math.max(0, vida.get(alvo))));
                // efeitos
                if (tipo.get(i).equals("morcego") && vida.get(alvo) > 0 && veneno.get(alvo) == 0) {
                    veneno.set(alvo, 3);
                    dizer(nome.get(alvo) + " está com veneno");
                }
                if (tipo.get(i).equals("pedra") && dano >= 6 && vida.get(alvo) > 0) {
                    tonto.set(alvo, 1);
                    dizer(nome.get(alvo) + " perde o equilíbrio");
                }
                if (vida.get(alvo) <= 0) {
                    dizer(nome.get(alvo) + " caiu!");
                    // o que cada um deixa quando cai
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
            } else if (distancia <= 1) {
                dizer(nome.get(i) + " (" + tipo.get(i) + ") ataca " + nome.get(alvo) + " e nada acontece");
            }
        }
    }

    void gastarLamparinas() {
        if (ouro > 0) ouro = ouro - 1;
    }
}
