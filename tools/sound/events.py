"""Which event of the game is which sound. What is written here goes into sounds.json, into the subtitles and into ModSounds: a name is `family` of the makers, or several, and then what is read under it, in Russian and in English.

An event that is not named here and stands in the older lists of the data keeps its name and takes every take of the family its files were named after.
"""
G = 'generic'                                                                             # the game's own words for steps and blocks

# ------------------------------------------------------------------------------------------------------------------ older events that sound of something else now
SAME = {'ambient.dream': 'air_dream', 'ambient.nightmare': 'air_nightmare', 'ambient.plane': 'air_plane', 'entity.drowser.sand': 'drowser_sand', 'block.crypt_seal.open': 'seal_open', 'block.light.dies': 'light_dies'}
SILENT = {'ambient.dream', 'ambient.nightmare', 'ambient.plane', 'ambient.rift'}                # nothing is written under these: they never cease, and words that never go are no help

# ------------------------------------------------------------------------------------------------------------------ new events: name -> (families, Russian, English)
NEW = {
    'entity.dream_moth.death': ('moth_death', 'Мотыль рассыпается', 'Moth crumbles'),
    'entity.drowser.death': ('drowser_death', 'Дремотник засыпает навсегда', 'Drowser falls asleep for good'),
    'entity.sleepless.step': ('sleepless_step', G, 'footsteps'),
    'entity.sandman.yes': ('sandman_yes', 'Песочник согласен', 'Sandman agrees'),
    'entity.sandman.no': ('sandman_no', 'Песочник не согласен', 'Sandman disagrees'),
    'entity.lost_trader.ambient': ('trader_ambient', 'Торговец потерянным бормочет', 'Lost trader mumbles'),
    'entity.lost_trader.yes': ('trader_yes', 'Торговец потерянным согласен', 'Lost trader agrees'),
    'entity.lost_trader.no': ('trader_no', 'Торговец потерянным не согласен', 'Lost trader disagrees'),
    'entity.sandman.hurt': ('sandman_hurt', 'Песочнику больно', 'Sandman hurts'),
    'entity.sandman.step': ('sandman_step', G, 'footsteps'),
    'entity.passerby.ambient': ('passerby_ambient', 'Прохожий бормочет', 'Passer-by murmurs'),
    'entity.sleepwalker.ambient': ('sleepwalker_ambient', 'Лунатик говорит во сне', 'Sleepwalker talks in sleep'),
    'entity.sleepwalker.hurt': ('sleepwalker_hurt', 'Лунатику больно', 'Sleepwalker hurts'),
    'entity.sleepwalker.death': ('sleepwalker_death', 'Лунатик падает', 'Sleepwalker falls'),
    'entity.sleepwalker.step': ('sleepwalker_step', G, 'footsteps'),
    'entity.uninvited.hurt': ('uninvited_hurt', 'Чужаку больно', 'A stranger hurts'),
    'entity.dream_firefly.hurt': ('firefly_hurt', 'Светляку больно', 'Firefly hurts'),
    'entity.dream_firefly.death': ('firefly_death', 'Светляк гаснет', 'Firefly goes out'),
    'entity.sky_whale.breath': ('whale_breath', 'Небесный кит вздыхает', 'Sky whale breathes'),
    'entity.sky_whale.calf': ('calf_song', 'Китёнок зовёт', 'Whale calf calls'),
    'entity.sky_whale.withered': ('withered_song', 'Высохший кит поёт', 'Withered whale sings'),
    'entity.rag_guardian.purr': ('rag_purr', 'Тряпичный страж мурлычет', 'Rag guardian purrs'),
    'entity.rag_guardian.step': ('rag_step', G, 'footsteps'),
    'entity.cloud_sheep.ambient': ('sheep_baa', 'Облачная овца блеет', 'Cloud sheep bleats'),
    'entity.cloud_sheep.shear': ('sheep_shear', 'Облачную овцу стригут', 'Cloud sheep is shorn'),
    'entity.first_dreamer.breath': ('dreamer_breath', 'Первый сновидец дышит', 'The First Dreamer breathes'),
    'entity.dream_raft.creak': ('raft_creak', 'Скрипит плот', 'Raft creaks'),
    'entity.dream_raft.dip': ('raft_dip', 'Весло входит в поток', 'Oar dips into the stream'),
    'entity.nightmare.step': ('nightmare_step', G, 'footsteps'),
    'entity.wandering_nightmare.sniff': ('wanderer_sniff', 'Кошмар принюхивается', 'Nightmare sniffs'),
    'entity.wandering_nightmare.step': ('wanderer_step', G, 'footsteps'),
    'entity.great_nightmare.ambient': ('great_ambient', 'Рычит Большой кошмар', 'The Great Nightmare growls'),
    'entity.great_nightmare.step': ('great_step', 'Поступь Большого кошмара', 'The Great Nightmare walks'),
    'entity.great_nightmare.hurt': ('great_hurt', 'Большой кошмар ранен', 'The Great Nightmare is hurt'),
    'entity.night_terror.calls': ('terror_calls', 'Ночной кошмар зовёт гостей', 'Night Terror calls its guests'),
    'entity.night_terror.feeds': ('terror_feeds', 'Ночной кошмар пьёт свет', 'Night Terror drinks the light'),
    'entity.night_terror.stunned': ('terror_stunned', 'Ночной кошмар роняет руки', 'Night Terror lets its hands fall'),
    'entity.terror_shadow.ambient': ('terror_shadow_ambient', 'Тень молится', 'A shadow prays'),
    'entity.crypt_guard.ambient': ('guard_ambient', 'Страж бормочет в шлеме', 'Guard mutters in its helm'),
    'entity.crypt_guard.hurt': ('guard_hurt', 'Гремят латы стража', "Guard's plate rings"),
    'entity.crypt_guard.death': ('guard_death', 'Страж опускается на колено', 'Guard goes down'),
    'entity.crypt_guard.step': ('guard_step', G, 'footsteps'),
    'entity.crypt_guard.swing': ('guard_swing', 'Страж замахивается', 'Guard swings'),
    'entity.dream_eater.step': ('eater_step', 'Поступь Пожирателя снов', 'The Eater of Dreams walks'),
    'entity.woven_guardian.ambient': ('guardian_idle', 'Скрипит тканый страж', 'A woven guardian creaks'),
    'entity.woven_guardian.step': ('guardian_step', G, 'footsteps'),
    'item.dream_vial.drink': ('vial_drink', 'Фиал выпит', 'Vial is drunk'),
    'item.night_vial.scoop': ('night_scoop', 'Склянка набирает ночь', 'A bottle fills with night'),
    'item.night_vial.pour': ('night_pour', 'Из склянки выходит ночь', 'Night is let out of a bottle'),
    'block.moon_nail.blow': ('nail_blow', 'Забивают гвоздь', 'A nail is driven'),
    'block.moon_nail.dull': ('nail_dull', 'Гвоздь не держится', 'A nail does not hold'),
    'block.moon_nail.holds': ('nail_holds', 'Луна повисает на нитке', 'The moon is caught on a thread'),
    'block.moon_nail.hum': ('nail_hum', 'Гудит нитка', 'A thread hums'),
    'block.moon_nail.creak': ('nail_creak', 'Гвоздь подаётся', 'A nail gives'),
    'block.moon_nail.torn': ('nail_torn', 'Гвоздь вырван', 'A nail is torn out'),
    'block.moon_nail.worn': ('nail_worn', 'Нитка перетёрлась', 'A thread has worn through'),
    'block.moon_nail.false': ('nail_false', 'Гвоздь был ненастоящий', 'The nail was not a real one'),
    'block.moon_nail.again': ('nail_again', 'Последние пять секунд идут назад', 'The last five seconds go back'),
    'block.moon_nail.crow': ('nail_crow', 'Кукарекает гвоздь', 'A nail crows'),
    'entity.sleepless.shrinks': ('sleepless_shrinks', 'Кто-то стал другого роста', 'Somebody is another size'),
    'entity.sleepless.seeps': ('sleepless_seeps', 'Кто-то прошёл сквозь стену', 'Somebody has gone through a wall'),
    'block.guard.home': ('guard_home', 'Страж пришёл домой', 'A guard has come home'),
    'block.moon_nail.tug': ('nail_tug', 'За нитку берутся с другого конца', 'The thread is taken by its other end'),
    'item.sonnik.open': ('book_open', 'Открывается сонник', 'Dream book opens'),
    'item.sonnik.close': ('book_close', 'Закрывается сонник', 'Dream book closes'),
    'block.oniric_forge.work': ('forge_work', 'Дышит кузня', 'Forge breathes'),
    'block.alarm_clock.tick': ('clock_tick', 'Тикает будильник', 'Alarm clock ticks'),
    'block.music_box.wind': ('music_box_wind', 'Заводят шкатулку', 'Music box is wound'),
    'block.dream_mobile.ring': ('mobile_ring', 'Звенит подвеска', 'Mobile rings'),
    'block.night_candle.light': ('candle_dream', 'Зажигается свеча', 'Candle is lit'),
    'block.night_candle.snuff': ('snuff', 'Свеча гаснет', 'Candle is put out'),
    'block.twin_chest.close': ('twin_close', 'Закрывается двойной ларец', 'Twin chest closes'),
    'dream.far': ('far_things', 'Что-то вдалеке', 'Something far off'),
    'ambient.nightmare.far': ('nightmare_far', 'Что-то совсем рядом', 'Something very near'),
    'ambient.crypt.far': ('crypt_far', 'Склеп отзывается', 'The crypt answers'),
    'ambient.plane.far': ('plane_far', 'Чей-то сон за туманом', "Someone's dream beyond the mist"),
    'ambient.nest.far': ('nest_far', 'Гнездо шевелится', 'The nest stirs'),
    'ambient.heart': ('heart_near', 'Колотится сердце', 'A heart pounds'),
}
for a in ('dream_storm', 'inner', 'crypt', 'upper', 'source', 'storm', 'stream', 'grove', 'ruin', 'lake', 'reading', 'maze', 'lighthouse', 'shop', 'fair', 'first', 'nest', 'belly'): NEW['ambient.air.' + a] = ('air_' + a, None, None)
for a, f in dict(dream=('mus_pillow', 'mus_window', 'mus_stair'), plane=('mus_currents', 'mus_pier', 'mus_whale'), upper='mus_upper', source='mus_source', fair='mus_fair', first='mus_first', crypt='mus_crypt', nightmare='mus_nightmare', nest='mus_nest', terror='mus_terror', eater='mus_eater').items(): NEW['music.' + a] = (f, None, None)

