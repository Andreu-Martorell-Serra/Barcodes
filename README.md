# Barcode encoders and decoders

A small Java library for encoding and decoding text-based Code 11, Code 39 Full
ASCII, and Code 93 barcodes.

## Supported symbologies

| Symbology | Supported data | Notes |
| --- | --- | --- |
| Code 11 | Digits `0`–`9` and hyphen (`-`) | Asterisk (`*`) is available as the start/stop symbol; Code 11 has no standardized Full ASCII extension. |
| Code 39 Full ASCII | ASCII `0`–`127` | Extended values are represented using the standard shift sequences. |
| Code 93 Full ASCII | ASCII `0`–`127` | Retains direct encoding for Code 93's existing native characters. |

Non-ASCII Unicode characters are rejected by the Full ASCII encoders rather
than silently omitted. The generated barcode representation uses `█` for bars
and spaces for gaps. `Code11.encode` expects the caller to include framing
asterisks when a framed symbol is required, as shown below.

## Requirements

- JDK 25 or newer
- Maven 3.8 or newer

## Build and test

Run the full test suite and package the library:

```sh
mvn --batch-mode clean verify
```

The build is also run by GitHub Actions for pushes and pull requests.

## Usage

All encoders and decoders expose static `encode(String)` and `decode(String)`
methods. For example:

```java
String code93 = Code93.encode("Hello, world!");
String decoded93 = Code93.decode(code93);

String code39 = Code39.encode("Hello, world!");
String decoded39 = Code39.decode(code39);

String code11 = Code11.encode("*123-45*");
String decoded11 = Code11.decode(code11);
```

`decode` returns `null` when the supplied pattern is invalid or cannot be
decoded. `encode` throws `IllegalArgumentException` for null input or data
outside the selected symbology's supported alphabet.

## Preventing pushes with failing tests

Install the included local pre-push hook after cloning:

```sh
git config core.hooksPath .githooks
```

The hook runs `mvn verify` and rejects a push if the build or tests fail. To
enforce checks on GitHub, protect the default branch, require pull requests and
the `test` status check, and disallow direct pushes/force pushes in the
repository's branch protection rules. GitHub Actions reports CI after a push;
branch protection is what enforces the rule on the remote.

## Project layout

- `src/main/java` — barcode implementations and shared Full ASCII mapping
- `src/test/java` — JUnit tests
- `.github/workflows/ci.yml` — continuous integration workflow
- `.editorconfig` — shared formatting defaults
- `.githooks/pre-push` — optional local push guard
- `pom.xml` — Maven project and build configuration

## License

This project is distributed under the MIT License; see [LICENSE](LICENSE).
