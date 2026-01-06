# AntiDupe

A lightweight Paper plugin (1.21.x) that prevents rail and carpet duplication using slime blocks and pistons (headless piston exploit).

## Features

- Blocks rail/carpet duplication attempts with slime block + piston setups
- Destroys slime blocks involved in dupe attempts
- Configurable console & in-game notifications with timestamps
- Violations logged to file (`violations.log`)
- Optional punishment command

## Installation

1. Download `AntiDupe-1.0.0.jar`
2. Drop into your `plugins/` folder
3. Restart the server

## Configuration

```yaml
messages:
  console: "[AntiDupe] Prevented dupe by %player% at %x%, %y%, %z%"
  broadcast: "&c[AntiDupe] &eDupe attempt by &c%player% &eat &c%x%, %y%, %z%"
  timestamp-format: "HH:mm dd.MM.yyyy"
  timezone: "Europe/Berlin"

settings:
  broadcast-enabled: true
  broadcast-to-all: false
  broadcast-permission: "antidupe.notify"
  log-to-file: true

punishment:
  enabled: false
  command: "ban %player% Duping"
```

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/antidupe reload` | `antidupe.reload` | Reload config |

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `antidupe.notify` | Receive dupe notifications | OP |
| `antidupe.reload` | Reload configuration | OP |

## License

MIT License - see [LICENSE](LICENSE)
