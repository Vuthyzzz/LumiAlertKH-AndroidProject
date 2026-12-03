# Security Policy — LumiAlert KH

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.0.x   | :white_check_mark: |

## Reporting a Vulnerability

This is a student project (NTTI — Mobile Application Development). If you find a security issue — for example an exposed secret, an injection flaw, or a broken access control in the API — please:

1. **Do not open a public GitHub issue** for security problems.
2. Contact the maintainer directly through GitHub ( [@Vuthyzzz](https://github.com/Vuthyzzz) ) or via the NTTI course instructor.
3. Include: what is vulnerable, how to reproduce it, and the impact.

You can expect a response within a week. Fixes are shipped through the normal CI/CD pipeline (GitHub Actions + Jenkins) and released as new versions on the Releases page.

## Known historical incident

A PostgreSQL password was committed to this public repository's early history (commit `6ee3e5b`). It has been removed from tracking (the file is now git-ignored) and rotation of the credential is tracked as a pending maintenance task.
