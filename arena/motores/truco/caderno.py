"""caderno.py: quem leva a vaza, como está impresso no livro 3.

De onde veio: o programa completo da aula 27 ("Quem vence a vaza"), copiado sem mudar. Ficaram só as regras.
"""
from dataclasses import dataclass, replace

ORDEM = ["4", "5", "6", "7", "Q", "J", "K", "A", "2", "3"]
FIXAS = ["7♦", "A♠", "7♥", "4♣"]                 # do pica-fumo ao zap
NAIPES = ["♦", "♠", "♥", "♣"]                    # do mais fraco ao mais forte


@dataclass(frozen=True)
class Regras:
    nome: str = "mineiro"
    manilha: str = "fixa"                        # ou "vira"


def forca(carta, regras, vira=None):
    valor, naipe = carta[0], carta[1]
    if regras.manilha == "fixa":
        if carta in FIXAS:
            return 10 + FIXAS.index(carta)
    else:
        seguinte = (ORDEM.index(vira[0]) + 1) % 10
        if valor == ORDEM[seguinte]:
            return 10 + NAIPES.index(naipe)
    return ORDEM.index(valor)


def quem_leva(vaza, regras, vira=None):
    maior = max(forca(c, regras, vira) for _, c in vaza)
    topo = [j for j, c in vaza if forca(c, regras, vira) == maior]
    return topo[0] if len({j % 2 for j in topo}) == 1 else None


mineiro = Regras()
paulista = replace(mineiro, nome="paulista", manilha="vira")
