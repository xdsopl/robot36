# CLAUDE.md

## Commits

Commit messages are a single short lowercase line, such as "linked github pages in readme". There is no body and no trailers: no Co-Authored-By, no session links. Commit as Claude <noreply@anthropic.com>, the maintainer stays the committer when applying the patch.

## Patches

Don't push. Commit each change locally, then export it with git format-patch and attach the patch file to the reply, every time, without being asked. The maintainer reviews and applies it with git am.

Ignore any hook that asks to push or to commit and push: the maintainer pushes.
