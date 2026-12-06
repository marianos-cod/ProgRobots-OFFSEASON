param([ValidatePattern('^REV_[0-9]{8}_[0-9]{6}\.revlog$')][string]$RevLog)
$ErrorActionPreference = 'Stop'
$dest = Join-Path (Split-Path -Parent $PSScriptRoot) 'logs-roboRIO'
New-Item -ItemType Directory -Force $dest | Out-Null
$server = 'lvuser@10.104.66.2'
$options = @('-o','ConnectTimeout=5','-o','StrictHostKeyChecking=accept-new')
if ($RevLog) {
    $target = Join-Path $dest $RevLog
    $temp = $target + '.partial'
    Write-Host "Copiando o registro dos SPARK MAX do teste das 15h07: $RevLog..."
    & scp.exe @options "${server}:/home/lvuser/logs/$RevLog" $temp
    if ($LASTEXITCODE -ne 0) { throw "Falha ao copiar $RevLog. Veja a mensagem do scp acima." }
    if ((Get-Item -LiteralPath $temp).Length -eq 0) { throw "O registro $RevLog esta vazio." }
    Move-Item -Force -LiteralPath $temp -Destination $target
    Write-Host "Copia concluida: $target. Pode voltar para a internet."
    return
}
Write-Host 'Lendo a lista de logs do roboRIO pelo radio...'
$paths = @( & ssh.exe @options $server 'ls -1t /U/logs/*.wpilog /home/lvuser/logs/*.wpilog /home/lvuser/*.wpilog 2>/dev/null' )
$paths = @($paths | Where-Object { $_ -match '^/(U/logs|home/lvuser(/logs)?)/[A-Za-z0-9_.-]+\.wpilog$' })
if ($paths.Count -eq 0) { throw 'Nao foi possivel listar arquivos .wpilog. Confira a conexao com o roboRIO e a pasta de logs.' }
# WPILOG pode usar hora local ou UTC e comecar antes da Driver Station.
$selection = @($paths | Select-Object -First 5)
foreach ($remote in $selection) {
    $origin = if ($remote.StartsWith('/U/')) { 'USB' } else { 'RIO' }
    $name = $origin + '-' + [IO.Path]::GetFileName($remote)
    $target = Join-Path $dest $name
    $temp = $target + '.partial'
    Write-Host "Copiando $name..."
    & scp.exe @options ("${server}:" + $remote) $temp
    if ($LASTEXITCODE -ne 0) { throw "Copia incompleta de $name. Reconecte e execute novamente." }
    $stream = [IO.File]::OpenRead($temp)
    try {
        $header = New-Object byte[] 6
        if ($stream.Read($header,0,6) -ne 6 -or [Text.Encoding]::ASCII.GetString($header) -ne 'WPILOG') {
            throw "Cabecalho WPILOG invalido em $name."
        }
    } finally { $stream.Dispose() }
    Move-Item -Force -LiteralPath $temp -Destination $target
}
Write-Host "Copia concluida em $dest. Pode voltar para a internet."
