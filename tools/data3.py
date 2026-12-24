# The data of the third stage: stations, sleep blocks, potions, nightmares. Run from gen_data.py, which gives it w, tag, shaped, shapeless, pool, item, count, chance and the rest.

# ---------------------------------------------------------------- tags
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed'])
tag('items', M, 'passes_to_waking', [f'{M}:dream_fragment', f'{M}:villager_token', f'{M}:nightmare_scrap', f'{M}:dream_essence', f'{M}:story_page'])
tag('items', 'minecraft', 'arrows', [f'{M}:sleepy_dart'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box'])
tag('worldgen/structure', M, 'on_dream_maps', [f'{M}:sleep_shrine'])

# ---------------------------------------------------------------- loot
entity_loot('shade', [pool([item(f'{M}:dream', [count(1, 3)])]), pool([item(f'{M}:nightmare_scrap')], conditions=[chance(0.15)])])
for b in ['spinning_wheel', 'dream_still', 'moon_basin', 'interpreter_table', 'dream_mobile', 'sleep_incense', 'sleep_trap', 'music_box', 'night_light', 'wind_chimes', 'bed_leash', 'sleep_grass']:
    block_self(b)

# ---------------------------------------------------------------- recipes
def station(name, kind, parts, result, n=1, time=100):
    w(f'{D}/{M}/recipes/{name}.json', {'type': f'{M}:station', 'station': kind,
        'parts': [{'ingredient': ({'tag': p[1:]} if p.startswith('#') else {'item': p}), 'count': c} for p, c in parts],
        'result': {'item': f'{M}:{result}', 'count': n}, 'time': time})

shaped('spinning_wheel', ['S S', 'SCS', 'PPP'], {'S': 'minecraft:stick', 'C': f'{M}:sleep_core', 'P': '#minecraft:planks'}, 'spinning_wheel')
shaped('moon_basin', ['A A', 'ACA', ' K '], {'A': 'minecraft:amethyst_shard', 'C': f'{M}:sleep_core', 'K': 'minecraft:cauldron'}, 'moon_basin')
shaped('interpreter_table', [' F ', ' D ', ' L '], {'F': 'minecraft:feather', 'D': f'{M}:dream_fragment', 'L': 'minecraft:lectern'}, 'interpreter_table')
shaped('dream_still', ['GCG', 'CBC', 'C C'], {'G': 'minecraft:glass', 'C': 'minecraft:copper_ingot', 'B': 'minecraft:brewing_stand'}, 'dream_still')
shaped('night_light', [' D ', 'DLD', ' D '], {'D': f'#{M}:dreams', 'L': 'minecraft:lantern'}, 'night_light')
shaped('music_box', [' D ', 'GNG', ' G '], {'D': f'#{M}:dreams', 'G': 'minecraft:gold_ingot', 'N': 'minecraft:note_block'}, 'music_box')
shaped('sleepy_dart', [' A ', 'ASA', ' A '], {'A': 'minecraft:arrow', 'S': f'{M}:sleepy_sand'}, 'sleepy_dart', 4)
shaped('lullaby_flute', [' BS', ' B ', 'D  '], {'B': 'minecraft:bamboo', 'S': 'minecraft:string', 'D': f'#{M}:dreams'}, 'lullaby_flute')
shaped('wind_chimes', [' S ', 'TTT', 'NNN'], {'S': 'minecraft:stick', 'T': 'minecraft:string', 'N': 'minecraft:gold_nugget'}, 'wind_chimes')
shapeless('nightmare_seed', [f'#{M}:dreams', f'#{M}:dreams', f'#{M}:dreams', f'#{M}:dreams', 'minecraft:fermented_spider_eye'], 'nightmare_seed')
shapeless('sleep_incense', ['#minecraft:candles', f'{M}:sleep_grass'], 'sleep_incense')
shapeless('sleepy_tea', ['minecraft:potion', f'{M}:sleep_grass', 'minecraft:sugar'], 'sleepy_tea')
shapeless('sleep_trap', ['minecraft:stone_pressure_plate', f'{M}:sleepy_sand'], 'sleep_trap')
shapeless('bed_leash', ['minecraft:lead', 'minecraft:iron_ingot'], 'bed_leash')
station('dream_thread', 'spinning_wheel', [(f'{M}:tangled_thread', 1), (f'#{M}:dreams', 4)], 'dream_thread', 2, 120)
station('dream_mobile', 'spinning_wheel', [('minecraft:stick', 2), (f'{M}:dream_thread', 2), (f'{M}:dream_essence', 1)], 'dream_mobile', 1, 200)

# ---------------------------------------------------------------- item models
for n in ['dream_thread', 'moon_water', 'dream_essence', 'nightmare_scrap', 'nightmare_seed', 'potion_page', 'sleepy_tea', 'sleepy_dart', 'night_light', 'wind_chimes', 'dream_mobile', 'sleep_incense']:
    imodel(n)
imodel('lullaby_flute', parent='minecraft:item/handheld')
imodel('nightmare_blade', parent='minecraft:item/handheld')
w(f'{A}/models/item/sleep_grass.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/sleep_grass'}})
for b, m in [('spinning_wheel', 'spinning_wheel'), ('dream_still', 'dream_still'), ('moon_basin', 'moon_basin_0'), ('interpreter_table', 'interpreter_table'), ('music_box', 'music_box'),
             ('sleep_trap', 'sleep_trap'), ('bed_leash', 'bed_leash')]:
    w(f'{A}/models/item/{b}.json', {'parent': f'{M}:block/{m}'})

# ---------------------------------------------------------------- block models
def auto(tex, sides=('north', 'south', 'east', 'west', 'up', 'down')):
    return {d: face(tex) for d in sides}
def model(name, textures, elements, cutout=True, extra=None):
    m = {'parent': 'minecraft:block/block', 'textures': textures, 'elements': elements}
    if cutout:
        m['render_type'] = 'minecraft:cutout'
    if extra:
        m.update(extra)
    w(f'{A}/models/block/{name}.json', m)
