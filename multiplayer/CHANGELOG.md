# Patch notes

Newest first. Only the newest version is downloadable here.

## 0.20.13 (2026-12-21)

- The Mods page showed Multiplayer 0.20.11 and 0.20.12 as CHANGED COPY although nothing in them was changed: the PC certificates file that came into the ZIP in 0.20.11 was counted in the signature but not by the Mods page. 0.20.13 is signed the way the Mods page checks it, so it says OFFICIAL again.
- Nothing else changed.
- Plays with 0.19.0 to 0.20.12.

## 0.20.12 (2026-12-21)

- Later levels run smoother for joiners: enemies the game hides (in a room you cannot see into) or that are far away are moved less often.
- Other players and drones behind walls are moved every 6th frame instead of every frame, using the game's own room culling.
- Finger poses that arrive unchanged are not worked out again.
- When a camo mod is turned on or off, other players' guns are painted again.
- Fuse boxes work for everyone: pulling a fuse switches the laser doors off for all players, and the fuse leaves the box for them too.
- Other players you cannot see (behind walls, in another room) are not drawn until you could see them.
- Camos on held magazines are shown to others, and so is how a camo is fitted on the gun.
- Moving camos move for the other players too (older versions still see the still picture).
- A magazine or attachments with a camo of their own show it for the other players too.
- Campaign levels run smoother: the slow searches for items, doors and drones run a third as often.
- A knife or axe cut by a joiner now cuts the part off the host's enemy too, so it comes off for everyone.
- Plays with 0.19.0 to 0.20.11.

## 0.20.11 (2026-12-21)

- PC (Venture): joining and hosting work. One ZIP for Quest and PC: it notices Venture by itself and only then switches on its PC fixes; the certificates come in the ZIP.
- Other players' fingers are worked out only in the frames they are drawn in, and not at all while a hand is still.
- Empty pockets of other players are no longer placed every frame; pocket items are not switched on again every frame.
- The status file for the PC tools is written about once a minute unless those tools are installed, and is smaller.
- Plays with 0.19.0 to 0.20.10.

## 0.20.10 (2026-12-17)

- Joining: "No answer from the host" over and over. Every try went straight to the host, and some networks never let that through. Now every other try goes through Epic's relay servers, after a fresh connection to Epic. The way that worked is used first the next time. Works with an older host too.
- A host that nobody can reach (its own connection to Epic went dead) notices that somebody is waiting and opens the room again, with the same code.
- A copy of a friend's gun no longer hangs in the air after a magazine or attachment goes on or comes off. The old copy is put away and now stays away.
- Guns with many pieces (a full set of attachments) are shown to the others. Until now they got no change of such a gun, or never saw it.
- The host in a campaign level is seen by everyone again. If the host's game says "loading" for good, the level counts after half a minute, and the others show a host who stays at "loading" after 4 s, also one who was there for a moment first.
- The log and its page in the settings are gone.
- Plays with 0.19.0 to 0.20.9.

## 0.20.9 (2026-12-17)

- Joining: a place in the room is no longer kept for someone who was refused (another version, kicked, a locked room). In a room for two they could keep everyone else out for as long as they tried.
- Changing "Max players" while hosting no longer changes who gets into the room that is open.
- A try that comes to nothing is cleaned up on both sides, so the next one starts fresh.
- Cancel really cancels: you could still end up in the room, or open one, a moment later.
- Instead of "disconnected (timed out)" the menu says what is wrong: the host does not answer, the room is full, or the host did not let you in. It tries again by itself, less and less often, until you press Cancel.
- Opening or joining a room no longer hangs for good when an answer from the Epic servers never comes.
- Joining while others already hold guns: you get how each gun is set right away (attachments, magazine, selector, bolt). Until now that came only with the holder's next change or after up to 10 s, and the gun looked plain until then.
- The fire selector on a friend's gun: if measuring its lever went wrong once, your hand could work it only with the buttons. It is now measured again. Moving it fast through its stops no longer loses the last one.
- If a friend's gun could not be shown with its attachments at first, it is tried again instead of staying plain.
- A loose piece on a friend's gun that you worked on no longer stays in the air.
- The log also notes each step of joining. Room codes are now left out of error lines too; after a failed join one could be in the log on your own headset.
- Plays with 0.19.0 to 0.20.8.

