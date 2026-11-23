[CmdletBinding()]
param([switch]$RequireDockerMetrics)
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
try {
    $config = docker compose config --format json | ConvertFrom-Json
    if ($LASTEXITCODE -ne 0) { throw 'Compose invalido.' }
    $credentials = $config.services.grafana.environment
    $encoded = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes(
        $credentials.GF_SECURITY_ADMIN_USER + ':' + $credentials.GF_SECURITY_ADMIN_PASSWORD))
    $headers = @{Authorization = "Basic $encoded"}
    $base = 'http://127.0.0.1:' + $config.services.grafana.ports[0].published
    $sources = Invoke-RestMethod "$base/api/datasources" -Headers $headers
    foreach ($uid in @('loki','prometheus','tempo')) {
        if (!($sources | Where-Object uid -eq $uid)) { throw "Falta la fuente $uid." }
    }
    foreach ($uid in @('donatrack-infra','donatrack-containers','donatrack-databases','donatrack-services','donatrack-business','donatrack-planning')) {
        $dashboard = Invoke-RestMethod "$base/api/dashboards/uid/$uid" -Headers $headers
        Write-Output "Dashboard OK: $($dashboard.dashboard.title)"
    }
    foreach ($uid in @('loki','prometheus')) {
        $health = Invoke-RestMethod "$base/api/datasources/uid/$uid/health" -Headers $headers
        if ($health.status -ne 'OK') { throw "Fuente no saludable: $uid" }
        Write-Output "Fuente OK: $uid"
    }
    # Tempo's datasource does not implement Grafana's /health API.
    $traces = Invoke-RestMethod "$base/api/datasources/proxy/uid/tempo/api/search?limit=1" -Headers $headers
    Write-Output "Fuente OK: tempo (search)"
    $queries = [ordered]@{
        jvm = 'count(jvm_memory_used_bytes)'
        operations = 'count(donatrack_operation_duration_seconds_count)'
        outboxes = 'count(donatrack_outbox_pending)'
        mysql = 'count(count by (db_instance) ({__name__=~"mysql_query_client_count(_total)?",db_instance!=""})) == 5'
        mongodb = 'count({__name__=~"mongodb_operation_count(_total)?",db_instance="mongo-logistica"})'
    }
    if ($RequireDockerMetrics) {
        $queries['docker'] = 'sum(donatrack_docker_scrape_success)'
        $queries['container_resources'] = 'count({__name__=~"container_cpu_utilization(_ratio)?",container_name!=""})'
    }
    foreach ($entry in $queries.GetEnumerator()) {
        $query = [Uri]::EscapeDataString($entry.Value)
        $result = Invoke-RestMethod "$base/api/datasources/proxy/uid/prometheus/api/v1/query?query=$query" -Headers $headers
        if (!$result.data.result.Count -or [double]$result.data.result[0].value[1] -le 0) {
            throw "Sin datos para $($entry.Key). Esperar dos intervalos de exportacion y revisar Collector."
        }
        Write-Output "Metricas OK: $($entry.Key)"
    }
    $query = [Uri]::EscapeDataString('{service_namespace="donatrack"}')
    $logs = Invoke-RestMethod "$base/api/datasources/proxy/uid/loki/loki/api/v1/query_range?query=$query&limit=1" -Headers $headers
    if (!$logs.data.result.Count) { throw 'No hay logs recientes del sistema en Loki.' }
    Write-Output 'Logs OK: Loki'
    $rules = Invoke-RestMethod "$base/api/datasources/proxy/uid/prometheus/api/v1/rules" -Headers $headers
    if (!($rules.data.groups | Where-Object name -eq 'donatrack')) { throw 'Faltan reglas de alerta.' }
    Write-Output 'Alertas OK: reglas DonaTrack cargadas (sin notificaciones externas)'
} finally {
    Pop-Location
}

