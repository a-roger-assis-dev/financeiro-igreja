#!/usr/bin/env bash
# Para os containers (os dados do banco ficam no volume e NAO sao apagados).
set -euo pipefail
cd "$(dirname "$0")"
docker compose down
echo "Containers parados. Dados preservados no volume 'igreja_mysql_data'."
echo "Para zerar o banco na proxima subida: docker compose down -v"
