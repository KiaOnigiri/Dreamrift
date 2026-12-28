# Deep sleep, the second stage: the Forest of Anchors and the Silence. Run at the end of deep_data.py, whose names it has. The words are in deep2_lang.py.

# ---------------------------------------------------------------- tags: what is dug, what is mined, what goes with one
def more(kind, ns, name, values):
    """Adds to a tag of the first stage."""
    path = f'{D}/{ns}/tags/{kind}/{name}.json'
    have = json.load(open(path, encoding='utf-8'))['values'] if os.path.exists(path) else []
    tag(kind, ns, name, have + [v for v in values if v not in have])

more('blocks', M, 'deep_digs', _ids('silver_silt black_silt'))
more('blocks', M, 'deep_grass_bed', _ids('silver_silt'))
more('items', M, 'deep_found', _ids('shackle tether silver_silt black_silt anchor_iron anchor dream lure silence_bottle sounder goldfish_bowl'))
more('items', M, 'passes_to_waking', _ids('shackle tether silver_silt black_silt anchor_iron anchor dream ledger phone lure silence_bottle goldfish_bowl'))
more('items', M, 'crosses_layers', _ids('harpoon sounder'))
more('blocks', 'minecraft', 'mineable/pickaxe', _ids('anchor_iron tether anchor dream'))
more('blocks', 'minecraft', 'mineable/axe', _ids('ledger phone'))
more('blocks', 'minecraft', 'mineable/pickaxe', _ids('pearl_table'))
more('items', M, 'passes_to_waking', _ids('pearl_table'))
more('blocks', 'minecraft', 'mineable/shovel', _ids('silver_silt black_silt'))

# ---------------------------------------------------------------- what is left, what lies in chests
for _b in 'silver_silt black_silt anchor_iron tether anchor ledger phone dream pearl_table'.split():
    _drops(_b, pool([item(P_ + _b)], conditions=_LIVES))
# in the hold of the ship that would like to rise
_chest('deep_anchor_ship', pool([item(P_ + 'brass', [count(3, 6)])]), pool([item(P_ + 'pearl', [count(2, 3)])]), pool([item(P_ + 'shackle')], conditions=[chance(0.6)]),
       pool([item(_mc('spyglass'), None, 1), item(_mc('compass'), None, 1), item(_mc('map'), [count(1, 2)], 3), item(_mc('lead'), [count(1, 3)], 3), item(_mc('white_wool'), [count(2, 6)], 3), item(_mc('diamond'), [count(1, 2)], 1),
             item(_mc('emerald'), [count(2, 5)], 2), item(_mc('nautilus_shell'), None, 2), item(P_ + 'tether', [count(4, 10)], 4), item(P_ + 'letter', [count(1, 2)], 3)], rolls=_some(3, 5)))
# the strong-box of the office
_chest('deep_office', pool([item(P_ + 'tag', [count(2, 4)])]), pool([item(P_ + 'brass', [count(1, 3)])]), pool([item(P_ + 'shackle')], conditions=[chance(0.35)]),
       pool([item(_mc('paper'), [count(3, 8)], 4), item(_mc('ink_sac'), [count(1, 3)], 3), item(_mc('feather'), [count(1, 3)], 3), item(_mc('clock'), None, 1), item(_mc('name_tag'), None, 1), item(P_ + 'letter', [count(1, 2)], 3),
             item(P_ + 'tether', [count(3, 8)], 4), item(P_ + 'pearl', None, 2)], rolls=_some(2, 4)))

entity_loot('deep_angler', [pool([item(P_ + 'lure')]), pool([item(P_ + 'pearl', [count(2, 4), LOOTING])]), pool([item(_mc('bone'), [count(1, 3), LOOTING])])])
entity_loot('deep_anchorman', [pool([item(P_ + 'shackle', [count(2, 3), LOOTING])]), pool([item(P_ + 'tether', [count(3, 7)])]), pool([item(P_ + 'anchor')], conditions=[chance(0.5)]), pool([item(P_ + 'pearl', [count(1, 2)])], conditions=[chance(0.6)])])

# ---------------------------------------------------------------- what can be made
_made('anchor_iron', ['II', 'IT'], {'I': _mc('iron_ingot'), 'T': '@tether'}, 4)
_made('tether', ['N', 'C', 'N'], {'N': _mc('iron_nugget'), 'C': _mc('chain')}, 3)
_made('anchor', [' S ', 'WIW', 'III'], {'S': '@shackle', 'I': '@anchor_iron', 'W': _mc('stick')})
_made('ledger', ['B', 'P', 'S'], {'B': _mc('book'), 'P': '#minecraft:planks', 'S': '#minecraft:wooden_slabs'})

