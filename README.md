# LSP console after a crash

For the issue [redhat-developer/lsp4ij#2921](https://github.com/redhat-developer/lsp4ij/issues/2921).

`Demo Server` comes with this project, in `.lsp4ij/lsp/demo-server`. Its command is `/usr/bin/false`, which ends at once without writing anything (macOS and Linux).

## Steps

1. Open `hello.lua`.
2. Open `LSP Consoles` in the tool window `Language Servers`, and select the crashed instance of `Demo Server`.
3. Compare the tabs: `Errors` and `Traces` show the same exception, and `Logs` is empty.

Seen in IntelliJ IDEA 2025.3 at [redhat-developer/lsp4ij@12cc497](https://github.com/redhat-developer/lsp4ij/commit/12cc497378bff7669a933852a22f08cfe3847174), the state of [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912) at that time.
