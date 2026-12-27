# «Deep Sleep»: the section of the dream book about what lies under the plane. It is kept as a ship's log: each chapter begins with an entry made on the spot, at
# such and such a depth, and after it stands what was found out. A chapter written down with memory failing has holes in it (DeepLog.java); it is made whole by
# coming upon the same with a clear head. The words stand in book/<language>/deep.txt; here is which chapters there are, what belongs to them and how their pages
# lie; the two lists, of what can be remembered and of what a thing can do that has a name, are put together out of the game itself. Run from gen_data.py after the
# other book_*.py, before book_finish().
import re
bcat('deep', 'deep_buoy')
BOOK_CATS[-1]['apart'] = True
_deep = lambda names: ['deep_' + n for n in names.split()]


def _log(cid, icon, items='', pages=0):
    """A chapter with the things that belong to it and, if it has nothing else, so many pages of words."""
    bch(cid, 'deep', icon, items=_deep(items))
    for _ in range(pages):
        tx()


# ---- the way there
_log('deep_stream', 'dream_glaze', pages=2)
_log('deep_ferry', 'deep_her_umbrella', 'net')
mob('deep_ferrywoman', scale=30); tx(); tx()
_log('deep_bell', 'deep_porthole', 'buoy', 3)
_log('deep_memory', 'deep_pearl', 'pearl clam', 2)
spot(['deep_pearl', 'deep_clam']); tx()
_log('deep_photos', 'deep_camera', 'camera photo album frame photo_table')
spot(['deep_camera']); tx(); spot(['deep_album', 'deep_frame', 'deep_photo_table']); tx()
_log('deep_gifts', 'deep_whale_shell', 'whale_shell', 2)

# ---- layer after layer
_log('deep_twilight', 'deep_grass', 'grass umbrella her_umbrella letter toy ribbon', 1)
spot(['deep_her_umbrella']); mob('deep_lamp_jelly', scale=34); mob('deep_letters', scale=26); spot(['deep_grass', 'deep_umbrella', 'deep_letter'])
_log('deep_street', 'deep_window', 'tag suit_helmet suit_jacket suit_trousers suit_boots piano', 1)
spot(['deep_piano']); mob('deep_diver', scale=30); spot(['deep_tag']); spot(['deep_suit_helmet', 'deep_suit_jacket', 'deep_suit_trousers', 'deep_suit_boots'])
_log('deep_whales', mc('bone_block'), 'scrap', 1)
spot(['deep_grass', 'deep_whale_shell']); mob('deep_tailor_fish', scale=34); tx()
_log('deep_anchors', 'deep_anchor', 'anchor tether shackle anchor_iron silver_silt dream ledger', 2)
spot(['deep_tether', 'deep_anchor']); mob('deep_anchorman', scale=24); spot(['deep_harpoon'])
_log('deep_silence', 'deep_phone', 'lure silence_bottle sounder goldfish_bowl phone black_silt', 2)
mob('deep_angler', scale=13); tx(); spot(['deep_goldfish_bowl', 'deep_sounder']); spot(['deep_silence_bottle']); tx()
_log('deep_white', 'deep_drift', 'drift paper_ice paper_leaves mailbox', 3)
spot(['deep_drift', 'deep_drift_layer', 'deep_paper_ice', 'deep_paper_leaves', 'deep_mailbox'])
_log('deep_sleeper', 'deep_skin', 'skin linen flannel hair stitch piping lullaby_bell', 2)
spot(['deep_lullaby_bell', 'deep_stitch', 'deep_hair', 'deep_skin'])
_log('deep_insomnia', 'deep_lullaby_bell', 'folded tin')
mob('deep_insomnia', scale=26); tx(); tx(); tx(); spot(['deep_folded', 'deep_tin'])

