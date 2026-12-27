# Status bar widget `Language Services`

For the pull request [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912).

## What you need

- LSP4IJ from the pull request [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912), planned for 0.31.3, as it adds the widget. Until it is released, either:
  - install the plugin zip from the artifacts of [its build](https://github.com/redhat-developer/lsp4ij/actions/runs/52117150492) (needs a GitHub login, kept until 2027-03-27)
  - or run it from a checkout of the pull request:

    ```bash
    ./gradlew runIde --args="<path of this project>"
    ```
- macOS or Linux, as `Demo Server` uses `/usr/bin/false`

## Language servers

- `Demo Server` comes with this project, in `.lsp4ij/lsp/demo-server`. Its command is `/usr/bin/false`, which ends at once without writing anything.
- Add these from their templates, with `New Language Server`:
  - `Lua Language Server (LuaLS)`, installed
  - `Clangd`, installed
  - `Ruby LSP`, not installed

## Steps

1. Open `hello.c`, `hello.rb` and then `hello.lua`.
2. Answer `Install Ruby LSP?` with `Not now`.
3. Look at the status bar: it has an icon for `Demo Server`, with a red mark, and one for the Lua language server.
4. Click an icon. The popup lists the servers of the current file first, then `Clangd` and `Ruby LSP`.

Apple's `clangd` reports a long text as its version, which sets the width of the popup.

Seen in IntelliJ IDEA 2025.3 at [redhat-developer/lsp4ij@12cc497](https://github.com/redhat-developer/lsp4ij/commit/12cc497378bff7669a933852a22f08cfe3847174), the state of [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912) at that time.
