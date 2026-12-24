# The dream book as a guide: its sections, its chapters, what opens each of them and what stands on their pages.
# Run from gen_data.py after the last lang*.py; the detailed pages are added by book_*.py after this.
import glob as _glob, re as _re

BOOK_CATS, BOOK_CH, BOOK_BY = [], [], {}
_cur = [None]
_MODEL_IDS = {os.path.basename(f)[:-5] for f in _glob.glob(f'{A}/models/item/*.json')}
_RECIPES = {}
for _f in sorted(_glob.glob(f'{D}/{M}/recipes/*.json')):
    _j = json.load(open(_f, encoding='utf-8'))
    _RECIPES[os.path.basename(_f)[:-5]] = _j

def _icon(i):
    i = i if ':' in i else f'{M}:{i}'
    if i.startswith(f'{M}:') and i.split(':')[1] not in _MODEL_IDS:
        sys.exit('book: no such item ' + i)
    return i

def bcat(cid, icon, en, ru, den, dru):
    BOOK_CATS.append({'id': cid, 'icon': _icon(icon)})
    t(f'book.{M}.cat.{cid}', en, ru)
    t(f'book.{M}.cat.{cid}.desc', den, dru)

def bch(cid, cat, icon, hint_en, hint_ru, title=None, items=(), always=False, lead=True):
    """A chapter. One that an entry of the old book stood for keeps that entry's name and its words as its first page."""
    if title:
        t(f'book.{M}.{cid}.title', title[0], title[1])
        tkey = f'book.{M}.{cid}.title'
    else:
        tkey = f'sonnik.{M}.{cid}.title'
        if tkey not in EN:
            sys.exit('book: chapter without a title: ' + cid)
    t(f'book.{M}.{cid}.hint', hint_en, hint_ru)
    c = {'id': cid, 'cat': cat, 'icon': _icon(icon), 'title': tkey, 'pages': [], 'items': [_icon(i) for i in items]}
    if always:
        c['always'] = True
    if lead and f'sonnik.{M}.{cid}.text' in EN:
        c['pages'].append({'t': 'text', 'k': f'sonnik.{M}.{cid}.text'})
    BOOK_CH.append(c)
    BOOK_BY[cid] = c
    _cur[0] = c

def at(cid):
    _cur[0] = BOOK_BY[cid]

def _key(en, ru):
    c = _cur[0]
    n = c.get('_n', 0) + 1
    c['_n'] = n
    k = f'book.{M}.{c["id"]}.{n}'
    whole = lambda words: _re.sub(r'(?<!%)%(?!%)', '%%', words)      # the game reads every line as a pattern: a bare percent sign would spoil the whole page
    t(k, whole(en), whole(ru))
    return k

def tx(en, ru):
    """A page of words. '## ' begins a heading, '**' goes round bold words, [[chapter]] is a way to that chapter."""
    _cur[0]['pages'].append({'t': 'text', 'k': _key(en, ru)})

def _part(p):
    return None if p is None else p

def _recipe_page(name, en=None, ru=None):
    j = _RECIPES.get(name)
    if j is None:
        sys.exit('book: no such recipe ' + name)
    page = {'k': _key(en, ru) if en else ''}
    if j['type'] == 'minecraft:crafting_shaped':
        rows = j['pattern']
        wide = 2 if len(rows) <= 2 and all(len(r) <= 2 for r in rows) else 3
        grid = []
        for y in range(wide):
            for x in range(wide):
                ch = rows[y][x] if y < len(rows) and x < len(rows[y]) else ' '
                grid.append(j['key'].get(ch))
        page.update({'t': 'craft', 'wide': wide, 'grid': grid, 'out': j['result']})
    elif j['type'] == 'minecraft:crafting_shapeless':
        ings = j['ingredients']
        wide = 2 if len(ings) <= 4 else 3
        page.update({'t': 'craft', 'wide': wide, 'grid': ings + [None] * (wide * wide - len(ings)), 'out': j['result'], 'shapeless': True})
    elif j['type'] == f'{M}:station':
        st = {'workbench': f'{M}:dreamer_workbench', 'loom': f'{M}:dream_loom'}.get(j['station'], f'{M}:{j["station"]}')
        page.update({'t': 'station', 'station': _icon(st), 'grid': j['parts'], 'out': j['result'], 'ticks': j['time']})
    else:
        sys.exit('book: a recipe the book cannot draw: ' + name)
    return page

