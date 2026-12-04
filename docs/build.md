# Build and test

## Prerequisites

The build needs JDK 25 or later. The devcontainer in `.devcontainer/` provides JDK 25. You do not need a local Maven install. The Maven wrapper runs Maven 3.10.2.

Use `./mvnw` for every Maven command. You should not run a global `mvn` command.

## GitHub Packages token

The build downloads the parent POM from GitHub Packages. Configure a token before the first build:

1. Create a token with the `read:packages` scope.
2. Export the token as `GITHUB_PACKAGES_TOKEN`: `export GITHUB_PACKAGES_TOKEN=<token>`
3. Add a server with the ID `github` to `~/.m2/settings.xml`.
4. Set the server password to `${env.GITHUB_PACKAGES_TOKEN}`.
5. Set the server username to your GitHub login.

## Make targets

Use these `make` targets:

| Command | Runs | Purpose |
|---|---|---|
| `make verify` | `./mvnw -B verify` | Run all tests, the integration tests, and the Spotless check. |
| `make test` | `./mvnw -B -DskipITs test` | Run the unit tests only. |
| `make fmt` | `./mvnw -q spotless:apply` | Apply the Spotless format. |
| `make help` | Prints the Makefile target list | List the `make` targets. |
| `make new-adr title="Some decision"` | `scripts/new-adr.sh` | Scaffold a new ADR. See [CONTRIBUTING.md](../CONTRIBUTING.md). |

If the Spotless check fails, follow these steps:

1. Run `make fmt`.
2. Run `make verify` again.

## Quality gates

The Enforcer rules run in the validate phase, so every build runs them. The Spotless check runs in the verify phase.

Maven Enforcer also checks the build. The parent POM, `sequeless-build-parent`, configures the common rules. They require JDK 25 or later and Maven 3.9.0 or later. They also ban Spring, Jena, and Lombok in `query-core`, `query-schema-adapter`, and `query-testkit`. The `query-field` module has its own rule. It permits kernel-identity as the only compile or runtime dependency.

ArchUnit boundary tests run in the build. See [modules.md](modules.md#boundary-rules).

## Integration tests

The integration tests in `query-postgres-jsonb-adapter` have names that end in `IT`. They start a PostgreSQL 18 container through Testcontainers. A container runtime, for example Docker, must run before you run `make verify`.

## Versions and releases

Each module has its own version. release-please sets the versions from Conventional Commit titles. You must not edit a `CHANGELOG.md` by hand.
