#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "========================================"
echo "  Supermercado Pro - Sistema de Gestao"
echo "========================================"
echo ""
echo "Iniciando o sistema..."
echo ""

JAVA_CMD="$(command -v java || true)"
if [ -z "$JAVA_CMD" ]; then
  for candidate in \
    /usr/lib/jvm/default-java/bin/java \
    /usr/lib/jvm/java-17-openjdk-amd64/bin/java \
    /usr/lib/jvm/java-21-openjdk-amd64/bin/java \
    /usr/lib/jvm/java-11-openjdk-amd64/bin/java \
    /home/adeliedo/.vscode/extensions/redhat.java-1.55.0-linux-x64/jre/21.0.11-linux-x86_64/bin/java; do
    if [ -x "$candidate" ]; then
      JAVA_CMD="$candidate"
      break
    fi
  done
fi

if [ -z "$JAVA_CMD" ]; then
  echo "Java não encontrado. Instale o OpenJDK e tente novamente."
  exit 1
fi

exec "$JAVA_CMD" -cp "$SCRIPT_DIR/bin" SupermarketProApp
