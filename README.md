# The native LSP client and LSP4IJ in one plugin

For a [comment](https://github.com/redhat-developer/lsp4ij/issues/459#issuecomment-8143748759) on the issue [redhat-developer/lsp4ij#459](https://github.com/redhat-developer/lsp4ij/issues/459). A plugin which includes both clients with optional `<depends>` fails with a `LinkageError`, as the IDE and LSP4IJ each have their own LSP4J. The workaround puts each client in a content module of its own.

This is a small IntelliJ plugin, with a Gradle build, and a script which builds it and runs it in an IDE without a window. There is nothing to open in the IDE.

## What you need

- IntelliJ IDEA 2025.3 or later. This Gradle build ran with 2026.1.4 and 2026.3.2. An earlier version of this project, with a script instead of Gradle, also ran with the 2025.3 which Gradle downloads for building plugins.
- A network connection for the first build: Gradle downloads itself, its plugin, and LSP4IJ 0.31.1 from the JetBrains Marketplace. The version is in [gradle.properties](gradle.properties).
- macOS, with Python 3 as `python3` on the `PATH`. The script starts the IDE from an `.app`, so on Linux and Windows its paths need a change.
- No JDK for `test.sh`: it runs Gradle with the IDE's own runtime. If that has no `javac`, set `JAVA_HOME` to a JDK which can read the classes of the IDE.

## Build and run

```bash
git clone --single-branch -b 459-native-client-workaround https://github.com/muescha/lsp4ij-test-projects.git
cd lsp4ij-test-projects
./test.sh "/Applications/IntelliJ IDEA.app"
```

- The first build takes longer, because of the downloads. An IDE which takes longer than 3 minutes is stopped.
- For each setup, the script prints whether the result is as expected. Its exit code is 0 if that is so for all of them.
- Each run deletes the results of the last one in `build/`.
- Your own IDE can stay open. The test has its own settings, caches and plugins, all in `build/`.
- To clean up, run `git clean -fdX`, which deletes everything that the build and the test wrote into this folder: 1 GB or more. The downloads of Gradle stay in `~/.gradle`.

## Setups

| Setup | Clients in the plugin | LSP4IJ |
|---|---|---|
| `optional-depends` | two optional `<depends>`: [plugin.xml](optional-depends/META-INF/plugin.xml) | as released |
| `content-modules` | two content modules, the workaround: [plugin.xml](src/main/resources/META-INF/plugin.xml) | as released |
| `content-modules-without-lsp4ij` | two content modules | not installed |
| `optional-depends-without-lsp4j` | two optional `<depends>` | without its LSP4J jars, only since IntelliJ 2026.3 |

The Java code is the same in all of them. Only the descriptors and the jars differ.

## What the result shows

For each client, the test starts a [minimal language server](server/minimal_server.py), calls an overridden `getTooltip(Diagnostic)`, and prints which class loader `Diagnostic` is from:

- **`optional-depends`:** lines with `FAIL`, at least one with a `LinkageError`. In the last runs, both clients failed in 2026.1.4, and only the native client in 2026.3.2. A `FAIL` can also say that `Diagnostic` is not the one of the client, which is the cause of the error. Which ones fail depends on which client loads the LSP4J classes first, so it can differ from run to run. Depending on that order, other errors are possible, too.
- **`content-modules`:** only lines with `ok`. `Diagnostic` is from the IDE (`PathClassLoader`) in the native client, and from LSP4IJ (`PluginClassLoader`) in LSP4IJ.
- **`content-modules-without-lsp4ij`:** only lines with `ok`, for the native client. The IDE doesn't load the module for LSP4IJ.
- **`optional-depends-without-lsp4j`:** only lines with `ok`. `Diagnostic` is from the IDE in both clients.

`done` only means that all checks ran. Without it, the setup doesn't count. The log of the IDE is in `build/run/<setup>/log/idea.log`.

## How the plugin is built

It is a build with the IntelliJ Platform Gradle Plugin, with a subproject for each module:

| Folder | Content | Goes into |
|---|---|---|
| [src](src/main) | [plugin.xml](src/main/resources/META-INF/plugin.xml), and the start of the test | the main jar |
| [shared](shared) | the interface which both modules implement, without LSP4J | the main jar, with `pluginComposedModule` |
| [nativeclient](nativeclient) | the module for the LSP client of the IDE | a jar of its own, with `pluginModule`. In `optional-depends`, the main jar |
| [lsp4ij](lsp4ij) | the module for LSP4IJ | a jar of its own, with `pluginModule`. In `optional-depends`, the main jar |
| [optional-depends](optional-depends/META-INF) | the descriptors of the setup which fails | the main jar, only in that setup |

With content modules, the plugin has three jars:

```text
test459/lib/test459-1.0.jar                      META-INF/plugin.xml, and the code without LSP4J
test459/lib/modules/test459.nativeclient.jar     test459.nativeclient.xml, and the code for the native client
test459/lib/modules/test459.lsp4ij.jar           test459.lsp4ij.xml, and the code for LSP4IJ
```

- The name of each jar in `lib/modules/` must be the name of the module in `<content>`. Gradle names it `<rootProject.name>.<subproject>.jar`, so the names in [settings.gradle.kts](settings.gradle.kts) must fit. Otherwise the plugin doesn't load: `Cannot resolve test459.nativeclient.xml`.
- The descriptor `<module>.xml` is in the root of the jar. It names only the client of its module in `<dependencies>`: [test459.nativeclient.xml](nativeclient/src/main/resources/test459.nativeclient.xml), [test459.lsp4ij.xml](lsp4ij/src/main/resources/test459.lsp4ij.xml).
- `plugin.xml` must not have a `<depends>` on one of the two clients, also not a required one.
- Each module is compiled against the LSP4J which it gets at runtime. The LSP4J of the IDE is also on the classpath of the module for LSP4IJ, and comes first, so [its build](lsp4ij/build.gradle.kts) changes the order.
- The main jar must not have the classes of the modules, and its code must not use LSP4J.
- No jar of the plugin may contain LSP4J.

To build only the zip of the plugin with the workaround, in `build/distributions`. Gradle needs a JDK for that, here the runtime of the IDE:

```bash
JAVA_HOME="/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home" ./gradlew buildPlugin -Pide="/Applications/IntelliJ IDEA.app"
```

For the plugin which fails, add `-Psetup=optional-depends`.

## Not covered

- The features in an editor, as the IDE runs without a window.
- An existing plugin, such as RyeCharm or Pyright.
- This Gradle build with IntelliJ IDEA 2025.3.
- DAP.

Pair-programmed with ❤️ by @muescha and ⚙️ by 🤖 [Claude Code](https://claude.com/claude-code)
