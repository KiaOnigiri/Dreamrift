# Deep sleep, the last stage: the sea under the sea, and the one who sleeps. Run at the end of deep2_data.py, whose names it has. The words are in deep3_lang.py.
_BED = 'skin linen flannel hair stitch piping'.split()

# ---------------------------------------------------------------- tags
more('blocks', M, 'deep_digs', _ids('drift drift_layer'))
more('blocks', 'minecraft', 'mineable/shovel', _ids('drift drift_layer'))
more('blocks', 'minecraft', 'mineable/hoe', _ids('paper_leaves'))
more('blocks', 'minecraft', 'mineable/pickaxe', _ids('lullaby_bell mailbox'))
more('blocks', 'minecraft', 'leaves', _ids('paper_leaves'))
more('items', M, 'deep_found', _ids('drift drift_layer'))
more('items', M, 'crosses_layers', _ids('tin'))
more('items', M, 'passes_to_waking', _ids('addressed drift drift_layer paper_ice paper_leaves mailbox lullaby_bell folded ' + ' '.join(_BED)))

# ---------------------------------------------------------------- what is left, what lies in chests
for _b in ['drift', 'mailbox', 'lullaby_bell', 'folded', 'paper_ice', 'paper_leaves'] + _BED:
    _drops(_b, pool([item(P_ + _b)], conditions=_LIVES))
_drops('drift_layer', *[pool([item(P_ + 'drift_layer', [count(n, n)] if n > 1 else None)], conditions=[_LIVES[0], {'condition': 'minecraft:block_state_property', 'block': P_ + 'drift_layer', 'properties': {'layers': str(n)}}]) for n in range(1, 9)])
# under the counter of the halt
_chest('deep_halt', pool([item(P_ + 'pearl', [count(2, 4)])]), pool([item(P_ + 'letter', [count(2, 4)])]),
       pool([item(_mc('paper'), [count(4, 12)], 4), item(_mc('ink_sac'), [count(1, 3)], 3), item(_mc('clock'), None, 2), item(_mc('rail'), [count(6, 16)], 3), item(_mc('minecart'), None, 1), item(_mc('red_dye'), [count(1, 3)], 2),
             item(_mc('lantern'), None, 2), item(_mc('emerald'), [count(2, 6)], 2), item(_mc('diamond'), [count(1, 2)], 1), item(P_ + 'brass', [count(2, 4)], 3), item(_mc('spruce_sapling'), [count(1, 2)], 2)], rolls=_some(3, 5)))

# ---------------------------------------------------------------- what can be made
_made('drift', ['LL', 'LL'], {'L': '@drift_layer'}, 1)
_made('drift_layer', ['DDD'], {'D': '@drift'}, 6)
_made('tin', ['n n', 'nin', ' s '], {'n': _mc('iron_nugget'), 'i': _mc('iron_ingot'), 's': _mc('string')})
_made('mailbox', ['III', 'IRI', ' I '], {'I': _mc('iron_ingot'), 'R': _mc('red_dye')})

# ---------------------------------------------------------------- how it all looks
_turns = lambda m, w=None: [dict({'model': _T + m}, **dict(({'y': y} if y else {}), **({'weight': w} if w else {}))) for y in (0, 90, 180, 270)]
_cube = lambda n: _model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T + n}})
for _i in ('', '_1', '_2'):
    _cube('drift' + _i)
_states('drift', {'': _turns('drift', 2) + _turns('drift_1', 4) + _turns('drift_2', 3)}); _as_block('drift')
for _k in range(1, 8):
    _h = _k * 2
    # (without the shadows of corners: a step of an eighth would have a black rim, and the dunes would be all lines)
    _model(f'drift_layer_{_k}', {'parent': 'minecraft:block/thin_block', 'ambientocclusion': False, 'textures': {'particle': _T + 'drift_1', 't': _T + 'drift_1', 's': _T + 'drift_2'}, 'elements': [{'from': [0, 0, 0], 'to': [16, _h, 16], 'faces': dict(
        {'up': {'uv': [0, 0, 16, 16], 'texture': '#t'}, 'down': {'uv': [0, 0, 16, 16], 'texture': '#t', 'cullface': 'down'}}, **{f: {'uv': [0, 16 - _h, 16, 16], 'texture': '#s', 'cullface': f} for f in ('north', 'south', 'west', 'east')})}]})
