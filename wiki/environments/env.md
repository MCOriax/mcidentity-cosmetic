# Environment & Configuration

## Build and release environment variables

```text
# Credentials for the GitHub Maven registry. Every build reads the MCLibs and
# MCIdentity libraries from it, and publishing writes to it.
GITHUB_ACTOR=your_github_username
GITHUB_TOKEN=your_github_token
```

Credentials are read from the environment only. Never hardcode them, and never
commit them.

## config.yml

Written to `plugins/MCIdentityCosmetic/config.yml` on first start.

```yaml
# Storage backend for cosmetics.
# type: sqlite (default, zero configuration local file), mysql, postgresql,
# mongodb, or central (the MCIdentity central REST server configured below).
database:
  type: sqlite
  sqlite:
    # File name inside the plugin data folder
    file: "mcidentitycosmetic.db"
  mysql:
    host: "localhost"
    port: 3306
    database: "mcidentitycosmetic"
    username: "root"
    password: "password"
    # false encrypts the connection when the server can. true also refuses a server
    # without a valid certificate for the host above; use it for a remote database.
    ssl: false
  postgresql:
    host: "localhost"
    port: 5432
    database: "mcidentitycosmetic"
    username: "postgres"
    password: "password"
    # As for mysql.
    ssl: false
  mongodb:
    uri: "mongodb://localhost:27017"
    database: "mcidentitycosmetic"

# Central server owning all cosmetic data, used when database.type is
# "central". Every game server on the network points at the same deployment.
central_server:
  # Base URL of the central server (no trailing slash). https only, except http to this machine
  url: "https://server.com"
  # An issued key of the central server (mcc_...), recommended: one per game server, with
  # only the scope it needs. The master key (MCCENTRAL_SERVER_API_KEY) works too.
  token: ""
  # HTTP request timeout in seconds
  timeout_seconds: 10
```

A database that does not answer is given up after at most 30 seconds. Give each game server
its own issued key for the central server; the plugin signs its requests with it and never
sends it.

## AI agent model and key

The `agents` block chooses the AI model and the OpenRouter API key MCIdentityCosmetic's agent
work runs on:

```yaml
agents:
  token: global
  text: global
  image: global
  video: global
  speech: global
  decisions: global
  embeddings: global
  rerank: global
  transcription: global
  audio: global
```

The nine modality keys (`text`, `image`, `video`, `speech`, `decisions`, `embeddings`,
`rerank`, `transcription`, `audio`) and `token` ship as `global`. Each is read on its own.

- **`global`** means "whatever MCAgents is configured with", from the same key in the
  `agents` block of `plugins/MCAgents/config.yml`. It is read at runtime, so a change in
  MCAgents applies without touching this file. It needs MCAgents 7.0.0 or newer; without
  it the value is blank.
- **Any other value** is used as written: an OpenRouter model id such as
  `openrouter/free` for a modality (lower-cased on read), or an OpenRouter API key for
  `token`.
- **A missing or blank value** counts as `global`. The old `agents.model` key is not read;
  use `text`.

Other plugins read the text model and the key from
`MCIdentityCosmeticProvider#getAgentsModel()` and `#getAgentsToken()`;
`#getAgentsSettings()` returns the block as configured. On enable the plugin logs
`AI agent model: global (MCAgents)` or the explicit model. The key is never logged.

## Notes

* This plugin's database is **its own**. Pointing it at the same server as the
  core plugin is fine — it still only creates and touches its own tables — but
  it is never required to share one.
* The central server token is a secret. Never commit a filled-in `config.yml`.
