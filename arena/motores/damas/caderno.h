// caderno.h: as regras das damas como estão impressas no livro 1.
// De onde veio cada linha: o programa completo da aula 21 ("Comandos em texto"), copiado sem mudar,
// e a obrigar_captura da aula 24 ("Testar antes de confiar"). Uma linha foi adaptada para juntar as
// duas aulas: a obrigar_captura pergunta se a lista de tomadas está vazia, e não se o número é maior que zero.
// Faltam a captura em cadeia, a lei da maioria e a dama que voa, da aula 30: essas estão no SEU motor.
#pragma once
#include <cstdlib>
#include <string>
#include <vector>
using namespace std;

const int LADO = 8;                    // linhas e colunas
const int CASAS = 32;                  // casas escuras, de 1 a 32
const int CASAS_POR_LINHA = 4;


struct Peca {
    char cor = 'b';                    // 'b' ou 'p'
    bool dama = false;
    int casa = 0;                      // 1 a 32; 0 é "fora do tabuleiro"
};

struct Lance {
    int origem = 0;
    int destino = 0;
    vector<int> paradas;               // as casas do meio de uma cadeia
    vector<Peca> tomadas;              // as fichas das peças capturadas
};

struct Partida {
    vector<string> tabuleiro;
    char vez = 'b';
    vector<Lance> historico;           // do primeiro lance ao último
    vector<vector<string>> antes;      // o tabuleiro antes de cada lance
};

bool casa_existe(int casa) {
    return casa >= 1 && casa <= CASAS;
}

int linha_da_casa(int casa) {
    return (casa - 1) / CASAS_POR_LINHA;
}

int coluna_da_casa(int casa) {
    int na_linha = (casa - 1) % CASAS_POR_LINHA;   // 0 a 3
    if (linha_da_casa(casa) % 2 == 0) {
        return 2 * na_linha + 1;
    }
    return 2 * na_linha;
}

vector<string> tabuleiro_inicial() {
    vector<string> t(LADO, string(LADO, '.'));
    for (int casa = 1; casa <= CASAS; casa++) {
        if (casa <= 12) {
            t[linha_da_casa(casa)][coluna_da_casa(casa)] = 'p';
        } else if (casa >= 21) {
            t[linha_da_casa(casa)][coluna_da_casa(casa)] = 'b';
        }
    }
    return t;
}

// As casas de um lance como 22-18; vetor vazio se o texto não é um lance (cap. 14).
vector<int> ler_jogada(const string& texto) {
    vector<int> nenhuma;
    vector<int> casas;
    string numero = "";
    char separador = ' ';
    for (int i = 0; i <= (int)texto.size(); i++) {
        bool acabou = i == (int)texto.size();
        if (!acabou && texto[i] >= '0' && texto[i] <= '9') {
            numero += texto[i];
        } else {
            if (numero.empty() || numero.size() > 2 || !casa_existe(stoi(numero))) {
                return nenhuma;
            }
            casas.push_back(stoi(numero));
            numero = "";
            if (!acabou) {
                if (texto[i] != '-' && texto[i] != 'x') {
                    return nenhuma;
                }
                if (separador != ' ' && texto[i] != separador) {
                    return nenhuma;
                }
                separador = texto[i];
            }
        }
    }
    if (casas.size() < 2 || (separador == '-' && casas.size() > 2)) {
        return nenhuma;
    }
    return casas;
}

char cor_da_peca(char peca) {
    if (peca == 'B') {
        return 'b';
    }
    if (peca == 'P') {
        return 'p';
    }
    return peca;
}

// O lance simples vale para quem tem a vez? Aceita qualquer número de casa.
bool jogada_valida(const vector<string>& t, char vez, int origem, int destino) {
    if (!casa_existe(origem) || !casa_existe(destino)) {
        return false;
    }
    char peca = t[linha_da_casa(origem)][coluna_da_casa(origem)];
    if (cor_da_peca(peca) != vez) {
        return false;                                  // vazia ou do adversário
    }
    if (t[linha_da_casa(destino)][coluna_da_casa(destino)] != '.') {
        return false;                                  // ocupada
    }
    int dl = linha_da_casa(destino) - linha_da_casa(origem);
    int dc = coluna_da_casa(destino) - coluna_da_casa(origem);
    if (abs(dl) != 1 || abs(dc) != 1) {
        return false;                                  // não é um passo na diagonal
    }
    if (peca == 'b') {
        return dl == -1;                               // brancas sobem
    }
    if (peca == 'p') {
        return dl == 1;                                // pretas descem
    }
    return true;                                       // dama: os dois sentidos
}

// A captura de uma peça só vale para quem tem a vez? Aceita qualquer número de casa.
bool captura_valida(const vector<string>& t, char vez, int origem, int destino) {
    if (!casa_existe(origem) || !casa_existe(destino)) {
        return false;
    }
    int lo = linha_da_casa(origem);
    int co = coluna_da_casa(origem);
    int ld = linha_da_casa(destino);
    int cd = coluna_da_casa(destino);
    if (cor_da_peca(t[lo][co]) != vez || t[ld][cd] != '.') {
        return false;
    }
    if (abs(ld - lo) != 2 || abs(cd - co) != 2) {
        return false;                                  // não é um salto na diagonal
    }
    char no_meio = t[(lo + ld) / 2][(co + cd) / 2];
    return no_meio != '.' && cor_da_peca(no_meio) != vez;
}