_states('drift_layer', {f'layers={k}': _turns(f'drift_layer_{k}' if k < 8 else 'drift_1') for k in range(1, 9)}); _as_block('drift_layer', 'drift_layer_1')
for _n, _r in (('paper_ice', 'translucent'), ('paper_leaves', 'cutout_mipped')):
    _model(_n, {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:' + _r, 'textures': {'all': _T + _n}}); _states(_n, {'': _turns(_n)}); _as_block(_n)
_states('envelope', {f'facing={d},who={w}': _y(f'envelope_{w}', d) for d in ROT for w in range(6)})
_states('mailbox', {f'facing={d},full={f}': _y('mailbox_full' if f == 'true' else 'mailbox', d) for d in ROT for f in ('false', 'true')}); _as_block('mailbox', gui=([20, 30, 0], [0, -1.6, 0], 0.62))
# him: each tone is a block model of its own, laid this way and that so that no spot of it comes back
for _h in range(3):
    for _t in range(8):
        _cube(f'skin_{_h}_{_t}')
_states('skin', {f'hue={h},tone={t}': _turns(f'skin_{h}_{t}') for h in range(3) for t in range(8)}); _as_block('skin', 'skin_0_5')
for _n, _k, _d in (('linen', 8, 6), ('flannel', 3, 1)):
    for _t in range(_k):
        _cube(f'{_n}_{_t}')
    _states(_n, {f'tone={t}': [{'model': _T + f'{_n}_{t}'}, {'model': _T + f'{_n}_{t}', 'y': 180}] for t in range(_k)}); _as_block(_n, f'{_n}_{_d}')
for _t in range(7):
    _model(f'hair_{_t}', {'parent': 'minecraft:block/block', 'textures': {'s': _T + f'hair_{_t}', 'e': _T + 'hair_end', 'particle': _T + f'hair_{_t}'}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
        'up': {'texture': '#s', 'cullface': 'up'}, 'down': {'texture': '#s', 'cullface': 'down'}, 'west': {'texture': '#s', 'rotation': 90, 'cullface': 'west'}, 'east': {'texture': '#s', 'rotation': 90, 'cullface': 'east'},
        'north': {'texture': '#e', 'cullface': 'north'}, 'south': {'texture': '#e', 'cullface': 'south'}}}]})
_states('hair', {f'axis={a},tone={t}': [dict({'model': _T + f'hair_{t}'}, **({'y': y} if y else {})) for y in ((90, 270) if a == 'x' else (0, 180))] for a in 'xz' for t in range(7)}); _as_block('hair', 'hair_4')
for _k in range(16):
    _cube(f'stitch_{_k}')
# (the plaits of the knitting all run one way)
_states('stitch', {f'patch={k}': {'model': _T + f'stitch_{k}'} for k in range(16)}); _as_block('stitch', 'stitch_0')
_cube('piping'); _states('piping', {'': [{'model': _T + 'piping'}, {'model': _T + 'piping', 'y': 90}]}); _as_block('piping')
_model('bears', {'textures': {'particle': _T + 'skin_0_5'}}); _states('bears', {'': {'model': _T + 'bears'}})
# the bells are drawn as they swing; what stands there of itself is only what they hang in
_states('lullaby_bell', {f'sign={i}': {'model': _T + 'lullaby_yoke'} for i in range(7)}); _as_block('lullaby_bell', 'lullaby_whole', gui=([20, 30, 0], [0, -0.6, 0], 0.62))
# she who hangs on the wall: trophies.py
from trophies import kept as _kept
_p, _item, _ = _kept('deep_folded')
for _e in _p + _item[0]:                                                       # (her wings end a hair over her lamp, else the two flicker through one another from below)
    if 'rotation' in _e and _e['from'][1] == 0: _e['from'] = [_e['from'][0], 0.02, _e['from'][2]]
