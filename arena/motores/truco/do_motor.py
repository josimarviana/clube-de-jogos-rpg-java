"""do_motor.py: quem leva a vaza, no motor de baralho que você escreveu no livro 3."""
import sys
from pathlib import Path


def ligar(pasta):
    """Devolve (o que conhece, a função que decide), com o baralho/truco.py daquela pasta."""
    raiz = Path(pasta)
    motor = next(p for p in (raiz / "student-engine", raiz / "reference-engine")
                 if (p / "baralho" / "truco.py").exists())
    sys.path[:0] = [str(raiz / "contracts"), str(motor)]
    from contrato import Carta
    from baralho.truco import REGRAS, quem_leva

    def decidir(cartas, mesa, vira):
        vaza = [(j, Carta.de_texto(c)) for j, c in enumerate(cartas)]
        nome = "padrao" if mesa == "mineiro" else "paulista"
        return quem_leva(vaza, REGRAS[nome], Carta.de_texto(vira) if vira else None)

    return "o motor do livro 3", decidir
