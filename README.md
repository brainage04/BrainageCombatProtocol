# Brainage Combat Protocol

The payloads Skyport Minigames (server) sends to Brainage Combat Companion (client): combat state,
shape, velocity and tracking, the boat air speed an ice boat race's own boats keep, and whether a legacy match allows modern swimming. Both mods
nest this one jar, so they always agree on the wire format.

Every payload is additive: a client that does not know one never registers it, the server's
`canSend` for it is false, and the server then leaves that behaviour to the vanilla client.

The combat state payload names the mode modern combat plays under: `26.3`, the same id the
commands, settings and recordings use. A companion must therefore recognise 1.8 and 1.7 as the
legacy modes rather than keying modern combat on a name it might not know.

Build and publish to the local Maven repository both mods read:

```
./gradlew --no-daemon publish
```

The jar lands in `build/local-repo/io/github/brainage04/brainage-combat-protocol/<version>/`.
Skyport Minigames and the Companion resolve it from `../brainage-combat-protocol/build/local-repo`.
It is not published anywhere else.

Skyport Minigames keeps this repository as the git subtree `protocol/` and builds it from that
source as its `:protocol` subproject (`build.gradle`); built on its own, `settings.gradle` selects
`standalone.gradle`, which adds Loom and the local publication. Both produce the identical jar; the
integration checks the sha256. Change the protocol here, then `git subtree pull --prefix=protocol`
in Skyport Minigames.
