# LSP console after a crash

For the issue [redhat-developer/lsp4ij#2921](https://github.com/redhat-developer/lsp4ij/issues/2921).

## What you need

- LSP4IJ with the pull request [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912), as the console doesn't show an unexpected stop without it, but without [redhat-developer/lsp4ij#2931](https://github.com/redhat-developer/lsp4ij/pull/2931), which resolved the issue. Both are planned for 0.31.3, so no release shows what is described here. Either:
  - install the plugin zip from the artifacts of [this build](https://github.com/redhat-developer/lsp4ij/actions/runs/52117150492) (needs a GitHub login, kept until 2027-03-27)
  - or run it from a checkout of the pull request [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912):

    ```bash
    ./gradlew runIde --args="<path of this project>"
    ```
- macOS or Linux, as `Demo Server` uses `/usr/bin/false`

## Language server

`Demo Server` comes with this project, in `.lsp4ij/lsp/demo-server`. Its command is `/usr/bin/false`, which ends at once without writing anything.

## Steps

1. Open `hello.lua`.
2. Open `LSP Consoles` in the tool window `Language Servers`, and select the crashed instance of `Demo Server`.
3. Compare the tabs: `Errors` and `Traces` show the same exception, and `Logs` is empty.

Seen in IntelliJ IDEA 2025.3 at [redhat-developer/lsp4ij@12cc497](https://github.com/redhat-developer/lsp4ij/commit/12cc497378bff7669a933852a22f08cfe3847174), the state of [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912) at that time.
