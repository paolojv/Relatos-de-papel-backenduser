$ErrorActionPreference = 'Stop'

$ws = [System.Net.WebSockets.ClientWebSocket]::new()
$uri = [Uri]'ws://localhost:8091/ws/support'
$ws.ConnectAsync($uri, [Threading.CancellationToken]::None).GetAwaiter().GetResult()

function Receive-Text([System.Net.WebSockets.ClientWebSocket]$socket, [int]$timeoutMs) {
  $buffer = New-Object byte[] 8192
  $segment = [ArraySegment[byte]]::new($buffer)
  $cts = [Threading.CancellationTokenSource]::new($timeoutMs)
  $result = $socket.ReceiveAsync($segment, $cts.Token).GetAwaiter().GetResult()

  if ($result.MessageType -eq [System.Net.WebSockets.WebSocketMessageType]::Close) {
    return '[CLOSE FRAME]'
  }

  return [Text.Encoding]::UTF8.GetString($buffer, 0, $result.Count)
}

function Send-Text([System.Net.WebSockets.ClientWebSocket]$socket, [string]$text) {
  $bytes = [Text.Encoding]::UTF8.GetBytes($text)
  $segment = [ArraySegment[byte]]::new($bytes)
  $socket.SendAsync($segment, [System.Net.WebSockets.WebSocketMessageType]::Text, $true, [Threading.CancellationToken]::None).GetAwaiter().GetResult()
}

$welcome = Receive-Text $ws 5000
Write-Output "WELCOME: $welcome"

Send-Text $ws 'Hola, necesito soporte con mi compra.'
$replyPlain = Receive-Text $ws 15000
Write-Output "REPLY_PLAIN: $replyPlain"

Send-Text $ws '{"message":"Mi pedido #123 no llega, que hago?"}'
$replyJson = Receive-Text $ws 15000
Write-Output "REPLY_JSON: $replyJson"

$ws.CloseAsync([System.Net.WebSockets.WebSocketCloseStatus]::NormalClosure, 'done', [Threading.CancellationToken]::None).GetAwaiter().GetResult()
Write-Output 'WS_TEST_DONE'