## 0.20.8 (2026-12-17)

- The host no longer turns invisible for everyone when they die or reach the end of a level.
- A player who could not be shown because of an error comes back by themselves, also without leaving the room.
- One held item that cannot be sent no longer makes the whole player disappear for the others.
- Two of the same gun in someone's hands no longer show a third one when one of them fails.
- You no longer stand inside each other's walls when your level turns out to be another one than the host's.
- Fewer items that hang in the air: copies that only half worked, came loose or lost their group are cleaned up.
- Guns and magazines swapped quickly show the right one for the others.
- New page in Settings: Something wrong? Removes left-over items, shows missing players again, and notes what happened in a log on your own headset. No names or room codes in it, nothing is sent, and it can be switched off.
- Plays with 0.19.0 to 0.20.7.

## 0.20.7 (2026-12-16)

- Much shorter freezes right after a level loads, above all for the host with friends in the room.
- Enemies no longer shoot at the empty spot where a friend was before they died or went to another level.
- Doors, lids and breakables that changed while you were loading are set a few per frame, and none is forgotten. A friend who arrives also sees the doors that were opened just then.
- Hosting with many enemies and friends costs less in every frame.
- No more row of slow frames every 30 seconds.
- Plays with 0.19.0 to 0.20.6.

## 0.20.6 (2026-12-16)

- Multiplayer says OFFICIAL on the Mods page again. After the online update to 0.20.5 it said CHANGED COPY, because a file that 0.20.5 no longer has was left in its folder. Nothing was wrong with the mod itself. The file is cleaned up within two minutes of the update.
- Blocking a player or marking a mod as private made it a CHANGED COPY too. Your block list and private mods are kept.
- Plays with 0.19.0 to 0.20.5.

## 0.20.5 (2026-12-16)

- A friend whose game closed and who comes straight back is seen by everyone at once. They could stay invisible for as long as they had played before, and mods and pictures stopped loading for them.
- Letting go of the slide catch or bolt release on a gun someone else holds works. The message for it never arrived.
- Players and items no longer stand still when there is a lot going on. Some messages were too big to be sent at all: a dozen items moving at once, or two guns in hand together with data of other mods.
- When one mod of several cannot be downloaded, the others still are. They waited for ever, and no other mod could be downloaded until the game was restarted. The same happened when the host left in the middle of a download.
- Friends hear each other when the host has voice chat switched off.
- An update of this mod that fails or is interrupted never loses your settings and pictures.
- An item you bring out is offered to the host again when that did not work the first time. Only you had it then.
- Letting go of one of two identical guns shows it at once. It was invisible for a second. A gun that cannot be shown in a friend's hand is now shown where it is, not left out.
- Items no longer hang in the air for the others when the last messages about their fall get lost. It happened to things that kept shaking a little after they landed. Where an item came to lie now always arrives, and the host checks it a few times a minute.
- Items at rest that are turned the wrong way are put right.
- A magazine or round you put into a friend's gun on a slow connection leaves your hand. After a few seconds without an answer you kept it as well.
- Items that others move follow as fast at a low frame rate as at a high one.
- No more freeze for the host when friends arrive in a level full of items and enemies: what is in it is sent a little every frame, and once for friends who arrive together.
- Much shorter hitches right after a level loads: doors, props, items and enemies are taken in a few at a time. Finding the doors and props alone froze the game for almost a tenth of a second in a full level.
- Fewer long frames in play too: the look at what every enemy wears and holds is spread out, new items are spread out more, and mod downloads take less time while the game is slow.
- With shared pockets switched on: an item for a full pocket lands in front of its owner and is not lost, and pockets no longer hang in the air when a player goes away.
- The creator badge is gone.
- Plays with 0.19.0 to 0.20.4. Most of these fixes need 0.20.5 on the host.

## 0.20.4 (2026-12-16)

