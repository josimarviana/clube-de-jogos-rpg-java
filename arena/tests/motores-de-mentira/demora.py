"""Responde certo, mas demora 1 segundo quando a jogada é "devagar", e não responde quando é "nunca"."""
import sys
import time

for linha in sys.stdin:
    campos = linha.rstrip("\r\n").split(";")
    if campos[4] == "devagar":
        time.sleep(1)
    if campos[4] == "nunca":
        time.sleep(600)
    print("1", campos[1], "sim", campos[4], sep=";", flush=True)
