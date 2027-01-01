# A prova do apêndice: o que aparece no livro é a saída deste roteiro.
set -euo pipefail
compose="docker compose --progress quiet -f rabbit/compose.yaml"
avisos() { echo "\$ avisos $*"; java -jar rabbit/target/avisos.jar "$@" | tee -a saida.txt; }
rm -f placar.txt saida.txt
avisos preparar
sleep 10      # fila nova: se o servidor cair nos primeiros segundos, ele a esquece (github.com/rabbitmq/ra, 714)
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
avisos acabou sexta/mesa-2 "Ana e Carla"
avisos entregar
avisos telao
avisos entregar      # as recusadas continuam lá para outro programa
cat placar.txt
diff saida.txt - <<'FIM'
as filas estão prontas
avisos na fila: 1
avisos na fila: 2
o servidor de mensagens não respondeu
avisos na fila: 3
avisos que saíram: 3
avisos na fila: 1
avisos na fila: 2
avisos que saíram: 2
recusados, para alguém olhar: 1
no telão: Ana e Carla (sexta/mesa-1/fim)
no telão: Bruno e Davi (sexta/mesa-2/fim)
no telão: Ana e Carla (sexta/mesa-3/fim)
no telão: Ana e Carla (sexta/mesa-1/fim)
no telão: Ana e Carla (sexta/mesa-2/fim)
avisos para o telão: 5
avisos que saíram: 0
recusados, para alguém olhar: 1
FIM
test "$(wc -l < placar.txt)" -eq 3
echo "-- o que a tela de administração mostra --"
senha=$(cut -d= -f2 rabbit/.env)
curl -s -u "clube:$senha" http://127.0.0.1:15672/api/queues | python3 -c 'import json,sys; [print(f["name"], f["type"], f["state"], sep="  ") for f in json.load(sys.stdin)]'
