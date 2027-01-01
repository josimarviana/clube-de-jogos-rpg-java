package rpg;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

// A batalha: quem joga, quando e contra quem. Antes de mexer, rode os testes. -- B.
class Jogo {

    // cada personagem é uma linha em várias listas paralelas
    List<String> tipo = new ArrayList<>();
    List<Tipo> regra = new ArrayList<>();   // o que o personagem sabe de si
    List<String> nome = new ArrayList<>();
    List<Integer> vida = new ArrayList<>();
    List<Integer> vidaCheia = new ArrayList<>();
    List<Integer> x = new ArrayList<>();
    List<Integer> y = new ArrayList<>();
    List<Integer> veneno = new ArrayList<>();
    List<Estado> estado = new ArrayList<>();   // pronto, de tocaia, atordoado ou caído
    List<String> item = new ArrayList<>();
    List<Jeito> jeito = new ArrayList<>();     // como decide a vez; dá para trocar no meio da batalha

    Chao chao = new ChaoDeTexto(List.of());   // até alguém trazer o mapa
    Tela tela = new Tela(this);

    Esquadroes esquadroes = new Esquadroes();
    Diario diario;
    final List<Fato> fatos = new ArrayList<>();   // tudo o que já aconteceu nesta mesa, na ordem
    Ouvinte avisar = evento -> { };   // quem quer saber o que acontece; a cópia nasce sem ninguém
    String fala = "";
    int rodada = 0;
    int proxima = 0;   // o lugar na lista de quem joga a próxima vez; 0 entre uma rodada e outra
    private final Caderno caderno;
    private final Tipos tipos;   // o que o caderno diz, lido inteiro antes de a batalha começar
    private final Danos danos;
    private final Dado dado;
    final Cofre cofre;

    /** Tudo o que vem de fora entra por aqui. Para dividir o cofre entre duas mesas, entregue o mesmo às duas. */
    Jogo(Caderno caderno, Dado dado, Cofre cofre, Diario diario) {
        this.caderno = caderno;
        this.tipos = Tipos.doCaderno(caderno);
        this.danos = Danos.doCaderno(caderno);
        this.dado = dado;
        this.cofre = cofre;
        this.diario = diario;
    }

    /** Outro jogo igual a este. O que acontecer num não aparece no outro. */
    Jogo copia() { return new Jogo(this); }

    private Jogo(Jogo outro) {
        caderno = outro.caderno;
        tipos = outro.tipos;            // o que se leu não muda: dá para dividir
        danos = outro.danos;
        dado = outro.dado;              // o mesmo, de propósito: a nova tentativa tem outra sorte
        cofre = outro.cofre.copia();
        regra.addAll(outro.regra);      // os tipos não mudam: dá para dividir
        tipo.addAll(outro.tipo);
        nome.addAll(outro.nome);
        vida.addAll(outro.vida);
        vidaCheia.addAll(outro.vidaCheia);
        x.addAll(outro.x);
        y.addAll(outro.y);
        veneno.addAll(outro.veneno);
        estado.addAll(outro.estado);    // os estados não mudam por dentro: dá para dividir
        item.addAll(outro.item);
        jeito.addAll(outro.jeito);      // os jeitos também não mudam por dentro
        chao = outro.chao.copia();      // o chão muda: a poção sai do lugar
        esquadroes = outro.esquadroes.copia();
        diario = outro.diario.copia();
        fatos.addAll(outro.fatos);      // os fatos não mudam: dá para dividir
        fala = outro.fala;
        rodada = outro.rodada;
        proxima = outro.proxima;
    }

    /** O que aconteceu entra na lista, e a frase dele sai no diário. Não há outro jeito de escrever nele durante a batalha. */
    void aconteceu(Fato fato) {
        fatos.add(fato);
        String frase = Frases.de(fato);
        if (!frase.isEmpty()) diario.dizer(frase);
    }

    /** O mesmo, enquanto a mesa ainda está sendo montada: o diário guarda a frase e não a mostra. */
    private void antesDeAbrir(Fato fato) {
        fatos.add(fato);
        diario.anotar(Frases.de(fato));
    }

    // ------------------------------------------------------------ montar a mesa

    /** Pelo nome do tipo. O desconhecido para em Tipos.de, antes de mexer nas listas. */
    void adicionar(String t, String n, int px, int py) { adicionar(t, tipos.de(t), n, px, py); }

