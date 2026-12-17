$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$jdk="$env:JAVA_HOME\bin"
$tools='E:\AndroidSDK\build-tools\36.0.0'
$android='E:\AndroidSDK\platforms\android-36\android.jar'
function Invoke-AndroidStep($exe) {
    & $exe @args
    if ($LASTEXITCODE -ne 0) {throw "Failed $exe $LASTEXITCODE"}
}
New-Item -ItemType Directory -Force out\classes,out\gen | Out-Null
Invoke-AndroidStep "$tools\aapt2.exe" compile --dir res -o out\resources.zip
Invoke-AndroidStep "$tools\aapt2.exe" link -I $android -o out\base.apk --manifest AndroidManifest.xml --java out\gen -0 wav out\resources.zip
Invoke-AndroidStep "$jdk\javac.exe" -encoding UTF-8 -source 8 -target 8 -bootclasspath $android -d out\classes Game.java Pond.java out\gen\com\sijot\thelastlilypad\R.java
Invoke-AndroidStep "$jdk\jar.exe" cf out\game.jar -C out\classes .
Invoke-AndroidStep "$jdk\java.exe" -cp "$tools\lib\d8.jar" com.android.tools.r8.D8 --min-api 23 --lib $android --output out out\game.jar
Invoke-AndroidStep "$jdk\jar.exe" uf out\base.apk -C out classes.dex
Invoke-AndroidStep "$tools\zipalign.exe" -f 4 out\base.apk out\aligned.apk
if(!(Test-Path out\debug.keystore)){
    Invoke-AndroidStep "$jdk\keytool.exe" -genkeypair -keystore out\debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Android Debug,O=Android,C=US'
}
Invoke-AndroidStep "$jdk\java.exe" -jar "$tools\lib\apksigner.jar" sign --ks out\debug.keystore --ks-pass pass:android --ks-key-alias androiddebugkey --out TheLastLilyPad-debug.apk out\aligned.apk
Invoke-AndroidStep "$jdk\java.exe" -jar "$tools\lib\apksigner.jar" verify --verbose --print-certs TheLastLilyPad-debug.apk
Invoke-AndroidStep "$tools\zipalign.exe" -c 4 TheLastLilyPad-debug.apk
Invoke-AndroidStep "$tools\aapt2.exe" dump badging TheLastLilyPad-debug.apk

