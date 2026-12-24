# Changelog

What changed from version to version, the newest first. The in-game book says how each thing works; this says only what is new.
(Versions before 0.28.0 are not listed here.)

## 1.1.0

**Every picture of the mod is painted anew.** The things are the same and easy to know again; the way they are lit is the game's own.

- **Things one carries.** Each is drawn as a body with a form, lit from the upper left, in up to nine even tones of its own stuff, the
  shadows cooler and the lights warmer. The outline is the thing's own dark tone, lighter where the light falls; there is no black
  line round everything any more, no chequer in place of shade.
- **Blocks.** Stone, boards, bark, leaves, wool, metal and cloth are laid as the game lays them: more tones, closer together, in small
  clean patches along the grain, with an edge that catches the light and a seam in shadow. Dreamstone no longer looks spotted.
- **Creatures.** A dozen tones where there were four or five; folds of cloth, locks of fur and plates each have a light side and a dark
  one, and dark creatures are lit enough to be seen.
- **The rest.** Signs of effects, motes, the rift, the moon and the islands of the far sky, cloaks and boots as they are worn, the pages
  and the cover of the book, the arrows of the stations, the picture of the mod.
- The coals of the Brazier of Vigil lie where they can be seen: they were under the plate of its bowl.
- For those who build from the sources: `tools/paint.py` paints everything. In the sources of 0.29.0 and 1.0.0 the script
  `tools/numbers.py` hid a module of Python's own, and the painters did not start; it is `tools/gen_numbers.py` now.

## 1.0.0

The concept the mod was built from was gone through once more, line by line. Five things in its part on playing alone were not
in the mod, and now are:

- **What creatures remember.** In the dream of a cartographer, an enderman, a drowned or a pillager lies a shard of its memory of
  a place: a temple or a village, the stronghold, a shipwreck, an outpost. Three shards of one kind fold on the interpreter's
  table into a map to the place. Which creatures remember what is data (`dreamrift_memories`).
- **A thread of sleep on a villager or a pet.** Tied in its dream, it lets one look out of its eyes through the viewing mirror, as a
  thread on a player does; the moon compass points to it.
- **A seed of nightmare in the dream of a raid captain.** The raid that comes of his omen comes weakened: its raiders have a fifth
  less of life and come weak and slow for their first half minute. Two numbers set it (`raid.weak_less`, `raid.weak_dazed`).
- **A horse in the dream.** A tamed horse that stood by the bed comes into the dream; ridden out onto the plane, it is not carried
  by the streams and goes up them as easily as down.
- **A villager's dream is a lasting one and grows with its trade.** The same islet every night, a block wider and two dreams
  richer for every level of the villager above the first, with the bench of the profession at the stall.

Also: lighting a lighthouse asked of a place with no hearth does nothing (it could stop the server); 188 numbers in
`dreamrift-numbers.json`.

## 0.29.0

**For those who keep a server or a world**

- **The numbers of the mod can be set.** `config/dreamrift-numbers.json` holds 186 numbers (how long things last, how many there may
  be, what they cost and give, how far they reach, how fast things go) and the life and the blow of each creature of the mod.
  `dreamrift-numbers.txt` beside it says what each is and the least and the most it may be. `/dreamrift numbers` lists what is set
  otherwise; `/dreamrift numbers reload` reads the file again without a restart. Those who join a server are sent its numbers.
- **The game's question about "experimental settings" is passed over** when a world is opened alone. To have it back:
  `"world_warning": "show"` in `config/dreamrift.json`.
- **Peaceful.** The creatures that the mod's places are built upon stay on Peaceful (the nightmare of a dream, Shades of dreams,
  the guard of the Black Crypt, sleeping guards, the Night Terror and its shadow, wandering nightmares, the Dream Eater); their
  blows do a player no harm there, as the game has it. The Sleepless and the Shade that three stains raise by a bed do not come.
- A new chapter of the book, open from the first: **For the keeper of a server**.

**For players**

- **Where from.** Thirty things that no recipe makes say under their name where they come from.
- **EMI, REI and JEI** show what the four stations make, every pairing of the oniric forge, and the three recipes the game cannot
  show of itself (threading the needle, the moon notch, the oniric setting). None of them is needed.

**Fixed**

- Coming back to the plane out of another's dream, one could be set down within reach of a rift and, standing still, be taken into it
  a few seconds later. One is now set down clear of every rift.
- A lost dream on its way into its rift could stay caught on a step of a stream that rises or falls. It now passes through.
- The deeds that open a second socket ask the numbers as they stand, not as they stood when the game began.

## 0.28.0

- In a world begun with this version the far streams of the plane narrow, and from 3150 blocks out a stream may be torn: narrow
  tears to leap, wide ones to bridge. A stream thins to a tongue before a tear.
- Passers-by walk over a tear; a wandering nightmare leaps a narrow one and turns back at a wide one.
- Events of the day can be described by data (`dreamrift_diary`); five come with the mod.
- Bottles ride the steps of a stream; walkers find their way over woven bridges.