def facing_states(name, variants):
    """variants: {'working=false': 'model', ...} -> all four facings of each."""
    out = {}
    for key, mdl in variants.items():
        for d in ROT:
            out[(f'facing={d},' + key) if key else f'facing={d}'] = {'model': f'{M}:block/{mdl}', 'y': ROT[d]}
    w(f'{A}/blockstates/{name}.json', {'variants': out})
V = 'minecraft:block/'

def piece(a, b, ns=None, we=None, up=None, down=None, tex='#p', turn=None, **own):
    """A box with the piece of the picture for its two long sides, its two ends, its top and its bottom given; what is not given is not drawn.
    turn: (axis, angle, origin); own: a side by name. A piece may come with a texture of its own: (texture, piece)."""
    f = {}
    given = [(d, v) for sides, v in ((('north', 'south'), ns), (('west', 'east'), we), (('up',), up), (('down',), down)) for d in sides if v is not None] + list(own.items())
    for d, v in given:
        f[d] = face(v[0], list(v[1])) if isinstance(v[0], str) else face(tex, list(v))
    b_ = box(list(a), list(b), f)
    if turn:
        b_['rotation'] = {'origin': list(turn[2]), 'axis': turn[0], 'angle': turn[1]}
    return b_


def hoop(cx, cy, cz, r, axis, depth, ns, out, ins, tex='#p', thick=1.0):
    """Eight bars round a middle: a ring that stands (axis z) or lies (axis y), r from its middle to the outside of a bar. ns: the flat side of a bar, out and
    ins: its outer and its inner side. The slanting bars are a hair thinner, so that no two flat sides lie in one plane."""
    half = r * 0.41421
    els = []
    for turned in (0, 45):
        d = depth / 2 - (0.03 if turned else 0)
        t = (axis, turned, [cx, cy, cz]) if turned else None
        if axis == 'z':
            els += [piece([cx - half, cy + r - thick, cz - d], [cx + half, cy + r, cz + d], ns=ns, up=out, down=ins, tex=tex, turn=t),
                    piece([cx - half, cy - r, cz - d], [cx + half, cy - r + thick, cz + d], ns=ns, up=ins, down=out, tex=tex, turn=t),
                    piece([cx - r, cy - half, cz - d], [cx - r + thick, cy + half, cz + d], tex=tex, turn=t, north=ns, south=ns, west=out, east=ins),
                    piece([cx + r - thick, cy - half, cz - d], [cx + r, cy + half, cz + d], tex=tex, turn=t, north=ns, south=ns, west=ins, east=out)]
            for e in els[-2:]:                                                # an upright bar shows the same strip, turned
                for f in e['faces'].values():
                    f['rotation'] = 90
        else:
            els += [piece([cx - half, cy - d, cz - r], [cx + half, cy + d, cz - r + thick], up=ns, down=ns, north=out, south=ins, tex=tex, turn=t),
                    piece([cx - half, cy - d, cz + r - thick], [cx + half, cy + d, cz + r], up=ns, down=ns, north=ins, south=out, tex=tex, turn=t),
                    piece([cx - r, cy - d, cz - half], [cx - r + thick, cy + d, cz + half], west=out, east=ins, tex=tex, turn=t, up=ns, down=ns),
                    piece([cx + r - thick, cy - d, cz - half], [cx + r, cy + d, cz + half], west=ins, east=out, tex=tex, turn=t, up=ns, down=ns)]
            for e in els[-2:]:
                for d_ in ('up', 'down'):
                    e['faces'][d_]['rotation'] = 90
    return els


# spinning wheel: a bench on four legs with a treadle under it; two posts, and between them the wheel, a ring of eight staves with eight spokes and a heart
# of a sleep core; to the left the bobbin with the thread of dreams and the distaff with its tuft of cloud. While it works the wheel and the treadle are drawn
# by client/render/StationRenderers: they go round and rock; so there is a model of all of it, one without what moves, and one of each thing that does
def spinning_wheel(name, stands=True, wheel=True, treadle=True):
    c = [10, 10, 8]
    els = []
    if stands:
        els.append(piece([1, 2, 5], [15, 4, 11], ns=[0, 0, 14, 2], we=[0, 8, 6, 10], up=[0, 2, 14, 8], down=[0, 2, 14, 8]))
        for x in (1, 13):
            for z in (5, 9):
                els.append(piece([x, 0, z], [x + 2, 2, z + 2], ns=[10, 8, 12, 10], we=[10, 8, 12, 10]))
        els += [piece([9, 4, 5], [11, 11, 6], ns=[6, 8, 8, 15], we=[8, 8, 9, 15], up=[6, 15, 8, 16]),
                piece([9, 4, 10], [11, 11, 11], ns=[6, 8, 8, 15], we=[8, 8, 9, 15], up=[6, 15, 8, 16]),
                piece([9.5, 9.5, 4.5], [10.5, 10.5, 11.5], ns=[14, 8, 15, 9], we=[14, 9, 15, 10], up=[14, 8, 15, 9], down=[14, 9, 15, 10]),
                piece([2, 4, 5], [3, 10, 6], ns=[9, 8, 10, 14], we=[9, 8, 10, 14], up=[9, 8, 10, 9]),
                piece([2, 4, 10], [3, 12, 11], ns=[9, 8, 10, 16], we=[9, 8, 10, 16]),
                piece([1.5, 7.5, 6], [3.5, 9.5, 10], we=[10, 10, 14, 12], up=[10, 10, 14, 12], down=[10, 10, 14, 12]),
                piece([1, 11, 9], [4, 14, 12], tex='#wool', ns=[0, 0, 3, 3], we=[0, 0, 3, 3], up=[4, 0, 7, 3], down=[4, 4, 7, 7]),
                piece([1.5, 14, 9.5], [3.5, 15, 11.5], tex='#wool', ns=[0, 4, 2, 5], we=[0, 4, 2, 5], up=[4, 0, 6, 2]),
                # the thread from the bobbin to the wheel, along the slope of the ring
                piece([2.6, 9.6, 7.75], [7.4, 9.85, 8.25], ns=[10, 10, 14, 10.5], up=[10, 10, 14, 10.5], down=[10, 11, 14, 11.5], turn=('z', 45, [2.6, 9.6, 8]))]
        for d in ('up', 'down'):                                              # the bobbin lies along the axis: the strip of thread runs round it
            els[10]['faces'][d]['rotation'] = 90
    if treadle:
        els.append(piece([4, 0.5, 2.5], [9, 1.5, 6.5], ns=[2, 0, 7, 1], we=[2, 0, 6, 1], up=[10, 12, 15, 16], down=[10, 12, 15, 16]))
    if wheel:
        els += hoop(*c, 5.5, 'z', 2, [0, 10, 4.5, 11], [0, 11, 4.5, 13], [0, 13, 4.5, 15])
        for turn in (0, 45):
            t, d = ('z', 45, c) if turn else None, 0.47 if turn else 0.5
            els += [piece([9.5, 5.5, 8 - d], [10.5, 14.5, 8 + d], ns=[5, 10, 6, 16], we=[5, 10, 6, 16], turn=t),
                    piece([5.5, 9.5, 8 - d * 0.96], [14.5, 10.5, 8 + d * 0.96], ns=[5, 10, 6, 16], up=[5, 10, 6, 16], down=[5, 10, 6, 16], turn=t)]
            for f in els[-1]['faces'].values():
                f['rotation'] = 90
        els.append(piece([9, 9, 7], [11, 11, 9], ns=[12, 8, 14, 10], we=[12, 8, 14, 10], up=[12, 8, 14, 10], down=[12, 8, 14, 10], turn=('z', 45, c)))
    model(name, {'p': f'{M}:block/spinning_wheel_parts', 'wool': f'{M}:block/spinning_wheel_wool', 'particle': f'{M}:block/spinning_wheel_parts'}, els)
