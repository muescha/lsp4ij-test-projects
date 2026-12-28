# The native LSP client and LSP4IJ in one plugin

For a [comment](https://github.com/redhat-developer/lsp4ij/issues/459#issuecomment-8143748759) on the issue [redhat-developer/lsp4ij#459](https://github.com/redhat-developer/lsp4ij/issues/459). A plugin which supports both clients fails with a `LinkageError`, as the IDE and LSP4IJ each have their own LSP4J. The workaround puts each client in a content module of its own.

This is a small IntelliJ plugin, and a script which builds it and runs it in an IDE without a window. There is nothing to open in the IDE.

## What you need

- IntelliJ IDEA 2025.3 or later. The test ran with 2026.1.4 and 2026.3.2, and with the 2025.3 which Gradle downloads for building plugins.
- LSP4IJ 0.31.1: download the zip from its [release](https://github.com/redhat-developer/lsp4ij/releases/tag/0.31.1), and unzip it. The script needs the folder `lsp4ij`, which has the folder `lib` in it.
- macOS, with Python 3 as `python3` on the `PATH`. The script starts the IDE from an `.app`, so on Linux and Windows its paths need a change.
- No Gradle and no JDK: the script uses the `javac` of the IDE's own runtime. If that has none, it takes the `javac` on the `PATH`, which must be able to build for Java 21.

## Build and run

```bash
./test.sh "/Applications/IntelliJ IDEA.app" ~/Downloads/lsp4ij
```

- It takes about one minute for each setup, and stops an IDE which takes longer than 3 minutes.
- Your own IDE can stay open. The test has its own settings, caches and plugins, all in `build/`.
- To clean up, delete `build/`. It has about 1 GB after a run.

## Setups

| Setup | Clients in the plugin | LSP4IJ |
|---|---|---|
| `optional-depends` | two optional `<depends>`: [plugin.xml](descriptors/optional-depends/META-INF/plugin.xml) | as released |
| `content-modules` | two content modules, the workaround: [plugin.xml](descriptors/content-modules/META-INF/plugin.xml) | as released |
| `content-modules-without-lsp4ij` | two content modules | not installed |
| `optional-depends-without-lsp4j` | two optional `<depends>` | without its LSP4J jars, only since IntelliJ 2026.3 |

The Java code is the same in all of them. Only the descriptors and the jars differ.

## What the result shows

For each client, the test starts a [minimal language server](server/minimal_server.py), calls an overridden `getTooltip(Diagnostic)`, and prints which class loader `Diagnostic` is from:

- **`optional-depends`:** lines with `FAIL` and a `LinkageError`. Which ones fail depends on which client loads the LSP4J classes first, so it can differ from run to run. Depending on that order, other errors are possible, too.
- **`content-modules`:** only lines with `ok`. `Diagnostic` is from the IDE (`PathClassLoader`) in the native client, and from LSP4IJ (`PluginClassLoader`) in LSP4IJ.
- **`content-modules-without-lsp4ij`:** only lines with `ok`, for the native client. The IDE doesn't load the module for LSP4IJ.
- **`optional-depends-without-lsp4j`:** only lines with `ok`. `Diagnostic` is from the IDE in both clients.

If the last line isn't `done`, the run doesn't count. The log of the IDE is in `build/run/<setup>/log/idea.log`.

## How the plugin is built

The steps are in [test.sh](test.sh). With content modules, the plugin has three jars:

```text
test459/lib/test459.jar                          META-INF/plugin.xml, and the code without LSP4J
test459/lib/modules/test459.nativeclient.jar     test459.nativeclient.xml, and the code for the native client
test459/lib/modules/test459.lsp4ij.jar           test459.lsp4ij.xml, and the code for LSP4IJ
```

- The name of each jar in `lib/modules/` is the name of the module in `<content>`, and its descriptor `<module>.xml` is in the root of the jar.
- Each descriptor names only the client of its module in `<dependencies>`: [test459.nativeclient.xml](descriptors/content-modules/test459.nativeclient.xml), [test459.lsp4ij.xml](descriptors/content-modules/test459.lsp4ij.xml).
- Each module is compiled against the LSP4J which it gets at runtime: the native client against that of the IDE, the other one against that of LSP4IJ.
- The main jar must not have the classes of the modules, and its code must not use LSP4J.
- No jar of the plugin may contain LSP4J. The LSP4J jar of some IDEs, such as 2025.3, also has the sources, and `javac` compiles them into the plugin, unless it gets another `-sourcepath`, as in the script.

### In a plugin with Gradle

This project doesn't use Gradle, so this part isn't tested here. With the IntelliJ Platform Gradle Plugin, each client goes into a subproject of its own. [`pluginModule`](https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html) puts the jar of a subproject into `lib/modules/`:

```kotlin
dependencies {
    intellijPlatform {
        pluginModule(implementation(project(":nativeclient")))
        pluginModule(implementation(project(":lsp4ij")))
    }
}
```

- Don't use `pluginComposedModule`: it merges the subproject into the main jar.
- Check the built zip: the jars in `lib/modules/` must have the names of the modules in `<content>`.

## Not covered

- The features in an editor, as the IDE runs without a window.
- DAP.

Pair-programmed with ❤️ by @muescha and ⚙️ by 🤖 [Claude Code](https://claude.com/claude-code)
