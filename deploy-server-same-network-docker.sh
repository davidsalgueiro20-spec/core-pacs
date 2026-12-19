#!/bin/bash

# ==============================================================================
# Script de Implantação do Core PACS no Servidor Linux
# ==============================================================================

# Definições da Imagem e Container
IMAGE_NAME="core-pacs"
TAG="1.0"
CONTAINER_NAME="core-pacs-app"
NETWORK_NAME="pacs-network"
PORT="8026"

# Diretórios e Ficheiros de Configuração no Host (Servidor)
PACS_BASE_DIR="/opt/pacs/datas"
CONFIG_DIR="${PACS_BASE_DIR}/config"
TAR_FILE="${PACS_BASE_DIR}/exports/${IMAGE_NAME}_v${TAG}.tar"

CONFIG_FILE="${CONFIG_DIR}/application.properties"
LICENSE_FILE="${CONFIG_DIR}/license.lic"

# Cores para o output
GREEN='\033[0;32m'
CYAN='\033[0;36m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${CYAN}====================================================${NC}"
echo -e "${CYAN}       INICIANDO IMPLANTAÇÃO DO CORE PACS           ${NC}"
echo -e "${CYAN}====================================================${NC}"

# Verificar se o ficheiro .tar existe no servidor
if [ ! -f "$TAR_FILE" ]; then
    echo -e "${RED}[ERRO] Ficheiro da imagem não encontrado em: ${TAR_FILE}${NC}"
    echo -e "${YELLOW}Certifique-se de que transferiu o ficheiro .tar para a pasta de exportação.${NC}"
    exit 1
fi

# Criar a estrutura de diretórios caso não exista
mkdir -p "$CONFIG_DIR"

# Validar se o application.properties existe
if [ ! -f "$CONFIG_FILE" ]; then
    echo -e "${RED}[ERRO] Ficheiro de configuração ausente: ${CONFIG_FILE}${NC}"
    echo -e "${YELLOW}Crie o ficheiro application.properties na pasta ${CONFIG_DIR} antes de continuar.${NC}"
    exit 1
fi

# Criar o ficheiro de licença vazio se ainda não existir
if [ ! -f "$LICENSE_FILE" ]; then
    echo -e "${YELLOW}[AVISO] Ficheiro license.lic não encontrado. Criando ficheiro vazio...${NC}"
    touch "$LICENSE_FILE"
fi

# Ajustar permissões para garantir que a aplicação Spring Boot possa atualizar o ficheiro via Web Upload
chmod -R 775 "$CONFIG_DIR"

# Parar e remover o container antigo, se estiver em execução
if [ "$(docker ps -aq -f name=^${CONTAINER_NAME}$)" ]; then
    echo -e "${CYAN}[INFO] A parar e remover o container antigo (${CONTAINER_NAME})...${NC}"
    docker stop "$CONTAINER_NAME" > /dev/null 2>&1
    docker rm "$CONTAINER_NAME" > /dev/null 2>&1
fi

# Carregar/Importar a Imagem Docker a partir do ficheiro .tar
echo -e "${GREEN}[INFO] A carregar a imagem Docker a partir de ${TAR_FILE}...${NC}"
docker load -i "$TAR_FILE"

if [ $? -ne 0 ]; then
    echo -e "${RED}[ERRO] Falha ao carregar a imagem Docker com o comando 'docker load'!${NC}"
    exit 1
fi

# Iniciar o Container com os volumes mapeados
echo -e "${GREEN}[INFO] A iniciar o container ${CONTAINER_NAME} na porta ${PORT}...${NC}"

docker run -d \
  --name "$CONTAINER_NAME" \
  --network "$NETWORK_NAME" \
  --restart unless-stopped \
  -p "${PORT}:${PORT}" \
  -v "${CONFIG_FILE}:/app/config/application.properties:ro" \
  -v "${LICENSE_FILE}:/app/config/license.lic:rw" \
  "${IMAGE_NAME}:${TAG}"

if [ $? -eq 0 ]; then
    echo -e "${GREEN}====================================================${NC}"
    echo -e "${GREEN}[SUCESSO] Container implantado e em execução!${NC}"
    echo -e "${GREEN}====================================================${NC}"
    echo -e "${YELLOW}Acompanhe os logs de execução com:${NC} docker logs -f ${CONTAINER_NAME}"
else
    echo -e "${RED}[ERRO] Falha ao iniciar o container Docker!${NC}"
    exit 1
fi