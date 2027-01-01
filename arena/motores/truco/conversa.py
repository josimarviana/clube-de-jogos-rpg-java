"""conversa.py: o truco vira serviço. Uma linha entra, uma linha sai. Não sabe que existe rede.

python3 conversa.py                  com as regras impressas no livro 3 (caderno.py)
python3 conversa.py PASTA-DO-LIVRO-3 com o motor que você escreveu

O contrato está em arena/contrato/README.md.
"""
import sys

import caderno


def do_caderno(cartas, mesa, vira):
    regras = caderno.mineiro if mesa == "mineiro" else caderno.paulista
    return caderno.quem_leva(list(enumerate(cartas)), regras, vira)


def eh_do_truco(carta):
    return len(carta) == 2 and carta[0] in caderno.ORDEM and carta[1] in caderno.NAIPES


def conferir(mesa, jogada, decidir):
    """A resposta e o detalhe para uma vaza de quatro cartas."""
    nome, _, vira = mesa.partition(" ")
    if nome not in ("mineiro", "paulista") or (nome == "paulista") != bool(vira):
        return "erro", "a mesa é mineiro, ou paulista e a vira"
    cartas = jogada.split()
    estranhas = [c for c in cartas + ([vira] if vira else []) if not eh_do_truco(c)]
    if estranhas:
        return "erro", "não é carta do truco: " + estranhas[0]
    if len(cartas) != 4:
        return "não", f"a vaza tem 4 cartas, e vieram {len(cartas)}"
    na_mesa = cartas + ([vira] if vira else [])
    repetidas = [c for c in na_mesa if na_mesa.count(c) > 1]
    if repetidas:
        return "não", "carta repetida: " + repetidas[0]
    levou = decidir(cartas, nome, vira or None)
    return "sim", "cangou" if levou is None else str(levou)


def responder(pedido, conhece, decidir):
    if pedido[0] != "1":
        return "erro", "só falo a versão 1"
    if len(pedido) != 5:
        return "erro", "o pedido tem 5 campos"
    if pedido[2] == "oi":
        return "sim", "truco, " + conhece
    if pedido[2] != "truco":
        return "erro", "aqui só se joga truco"
    return conferir(pedido[3], pedido[4], decidir)


def main():
    conhece, decidir = "regras da aula 27", do_caderno
    if len(sys.argv) > 1:
        from do_motor import ligar
        conhece, decidir = ligar(sys.argv[1])
    sys.stdin.reconfigure(encoding="utf-8")            # no Windows, o costume é outro
    sys.stdout.reconfigure(encoding="utf-8")
    for linha in sys.stdin:                            # a entrada fechou: hora de ir embora
        pedido = linha.rstrip("\r\n").split(";")
        numero = pedido[1] if len(pedido) > 1 else "0"
        resposta, detalhe = responder(pedido, conhece, decidir)
        print("1", numero, resposta, detalhe, sep=";", flush=True)   # flush: manda já


if __name__ == "__main__":
    main()