# ---- what things remember
_log('deep_things', 'deep_pearl_table', 'pearl_table', 3)
_KINDS_EN = [('Weapons in the hand', ['undead', 'crawlers', 'raiders', 'fuse', 'brink', 'first', 'crowd', 'night', 'nightmares', 'herd']), ('Axes and picks', ['grove', 'stump', 'depth', 'vein', 'obsidian', 'dark', 'lava']),
             ('Shovels and hoes', ['shore', 'path', 'hoard', 'harvest', 'field', 'downpour']), ('Bows, crossbows, tridents', ['misses', 'far', 'wings', 'haste', 'storm', 'tide']), ('Shields', ['blast', 'ricochet', 'answer', 'hold']),
             ('Armour: helmet and chestplate', ['grudge', 'gaze', 'whistle', 'breath', 'fear', 'fire', 'poison']), ('Leggings', ['road', 'ladder', 'saddle', 'current']), ('Boots', ['falls', 'sands', 'ice', 'embers']),
             ('Elytra', ['wind', 'wall', 'wingbeat']), ('Rods and instruments', ['moon', 'rain', 'junk', 'hand', 'rest']), ('Anything', ['home', 'anvil'])]
_KINDS_RU = ['Оружие в руке', 'Топоры и кирки', 'Лопаты и мотыги', 'Луки, арбалеты, трезубцы', 'Щиты', 'Броня: шлем и нагрудник', 'Поножи', 'Ботинки', 'Элитры', 'Удочки и приборы', 'Любая вещь']
_java = open(os.path.join(ROOT, '..', 'java', 'com', 'windykindy49', 'dreamrift', 'deep', 'wakeful', 'Memories.java'), encoding='utf-8').read(); _worth = dict((a, int(b)) for a, b in re.findall(r'([A-Z_]+) = (\d+)', open(os.path.join(ROOT, '..', 'java', 'com', 'windykindy49', 'dreamrift', 'deep', 'wakeful', 'Worth.java'), encoding='utf-8').read()))
_mem = {a.lower(): (b, int(c), d) for a, b, c, d in re.findall(r'^    ([A-Z]+)\("(\w+)", (\d+), \(\) -> ([^,]+), ', _java, re.M)}


def _tells(L, k):
    counts, least, n = _mem[k]
    v = eval(n.replace('Worth.', '_W.'), {'_W': type('W', (), _worth)})
    what = L[f'memory.{M}.deep.{k}.tip'].replace('%s', str(v)).replace('%%', '%')
    of = L[f'memory.{M}.deep.count.{counts}'].replace('%s', str(least))
    return f"**{L[f'memory.{M}.deep.{k}']}.** {what}. *{of}*"


assert sorted(_mem) == sorted(k for _, ks in _KINDS_EN for k in ks), sorted(set(_mem) ^ set(k for _, ks in _KINDS_EN for k in ks))
_log('deep_memories', mc('writable_book'), pages=1)
for (_en, _ks), _ru in zip(_KINDS_EN, _KINDS_RU):
    for _i in range(0, len(_ks), 5):
        tx(f'## {_en}\n' + '\n\n'.join(_tells(EN, k) for k in _ks[_i:_i + 5]), f'## {_ru}\n' + '\n\n'.join(_tells(RU, k) for k in _ks[_i:_i + 5]))

exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep3_names.py'), encoding='utf-8').read())                      # their true names

# ---- the dome, and what one builds with
_log('deep_dome', 'deep_dome', 'dome passage', 2)
_log('deep_blocks', 'deep_brass',
     'brass silt pale_silt sod shellstone shellstone_bricks shellstone_brick_stairs shellstone_brick_slab shellstone_brick_wall pearl_tile brass_plating copper_plating porthole window glass pipe chain hatch lamp table_setting figurehead '
     'ship_bell tall_clock ship_wheel', 1)
spot(['deep_window', 'deep_lamp', 'deep_table_setting']); spot(['deep_figurehead', 'deep_ship_bell', 'deep_ship_wheel', 'deep_tall_clock', 'deep_piano'])
