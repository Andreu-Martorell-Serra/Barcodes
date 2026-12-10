# Contributing

## Verify changes

Run the complete Maven verification before opening a pull request:

```sh
mvn --batch-mode clean verify
```

The GitHub Actions workflow runs the same verification on pushes and pull
requests. Install the repository's local push check once per clone with:

```sh
git config core.hooksPath .githooks
```

## Code and tests

- Keep production code and project documentation in English.
- Keep methods focused on one responsibility and follow the existing Java style.
- Add tests for supported input, invalid input, and round-trip behavior where
  applicable.
- Do not disable or comment out tests to work around failures.
- Preserve the standard Code 11 alphabet; use Code 39 or Code 93 for ASCII data.