def craft(name, en=None, ru=None):
    """A page with a recipe on it (crafting or one of the stations), by the name of its file, and words under it if any."""
    c = _cur[0]
    c['pages'].append(_recipe_page(name, en, ru))
    c.setdefault('_shown', set()).add(name)

def spot(items, en, ru):
    """A page with things shown large and words under them."""
    _cur[0]['pages'].append({'t': 'item', 'items': [_icon(i) for i in items], 'k': _key(en, ru)})

def mob(entity, en, ru, scale=30, variant=-1):
    """A page with a creature on it."""
    p = {'t': 'mob', 'e': entity if ':' in entity else f'{M}:{entity}', 's': scale, 'k': _key(en, ru)}
    if variant >= 0:
        p['v'] = variant
    _cur[0]['pages'].append(p)

# What a thing does and where it comes from is said in the book and not under the thing's name, as the game itself has it. The words are written beside
# the things' names (…hint and where.… in lang*.py); here they become a card at the end of the thing's chapter, and are taken out of the language file.
# These depend on the step of the one who carries the thing, so their numbers are written out:
THING_WORDS = {
    'midnight_cloak': ('In the dark creatures notice you from half as far; from 2.4 times less far on its second level, three times on the third. You do not wake sleepers.',
                       'В темноте мобы замечают тебя с расстояния вдвое меньше, на втором уровне вещи в 2,4 раза, на третьем в три. Спящих ты не будишь.'),
    'vigil_lantern': ('While it burns in a hand, no one within 8 blocks can be put to sleep; with every level, 4 blocks further. Use it to light it or put it out.',
                      'Пока он горит в руке, в 8 блоках никого нельзя усыпить, с каждым уровнем на 4 блока дальше. Используй, чтобы зажечь или погасить.'),
    'nightmare_dagger': ("A blow on a sleeper brings a bad dream. In someone else's dream it strikes 4 harder, and 2 more with every level.",
                         'Удар по спящему насылает дурной сон. В чужом сне бьёт на 4 сильнее, с каждым уровнем ещё на 2.'),
    'sleepwalker_mask': ('Fall asleep in it: when you come out onto the plane, your body gets up and walks to where you stand there. With its level the body walks one and a half times and then twice as fast. A leash at the bed holds it.',
                         'Усни в ней: когда выйдешь на план, твоё тело встанет и пойдёт туда, где ты там стоишь. С уровнем тело идёт в полтора, потом в два раза быстрее. Привязь у кровати его удержит.'),
    'weaver_mantle': ('Fall asleep in it: a fall into the void of the plane does not wake you but sets you back on the stream you left. Once in a sleep, twice on its second level, three times on the third.',
                      'Усни в ней: падение в пустоту плана тебя не разбудит, а вернёт на поток, с которого ты сошёл. Раз за один сон, на втором уровне два раза, на третьем три.'),
    'eater_fang': ('For dreams. Every blow takes dreams away: from another dreamer one of those they carry, and one more with every level; from a creature one, two in all, and one more with every level. It bites any kind of nightmare deeper, by 2 for every level.',
                   'Для снов. Каждый удар забирает грёзы: у другого сновидца одну из тех, что при нём, и ещё по одной за уровень; у существа одну, всего две, и ещё по одной за уровень. Кошмар любого рода он кусает глубже, на 2 за каждый уровень.'),
    'dreamer_needle': ('At the edge of your own dream hold it to break through onto the plane: 30 seconds and 8 dreams. It is not used up.',
                       'У края своего сна удерживай её, чтобы прорвать его на общий план: 30 секунд и 8 грёз. Не расходуется.'),
    'dream_flask': ("Hold it to the chest of the trial in your own dream: it takes the dream in as it stands. It crosses between layers by itself.\n\nDrink a full one, and the next sleep leads into that dream: one time through. A **proof** may be drunk only by its maker: until they have reached the chest themselves, that dream goes to no one.",
                    'Поднеси к ларцу испытания в своём сне: он наберёт сон таким, как он есть. Сам проходит между слоями.\n\nВыпей наполненный, и следующий сон приведёт в этот сон: одно прохождение. **Пробный** может выпить только автор: пока он сам не дойдёт до ларца, этот сон никому не достанется.'),
}
THING_ALSO = {'trial_board': 'trials', 'nightmare_blade': None}       # things that stand in no chapter's list, and the chapter their card goes to

