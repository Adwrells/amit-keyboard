$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/.."
try {
    New-Item -ItemType Directory -Force out | Out-Null
    $jdk = if ($env:JAVA_HOME) { "$env:JAVA_HOME/bin/" } else { "" }
    & "${jdk}javac" --release 8 -encoding UTF-8 -d out src/NativeEngine.java src/Engine.java src/SoundRanker.java src/VowelRanker.java tests/NativeChecks.java src/SuggestionAdapter.java src/FrequencyRanker.java src/ContextRanker.java src/SyllableSuggestions.java src/Palette.java src/FrequencyTable.java src/FeatureBucket.java src/FrequencyCsv.java tests/CryptoChecks.java tests/Checks.java tests/Stress.java tests/Alphabet.java
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    & "${jdk}java" -cp out amit.keyboard.Alphabet
    if ($LASTEXITCODE) { throw 'Mandatory Nepali alphabet checks failed' }
    & "${jdk}java" -cp out amit.keyboard.Checks
    if ($LASTEXITCODE) { throw 'Checks failed' }
    & "${jdk}java" -Xmx32m -cp out amit.keyboard.Stress
    if ($LASTEXITCODE) { throw 'Stress checks failed' }
    [xml]$xml = Get-Content AndroidManifest.xml -Raw
    if ($xml.manifest.versionName -notmatch '^\d+\.\d+\.\d+$' -or
        [int]$xml.manifest.versionCode -lt 1) { throw 'Missing Android release version or build number' }
    $service = $xml.manifest.application.service
    if ($xml.manifest.'uses-permission' -or $service.permission -ne 'android.permission.BIND_INPUT_METHOD' -or
        $service.'intent-filter'.action.name -ne 'android.view.InputMethod' -or
        $service.'meta-data'.resource -ne '@xml/method' -or
        ([xml](Get-Content res/xml/method.xml -Raw)).DocumentElement.LocalName -ne 'input-method') {
        throw 'Unexpected IME registration or permissions'
    }
    & "${jdk}java" -cp out amit.keyboard.CryptoChecks
    if ($LASTEXITCODE) { throw "Encryption checks failed" }
    'IME manifest check passed'
    $launcher = $xml.manifest.application.activity
    if ($launcher.name -ne '.Setup' -or $launcher.exported -ne 'true' -or
        $launcher.'intent-filter'.action.name -ne 'android.intent.action.MAIN' -or
        $launcher.'intent-filter'.category.name -notcontains 'android.intent.category.LAUNCHER' -or
        $xml.manifest.application.icon -ne '@mipmap/launcher' -or
        !(Test-Path 'res/mipmap-anydpi-v26/launcher.xml')) { throw 'Missing setup launcher or icon' }
    'Launcher registration passed'
    if (!(Test-Path res/mipmap-anydpi-v33/launcher.xml) -or
        !([xml](Get-Content res/mipmap-anydpi-v33/launcher.xml -Raw)).'adaptive-icon'.monochrome) {
        throw 'Missing monochrome themed icon'
    }
} finally { Pop-Location }
