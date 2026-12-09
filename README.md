# Minecraft Java 25 Classroom Template (PaperMC 26.3)

Starter GitHub template repository for teaching 8th-grade Minecraft Java plugin development on Chromebooks using **GitHub Codespaces**, **Java 25**, **PaperMC 26.3**, and **GeyserMC + Floodgate** (TCP+UDP port `19132`).

## Student Quickstart

1. Click **Use this template** -> **Create a new repository** on GitHub.
2. Open **Code** -> **Codespaces** -> **Create codespace on main**.
3. Open `gradle.properties` and change `studentName=demo` to your lowercase first name (e.g., `studentName=alex`).
4. Open `src/main/java/edu/classroom/template/WandPlugin.java` and customize the `// TODO` sections.
5. In the terminal, run:
   ```bash
   ./deploy.sh
   ```
6. In Minecraft, run `/<yourname>_wand` and right-click with your wand!

## How Isolation Works

Setting `studentName` in `gradle.properties` automatically isolates:
- **Java package**: `edu.classroom.<name>.WandPlugin`
- **Plugin name**: `<Name>Wand`
- **JAR filename**: `<name>-wand-1.0.0.jar`
- **In-game command**: `/<name>_wand`

This lets every student in the class deploy to the same shared PaperMC 26.3 server without classloader or command collisions.

## Instructor Environment Variables (Codespaces Secrets)

Configure these as Organization/Repository Codespaces Secrets (or in a local `.env`):
- `MC_SFTP_HOST` — Server SFTP hostname/IP
- `MC_SFTP_PORT` — Server SFTP port (default `22`)
- `MC_SFTP_USER` — SFTP username
- `MC_SFTP_PASS` — SFTP password
- `MC_PLUGINS_DIR` — Remote plugins directory (default `plugins`)
- `MC_RCON_HOST` — Server RCON hostname/IP
- `MC_RCON_PORT` — Server RCON port (default `25575`)
- `MC_RCON_PASS` — Server RCON password