spinning_wheel('spinning_wheel'); spinning_wheel('spinning_wheel_on', wheel=False, treadle=False)
spinning_wheel('spinning_wheel_wheel', stands=False, treadle=False); spinning_wheel('spinning_wheel_treadle', stands=False, wheel=False)
facing_states('spinning_wheel', {'working=false': 'spinning_wheel', 'working=true': 'spinning_wheel_on'})

# dream still: a hearth of dark brick, on it a round copper pot, a glass bulb under a copper cap, a pipe out of the cap and down into a flask on its own foot
def dream_still(name, on):
    s = '#hearth'
    els = [piece([2, 0, 3], [11, 3, 13], north=(s, [0, 0, 9, 3]), south=(s, [0, 13, 9, 16]), west=(s, [0, 3, 10, 6]), east=(s, [0, 3, 10, 6]), up=(s, [6, 6, 15, 16]), down=(s, [6, 6, 15, 16])),
           piece([3, 3, 4], [10, 4, 12], ns=[9, 0, 16, 1], we=[8, 8, 16, 9]),
           piece([2, 4, 3], [11, 8, 13], ns=[0, 0, 9, 4], we=[0, 4, 10, 8], up=('#top', [0, 0, 9, 10]), down=('#top', [0, 0, 9, 10])),
           piece([3, 8, 4], [10, 9, 12], ns=[9, 0, 16, 1], we=[8, 8, 16, 9], up=('#top', [9, 0, 16, 8])),
           piece([5, 9, 6.5], [8, 10, 9.5], ns=[10, 1, 13, 2], we=[10, 1, 13, 2]),
           piece([4, 10, 5.5], [9, 14, 10.5], tex='#glass', ns=[0, 0, 5, 4], we=[0, 0, 5, 4], up=[0, 4, 5, 9], down=[0, 4, 5, 9]),
           piece([4.5, 10.2, 6], [8.5, 12.2 if on else 11.2, 10], tex='#brew', ns=[0, 0 if on else 1, 4, 2], we=[0, 0 if on else 1, 4, 2], up=[0, 4, 4, 8]),
           piece([5, 14, 6.5], [8, 15, 9.5], ns=[13, 1, 16, 2], we=[13, 1, 16, 2], up=[13, 2, 16, 5]),
           piece([6, 15, 7.5], [7, 16, 8.5], ns=[10, 3, 11, 4], we=[10, 3, 11, 4], up=[10, 3, 11, 4]),
           piece([8, 14, 7.5], [14, 15, 8.5], ns=[0, 9, 6, 10], east=[5, 8, 6, 9], up=[0, 8, 6, 9], down=[0, 10, 6, 11]),
           piece([13, 7, 7.5], [14, 14, 8.5], ns=[6, 8, 7, 15], we=[7, 8, 8, 15]),
           piece([11.5, 0, 6], [15.5, 1, 10], tex='#hearth', ns=[10, 3, 14, 4], we=[10, 3, 14, 4], up=[10, 0, 14, 3]),
           piece([12, 1, 6.5], [15, 5, 9.5], tex='#glass', ns=[5, 0, 8, 4], we=[5, 0, 8, 4], up=[5, 4, 8, 7]),
           piece([12.5, 1.2, 7], [14.5, 3.2 if on else 2.2, 9], tex='#brew', ns=[4, 0 if on else 1, 6, 2], we=[4, 0 if on else 1, 6, 2], up=[4, 4, 6, 6]),
           piece([13, 5, 7.5], [14, 6, 8.5], tex='#glass', ns=[8, 0, 9, 1], we=[8, 0, 9, 1]),
           piece([12.5, 6, 7], [14.5, 7, 9], tex='#glass', ns=[9, 0, 11, 1], we=[9, 0, 11, 1], up=[9, 1, 11, 3])]
    model(name, {'p': f'{M}:block/still_copper', 'top': f'{M}:block/still_copper_top', 'hearth': f'{M}:block/' + ('still_hearth_on' if on else 'still_hearth'), 'glass': f'{M}:block/still_glass',
                 'brew': f'{M}:block/still_brew', 'particle': f'{M}:block/still_copper'}, els, extra={'render_type': 'minecraft:translucent'})
