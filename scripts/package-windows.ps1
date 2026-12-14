param([ValidateSet('app-image','exe')] [string]$Type = 'exe')
$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot\.."
try {
    & .\mvnw.cmd package
    if ($LASTEXITCODE) { throw 'Maven package failed' }
    $inputDir = New-Item -Force -ItemType Directory target/package-input
    Copy-Item target/student-progress-0.0.1-SNAPSHOT.jar $inputDir -Force
    & "$env:JAVA_HOME\bin\jpackage.exe" --type $Type --name StudentProgress --app-version 1.0 --dest target/windows --input $inputDir.FullName --main-jar student-progress-0.0.1-SNAPSHOT.jar --add-modules ALL-MODULE-PATH --java-options '-Dstudentprogress.desktop=true'
    if ($LASTEXITCODE) { throw 'jpackage failed' }
} finally { Pop-Location }
