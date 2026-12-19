param([string]$Sdk = $env:ANDROID_HOME, [switch]$ResolveOnly, [switch]$JavaOnly)
$ErrorActionPreference = 'Stop'
if (!$Sdk) { $Sdk = $env:ANDROID_SDK_ROOT }
if (!$Sdk) { $Sdk = "$HOME/AppData/Local/Android/Sdk" }
$api = '37.0','37','36.0','36','35' | Where-Object { Test-Path "$Sdk/platforms/android-$_/android.jar" } | Select-Object -First 1
$tools = Get-ChildItem "$Sdk/build-tools" -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '^3[56]\.\d+\.\d+$' } |
    Sort-Object { [version]$_.Name } -Descending | Select-Object -First 1 -ExpandProperty FullName
if (!$api -or !$tools) { throw "Waiting for Android Platform 35-37 and Build-Tools 35 or 36 in $Sdk" }
$platform = "$Sdk/platforms/android-$api/android.jar"
if ($ResolveOnly) { return "$platform | $tools" }
$jdk = if ($env:JAVA_HOME) { "$env:JAVA_HOME/bin/" } else { "" }

function Invoke-KeyboardTool($program, [string[]]$arguments) {
    & $program @arguments
    if ($LASTEXITCODE) { throw "$program failed with $LASTEXITCODE" }
}

Push-Location $PSScriptRoot
try {
    & ./tests/check.ps1
    foreach ($path in @($platform, "$tools/aapt2.exe", "$tools/d8.bat", "$tools/zipalign.exe")) {
        if (!(Test-Path -LiteralPath $path)) { throw "Missing SDK file $path" }
    }
    $work = New-Item -Type Directory -Path ("out/" + [guid]::NewGuid())
    $classes = New-Item -Type Directory -Path "$work/classes"
    $sources = (Get-ChildItem src/*.java).FullName
    Invoke-KeyboardTool "${jdk}javac" (@('-encoding','UTF-8','-source','8','-target','8','-bootclasspath',"$platform;$tools/core-lambda-stubs.jar",'-d',$classes.FullName) + $sources)
    Invoke-KeyboardTool "${jdk}jar" @('cf',"$work/code.jar",'-C',$classes.FullName,'.')
    Invoke-KeyboardTool "$tools/d8.bat" @('--lib',$platform,'--min-api','26','--output',$work.FullName,"$work/code.jar")
    Invoke-KeyboardTool "$tools/aapt2.exe" @('compile','--dir','res','-o',"$work/res.zip")
    Invoke-KeyboardTool "$tools/aapt2.exe" @('link','-I',$platform,'--manifest','AndroidManifest.xml','-o',"$work/base.apk","$work/res.zip")
    Invoke-KeyboardTool "${jdk}jar" @('uf',"$work/base.apk",'-C',$work.FullName,'classes.dex')
    if (!$JavaOnly) {
        & ./native/build.ps1 $Sdk $work.FullName
        Invoke-KeyboardTool "${jdk}jar" @('uf',"$work/base.apk",'-C',$work.FullName,'lib')
    }
    Invoke-KeyboardTool "$tools/zipalign.exe" @('-P','16','-f','4',"$work/base.apk",'out/Amit-unsigned.apk')
    Invoke-KeyboardTool "$tools/zipalign.exe" @('-c','4','out/Amit-unsigned.apk')
    'Built out/Amit-unsigned.apk'
} finally { Pop-Location }
