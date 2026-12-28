# The dream book as a guide: its sections, its chapters, what opens each of them and what stands on their pages.
# Run from gen_data.py after the last lang*.py. The words of the book stand in tools/book/<language>/<section>.txt; which chapters there are is said in
# book_chapters.py, how their pages lie in book_pages.py. (The chapters beside the way bring their words with them: hotel_book.py and the like.)
import glob as _glob, re as _re

# A file of words is a row of blocks, each headed by a line '@@ name'; a line that begins '//' is not part of any. The names: section.basics.title and
# section.basics (what is said of a section); moth.title, moth.hint (what opens the chapter), moth (its first words), moth.1, moth.2 (its pages, in order),
# moth.caught_moth (the card of a thing that belongs to it).
_WORDS, _SAID = {}, set()
def _read_words():
    here = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'book')
    for lang in ('en', 'ru'):
        d = _WORDS[lang] = {}
        for f in sorted(_glob.glob(f'{here}/{lang}/*.txt')):
            body = '\n'.join(l for l in open(f, encoding='utf-8').read().split('\n') if not l.startswith('//'))
            for m in _re.finditer(r'^@@ (\S+)\n(.*?)(?=^@@ |\Z)', body, _re.S | _re.M):
                if m[1] in d:
                    sys.exit(f'book: {m[1]} stands twice in tools/book/{lang}')
                d[m[1]] = m[2].strip('\n')
    if set(_WORDS['en']) != set(_WORDS['ru']):
        sys.exit('book: the two languages do not say the same: ' + ' '.join(sorted(set(_WORDS['en']) ^ set(_WORDS['ru']))[:9]))
_read_words()
def _from_files(name, key):
    """Puts the words that stand under this name into the language files."""
    if name not in _WORDS['en']:
        sys.exit('book: no words for ' + name)
    _SAID.add(name)
    whole = lambda words: _re.sub(r'(?<!%)%(?!%)', '%%', words)      # the game reads every line as a pattern: a bare percent sign would spoil the whole page
    t(key, whole(_WORDS['en'][name]), whole(_WORDS['ru'][name]))
    return key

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

def bcat(cid, icon, en=None, ru=None, den=None, dru=None):
    BOOK_CATS.append({'id': cid, 'icon': _icon(icon)})
    if en is None:
        _from_files(f'section.{cid}.title', f'book.{M}.cat.{cid}')
        _from_files(f'section.{cid}', f'book.{M}.cat.{cid}.desc')
        return
    t(f'book.{M}.cat.{cid}', en, ru)
    t(f'book.{M}.cat.{cid}.desc', den, dru)

def bch(cid, cat, icon, hint_en=None, hint_ru=None, title=None, items=(), always=False, lead=True):
    """A chapter: its name, what opens it, the things that belong to it. Its first words, if it has any, are its first page."""
    if cid + '.title' in _WORDS['en']:
        _from_files(cid + '.title', f'sonnik.{M}.{cid}.title')
        if cid in _WORDS['en']:
            _from_files(cid, f'sonnik.{M}.{cid}.text')
        hint_en, hint_ru = (_WORDS[l].get(cid + '.hint', '') for l in ('en', 'ru'))
        _SAID.add(cid + '.hint')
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

def _key(en=None, ru=None, name=None):
    c = _cur[0]
    n = c.get('_n', 0) + 1
    c['_n'] = n
    k = f'book.{M}.{c["id"]}.{n}'
    if en is None:
        return _from_files(f'{c["id"]}.{name or n}', k)
    whole = lambda words: _re.sub(r'(?<!%)%(?!%)', '%%', words)
    t(k, whole(en), whole(ru))
    return k

def tx(en=None, ru=None):
    """A page of words. '## ' begins a heading, '**' goes round bold words, [[chapter]] is a way to that chapter."""
    _cur[0]['pages'].append({'t': 'text', 'k': _key(en, ru)})

def _part(p):
    return None if p is None else p

# Recipes and things a chapter says nothing of till another chapter is open: whoever has the one nail need not hear yet of whom the others are made after
WAITS_FOR = {}

def _recipe_page(name, en=None, ru=None):
    j = _RECIPES.get(name)
    if j is None:
        sys.exit('book: no such recipe ' + name)
    page = {'k': _key() if en is True else _key(en, ru) if en else ''}
    if name in WAITS_FOR:
        page['if'] = WAITS_FOR[name]
    if j['type'] in ('minecraft:crafting_shaped', f'{M}:keeps_trophy'):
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
    """A page with a recipe on it (crafting or one of the stations), by the name of its file, and words under it if any (True: those of the files of words)."""
    c = _cur[0]
    c['pages'].append(_recipe_page(name, en, ru))
    c.setdefault('_shown', set()).add(name)

def spot(items, en=None, ru=None, name=None):
    """A page with things shown large and words under them."""
    _cur[0]['pages'].append({'t': 'item', 'items': [_icon(i) for i in items], 'k': _key(en, ru, name), **({'if': WAITS_FOR[name]} if name in WAITS_FOR else {})})

def mob(entity, en=None, ru=None, scale=30, variant=-1):
    """A page with a creature on it."""
    p = {'t': 'mob', 'e': entity if ':' in entity else f'{M}:{entity}', 's': scale, 'k': _key(en, ru)}
    if variant >= 0:
        p['v'] = variant
    _cur[0]['pages'].append(p)

