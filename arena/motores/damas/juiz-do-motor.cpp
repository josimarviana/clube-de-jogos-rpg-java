// juiz-do-motor.cpp: responde com o motor de damas que você escreveu no livro 1.
// Só usa funções do contrato de lá, o contracts/motor.h.
#include "juiz.h"
#include "motor.h"
using namespace std;

string regras() {
    return "o motor do livro 1";
}

Parecer conferir(const vector<string>& historia, const string& lance) {
    Partida p = nova_partida();
    Lance lido;
    for (const string& antes : historia) {
        if (!de_texto(antes, lido) || !jogar(p, lido)) {
            return {"erro", "a história não fecha: " + antes};
        }
    }
    if (!de_texto(lance, lido)) {
        return {"erro", "não é um lance: " + lance};
    }
    if (!jogar(p, lido)) {
        return {"não", "não vale: " + lance};
    }
    string certo = para_texto(p.historico.back());
    if (certo != lance) {
        return {"não", "o certo é " + certo};
    }
    if (situacao(p) != EM_ANDAMENTO) {
        return {"sim", "acabou"};
    }
    return {"sim", vez(p) == BRANCAS ? "brancas" : "pretas"};
}