- Going on to the next bunker stage takes everyone along once. Players could go through the loading screen several times: their game was fetched again while it was still building the level, or went to the scoreboard twice.
- A friend who loses the connection while a level loads comes back into that level once. They could be put in the loading screen again and again.
- A slow load no longer drops a player from the room.
- When Epic's servers lose your room, you stay the host and everyone stays in. It said "hosting" again before, and for that time nothing was synced.
- At the scoreboard the host continues for everyone. Another player who presses Continue is told so. Someone who is there before the host waits for them, or presses Continue to go back to the host's level.
- Magazines go into another player's gun and stay there. The picture of the magazine in their hand could go in first, and the real one then fell out.
- Your own magazine stays in your gun when someone else reloads theirs.
- Guns no longer leave a copy hanging in the air when a magazine goes in or an attachment is put on.
- A quick rack of someone else's gun loads it, also when its slide was locked back. Both fixes work for every gun.
- A handful of rounds no longer multiplies for the host every time it changes. That made the game slower the longer it ran. Levels with many placed props also cost less.
- What you drop in the first seconds of a new level no longer disappears.
- Gloves and other things a friend gave you stay yours. They were gone after the next level, because the game saved them empty. The same happened to what you put in your stash right after someone gave it to you.
- Your stash only takes your own things. What another player put in theirs could show up in yours, where it did not work.
- Recycling uses an item up for everyone. Other players could recycle the same item again and again.
- Vendors are shared: you see the recycler and the shelf open and close, and the app on the screen change, when another player uses them.
- Ammo terminals show how much is left when another player used them.
- Less stutter for the host in places full of enemies.
- Enemies no longer jerk back when a message arrives late, and those of the last level go away at once when the host moves on.
- Plays with 0.19.0 to 0.20.3, but most of these fixes need 0.20.4 on both sides.

## 0.20.3 (2026-12-16)

- Guns and items no longer freeze in the air, go missing or turn up twice for some players. Messages that came late or out of order caused it, and the host now also checks a few times a minute that everyone has the same items in the same place. Everyone in the room needs 0.20.3 for all of it.
- Levels are the same for everyone: what is placed by chance (loot, props, guns, doors, traps) now comes from the host's game, also after someone died and starts again.
- Someone else racking your gun moves your bolt or slide with their hand, the whole way, also when the connection is slow. It used to wait until they were done and then jump. Both need 0.20.3 (and the host).
- Magazines no longer disappear for a moment when someone loads or unloads another player's gun.
- When a player dies outside the Facility, the level and its items stay. They come back where they started, with full health.
- Mods stay as they are when you join, leave or host a room. Nothing is switched off or on any more.
- When someone in the room has a newer official version of a mod you have, yours is updated by itself. A mod you switched off stays off. Mods made by other people still ask first.
- Private mods (Online page, Settings): mark a mod as private and nobody is offered it or sees that you have it. A mod can also say "sync": false in its mod.json.
- Tap a player on the Online page: mute them, set their volume, hide their mods or hide them. As the host you can also kick or block them.
- Hosts can lock the room so nobody new joins, and let kicked or blocked players back in (Online page, Room).
- Other players no longer show your own wounds, or black and striped skin.
- Plays with 0.19.0 to 0.20.2, but the item, level and racking fixes need 0.20.3 on both sides.

## 0.20.2 (2026-12-16)

- Going on to the next bunker stage no longer empties the pockets of everyone but the host. You arrive with what you had on you and what you were holding. Only the players who follow the host need 0.20.2 for this.
- When someone works your slide, bolt or charging handle, you see it move with their hand, also on a quick pull. It used to stay still until they let go. Both players need 0.20.2.
- A magazine somebody else spawned goes into a gun that another player holds. Before, only magazines you spawned yourself did.
- Putting a magazine into someone else's gun no longer makes your hand take hold of the charging handle when the magazine seats.
- Metallic gun camos show for the other players. They used to see the plain gun.
- Far fewer dropped frames when another player reloads.
- The Tippy ammo terminal keeps working in a room, and the rounds it puts into a magazine show for everyone.
- Plays with 0.19.0, 0.20.0 and 0.20.1.

## 0.20.1 (2026-12-15)