# What a thing does and where it comes from is said in the book and not under the thing's name, as the game itself has it: on a card at the end of the thing's
# chapter. The words of the cards stand in the files of words; the chapters beside the way write them beside the things' names (…hint and where.… in their
# lists of words), and are taken out of the language file here.
def _things():
    """The cards; returns how many."""
    home = {}
    for c in BOOK_CH:
        for i in c['items']:
            if i.startswith(M + ':'):
                home.setdefault(i.split(':')[1], c)
    cards = {}
    for name in _WORDS['en']:
        cid, _, thing = name.partition('.')
        if cid in BOOK_BY and thing and not thing.isdigit() and thing not in ('title', 'hint'):
            cards[thing] = BOOK_BY[cid]
    beside = {k.split('.')[2] for k in EN if _re.fullmatch(rf'(item|block)\.{M}\.[a-z_0-9]+(\.written)?\.hint', k) or _re.fullmatch(rf'where\.{M}\.[a-z_0-9]+', k)}
    for name in sorted(set(cards) | beside):
        if name in cards:
            if name in beside:
                sys.exit('book: a thing is spoken of in two places: ' + name)
            _cur[0] = cards[name]
            spot([name], name=name)
            continue
        what = []
        for k in (f'item.{M}.{name}.hint', f'block.{M}.{name}.hint', f'item.{M}.{name}.written.hint'):
            if k in EN:
                what.append((EN.pop(k), RU.pop(k)))
        if any('%' in a + b for a, b in what):
            sys.exit('book: the words of a thing have a number left out: ' + name)
        if f'where.{M}.{name}' in EN:
            what.append((EN.pop(f'where.{M}.{name}'), RU.pop(f'where.{M}.{name}')))
        if name not in home:
            sys.exit('book: a thing with words and no chapter: ' + name)
        _cur[0] = home[name]
        spot([name], '\n\n'.join(w[0] for w in what), '\n\n'.join(w[1] for w in what))
    return len(set(cards) | beside)

def book_finish():
    """Recipes of a chapter's things that no page shows yet are put at its end, then the cards of its things; then everything is checked and written."""
    entries = _re.search(r'ENTRIES = List\.of\((.*?)\);', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift',
                                                                  'core', 'Sonnik.java'), encoding='utf-8').read(), _re.S).group(1)
    entries = _re.findall(r'"([a-z_0-9]+)"', entries)
    # (some words wait for what is no chapter: Sonnik.PARTS)
    parts = _re.findall(r'"([a-z_0-9]+)"', _re.search(r'PARTS = List\.of\((.*?)\);', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49',
                                                                                              'dreamrift', 'core', 'Sonnik.java'), encoding='utf-8').read(), _re.S).group(1))
    for c in BOOK_CH:
        made = {name for name, j in _RECIPES.items() if isinstance(j.get('result'), dict) and j['result'].get('item') in c['items']}
        for name in sorted(made - c.get('_shown', set())):
            j = _RECIPES[name]
            if j['type'] in ('minecraft:crafting_shaped', f'{M}:keeps_trophy', 'minecraft:crafting_shapeless', f'{M}:station'):
                _cur[0] = c
                c['pages'].append(_recipe_page(name))
        if not c['pages']:
            sys.exit('book: an empty chapter: ' + c['id'])
    cards = _things()
    idle = set(_WORDS['en']) - _SAID
    if idle:
        sys.exit('book: words nobody reads: ' + ' '.join(sorted(idle)[:9]))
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
    # a paragraph headed '?chapter ' waits till that chapter is open, one headed '?!chapter ' stands till then: they must be chapters there are
    for c in BOOK_CH:
        waits = set()
        for p in c['pages']:
            if 'if' in p:
                if p['if'] not in entries + parts:
                    sys.exit(f'book: {c["id"]} waits for a chapter that never opens: {p["if"]}')
                waits.add(p['if'])
            for d in (EN, RU):
                for no, g in _re.findall(r'^\?(!?)([a-z_0-9]+) ', d.get(p.get('k', ''), ''), _re.M):
                    if g not in entries + parts:
                        sys.exit(f'book: {c["id"]} waits for a chapter that never opens: {g}')
                    if not no:
                        waits.add(g)
        if waits:
            c['grows'] = sorted(waits)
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
        ('intro', 'A chapter opens when you meet what it is about: take a thing in your hand, do a deed, come to a place. Until then **? ? ?** stands in its stead, and the book will not say more than it has to.\n\nPoint at a closed chapter, and it will hint at what it is waiting for.',
         'Глава открывается, когда встретишь то, о чём она: возьмёшь вещь в руки, сделаешь дело, придёшь на место. До тех пор на её месте стоит **? ? ?**, и лишнего книга не скажет.\n\nНаведи на закрытую главу, и она намекнёт, чего ждёт.'),
        ('sky', 'Stars are given for deeds, and each is spent once. A constellation is lit in order, from its first star to its fifth, and each next star costs one more.\n\nStars to spend: **%s**.',
         'Звёзды дают за дела, и каждую тратят один раз. Созвездие зажигают по порядку, от первой звезды к пятой, и каждая следующая дороже на одну.\n\nЗвёзд в запасе: **%s**.')]:
    t(f'screen.{M}.book.{key}', en, ru)

# ---------------------------------------------------------------- the sections
for _c, _i in [('basics', 'sonnik'), ('sleep', 'dream_vial'), ('tools', 'alarm_clock'), ('others', 'dream_spindle'), ('craft', 'spinning_wheel'), ('nightmares', 'nightmare_scrap'),
             ('crypt', 'night_candle'), ('plane', 'dream_glaze'), ('folk', 'dream_firefly_spawn_egg'), ('spots', 'waypost'), ('nights', 'moon_glass'), ('onirite', 'mature_onirite'),
             ('players', 'dream_key'), ('nest', 'eater_fang'), ('weaver', 'dream_anchor'), ('story', 'story_page'), ('stars', 'moon_compass')]:
    bcat(_c, _i)
