[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
$vhost = 'observability-test-' + [Guid]::NewGuid().ToString('N').Substring(0,8)
$keys = @('TEST_RABBIT_PORT','NOTIFICACIONES_SERVICE_URL','SPRING_RABBITMQ_HOST','SPRING_RABBITMQ_VIRTUAL_HOST')
$previous = @{}
foreach($key in $keys) { $previous[$key] = [Environment]::GetEnvironmentVariable($key,'Process') }
try {
    docker compose exec -T -e 'RABBITMQ_CTL_ERL_ARGS=+S 1:1' rabbitmq rabbitmqctl add_vhost $vhost
    if($LASTEXITCODE -ne 0) { throw 'No se pudo crear el vhost de prueba.' }
    docker compose exec -T -e 'RABBITMQ_CTL_ERL_ARGS=+S 1:1' rabbitmq rabbitmqctl set_permissions -p $vhost guest '.*' '.*' '.*'
    if($LASTEXITCODE -ne 0) { throw 'No se pudieron configurar los permisos del vhost.' }
    $env:TEST_RABBIT_PORT = '5672'
    $env:SPRING_RABBITMQ_HOST = '127.0.0.1'
    $env:SPRING_RABBITMQ_VIRTUAL_HOST = $vhost
    $env:NOTIFICACIONES_SERVICE_URL = 'http://127.0.0.1:9'
    & .\mvnw.cmd -B --no-transfer-progress -pl donantes-service,notificaciones-service -am '-Dtest=EstadosRabbitIntegrationTest,NotificacionesRabbitIntegrationTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
    if($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas de integracion RabbitMQ.' }
} finally {
    foreach($key in $keys) { [Environment]::SetEnvironmentVariable($key,$previous[$key],'Process') }
    if($vhost -match '^observability-test-[a-f0-9]{8}$') {
        docker compose exec -T -e 'RABBITMQ_CTL_ERL_ARGS=+S 1:1' rabbitmq rabbitmqctl delete_vhost $vhost
    }
    Pop-Location
}

