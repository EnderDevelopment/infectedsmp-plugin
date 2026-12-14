# InfectedSMP — Minecraft Infection Event Plugin

InfectedSMP is a Minecraft plugin for Paper and Spigot 1.21.x servers that adds a complete infection event system to survival gameplay. Admins can start an outbreak and infect patient zero players with `/infection start` or infect individual players with `/infection infect`. Infected players glow permanently and carry a green name tag, visuals that are kept across rejoin, respawn, and even drinking milk. When an infected player kills someone, the victim becomes infected too, spreading the outbreak. When a healthy (non-infected) player kills an infected player, the victim is cured. Infected players also drop their own player head on death. Curing is also possible with a custom Cure item (a tagged honey bottle that cannot be faked with vanilla honey bottles), obtainable via a crafting recipe or the `/infection give` command. All infected players are persisted in `infected.yml` across restarts.

## Install

1. Build the plugin with Maven: run `mvn package` in the project root. The jar is created in the `target/` folder as `plugin.jar`.
2. Copy `plugin.jar` into your server's `plugins/` folder.
3. Restart the server. The plugin registers its recipe and loads saved infections automatically.

Requirements: Java 21, Paper or Spigot 1.21.x, and the `infectedsmp.admin` permission (default: only server operators) to use the command.

## Use

Commands (all require `infectedsmp.admin`):

- `/infection start` — starts the outbreak; every currently infected player is announced as patient zero.
- `/infection infect [player]` — infects the given player, or yourself if no player is given.
- `/infection cure [player]` — cures the given player, or yourself if no player is given.
- `/infection list` — lists all currently infected players.
- `/infection give [player]` — gives the custom Cure item to the given player, or to yourself.

Gameplay behavior:

- Infected players glow and have a green name tag; these visuals are re-applied on join, respawn, and after drinking milk.
- An infected player who kills another player infects the victim.
- A healthy player who kills an infected player cures the victim.
- Infected players drop their own named player head when they die.
- The Cure is a special honey bottle with a persistent data tag. Craft it with the shaped recipe: Diamond in the center, Honey Bottles on the four edges, Bones in the four corners. Drinking it while infected cures you and broadcasts a message. Vanilla honey bottles have no effect.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/cf7b3017-877c-4d78-884f-ca8c87500654?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=cf7b3017-877c-4d78-884f-ca8c87500654