    /** Um herói montado na hora, só para esta mesa. */
    void adicionar(Heroi heroi, String n, int px, int py) { adicionar(heroi.oficio(), heroi, n, px, py); }

    private void adicionar(String t, Tipo r, String n, int px, int py) {
        tipo.add(t);
        regra.add(r);
        nome.add(n);
        x.add(px);
        y.add(py);
        veneno.add(0);
        estado.add(new Pronto());
        item.add(r.item());
        jeito.add(new Caca());
        vidaCheia.add(r.vidaCheia());
        vida.add(r.vidaCheia());
        if (px >= 0) aconteceu(new Fato.Chegou(n, r.heroi(), r.vidaCheia()));   // sem casa, ainda não entrou
    }

    /** Toda mudança de vida passa por aqui, e quem ouve fica sabendo. */
    private void mudarVida(int i, int agora) {
        vida.set(i, agora);
        avisarVida(i);
    }

    /** Também para quem chega no meio da batalha: ninguém ainda tem a barra dele. */
    void avisarVida(int i) { avisar.ouvir(new Evento.Vida(nome.get(i), Math.max(0, vida.get(i)), vidaCheia.get(i))); }

    /** Põe itens por cima do personagem: "anel, bênção". */
    void vestir(int i, String itens) {
        regra.set(i, Itens.vestir(tipoDe(i), itens));
        antesDeAbrir(new Fato.Levou(nome.get(i), itens));
    }

    /** Pelo nome dos jeitos: o de sempre e o de quando estiver mal ferido. */
    void mudarJeito(int i, String inteiro, String ferido) {
        Jeito sempre = Jeitos.de(inteiro, casa(i));
        jeito.set(i, inteiro.equals(ferido) ? sempre : new AteFerir(sempre, Jeitos.de(ferido, casa(i))));
    }

    /** Junta quem já está na mesa: "L1, L2", ou grupos já formados. */
    void formarGrupo(String n, String partes) {
        Parte grupo = esquadroes.formar(n, partes, nome);
        int herois = grupo.soma(i -> heroi(i) ? 1 : 0);
        if (herois != 0 && herois != grupo.soma(i -> 1)) throw new IllegalArgumentException(n + " mistura heróis e guardiões");
    }

    /** Põe na mesa o mapa e a página de uma sala do caderno. */
    void abrirSala(String sala) {
        chao = Mapas.daSala(caderno, sala);
        aconteceu(new Fato.AbriuSala(sala, cofre.ouro()));
        carregarCampanha(caderno.exigir(sala, "campanha.txt"));
    }

