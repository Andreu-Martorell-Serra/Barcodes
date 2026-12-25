# Barcode Studio

A responsive web app and Java library for creating and decoding Code 11, Code 39
Full ASCII, and Code 93 barcodes. The web interface previews generated barcodes,
downloads them as SVG, and supports printing.

## Public deployment

The public homelab deployment is available at
[https://amartorells.duckdns.org/barcodes/](https://amartorells.duckdns.org/barcodes/).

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

## Run the web app

- JDK 25 or newer
- Maven 3.9 or newer

Run the app locally:

```sh
mvn --batch-mode clean verify
java -jar target/barcodes-1.0-SNAPSHOT.jar
```

Open [http://localhost:8080](http://localhost:8080). Set `PORT` to use a
different port. The `/health` endpoint returns the application health status.

## Run with Docker

Build and start the container:

```sh
docker compose up --build
```

Open [http://localhost:8080](http://localhost:8080). To use a different host
port, set `BARCODE_PORT` (for example, `$env:BARCODE_PORT="9000"` in
PowerShell). The container runs as a non-root user and exposes port 8080.

To build and run the image directly:

```sh
docker build -t barcode-studio .
docker run --rm -p 8080:8080 barcode-studio
```

The app does not persist submitted text or forward it to third-party services.
For a public deployment, terminate HTTPS at your hosting platform or reverse
proxy, and pin the base image digests according to your release process.

## Build and test

Run the full test suite and package the app:

```sh
mvn --batch-mode clean verify
```

GitHub Actions runs the build and tests on pushes and pull requests.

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

- `src/main/java` — web server, barcode implementations, and shared Full ASCII mapping
- `src/main/resources/static` — responsive web interface
- `src/test/java` — JUnit tests
- `Dockerfile` and `docker-compose.yml` — container build and local run configuration
- `.github/workflows/ci.yml` — continuous integration workflow
- `.editorconfig` — shared formatting defaults
- `.githooks/pre-push` — optional local push guard
- `pom.xml` — Maven project and build configuration

## License

This project is distributed under the MIT License; see [LICENSE](LICENSE).