- You can work a gun someone else is holding, as if it were in your own hands: rack its slide or charging handle, pump it, cycle its bolt, flip its fire selector, take its magazine out, put rounds or a speedloader in, open and shut a break-action or a revolver's cylinder, cock its hammer, and take a round back out of an open breach.
- The holder's own gun does the work, so safeties and locks behave as on the real gun (a Skorpion on safe can't be racked).
- For this the host and both players need 0.20.1. Plays with 0.19.0 and 0.20.0, which just don't get it.
- Tested in VR with: Python revolver, M1911A1 and other pistols, Model 37, Contender G2, Coach Gun, derringers, Throwback single shotguns, Vz61 and Vz68 Skorpion, Sterling Mk4, Mk5 and Mk7, P90 (both), Ruger 10/22, M4A1, S2000, Sharps pepperbox, AK lever selector, M24.

## 0.20.0 (2026-12-14)

- Held guns and items follow the hand smoothly instead of sliding and trailing behind.
- Taking a gun from someone keeps its magazine, and everyone sees the real rounds in it.
- No more doubled guns, magazines or rounds when two players grab the same thing.
- Used-up, exploded and pocketed items disappear for everyone within about a quarter second.
- Everyone can drag and push enemies, not only the host. Enemies go for every player.
- Reviving is more reliable: each helper has their own 3 seconds and lost revives are sent again.
- No damage in the first 5 seconds after arriving in a level.
- You can put a magazine into a gun someone else is holding.
- Fixed items that turned invisible for others, hung in mid-air, or fell out of the level for ever.
- Lids and doors no longer open and close by themselves.
- Less work per frame for enemies fighting players.
- Melee hits on enemies reach the other players again on game update 20261210B.
- Plays with 0.19.0. For the fixes the host should have 0.20.0, and it is best if everyone does.

## 0.19.0 (2026-12-13)

- New name: the mod is now called H3VRMP Multiplayer everywhere.
- Works with game updates 20261124C and 20261204F.
- Install this one by hand once: versions before 0.19.0 can't update themselves to it, because the mod's id changed. Remove the old Multiplayer first, then use Import ZIP. Later updates install themselves again.
- Plays only with 0.19.0: everyone in a room needs it.

## 0.18.1 (2026-12-13)

- In a room nothing pauses the game any more: not the pause menu, not the headset's own menu. Before, time stopped for that one player, and when it was the host, also for the enemies and respawns they run for everyone. The menus still open, so you can still leave. You can still be hit while you look at them. Pausing works again as soon as you leave the room.
- Plays with 0.18.0.

## 0.18.0 (2026-12-12)

- Downed, not dead: in a room, a player whose health runs out goes down instead of dying. Your hotdog body lies on the ground where you fell and you watch it from a step back. A panel counts down to the normal respawn (30 s), and you can hold B or Y to give up. Held items drop.
- Revive: put an empty hand on a downed teammate's chest and hold the trigger for 3 s. The text over the body shows how far along you are. They get up where their body lies with 30% health.
- Melee on players (PvP rooms): your blades stab, slice and stick in other players the way they do in enemies, with the same cuts and sounds. A blade that cuts right through, or a blade hit that kills, takes the part off: that player is dead and can't be revived. Fists, gun butts and other heavy things hurt but never cut.
- Finish a downed player (PvP rooms): hit them on the ground and they are dead, no revive. One bullet or blow (fist, gun butt, anything heavy) to the head or three anywhere else does it, and so does a blade or a close grenade. Bullets and blows in the first 0.7 s after they go down don't count, so the burst that downed them doesn't finish them too.
- Dismembered bodies: a downed body can be cut up or blown apart like an enemy's. Once it is, there's no revive and the player respawns after 3 s. In Co-op, players can't cut downed bodies, but grenades still can.
- A respawn always resets health, hands and movement, and removes the body for everyone.
- Fixed: letting go of a melee weapon after another player or a synced enemy had gone could stop the game's physics step, so a gun in your other hand fell to the floor (for example while putting a magazine in).
- Fixed: in rooms where bullets fall back to the simple hit check, hits from other players did nothing after the last game update.
- Fixed: buttons on the Online page looked highlighted until you pointed at them. They now light up only while you point.
- Fixed: after Multiplayer was reloaded or updated, some wrist menu tabs could miss a page switch.
- Fixed: a joined player's body could hang bent over, pushed by an invisible backpack.
- Recognises the latest official mod releases.
- Plays only with 0.18.0: a player on an older version would see a downed player as dead and couldn't revive them.