dream_still('dream_still', False); dream_still('dream_still_on', True)
w(f'{A}/textures/block/still_brew.png.mcmeta', {'animation': {'frametime': 5}})
w(f'{A}/textures/block/still_hearth_on.png.mcmeta', {'animation': {'frametime': 6}})
facing_states('dream_still', {'working=false': 'dream_still', 'working=true': 'dream_still_on'})

# moon basin: a stone foot, a stem, a wide bowl, and the water in it
def moon_basin(level):
    s = '#stone'
    els = [box([5, 0, 5], [11, 3, 11], auto(s)), box([6, 3, 6], [10, 6, 10], auto(s, ('north', 'south', 'east', 'west'))),
           box([1, 6, 1], [15, 7, 15], auto(s)),
           box([1, 7, 1], [15, 11, 2], auto(s)), box([1, 7, 14], [15, 11, 15], auto(s)), box([1, 7, 2], [2, 11, 14], auto(s)), box([14, 7, 2], [15, 11, 14], auto(s))]
    if level:
        els.append(box([2, 7, 2], [14, 7 + level, 14], {'up': face('#water')}))
    model(f'moon_basin_{level}', {'stone': V + 'polished_andesite', 'water': f'{M}:block/moon_water', 'particle': V + 'polished_andesite'}, els)
for lv in range(4):
    moon_basin(lv)
w(f'{A}/blockstates/moon_basin.json', {'variants': {f'water={i}': {'model': f'{M}:block/moon_basin_{min(i, 3)}'} for i in range(7)}})

# interpreter's table: a broad foot, a post, a carved top; with the Sonnik on it, the book lies open
def interpreter(name, book):
    els = [box([0, 0, 0], [16, 2, 16], auto('#side')), box([4, 2, 4], [12, 12, 12], auto('#side', ('north', 'south', 'east', 'west'))),
           box([0, 12, 0], [16, 15, 16], {'north': face('#side'), 'south': face('#side'), 'east': face('#side'), 'west': face('#side'), 'up': face('#top'), 'down': face('#side')})]
    if book:
        els.append(box([2, 15, 4], [14, 16, 12], {'north': face('#pages', [0, 0, 12, 1]), 'south': face('#pages', [0, 0, 12, 1]), 'east': face('#pages', [0, 0, 8, 1]), 'west': face('#pages', [0, 0, 8, 1]),
                                                  'up': face('#book', [2, 4, 14, 12])}))
    model(name, {'side': V + 'dark_oak_planks', 'top': f'{M}:block/interpreter_top', 'book': f'{M}:block/interpreter_book', 'pages': V + 'birch_planks', 'particle': V + 'dark_oak_planks'}, els)
interpreter('interpreter_table', False); interpreter('interpreter_table_book', True)
facing_states('interpreter_table', {'book=false': 'interpreter_table', 'book=true': 'interpreter_table_book'})

# dream mobile: two crossed sticks and a hoop on a cord; on threads of different length a star, a moon, a cloud and a bell, each with a body
def mobile(name, tex):
    up = [0, 0, 11, 1]
    els = [piece([7.5, 12, 7.5], [8.5, 16, 8.5], ns=[15, 0, 16, 4], we=[15, 0, 16, 4]),
           piece([2.5, 11.5, 7.5], [13.5, 12.5, 8.5], ns=[0, 1, 11, 2], west=[11, 0, 12, 1], east=[11, 0, 12, 1], up=up, down=[0, 1, 11, 2]),
           piece([7.5, 11.52, 2.5], [8.5, 12.48, 13.5], north=[11, 0, 12, 1], south=[11, 0, 12, 1], we=[0, 1, 11, 2], up=up, down=[0, 1, 11, 2])]
    for d in ('up', 'down'):
        els[2]['faces'][d]['rotation'] = 90
    els += hoop(8, 12.0, 8, 4.5, 'y', 0.8, [0, 2, 4, 3], [0, 3, 4, 4], [0, 3, 4, 4])
    def thread(x, y, z):
        els.append(piece([x - 0.125, y, z - 0.125], [x + 0.125, 11.5, z + 0.125], ns=[14, 0, 14.25, 11.5 - y], we=[14, 0, 14.25, 11.5 - y]))
    def lump(a, b, u, v):                                                     # a piece of a charm: its picture's corner; the light comes from above
        x, y, z = (b[k] - a[k] for k in range(3))
        els.append(piece(a, b, ns=[u, v, u + x, v + y], we=[u, v, u + z, v + y], up=[u, v, u + x, v + z], down=[u, v + y - 1, u + x, v + y - 1 + z]))
    thread(3, 9, 8); thread(13, 7, 8); thread(8, 8, 3); thread(8, 6, 13)
    lump([2.5, 6, 7.5], [3.5, 9, 8.5], 0, 5); lump([1.5, 7, 7.52], [4.5, 8, 8.48], 0, 9)                                        # a star
    lump([12.5, 3, 7.5], [13.5, 7, 8.5], 5, 5); lump([11.5, 6, 7.52], [12.5, 7, 8.48], 6, 5); lump([11.5, 3, 7.52], [12.5, 4, 8.48], 6, 8)          # a moon
    lump([6, 6, 2], [10, 7.5, 4], 8, 5); lump([7, 7.5, 2.25], [9, 8.5, 3.75], 8, 8)                                             # a cloud
    lump([7, 4, 12], [9, 6, 14], 12, 5); lump([7.5, 3.4, 12.5], [8.5, 4, 13.5], 12, 8)                                          # a bell
    model(name, {'p': f'{M}:block/{tex}', 'particle': f'{M}:block/{tex}'}, els, extra={'ambientocclusion': False})
mobile('dream_mobile', 'mobile'); mobile('dream_mobile_filled', 'mobile_lit')
w(f'{A}/blockstates/dream_mobile.json', {'variants': {'filled=false': {'model': f'{M}:block/dream_mobile'}, 'filled=true': {'model': f'{M}:block/dream_mobile_filled'}}})

