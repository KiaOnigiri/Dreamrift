# Changelog

What changed from version to version, the newest first. The in-game book says how each thing works; this says only what is new.
(Versions before 0.28.0 are not listed here.)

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
