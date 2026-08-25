# CAPSlock Project Notes

## Purpose

Client-side Fabric mod for Minecraft `1.21.11+`.

Goal:
- avoid "yelling" in chat
- only affect outgoing normal chat messages
- only affect a narrow set of slash commands when explicitly intended
- only change capitalization behavior
- avoid hardcoding special characters or interfering with font/text styling mods

## Current Behavior

The mod intercepts outgoing client chat with Fabric's client message event.

If the mod is disabled:
- outgoing chat is unchanged

If the mod is enabled:
- `first` mode: lowercase the message first, then capitalize the first letter of each sentence
- `lower` mode: lowercase the entire outgoing non-command message

Sentence boundaries currently recognized:
- `.`
- `!`
- `?`

Implementation detail:
- `first` mode lowercases first, then uppercases the next Unicode letter after a sentence boundary
- non-letter characters are preserved
- ordinary slash commands are skipped
- `/msg <Player> [Text]` transforms only `[Text]`
- `/r [Text]` transforms only `[Text]`
- the user explicitly does not want full-caps text to survive while the mod is enabled

## Commands

Current client commands:
- `/capslock`
- `/capslock on`
- `/capslock off`
- `/capslock toggle`
- `/capslock first`
- `/capslock lower`
- `/capslock map <name> <customName>`

Expected semantics:
- `/capslock on`: enable without changing mode
- `/capslock off`: disable without changing mode
- `/capslock toggle`: flip enabled state without changing mode
- `/capslock first`: set mode to `first` and also enable
- `/capslock lower`: set mode to `lower` and also enable
- `/capslock`: show current enabled state and mode

Important:
- enabled state and mode must remain separate saved values
- turning on/off must not overwrite mode
- selecting `first` or `lower` should enable the mod to save keystrokes
- `on/off/toggle` must preserve the previously selected mode
- custom name mappings are saved persistently and applied after mode transforms

## Config

Config file path at runtime:
- `config/capslock.json`

Saved fields:
- `enabled`
- `mode`

Mode enum currently used in code:
- `PRESERVE`
- `LOWER`

Note:
- command label `first` currently maps to enum value `PRESERVE`
- this name is legacy and could be renamed to `FIRST` later for clarity if desired

## Source Layout

Main files:
- `src/main/java/dev/matt/capslock/CapslockClient.java`
- `src/main/java/dev/matt/capslock/CapslockConfig.java`
- `src/main/java/dev/matt/capslock/SentenceCapitalizer.java`
- `src/main/resources/fabric.mod.json`

Build files:
- `build.gradle`
- `gradle.properties`
- `settings.gradle`
- `gradlew`
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties`

## Build Setup

Known working local build command:

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk GRADLE_USER_HOME=/tmp/gradle-home ./gradlew --project-cache-dir /tmp/gradle-project-cache --no-daemon build
```

Known good result:
- build succeeds
- distributable jar output:
  - `build/libs/capslock-1.0.0.jar`

## Versions

Project targets:
- Minecraft `1.21.11`
- Yarn mappings `1.21.11+build.3`
- Fabric Loader `0.16.12`
- Fabric API `0.141.0+1.21.11`

Gradle / Loom setup currently working:
- Gradle wrapper `9.2.0`
- Fabric Loom `1.14-SNAPSHOT` resolving as `1.14.10`

## History / Pitfalls

Important context from development:

1. The workspace started empty; this mod was scaffolded from scratch.
2. A nearby project `../Noted` was used as the known-good reference for wrapper and Loom setup.
3. Earlier Loom/Gradle combinations failed because newer Loom required newer Gradle.
4. A keybind-based toggle was removed because the current MC API line changed keybinding category handling and the command toggle was sufficient.
5. There was a behavior mismatch during iteration:
   - `lower` originally lowercased first, then capitalized sentence starts
   - `first` also temporarily preserved the rest of the original casing
   - final intended meaning is now:
     - `first` = lowercase first, then capitalize sentence starts
     - `lower` = everything lowercase
6. The user explicitly wanted mode selection (`/capslock first` or `/capslock lower`) to also enable the mod.
7. The user explicitly wanted enabled state and mode to be saved independently.
8. The user explicitly wanted `on/off` to remember the previous mode.
9. The user explicitly wanted all-caps text normalized whenever the mod is enabled.

## If Editing Later

Things to preserve unless intentionally changing behavior:
- keep the mod 100% client-side
- do not affect commands broadly; only touch `/msg` and `/r` message text unless intentionally expanding support
- do not change formatting beyond capitalization
- avoid assumptions that break mods which alter fonts or text rendering
- keep saved `enabled` and `mode` independent
- keep mode commands auto-enabling unless the user asks otherwise
- keep `first` as sentence case, not "preserve rest of casing"
- keep `lower` as full lowercase