// Leva a peça de origem para destino. Só para casas que existem.
void mover(vector<string>& t, int origem, int destino) {
    char peca = t[linha_da_casa(origem)][coluna_da_casa(origem)];
    t[linha_da_casa(origem)][coluna_da_casa(origem)] = '.';
    t[linha_da_casa(destino)][coluna_da_casa(destino)] = peca;
}

// O peão que está na última linha do seu caminho vira dama. Nos outros casos, nada muda.
void promover(vector<string>& t, int casa) {
    char& peca = t[linha_da_casa(casa)][coluna_da_casa(casa)];
    if (peca == 'b' && linha_da_casa(casa) == 0) {
        peca = 'B';
    } else if (peca == 'p' && linha_da_casa(casa) == LADO - 1) {
        peca = 'P';
    }
}

void passar_a_vez(char& vez) {
    if (vez == 'b') {
        vez = 'p';
    } else {
        vez = 'b';
    }
}

Partida nova_partida() {
    Partida p;
    p.tabuleiro = tabuleiro_inicial();
    return p;                                          // a vez já nasce das brancas
}

// Preenche a ficha com um texto como 22-18 ou 27x18x9. Devolve false se não é um lance.
bool ler_lance(const string& texto, Lance& lance) {
    lance = Lance();                                   // ficha em branco
    vector<int> casas = ler_jogada(texto);
    if (casas.empty()) {
        return false;
    }
    lance.origem = casas.front();
    lance.destino = casas.back();
    for (int i = 1; i < (int)casas.size() - 1; i++) {
        lance.paradas.push_back(casas[i]);
    }
    return true;
}

// A ficha da peça que está na casa. Só para casa ocupada.
Peca peca_da_casa(const vector<string>& t, int casa) {
    char letra = t[linha_da_casa(casa)][coluna_da_casa(casa)];
    Peca peca;
    peca.cor = cor_da_peca(letra);
    peca.dama = letra == 'B' || letra == 'P';
    peca.casa = casa;
    return peca;
}

// A casa entre a origem e o destino de uma captura.
int casa_do_meio(const Lance& lance) {
    int linha = (linha_da_casa(lance.origem) + linha_da_casa(lance.destino)) / 2;
    int coluna = (coluna_da_casa(lance.origem) + coluna_da_casa(lance.destino)) / 2;
    return linha * CASAS_POR_LINHA + coluna / 2 + 1;
}

// Todos os lances que valem para quem tem a vez, cada um com as peças que toma.
vector<Lance> lances_validos(const Partida& p) {
    vector<Lance> lista;                               // começa vazia
    for (int origem = 1; origem <= CASAS; origem++) {
        for (int destino = 1; destino <= CASAS; destino++) {
            Lance lance;                               // uma ficha nova a cada par
            lance.origem = origem;
            lance.destino = destino;
            if (captura_valida(p.tabuleiro, p.vez, origem, destino)) {
                lance.tomadas = {peca_da_casa(p.tabuleiro, casa_do_meio(lance))};
                lista.push_back(lance);
            } else if (jogada_valida(p.tabuleiro, p.vez, origem, destino)) {
                lista.push_back(lance);
            }
        }
    }
    return lista;
}

// Antes:  a lista traz os lances possíveis, cada um com as suas tomadas.
// Depois: se algum captura, voltam todos os que capturam, e só eles;
//         se nenhum captura, volta a lista inteira.
vector<Lance> obrigar_captura(const vector<Lance>& possiveis) {
    vector<Lance> capturas;
    for (const Lance& lance : possiveis) {
        if (!lance.tomadas.empty()) {
            capturas.push_back(lance);
        }
    }
    if (capturas.empty()) {
        return possiveis;
    }
    return capturas;
}

// Em que posição da lista está este lance? -1 se não está.
int posicao_do_lance(const vector<Lance>& lista, const Lance& procurado) {
    for (int i = 0; i < (int)lista.size(); i++) {
        if (lista[i].origem == procurado.origem
                && lista[i].destino == procurado.destino
                && lista[i].paradas == procurado.paradas) {
            return i;
        }
    }
    return -1;                                         // olhou todos
}

// 22-18 ou, se o lance toma peça, 18x11.
string texto_do_lance(const Lance& lance) {
    string separador = "-";
    if (!lance.tomadas.empty()) {
        separador = "x";
    }
    return to_string(lance.origem) + separador + to_string(lance.destino);
}

// O sinal escrito combina com o lance? x é captura, - é passo.
bool sinal_confere(const string& texto, const Lance& lance) {
    bool escreveu_x = texto.find('x') != string::npos;
    return escreveu_x == !lance.tomadas.empty();
}

// Joga o lance e guarda a ficha dele no histórico.
// Se o lance não está na lista dos que valem, devolve false e nada muda.
bool jogar(Partida& p, const Lance& lance) {
    vector<Lance> lista = lances_validos(p);
    int i = posicao_do_lance(lista, lance);
    if (i == -1) {
        return false;
    }
    Lance feito = lista[i];                            // a ficha completa, com as tomadas
    p.antes.push_back(p.tabuleiro);                    // a foto, antes de mexer
    mover(p.tabuleiro, feito.origem, feito.destino);
    for (const Peca& peca : feito.tomadas) {
        p.tabuleiro[linha_da_casa(peca.casa)][coluna_da_casa(peca.casa)] = '.';
    }
    promover(p.tabuleiro, feito.destino);
    passar_a_vez(p.vez);
    p.historico.push_back(feito);
    return true;
}
