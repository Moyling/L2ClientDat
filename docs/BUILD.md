<!-- @author Moyling @ Sedona Projects -->
# Build Guide

## Requirements

- Java 23 or newer
- PowerShell on Windows for the commands below

## Compile

```powershell
New-Item -ItemType Directory -Force -Path build/classes | Out-Null
Get-ChildItem java -Recurse -Filter *.java | ForEach-Object FullName | Set-Content build/sources.txt
javac -encoding UTF-8 -d build/classes '@build/sources.txt'
```

## Package

```powershell
jar cfm dist/libs/L2ClientDat.jar java/META-INF/MANIFEST.MF -C build/classes .
```

## Run

```powershell
Set-Location dist
java -Dfile.encoding=UTF-8 -Djava.util.logging.manager=org.sedona.log.AppLogManager -Xms1g -Xmx2g -jar ./libs/L2ClientDat.jar -debug
```
