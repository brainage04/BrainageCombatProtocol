# Brainage Combat Protocol

The payloads Brainage Minigames (server) sends to Brainage Combat Companion (client): combat state,
shape, velocity and tracking. Both mods nest this one jar, so they always agree on the wire format.

Build and publish to the local Maven repository both mods read:

```
./gradlew --no-daemon publish
```

The jar lands in `build/local-repo/io/github/brainage04/brainage-combat-protocol/<version>/`.
Brainage Minigames and the Companion resolve it from `../brainage-combat-protocol/build/local-repo`.
It is not published anywhere else.

The history up to 1.3.0 is the `protocol/` module of Brainage Minigames, split out with `git subtree`.
