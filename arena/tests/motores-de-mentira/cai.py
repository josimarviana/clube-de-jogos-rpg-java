"""Responde certo, mas cai quando a jogada é "cai". O detalhe é o número deste programa no sistema."""
import os
import sys

for linha in sys.stdin:
    campos = linha.rstrip("\r\n").split(";")
    if campos[4] == "cai":
        os._exit(1)
    print("1", campos[1], "sim", os.getpid(), sep=";", flush=True)
