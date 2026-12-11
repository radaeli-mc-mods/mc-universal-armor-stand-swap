# Development

## Layout

```text
gradle.properties            identity shared by every target (mod id, name, version, group)
gradle/target-conventions.gradle
build.gradle, settings.gradle   CI aggregator: builds, tests and verifies each target with its own wrapper and JDK
tools/check_jar.py           production-jar check (identity, loader, Java, metadata, nothing of other loaders or mods)
shared/src/main/java         code common to every target (SwapRules, StandPlatform, IntegrationRegistry, ...)
targets/<minecraft>/
  gradle.properties, settings.gradle, gradlew   the target's own wrapper and version pins
  src/main/java              code common to the loaders of this Minecraft version (the integrations)
  src/gametest               GameTest scenarios common to the loaders of this Minecraft version
  neoforge/, fabric/         one module per loader: entry point, hooks, metadata, access transformer or widener
libs/dev-mods/<minecraft>-<loader>/   optional mods for dev runtime and tests (gitignored)
```

The 1.21.1 target builds with Gradle 9.4.0, Loom 1.15.5 and ModDevGradle 2.0.148: the Fabric Advanced Stands jar was
built with Loom 1.14, and an older Loom refuses to remap it.

The swap has two keys (`SwapAction`: `EQUIPMENT`, and `CURIOS` when that integration is installed), both shift by default and
rebindable. The client reads them straight from the keyboard (`client/SwapKeyMappings`: the vanilla key map keeps one binding
per key, and these share shift with sneaking) and tells the server with a small optional packet whenever they change
(`SwapKeysPayload`, `SwapKeyReporter`); the server keeps the last report per player in `SwapKeys`, and a player it never heard
from swaps when sneaking. Each integration declares the action it answers to (`StandIntegration#action`), and a click runs
every integration whose key is held. The key mapping is registered by each loader's client entry point only
(`NeoForgeClientEvents`, `UniversalArmorStandsSwapFabricClient`).

Only `StandPlatform` is implemented per loader (is a mod loaded, give me a fake player). Everything else is plain
Minecraft code, so nothing outside a loader module imports a NeoForge or Fabric class. Active targets: `1.21.1`
NeoForge and Fabric.

## Local setup

The vanilla armor stand needs nothing extra. Advanced Stands and Curious Armor Stands are never compiled against nor
bundled: in development they are only loaded at runtime, from `libs/dev-mods/<minecraft>-<loader>/` (gitignored). Put
these jars there before running the client or the GameTests with the optional mods:

- `libs/dev-mods/1.21.1-neoforge/`: Advanced Stands 2.0.0 for NeoForge 1.21.1 (the suite also passes with 1.0.0:
  point `-PdevModsDir` at a folder holding that jar to check) and Architectury 13.0.8 for NeoForge.
  Also `curious_armor_stands-8.0.1.jar` (CurseForge, "Curious Armor Stands" 8.0.1 for NeoForge 1.21.1). Curios itself is
  not a jar here: it comes from its public Maven (`curios_version` in `targets/1.21.1/gradle.properties`), and the build
  compiles against its public API only.
- `libs/dev-mods/1.21.1-fabric/`: Advanced Stands 2.0.0 for Fabric 1.21.1 (CurseForge, "Advanced Stands MC 1.21.1 - 2.0.0
  Fabric") and Architectury 13.0.8 for Fabric (Modrinth). Advanced Stands needs Fabric Loader 0.19.2 or newer, so the dev
  runtime uses `fabric_loader_dev_version` while the mod declares the lower minimum.

Use `-PdevModsDir=<folder>` to load them from somewhere else. The build itself does not need them.

## Tasks

Run them from `targets/<minecraft>/` with that folder's `gradlew.bat`, or use the VS Code tasks (one set per loader):

- Build: `gradlew.bat :neoforge:build` / `gradlew.bat :fabric:build`
- Run client: `:neoforge:runClient` / `:fabric:runClient`
- GameTests: `:neoforge:runGameTest` / `:fabric:runGametest`. Headless, with every jar of the target's dev-mods folder
  loaded (profile `all`): the vanilla suite plus the Advanced Stands suite against the real jar. The task fails when
  any test fails.
- Test profiles (`-PtestProfile=`): `all` (default, everything available), `none`, `advancedstands`, `curios` (Curios and
  Curious Armor Stands), `curiosonly` (Curios without Curious Armor Stands). Curios exists on NeoForge only, so on Fabric
  `curios` and `curiosonly` run like `none`. `curios` runs the Curios suite, `curiosonly` checks that nothing about curios
  happens without Curious Armor Stands.
- GameTests without optional mods: add `-PtestProfile=none`. Only the vanilla suite runs, and it proves the mod loads
  and works without Advanced Stands. CI runs this profile, because the Advanced Stands jar cannot be committed.
- Everything, from the repository root: `gradlew.bat verifyAll` (or `ci-neoforge-1.21.1` / `ci-fabric-1.21.1` for one
  target). Each target builds with its own JDK, runs the `none` GameTests and checks the production jar.

The tests live in `targets/<minecraft>/src/gametest` (scenarios) and in each loader's own `src/gametest` (entry point
and hooks), under their own mod id, and are never packaged. Run both profiles on every target before a release.

