# Names of the tabs in the LSP console

For the issue [redhat-developer/lsp4ij#2922](https://github.com/redhat-developer/lsp4ij/issues/2922).

## What you need

- LSP4IJ 0.31.1 or later, as earlier releases don't read language servers from the project. A later release may have the issue fixed already.
- macOS or Linux, as `Demo Server` uses `/usr/bin/false`

## Language server

`Demo Server` comes with this project, in `.lsp4ij/lsp/demo-server`. Its command is `/usr/bin/false`, which ends at once without writing anything.

## Steps

1. Open `hello.lua`.
2. Open `LSP Consoles` in the tool window `Language Servers`, and select the crashed instance of `Demo Server`.
3. Look at the names of the tabs: `Traces`, `Logs` and `Errors`.

Seen in IntelliJ IDEA 2025.3 at [redhat-developer/lsp4ij@12cc497](https://github.com/redhat-developer/lsp4ij/commit/12cc497378bff7669a933852a22f08cfe3847174), the state of [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912) at that time.