# ------------------------------------------------------------------------------------------------------------------ what blocks are made of: broken and placed they give one kind of sound, stepped on and struck the other
MATTERS = ('dreamstone', 'dreamwood', 'cloud', 'light', 'crystal', 'weave', 'belly', 'bone', 'foliage', 'brass', 'ash')
for m in MATTERS:
    NEW[f'block.{m}.break'] = (m + '_dig', G, 'break'); NEW[f'block.{m}.place'] = (m + '_dig', G, 'place'); NEW[f'block.{m}.step'] = (m + '_step', G, 'footsteps'); NEW[f'block.{m}.hit'] = (m + '_step', G, 'hit'); NEW[f'block.{m}.fall'] = (m + '_step', None, None)

STREAMED = ('air_', 'mus_', 'lullaby', 'plane_bells')
def streamed(f): return f.startswith(STREAMED) or f == 'music_box'

def table(old, M):
    """old: event -> (files, stream) of the older lists. Gives sounds.json, the files it needs, and the new subtitles."""
    import re
    from .made import FAMILY
    out, files, ru, en = {}, set(), {}, {}
    def entry(k, fams, sub):
        fams = (fams,) if isinstance(fams, str) else fams; l = [f for a in fams for f in FAMILY[a]]; files.update(l); e = {'sounds': [{'name': f'{M}:{f}', 'stream': True} if streamed(f) else f'{M}:{f}' for f in l]}
        if sub: e = {'subtitle': sub, **e}
        out[k] = e
    for k, (fs, stream) in old.items():
        a = SAME.get(k)
        if a is None:
            a = sorted({next((c for c in (f, re.sub(r'_?\d+$', '', f)) if c in FAMILY), '') for f in fs})
            if a == ['']:                                                                    # files nobody here has a maker for (a chapter's own): taken as they are named
                files.update(fs); out[k] = {'subtitle': f'subtitles.{M}.{k}', 'sounds': [{'name': f'{M}:{f}', 'stream': True} if stream else f'{M}:{f}' for f in fs]}; continue
            if len(a) != 1: raise SystemExit('files of several families under ' + k)
            a = a[0]
        entry(k, a, None if k in SILENT else f'subtitles.{M}.{k}')
    for k, (fams, r, e) in NEW.items():
        if k in old: raise SystemExit('twice: ' + k)
        if r is None: entry(k, fams, None)
        elif r == G: entry(k, fams, 'subtitles.block.generic.' + e)
        else: entry(k, fams, f'subtitles.{M}.{k}'); ru[f'subtitles.{M}.{k}'] = r; en[f'subtitles.{M}.{k}'] = e
    return out, sorted(files), ru, en
