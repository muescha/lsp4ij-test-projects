# Status bar widget `Language Services`

For the pull request [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912).

## Language servers

- `Demo Server` comes with this project, in `.lsp4ij/lsp/demo-server`. Its command is `/usr/bin/false`, which ends at once without writing anything (macOS and Linux).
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
