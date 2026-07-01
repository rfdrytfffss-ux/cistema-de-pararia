# Supermercado Pro - Versão para Linux

## Requisitos
- Java 17 ou superior instalado no sistema

## Como usar (modo normal)

1. Dê permissão de execução aos scripts:
   ```bash
   chmod +x Iniciar.sh Compilar.sh
   ```

2. Execute o programa:
   ```bash
   ./Iniciar.sh
   ```

## Compilar manualmente (se necessário)

Se precisar recompilar o código:
```bash
./Compilar.sh
```

## Executar automaticamente após login no XFCE

Como o programa tem interface gráfica, a melhor forma é configurá-lo para abrir automaticamente *após* o login na área de trabalho do XFCE:

### Método 1: Usando a ferramenta gráfica do XFCE (recomendado)

1. Abra o menu do XFCE → **Configurações** → **Sessão e Inicialização** (ou Session and Startup)
2. Vá para a aba **Aplicativos de inicialização** (Application Autostart)
3. Clique em **Adicionar** (Add)
4. Preencha os campos:
   - **Nome**: Supermercado Pro
   - **Comando**: /caminho/completo/para/Iniciar.sh (lembre-se de usar o caminho real)
   - **Comentário**: Sistema de gestão de supermercado
5. Clique em **OK**

### Método 2: Criando arquivo .desktop manualmente

Crie um arquivo em `~/.config/autostart/supermarket-pro.desktop` com o seguinte conteúdo:

```ini
[Desktop Entry]
Type=Application
Name=Supermercado Pro
Comment=Sistema de gestão de supermercado
Exec=/caminho/completo/para/meuprograma/Iniciar.sh
Terminal=false
StartupNotify=false
```

Lembre-se de alterar `/caminho/completo/para/meuprograma/ para o caminho real da pasta do programa.

---

## Executar como serviço systemd (sem interface gráfica)

Apenas use esta opção se o programa não precisar de interface gráfica (não recomendado para este programa):

### Passo 1: Edite o arquivo de serviço
Abra o arquivo `supermarket-pro.service` e altere as seguintes linhas:
- `User=seu_usuario`: Troque por seu nome de usuário no Linux
- `WorkingDirectory=/caminho/para/meuprograma`: Troque pelo caminho completo da pasta do programa

### Passo 2: Instale o serviço
```bash
# Copie o arquivo de serviço para o diretório systemd
sudo cp supermarket-pro.service /etc/systemd/system/

# Recarregue o systemd
sudo systemctl daemon-reload

# Habilite o serviço para iniciar com o sistema
sudo systemctl enable supermarket-pro.service

# Inicie o serviço agora
sudo systemctl start supermarket-pro.service
```

### Verificar status do serviço
```bash
sudo systemctl status supermarket-pro.service
```

### Ver logs do serviço
```bash
sudo journalctl -u supermarket-pro.service -f
```

### Parar o serviço
```bash
sudo systemctl stop supermarket-pro.service
```

### Desabilitar o serviço (não iniciar mais com o sistema)
```bash
sudo systemctl disable supermarket-pro.service
```

## Estrutura do projeto
- `src/`: Código-fonte Java
- `bin/`: Arquivos compilados (.class)
- `data/`: Dados do sistema
- `data_backup/`: Backup dos dados
