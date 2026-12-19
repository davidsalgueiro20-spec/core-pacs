# ==========================================
# Script de Automação Docker - Core PACS
# ==========================================

# Configurações do Projeto
$IMAGE_NAME = "core-pacs"
$TAG = "1.0"
$CONTAINER_NAME = "core-pacs-app"
$PORT = "8026"

# Configurações de Exportação da Imagem
$EXPORT_DIR = "C:\pacs_datas\exports"
$EXPORT_FILENAME = "${IMAGE_NAME}_v${TAG}.tar"
$EXPORT_FULL_PATH = Join-Path -Path $EXPORT_DIR -ChildPath $EXPORT_FILENAME

# Caminhos de Configuração Externos na Máquina Host
$CONFIG_PATH = "C:\pacs_datas\config\application.properties"
$LICENSE_PATH = "C:\pacs_datas\config\license.lic"

# Verifica se o ficheiro de configuração existe
if (-not (Test-Path $CONFIG_PATH)) {
    Write-Host "[ERRO] Ficheiro de configuracao nao encontrado em: $CONFIG_PATH" -ForegroundColor Red
    Write-Host "Crie a pasta 'config' e coloque o 'application.properties' nela antes de continuar." -ForegroundColor Yellow
    exit 1
}

# Para e remove o container antigo se estiver a rodar
if (docker ps -a --format '{{.Names}}' | Select-String -Pattern "^$CONTAINER_NAME$") {
    Write-Host "[INFO] A parar e remover container antigo ($CONTAINER_NAME)..." -ForegroundColor Cyan
    docker stop $CONTAINER_NAME | Out-Null
    docker rm $CONTAINER_NAME | Out-Null
}

# Faz o Build da imagem Docker
Write-Host "[INFO] A iniciar o build da imagem Docker (${IMAGE_NAME}:${TAG})..." -ForegroundColor Green
docker build -t "${IMAGE_NAME}:${TAG}" .

if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERRO] Falha no build da imagem Docker!" -ForegroundColor Red
    exit 1
}

# Salva a Imagem Docker em Ficheiro .tar para Exportação
if (-not (Test-Path $EXPORT_DIR)) {
    New-Item -ItemType Directory -Path $EXPORT_DIR | Out-Null
}

Write-Host "[INFO] A exportar a imagem Docker para: $EXPORT_FULL_PATH..." -ForegroundColor Cyan
docker save -o $EXPORT_FULL_PATH "${IMAGE_NAME}:${TAG}"

if ($LASTEXITCODE -eq 0) {
    Write-Host "[SUCESSO] Imagem exportada com sucesso!" -ForegroundColor Green
} else {
    Write-Host "[AVISO] Falha ao exportar a imagem .tar, mas o processo continuara." -ForegroundColor Yellow
}

# Executa o Container Localmente com os Volumes
Write-Host "[INFO] A iniciar o container ($CONTAINER_NAME) na porta $PORT..." -ForegroundColor Green

docker run -d `
  --name $CONTAINER_NAME `
  --network pacs-network `
  -p "${PORT}:${PORT}" `
  -v "${CONFIG_PATH}:/app/config/application.properties:ro" `
  -v "${LICENSE_PATH}:/app/config/license.lic" `
  "${IMAGE_NAME}:${TAG}"

if ($LASTEXITCODE -eq 0) {
    Write-Host "[SUCESSO] Container a rodar com sucesso!" -ForegroundColor Green
    Write-Host "Acompanhe os logs com o comando: docker logs -f $CONTAINER_NAME" -ForegroundColor Yellow
    Write-Host "Ficheiro pronto para transferir para o servidor: $EXPORT_FULL_PATH" -ForegroundColor Cyan
} else {
    Write-Host "[ERRO] Falha ao iniciar o container!" -ForegroundColor Red
}