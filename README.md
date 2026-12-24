# Brainage Combat Protocol

Shared payloads and physics helpers between Skyport Minigames (server) and Brainage Combat Companion
(client): combat state, shape, velocity, legacy remote tracking, boat air speed, race-boat collision (`RaceBoatCollision`), and boat air physics constants (`BoatAirPhysics`).
Both mods nest this jar so they always agree on the wire format and shared constants.

Every payload is additive: a client that does not know one never registers it, the server's
`canSend` for it is false, and the server leaves that behaviour to the vanilla client.

Protocol version 2 supports two combat modes: `26.3` for modern combat and `1.7` for legacy combat.
The combat state payload uses those exact ids, and `CombatTrackingPayload` carries `1.7` remote
tracking updates without a mode field.

Build and publish to the local Maven repo both mods read:

```
./gradlew --no-daemon build publish
```

`./gradlew --no-daemon test` alone checks the bytes of every payload and that broken ones are refused.

The jar lands in `build/local-repo/io/github/brainage04/brainage-combat-protocol/<version>/`.
Skyport Minigames and the Companion resolve it from `../brainage-combat-protocol/build/local-repo`.
It is not published anywhere else.

Skyport Minigames keeps this repo as the git subtree `protocol/` and builds it from that source as
its `:protocol` subproject (`build.gradle`). Built on its own, `settings.gradle` selects
`standalone.gradle`, which adds Loom and the local publication. Both produce the identical jar, and
the integration checks the sha256. Change the protocol here, then run
`git subtree pull --prefix=protocol` in Skyport Minigames.