## 0.17.4 (2026-12-12)

- Other players' health shows as a row of hotdogs under their name, like the health bar on your wrist menu, instead of a number. It fills from the left, shows only when they are hurt, faces you and fades with the name tag.
- Plays with 0.12.0 to 0.17.3.

## 0.17.3 (2026-12-12)

- One more official mod id, and the newest released official mods are on the built-in list, so they show OFFICIAL even in a room whose host has an older version.
- Plays with 0.12.0 to 0.17.2.

## 0.17.2 (2026-12-12)

- One more official mod: a copy that uses its name with other files is tagged CHANGED COPY and can never replace your official copy.
- The newest released official mods are on the built-in list too, so they show OFFICIAL even in a room whose host has an older version.
- Plays with 0.12.0 to 0.17.1.

## 0.17.1 (2026-12-12)

- One more official mod: a copy that uses its name with other files is tagged CHANGED COPY and can never replace your official copy.
- The newest released official mods are on the built-in list too, so they show OFFICIAL even in a room whose host has an older version (which sends no signature).
- Plays with 0.12.0 to 0.17.0.

## 0.17.0 (2026-12-12)

- Smoother players: the delay other players are drawn with now follows each connection (70-350 ms) instead of a fixed 100 ms, changes gently, and a late update is bridged for a moment, so players no longer freeze and jump on a bumpy connection. Heads and hands move along smooth curves.
- Shots use the same timing as the player, so they stay in sync with their gun.
- Tracer rounds: other players now see your tracers as a glowing streak in that round's own colour, until it hits a wall. Before, they saw none.
- Safer mods from other players: an OFFICIAL tag for unchanged released mods, a red CHANGED COPY tag for a mod that uses an official mod's name with other files (not picked unless you pick it), and a changed copy can never replace your official copy, not even as an "update".
- Fixes: grenade blasts, bullet impacts and doors from another level no longer affect yours; shots fired outside a room are no longer sent in a burst when you join; joiners see each other's fingers; a player who reconnects gets the whole room again.
- Plays with 0.12.0 to 0.16.2 (older versions just don't see the tracer streaks or the new tags).

## 0.16.2 (2026-12-12)

- Fixed a cause of random game crashes, often when the headset paused or a minute or so after the game started. Multiplayer talks to Android's Java for voice chat, pictures and update checks, and the online service (EOS) does too; the way those calls were made could leave the game in a broken state that crashed it later. All of them are made the safe way now.
- Plays with 0.12.0 to 0.16.1.

## 0.16.1 (2026-12-12)

- ModNet is safe for many mods at once: all mods together get at most 1200 characters per position update. When they ask for more, they take turns, so no message can grow big enough to drop a player.
- The update check always gets the newest update file. Before, GitHub's 5-minute cache could hide a release that had just come out.
- MODNET.txt: how to keep a mod compatible when players have different versions of it, and the current limits (NET.mp.limits).
- Plays with 0.12.0 to 0.16.0.

## 0.16.0 (2026-12-12)

- ModNet: other mods can now sync over Multiplayer without being part of it. A mod opens a channel; Multiplayer carries its small state with the position updates (and one-off messages), and the mod draws the other players' copies itself. MODNET.txt in the ZIP explains how to use it.
- Players without a mod, or with an older Multiplayer, simply do not see that mod's things; nothing else changes.
- Cost: nothing while no mod sends anything; a few dozen bytes per position update while one does.
- Plays with 0.12.0 to 0.15.3.

## 0.15.3 (2026-12-11)

- Online updates: the mod checks for a newer version once per game start. A popup and an Update row on the Online page offer it; nothing installs until you tap Update twice, and never while you are in a room.
- If a new version does not start, the mod puts the old one back by itself.
- When a room runs a newer version, the Online page says to update to join it.
- Plays with 0.12.0 to 0.15.2.
