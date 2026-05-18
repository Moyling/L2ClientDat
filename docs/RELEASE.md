<!-- @author Moyling @ Sedona Projects -->
# Release Guide

## Checklist

- Compile with Java 23 or newer.
- Run the desktop application from `dist`.
- Verify the JAR manifest points to `org.sedona.L2ClientDat`.
- Verify no removed legacy package or brand references exist.
- Update `CHANGELOG.md`.
- Publish the `dist` directory as the runnable artifact.

## Verification Commands

```powershell
jar tf dist/libs/L2ClientDat.jar
```
