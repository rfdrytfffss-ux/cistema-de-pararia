#!/bin/bash

echo "Compilando o projeto..."

# Cria o diretório bin se não existir
mkdir -p bin

# Compila todos os arquivos .java
javac -d bin src/**/*.java src/*.java

if [ $? -eq 0 ]; then
    echo "Compilação concluída com sucesso!"
else
    echo "Erro na compilação!"
fi
