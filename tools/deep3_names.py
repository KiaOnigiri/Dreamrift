# True names and a word in his ear. Run from deep_book.py after what things remember.
_log('deep_names', 'deep_tin', 'What he says in his sleep', 'Что он говорит во сне', 'Put Insomnia to sleep', 'Усыпите Бессонницу', 'tin')
tx('''## 900 m
I laid my sword in his hand. He muttered something. It stood over the hand for a moment, and the sword heard it too.

## True names
As long as he sleeps soundly, his open hand can be asked. **Lay a woken thing with three memories in it** ([[deep_things]]): use it on the palm. It hovers there, he mutters, and out come letters. That is what the thing is called. Then it floats back to you.

The name goes by what it has lived through most. There are as many as there are memories, fifty-eight.

**With a name it does one thing more**, for you alone, and nothing else in the world does that thing. Which, goes by what sort of thing it is. Whoever does not want it just now crouches, where it is a tool.''',
   '''## 900 м
Мой меч лежит у него в ладони. Он что-то пробормотал. Слово постояло над ладонью, и меч его тоже услышал.

## Настоящие имена
Пока он спит крепко, у раскрытой ладони можно спросить. **Положи в неё разбуженную вещь с тремя воспоминаниями** ([[deep_things]]): примени её к ладони. Она повиснет над ней, он пробормочет, и из губ выйдут буквы. Так эту вещь и зовут. Потом она вернётся к тебе.

Имя идёт от того, что она прожила больше всего. Имён столько же, сколько воспоминаний, пятьдесят восемь.

**С именем она умеет ещё одно**, только для тебя, и больше ни одна вещь на свете этого не умеет. Что именно, зависит от того, что это за вещь. Инструменты, пока ты присел, работают как обычные.''')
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
spot(['deep_tin'], '''## A word in his ear
**The tin on a thread.** The thread goes down, farther than one can see, and the other end is with him. Hold it to your mouth, awake or asleep, and say what the world is to dream of:

- **the weather** for a day: clear, rain, thunder
- **the moon** for a night: full or new
- **a night on the plane**: falling stars or whales

He hears the same voice once in **seven days**. In between there is only breathing in it. What becomes of it is seen in the sky.

If it is lost, a new one is made of a tin and a string: four iron nuggets, an iron ingot and string.''',
     '''## Слово ему на ухо
**Жестянка на нитке.** Нитка уходит вниз, дальше, чем видно, и второй конец у него. Поднеси её ко рту, наяву или во сне, и скажи, что приснится миру:

- **погода** на день: ясно, дождь, гроза
- **луна** на ночь: полная или новая
- **ночь на плане**: звездопад или киты

Один и тот же голос он слышит раз в **семь дней**. В остальное время в ней только дыхание. Что из этого вышло, видно на небе.

Если она пропала, новую делают из четырёх железных самородков, железного слитка и нитки.''')