The design and the clean-room rules are in [PLAN.md](PLAN.md); the all-in-one roadmap is in
[PRD-all-in-one.md](PRD-all-in-one.md).

## CI and releases

The workflows in `.github/workflows` only call the shared pipelines in
[`radaeli-mc-mods/mc-ci`](https://github.com/radaeli-mc-mods/mc-ci):

| Workflow      | Trigger                       | What it does                                                                                              |
| ------------- | ----------------------------- | --------------------------------------------------------------------------------------------------------- |
| `ci.yml`      | Pull requests, manual run     | Runs the configured checks, builds every target and previews the release. Jars are kept for seven days.   |
| `tag.yml`     | Push to `main`                | Creates the annotated tag `v<mod_version>` when `mod_version` changed and that tag does not exist yet.    |
| `release.yml` | Push of a `v*` tag            | Builds the targets, waits for approval of the `curseforge` environment and uploads the jars to CurseForge. |

`dependabot.yml` checks for GitHub Actions updates weekly. The pipeline does not
create GitHub Releases.

### Pipeline settings

The `curseforge.projectId` in `.github/mod-pipeline.json` is still a placeholder. JSON has no
comments and the schema rejects extra keys, so use this table to find what to
fill in:

| Field                      | Template value                          | What to put there                                                                                                                                              |
| -------------------------- | --------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `displayName`              | `Universal Armor Stands Swap`                | **Required.** The mod name used in CurseForge file titles.                                                                                                     |
| `curseforge.projectId`     | `"0"`                                   | **Required.** The numeric CurseForge project ID, as a string of digits (for example `"123456"`), not the slug. `"0"` passes validation, so replace it yourself. |
| `targets[].files`          | `targets/1.21.1/neoforge/build/libs/universal_armor_stands_swap-*+1.21.1-neoforge.jar` | **Required.** One entry per target, with the target's own `build/libs` folder and your `mod_id`.                                                       |
| `targets[].dependencies`   | `[]`                                    | One entry per CurseForge dependency, such as `"r-ui-lib(required)"` or `"jei(optional)"`. Keep `[]` if there are none.                                         |
| `curseforge.releaseType`   | `auto`                                  | `auto`, `alpha`, `beta` or `release`. See the note on the release channel below.                                                                               |
| `checks`                   | `[]`                                    | Gradle tasks to run before releasing and on pull requests. The GameTests run inside each target's `ci-<target>` task instead.                                   |
| `java`, `targets[]` others | Java 21, NeoForge and Fabric, Minecraft 1.21.1 | Add one entry (and one `ci-<target>` task in `build.gradle`) per new target.                                                                     |

**Release channel:** as of December 2026, the release workflow on `mc-ci`'s
`main` branch does not apply `releaseType`. It reuses the channel of the latest
file in the CurseForge project, which needs the optional `CURSEFORGE_API_KEY`
secret, and otherwise publishes as beta. `mod_version` must be a semantic
version such as `0.1.0` or `0.2.0-beta.1`.

Each target must produce exactly one primary jar. The `-sources` jar that this
build also produces matches the same glob and is uploaded as an additional file.

With `mc-ci` checked out next to the new project, validate the file from the
project root:

```
python ../mc-ci/scripts/config.py
```

It prints the parsed settings, or `Invalid pipeline config` with the reason.

### Repository setup

Do this once for each new GitHub repository, before the first release:

- Create it as a public repository in `radaeli-mc-mods`, with `main` as the
  default branch.
- Give it access to the release GitHub App (Contents read/write), the
  organization variable `RELEASE_APP_ID` and the organization secrets
  `RELEASE_APP_PRIVATE_KEY` and `CURSEFORGE_TOKEN` (plus `CURSEFORGE_API_KEY`,
  if you want the release channel read from CurseForge).
- Create a `curseforge` environment with a required reviewer and a custom
  deployment policy that allows tags matching `v*`.
- Optionally protect the branch and the `v*` tags with
  `mc-ci/scripts/configure-rulesets.sh`, after the first pull request shows the
  name of the aggregate `result` check.

The workflow files are already here, so `mc-ci/scripts/onboard-repo.sh --apply`
refuses to run on a copy of this boilerplate; create the environment manually.
Jar dependencies that exist only on your machine are not available on GitHub
runners: commit them or resolve them from a repository.

### Releasing

1. Set `mod_version` in `gradle.properties`.
2. Add the notes under a `## [x.y.z]` heading in `CHANGELOG.md`. Without them,
   the release falls back to a compare link when one is available.
3. Merge into `main`. The tag is created from the version change, and the tag
   starts the release.
4. Approve the `curseforge` deployment.

The push that creates `main` never creates a tag. To release the version already
in the first commit, push its tag yourself (if tag rulesets are active, this
needs an organization admin):

```
git tag -a v0.1.0 -m "Release v0.1.0"
git push origin v0.1.0
```
