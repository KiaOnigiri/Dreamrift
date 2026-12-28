#!/usr/bin/env python3
"""Paints every picture of the mod, in the order the passes were made: later ones draw over what the earlier ones left, and some read it.
    python3 tools/paint.py            all of it, into src/main/resources
A single pass can be run by itself while one works on it, but tex13.py reads what the passes before it drew: after changing it run this."""
import os, subprocess, sys, time

HERE = os.path.dirname(os.path.abspath(__file__))
PASSES = ('gen_textures tex3 tex4 tex5 tex5b tex5c tex5d tex5e tex5f tex5g tex5h tex5i tex5j tex5k tex5l tex5m tex6 tex7 tex7b '   # as the mod grew
          'tex8 '                                          # creatures, lit (skin.py; as one body in space: form.py)
          'tex16 tex17 '                                   # and the two great ones: the Eater of Dreams, the Great Nightmare
          'tex8b tex10 tex_sky tex_book '
          'tex11 tex12 tex13 '                             # items, blocks, all that is small or far (tone.py, stuff.py)
          'lights_tex '                                    # what is nothing but light: the rift, the firefly
          'tex14 '                                         # what one wears, in forms of its own
          'tex15 '                                         # the streams, which run
          'tex18 '                                         # the nest of the Eater
          'wonder_tex '                                    # the wonders of a dream
          'hotel_tex hotel_items hotel_gui hotel_sky hotel_flats hotel_forms '     # the chapter of the hotel
          'night_tex guard_watch_tex '                    # a night that is borrowed: the bottle, the nails; those who stand watch: the stone owl, the candle in an empty helmet
          'own_tex own_tex2 own_roofs own_cards '                    # a number of one's own, and the wing beyond the hundredth
          'waking_tex '                                    # the chapter «A false awakening»
          'quiet_tex quiet_mobs quiet2_tex '                          # the quiet hour: the chair, the clock in the sky, whoever comes
          'deep_tex deep_mobs deep_moth deep_angler deep_passing deep_whale deep_anchorman deep_bell deep_gui '         # deep sleep: its grounds, things small and solid, creatures (the great ones by themselves: deep_plain.py), screens
          'bed_tex bed_tex2 bed_tex3 bed_doll bed_tex4 bed_tex5 bed_stick bed_mobs bed_page5 bed_draw2 bed_draw3 bed_leaves '     # under the bed: what the room is made of, things, bricks, creatures, drawings in wax
          'guard_night_tex '                               # and those who stand guard by night: the moonflower, the sentinel spindle
          'guard_strange_tex '                             # the guards that are found: a door without a wall
          'guard_shade_tex '                               # those who have hardly a body: one's own shadow, the storyteller
          'guard_kept_tex guard_kept_mobs '                # what has to be kept for one night, and who comes for it
          'plain').split()                                 # and at the end whatever has more tones than the game's own

if __name__ == '__main__':
    t = time.time()
    for name in PASSES:
        r = subprocess.run([sys.executable, os.path.join(HERE, name + '.py')], cwd=os.path.join(HERE, '..'), capture_output=True, text=True)
        if r.returncode:
            print(name, 'failed:\n', r.stderr[-1500:] or r.stdout[-1500:])
            raise SystemExit(1)
        print('%-14s %5.1f s' % (name, time.time() - t), flush=True)
