"""Alguém esqueceu um print de conferência no meio do motor."""
import sys

for linha in sys.stdin:
    campos = linha.rstrip("\r\n").split(";")
    if campos[4] == "espia":
        print("1;0;sim;passei por aqui", flush=True)
    print("1", campos[1], "sim", campos[4], sep=";", flush=True)
