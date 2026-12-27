# The question whether to install a server

For the issue [redhat-developer/lsp4ij#2924](https://github.com/redhat-developer/lsp4ij/issues/2924).

## What you need

- LSP4IJ 0.31.1 or later, as earlier releases don't read language servers from the project. A later release may have the issue fixed already.

## Language servers

- Add `Ruby LSP` from its template, with `New Language Server`. It must not be installed (`gem uninstall ruby-lsp`).
- `Demo Python Server` comes with this project, in `.lsp4ij/lsp/demo-python`. It starts one instance for each source root.

## Steps

1. Open `hello.rb`. `Install Ruby LSP?` has only `Install` and `Not now`.
2. Choose `Not now`. The next notification has only `Show Logs` and `Open LSP4IJ documentation`.
3. For comparison, open `tool.py`, which isn't in a source root. The notification about it has `Edit Server`.

Seen in IntelliJ IDEA 2025.3 at [redhat-developer/lsp4ij@12cc497](https://github.com/redhat-developer/lsp4ij/commit/12cc497378bff7669a933852a22f08cfe3847174), the state of [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912) at that time.
