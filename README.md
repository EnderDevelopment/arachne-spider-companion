# Arachne: Spider AI Companion

Arachne is a Minecraft Paper plugin that gives every player a personal AI companion named Verity — a spider entity with a conversational, rule-based brain that can chat with you, follow you around, and directly interact with your world. Acting like an in-game assistant with creative-style powers, she can build structures such as houses and towers, place torches, clear terrain, set the time and weather, switch your game mode, and give you items, all through plain chat messages or simple commands.

## Install

1. Build the plugin from source with Maven: run `mvn package` in the project root. The compiled jar is produced as `target/plugin.jar`.
2. Make sure your server runs Paper (or a compatible fork) for Minecraft 1.21 or newer with Java 21.
3. Copy `plugin.jar` into your server's `plugins` folder.
4. Restart the server. The plugin registers the `/verity` command automatically.

## Use

1. Summon your companion with `/verity spawn`. Verity appears as a named spider a couple of blocks in front of you and greets you.
2. Talk to her in normal chat while she is summoned. Chat messages are intercepted while she is with you, so just type things like:
   - `hi` or `help` — greeting and a list of abilities
   - `build a house` — a 5x5 oak-and-glass house with roof and interior light
   - `build a tower` — a 10-block stone brick tower with a campfire on top
   - `place torches` — torches placed in a ring around you
   - `clear area` — removes blocks in a 7x7 area above you
   - `time day`, `time night`, `weather clear`, `weather rain`
   - `creative mode`, `survival mode`
   - `give diamonds` (also `torch`, `bread`/`food`, or other items)
3. Use `/verity come` to teleport her to your side if she falls behind, and `/verity despawn` to dismiss her.
4. While summoned, she follows you automatically: she hops along when you are close and teleports to you when you get more than six blocks away.
5. Run `/verity help` in-game for a quick command and chat reference.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/a6d959a8-7e53-4e4d-a938-2363073970da?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=a6d959a8-7e53-4e4d-a938-2363073970da
