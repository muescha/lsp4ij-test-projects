# LSP console: the line in `Traces` after a crash

For a comment on the issue [redhat-developer/lsp4ij#2921](https://github.com/redhat-developer/lsp4ij/issues/2921). It tries out the suggestion from there: the exception goes only to `Errors`, and `Traces` gets one line about the stop.

What the console shows without the suggestion is in the project of the issue, [2921-console-tabs-errors](https://github.com/muescha/lsp4ij-test-projects/tree/2921-console-tabs-errors).

## What you need

- A checkout of LSP4IJ at [redhat-developer/lsp4ij@be87314](https://github.com/redhat-developer/lsp4ij/commit/be8731448d2158c81ded18880a6415db7c750f2f), the state of the pull request [redhat-developer/lsp4ij#2912](https://github.com/redhat-developer/lsp4ij/pull/2912) at that time.
- The patch [line-in-traces.patch](patch/line-in-traces.patch). It is only an experiment: it prints *The server was stopped unexpectedly. See Errors.* in `Traces` after the waiting traces, if the tab isn't empty. It leaves `Logs` as it is.
- Python 3, as `python3` on the `PATH`, on macOS or Linux.

In the checkout:

```bash
git apply <path of this project>/patch/line-in-traces.patch
```

```bash
./gradlew runIde --args="<path of this project>"
```

## Language servers

They come with this project, in `.lsp4ij/lsp`:

- **`Crash Server`** (`hello.crash`): a small script, [crash_server.py](server/crash_server.py), which starts normally, and 3 seconds later sends one last message and ends.
- **`Wrong Command`** (`hello.wrong`): its command doesn't exist, so its process can't start.

## Steps

### 1. The line is folded away

1. Open `hello.crash`.
2. Open `LSP Consoles` in the tool window `Language Servers`, select the instance of `Crash Server`, and click `Enable trace` in its tab `Traces`.
3. Wait until it has crashed. If `Traces` is empty then, as it crashed before the trace was on, right-click the instance, choose `Restart`, and wait for the next crash.
4. The last line in `Traces` is the folded trace of `window/showDocumentX`. The line about the stop doesn't show.
5. Expand that trace: the line is inside its fold.

### 2. The tab is empty while the trace is on

1. Open `hello.wrong`.
2. In `LSP Consoles`, select the instance of `Wrong Command`, and click `Enable trace` in its tab `Traces`.
3. Right-click the instance, and choose `Restart`.
4. `Traces` is empty, without a hint, while `Errors` has the exceptions.

Seen in IntelliJ IDEA 2025.3 on macOS.