def _things():
    """The cards; returns how many."""
    home = {}
    for c in BOOK_CH:
        for i in c['items']:
            if i.startswith(M + ':'):
                home.setdefault(i.split(':')[1], c)
    n = 0
    names = sorted({k.split('.')[2] for k in EN if _re.fullmatch(rf'(item|block)\.{M}\.[a-z_0-9]+(\.written)?\.hint', k) or _re.fullmatch(rf'where\.{M}\.[a-z_0-9]+', k)})
    for name in names:
        what = []
        for k in (f'item.{M}.{name}.hint', f'block.{M}.{name}.hint', f'item.{M}.{name}.written.hint'):
            if k in EN:
                what.append((EN.pop(k), RU.pop(k)))
        if name in THING_WORDS:
            what = [THING_WORDS[name]]
        elif any('%' in a + b for a, b in what):
            sys.exit('book: the words of a thing have a number left out: ' + name)
        where = (EN.pop(f'where.{M}.{name}'), RU.pop(f'where.{M}.{name}')) if f'where.{M}.{name}' in EN else None
        if name in THING_ALSO and THING_ALSO[name] is None and name not in home:
            continue
        c = home.get(name) or BOOK_BY.get(THING_ALSO.get(name, ''))
        if c is None:
            sys.exit('book: a thing with words and no chapter: ' + name)
        _cur[0] = c
        text = []
        for lang in (0, 1):
            body = '\n\n'.join(w[lang] for w in what)
            if where:
                body += ('\n\n' if body else '') + ('**Where from.** ', '**Откуда.** ')[lang] + where[lang]
            text.append(body)
        spot([name], text[0], text[1])
        n += 1
    return n

def book_finish():
    """Recipes of a chapter's things that no page shows yet are put at its end, then the cards of its things; then everything is checked and written."""
    entries = _re.search(r'ENTRIES = List\.of\((.*?)\);', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift',
                                                                  'core', 'Sonnik.java'), encoding='utf-8').read(), _re.S).group(1)
    entries = _re.findall(r'"([a-z_0-9]+)"', entries)
    for c in BOOK_CH:
        made = {name for name, j in _RECIPES.items() if isinstance(j.get('result'), dict) and j['result'].get('item') in c['items']}
        for name in sorted(made - c.get('_shown', set())):
            j = _RECIPES[name]
            if j['type'] in ('minecraft:crafting_shaped', 'minecraft:crafting_shapeless', f'{M}:station'):
                _cur[0] = c
                c['pages'].append(_recipe_page(name))
        if not c['pages']:
            sys.exit('book: an empty chapter: ' + c['id'])
    cards = _things()
    ids = [c['id'] for c in BOOK_CH]
    if len(set(ids)) != len(ids):
        sys.exit('book: a chapter twice')
    for e in entries:
        if e not in BOOK_BY:
            sys.exit('book: no chapter for the entry ' + e)
    for c in BOOK_CH:
        if not c.get('always') and c['id'] not in entries:
            sys.exit('book: a chapter nothing opens: ' + c['id'])
        if c['cat'] not in [k['id'] for k in BOOK_CATS]:
            sys.exit('book: no such section: ' + c['cat'])
    # every way must lead somewhere
    for k, v in list(EN.items()) + list(RU.items()):
        if k.startswith(f'book.{M}.') or k.startswith(f'sonnik.{M}.') or k.startswith(f'screen.{M}.book'):
            for link in _re.findall(r'\[\[([a-z_0-9]+)(?:\|[^\]]*)?\]\]', v):
                if link not in BOOK_BY:
                    sys.exit(f'book: a way to nowhere: [[{link}]] in {k}')
            if v.count('**') % 2:
                sys.exit('book: bold never closed in ' + k)
    out = {'categories': BOOK_CATS, 'chapters': [{k: (sorted(v) if isinstance(v, set) else v) for k, v in c.items() if not k.startswith('_')} for c in BOOK_CH]}
    w(f'{A}/book.json', out)
    pages = sum(len(c['pages']) for c in BOOK_CH)
    chars = {lang: sum(len(v) for k, v in d.items() if k.startswith(f'book.{M}.') or (k.startswith(f'sonnik.{M}.') and k.endswith('.text'))) for lang, d in (('en', EN), ('ru', RU))}
    print(f'book: {len(BOOK_CATS)} sections, {len(BOOK_CH)} chapters, {pages} page blocks ({cards} cards of things), words en {chars["en"]} ru {chars["ru"]}')

