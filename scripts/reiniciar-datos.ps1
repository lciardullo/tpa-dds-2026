#Requires -Version 5.1
<#
.SYNOPSIS
Borra los datos persistidos del entorno Docker Compose de este repositorio.
.DESCRIPTION
Elimina los contenedores y volumenes del proyecto: bases de datos (incluido
admin), RabbitMQ, imagenes cargadas y datos/logs de Traccar. No borra el codigo,
el archivo .env ni las imagenes Docker. No afecta otros proyectos de Compose.
.EXAMPLE
.\scripts\reiniciar-datos.ps1 -WhatIf
.EXAMPLE
.\scripts\reiniciar-datos.ps1 -Levantar
#>
[CmdletBinding(SupportsShouldProcess = $true, ConfirmImpact = 'High')]
param(
    [switch]$Levantar
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$composeFile = Join-Path $repoRoot 'docker-compose.yml'
if (!(Test-Path -LiteralPath $composeFile -PathType Leaf)) {
    throw "No se encontro docker-compose.yml en $repoRoot."
}
if (!(Get-Command docker -ErrorAction SilentlyContinue)) {
    throw 'No se encontro Docker. Instala e inicia Docker Desktop antes de continuar.'
}

$composeArgs = @('compose', '--project-directory', $repoRoot, '--file', $composeFile)
Push-Location -LiteralPath $repoRoot
try {
    & docker @composeArgs config --quiet
    if ($LASTEXITCODE -ne 0) {
        throw 'La configuracion de Compose no es valida. Revisa Docker y el archivo .env.'
    }

    $accion = 'Eliminar contenedores y TODOS sus volumenes de datos, incluida la cuenta admin'
    if (!$PSCmdlet.ShouldProcess($composeFile, $accion)) { return }

    & docker @composeArgs down --volumes
    if ($LASTEXITCODE -ne 0) {
        throw 'Docker no pudo completar el borrado. No se iniciaran los servicios.'
    }
    Write-Host 'Datos eliminados. La cuenta admin anterior ya no esta en los volumenes del proyecto.'

    if ($Levantar) {
        & docker @composeArgs up --detach --build --wait --wait-timeout 1200
        if ($LASTEXITCODE -ne 0) {
            throw 'Los datos se borraron, pero el arranque no finalizo correctamente. Revisa docker compose ps y docker compose logs.'
        }
        Write-Host 'Servicios levantados. Auth crea admin al arrancar si no existe.'
        Write-Host 'Comproba el acceso en http://localhost:8085/login con usuario admin y password admin.'
    } else {
        Write-Host 'Para levantar los servicios desde la raiz del repositorio: docker compose up -d --build'
        Write-Host 'Luego comproba http://localhost:8085/login con usuario admin y password admin.'
    }
} finally {
    Pop-Location
}
