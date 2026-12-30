package rpg;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** A porta do motor. Quem está fora do pacote joga por aqui, e só por aqui. */
public final class Partida {
    private Jogo jogo;
    private Marca giz;
    private final Deque<Marca> rodadas = new ArrayDeque<>();   // um giz antes de cada rodada, para desfazer -- B.

    private Partida(Jogo jogo) {
        this.jogo = jogo;
        this.giz = new Marca(jogo);   // a porta da sala já vem riscada
    }

    /** Abre uma sala da campanha. A mesma semente dá sempre a mesma batalha. */
    public static Partida abrir(String sala, long semente) throws IOException {
        Path pasta = Path.of("campanha").resolve(sala);
        Diario calado = new Diario(linha -> { });   // quem mostra é a tela
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)), new Cofre(Cofre.CHEIO), calado);
        jogo.chao = Mapas.daSala(pasta);
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));
        return new Partida(jogo);
    }

    /** Joga uma rodada e devolve o que aconteceu nela. Depois do fim, não acontece nada. */
    public List<String> rodada() {
        int antes = jogo.diario.linhas.size();
        if (!jogo.acabou()) {
            rodadas.push(new Marca(jogo));
            jogo.turno();
        }
        return List.copyOf(jogo.diario.linhas.subList(antes, jogo.diario.linhas.size()));
    }

    /** Tudo o que o diário já anotou. */
    public List<String> diario() { return List.copyOf(jogo.diario.linhas); }

    /** A mesa como está agora. */
    public Quadro quadro() {
        List<Quadro.Pessoa> pessoas = new ArrayList<>();
        for (int i = 0; i < jogo.nome.size(); i++) {
            if (jogo.x.get(i) < 0) continue;   // ainda não entrou no mapa
            pessoas.add(new Quadro.Pessoa(jogo.nome.get(i), jogo.heroi(i), Math.max(0, jogo.vida.get(i)),
                    jogo.vidaCheia.get(i), jogo.item.get(i), Itens.nomes(jogo.tipoDe(i))));
        }
        return new Quadro(jogo.rodada, jogo.cofre.ouro(), jogo.tela.mapa(), pessoas);
    }

    /** O que esperar do golpe de alguém. Perguntar não muda a batalha. */
    public Previsao previsao(String nome) {
        int i = jogo.nome.indexOf(nome);
        if (i == -1) throw new IllegalArgumentException("ninguém se chama " + nome);
        return jogo.prever(i);
    }

    /** Volta uma rodada. Devolve false se não há o que desfazer. */
    public boolean desfazer() {
        if (rodadas.isEmpty()) return false;
        jogo = rodadas.pop().voltar();
        return true;
    }

    public void riscarGiz() { giz = new Marca(jogo); }

    public void voltarAoGiz() { jogo = giz.voltar(); }

    public boolean acabou() { return jogo.acabou(); }

    public boolean venceram() { return jogo.venceram(); }
}
