<!-- @author Moyling @ Sedona Projects -->
# SedonaProject L2ClientDat

**Author:** Moyling @ Sedona Projects  
**Package:** `org.sedona`  
**Edition:** SedonaProject Ember UI

SedonaProject L2ClientDat is a desktop editor for Lineage II client `.dat` files. It can open, decrypt, inspect, edit, save, pack, unpack, and recrypt supported client data files using the bundled structure definitions.

## Features

- Open and decrypt Lineage II `.dat`, `.ini`, `.txt`, and `.htm` files
- Save edited data back to `.txt` or `.dat`
- Mass unpack and mass pack workflows
- Mass recrypt workflow
- Multiple encryption/decryption profiles
- Built-in structure definitions for multiple Lineage II chronicles
- Custom SedonaProject Ember UI
- Standalone Sedona namespace: `org.sedona`

## Requirements

- Java 23 or newer
- Windows, Linux, or any desktop OS with Swing-capable Java runtime
- IntelliJ IDEA recommended for source editing

## Run

From the `dist` directory:

```bat
L2ClientDat.bat
```

Or directly:

```bat
java -Dfile.encoding=UTF-8 -Djava.util.logging.manager=org.sedona.log.AppLogManager -Xms1g -Xmx2g -jar .\libs\L2ClientDat.jar -debug
```

## Build

Compile the source under `java/` and package it with:

```bat
javac -encoding UTF-8 -d build\classes @sources.txt
jar cfm dist\libs\L2ClientDat.jar java\META-INF\MANIFEST.MF -C build\classes .
```

The manifest entry point is:

```text
Main-Class: org.sedona.L2ClientDat
```

## Supported Structures

The bundled structure set currently includes 31 chronicle definitions, from `C4 Scions of Destiny` through `Orc Village - Warg`. Structure files live in:

```text
dist/data/structure
```

## Project Layout

- `java/org/sedona` - SedonaProject Java source
- `java/META-INF/MANIFEST.MF` - executable JAR manifest
- `dist/libs/L2ClientDat.jar` - runnable desktop application
- `dist/config` - runtime configuration
- `dist/data` - structure and enum definitions
- `dist/images` - application image assets

## Maintainer

SedonaProject edition maintained by:

```text
Moyling @ Sedona Projects
```

## License

SedonaProject L2ClientDat is licensed under the GNU General Public License v3.0. See `LICENSE` for details.
