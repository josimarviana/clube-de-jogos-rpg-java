// conversa.cpp: o motor de damas vira serviço. Uma linha entra, uma linha sai. Não sabe que existe rede.
// O contrato está em arena/contrato/README.md.
#include "juiz.h"
#include <iostream>
#include <sstream>
using namespace std;

// "1;7;damas;;22-18" vira cinco pedaços. Os vazios também contam.
vector<string> cortar(const string& linha, char onde) {
    vector<string> partes(1);
    for (char letra : linha) {
        if (letra == onde) {
            partes.push_back("");
        } else {
            partes.back() += letra;
        }
    }
    return partes;
}

Parecer responder(const vector<string>& pedido) {
    if (pedido[0] != "1") {
        return {"erro", "só falo a versão 1"};
    }
    if (pedido.size() != 5) {
        return {"erro", "o pedido tem 5 campos"};
    }
    if (pedido[2] == "oi") {
        return {"sim", "damas, " + regras()};
    }
    if (pedido[2] != "damas") {
        return {"erro", "aqui só se joga damas"};
    }
    vector<string> historia;
    istringstream fluxo(pedido[3]);
    string lance;
    while (fluxo >> lance) {
        historia.push_back(lance);
    }
    return conferir(historia, pedido[4]);
}

int main() {
    string linha;
    while (getline(cin, linha)) {                      // a entrada fechou: hora de ir embora
        if (!linha.empty() && linha.back() == '\r') {
            linha.pop_back();
        }
        vector<string> pedido = cortar(linha, ';');
        Parecer p = responder(pedido);
        string numero = pedido.size() > 1 ? pedido[1] : "0";
        cout << "1;" << numero << ";" << p.resposta << ";" << p.detalhe << endl;   // endl: manda já
    }
}
