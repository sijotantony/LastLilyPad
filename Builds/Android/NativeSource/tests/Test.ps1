$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try {
    $jdk='C:\Program Files\Java\jdk-17\bin'
    New-Item -ItemType Directory -Force classes,../../../../Previews | Out-Null
    & "$jdk\javac.exe" -d classes ../Pond.java Test.java
    if($LASTEXITCODE){throw 'Compilation failed'}
    & "$jdk\java.exe" '-Djava.awt.headless=true' -cp classes com.sijot.thelastlilypad.Test
    if($LASTEXITCODE){throw 'Simulation failed'}
} finally { Pop-Location }