# sleepy incense: a clay dish with a rim, ash in it, and a cone of three steps pressed of sleep grass
def incense(name, tex):
    els = [piece([5, 0, 5], [11, 1, 11], ns=[0, 0, 6, 1], we=[0, 0, 6, 1], up=[0, 8, 6, 14], down=[8, 8, 14, 14]),
           piece([5, 1, 5], [11, 2, 6], north=[0, 1, 6, 2], south=[0, 2, 6, 3], west=[0, 1, 1, 2], east=[5, 1, 6, 2], up=[0, 3, 6, 4]),
           piece([5, 1, 10], [11, 2, 11], north=[0, 2, 6, 3], south=[0, 1, 6, 2], west=[5, 1, 6, 2], east=[0, 1, 1, 2], up=[0, 4, 6, 5]),
           piece([5, 1, 6], [6, 2, 10], west=[1, 1, 5, 2], east=[1, 2, 5, 3], up=[7, 0, 8, 4]), piece([10, 1, 6], [11, 2, 10], west=[1, 2, 5, 3], east=[1, 1, 5, 2], up=[8, 0, 9, 4]),
           piece([6.5, 1, 6.5], [9.5, 3, 9.5], tex='#cone', ns=[0, 3, 3, 5], we=[4, 3, 7, 5], up=[8, 0, 11, 3]),
           piece([7, 3, 7], [9, 5, 9], tex='#cone', ns=[0, 1, 2, 3], we=[4, 1, 6, 3], up=[12, 0, 14, 2]),
           piece([7.5, 5, 7.5], [8.5, 6, 8.5], tex='#cone', ns=[0, 0, 1, 1], we=[4, 0, 5, 1], up=[14, 0, 15, 1])]
    model(name, {'p': f'{M}:block/incense_dish', 'cone': f'{M}:block/{tex}', 'particle': f'{M}:block/incense_dish'}, els)
incense('sleep_incense', 'incense'); incense('sleep_incense_lit', 'incense_lit')
w(f'{A}/blockstates/sleep_incense.json', {'variants': {'lit=false': {'model': f'{M}:block/sleep_incense'}, 'lit=true': {'model': f'{M}:block/sleep_incense_lit'}}})

model('sleep_trap', {'top': f'{M}:block/sleep_trap', 'particle': f'{M}:block/sleep_trap'},
      [box([1, 0, 1], [15, 1, 15], {'up': face('#top'), 'down': face('#top'), 'north': face('#top', [1, 0, 15, 1]), 'south': face('#top', [1, 0, 15, 1]), 'east': face('#top', [1, 0, 15, 1]), 'west': face('#top', [1, 0, 15, 1])})])
w(f'{A}/blockstates/sleep_trap.json', {'variants': {'': {'model': f'{M}:block/sleep_trap'}}})

# music box: a little chest; open, its lid stands up, and one sees the pinned drum, the comb, and a dancer on her plate
def music_box(name, playing):
    els = [box([3, 0, 4], [13, 5, 12], {'north': face('#side'), 'south': face('#side'), 'east': face('#side'), 'west': face('#side'), 'up': face('#inside'), 'down': face('#side')})]
    if playing:
        els += [box([3, 5, 11], [13, 11, 12], {'north': face('#lid'), 'south': face('#lid'), 'east': face('#side'), 'west': face('#side'), 'up': face('#side')}),
                piece([5, 4.5, 5.5], [11, 6.5, 7.5], ns=[0, 0, 6, 2], we=[7, 0, 9, 2], up=[0, 2, 6, 4]),
                piece([5, 5, 7.5], [11, 5.5, 8.5], north=[0, 5, 6, 5.5], south=[0, 5, 6, 5.5], we=[0, 5, 1, 5.5], up=[0, 4, 6, 5]),
                piece([6.5, 5, 8.6], [9.5, 5.6, 10.9], ns=[10, 0, 13, 0.6], we=[10, 0, 12.3, 0.6], up=[10, 1, 13, 3.3]),
                piece([7.75, 5.6, 9.5], [8.25, 7, 10], ns=[14, 0, 14.5, 1.4], we=[14, 0, 14.5, 1.4]),
                piece([6.5, 7, 8.25], [9.5, 8, 11], ns=[0, 7, 3, 8], we=[0, 7, 2.75, 8], up=[0, 8, 3, 10.75], down=[4, 8, 7, 10.75]),
                piece([7.5, 8, 9.25], [8.5, 9.5, 10.25], ns=[8, 7, 9, 8.5], we=[9, 7, 10, 8.5]),
                piece([7.5, 9.5, 9.25], [8.5, 10.5, 10.25], north=[8, 9, 9, 10], south=[9, 9, 10, 10], west=[10, 9, 11, 10], east=[10, 9, 11, 10], up=[9, 9, 10, 10]),
                piece([6.5, 9, 9.5], [7.5, 9.5, 10], ns=[8, 11, 9, 11.5], we=[8, 11, 8.5, 11.5], up=[8, 11, 9, 11.5], down=[8, 11, 9, 11.5]),
                piece([8.5, 9, 9.5], [9.5, 9.5, 10], ns=[8, 11, 9, 11.5], we=[8, 11, 8.5, 11.5], up=[8, 11, 9, 11.5], down=[8, 11, 9, 11.5])]
    else:
        els.append(box([3, 5, 4], [13, 7, 12], {'north': face('#side'), 'south': face('#side'), 'east': face('#side'), 'west': face('#side'), 'up': face('#lid')}))
    model(name, {'side': f'{M}:block/music_box_side', 'lid': f'{M}:block/music_box_lid', 'inside': f'{M}:block/music_box_inside', 'p': f'{M}:block/music_box_parts',
                 'particle': f'{M}:block/music_box_side'}, els)
music_box('music_box', False); music_box('music_box_playing', True)
w(f'{A}/blockstates/music_box.json', {'variants': {'playing=false': {'model': f'{M}:block/music_box'}, 'playing=true': {'model': f'{M}:block/music_box_playing'}}})

w(f'{A}/models/block/night_light.json', {'parent': 'minecraft:block/template_lantern', 'render_type': 'minecraft:cutout', 'textures': {'lantern': f'{M}:block/night_light'}})
w(f'{A}/blockstates/night_light.json', {'variants': {'': {'model': f'{M}:block/night_light'}}})

