"""Não vai embora quando a entrada fecha."""
import sys
import time

for linha in sys.stdin:
    print("1", linha.split(";")[1], "sim", "", sep=";", flush=True)
time.sleep(600)
