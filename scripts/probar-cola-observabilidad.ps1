[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
$name = 'donatrack-wal-check-' + [Guid]::NewGuid().ToString('N').Substring(0,8)
$volume = $name + '-data'
$traceId = [Guid]::NewGuid().ToString('N')
$spanId = [Guid]::NewGuid().ToString('N').Substring(0,16)
try {
    $config = docker compose config --format json | ConvertFrom-Json
    $network = $config.networks.donnatrack.name
    New-Item -ItemType Directory -Force (Join-Path $repoRoot 'tmp') | Out-Null
    $path = Join-Path $repoRoot "tmp/$name.yaml"
    $collector = @'
receivers:
  otlp:
    protocols:
      http:
        endpoint: 0.0.0.0:4318
extensions:
  file_storage:
    directory: /data
    create_directory: true
exporters:
  otlp/tempo:
    endpoint: no-destination.invalid:4317
    tls:
      insecure: true
    sending_queue:
      storage: file_storage
      queue_size: 100
    retry_on_failure:
      max_elapsed_time: 0s
  otlphttp/loki:
    endpoint: http://no-destination.invalid:3100/otlp
    sending_queue:
      storage: file_storage
      queue_size: 100
    retry_on_failure:
      max_elapsed_time: 0s
service:
  extensions: [file_storage]
  pipelines:
    traces:
      receivers: [otlp]
      exporters: [otlp/tempo]
    logs:
      receivers: [otlp]
      exporters: [otlphttp/loki]
'@
    [IO.File]::WriteAllText($path, $collector, [Text.UTF8Encoding]::new($false))
    docker volume create $volume | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo crear el volumen de prueba.' }
    docker run --rm --network none --mount "type=volume,source=$volume,target=/data" alpine:3.22 chown -R 10001:10001 /data
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo preparar el volumen de prueba.' }
    function Start-TestCollector {
        docker run -d --name $name --network $network -p 127.0.0.1:14318:4318 --mount "type=bind,source=$path,target=/etc/otelcol/config.yaml,readonly" --mount "type=volume,source=$volume,target=/data" otel/opentelemetry-collector-contrib:0.164.0 --config=/etc/otelcol/config.yaml | Out-Null
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo iniciar el Collector de prueba.' }
    }
    Start-TestCollector
    $resource = @{attributes=@(@{key='service.name';value=@{stringValue='observability-wal-smoke'}},@{key='service.namespace';value=@{stringValue='donatrack'}})}
    $now = [long][DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds() * 1000000
    $trace = @{resourceSpans=@(@{resource=$resource;scopeSpans=@(@{scope=@{name='wal-smoke'};spans=@(@{traceId=$traceId;spanId=$spanId;name='wal.restart.recovery';kind=1;startTimeUnixNano=$now.ToString();endTimeUnixNano=($now+1000000).ToString()})})})} | ConvertTo-Json -Depth 20
    $logs = @{resourceLogs=@(@{resource=$resource;scopeLogs=@(@{scope=@{name='wal-smoke'};logRecords=@(@{timeUnixNano=$now.ToString();severityNumber=9;severityText='INFO';body=@{stringValue="WAL recovery $traceId"};traceId=$traceId;spanId=$spanId})})})} | ConvertTo-Json -Depth 20
    $sent = $false
    for($attempt=0;$attempt -lt 30;$attempt++) {
        try {
            Invoke-RestMethod http://127.0.0.1:14318/v1/traces -Method Post -ContentType application/json -Body $trace -TimeoutSec 2 | Out-Null
            Invoke-RestMethod http://127.0.0.1:14318/v1/logs -Method Post -ContentType application/json -Body $logs -TimeoutSec 2 | Out-Null
            $sent=$true
            break
        } catch { Start-Sleep -Seconds 1 }
    }
    if(!$sent) { throw 'El Collector de prueba no acepto los registros.' }
    Start-Sleep -Seconds 3
    docker stop $name | Out-Null
    docker rm $name | Out-Null
    # Same exporter IDs and storage, now with reachable backends.
    $collector=$collector.Replace('no-destination.invalid:4317','tempo:4317').Replace('http://no-destination.invalid:3100/otlp','http://loki:3100/otlp')
    [IO.File]::WriteAllText($path,$collector,[Text.UTF8Encoding]::new($false))
    Start-TestCollector
    $verified=$false
    $logQuery=[Uri]::EscapeDataString('{service_name="observability-wal-smoke"} |= "'+$traceId+'"')
    for($attempt=0;$attempt -lt 30;$attempt++) {
        $traceResponse=docker compose exec -T prometheus wget -qO- "http://tempo:3200/api/traces/$traceId" 2>$null
        $traceExists=$LASTEXITCODE -eq 0
        $logsResponse=docker compose exec -T prometheus wget -qO- "http://loki:3100/loki/api/v1/query_range?query=$logQuery&limit=1" 2>$null
        if($traceExists -and ($logsResponse -join '').Contains($traceId)) {$verified=$true;break}
        Start-Sleep -Seconds 2
    }
    if(!$verified) { throw 'No se recuperaron ambas senales despues del reinicio.' }
    Write-Output "WAL OK: logs y trazas recuperados tras recrear el Collector. trace_id=$traceId"
} finally {
    # Only resources with this invocation's generated name are removed.
    if($name -match '^donatrack-wal-check-[a-f0-9]{8}$') {
        docker rm -f $name 2>$null | Out-Null
        docker volume rm $volume 2>$null | Out-Null
    }
    Pop-Location
}