# wind chimes: a small disc under the ceiling, tubes of different length on threads, a clapper and under it a paper moon that takes the wind
els = [piece([7.5, 15, 7.5], [8.5, 16, 8.5], ns=[14, 0, 15, 1], we=[14, 0, 15, 1]), piece([6.5, 14, 6.5], [9.5, 15, 9.5], ns=[0, 0, 3, 1], we=[0, 0, 3, 1], up=[0, 1, 3, 4]),
       piece([4.5, 13, 4.5], [11.5, 14, 11.5], ns=[4, 0, 11, 1], we=[4, 0, 11, 1], up=[4, 1, 11, 8], down=[4, 1, 11, 8])]
for x, z, long_ in ((5, 5, 7), (10, 5, 5), (5, 10, 6), (10, 10, 8), (7.5, 4.5, 4), (7.5, 10.5, 4.5)):
    els += [piece([x + 0.375, 12, z + 0.375], [x + 0.625, 13, z + 0.625], ns=[14, 0, 14.25, 1], we=[14, 0, 14.25, 1]),
            piece([x, 12 - long_, z], [x + 1, 12, z + 1], ns=[12, 8 - long_ + 0, 13, 8], we=[13, 8 - long_ + 0, 14, 8], up=[12, 0, 13, 1], down=[13, 7, 14, 8])]
els += [piece([7.875, 3, 7.875], [8.125, 13, 8.125], ns=[14, 0, 14.25, 10], we=[14, 0, 14.25, 10]), piece([7, 6, 7], [9, 7, 9], ns=[0, 5, 2, 6], we=[0, 5, 2, 6], up=[0, 6, 2, 8], down=[0, 6, 2, 8]),
        piece([6.5, 1, 7.95], [9.5, 5, 8.05], north=[3, 9, 0, 13], south=[0, 9, 3, 13])]
model('wind_chimes', {'p': f'{M}:block/wind_chimes', 'particle': f'{M}:block/wind_chimes'}, els, extra={'render_type': 'minecraft:cutout'})
w(f'{A}/blockstates/wind_chimes.json', {'variants': {'': {'model': f'{M}:block/wind_chimes'}}})

# bed leash: an iron stake in a plate, three turns of leather round it, a loop hanging down, and the ring it is tied to
model('bed_leash', {'p': f'{M}:block/bed_leash', 'particle': f'{M}:block/bed_leash'},
      [piece([5, 0, 5], [11, 1, 11], ns=[0, 0, 6, 1], we=[0, 0, 6, 1], up=[0, 1, 6, 7], down=[0, 1, 6, 7]),
       piece([7, 1, 7], [9, 10, 9], ns=[7, 0, 9, 9], we=[9, 0, 11, 9]),
       piece([6.5, 10, 6.5], [9.5, 12, 9.5], ns=[12, 0, 15, 2], we=[12, 0, 15, 2], up=[12, 2, 15, 5], down=[12, 5, 15, 8]),
       piece([6, 4, 6], [10, 7, 10], ns=[0, 8, 4, 11], we=[4, 8, 8, 11], up=[0, 12, 4, 16], down=[4, 12, 8, 16]),
       piece([10, 3, 7.5], [11, 6, 8.5], ns=[9, 10, 10, 13], we=[10, 10, 11, 13], up=[9, 10, 10, 11], down=[9, 12, 10, 13]),
       piece([9, 1, 8.5], [10, 4, 9.5], ns=[9, 10, 10, 13], we=[10, 10, 11, 13], up=[9, 10, 10, 11]),
       piece([5, 5, 7], [6, 7, 9], ns=[12, 10, 13, 12], we=[12, 10, 14, 12], up=[12, 10, 13, 12], down=[12, 11, 13, 13]),
       piece([7, 8, 6], [9, 9, 7], ns=[12, 0, 14, 1], we=[12, 1, 13, 2], up=[12, 2, 14, 3], down=[12, 5, 14, 6])])
w(f'{A}/blockstates/bed_leash.json', {'variants': {'': {'model': f'{M}:block/bed_leash'}}})

w(f'{A}/models/block/sleep_grass.json', {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:cutout', 'textures': {'cross': f'{M}:block/sleep_grass'}})
w(f'{A}/blockstates/sleep_grass.json', {'variants': {'': {'model': f'{M}:block/sleep_grass'}}})

for kind, tex in ((0, 'trace_footprints'), (1, 'trace_shadow')):
    model(f'nightmare_trace_{kind}', {'mark': f'{M}:block/{tex}', 'particle': f'{M}:block/{tex}'}, [box([0, 0.1, 0], [16, 0.1, 16], {'up': face('#mark'), 'down': face('#mark')})],
          extra={'ambientocclusion': False, 'render_type': 'minecraft:translucent'})
w(f'{A}/blockstates/nightmare_trace.json', {'variants': {f'facing={d},kind={k}': {'model': f'{M}:block/nightmare_trace_{k}', 'y': ROT[d]} for d in ROT for k in (0, 1)}})

def flame(name, tex):
    els = [box([6, 0, 6], [10, 2, 10], auto('#bowl')),
           {'from': [4, 2, 8], 'to': [12, 12, 8], 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}, 'shade': False, 'faces': {'north': face('#fire', [4, 4, 12, 14]), 'south': face('#fire', [4, 4, 12, 14])}},
           {'from': [8, 2, 4], 'to': [8, 12, 12], 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}, 'shade': False, 'faces': {'east': face('#fire', [4, 4, 12, 14]), 'west': face('#fire', [4, 4, 12, 14])}}]
    model(name, {'bowl': V + 'polished_blackstone', 'fire': f'{M}:block/{tex}', 'particle': V + 'polished_blackstone'}, els, extra={'ambientocclusion': False})
flame('dream_flame', 'dream_flame'); flame('dream_flame_out', 'dream_flame_out')
w(f'{A}/blockstates/dream_flame.json', {'variants': {'lit=true': {'model': f'{M}:block/dream_flame'}, 'lit=false': {'model': f'{M}:block/dream_flame_out'}}})

