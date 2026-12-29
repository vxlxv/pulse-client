# Build helper for sandboxed agents, whose user profile differs from the developer's.
# Usage: ./codex-build.ps1 compileJava | test
param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Tasks = @('compileJava'))
$devHome = 'C:\Users\server'
$env:GRADLE_USER_HOME = "$devHome\.gradle"
$env:JAVA_HOME = (Get-ChildItem "$devHome\.jdks" -Directory -Filter 'jdk-21*' | Select-Object -First 1).FullName
$jdk8 = (Get-ChildItem "$devHome\.jdks" -Directory -Filter 'jdk8*' | Select-Object -First 1).FullName
& "$PSScriptRoot\gradlew.bat" @Tasks --offline --console=plain "-Porg.gradle.java.installations.paths=$jdk8"
exit $LASTEXITCODE
