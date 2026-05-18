<!-- @author Moyling @ Sedona Projects -->
# Structure Definitions

Structure definitions live in:

```text
dist/data/structure
```

The app loads these XML files at startup and uses them to map supported client files to readers, writers, and format helpers.

## Adding a Structure

1. Add or update the structure XML under `dist/data/structure`.
2. Add any required DAT descriptor under `dist/data/structure/dats`.
3. Add formatter Java files under `dist/data/structure/format` only when the default parser is not enough.
4. Start the application and confirm the structure appears in the selector.

Every new text file should include:

```text
@author Moyling @ Sedona Projects
```