_made('pearl_table', ['CPC', 'TTT', ' B '], {'C': '@clam', 'P': '@pearl', 'T': '@pearl_tile', 'B': '@brass'})

# ---------------------------------------------------------------- how it all looks
for _b in ('silver_silt', 'black_silt'):
    _model(_b, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T + _b}})
    _states(_b, {'': [{'model': _T + _b}, {'model': _T + _b, 'y': 180}]}); _as_block(_b)
for _i in ('', '_1', '_2'):
    _model('anchor_iron' + _i, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T + 'anchor_iron' + _i}})
_states('anchor_iron', {'': [dict({'model': _T + 'anchor_iron' + i, 'weight': w}, **({'y': y} if y else {})) for i, w in (('', 4), ('_1', 2), ('_2', 1)) for y in (0, 90, 180, 270)]}); _as_block('anchor_iron')
# the thin chain: the middle one of three carries the picture of them all
def _links(y0, y1, v0, v1, open_=False):
    e = []
    def plane(a, b, u0, u1, faces, v0=v0, v1=v1, y0=y0, y1=y1):
        e.append({'from': [a[0], y0, a[1]], 'to': [b[0], y1, b[1]], 'shade': False, 'rotation': {'axis': 'y', 'angle': 45, 'origin': [8, 8, 8]}, 'faces': {f: {'texture': '#c', 'uv': [u0 / 3, v0 / 3, u1 / 3, v1 / 3]} for f in faces}})
    plane((6.5, 8), (9.5, 8), 0, 3, ('north', 'south')); plane((8, 6.5), (8, 9.5), 3, 6, ('west', 'east'))
    if open_:
        plane((3.5, 8.03), (12.5, 8.03), 8, 17, ('north', 'south'), 0, 12, 4, 16)          # (a hair behind the chain, and not in one plane with it)
    return {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'c': _T + 'tether', 'particle': _T + 'anchor_iron'}, 'elements': e}
_model('tether_three', _links(-16, 32, 0, 48)); _model('tether', _links(0, 16, 0, 16)); _model('tether_open', _links(0, 6, 0, 6, True)); _model('tether_none', {'textures': {'particle': _T + 'anchor_iron'}})
_states('tether', {f'link={i}': {'model': _T + n} for i, n in enumerate(('tether_none', 'tether_three', 'tether_none', 'tether', 'tether_open'))}); _flat_item('tether')
# a dream: what is in it, and round that the ball of glass, which is the same for all
def _others(name):
    q = deep_props.PROPS[name]()
    return [dict(e, faces={k: dict(f, texture='#g') for k, f in e['faces'].items()}) for e in q.elements()]
for _i, _n in enumerate(('house', 'tree', 'boat', 'bed', 'lighthouse', 'cat', 'train', 'mountain', 'hers')):
    _q = deep_props.PROPS['dream_' + _n]()
    _model('dream_' + _n + '_in', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'render_type': 'minecraft:translucent', 'textures': {'p': _T + 'dream_' + _n, 'g': _T + 'dream_glass', 'particle': _T + 'glass'},
                                  'elements': _q.elements() + _others('dream_glass')})
_states('dream', {f'kind={i}': [dict({'model': _T + 'dream_' + n + '_in'}, **({'y': y} if y else {})) for y in (0, 90, 180, 270)] for i, n in enumerate(('house', 'tree', 'boat', 'bed', 'lighthouse', 'cat', 'train', 'mountain', 'hers'))})
_as_block('dream', 'dream_house_in', gui=([20, 215, 0], [0, -2.6, 0], 0.56), ground=_at([0, 0, 0], [0, 2, 0], 0.25), fixed=_at([0, 0, 0], [0, -3, 0], 0.5), thirdperson_righthand=_at([45, 45, 0], [0, 1.5, 0], 0.32), thirdperson_lefthand=_at([45, 45, 0], [0, 1.5, 0], 0.32),
          firstperson_righthand=_at([0, 45, 0], [0, 0, 0], 0.34), firstperson_lefthand=_at([0, 225, 0], [0, 0, 0], 0.34))
