# Security policy

## Supported versions

Only the latest release is supported. Fixes land on `main` and in the next
release; older builds are not patched.

## Reporting a vulnerability

Report vulnerabilities privately through GitHub's [private vulnerability
reporting][report] (the **Report a vulnerability** button on the repository's
Security tab). Please do not open a public issue for a security problem.

[report]: https://github.com/klein-art/komori-app/security/advisories/new

A useful report includes:

- The affected version and Android version.
- What an attacker can do and what access they need to do it.
- Steps to reproduce, or a proof of concept.
- Any suggested fix, if you have one.

You will get an acknowledgement on a best-effort basis; Komori is maintained by
a single person, mostly in their own time. Once a fix is released, the advisory
is published with credit unless you ask to stay anonymous.

There is no bug bounty.

## Scope

In scope: the Komori app and the code in this repository.

Out of scope:

- Vulnerabilities in third-party sources and extensions, except where Komori
  itself handles their input unsafely. Report those to the extension's own
  repository.
- Content served by third parties.
- Anything that requires a rooted or otherwise compromised device.
