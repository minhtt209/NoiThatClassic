param(
    [ValidateSet('unit','selenium')][string]$Mode='unit',
    [string]$BaseUrl='http://localhost:8080/NoiThatClassic',
    [ValidateSet('chrome','edge')][string]$Browser='chrome',
    [switch]$Headless,
    [string]$Jdk='C:\Program Files\Java\jdk-21'
)
$ErrorActionPreference='Stop'
$testArguments=@('test')
if($Mode -eq 'selenium') {
    $testArguments+=@('-Pselenium',"-Dselenium.baseUrl=$($BaseUrl.TrimEnd('/'))",
        "-Dselenium.browser=$Browser", "-Dselenium.headless=$($Headless.IsPresent.ToString().ToLowerInvariant())")
}
& (Join-Path $PSScriptRoot 'build.ps1') -Jdk $Jdk -MavenArgs $testArguments
Write-Output ('Test reports: '+(Join-Path $PSScriptRoot 'target\surefire-reports'))