# ---------------------------------------------------------------- what the screen itself says
for key, en, ru in [
        ('search', 'Look up a chapter', 'Найти главу'), ('found', 'Chapters found: %s', 'Найдено глав: %s'), ('progress', 'Chapters open: %s of %s', 'Открыто глав: %s из %s'),
        ('sections', 'Sections', 'Разделы'), ('locked', 'A chapter not open yet', 'Глава ещё не открыта'), ('shapeless', 'in any order', 'в любом порядке'),
        ('seconds', '%s s', '%s с'), ('mark', 'Lay a ribbon in this chapter', 'Заложить эту главу лентой'), ('unmark', 'Take the ribbon out', 'Вынуть ленту'),
        ('marks_full', 'All eight ribbons are laid', 'Все восемь лент уже заложены'),
        ('intro', 'This book fills itself in. A chapter opens when you meet what it is about: take the thing in your hand, do the deed, come to the place. Until then it stands in its section as **???**, and tells, if you point at it, what would open it.',
         'Эта книга заполняется сама. Глава открывается, когда ты встречаешь то, о чём она: берёшь вещь в руки, делаешь дело, приходишь на место. До тех пор она стоит в своём разделе как **???** и, если навести на неё, подсказывает, что её откроет.'),
        ('sky', 'Stars are earned by deeds, and each is spent once to light a star of one of three constellations. A constellation is lit in order, from its first star to its fifth, and each next star costs one more than the one before.\n\nStars to spend: **%s**.\n\nWhat stars are given for, and what each of them does, is in the chapter [[constellations]].',
         'Звёзды зарабатывают делами, и каждую тратят один раз, чтобы зажечь звезду одного из трёх созвездий. Созвездие зажигают по порядку, от первой звезды к пятой, и каждая следующая стоит на одну дороже предыдущей.\n\nЗвёзд в запасе: **%s**.\n\nЗа что дают звёзды и что делает каждая из них, написано в главе [[constellations]].')]:
    t(f'screen.{M}.book.{key}', en, ru)

# ---------------------------------------------------------------- the sections
bcat('basics', 'sonnik', 'First steps', 'Первые шаги',
     'Where it all begins: moths in the night, sleepy sand, the core of sleep and the headboard that turns a bed into a door. Read this section first.',
     'С чего всё начинается: мотыли в ночи, сонный песок, сердцевина сна и изголовье, которое делает из кровати дверь. Этот раздел стоит прочесть первым.')
bcat('sleep', 'dream_vial', 'Sleep and dreams', 'Сон и грёзы',
     'What your own dream is made of, how dreams are gathered and carried out, what happens to the body meanwhile, and what the morning brings.',
     'Из чего сделан твой собственный сон, как собирать и выносить грёзы, что тем временем происходит с телом и что приносит утро.')
bcat('tools', 'alarm_clock', 'Things of the bedside', 'Приборы спальни',
     'Everything that is set by the bed or carried in a pocket: to sleep where you like and as long as you like, to wake in time, and to put others to sleep.',
     'Всё, что ставят у кровати или носят в кармане: чтобы спать где хочешь и сколько хочешь, вовремя просыпаться и усыплять других.')
bcat('others', 'dream_spindle', "Other people's dreams", 'Чужие сны',
     'Creatures dream too, and so do villagers, places and the great ones of the world. How to get into those dreams, and what lies in them.',
     'Сны видят и звери, и жители, и постройки, и великие мира. Как попасть в эти сны и что в них лежит.')
