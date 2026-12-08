# Contributing to combatated

Thanks for helping. By taking part you agree to follow the
[Code of Conduct](CODE_OF_CONDUCT.md). Security problems never go in a public
issue: see [SECURITY.md](SECURITY.md).

## Before you start

- Search the existing issues and pull requests first.
- For a bug, open an issue with the bug report form.
- For a new feature or a change in behavior, open an issue first so the design
  can be discussed before you write the code.

## Setup and checks

The Development section of the [README](README.md#development) lists the
requirements, the setup and the checks. Run the checks before you push; CI runs
them too. Enable the git hooks once per clone with
`git config core.hooksPath .githooks`: they check formatting before a commit
and the commit message format.

## Commit messages

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org):
`type(scope): summary`, where the type is one of `feat`, `fix`, `perf`,
`refactor`, `docs`, `build`, `ci`, `chore`, `style`, `test` or `revert`. The
scope is optional and `!` marks a breaking change.

```text
feat(cli): add --version
fix(api): return 404 for an unknown id
docs: explain the config file
feat(api)!: rename the export endpoint
```

## Pull requests

- Keep a pull request to one change and explain why it is needed.
- Add or update tests for the behavior you change, and update the docs.
- Pull requests are squash-merged. The title becomes the commit message, so it
  must be a conventional commit too.

## License

By contributing, you agree that your contribution is licensed under the
[MIT License](LICENSE).
