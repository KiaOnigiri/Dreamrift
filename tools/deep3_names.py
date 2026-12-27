# True names and a word in his ear. Run from deep_book.py after what things remember.
_log('deep_names', 'deep_tin', 'tin', 1)
_NAMED = [('Weapons', 'Оружие', ['sword', 'axe', 'bow', 'crossbow', 'trident', 'shield']), ('Tools', 'Инструменты', ['pickaxe', 'shovel', 'hoe', 'rod', 'device']), ('What is worn', 'То, что носят', ['helmet', 'chest', 'legs', 'boots', 'elytra'])]
_WHAT = {'sword': ('A sword', 'Меч'), 'axe': ('An axe', 'Топор'), 'bow': ('A bow', 'Лук'), 'crossbow': ('A crossbow', 'Арбалет'), 'trident': ('A trident', 'Трезубец'), 'shield': ('A shield', 'Щит'), 'pickaxe': ('A pickaxe', 'Кирка'), 'shovel': ('A shovel', 'Лопата'),
         'hoe': ('A hoe', 'Мотыга'), 'rod': ('A fishing rod', 'Удочка'), 'device': ('An instrument of dreams', 'Прибор для снов'), 'helmet': ('A helmet', 'Шлем'), 'chest': ('A chestplate', 'Нагрудник'), 'legs': ('Leggings', 'Поножи'), 'boots': ('Boots', 'Ботинки'),
         'elytra': ('Elytra', 'Элитры')}
_njava = open(os.path.join(ROOT, '..', 'java', 'com', 'windykindy49', 'dreamrift', 'deep', 'wakeful', 'Named.java'), encoding='utf-8').read(); _nn = dict((a, int(b)) for a, b in re.findall(r'([A-Z_]+) = (\d+)', _njava))
_WITH = {'sword': (_nn['KIN'], _nn['KIN_REACH']), 'pickaxe': (_nn['VEIN'],), 'shovel': (_nn['DEEP'],), 'hoe': (_nn['RIPENS'],), 'crossbow': (_nn['HOLDS'] // 20,), 'shield': (_nn['SHOVES'],), 'helmet': (_nn['SEES'],), 'elytra': (_nn['SOARS'],), 'rod': (_nn['SEVENTH'],)}


def _can(L, k, name):
    s = L[f'named.{M}.deep.{k}']
    for i, v in enumerate(_WITH.get(k, ())):
        s = s.replace(f'%{i + 1}$s', str(v)).replace('%s', str(v), 1)
    return f'**{name}.** {s.replace("%%", "%")}'


for _en, _ru, _ks in _NAMED:
    tx(f'## {_en}\n' + '\n\n'.join(_can(EN, k, _WHAT[k][0]) for k in _ks), f'## {_ru}\n' + '\n\n'.join(_can(RU, k, _WHAT[k][1]) for k in _ks))
spot(['deep_tin'])
