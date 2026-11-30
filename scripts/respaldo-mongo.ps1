param(
    [Parameter(Mandatory = $true)][string]$Destino,
    [string]$Base = "docquintero",
    [int]$Conservar = 8
)
$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $Destino | Out-Null
$archivo = Join-Path $Destino ("{0}-{1}.archive.gz" -f $Base, (Get-Date -Format "yyyyMMdd-HHmm"))

$proceso = Start-Process -FilePath "docker" -ArgumentList @("compose", "exec", "-T", "mongo", "mongodump", "--db", $Base, "--archive", "--gzip") `
    -RedirectStandardOutput $archivo -NoNewWindow -Wait -PassThru
if ($proceso.ExitCode -ne 0) { throw "mongodump terminó con código $($proceso.ExitCode)" }
Write-Output "Respaldo creado: $archivo ($([math]::Round((Get-Item $archivo).Length / 1KB)) KB)"

Get-ChildItem $Destino -Filter "$Base-*.archive.gz" | Sort-Object LastWriteTime -Descending |
    Select-Object -Skip $Conservar | Remove-Item -Force
