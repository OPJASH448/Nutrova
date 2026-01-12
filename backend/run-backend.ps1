$ErrorActionPreference = 'Stop'

function Import-DotEnvIfPresent {
  param(
    [string]$Path
  )

  if (-not (Test-Path $Path)) {
    return
  }

  Get-Content $Path | ForEach-Object {
    $line = $_.Trim()
    if ($line.Length -eq 0 -or $line.StartsWith('#')) {
      return
    }

    $idx = $line.IndexOf('=')
    if ($idx -lt 1) {
      return
    }

    $name = $line.Substring(0, $idx).Trim()
    $value = $line.Substring($idx + 1).Trim()

    if (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'"))) {
      $value = $value.Substring(1, $value.Length - 2)
    }

    if ($name.Length -eq 0) {
      return
    }

    $envPath = ("Env:{0}" -f $name)
    $shouldSet = $true
    if (Test-Path $envPath) {
      $existing = (Get-Item $envPath).Value
      if ($null -ne $existing -and $existing.ToString().Trim().Length -gt 0) {
        $shouldSet = $false
      }
    }

    if ($shouldSet) {
      Set-Item -Path $envPath -Value $value
    }
  }
}

Import-DotEnvIfPresent -Path (Join-Path $PSScriptRoot '.env')

if (-not $env:MONGODB_URI -or $env:MONGODB_URI.Trim().Length -eq 0) {
  Write-Error "MONGODB_URI is not set. Set it to your MongoDB Atlas connection string and re-run."
}

# MongoDB Atlas TLS handshake can fail on some Windows setups when TLS 1.3 is attempted.
# Force TLS 1.2 for the JVM running Spring Boot.
$tlsJvmFlags = "-Djdk.tls.client.protocols=TLSv1.2 -Dhttps.protocols=TLSv1.2"

# JAVA_TOOL_OPTIONS is picked up by the Java process that Spring Boot runs with.
if (-not $env:JAVA_TOOL_OPTIONS -or $env:JAVA_TOOL_OPTIONS.Trim().Length -eq 0) {
  $env:JAVA_TOOL_OPTIONS = $tlsJvmFlags
} elseif ($env:JAVA_TOOL_OPTIONS -notmatch "jdk\.tls\.client\.protocols") {
  $env:JAVA_TOOL_OPTIONS = ($env:JAVA_TOOL_OPTIONS + " " + $tlsJvmFlags)
}

# Also pass JVM args explicitly to spring-boot:run to be safe.
$bootJvmArgs = $tlsJvmFlags

Set-Location $PSScriptRoot
$mvnArgs = @(
  "-Dspring-boot.run.jvmArguments=$bootJvmArgs",
  'spring-boot:run'
)
./mvnw @mvnArgs
