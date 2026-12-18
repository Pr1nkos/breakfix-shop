# breakfix-shop

A small, deliberately vulnerable Spring Boot application for practising web
security from both sides. Every weakness comes as a trio: the vulnerable code,
a script that exploits it, and a hardened version with the reasoning behind the
fix.

The vulnerability classes mirror the PortSwigger Web Security Academy labs, so
the project doubles as a hands-on companion while working through them.

## Stack

- Java 21, Spring Boot 4.1
- Build: Maven wrapper (`./mvnw`) — a global Maven install is not required
- Exploit scripts: Python 3 (standard library only)

## Running

`JAVA_HOME` must point at a JDK, not a JRE, otherwise the compiler plugin fails
with "No compiler is provided".

```bash
export JAVA_HOME=/path/to/jdk-21     # Windows: set JAVA_HOME=C:\path\to\jdk-21
./mvnw spring-boot:run
```

The lab listens on http://127.0.0.1:8080 by default. Keep it on a local,
isolated workstation with disposable data. Do not expose it through a proxy,
tunnel or public container port. Spring environment overrides can change
the bind address. Run `./mvnw test` with no overrides to check the default.

Demo accounts (in memory):

| username      | password | role        |
|---------------|----------|-------------|
| wiener        | peter    | your own    |
| carlos        | montoya  | the target  |
| administrator | admin123 | —           |

## Modules

| # | Topic                        | State   |
|---|------------------------------|---------|
| 1 | Brute-force protection (IP)  | done    |
| 2 | WebSocket chat XSS           | planned |
| 3 | Cache deception              | planned |
| 4 | CSRF                         | planned |

---

## Module 1 — Broken brute-force protection

Based on the PortSwigger lab "Broken brute-force protection, IP block".

### The vulnerable endpoint

`POST /api/login` (`VulnerableAuthController`) blocks a client after three
failed attempts. It has three independent flaws:

1. The block is counted per IP address rather than per targeted account.
2. The failure counter is cleared by any successful login. Logging in as
   `wiener` between guesses keeps the counter below the threshold forever.
3. The client IP is read from the `X-Forwarded-For` header without validation,
   so rotating that header looks like a new client on every request.

One subtlety worth noticing: the block is checked before the password is
verified. Once an IP is already blocked, even a correct `wiener` login is
rejected and cannot reset the counter. The interleaving attack therefore only
works if it starts from a clean counter and never reaches the threshold.

### Exploiting it

```bash
python exploits/brute_login.py                            # interleave a valid login
python exploits/brute_login.py --xff                      # rotate X-Forwarded-For
python exploits/brute_login.py --path /api/secure/login   # try the hardened endpoint
```

On Git Bash, prefix the `--path` variant with `MSYS_NO_PATHCONV=1` so the path
argument is not rewritten into a Windows path.

Observed behaviour:

```
naive brute force      blocked after 3 attempts
interleave /api/login  no block at all -> carlos:montoya returns 200
--xff /api/login       no block at all -> carlos:montoya returns 200
/api/secure/login      429 after 3 attempts -> password never recovered
```

### The fix

`POST /api/secure/login` (`SecureAuthController`):

- The limit is tied to the targeted account, not the IP.
- The counter is cleared only by a successful login to that same account, so a
  successful login elsewhere no longer helps the attacker.
- `X-Forwarded-For` is not used for identification.

A per-account lock trades one problem for another: an attacker can now lock a
victim out on purpose (account-lockout denial of service). In production this
is usually combined with IP reputation, a CAPTCHA after a few failures, and
exponential backoff rather than a hard lock. Spring Security plus a rate
limiter such as Bucket4j or Resilience4j is the natural place to enforce it.

## Roadmap

- WebSocket chat with an XSS sink (`v-html` / `[innerHTML]`) and the fix
- Cache deception on a private endpoint and the `Cache-Control` fix
- CSRF: the `csrf().disable()` anti-pattern and token-based protection
- A Vue or Angular frontend so the client-side issues are reproducible in a browser
