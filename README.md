# LSP4IJ test projects

Small projects for trying out [LSP4IJ](https://github.com/redhat-developer/lsp4ij), the LSP and DAP client for JetBrains IDEs. Issues and pull requests link to them, so that others can repeat what was seen.

Each project has a branch of its own, for exactly one issue or pull request, or for a comment on one. The branches share no files and no history, so you need only the one you came for:

```bash
git clone --single-branch --depth 1 -b <branch> https://github.com/muescha/lsp4ij-test-projects
```

Then open the folder in the IDE, and follow the README of the branch.

## Projects

The newest are at the top.

### [2924-install-question-settings](https://github.com/muescha/lsp4ij-test-projects/tree/2924-install-question-settings)

- **Issue:** [redhat-developer/lsp4ij#2924](https://github.com/redhat-developer/lsp4ij/issues/2924)
- **Shows:** the question whether to install a server, and the notification after `Not now`

### [2922-console-tab-names](https://github.com/muescha/lsp4ij-test-projects/tree/2922-console-tab-names)

- **Issue:** [redhat-developer/lsp4ij#2922](https://github.com/redhat-developer/lsp4ij/issues/2922)
- **Shows:** the names of the tabs in the LSP console

### [2921-line-after-crash](https://github.com/muescha/lsp4ij-test-projects/tree/2921-line-after-crash)

- **Comment on the issue:** [redhat-developer/lsp4ij#2921](https://github.com/redhat-developer/lsp4ij/issues/2921)
- **Shows:** the suggested line in `Traces` after a crash, with a patch for LSP4IJ

### [2921-console-tabs-errors](https://github.com/muescha/lsp4ij-test-projects/tree/2921-console-tabs-errors)

- **Issue:** [redhat-developer/lsp4ij#2921](https://github.com/redhat-developer/lsp4ij/issues/2921)
- **Shows:** the tabs of the LSP console after a crash

### [2912-status-bar-widget](https://github.com/muescha/lsp4ij-test-projects/tree/2912-status-bar-widget)

- **Pull request:** [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912)
- **Shows:** the status bar widget with a running, a failed and a not installed language server

### [459-native-client-workaround](https://github.com/muescha/lsp4ij-test-projects/tree/459-native-client-workaround)

- **Comment on the issue:** [redhat-developer/lsp4ij#459](https://github.com/redhat-developer/lsp4ij/issues/459#issuecomment-8143748759)
- **Shows:** a plugin with the native LSP client and LSP4IJ, which fails with a `LinkageError`, and works with a content module for each client

## Conventions

- **Branch name:** the number of the issue or pull request in redhat-developer/lsp4ij, then the topic. Both share one sequence of numbers, so the number is enough.
- **One to one:** an issue which comes out of a pull request gets a branch of its own, also when the files are nearly the same.
- **Comments:** a comment gets a branch of its own, with the same number and another topic, when it shows something else than the first post, such as a suggestion with a patch, or when what it needs differs from the project of the first post, as after a change of the issue. So each comment can be repeated on its own, and the project of the first post stays as it was described there.
- **Branches stay:** they are neither merged nor deleted, as issues link to them.
