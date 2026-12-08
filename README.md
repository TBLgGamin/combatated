> [!IMPORTANT]
> **New repository from the template? Do this first, then delete this block.**
>
> 1. Run `bash .github/repo-settings.sh` in the clone. It applies the repository
>    settings (a template copies files, not settings) and fills in `{{PROJECT}}`
>    and `{{YEAR}}`.
> 2. Fill in the description, website and topics under **About**.
> 3. Replace the `<!-- ... -->` hints below, and remove the sections the project
>    does not need.
> 4. Add the project's package manager to `.github/dependabot.yml` and its build
>    output to `.gitignore`.
> 5. Later, add `docs/media/{{PROJECT}}-hero.png` (1774×887), swap it in for the
>    heading below, and upload a 1280×640 social preview under
>    **Settings › General**.

<!-- Uncomment once docs/media/{{PROJECT}}-hero.png exists.
<p align="center">
  <img src="docs/media/{{PROJECT}}-hero.png" alt="{{PROJECT}}: HEADLINE" width="100%">
</p>
-->

<h1 align="center">{{PROJECT}}</h1>

<p align="center">
  <strong><!-- One-line tagline. --></strong>
</p>

<p align="center">
  <a href="#quick-start"><strong>Get started</strong></a>
  &middot;
  <a href="https://github.com/TBLgGamin/{{PROJECT}}/releases">Releases</a>
  &middot;
  <a href="https://github.com/TBLgGamin/{{PROJECT}}/issues">Issues</a>
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-6F49B1" alt="License: MIT"></a>
</p>

---

<!-- What it does, with a concrete example in italics. -->

<!-- How it runs, what it needs, where data stays. -->

## Table of contents

- [Features](#features)
- [Quick start](#quick-start)
- [Usage](#usage)
- [Configuration](#configuration)
- [How it works](#how-it-works)
- [Development](#development)
- [Contributing](#contributing)
- [Security](#security)
- [License](#license)

## Features

- **Short claim.** One or two plain sentences.

## Quick start

### Prerequisites

<!-- Operating system, runtime and tools, with versions. -->

### Installation

```sh
git clone https://github.com/TBLgGamin/{{PROJECT}}.git
cd {{PROJECT}}
```

## Usage

<!-- One subsection per surface: app, command line, API. -->

## Configuration

| Key | Default | Purpose |
| --- | --- | --- |
| | | |

## How it works

<!-- One paragraph of mental model, then a mermaid flowchart. -->

## Development

| Check | Command |
| --- | --- |
| Lint | |
| Test | |

## Contributing

Issues and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md)
and the [Code of Conduct](CODE_OF_CONDUCT.md) first.

## Security

Report vulnerabilities privately, as described in [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE)