    void carregarCampanha(List<String> linhas) {
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            if (linha.startsWith(">")) {
                // a primeira fala abre a batalha; as outras ficam nos fatos
                Fato falou = new Fato.Falou(linha.substring(2));
                if (fala.equals("")) antesDeAbrir(falou);
                else fatos.add(falou);
                fala = linha.substring(2);   // não mexa: sem isto a batalha não abre
                avisar.ouvir(new Evento.Fala(fala));
                continue;
            }
            String[] campos = linha.split(";");
            try {
                if (campos[0].equals("cofre")) {
                    cofre.deixarCom(Integer.parseInt(campos[1]));
                    aconteceu(new Fato.ContouOCofre(cofre.ouro()));
                    continue;
                }
                if (campos[0].equals("tocaia")) {
                    for (String quemSe : campos[1].split(",\\s*")) estado.set(quem(quemSe), new DeTocaia());
                    continue;
                }
                if (campos[0].equals("jeito")) {
                    for (String quemE : campos[1].split(",\\s*")) mudarJeito(quem(quemE), campos[2], campos.length > 3 ? campos[3] : campos[2]);
                    continue;
                }
                if (campos[0].equals("grupo")) {
                    formarGrupo(campos[1], campos.length > 2 ? campos[2] : "");
                    continue;
                }
                int px = campos[2].equals("-") ? -1 : Integer.parseInt(campos[2]);
                int py = campos[3].equals("-") ? -1 : Integer.parseInt(campos[3]);
                adicionar(campos[0], campos[1], px, py);
                if (campos.length > 4) vestir(nome.size() - 1, campos[4]);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("campanha.txt, linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
    }

    // ------------------------------------------------------------ perguntas

    Tipo tipoDe(int i) { return regra.get(i); }

    /** O lugar na lista de quem tem esse nome. */
    int quem(String n) {
        int i = nome.indexOf(n);
        if (i == -1) throw new IllegalArgumentException("ninguém se chama " + n);
        return i;
    }

    boolean heroi(int i) { return tipoDe(i).heroi(); }

    /** Cabe uma coisa só: a poção, o óleo ou a arma acesa ou temperada. */
    boolean maoLivre(int i) { return item.get(i).equals("") && !tipoDe(i).leva(Equipado::naArma); }

    /** O que está no chão é dos heróis que brigam: a Mariana passa e deixa para eles. */
    boolean pega(int i) { return heroi(i) && tipoDe(i).briga() && maoLivre(i); }

    boolean malFerido(int i) { return Regras.malFerido(vida.get(i), vidaCheia.get(i)); }

    /** O esquadrão inteiro de quem está nesse lugar da lista. Quem anda sozinho é um esquadrão de um. */
    Parte esquadraoDe(int i) { return esquadroes.de(i, nome.get(i)); }

    int vivos() {
        int n = 0;
        for (int i = 0; i < tipo.size(); i++) if (vida.get(i) > 0) n++;
        return n;
    }

    boolean acabou() {
        boolean herois = false, monstros = false;
        for (int i = 0; i < tipo.size(); i++) {
            if (x.get(i) < 0 || !tipoDe(i).briga()) continue;   // quem não entrou ou não briga não conta
            if (vida.get(i) > 0 && heroi(i)) herois = true;
            if (vida.get(i) > 0 && !heroi(i)) monstros = true;
        }
        return !herois || !monstros;
    }

    /** A batalha acabou, e quem ficou de pé foi um herói. */
    boolean venceram() {
        if (!acabou()) return false;
        for (int i = 0; i < tipo.size(); i++) if (vida.get(i) > 0 && heroi(i) && tipoDe(i).briga()) return true;
        return false;
    }

    Casa casa(int i) { return new Casa(x.get(i), y.get(i)); }

    String resumo() { return tela.resumo(); }

    int distancia(int i, int j) {
        return Math.abs(x.get(i) - x.get(j)) + Math.abs(y.get(i) - y.get(j));
    }

    /** Uma casa onde cabe alguém: sem parede e sem ninguém de pé. */
    boolean livre(int cx, int cy) {
        if (chao.fechado(cx, cy)) return false;
        for (int i = 0; i < tipo.size(); i++) {
            if (vida.get(i) > 0 && x.get(i) == cx && y.get(i) == cy) return false;
        }
        return true;
    }

    /** Os adversários de pé que alguém consegue ver, na ordem da lista. Quem está de tocaia só é visto de perto. */
    List<Integer> adversarios(int i) {
        List<Integer> dePe = new ArrayList<>(), vistos = new ArrayList<>();
        for (int j = 0; j < tipo.size(); j++) {
            if (vida.get(j) <= 0 || x.get(j) < 0 || heroi(j) == heroi(i) || !tipoDe(j).briga()) continue;
            dePe.add(j);
            if (estado.get(j).vistoDe(distancia(i, j))) vistos.add(j);
        }
        return vistos.isEmpty() ? dePe : vistos;   // só sobrou quem se esconde: vai assim mesmo
    }

    /** O adversário mais perto, ou -1 se não há nenhum de pé. */
    int alvoMaisPerto(int i) {
        int alvo = -1;
        for (int j : adversarios(i)) if (alvo == -1 || distancia(i, j) < distancia(i, alvo)) alvo = j;
        return alvo;
    }

    /** O que alguém faria se a vez fosse dele agora. Só pergunta: é preciso haver adversário. */
    Plano plano(int i) { return jeito.get(i).decidir(new OlharNaMesa(this, i)); }

    // ------------------------------------------------------------ a batalha

    void batalha(int maximo) {
        diario.abrir();
        diario.dizer(tela.desenho());
        for (Parte esquadrao : esquadroes.todos()) diario.dizer(tela.arvore(esquadrao));
        while (rodada < maximo && !acabou()) {
            diario.dizer("-- rodada " + (rodada + 1));
            turno();
            diario.dizer(tela.desenho());
            for (Parte esquadrao : esquadroes.todos()) diario.dizer(tela.linha(esquadrao));
            diario.dizer("vivos: " + vivos() + ", ouro: " + cofre.ouro());
        }
        if (!acabou()) diario.dizer("ninguém venceu em " + maximo + " rodadas");
        diario.dizer(resumo());
    }

    /** O dado da mesa, para quem não trouxe outro. */
    int jogarDado(int menor, int maior) { return dado.entre(menor, maior); }

    /** A batalha inteira, com a última fala da página no fim. */
    String texto() { return diario.texto(fala); }

    /** Uma rodada inteira: a vez de cada um, na ordem da lista. */
    void turno() {
        do vezSeguinte(dado); while (proxima != 0);
    }

    /**
     * A vez de quem vem depois na lista, jogada com o dado que se entregar. A primeira vez de cada rodada
     * gasta as lamparinas. Devolve o nome de quem jogou, ou "" se ninguém podia jogar.
     */
    String vezSeguinte(Dado dado) {
        if (proxima == 0) {
            rodada++;
            boolean esvaziou = cofre.acenderLamparinas();
            aconteceu(new Fato.ComecouRodada(rodada, cofre.ouro()));
            if (esvaziou) apagarLamparinas();
        }
        pularQuemNaoJoga();
        if (proxima == tipo.size()) {
            proxima = 0;
            return "";
        }
        int i = proxima++;
        sofrerVeneno(i);
        VezNaMesa vez = VezNaMesa.de(this, i, dado);
        estado.set(i, estado.get(i).vez(vez));   // o estado joga e diz qual vem depois
        if (vez.parou()) {
            proxima = 0;                         // a batalha acabou no meio da rodada
            return nome.get(i);
        }
        cairPedra(i);
        pularQuemNaoJoga();
        if (proxima == tipo.size()) proxima = 0;   // não sobrou ninguém para jogar nesta rodada
        return nome.get(i);
    }

    /** Quem caiu ou ainda não entrou no mapa não joga. */
    private void pularQuemNaoJoga() {
        while (proxima < tipo.size() && (vida.get(proxima) <= 0 || x.get(proxima) < 0)) proxima++;
    }

    private void apagarLamparinas() {
        aconteceu(new Fato.EsvaziouOCofre());
        for (int i = 0; i < tipo.size(); i++) perderOOuro(i);
    }

    /** Sai só a camada de ouro, esteja onde estiver na pilha. */
    void perderOOuro(int i) {
        if (!tipoDe(i).leva(Equipado::deOuro)) return;
        regra.set(i, tipoDe(i).sem(Equipado::deOuro));
        aconteceu(new Fato.PerdeuOOuro(nome.get(i)));
    }

    /** Tira vida e conta o que houve, já com a vida que sobrou. O golpe, o veneno e a armadilha passam por aqui. */
    void ferir(int i, int dano, IntFunction<Fato.Ferimento> comVida) {
        mudarVida(i, vida.get(i) - dano);
        Fato.Ferimento houve = comVida.apply(Math.max(0, vida.get(i)));
        aconteceu(houve);
        if (vida.get(i) > 0) return;
        aconteceu(new Fato.Caiu(nome.get(i), houve.de(), houve.com()));
        estado.set(i, new Caido());   // de qualquer estado: o veneno, o golpe e a pedra também derrubam
    }

    void sofrerVeneno(int i) {
        if (veneno.get(i) == 0) return;
        veneno.set(i, veneno.get(i) - 1);
        ferir(i, 1, resta -> new Fato.SofreuVeneno(nome.get(i), 1, resta));
    }

    /** Perde a próxima vez. Quem já estava atordoado continua como estava. */
    void atordoar(int i) { estado.set(i, estado.get(i).desequilibrar()); }

    /** Quem está mal e tem uma poção gasta a vez para beber. */
    boolean bebePocao(int i) {
        if (!item.get(i).equals("poção") || !malFerido(i)) return false;
        int cura = Math.min(8, vidaCheia.get(i) - vida.get(i));
        mudarVida(i, vida.get(i) + cura);
        veneno.set(i, 0);
        item.set(i, "");
        aconteceu(new Fato.BebeuPocao(nome.get(i), vida.get(i)));
        return true;
    }

    /** Quem sabe curar gasta a vez com o companheiro mal ferido que estiver a até duas casas. */
    boolean socorre(int i) {
        int cura = tipoDe(i).cura();
        if (cura == 0) return false;
        for (int j = 0; j < tipo.size(); j++) {
            if (vida.get(j) <= 0 || x.get(j) < 0 || heroi(j) != heroi(i)) continue;
            if (distancia(i, j) > 2 || !malFerido(j)) continue;
            mudarVida(j, Math.min(vidaCheia.get(j), vida.get(j) + cura));
            veneno.set(j, 0);
            aconteceu(new Fato.Cuidou(nome.get(i), nome.get(j), vida.get(j)));
            return true;
        }
        return false;
    }

    /** Quem tem o óleo gasta a vez e a jarra com o adversário que estiver a até três casas. */
    boolean jogaOleo(int i, int alvo) { return jogaOleo(i, alvo, dado); }

    boolean jogaOleo(int i, int alvo, Dado dado) {
        if (!item.get(i).equals("óleo") || distancia(i, alvo) > 3) return false;
        item.set(i, "");
        Parte esquadrao = esquadraoDe(alvo);
        aconteceu(new Fato.JogouOleo(nome.get(i), tipo.get(i), esquadrao.nome()));
        Golpe fogo = new Golpe("óleo aceso", dado.entre(4, 8), Elemento.FOGO);   // um número só, para todos
        esquadrao.cada(j -> queimar(j, i, fogo));
        return true;
    }

    void queimar(int j, int quemJogou, Golpe fogo) {
        if (vida.get(j) <= 0 || x.get(j) < 0) return;
        int dano = Regras.dano(danos, fogo, false, tipoDe(j));
        if (dano == 0) {
            aconteceu(new Fato.EscapouDoFogo(nome.get(j)));
            return;
        }
        ferir(j, dano, resta -> new Fato.Queimou(nome.get(j), nome.get(quemJogou), dano, resta));
        if (vida.get(j) <= 0) tipoDe(j).aoCair(new QuedaNaMesa(this, j));
    }

    /** Quem começa a vez na lama atola: não anda nesta vez, e o chão embaixo dele firma. Quem voa passa por cima. */
    boolean atolar(int i) {
        if (chao.em(x.get(i), y.get(i)) != ',' || tipoDe(i).voa()) return false;
        aconteceu(new Fato.Atolou(nome.get(i)));
        chao.limpar(x.get(i), y.get(i));
        return true;
    }

    /** Quem conhece o chão mostra onde pisar: a lama firma na casa dela e nas que estão do lado. */
    void firmar(int i) {
        boolean achou = false;
        for (int cy = y.get(i) - 1; cy <= y.get(i) + 1; cy++) {
            for (int cx = x.get(i) - 1; cx <= x.get(i) + 1; cx++) {
                if (chao.em(cx, cy) != ',') continue;
                chao.limpar(cx, cy);
                achou = true;
            }
        }
        if (achou) aconteceu(new Fato.MostrouOndePisar(nome.get(i)));
    }

    /** Anda até ficar do lado do alvo, ou até acabarem os passos do tipo. */
    void andar(int i, int alvo) { andar(i, casa(alvo), 1); }

    /** Anda na direção da casa até a distância pedida (0 é chegar nela), ou até acabarem os passos. */
    void andar(int i, Casa destino, int perto) {
        int passo = tipoDe(i).passo();
        while (casa(i).ate(destino) > perto && passo > 0) {
            int nx = x.get(i), ny = y.get(i);
            if (x.get(i) < destino.x()) nx = nx + 1;
            else if (x.get(i) > destino.x()) nx = nx - 1;
            else if (y.get(i) < destino.y()) ny = ny + 1;
            else ny = ny - 1;
            if (chao.fechado(nx, ny)) {
                // bateu na parede: tenta pelo outro lado
                nx = x.get(i);
                ny = y.get(i);
                if (y.get(i) < destino.y()) ny = ny + 1;
                else if (y.get(i) > destino.y()) ny = ny - 1;
                else if (!chao.fechado(x.get(i), y.get(i) + 1)) ny = ny + 1;
                else ny = ny - 1;
                if (chao.fechado(nx, ny)) break;   // encurralado
            }
            x.set(i, nx);
            y.set(i, ny);
            passo--;
            // a água cansa, menos quem voa
            if (chao.em(nx, ny) == '~' && !tipoDe(i).voa()) passo--;
            if (!pisar(i)) break;
        }
    }

    /** O que há no chão age sobre quem chegou. Devolve false se a armadilha derrubou. */
    boolean pisar(int i) {
        int cx = x.get(i), cy = y.get(i);
        if (chao.em(cx, cy) == '^' && tipoDe(i).desarma()) {
            aconteceu(new Fato.DesmontouArmadilha(nome.get(i)));
            chao.limpar(cx, cy);
            return true;
        }
        if (chao.em(cx, cy) == '^' && !tipoDe(i).voa()) {
            ferir(i, 3, resta -> new Fato.PisouNaArmadilha(nome.get(i), 3, resta));
            chao.limpar(cx, cy);
            return vida.get(i) > 0;
        }
        if (chao.em(cx, cy) == 'p' && pega(i)) {
            item.set(i, "poção");
            aconteceu(new Fato.PegouPocao(nome.get(i)));
            chao.limpar(cx, cy);
        }
        if (chao.em(cx, cy) == 'o' && pega(i)) {
            item.set(i, "óleo");
            aconteceu(new Fato.PegouOleo(nome.get(i)));
            chao.limpar(cx, cy);
        }
        if (chao.em(cx, cy) == 'f' && pega(i)) {
            regra.set(i, new ComFogo(tipoDe(i)));
            aconteceu(new Fato.AcendeuAEspada(nome.get(i)));
            chao.limpar(cx, cy);
        }
        return true;
    }

    /** Teto solto: quem termina a vez embaixo dele leva 2. O teto continua solto. */
    void cairPedra(int i) {
        if (vida.get(i) <= 0 || chao.em(x.get(i), y.get(i)) != '!') return;
        ferir(i, 2, resta -> new Fato.LevouPedra(nome.get(i), 2, resta));
    }

    /** Quem conhece a correnteza bate mais forte dentro dela. */
    Golpe ajudaDaAgua(int i, Golpe golpe) {
        int forca = tipoDe(i).naAgua();
        if (forca == 0 || golpe.dano() == 0 || chao.em(x.get(i), y.get(i)) != '~') return golpe;
        return new Golpe(golpe.arma(), golpe.dano() + forca, golpe.elemento());
    }

    /** O golpe da vez, com o dado de quem perguntou. Não mexe em nada na mesa. */
    Golpe golpeDaVez(int i, int alvo, Dado qual) {
        return ajudaDaAgua(i, tipoDe(i).golpe(qual, distancia(i, alvo)));
    }

    /** Entre quanto e quanto sai o golpe, se ele sair agora. O dado da batalha não é jogado. */
    Previsao prever(int i) {
        int alvo = vida.get(i) <= 0 || adversarios(i).isEmpty() ? Plano.NINGUEM : plano(i).alvo();
        if (alvo == Plano.NINGUEM) return new Previsao(nome.get(i), "", "", 0, 0);
        Golpe fraco = golpeDaVez(i, alvo, (menor, maior) -> menor);
        Golpe forte = golpeDaVez(i, alvo, (menor, maior) -> maior);
        boolean raiva = malFerido(i);
        return new Previsao(nome.get(i), nome.get(alvo), forte.arma(),
                Regras.dano(danos, fraco, raiva, tipoDe(alvo)), Regras.dano(danos, forte, raiva, tipoDe(alvo)));
    }

    void atacar(int i, int alvo) { atacar(i, alvo, dado); }

    void atacar(int i, int alvo, Dado dado) {
        int distancia = distancia(i, alvo);
        Golpe golpe = golpeDaVez(i, alvo, dado);
        if (golpe.dano() > 0 && tipoDe(i).naAgua() > 0 && chao.em(x.get(i), y.get(i)) == '~') {
            aconteceu(new Fato.TeveAjudaDaAgua(nome.get(i)));
        }
        int dano = Regras.dano(danos, golpe, malFerido(i), tipoDe(alvo));
        // água apaga o fogo
        if (golpe.elemento() == Elemento.FOGO && chao.em(x.get(i), y.get(i)) == '~') {
            regra.set(i, tipoDe(i).sem(item -> item instanceof ComFogo));
            aconteceu(new Fato.ApagouAEspada(nome.get(i)));
        }
        if (dano > 0) {
            ferir(alvo, dano, resta -> new Fato.LevouGolpe(nome.get(alvo), nome.get(i), tipo.get(i), golpe.arma(), dano, resta));
            if (vida.get(alvo) > 0) tipoDe(i).aoAcertar(new AlvoNaMesa(this, i, alvo), dano);
            else tipoDe(alvo).aoCair(new QuedaNaMesa(this, alvo));
        } else if (distancia <= 1) {
            aconteceu(new Fato.AtacouEmVao(nome.get(i), tipo.get(i), nome.get(alvo)));
        }
    }
}
