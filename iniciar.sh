#!/usr/bin/env bash
# Sobe tudo em containers Docker: MySQL (banco zerado, se o volume for novo)
# + aplicacao (Spring Boot Java 21 com o Angular embutido no jar, servida na 8080).
# Nenhum script SQL e necessario: o compose cria o banco/tabelas vazios.
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v docker >/dev/null 2>&1; then
  echo "ERRO: Docker nao encontrado nesta maquina. Instale o Docker primeiro." >&2
  exit 1
fi

echo "==> Subindo os containers (mysql + app)..."
docker compose up --build -d

echo "==> Aguardando a aplicacao responder em http://localhost:8080 ..."
for i in $(seq 1 60); do
  if curl -sf -m 2 http://localhost:8080/api/resumo >/dev/null 2>&1; then
    echo "    aplicacao pronta."
    break
  fi
  sleep 3
  if [ "$i" = "60" ]; then
    echo "AVISO: aplicacao nao respondeu a tempo. Veja os logs: docker compose logs -f app" >&2
  fi
done

echo
docker compose ps
echo
echo "Aplicacao (frontend + API): http://localhost:8080"
echo "Logs: docker compose logs -f   |   Parar: ./parar.sh"
