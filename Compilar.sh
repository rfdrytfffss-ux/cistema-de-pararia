#!/usr/bin/env bash
set -e

echo "Compilando o projeto..."

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

mkdir -p bin

JAVAC_CMD="$(command -v javac || true)"
if [ -z "$JAVAC_CMD" ]; then
  for candidate in \
    /usr/lib/jvm/default-java/bin/javac \
    /usr/lib/jvm/java-17-openjdk-amd64/bin/javac \
    /usr/lib/jvm/java-21-openjdk-amd64/bin/javac \
    /usr/lib/jvm/java-11-openjdk-amd64/bin/javac \
    /home/adeliedo/.vscode/extensions/redhat.java-1.55.0-linux-x64/jre/21.0.11-linux-x86_64/bin/javac; do
    if [ -x "$candidate" ]; then
      JAVAC_CMD="$candidate"
      break
    fi
  done
fi

if [ -z "$JAVAC_CMD" ]; then
  echo "javac não encontrado. Instale o OpenJDK e tente novamente."
  exit 1
fi

"$JAVAC_CMD" -d bin src/**/*.java src/*.java

echo "Compilação concluída com sucesso!"