_pictures = {'t': _T + 'folded', 'particle': _T + 'folded'}
_model('folded', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': _pictures, 'elements': _p})
_it('folded', {'parent': 'minecraft:block/block', 'textures': _pictures, 'elements': _item[0], 'display': _item[1]})
_states('folded', {f'facing={d}': _y('folded', d) for d in ROT})
_flat_item('tin'); _flat_item('addressed')

# ---------------------------------------------------------------- sounds: the makers are in sound/deep3.py
_events.NEW.update({
    'ambient.deep.white': ('air_deep_white', None, None), 'music.deep.white': ('mus_deep_white', None, None), 'ambient.deep.bed': ('air_deep_bed', None, None), 'music.deep.bed': ('mus_deep_bed', None, None),
    'music.deep.insomnia.lid': ('mus_deep_insomnia_lid', None, None), 'music.deep.insomnia.lashes': ('mus_deep_insomnia_lashes', None, None), 'music.deep.insomnia.within': ('mus_deep_insomnia_within', None, None),
    'deep.warm_wind': ('air_deep_warm_wind', 'Дует тёплый ветер', 'Warm wind blows'),
    'ambient.deep.white.far': ('deep_white_far', 'Звуки на белой равнине', 'Sounds on the white plain'),
    'ambient.deep.bed.far': ('deep_bed_far', 'Кто-то огромный спит', 'Someone huge sleeps'),
    'block.deep_mailbox.open': ('deep_mailbox', 'Почтовый ящик скрипит', 'Mailbox creaks'),
    'entity.deep_statue.step': ('deep_statue_step', 'Снег шуршит за спиной', 'Snow rustles behind'),
    'entity.deep_statue.no': ('deep_statue_no', 'Забытый качает головой', 'Forgotten one shakes its head'),
    'entity.deep_statue.takes': ('deep_statue_takes', 'Холодное дыхание за спиной', 'Cold breath on the neck'),
    'entity.deep_statue.wakes': ('deep_statue_wakes', 'Забытый вспоминает себя', 'Forgotten one remembers'),
    'entity.deep_train.breath': ('deep_train_breath', 'Паровоз пыхтит', 'Engine lets off steam'),
    'entity.deep_train.door': ('deep_train_door', 'Дверь вагона закрывается', 'Carriage door shuts'),
    'entity.deep_train.goes': ('deep_train_goes', 'Поезд уходит', 'Train departs'),
    'entity.deep_sleeper.in': ('deep_sleeper_in', 'Спящий вдыхает', 'Sleeper breathes in'),
    'entity.deep_sleeper.out': ('deep_sleeper_out', 'Спящий выдыхает', 'Sleeper breathes out'),
    'entity.deep_sleeper.sigh': ('deep_sleeper_sigh', 'Спящий вздыхает', 'Sleeper sighs'),
    'entity.deep_sleeper.turns': ('deep_sleeper_turns', 'Спящий поворачивает голову', 'Sleeper turns his head'),
    'entity.deep_sleeper.mutter': ('deep_sleeper_mutter', 'Спящий бормочет', 'Sleeper mutters'),
    'entity.deep_lid.lift': ('deep_lid_lift', 'Веко поднимается', 'Eyelid lifts'),
    'entity.deep_lid.open': ('deep_lid_open', 'Глаз открывается', 'Eye opens'),
    'entity.deep_tear.drink': ('deep_tear_drink', 'Слеза возвращает память', 'Tear brings memory back'),
    'entity.deep_insomnia.ambient': ('deep_insomnia_ambient', 'Бессонница шепчет', 'Insomnia whispers'),
    'entity.deep_insomnia.wing': ('deep_insomnia_wing', 'Бессонница бьёт крыльями', "Insomnia's wings beat"),
    'entity.deep_insomnia.hurt': ('deep_insomnia_hurt', 'Бессонница ранена', 'Insomnia hurts'),
    'entity.deep_insomnia.shut': ('deep_insomnia_shut', 'Глаз на крыле закрывается', 'Eye on the wing shuts'),
    'entity.deep_insomnia.startled': ('deep_insomnia_startled', 'Бессонница кричит', 'Insomnia shrieks'),
    'entity.deep_insomnia.gust': ('deep_insomnia_gust', 'Порыв от крыльев', 'Gust from the wings'),
    'entity.deep_insomnia.dust': ('deep_insomnia_dust', 'Пыльца сыплется', 'Dust falls from the wings'),
    'entity.deep_insomnia.gaze': ('deep_insomnia_gaze', 'Крыло смотрит', 'Wing stares'),
    'entity.deep_insomnia.flash': ('deep_insomnia_flash', 'Взгляд обжигает', 'Stare burns'),
    'entity.deep_insomnia.sleeps': ('deep_insomnia_sleeps', 'Бессонница посапывает', 'Insomnia snores softly'),
    'entity.deep_insomnia.folds': ('deep_insomnia_folds', 'Бессонница складывает крылья', 'Insomnia folds her wings'),
    'entity.deep_thought.mutter': ('deep_thought', 'Мысль бормочет', 'Thought mutters'),
    'block.deep_lullaby_bell.ring': ('deep_lullaby_ring', 'Колокол звонит', 'Bell rings'),
    'block.deep_lullaby_bell.right': ('deep_lullaby_right', None, None),
    'block.deep_lullaby_bell.wrong': ('deep_lullaby_wrong', 'Мелодия сбивается', 'Tune goes wrong'),
    'block.deep_lullaby_bell.whole': ('deep_lullaby_whole', 'Звучит колыбельная', 'Lullaby sounds'),
    'item.deep_tin.speak': ('deep_tin_speak', 'Шёпот в жестянку', 'Whisper into the tin'),
    'item.deep_tin.answer': ('deep_tin_answer', 'Бормотание в жестянке', 'Muttering in the tin'),
    'deep.thing_named': ('deep_thing_named', 'Вещь получает имя', 'Item is named'),
    'deep.named_holds': ('deep_named_holds', 'Цель замирает', 'Target freezes'),
    'deep.named_shoves': ('deep_named_shoves', 'Щит отдаёт удар', 'Shield strikes back'),
    'deep.named_saves': ('deep_named_saves', 'Сердце бьётся снова', 'Heart beats again'),
    'deep.named_leaps': ('deep_named_leaps', 'Прыжок в воздухе', 'Leap in the air'),
})
for _k in ('paper', 'velvet'):
    for _e, _f, _w in (('break', 'dig', 'break'), ('place', 'dig', 'place'), ('step', 'step', 'footsteps'), ('hit', 'step', 'hit'), ('fall', 'step', None)):
        _events.NEW[f'block.deep_{_k}.{_e}'] = (f'deep_{_k}_{_f}', _events.G if _w else None, _w)

# ---------------------------------------------------------------- the lit windows: with a curtain, at the side of the window it is drawn to
for _k in (1, 2, 3):
    for _u, _half in (('t', 'top'), ('b', 'bottom')):
        _model(f'window_{_k}_{_half}', {'parent': 'minecraft:block/cube', 'render_type': 'minecraft:translucent', 'textures': {
            'particle': _T + 'window', 'up': _T + 'window', 'down': _T + 'window', 'east': _T + 'window', 'west': _T + 'window', 'north': _T + f'window_{_k}_l{_u}', 'south': _T + f'window_{_k}_r{_u}'}})
_states('window', {f'cloth={k},facing={d},half={h}': dict({'model': _T + (f'window_{k}_{h}' if k else 'window')}, **({'y': y} if k and y else {}))
                   for k in range(4) for d, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)) for h in ('top', 'bottom')})
