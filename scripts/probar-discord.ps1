param(
  [string]$BaseUrl = 'http://localhost:8081'
)

$ErrorActionPreference = 'Stop'
$token = $env:API_TOKEN
if (-not $token) {
  $envPath = Join-Path $PSScriptRoot '../.env'
  foreach ($line in Get-Content -LiteralPath $envPath) {
    if ($line -match '^API_TOKEN=(.*)$') {
      $token = $matches[1].Trim().Trim('"').Trim("'")
    }
  }
}
if (-not $token) { throw 'Configurar API_TOKEN en el entorno o en el .env de la raiz.' }

# Esta prueba envia UN mensaje real al canal configurado en n8n.
$payload = @{
  usuario = 'DonaTrack (prueba de integracion)'
  insignia = "Docker + n8n + Discord - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
} | ConvertTo-Json -Compress
$response = Invoke-WebRequest -UseBasicParsing -Method Post `
  -Uri "$($BaseUrl.TrimEnd('/'))/publicaciones/insignia" `
  -Headers @{ 'X-API-Token' = $token } `
  -ContentType 'application/json; charset=utf-8' `
  -Body ([System.Text.Encoding]::UTF8.GetBytes($payload)) -TimeoutSec 30

[pscustomobject]@{
  Fecha = (Get-Date -Format o)
  Estado = [int]$response.StatusCode
  Resultado = $response.Content
}
