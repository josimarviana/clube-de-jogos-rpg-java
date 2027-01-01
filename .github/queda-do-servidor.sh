# A prova do apêndice: o que aparece no livro é a saída deste roteiro.
set -eu
compose="docker compose --progress quiet -f rabbit/compose.yaml"
avisos() { echo "\$ avisos $*"; java -jar rabbit/target/avisos.jar "$@" | tee -a saida.txt; }
rm -f placar.txt saida.txt
avisos mural
avisos acabou sexta/mesa-1 "Ana e Carla"
avisos acabou sexta/mesa-2 "Bruno e Davi"
echo "-- o servidor é derrubado --"
$compose kill
avisos acabou sexta/mesa-3 "Ana e Carla" || echo "(saiu com erro)"
echo "-- o servidor volta --"
$compose up -d --wait
avisos acabou sexta/mesa-3 "Ana e Carla"
echo "-- o contêiner é apagado, e o volume fica --"
$compose down
$compose up -d --wait
avisos entregar
avisos acabou sexta/mesa-1 "Ana e Carla"
avisos entregar
avisos mural
cat placar.txt
diff saida.txt - <<'FIM'
avisos para o mural: 0
avisos na fila: 1
avisos na fila: 2
o servidor de mensagens não respondeu
avisos na fila: 3
avisos que saíram: 3
avisos na fila: 1
avisos que saíram: 1
no mural: Ana e Carla (sexta/mesa-1/fim)
no mural: Bruno e Davi (sexta/mesa-2/fim)
no mural: Ana e Carla (sexta/mesa-3/fim)
no mural: Ana e Carla (sexta/mesa-1/fim)
avisos para o mural: 4
FIM
test "$(wc -l < placar.txt)" -eq 3
