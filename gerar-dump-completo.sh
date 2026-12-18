#!/usr/bin/env bash
# Gera o dump completo do banco atual (estrutura de todas as tabelas + dados)
# a partir do container igreja-mysql, para importar em outro MySQL.
#
# Uso: ./gerar-dump-completo.sh
# Saida: igreja_db-completo-<data>.sql na raiz do projeto e uma copia em deploy/
set -euo pipefail
cd "$(dirname "$0")"

ARQUIVO="igreja_db-completo-$(date +%F).sql"

if ! docker ps --format '{{.Names}}' | grep -qx 'igreja-mysql'; then
  echo "ERRO: container igreja-mysql nao esta rodando. Suba com: docker compose up -d mysql" >&2
  exit 1
fi

echo "==> Gerando dump completo de igreja_db em $ARQUIVO ..."
docker exec igreja-mysql sh -c \
  'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" \
     --single-transaction --set-gtid-purged=OFF \
     --routines --triggers --events --column-statistics=0 \
     --databases igreja_db' > "$ARQUIVO"

cp "$ARQUIVO" deploy/
echo "==> Dump gerado: $ARQUIVO ($(du -h "$ARQUIVO" | cut -f1)) e copia em deploy/"
echo
echo "Para importar em outro MySQL (banco de destino precisa existir ou ser criado pelo dump):"
echo "  mysql -u root -p < $ARQUIVO"
echo "  # via Docker:"
echo "  docker exec -i <nome-do-container-mysql> mysql -uroot -p<SENHA> < $ARQUIVO"
