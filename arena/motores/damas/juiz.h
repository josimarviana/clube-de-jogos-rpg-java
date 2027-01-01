// juiz.h: o que a conversa pergunta a um motor de damas. Há dois que respondem:
// juiz-do-caderno.cpp, com as regras impressas no livro 1, e juiz-do-motor.cpp, com o motor que você escreveu.
#pragma once
#include <string>
#include <vector>

struct Parecer {
    std::string resposta;      // "sim", "não" ou "erro"
    std::string detalhe;       // quem joga agora, ou o motivo
};

// Que regras este motor conhece? Vai na resposta do "oi".
std::string regras();

// Joga a história do começo e diz se o último lance vale.
Parecer conferir(const std::vector<std::string>& historia, const std::string& lance);
