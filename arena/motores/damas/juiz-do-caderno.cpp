// juiz-do-caderno.cpp: responde com as regras do caderno.h.
#include "caderno.h"
#include "juiz.h"

string regras() {
    return "regras até a aula 24";
}

// Vazio se o lance foi jogado; senão, o motivo.
string tentar(Partida& p, const string& texto) {
    Lance lance;
    if (!ler_lance(texto, lance)) {
        return "não é um lance: " + texto;
    }
    vector<Lance> possiveis = lances_validos(p);
    vector<Lance> valem = obrigar_captura(possiveis);
    int i = posicao_do_lance(valem, lance);
    if (i == -1) {
        return posicao_do_lance(possiveis, lance) == -1 ? "não vale: " + texto : "a captura é obrigatória";
    }
    if (!sinal_confere(texto, valem[i])) {
        return "o certo é " + texto_do_lance(valem[i]);
    }
    jogar(p, valem[i]);
    return "";
}

Parecer conferir(const vector<string>& historia, const string& lance) {
    Partida p = nova_partida();
    for (const string& antes : historia) {
        string motivo = tentar(p, antes);
        if (!motivo.empty()) {
            return {"erro", "a história não fecha: " + motivo};
        }
    }
    Lance lido;
    if (!ler_lance(lance, lido)) {
        return {"erro", "não é um lance: " + lance};
    }
    string motivo = tentar(p, lance);
    if (!motivo.empty()) {
        return {"não", motivo};
    }
    if (lances_validos(p).empty()) {
        return {"sim", "acabou"};
    }
    return {"sim", p.vez == 'b' ? "brancas" : "pretas"};
}