bcat('craft', 'spinning_wheel', 'The craft', 'Ремесло',
     'What is made of dreams in the waking world: thread, moon water, essences, potions, the mobile over the bed and the needle.',
     'Что делают из грёз в яви: нить, лунную воду, эссенции, зелья, мобиль над кроватью и иглу.')
bcat('nightmares', 'nightmare_scrap', 'Nightmares', 'Кошмары',
     'A nightmare is not fought, it is solved. Each has a rule; this section tells how nightmares come, the nine rules, and what solving them gives.',
     'Кошмар не бьют, его разгадывают. У каждого своё правило; здесь написано, откуда кошмары берутся, каковы девять правил и что даёт разгадка.')
bcat('crypt', 'night_candle', 'The Black Crypt', 'Чёрная усыпальница',
     'The Sandman, three night candles, the crypt where light does not hold, and the Night Terror that sleeps under it.',
     'Песочник, три ночные свечи, усыпальница, в которой не держится свет, и Ночной кошмар, который спит под ней.')
bcat('plane', 'dream_glaze', 'The plane of dreams', 'План снов',
     'Beyond the edge of your dream lies a place all dreams share. Streams, islands, rifts, onirite, and everything a walker makes and carries there.',
     'За краем твоего сна лежит место, общее для всех снов. Потоки, острова, разломы, онирит и всё, что ходок там делает и носит с собой.')
bcat('folk', 'dream_firefly_spawn_egg', 'Who lives on the plane', 'Жители плана',
     'Fireflies, passers-by, sky whales, wandering nightmares, the Sandman with his orders, and the creatures that can be tamed.',
     'Светляки, прохожие, небесные киты, блуждающие кошмары, Песочник со своими заказами и существа, которых можно приручить.')
bcat('spots', 'waypost', 'Places of the plane', 'Места плана',
     'Islands that are more than islands: backwaters, lighthouses, shoals, reading rooms, mirror lakes, ruins, riddles, mazes, and the island beyond the Source.',
     'Острова, которые больше чем острова: заводи, маяки, отмели, читальни, зеркальные озёра, руины, загадки, лабиринты и остров за Истоком.')
bcat('nights', 'moon_glass', 'Nights of the plane', 'Ночи плана',
     'The plane has a calendar of its own. Some nights are not like others.',
     'У плана свой календарь. Некоторые ночи не похожи на остальные.')
bcat('onirite', 'mature_onirite', 'Onirite and the forge', 'Онирит и кузня',
     'The one stuff that is in the waking world and on the plane at once, and what is made of it: the twin chest, the setting, the globe, and the oniric forge with its properties.',
     'Единственное вещество, которое есть в яви и на плане сразу, и то, что из него делают: двойной ларец, оправа, шар и онирическая кузня с её свойствами.')
bcat('players', 'dream_key', 'Dreams of players', 'Сны игроков',
     'Coming into the dream of another player, what can be taken or left there, how a host defends themselves, and the ways a server may set all this.',
     'Как войти в сон другого игрока, что там можно взять или оставить, чем защищается хозяин и как всё это настраивает сервер.')
bcat('nest', 'eater_fang', "The Eater's nest", 'Гнездо Пожирателя',
     'The boss of the plane: the trail that leads to it, what it is owed, the way through its nest, the fight, and what it leaves.',
     'Босс плана: след, который к нему ведёт, что ему причитается, путь через гнездо, бой и то, что после него остаётся.')
bcat('weaver', 'dream_anchor', 'The Weaver', 'Ткач',
     'The last step of a dreamer and what it opens: the anchor of a dream, the rule of a seed, the Source, which has no end, and the loom on which a dream is made over.',
     'Последняя ступень сновидца и то, что она открывает: якорь сна, правило семени, Исток, у которого нет конца, и станок, на котором сон перестраивают.')
bcat('story', 'story_page', 'The First Dreamer', 'Первый сновидец',
     'Twelve pages of an old story, found one by one, and what is written on them.',
     'Двенадцать страниц старой истории, которые находят по одной, и то, что на них написано.')
bcat('stars', 'moon_compass', 'The constellations', 'Созвездия',
     'Stars earned by deeds and what they are spent on.', 'Звёзды, заработанные делами, и то, на что их тратят.')
