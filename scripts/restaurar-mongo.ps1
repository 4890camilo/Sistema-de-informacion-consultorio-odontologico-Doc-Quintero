param([Parameter(Mandatory = $true)][string]$Archivo)
$ErrorActionPreference = "Stop"
if (-not (Test-Path $Archivo)) { throw "No existe $Archivo" }
$proceso = Start-Process -FilePath "docker" -ArgumentList @("compose", "exec", "-T", "mongo", "mongorestore", "--archive", "--gzip", "--drop") `
    -RedirectStandardInput $Archivo -NoNewWindow -Wait -PassThru
if ($proceso.ExitCode -ne 0) { throw "mongorestore terminó con código $($proceso.ExitCode)" }
Write-Output "Respaldo restaurado desde $Archivo"