# ---------------------------------------------------------------- sounds
SOUNDS.update({
    'block.spinning_wheel.spin': (['wheel_spin'], False), 'block.dream_still.bubble': (['still_bubble1', 'still_bubble2'], False), 'block.station.done': (['station_done'], False),
    'block.moon_basin.fill': (['basin_fill'], False), 'block.music_box.play': (['music_box'], True), 'block.wind_chimes.ring': (['wind_chimes1', 'wind_chimes2'], False),
    'item.lullaby_flute.play': (['flute'], False), 'item.nightmare_seed.plant': (['seed_plant'], False),
    'entity.nightmare.ambient': (['nightmare_ambient1', 'nightmare_ambient2'], False), 'entity.nightmare.hurt': (['nightmare_hurt'], False), 'entity.nightmare.death': (['nightmare_death'], False),
    'entity.nightmare.strike': (['nightmare_strike'], False), 'entity.nightmare.lunge': (['nightmare_lunge'], False), 'entity.nightmare.fade': (['nightmare_fade'], False),
    'dream.nightmare_solved': (['nightmare_solved'], False), 'dream.clock_strike': (['clock_strike'], False), 'ambient.nightmare': (['nightmare_loop'], True),
})

# ================================================================ the rest of the third stage: places, the abode, dreams of places and of the great
MC = 'minecraft:'
STRUCTS = {
    'moon_glade': (28, 10, 518230071, ['forest', 'birch_forest', 'old_growth_birch_forest', 'flower_forest', 'dark_forest', 'cherry_grove', 'meadow']),
    'sleepy_well': (34, 12, 904411289, ['plains', 'sunflower_plains', 'savanna', 'taiga', 'forest', 'meadow', 'birch_forest']),
    'dreamers_circle': (40, 14, 230955417, ['plains', 'meadow', 'snowy_plains', 'windswept_hills', 'taiga', 'savanna_plateau', 'sunflower_plains']),
    'thin_place': (72, 30, 771030442, ['plains', 'forest', 'taiga', 'savanna', 'desert', 'swamp', 'snowy_plains', 'badlands', 'jungle', 'meadow', 'dark_forest', 'birch_forest']),
    'abode': (36, 14, 660127733, ['taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'snowy_taiga', 'windswept_hills', 'windswept_forest', 'dark_forest', 'meadow', 'forest']),
}
for kind, (spacing, separation, salt, biomes) in STRUCTS.items():
    w(f'{D}/{M}/worldgen/structure/{kind}.json', {'type': f'{M}:built', 'kind': kind, 'biomes': f'#{M}:has_structure/{kind}', 'spawn_overrides': {}, 'step': 'surface_structures',
                                                 'terrain_adaptation': 'beard_thin'})
    w(f'{D}/{M}/worldgen/structure_set/{kind}.json', {'structures': [{'structure': f'{M}:{kind}', 'weight': 1}],
                                                     'placement': {'type': 'minecraft:random_spread', 'spacing': spacing, 'separation': separation, 'salt': salt}})
    tag('worldgen/biome', M, f'has_structure/{kind}', [MC + b for b in biomes])
tag('worldgen/structure', M, 'on_dream_maps', [f'{M}:sleep_shrine', f'{M}:abode', f'{M}:moon_glade', f'{M}:sleepy_well', f'{M}:dreamers_circle'])
tag('worldgen/structure', M, 'omen/village', ['#minecraft:village'])
tag('worldgen/structure', M, 'omen/temple', [MC + 'desert_pyramid', MC + 'jungle_pyramid'])
tag('worldgen/structure', M, 'omen/mine', ['#minecraft:mineshaft'])
tag('worldgen/structure', M, 'omen/ship', ['#minecraft:shipwreck'])
tag('worldgen/structure', M, 'omen/abode', [f'{M}:abode'])
tag('worldgen/structure', M, 'omen/place', [f'{M}:moon_glade', f'{M}:sleepy_well', f'{M}:dreamers_circle'])

w(f'{D}/{M}/loot_tables/chests/abode.json', {'type': 'minecraft:chest', 'pools': [
    pool([item(f'{M}:night_candle')]), pool([item(f'{M}:tangled_thread', [count(2, 4)])]),
    pool([item(f'{M}:potion_page')], conditions=[chance(0.6)]),
    pool([item('minecraft:paper', [count(1, 4)], 3), item('minecraft:candle', [count(1, 2)], 3), item('minecraft:bone', [count(1, 3)], 2), item('minecraft:book', None, 2),
          item('minecraft:string', [count(1, 3)], 2), item(f'{M}:sleepy_sand', [count(1, 2)], 1)], rolls={'type': 'minecraft:uniform', 'min': 3, 'max': 5})]})
entity_loot('sleepwalker', [pool([item(f'{M}:tangled_thread')], conditions=[chance(0.5)]), pool([item(f'{M}:potion_page')], conditions=[chance(0.1)])])
block_self('night_candle')

dream('cloister', entities=[f'{M}:sleepwalker'], radius=10, ground=mc('stone_bricks'), soil=mc('cobblestone'), pillar=mc('stone_brick_wall'), pillars=8, pillar_height=4,
      scatter=[{'block': mc('soul_lantern'), 'chance': 0.02}, {'block': mc('candle'), 'chance': 0.03}, {'block': mc('cobweb'), 'chance': 0.02}], motes=12, shades=1, shade=f'{M}:sleepless', dark=True)
dream('place_village', group='place', radius=11, ground=mc('grass_block'), soil=mc('dirt'), scatter=[{'block': mc('hay_block'), 'chance': 0.02}, {'block': mc('lantern'), 'chance': 0.02},
      {'block': mc('poppy'), 'chance': 0.05}, {'block': mc('cornflower'), 'chance': 0.04}], log=mc('oak_log'), leaves=mc('oak_leaves'), trees=2, motes=8)
dream('place_mine', group='place', radius=10, ground=mc('stone'), soil=mc('deepslate'), pillar=mc('oak_fence'), pillars=10, pillar_height=3,
      scatter=[{'block': mc('rail'), 'chance': 0.06}, {'block': mc('torch'), 'chance': 0.03}, {'block': mc('cobweb'), 'chance': 0.02}, {'block': mc('raw_iron_block'), 'chance': 0.01}], motes=8)
dream('place_ship', group='place', radius=10, ground=mc('spruce_planks'), soil=mc('oak_planks'), pool=mc('water'), pillar=mc('spruce_log'), pillars=3, pillar_height=5,
      scatter=[{'block': mc('barrel'), 'chance': 0.03}, {'block': mc('chest'), 'chance': 0.0}, {'block': mc('white_wool'), 'chance': 0.02}], motes=8)
dream('place_temple', group='place', radius=10, ground=mc('sandstone'), soil=mc('sand'), pillar=mc('chiseled_sandstone'), pillars=8, pillar_height=4,
      scatter=[{'block': mc('orange_terracotta'), 'chance': 0.04}, {'block': mc('dead_bush'), 'chance': 0.03}, {'block': mc('torch'), 'chance': 0.02}], motes=8)
dream('place_stronghold', group='place', radius=10, ground=mc('stone_bricks'), soil=mc('cobblestone'), pillar=mc('bookshelf'), pillars=10, pillar_height=3,
      scatter=[{'block': mc('lantern'), 'chance': 0.02}, {'block': mc('mossy_stone_bricks'), 'chance': 0.0}, {'block': mc('lectern'), 'chance': 0.01}], motes=8)
dream('place_city', group='place', radius=12, ground=mc('deepslate_tiles'), soil=mc('deepslate'), pillar=mc('polished_deepslate'), pillars=10, pillar_height=5,
      scatter=[{'block': mc('gray_wool'), 'chance': 0.05}, {'block': mc('candle'), 'chance': 0.03}], motes=10, dark=True)
dream('place_nether', group='place', radius=10, ground=mc('netherrack'), soil=mc('netherrack'), pillar=mc('basalt'), pillars=8, pillar_height=5,
      scatter=[{'block': mc('soul_sand'), 'chance': 0.06}, {'block': mc('crimson_roots'), 'chance': 0.05}, {'block': mc('magma_block'), 'chance': 0.02}], motes=14, dark=True)
dream('place_end', group='place', radius=12, ground=mc('end_stone_bricks'), soil=mc('end_stone'), pillar=mc('purpur_pillar'), pillars=8, pillar_height=6,
      scatter=[{'block': mc('end_rod'), 'chance': 0.02}, {'block': mc('purpur_block'), 'chance': 0.04}], motes=14)
dream('great_guardian', group='great', radius=12, ground=mc('prismarine_bricks'), soil=mc('dark_prismarine'), pool=mc('water'), pillar=mc('prismarine'), pillars=10, pillar_height=5,
      scatter=[{'block': mc('sea_lantern'), 'chance': 0.03}, {'block': mc('wet_sponge'), 'chance': 0.01}, {'block': mc('water'), 'chance': 0.06}], motes=16)
dream('great_warden', group='great', radius=12, ground=mc('sculk'), soil=mc('deepslate'), pillar=mc('deepslate_tiles'), pillars=9, pillar_height=5,
      scatter=[{'block': mc('sculk_catalyst'), 'chance': 0.01}, {'block': mc('gray_wool'), 'chance': 0.04}], motes=16, dark=True)
dream('great_egg', group='great', radius=12, ground=mc('end_stone'), soil=mc('end_stone'), pillar=mc('obsidian'), pillars=8, pillar_height=7,
      scatter=[{'block': mc('end_rod'), 'chance': 0.02}, {'block': mc('chorus_flower'), 'chance': 0.02}], motes=18)

def place(name, template, reward, structures='', dimension='', rule=''):
    o = {'template': template, 'reward': reward}
    if structures: o['structures'] = structures
    if dimension: o['dimension'] = dimension
    if rule: o['rule'] = rule
    w(f'{D}/{M}/dreamrift_places/{name}.json', o)
place('village', 'place_village', 'village', '#minecraft:village')
place('mineshaft', 'place_mine', 'mine', '#minecraft:mineshaft')
place('shipwreck', 'place_ship', 'ship', '#minecraft:shipwreck', rule='mire')
place('temple', 'place_temple', 'temple', 'minecraft:desert_pyramid,minecraft:jungle_pyramid')
place('stronghold', 'place_stronghold', 'stronghold', 'minecraft:stronghold')
place('ancient_city', 'place_city', 'ancient_city', 'minecraft:ancient_city', rule='silence')
place('end_city', 'place_end', 'end_city', 'minecraft:end_city')
place('nether', 'place_nether', 'nether', dimension='minecraft:the_nether', rule='darkness')

for n in ['night_candle', 'story_page', 'villager_keepsake']:
    imodel(n)
w(f'{A}/models/item/sleepwalker_spawn_egg.json', {'parent': 'minecraft:item/template_spawn_egg'})
def candle(name, tex):
    model(name, {'wax': f'{M}:block/{tex}', 'particle': f'{M}:block/{tex}'},
          [box([7, 0, 7], [9, 7, 9], {'north': face('#wax', [0, 0, 2, 7]), 'south': face('#wax', [2, 0, 4, 7]), 'east': face('#wax', [4, 0, 6, 7]), 'west': face('#wax', [6, 0, 8, 7]),
                                      'up': face('#wax', [8, 0, 10, 2]), 'down': face('#wax', [8, 2, 10, 4])}),
           box([7.75, 7, 7.75], [8.25, 8.5, 8.25], {d: face('#wax', [10, 0, 11, 2]) for d in ('north', 'south', 'east', 'west', 'up')})])
candle('night_candle', 'night_candle'); candle('night_candle_lit', 'night_candle_lit')
w(f'{A}/blockstates/night_candle.json', {'variants': {'lit=false': {'model': f'{M}:block/night_candle'}, 'lit=true': {'model': f'{M}:block/night_candle_lit'}}})
w(f'{A}/models/block/dream_gap.json', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': f'{M}:block/dream_gap'}})
w(f'{A}/blockstates/dream_gap.json', {'variants': {'': {'model': f'{M}:block/dream_gap'}}})