_y = lambda m, d: dict({'model': _T + m}, **({'y': ROT[d]} if ROT[d] else {}))
_states('anchor', {f'facing={d},free={f},lies={l}': _y('anchor_lies' if l == 'true' else 'anchor', d) for d in ROT for f in ('false', 'true') for l in ('false', 'true')})
_as_block('anchor', gui=([20, 215, 0], [0, -1, 0], 0.72)); _states('ledger', {f'facing={d}': _y('ledger', d) for d in ROT}); _as_block('ledger', gui=([25, 35, 0], [0, -0.5, 0], 0.66))
_states('pearl_table', {f'facing={d}': _y('pearl_table', d) for d in ROT}); _as_block('pearl_table', gui=([20, 30, 0], [0, -2.4, 0], 0.62))
_states('phone', {f'facing={d},pose={k}': _y('phone' + s, d) for d in ROT for k, s in enumerate(('', '_1', '_2', '_lifted'))}); _as_block('phone', gui=([20, 30, 0], [0, -2, 0], 0.66))
for _i in 'shackle lure silence_bottle sounder goldfish_bowl'.split():
    _flat_item(_i)
_it('harpoon', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'{M}:item/deep_harpoon'}})
for _e in ('anchorman', 'angler'):
    _it(_e + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})

# ---------------------------------------------------------------- sounds
_events.NEW.update({
    'ambient.deep.anchors': ('air_deep_anchors', None, None),
    'music.deep.anchors': ('mus_deep_anchors', None, None),
    'ambient.deep.anchors.far': ('deep_anchors_far', 'Цепи гудят', 'Chains hum'),
    'block.deep_ledger.open': ('deep_ledger', 'Страницы шелестят', 'Pages rustle'),
    'block.deep_phone.voice': ('deep_phone_voice', 'Медленное дыхание в трубке', 'Slow breathing in the receiver'),
    'block.deep_phone.down': ('deep_phone_down', 'Трубка положена', 'Receiver put down'),
    'block.deep_dream.house': ('deep_dream_house', 'Дождь стучит по крыше', 'Rain patters on a roof'),
    'block.deep_dream.tree': ('deep_dream_tree', 'Качели скрипят', 'Swing creaks'),
    'block.deep_dream.boat': ('deep_dream_boat', 'Волны плещут о лодку', 'Water laps against a boat'),
    'block.deep_dream.bed': ('deep_dream_bed', 'Кто-то спит', 'Someone sleeps'),
    'block.deep_dream.lighthouse': ('deep_dream_lighthouse', 'Гудит туманный горн', 'Foghorn sounds'),
    'block.deep_dream.cat': ('deep_dream_cat', 'Кошка мурлычет', 'Cat purrs'),
    'block.deep_dream.train': ('deep_dream_train', 'Поезд проходит мимо', 'Train passes by'),
    'block.deep_dream.mountain': ('deep_dream_mountain', 'Ветер гонит снег', 'Wind drives snow'),
    'block.deep_dream.hers': ('deep_dream_hers', 'Вёсла скрипят, кто-то смеётся', 'Oars creak, someone laughs'),
    'deep.tether': ('deep_tether_take', 'Привязь звенит', 'Tether clinks'),
    'deep.tether_tie': ('deep_tether_tie', 'Сон привязан', 'Dream is tied up'),
    'entity.deep_anchorman.ambient': ('deep_anchorman_ambient', 'Якорник щёлкает клешнями', 'Anchorman clacks'),
    'entity.deep_anchorman.step': ('deep_anchorman_step', 'Якорник идёт', 'Anchorman walks'),
    'entity.deep_anchorman.aim': ('deep_anchorman_aim', 'Якорник раскручивает цепь', 'Anchorman swings a chain'),
    'entity.deep_anchorman.pinch': ('deep_anchorman_pinch', 'Якорник щиплет', 'Anchorman pinches'),
    'entity.deep_anchorman.heave': ('deep_anchorman_heave', 'Якорник поднимает якорь', 'Anchorman lifts its anchor'),
    'entity.deep_anchorman.shell': ('deep_anchorman_shell', 'Панцирь отражает удар', 'Shell turns a blow'),
    'entity.deep_anchorman.hurt': ('deep_anchorman_hurt', 'Якорник ранен', 'Anchorman hurts'),
    'entity.deep_anchorman.death': ('deep_anchorman_death', 'Якорник погибает', 'Anchorman dies'),
    'entity.deep_anchorman.anchor': ('deep_anchor_fall', 'Якорь падает', 'Anchor falls'),
    'entity.deep_hook.throw': ('deep_hook_throw', 'Крюк летит', 'Hook flies'),
    'entity.deep_hook.catch': ('deep_hook_catch', 'Крюк зацепился', 'Hook catches'),
    'entity.deep_hook.clang': ('deep_hook_clang', 'Крюк звякает', 'Hook clangs'),
    'entity.deep_hook.wind': ('deep_hook_wind', 'Цепь наматывается', 'Chain winds in'),
    'entity.deep_hook.link': ('deep_link_hit', 'Удар по звену', 'Link is struck'),
    'entity.deep_hook.snap': ('deep_link_snap', 'Звено лопается', 'Link snaps'),
    'entity.deep_harpoon.shot': ('deep_harpoon_shot', 'Гарпун выстреливает', 'Harpoon fires'),
    'entity.deep_harpoon.throw': ('deep_harpoon_throw', 'Гарпун летит', 'Harpoon flies'),
    'entity.deep_harpoon.hit': ('deep_harpoon_hit', 'Гарпун попадает', 'Harpoon hits'),
    'entity.deep_harpoon.wall': ('deep_harpoon_wall', 'Гарпун вонзается', 'Harpoon sticks'),
    'entity.deep_harpoon.back': ('deep_harpoon_back', 'Трос сматывается', 'Line reels in'),
    'entity.deep_ferrywoman.doze': ('deep_ferry_doze', 'Паромщица посапывает', 'Ferrywoman snores softly'),
    'deep.thing_wakes': ('deep_thing_wakes', 'Вещь просыпается', 'Item wakes'),
    'deep.thing_remembers': ('deep_thing_remembers', 'Вещь вспоминает', 'Item remembers'),
    'deep.thing_sleeps': ('deep_thing_sleeps', 'Вещь засыпает', 'Item falls asleep'),
    'deep.thing_ready': ('deep_thing_ready', 'Вещь вздрагивает', 'Item stirs'),
    'deep.thing_lost': ('deep_thing_lost', 'Вещь уходит на дно', 'Item sinks'),
    'deep.thing_washed': ('deep_thing_washed', 'Вода стекает с вещи', 'Water runs off an item'),
    'deep.whisper': ('deep_whisper', 'Вещь шепчет', 'Item whispers'),
    'deep.arrow_back': ('deep_arrow_back', 'Стрела возвращается', 'Arrow returns'),
    'deep.wingbeat': ('deep_wingbeat', 'Взмах крыльев', 'Wings beat'),
    'deep.heart': ('deep_heart', None, None),
    'item.deep_silence_bottle.fill': ('deep_silence_fill', 'Бутылка наполняется', 'Bottle fills'),
    'item.deep_silence_bottle.break': ('deep_silence_break', 'Бутылка разбивается', 'Bottle breaks'),
    'item.deep_sounder.call': ('deep_sounder', 'Эхолот подаёт сигнал', 'Echo sounder pings'),
    'entity.deep_goldfish.talk': ('deep_goldfish_talk', 'Золотая рыбка говорит', 'Goldfish speaks'),
    'entity.deep_goldfish.put': ('deep_bowl_put', 'Банка поставлена', 'Bowl is put down'),
    'entity.deep_goldfish.take': ('deep_bowl_take', 'Банку подняли', 'Bowl is picked up'),
    'entity.deep_angler.snap': ('deep_angler_snap', 'Пасть захлопывается', 'Jaws snap shut'),
    'entity.deep_angler.hurt': ('deep_angler_hurt', 'Удильщик ранен', 'Angler hurts'),
    'entity.deep_angler.death': ('deep_angler_death', 'Удильщик погибает', 'Angler dies'),
    'entity.deep_bell.sonar': ('deep_bell_sonar', 'Эхолот подаёт сигнал', 'Echo sounder pings'),
})


exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep3_data.py'), encoding='utf-8').read())                       # the last stage

# ---- nothing of the deep is shown without its picture: a model that asks for one that has not been painted stops the work here, and not in the game
def _unpainted():
    import glob
    lack = set()
    for kind in ('block', 'item'):
        for path in glob.glob(f'{A}/models/{kind}/deep_*.json'):
            for name in json.load(open(path, encoding='utf-8')).get('textures', {}).values():
                if name.startswith(M + ':') and not os.path.exists(f'{A}/textures/{name.split(":")[1]}.png'):
                    lack.add(name)
    if lack:
        raise SystemExit('no picture for ' + ', '.join(sorted(lack)) + ': run python3 tools/deep_tex.py')


_unpainted()
