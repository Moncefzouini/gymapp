# Compile le projet et lance les tests.
Set-Location $PSScriptRoot
$env:JAVA_HOME = "$PSScriptRoot\.runtime\jdk-17.0.21.1+2"
& "$PSScriptRoot\.runtime\apache-maven-3.9.9\bin\mvn.cmd" clean package
