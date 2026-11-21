[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
$previousPassword = $env:SMOKE_DB_PASSWORD
try {
    & .\mvnw.cmd -B --no-transfer-progress -pl donantes-service -am package dependency:build-classpath '-Dmaven.test.skip=true' '-Dmdep.outputFile=target/observability-classpath.txt'
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo preparar el classpath.' }
    $config = docker compose config --format json | ConvertFrom-Json
    $env:SMOKE_DB_PASSWORD = $config.services.'mysql-auth'.environment.MYSQL_ROOT_PASSWORD
    $classpath = [IO.File]::ReadAllText((Join-Path $repoRoot 'donantes-service/target/observability-classpath.txt')).Trim().Replace('\','/')
    $classpath += ';' + (Join-Path $repoRoot 'donantes-service/target/classes').Replace('\','/')
    New-Item -ItemType Directory -Force -Path (Join-Path $repoRoot 'tmp') | Out-Null
    $agent = (Join-Path $repoRoot 'donantes-service/target/otel/opentelemetry-javaagent.jar').Replace('\','/')
    $properties = (Join-Path $repoRoot 'infra/observabilidad/otel-javaagent.properties').Replace('\','/')
    $source = (Join-Path $repoRoot 'scripts/ObservabilidadRabbitJdbcSmoke.java').Replace('\','/')
    $arguments = @(
        '"-javaagent:' + $agent + '"'
        '"-Dotel.javaagent.configuration-file=' + $properties + '"'
        '-Dotel.service.name=observability-smoke'
        '-Dotel.resource.attributes=service.namespace=donatrack'
        '--class-path'
        '"' + $classpath + '"'
        '"' + $source + '"'
    )
    $argFile = Join-Path $repoRoot 'tmp/observability-smoke.args'
    [IO.File]::WriteAllLines($argFile, $arguments, [Text.UTF8Encoding]::new($false))
    & java "@$argFile"
    if ($LASTEXITCODE -ne 0) { throw 'Fallo la prueba de propagacion RabbitMQ/JDBC.' }
} finally {
    if ($null -eq $previousPassword) { Remove-Item Env:SMOKE_DB_PASSWORD -ErrorAction SilentlyContinue }
    else { $env:SMOKE_DB_PASSWORD = $previousPassword }
    Pop-Location
}

