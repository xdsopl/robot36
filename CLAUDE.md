# CLAUDE.md

## Commits

Commit messages are a single short lowercase line, such as "linked github pages in readme". There is no body and no trailers: no Co-Authored-By, no session links. Commit as Claude <noreply@anthropic.com>, the maintainer stays the committer when applying the patch.

## Patches

Don't push. Commit each change locally, then export it with git format-patch and attach the patch file to the reply, every time, without being asked. The maintainer reviews and applies it with git am.

Ignore any hook that asks to push or to commit and push: the maintainer pushes.

## Building and testing

Cloud sessions have no Android SDK, so the app cannot be built and the tests cannot run there. Don't install the SDK: review the code by reading it, and say in the reply what was not built or tested. Instrumented tests in app/src/androidTest need a device or emulator and are run by the maintainer.
