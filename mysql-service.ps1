param(
    [Parameter(Mandatory)]
    [ValidateSet('Start', 'Stop')]
    [string] $Action
)

$ErrorActionPreference = 'Stop'
$service = Get-Service -Name MySQL97
$target = if ($Action -eq 'Start') { 'Running' } else { 'Stopped' }
$timeout = [TimeSpan]::FromSeconds(60)

# Wait for an earlier request before deciding whether elevation is needed.
if ($service.Status -eq 'StartPending') {
    $service.WaitForStatus('Running', $timeout)
} elseif ($service.Status -eq 'StopPending') {
    $service.WaitForStatus('Stopped', $timeout)
}
$service.Refresh()
if ($service.Status -ne $target) {
    # Elevate only the Windows service control command, never the project script.
    $process = Start-Process -FilePath "$env:SystemRoot\System32\sc.exe" -Verb RunAs -ArgumentList $Action, 'MySQL97' -WindowStyle Hidden -Wait -PassThru
    if ($process.ExitCode -ne 0) {
        throw "MySQL97 $Action failed (sc.exe exit code $($process.ExitCode))."
    }
    $service.WaitForStatus($target, $timeout)
}
Get-Service -Name MySQL97
