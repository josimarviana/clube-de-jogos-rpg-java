"""Responde certo, mas demora 1 segundo quando a jogada é "devagar"."""
import sys
import time

for linha in sys.stdin:
    campos = linha.rstrip("\r\n").split(";")
    if campos[4] == "devagar":
        time.sleep(1)
    print("1", campos[1], "sim", campos[4], sep=";", flush=True)
