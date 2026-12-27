# «Deep Sleep»: the section of the dream book about what lies under the plane. It is kept as a ship's log: each chapter begins with an entry made on the spot, at
# such and such a depth, and after it stands what was found out. A chapter written down with memory failing has holes in it (DeepLog.java); it is made whole by
# coming upon the same with a clear head. Every number was read off the code. Run from gen_data.py after the other book_*.py, before book_finish().
bcat('deep', 'deep_buoy', 'Deep Sleep', 'Глубокий сон',
     'Under the plane of dreams lies water, and in it everything that has been forgotten. This part of the book is kept like a ship\'s log: entry after entry, as you go down. What was seen is written down, and what was written down with memory already failing has holes in it.\n\nNone of it is needed to reach the Eater and to go beyond. But whoever has been there sees further in every dream, falls softer, and knows the way.',
     'Под планом снов лежит вода, и в ней всё, что забыто. Эта часть книги ведётся как судовой журнал: запись за записью, по мере спуска. Что увидено, то и записано, а что записано, когда память уже уходила, то с пробелами.\n\nЧтобы дойти до Пожирателя и дальше, ничего из этого не нужно. Но кто здесь побывал, тот в любом сне видит дальше, падает мягче и знает дорогу.')
import re
BOOK_CATS[-1]['apart'] = True
_deep = lambda names: ['deep_' + n for n in names.split()]


def _log(cid, icon, en, ru, hint_en, hint_ru, items=''):
    t(f'sonnik.{M}.{cid}.title', en, ru)
    bch(cid, 'deep', icon, hint_en, hint_ru, None, _deep(items))


# ================================================================ the way there
_log('deep_stream', 'dream_glaze', 'The stream that runs down', 'Рукав, что течёт вниз',
     'Defeat the Eater of Dreams, then visit the streams near the middle of the plane', 'Победите Пожирателя снов, затем пройдите вдоль потоков у середины плана снов')
tx('''## Lower reaches of the plane
A stream has turned off to the west and runs down, step after step. It was not there before. From below comes warm water, and something else that was once known by name.

## Where it is
After the first victory over the Eater of Dreams ([[eater]]) an arm leaves a stream in the lower reaches, not far from the middle of the plane. It goes west, level for a few steps and then a step down at each, and ends in the mist. Near it you hear water falling.

For whoever has not beaten the Eater there is only a stream there.

**Nothing begins by itself.** The way down is open and waits, one night or a hundred. You have to walk it to the end yourself.''',
   '''## Низовья плана
Поток отвернул на запад и пошёл вниз, ступень за ступенью. Раньше его тут не было. Снизу тянет тёплой водой и ещё чем-то, что когда-то называлось по имени.

## Где он
После первой победы над Пожирателем снов ([[eater]]) от потока в низовьях, недалеко от середины плана, отходит рукав. Он идёт на запад: сначала ровно, потом по ступени на каждый шаг, и кончается во мгле. Рядом с ним слышно, как падает вода.

Для того, кто Пожирателя ещё не победил, там только поток.

**Ничего не начинается само.** Дорога вниз открыта и ждёт, хоть ночь, хоть сто. Пройти её до конца надо своими ногами.''')
tx('''## Down
At the last step a haze closes. When it parts you stand on a stair of light over a pier, still asleep. The pier is yours, and so is the ocean under it.

**Together.** Whoever steps off within ten seconds of you comes out on the same pier. There is room for four; the fifth, and whoever is late, comes out on a pier of their own.

**After the first time** an arm like this one leaves the stream by your own rift too, if there is room for it within 150 blocks.

## Up
The same stair leads back onto the plane, to the end of the arm.

Or wake up. That can be done wherever there is air: on the pier, in the bell, under a dome, in a house of the Street. **Out in the water you do not remember how one wakes.** A bed under a dome or in a house wakes you as well.

What you have gathered comes with you.''',
   '''## Вниз
На последней ступени сомкнётся дымка. Когда она разойдётся, ты будешь стоять на лестнице из света над причалом, и сон не прервётся. Причал твой, и океан под ним тоже.

**Вместе.** Кто сойдёт следом не позже чем через десять секунд, выйдет на тот же причал. Места на четверых; пятый и опоздавший выйдут каждый на свой.

**После первого раза** такой же рукав отходит и от потока у твоего разлома, если для него найдётся место в 150 блоках.

## Вверх
Та же лестница ведёт обратно на план, к концу рукава.

Или проснись. Это можно везде, где есть воздух: на причале, в колоколе, под куполом, в доме на Улице. **В открытой воде не вспомнить, как просыпаются.** Кровать под куполом или в доме тоже будит.

Всё собранное уходит с тобой.''')

_log('deep_ferry', 'deep_her_umbrella', 'The Ferrywoman', 'Паромщица', 'Talk to the Ferrywoman on the pier and let her finish', 'Поговорите с Паромщицей на причале и дослушайте её', 'net')
mob('deep_ferrywoman', '''## Pier
A yellow oilskin, though it never rains here. She knits a net and talks to it, and picks out of it names that got caught.''',
    '''## Причал
Жёлтый дождевик, хотя дождя здесь не бывает. Вяжет сеть, разговаривает с ней и вынимает из неё застрявшие имена.''', 30)
tx('''## Do not interrupt
Speak to her, and she begins. The words hang over her, line after line; nothing has to be pressed. **Spoken to while she is telling, she loses the thread and begins from the beginning.**

When she has been heard out the first time she gives you a **camera** and an **album** ([[deep_photos]]). After that she speaks when there is something to say: about an umbrella, about the Street, about a whale. When there is not, she shows her bench.

On the left of it is what she can rivet to the bell ([[deep_bell]]), on the right what she trades. She takes it straight out of your pockets.''',
   '''## Не перебивать
Обратись к ней, и она начнёт. Слова висят над ней, строка за строкой, нажимать ничего не нужно. **Если обратиться к ней посреди рассказа, она собьётся и начнёт сначала.**

Когда дослушаешь её в первый раз, она отдаст **фотоаппарат** и **альбом** ([[deep_photos]]). Потом она заговаривает, когда есть о чём: о зонте, об Улице, о ките. Когда говорить не о чем, она показывает свою скамью.

Слева на скамье то, что она может приклепать к колоколу ([[deep_bell]]), справа то, на что меняет. Берёт она прямо из твоих карманов.''')
tx('''## What she trades
- a lost umbrella: **2 brass ingots**
- a tin fish: **a pearl of memory**
- 2 unsent letters: **2 brass tags**
- 4 brass scrap: **a brass ingot**
- a brass ingot: **2 anchor chains**
- 2 ingots and a pearl: **a buoy**
- 2 ingots and a letter: **a letter net**
- 4 ingots and 3 pearls: **a folded dome**
- 2 ingots and 4 deep grass: **2 folded passages**
- 2 pearls: **4 bottles o' enchanting**
- 4 pearls and 2 letters: **a camera**, should yours be lost''',
   '''## На что она меняет
- потерянный зонт: **2 латунных слитка**
- жестяная рыбка: **жемчужина памяти**
- 2 неотправленных письма: **2 латунные бирки**
- 4 латунного лома: **латунный слиток**
- латунный слиток: **2 якорные цепи**
- 2 слитка и жемчужина: **буй**
- 2 слитка и письмо: **сачок для букв**
- 4 слитка и 3 жемчужины: **сложенный купол**
- 2 слитка и 4 глубинные травы: **2 сложенных перехода**
- 2 жемчужины: **4 пузырька опыта**
- 4 жемчужины и 2 письма: **фотоаппарат**, если твой пропал''')

# ================================================================ the bell
_log('deep_bell', 'deep_porthole', 'The diving bell', 'Водолазный колокол', 'Sit down in the diving bell at the pier', 'Сядьте в водолазный колокол у причала', 'buoy')
tx('''## 12 m
The chain creaks. The last light of the pier has gone up out of the porthole, and what lies below can be seen in it already. We go slowly. There is nowhere to hurry to here.

## At the levers
Whoever sits down first has the levers. There are four seats.

**Forward** takes the bell where you look, down the chain or up it, and **back** the other way.

**Hold the jump**, and it goes home by itself: from any depth, in less than a minute, with all you have gathered.

**Crouch** to get out, at any depth. **The key of your pockets** opens the panel of the bell: the shelf with photographs, and the buoys.

In the bell it is dry, memory comes back, and nobody who lives down there comes in.''',
   '''## 12 м
Цепь скрипит. Последний свет причала ушёл из иллюминатора вверх, а внизу в нём уже видно то, что там лежит. Идём медленно. Торопиться здесь некуда.

## У рычагов
Рычаги у того, кто сел первым. Мест четыре.

**Вперёд** ведёт колокол туда, куда смотришь, по цепи вниз или вверх, **назад** обратно.

**Держи прыжок**, и он сам пойдёт домой: с любой глубины, меньше чем за минуту, со всем собранным.

**Присядь**, чтобы выйти, на любой глубине. **Клавиша карманов** открывает панель колокола: полку со снимками и буи.

В колоколе сухо, память возвращается, и никто из тех, кто живёт внизу, внутрь не заходит.''')
tx('''## What can be riveted to it
As it was made it bears 150 blocks. The rest is up to the ferrywoman ([[deep_ferry]]).

**Hull for 300 m**: 6 ingots, 3 pearls. The bell goes to 300. She takes it on when she has her umbrella back ([[deep_twilight]]).

**Hull for 600 m**: 12 ingots, 6 pearls, 4 anchor chains. The bell goes to 600. After a diver has been given back a name ([[deep_street]]).

**Hull for 900 m**: 16 ingots, 8 pearls, 3 anchor shackles. After her dream is back where it belongs ([[deep_anchors]]). With it the bell goes to the very end of the chain.

**Lantern**: 3 ingots, 2 pearls. Shines 24 blocks to where the one sitting on the right of the levers looks, or, if that seat is empty, the one at the levers. Scissorfish are afraid of it. The use key puts it out and lights it.

**Screw**: 5 ingots, 2 pearls, after the umbrella. The bell leaves the chain, up to 96 blocks aside. Look level and go forward.

**Arm**: 6 ingots, 2 anchor chains, after the name. Look at a thing within 10 blocks and press the use key: it takes it, and what lies under it, and what is in a chest. It belongs to whoever sits on the left.

**Harpoon**: 8 ingots, 6 anchor chains, after the whale has sung. The attack key fires it, 32 blocks. It holds a large creature for ten seconds, and draws small ones and dreams to the bell; pressed again, it lets go. It belongs to whoever sits behind the levers.

**Echo sounder**: 8 ingots, 4 pearls, 2 shackles, after the dream. Every four seconds it draws upon the glass who is within 48 blocks, and the big finds. The switch is on the board.

**Shelf**: 2 ingots, 3 letters, after the umbrella. Six photographs instead of three.

These are yours and not the bell's: sit down in the bell of a friend, and it has them too.''',
   '''## Что к нему можно приклепать
Таким, какой он есть, он выдерживает 150 блоков. Остальное за Паромщицей ([[deep_ferry]]).

**Корпус на 300 м**: 6 слитков, 3 жемчужины. Колокол пойдёт до 300. Она возьмётся за него, когда получит назад свой зонт ([[deep_twilight]]).

**Корпус на 600 м**: 12 слитков, 6 жемчужин, 4 якорные цепи. Колокол пойдёт до 600. После того, как водолазу вернули имя ([[deep_street]]).

**Корпус на 900 м**: 16 слитков, 8 жемчужин, 3 якорные скобы. После того, как её сон вернулся на место ([[deep_anchors]]). С ним колокол идёт до самого конца цепи.

**Фонарь**: 3 слитка, 2 жемчужины. Светит на 24 блока туда, куда смотрит сидящий справа от рычагов, а если там никого, то тот, кто у рычагов. Рыбы-закройщики его боятся. Клавиша использования гасит и зажигает его.

**Винт**: 5 слитков, 2 жемчужины, после зонта. Колокол уходит в сторону от цепи, до 96 блоков. Смотри прямо и иди вперёд.

**Рука**: 6 слитков, 2 якорные цепи, после имени. Посмотри на вещь не дальше 10 блоков и нажми клавишу использования: рука возьмёт её, и то, что лежит под ней, и то, что лежит в сундуке. Рукой правит сидящий слева.

**Гарпун**: 8 слитков, 6 якорных цепей, после песни кита. Выстрел клавишей атаки, на 32 блока. Крупного держит десять секунд, мелких и сны тянет к колоколу; нажмёшь ещё раз, отпустит. Гарпуном правит тот, кто сидит позади рычагов.

**Эхолот**: 8 слитков, 4 жемчужины, 2 скобы, после сна. Раз в четыре секунды рисует на стекле всех, кто есть в 48 блоках, и большие находки. Выключатель на доске.

**Полка**: 2 слитка, 3 письма, после зонта. Шесть снимков вместо трёх.

Всё это твоё, а не колокола: сядешь в колокол товарища, и оно будет и там.''')
tx('''## Buoys
A buoy set down in the water marks its layer. While the bell hangs at the pier, the one at the levers can begin from there: the depths stand on the board. One buoy to a layer; a new one takes the place of the old. Taken up, it is forgotten. The water rocks it, and it rings: by that you find it.

## Left below
There is one bell to an ocean. If you came up without it, never mind: once there is nobody in the water any more, the ferrywoman winds it up.

## The last of the chain
At 900 the chain ends. Somebody holds it ([[deep_sleeper]]).''',
   '''## Буи
Буй, поставленный в воде, отмечает слой. Пока колокол висит у причала, тот, кто у рычагов, может начать спуск прямо оттуда: глубины стоят на доске. На слой один буй, новый занимает место старого. Снятый забывается. Вода его качает, и он позванивает: по звону его и находят.

## Остался внизу
Колокол на весь океан один. Если ты поднялся без него, не беда: когда в воде никого не останется, Паромщица сама вытянет его наверх.

## Конец цепи
На 900 цепь кончается. Её кто-то держит ([[deep_sleeper]]).''')

# ================================================================ memory
_log('deep_memory', 'deep_pearl', 'The water takes memory', 'Вода берёт память', 'Forget something in the water or take a pearl out of a memory clam', 'Забудьте что-нибудь в воде или достаньте жемчужину из моллюска памяти', 'pearl clam')
tx('''## 84 m
The label on the chest cannot be read. The letters are there, the word is not. How many are there in this heap? Several.

In this water you can breathe for as long as you like. You pay with memory.

## How much
Every minute in the open water takes **8%** in the Twilight, **13%** on the Street, **19%** in the Graveyard. Each piece of the diving suit ([[deep_street]]) takes an eighth off that; all four halve it.

## What goes
**Below 80%, names**: those of things, those on signs, those over heads.
**Below 60%, numbers**: how many there are of a thing, and how worn it is.
**Below 45%, colours**: the world turns grey and blue.
**Below 30%, faces**.
**Below 15%, you yourself**: no hearts, no hunger, in your hand only the outline of a thing, and in the pane of the bell somebody else.
**With the last of it, the way**: up and down change places, and you wake.

**Nothing happens to your things.** It only looks like that, and it passes with the water.''',
   '''## 84 м
Подпись на сундуке не читается. Буквы есть, а слова нет. Сколько в этой кучке? Несколько.

Дышать этой водой можно сколько угодно. Платишь памятью.

## Сколько
Каждая минута в открытой воде берёт **8%** в Сумерках, **13%** на Улице, **19%** на Кладбище. Каждая часть водолазного костюма ([[deep_street]]) убавляет это на восьмую, все четыре вдвое.

## Что уходит
**Ниже 80% имена**: вещей, на табличках, над головами.
**Ниже 60% числа**: сколько в стопке и насколько вещь изношена.
**Ниже 45% цвета**: мир сереет и синеет.
**Ниже 30% лица**.
**Ниже 15% ты сам**: ни сердец, ни голода, в руке только очертание вещи, а в стекле колокола кто-то чужой.
**С последней каплей дорога**: верх и низ меняются местами, и ты просыпаешься.

**С вещами ничего не происходит.** Это только так видится, и проходит вместе с водой.''')
tx('''## How it comes back
- in the bell, under a dome, over the water: **60%** in a minute
- a pearl of memory crushed in the hand: **25%**
- a look at a photograph in the open water: **10%**
- near the whale that sings: **40%** in a minute ([[deep_whales]])
- a whale shell blown nearby: **40%** ([[deep_gifts]])
- the last note of the tune on the Street: **25%** ([[deep_street]])
- in the golden water at the very bottom: **12%** in a minute ([[deep_sleeper]])

In a house of the Street the water takes nothing, but nothing comes back there either.

**A friend.** While somebody who still sees colours is within 12 blocks of you, yours hold out down to 30%.

**A photograph** keeps what is on it ([[deep_photos]]).

## What stays on the bottom
If the water takes the last of it, or you are killed there, all that was gathered is tied in a **bundle** and lies on the bottom of that layer, calling now and then, two notes, softly. For you it burns like a spark, and you see it from some ninety blocks away. It waits through your next three descents, then it is gone. The camera, the album, the suit and whatever you came with stay on you.''',
   '''## Как она возвращается
- в колоколе, под куполом, над водой: **60%** в минуту
- жемчужина памяти, раздавленная в руке: **25%**
- взгляд на снимок в открытой воде: **10%**
- рядом с китом, который поёт: **40%** в минуту ([[deep_whales]])
- раковина кита, в которую подули рядом: **40%** ([[deep_gifts]])
- последняя нота той мелодии, что играют на Улице: **25%** ([[deep_street]])
- в золотой воде на самом дне: **12%** в минуту ([[deep_sleeper]])

В доме на Улице вода ничего не берёт, но и вернуть там нечему.

**Товарищ.** Пока в 12 блоках от тебя есть кто-то, кто ещё видит цвета, твои держатся до 30%.

**Снимок** хранит то, что на нём ([[deep_photos]]).

## Что остаётся на дне
Если вода взяла последнее или тебя там убили, всё собранное ложится **узлом** на дно того слоя и время от времени зовёт, негромко, на две ноты. Для тебя он горит искрой, и видно её блоков за девяносто. Он пролежит три твоих следующих спуска, потом пропадёт. Фотоаппарат, альбом, костюм и всё, с чем ты пришёл, остаётся при тебе.''')
spot(['deep_pearl', 'deep_clam'], '''**Pearls** lie in memory clams, mostly in the meadows of the Twilight. A clam opens now and then by itself and stands open for ten seconds or longer. Knock on it: one time in four it opens for a moment. Take the pearl and take your hand away, it shuts hard. In time another grows.

Clams can be taken home. Awake they open and shut too.''',
     '''**Жемчужины** лежат в моллюсках памяти, больше всего их на лугах Сумерек. Время от времени моллюск открывается сам и стоит открытым секунд десять или дольше. Постучи: один раз из четырёх он откроется на минутку. Бери жемчужину и убирай руку, захлопывается он больно. Со временем вырастет другая.

Моллюска можно унести домой. Наяву он тоже открывается и закрывается.''')
tx('''## If it hinders you
Whatever forgetting does to the screen can be left out, one thing at a time: names, numbers, colours, faces, yourself, the view turning over, the haze and the bubbles. The file is **config/dreamrift-deep.json**, each player has their own. Memory runs out all the same.

An operator can turn the whole chapter off: **/dreamrift deep off**.''',
   '''## Если это мешает
Всё, что забывание делает с экраном, можно отключить по отдельности: имена, числа, цвета, лица, тебя самого, переворот вида, дымку и пузыри. Файл **config/dreamrift-deep.json**, у каждого игрока свой. Память кончается всё равно.

Оператор отключает главу целиком: **/dreamrift deep off**.''')

# ================================================================ photographs
_log('deep_photos', 'deep_camera', 'Photographs', 'Снимки', 'Let the Ferrywoman finish, or take a photograph', 'Дослушайте Паромщицу или сделайте снимок', 'camera photo album frame photo_table')
spot(['deep_camera'], '''## Pier
She said: take what you would be sorry to forget. Taken: the dog by the gate. That is one thing the water will not get.

Hold the camera to your eye and let go. A click, and the photograph is in your hand. No film is needed, and it works awake and asleep alike. On its back stands who took it, on what day, where, who is in it, and what it keeps.''',
     '''## Причал
Она сказала: снимай то, что жалко забыть. Снято: собака у калитки. Уж этого вода не получит.

Поднеси фотоаппарат к глазу и отпусти. Щелчок, и снимок у тебя в руке. Плёнки не нужно, работает он и наяву, и во сне. На обороте стоит, кто снимал, в какой день, где, кто на снимке и что он хранит.''')
tx('''## What a photograph keeps
**Names**: a sign, a lectern, three bookshelves, somebody's letter.
**Numbers**: a chest, a barrel, anything that things lie in.
**Colours**: four different ones at once, of wool, carpets, terracotta, candles, stained glass, beds, flowers.
**Faces**: a friend, or a pet of yours.
**The way home**: your own bed.

One photograph can keep several of them at once. Your own bed is the dearest: memory can run out to nothing, but what you gathered comes with you.

## The shelf
It keeps them while it stands on **the shelf of the bell** ([[deep_bell]]). The shelf is each diver's own, with room for three, or six. While names are on it, names do not go, however little memory is left.

**In the open water a photograph fades**, all of those on the shelf at once: in ten minutes it is white. In the bell and under a dome it does not. By your next descent it has come out again.''',
   '''## Что хранит снимок
**Имена**: табличка, кафедра, три книжные полки, чьё-то письмо.
**Числа**: сундук, бочка, всё, в чём лежат вещи.
**Цвета**: четыре разных сразу, из шерсти, ковров, терракоты, свечей, цветного стекла, кроватей, цветов.
**Лица**: товарищ или твой питомец.
**Дорогу домой**: твоя собственная кровать.

Один снимок может хранить сразу несколько. Дороже всех твоя кровать: пусть память уйдёт до дна, но всё собранное вернётся с тобой.

## Полка
Хранит он, пока стоит на **полке колокола** ([[deep_bell]]). Полка у каждого водолаза своя, места на ней три или шесть. Пока на ней есть имена, имена не уйдут, сколько бы памяти ни осталось.

**В открытой воде снимок выцветает**, все, что на полке, разом: через десять минут он белый. В колоколе и под куполом нет. К следующему спуску он проявится снова.''')
spot(['deep_album', 'deep_frame', 'deep_photo_table'], '''**A look.** Out in the water look at a photograph in your hand: a tenth of your memory comes back, and the photograph fades by a third.

**The album** holds 32. Lay them in and take them out with the right button, as with a bundle. **A frame** hangs on any wall. **On the photographer's table** lay a photograph in the tray: a pearl of memory brings a faded one out again, a sheet of paper gives a second one like it.

The world keeps 64 loose photographs of each photographer, the last ones, and 256 more that hang in frames, lie in albums or have stood on the shelf.''',
     '''**Взгляд.** В воде посмотри на снимок в руке: вернётся десятая часть памяти, а снимок выцветет на треть.

**В альбоме** помещается 32. Вкладывай и вынимай их правой кнопкой, как из мешка. **Рамка** вешается на любую стену. **На столе фотографа** положи снимок в кювету: жемчужина памяти проявит выцветший, лист бумаги даст второй такой же.

Мир хранит 64 последних снимка каждого фотографа и ещё 256 тех, что висят в рамках, лежат в альбомах или стояли на полке.''')
tx('''## One too many
On a photograph taken in a dream there is sometimes somebody who was not there. About one in six. He stands some way off and looks into the lens. Nothing comes of it. I have looked at the place since: there is nobody.''',
   '''## Лишний
На снимке, сделанном во сне, иногда стоит кто-то, кого там не было. Примерно на каждом шестом. Стоит поодаль и смотрит в объектив. Ничего от этого не случается. Место проверено: никого.''')

# ================================================================ gifts
_log('deep_gifts', 'deep_whale_shell', 'Gifts of the deep', 'Дары глубины', 'Receive the gift of any layer', 'Получите дар любого слоя', 'whale_shell')
tx('''## In the margin
Up there it is as dark as ever, and yet one sees further.

In each layer there is one thing to be done. Whoever has done it has the gift of that layer for good, and a tenth more memory with it.

**The Twilight.** Bring the ferrywoman her umbrella ([[deep_twilight]]). In water and in the dark you see twice as far, in this ocean and in every dream.

**The Street.** Give a diver a name ([[deep_street]]). Once in a dream you can recall the way out: press **J** (it can be set otherwise). For a minute a trail of lights runs ahead of you: on the plane to your own rift, in your own dream to the bed, in the deep to the bell.

**The Graveyard.** Wake the song of the whale ([[deep_whales]]). In dreams you fall slowly. Crouch, and you fall as you used to.

**The Forest of Anchors.** Bring a dream back to its anchor ([[deep_anchors]]). Asleep, you are pushed half as far.

**The Silence.** Pick up the receiver and hear it out ([[deep_silence]]). Asleep and crouching, you are noticed by nightmares only from a fifth of the distance.

**The sea under the sea.** See the train off ([[deep_white]]). If you die in a dream, one thing stays yours: something you have gathered in the deep, or what one vial took in this sleep. Which, you say when you are awake. What cannot pass into the day waits for you in your next dream.

**The Sleeper.** Put to sleep the one who will not let him ([[deep_insomnia]]). He listens to you ([[deep_names]]).''',
   '''## На полях
Наверху темно, как было, а видно дальше.

В каждом слое нужно сделать что-то одно. Кто сделал, у того дар этого слоя остаётся насовсем, и памяти становится на десятую больше.

**Сумерки.** Верни Паромщице зонт ([[deep_twilight]]). В воде и в темноте видно вдвое дальше, и в этом океане, и в любом сне.

**Улица.** Дай водолазу имя ([[deep_street]]). Раз за сон можно вспомнить дорогу к выходу: нажми **J** (клавишу можно сменить). Минуту впереди тебя бежит след из огоньков: на плане к твоему разлому, в своём сне к кровати, в глубине к колоколу.

**Кладбище.** Разбуди песню кита ([[deep_whales]]). Во сне ты падаешь медленно. Присядешь, и будешь падать как раньше.

**Лес якорей.** Верни сон к его якорю ([[deep_anchors]]). Во сне тебя отталкивают вдвое слабее.

**Безмолвие.** Сними трубку и дослушай ([[deep_silence]]). Когда крадёшься во сне, кошмары замечают тебя впятеро ближе, чем раньше.

**Море под морем.** Проводи поезд ([[deep_white]]). Если погибнешь во сне, что-то одно останется твоим: вещь, собранная в глубине, или то, что набрал за этот сон один фиал. Что именно, скажешь, когда проснёшься. Что в явь не проходит, дождётся тебя в следующем сне.

**Спящий.** Усыпи ту, что не даёт ему спать ([[deep_insomnia]]). Он прислушается к тебе ([[deep_names]]).''')
spot(['deep_whale_shell'], '''## What comes along into the day
**The whale shell.** Blow into it once a day. For all within 12 blocks Weariness, slowness and weakness are over, four hearts come back at once and wounds go on closing for eight seconds. It is given to all who stood by when the whale began to sing.

The camera and the album work awake. So does the diving suit ([[deep_street]]), and an umbrella from the bottom of the sea lets you down softly from any roof ([[deep_twilight]]).''',
     '''## Что уходит с тобой в явь
**Китовая раковина.** Раз в день подуй в неё. У всех в 12 блоках проходят Разбитость, замедление и слабость, сразу возвращаются четыре сердца, и ещё восемь секунд затягиваются раны. Её получает каждый, кто стоял рядом, когда кит запел.

Фотоаппарат и альбом работают наяву. Костюм водолаза ([[deep_street]]) тоже, а зонт со дна мягко спустит с любой крыши ([[deep_twilight]]).''')

# ================================================================ the first layer
_log('deep_twilight', 'deep_grass', '0-150: the Twilight', '0-150: Сумерки', 'Leave the bell at a depth of up to 150 blocks', 'Выйдите из колокола на глубине до 150 блоков',
     'grass umbrella her_umbrella letter toy ribbon')
tx('''## 40 m
It is light and warm, as under a blanket in the morning. The streams of the plane burn overhead now, on the other side of the water. The meadows go in waves, though there is no current.

Swim out of the bell: you breathe here, and nothing pulls you down. Mind your memory ([[deep_memory]]).

## What lies here
In the meadows and on the hanging islands lies what people have mislaid: **umbrellas**, **letters** that were never sent, **tin fish** with a key in the side. Take them with your hand. To the west of the chain, 70 to 90 blocks off, lies a **wreck**. There is still air in its stern, and a chest.

**Things too big for hands**, three in every layer: a figurehead, a ship's bell, a wheel, a clock from somebody's hall. The arm of the bell lifts them ([[deep_bell]]), and there is more under them.''',
   '''## 40 м
Светло и тепло, как утром под одеялом. Потоки плана горят теперь над головой, по ту сторону воды. Луга идут волной, хотя течения нет.

Выплывай из колокола: дышится здесь свободно, и вниз ничего не тянет. Только следи за памятью ([[deep_memory]]).

## Что здесь лежит
На лугах и на висячих островах лежит то, что люди куда-то задевали: **зонты**, **письма**, которых не отправили, **жестяные рыбки** с ключиком в боку. Бери рукой. К западу от цепи, в 70-90 блоках, лежит **затонувшее судно**. В корме у него ещё есть воздух и сундук.

**Вещи, которые руками не поднять**, по три в каждом слое: носовая фигура, корабельный колокол, штурвал, часы из чьей-то прихожей. Их поднимает рука колокола ([[deep_bell]]), и под ними лежит что-то ещё.''')
spot(['deep_her_umbrella'], '''## What there is to do
The ferrywoman lost her own umbrella long ago, a dark blue one with a brass handle. It lies open in the meadows, 60 to 90 blocks from the chain, and glows. Letter fish know where: when they make the word UMBRELLA, swim after them.

Bring it to her. The first gift is yours ([[deep_gifts]]), and she takes the hull in hand.''',
     '''## Дело этого слоя
Паромщица давно потеряла собственный зонт, тёмно-синий, с латунной ручкой. Он лежит раскрытый на лугах, в 60-90 блоках от цепи, и светится. Рыбы-буквы знают где: когда они сложатся в слово ЗОНТ, плыви за ними.

Отнеси его ей. Первый дар твой ([[deep_gifts]]), а она возьмётся за корпус.''')
mob('deep_lamp_jelly', '''**The lamplighter** comes to whoever makes no stir, and lights their way. Do not swim fast, do not wave your arms: it will go off for a while. Its tentacles are not to be touched, they take 5% of your memory.''',
    '''**Светильница** приплывает к тому, кто не шумит, и светит ему в пути. Не плыви быстро, не маши руками: уйдёт и вернётся не скоро. Щупалец не касайся, они берут 5% памяти.''', 34)
mob('deep_letters', '''**Letter fish** come together into words. Of some of them good comes: the school then swims towards what the word is about. If the word is a threat, get away from it: at the end one of them eats the name of the thing in your hand. The name is back in two minutes, or at once if you catch a letter in the **net**.

A letter caught with nobody's name in it is a blank tag, one time in two ([[deep_street]]).''',
    '''**Рыбы-буквы** складываются в слова. Бывают добрые: тогда стайка плывёт туда, о чём слово. А если слово грозит, уходи от него: под конец одна из них откусит имя у вещи в твоей руке. Имя вернётся через две минуты или сразу, если поймать букву **сачком**.

Буква, в которой нет ничьего имени, в сачке через раз оказывается пустой биркой ([[deep_street]]).''', 26)
spot(['deep_grass', 'deep_umbrella', 'deep_letter'], '''**Deep grass** glows when it is ripe. Take it with your hand, it grows again. It takes on silt, sod, mud, clay, sand and earth, awake as well.

**A lost umbrella** held in the hand opens over whoever falls, and lets them down. It wears out; brass mends it.

**The letters** can be read. There are sixteen of them. Some are to you, if you like.''',
     '''**Глубинная трава**, когда поспеет, светится. Бери рукой, она отрастёт. Приживается на иле, дёрне, грязи, глине, песке и земле, и наяву тоже.

**Потерянный зонт** в руке раскрывается над тем, кто падает, и опускает его. Он изнашивается; чинят его латунью.

**Письма** можно прочесть. Их шестнадцать. Некоторые, если хочешь, тебе.''')

# ================================================================ the second layer
_log('deep_street', 'deep_window', '150-300: the Street', '150-300: Улица', 'Leave the bell at a depth of 150 to 300 blocks', 'Выйдите из колокола на глубине от 150 до 300 блоков',
     'tag suit_helmet suit_jacket suit_trousers suit_boots piano')
tx('''## 284 m
Windows alight. Tables laid, the tea still warm. Nobody at home. The door was open. No map has this street.

A round square by the chain, and the Street from it both ways: houses, a tram, a railway station at the far end in the east, from which all have been seen off.

Do not trouble to remember the numbers of the houses: turn away, and they are different. So is the board in the station, and one hears it change behind one's back.

**There is air in the houses.** Memory does not run out there. You can lie down in somebody's bed and wake up. In the bedrooms stand chests. The left luggage of the station has two more.

**Places of your own.** Between the houses stand places you know: those where you live your waking life, as they were on the day you first came down. They are dry, in a film, with black ribbons on the posts. The Street thinks nobody will come back to them.''',
   '''## 284 м
Окна горят. Столы накрыты, чай ещё тёплый. Дома никого. Дверь была не заперта. На картах этой улицы нет.

Круглая площадь у цепи, и от неё в обе стороны Улица: дома, трамвай, а на дальнем конце, на востоке, вокзал, с которого уже всех проводили.

Номера домов можно не запоминать: отвернёшься, и они уже другие. Табло на вокзале тоже, и слышно, как оно перебирает строчки за спиной.

**В домах есть воздух.** Память там не уходит. Можно лечь в чью-нибудь кровать и проснуться. В спальнях стоят сундуки. Ещё два в камере хранения на вокзале.

**Твои места.** Между домами стоят места, которые ты знаешь: те, где проходит твоя явь, такими, какими они были в день первого спуска. Они сухие, в плёнке, с чёрными лентами на столбах. Улица думает, что за ними никто не вернётся.''')
spot(['deep_piano'], '''**Somebody plays** behind the houses. Go after the sound. Look, and it breaks off in the middle of a bar; turn away, and after a while it begins anew. The candles are burning, the chair is pushed back.

The tune is always the same, the one the ferrywoman hums, and it always wants its last note. One key is yellower than the others. **Strike it**, and a quarter of your memory is back, once in a sleep.

The piano is too big for hands, but not for the arm of the bell ([[deep_bell]]).''',
     '''**Кто-то играет** за домами. Иди на звук. Посмотришь, и он обрывается посреди такта; отвернёшься, и чуть погодя всё начинается сначала. Свечи горят, стул отодвинут.

Мелодия всегда одна, та, что напевает Паромщица, и ей всегда не хватает последней ноты. Одна клавиша желтее прочих. **Нажми её**, и вернётся четверть памяти, раз за сон.

Рояль слишком велик для рук, но не для руки колокола ([[deep_bell]]).''')
mob('deep_diver', '''**A diver without a name.** An empty suit, water in it, and a small flame behind the glass. He does what you do, as a mirror would: you step and he steps, you crouch and he crouches. There are four of them on the Street. Touch one, and he shows you his tag. There is nothing on it.''',
    '''**Водолаз без имени.** Пустой костюм, в нём вода, а за стеклом маленький огонёк. Делает то же, что и ты, как в зеркале: шагнёшь, и он шагнёт, присядешь, и он присядет. На Улице их четверо. Тронь одного, и он покажет свою бирку. На ней пусто.''', 30)
spot(['deep_tag'], '''## What there is to do
Give him a tag with a name on it. **Take a brass tag in your hand, use it and scratch a name in**, any name, up to 24 letters. An ordinary name tag with a name will do as well. The ferrywoman trades tags for letters, letter fish leave them in the net.

He nods, gives you a piece of his suit, and from then on he is your helper: carries a light, brings what lies about unless you have put it down yourself, takes pearls out of open clams, and drives scissorfish off. He does not get lost: wherever you left him, he is by you again when you swim out. The first name you give back brings the gift of the Street ([[deep_gifts]]).''',
     '''## Дело этого слоя
Дай ему бирку с именем. **Возьми латунную бирку в руку, используй её и нацарапай имя**, любое, до 24 букв. Подойдёт и обычная именная бирка. Паромщица меняет бирки на письма, рыбы-буквы оставляют их в сачке.

Он кивнёт, отдаст часть своего костюма и с тех пор будет твоим помощником: носит свет, приносит, что лежит вокруг, если это бросил не ты, достаёт жемчужины из открытых моллюсков и гонит рыб-закройщиков. Потеряться он не может: где бы ты его ни оставил, выплывешь, и он снова рядом. За первое возвращённое имя ты получишь дар Улицы ([[deep_gifts]]).''')
spot(['deep_suit_helmet', 'deep_suit_jacket', 'deep_suit_trousers', 'deep_suit_boots'], '''## The suit
Four divers, four pieces. In the deep each of them saves an eighth of the memory the water takes. In any other water, awake as well:

**the helmet** breathes and sees clearly;
**in the jacket** you break blocks as fast as on land;
**the trousers** and **the lead boots** walk along the bottom without being held back.

It never wears out, and it does not hold a diver who jumps: in the boots you sink, but you can swim up. What you fell asleep in is on you in the dream.''',
     '''## Костюм
Четыре водолаза, четыре части. В глубине каждая бережёт восьмую долю памяти, которую берёт вода. В любой другой воде, и наяву тоже:

**шлем** дышит и ясно видит;
**в куртке** ломаешь блоки так же быстро, как на суше;
**штаны** и **свинцовые ботинки** идут по дну, и вода их не держит.

Он не изнашивается. В ботинках тонешь, но выплыть можно. В чём заснёшь, то будет на тебе и во сне.''')

# ================================================================ the third layer
_log('deep_whales', mc('bone_block'), "300-450: the Whales' Graveyard", '300-450: Кладбище китов', 'Leave the bell at a depth of more than 300 blocks', 'Выйдите из колокола на глубине больше 300 блоков', 'scrap')
tx('''## 436 m
Pale sand, black water. The ribs stand like the arches of a hall, and gardens have grown over them. Somebody sighs, a long way off. It takes a while to understand that it is one of them.

Here lie sky whales ([[whale]]) that forgot they can fly. In the ribs of the largest stands a chest: pearls, brass, bones, sometimes a diamond or a heart of the sea.''',
   '''## 436 м
Светлый песок, чёрная вода. Рёбра стоят, как своды, и заросли садами. Кто-то вздыхает, далеко. Не сразу понятно, что это один из них.

Здесь лежат небесные киты ([[whale]]), забывшие, что умеют летать. В рёбрах самых больших стоит сундук: жемчужины, латунь, кости, а то и алмаз или сердце моря.''')
spot(['deep_grass', 'deep_whale_shell'], '''## What there is to do
One of them has not quite gone yet. **The fallen whale** lies to the south-west, about 70 blocks from the chain. You can hear it from the bell.

Plant deep grass on its ribs: five tufts, one to a rib. Use the grass on the whale, that is all. Touch it, and it sighs, and lights rise from the ribs that are still bare. With the fifth it remembers, and begins to **sing**.

Whoever is by gets a whale shell and the third gift ([[deep_gifts]]). And from then on, while it sings, memory comes back to all within 56 blocks of it.''',
     '''## Дело этого слоя
Один из них ещё не совсем ушёл. **Падший кит** лежит на юго-западе, блоках в семидесяти от цепи. Его слышно из колокола.

Посади ему на рёбра глубинной травы: пять кустов, по одному на ребро. Просто примени траву к киту. Тронешь его, и он вздохнёт, а с голых рёбер поднимутся огоньки. С пятым он вспомнит и **запоёт**.

Кто был рядом, получит раковину кита и третий дар ([[deep_gifts]]). И пока он поёт, память сама возвращается ко всем в 56 блоках от него.''')
mob('deep_tailor_fish', '''**Scissorfish** cut whatever is stretched: a lead in your hand, your bootlaces, the glass of a passage between domes ([[deep_dome]]), the garden on the whale. If they shear it, the whale falls silent until you plant it again.

**With your laces cut** you barely move for three seconds. In twelve they are tied again, and till then no fish has any business with you: that is the time to get away.

**They cannot bear light.** Where a lamp, a lamplighter or the lantern of the bell shines, they do not come. Killed, they leave brass scrap.''',
    '''**Рыбы-закройщики** режут всё, что натянуто: поводок в руке, шнурки, стекло перехода между куполами ([[deep_dome]]), сад на ките. Если они его остригут, кит замолчит, пока не посадишь снова.

**С перерезанными шнурками** три секунды еле двигаешься. Через двенадцать они снова завязаны, а до тех пор ни одной рыбе до тебя нет дела: успевай уплыть.

**Света они не выносят.** Где светит лампа, светильница или фонарь колокола, туда они не идут. С убитых остаётся латунный лом.''', 34)
tx('''## 450 m
I put the lantern out and looked down. It is lighter there than here. Thousands of threads stand up out of a grey glow, and on the end of each there is a spark.''',
   '''## 450 м
Фонарь погашен, чтобы посмотреть вниз. Там светлее, чем здесь. Из серого сияния стоят тысячи нитей, и на конце каждой искра.''')

_log('deep_anchors', 'deep_anchor', '450-600: the Forest of Anchors', '450-600: Лес якорей', 'Leave the bell at a depth of more than 450 blocks', 'Выйдите из колокола на глубине больше 450 блоков', 'anchor tether shackle anchor_iron silver_silt dream ledger')
tx('''## 512 m
Chains. They stand up from the ground as trees do, and hum. On every one hangs a ball of glass with something small in it: a house in the rain, a boat, a cat upon a sill. Moths go round it as round a lamp.

Every ball is somebody's dream, tied up so as not to float away. **Touch it**, and you hear what is dreamt there. That gives back 4% of memory, once in a sleep for each of the eight kinds.

Not all of them are held. One chain in twenty ends in an open link.''',
   '''## 512 м
Цепи. Стоят из грунта, как деревья, и гудят. На каждой висит стеклянный шар, а в нём что-то маленькое: дом под дождём, лодка, кошка на подоконнике. Вокруг, как у лампы, вьются мотыльки.

Каждый шар это чей-то сон, привязанный, чтобы не уплыл. **Тронь его**, и услышишь, что в нём снится. Это возвращает 4% памяти, по разу за сон на каждый из восьми видов.

Держат не всех. Одна цепь из двадцати кончается разжатым звеном.''')
tx('''## What stands there
**A ship** hangs in three chains, whole, her lanterns lit. She would like to go up. In her hold there is a chest.

**The office of tethers** stands to the south-east, about 50 blocks from the chain. It is dry in there. In the book on the counter it is written whose dream hangs on which chain. One line has been torn out.

**The largest ball of all** hangs to the north-east on a chain with a number. What is in it you know.

In three clearings there are no chains. A dome fits there ([[deep_dome]]).''',
   '''## Что там стоит
**Корабль** висит на трёх цепях, целый, с зажжёнными фонарями. Он хотел бы всплыть. В трюме стоит сундук.

**Контора привязей** стоит на юго-востоке, блоках в пятидесяти от цепи. Внутри сухо. В книге на прилавке записано, чей сон на какой цепи. Одна строка вырвана.

**Самый большой шар** висит на северо-востоке, на цепи с номером. Что в нём, ты узнаешь.

На трёх полянах цепей нет. Там встанет купол ([[deep_dome]]).''')
spot(['deep_tether', 'deep_anchor'], '''## What there is to do
One dream has come loose. It drifts high over the chains, a boat for two in it, and a piece of its own chain hangs down. A crab has carried its anchor off, which is why the ferrywoman does not sleep.

**Get the anchor back.** Make an anchorman let go of his: beat him, or bring the anchor down on him three times. The first anchor let go in your ocean stays lying where it fell.

**Bring the dream to it.** Take hold of the end of the chain with an empty hand and swim, or fetch it with a harpoon. Within four blocks of the anchor it ties itself up.

That is the fourth gift ([[deep_gifts]]). And now and then you will find her asleep over her net.''',
     '''## Дело этого слоя
Один сон сорвался. Он ходит высоко над цепями, в нём лодка на двоих, а под ним болтается обрывок. Его якорь утащил краб, оттого Паромщица и не спит.

**Верни якорь.** Заставь якорника бросить свой: победи его или трижды урони якорь на него самого. Первый якорь, брошенный в твоём океане, останется лежать, где упал.

**Приведи к нему сон.** Возьмись за конец цепи пустой рукой и плыви или подцепи его гарпуном. В четырёх блоках от якоря он привяжется сам.

Это четвёртый дар ([[deep_gifts]]). А её с тех пор иногда застаёшь спящей над сетью.''')
mob('deep_anchorman', '''**An anchorman** carries an anchor on his back and all that he has pinched out of people under his shell. There are two about you at the most, and five minutes after one has been beaten another comes.

**He throws a hook on a chain**, up to 26 blocks. Caught, you are hauled down to him; his claw takes 5 health and 8% of memory.

**Between you and the hook there is one weak link.** Three blows, and it breaks; the anchor he had lifted comes down on himself. The same happens if he is struck while he holds it over his head.

**Then he lies for eight seconds** with his shell open. Shut, the shell lets through a quarter of a blow.

He leaves anchor shackles, tethers, sometimes the anchor.''',
    '''**Якорник** носит на спине якорь, а под панцирем всё, что выщипал из людей. Рядом с тобой их не больше двух, а через пять минут после победы приползает новый.

**Он бросает крюк на цепи**, до 26 блоков. Зацепит, и потянет вниз, к себе; клешня отнимает 5 здоровья и 8% памяти.

**Между тобой и крюком есть одно слабое звено.** Три удара, и оно лопнет, а поднятый якорь упадёт на него самого. То же будет, если ударить его, пока он держит якорь над головой.

**После этого он восемь секунд лежит** с открытым панцирем. Закрытый панцирь пропускает четверть удара.

С него падают якорные скобы, привязи, иногда сам якорь.''', 24)
spot(['deep_harpoon'], '''**The harpoon with a line** the ferrywoman gives for 2 shackles and 3 brass ingots. It reaches 24 blocks. What is light comes to you: things, small creatures, a dream. What is heavy draws you, and so does a wall. Used again, it lets go. It works awake as well.''',
     '''**Гарпун с тросом** Паромщица отдаёт за 2 скобы и 3 латунных слитка. Бьёт на 24 блока. Лёгкое притянет к тебе: вещи, мелких существ, сон. К тяжёлому и к стене притянет тебя. Применишь ещё раз, отпустит. Наяву работает так же.''')

_log('deep_silence', 'deep_phone', '600-750: the Silence', '600-750: Безмолвие', 'Leave the bell at a depth of more than 600 blocks', 'Выйдите из колокола на глубине больше 600 блоков', 'lure silence_bottle sounder goldfish_bowl phone black_silt')
tx('''## 688 m


The chain does not creak. I shouted. Nothing.

There is a heart. It is mine.

## The floor
Out here there is no sound of any kind, and light gives out after seven blocks, whatever it comes from. The floor is black and quite level.

**Your steps shine** for a minute. By them you find your way back.

**What you see far off are sparks.** They are all alike: the bell, a lamp, a bowl, the telephone, somebody's lost thing, and that which holds out its light to you. One has to go there to know.''',
   '''## 688 м


Цепь не скрипит. Крикнул. Ничего.

Стучит сердце. Моё.

## Дно
Снаружи нет ни одного звука, а свет гаснет через семь блоков, чей бы он ни был. Дно чёрное и совсем ровное.

**Твои следы светятся** минуту. По ним находят дорогу назад.

**Вдали видны только искры.** Они все одинаковые: колокол, фонарь, банка, телефон, чья-то потеря и то, что держит перед тобой свой огонёк. Чтобы узнать, надо подойти.''')
tx('''## What stands there
A door without a wall. A bed. A lamp. Seven chairs in a row, a swing, the platform of a station. Look away and look again.

Six of the sparks are real things. Swim into one, and it is yours.

## What there is to do
One spark flashes twice, waits, and flashes twice again. That is a telephone, and it is ringing. **Pick up the receiver and hear it out**, eleven seconds, and do not go away. While you listen you forget nothing.

That is the fifth gift ([[deep_gifts]]).''',
   '''## Что там стоит
Дверь без стены. Кровать. Фонарь. Семь стульев в ряд, качели, платформа станции. Отвернись и посмотри снова.

Шесть искр это настоящие вещи. Заплыви в такую, и она твоя.

## Дело этого слоя
Одна искра вспыхивает дважды, ждёт и снова вспыхивает дважды. Это телефон, и он звонит. **Сними трубку и дослушай**, одиннадцать секунд, и не отходи. Пока слушаешь, ничего не забываешь.

Это пятый дар ([[deep_gifts]]).''')
mob('deep_angler', '''**An angler** lies on the floor with its lower jaw in the silt and its mouth open. Before the mouth hangs its light, and from near by the light is a thing out of your own pockets.

**Read what it says there.** From seven blocks a thing under your eyes tells its name. An angler cannot spell: in its names there is always one letter wrong. For that you must still remember names ([[deep_memory]]).

**Closer than three blocks the mouth shuts**: 7 health and 35% of memory.

Go away again unbitten, and it gives up. A blow or an arrow knocks the light off its rod. For one that has been killed another lies down somewhere else.''',
    '''**Удильщик** лежит на дне, нижней челюстью в иле, с открытой пастью. Перед пастью висит его огонёк, и вблизи это вещь из твоих же карманов.

**Прочти, что там написано.** С семи блоков вещь под взглядом говорит, как называется. Удильщик не умеет писать: в его названиях всегда одна неверная буква. Для этого надо ещё помнить названия ([[deep_memory]]).

**Ближе трёх блоков пасть закроется**: 7 здоровья и 35% памяти.

Отойдёшь неукушенным, и он бросит это дело. Удар или стрела сбивает огонёк с удочки. Вместо убитого в другом месте ляжет новый.''', 13)
tx('''## Somebody goes by
The motes all turn one way. The heart goes slower. A row of lights comes, as of a train at night. Then teeth, then an eye, as large as you, then a side, and a side, and a side. There are windows in it, and in them people are still up.

It passes every three to six minutes, three blocks away. **It notices light and whatever moves**: a lamp or anything that shines in your hand, the lantern and the sounder of the bell, a single step. Half a second in all is enough, and a quarter of your memory is gone. If they have all come up to the glass, it has seen you.

**Put the light out and keep still.** Then it goes by, and leaves a pearl or two behind.''',
   '''## Кто-то проплывает
Все пылинки поворачивают в одну сторону. Сердце стучит реже. Идёт ряд огней, как у ночного поезда. Потом зубы, потом глаз размером с тебя, потом бок, и бок, и бок. В нём окна, и там ещё не спят.

Проходит он раз в три-шесть минут, в трёх блоках. **Замечает свет и всё, что движется**: светящуюся вещь в руке, фонарь и эхолот колокола, один шаг. Хватит и полусекунды в сумме, и четверти памяти нет. Если в окнах все подошли к стеклу, тебя уже заметили.

**Погаси свет и замри.** Тогда он пройдёт мимо и оставит после себя жемчужину или две.''')
spot(['deep_goldfish_bowl', 'deep_sounder'], '''## The Goldfish
She keeps a shop in a bowl on a stool in the middle of nothing. Greet her, and she is glad to meet you. Three seconds later she has never seen you. Greet her again.

**She sells** a hand sounder for 4 pearls and an angler's light, three glass bottles for a pearl, and for 8 pearls a bowl like hers. One time in six she forgets that there was a price.

**The hand sounder** shows the living within 24 blocks through stone, for three seconds. Then it rests for five.

**The bowl** can be put down anywhere. She will greet you every time.''',
     '''## Золотая рыбка
Она держит лавку в банке, на табурете, посреди ничего. Поздоровайся, и она рада знакомству. Через три секунды она видит тебя впервые. Поздоровайся ещё раз.

**У неё есть** ручной эхолот за 4 жемчужины и огонёк удильщика, три пустые бутылки за жемчужину и за 8 жемчужин банка, как у неё. Один раз из шести она забывает, что была цена.

**Ручной эхолот** на три секунды показывает сквозь камень живых в 24 блоках. Потом пять секунд отдыхает.

**Банку** можно поставить где угодно. Она будет здороваться каждый раз.''')
spot(['deep_silence_bottle'], '''**A bottle of silence**: use an empty bottle in the water of this layer. Thrown and broken, for half a minute it takes all sound within six blocks. Sculk and the Warden hear nothing there.''',
     '''**Бутылка тишины**: примени пустую бутылку в воде этого слоя. Брошенная и разбитая, она на полминуты забирает все звуки в шести блоках. Скалк и Хранитель там ничего не слышат.''')
tx('''## 750 m
I held the chain in my hand. It goes up and down by a finger's breadth, slowly, as if somebody were breathing at the other end.''',
   '''## 750 м
Цепь у меня в руке. Она ходит вверх и вниз на палец, медленно, будто на другом конце кто-то дышит.''')

exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep3_book.py'), encoding='utf-8').read())                       # the last two layers

# ================================================================ what things remember
_log('deep_things', 'deep_pearl_table', 'What things remember', 'Память вещей', 'Wake an item at a pearl table', 'Разбудите вещь на жемчужном столе', 'pearl_table')
tx('''## In the dome
I laid the pick in the shell, and three pearls beside it. It drew a breath.

**The pearl table** has one place for you, on whichever table you look. What you lay on a table at home lies on the one under the dome as well. That is how your own sword gets down here.

**To wake a thing** put it there with three memory pearls: a weapon, a tool, armour, a shield, elytra, a rod, or an instrument of dreams. What never leaves dreams does not go there. That is done only down here, in the dry ([[deep_dome]]). You may have three awake. Put one to sleep again, and there is room for another, but its memories are gone for good. That can be done from afar as well: with nothing on the table all three stand in a list.

**It goes with you**, into sleep and out of it.''',
   '''## В куполе
Кирка легла в раковину, рядом три жемчужины. Она вздохнула.

**На жемчужном столе** у тебя одно место, на какой бы стол ты ни смотрел. Что положишь на стол дома, лежит и на столе под куполом. Так сюда попадает твой собственный меч.

**Чтобы разбудить вещь**, положи её туда с тремя жемчужинами памяти: оружие, инструмент, броню, щит, элитры, удочку или прибор для снов. То, что не выходит из снов, туда не ляжет. Это делают только здесь, внизу, в сухом месте ([[deep_dome]]). Разбуженных может быть три. Усыпишь одну, и освободится место, но её воспоминания пропадут насовсем. Усыпить можно и ту, которой здесь нет: пока стол пуст, на нём виден список всех трёх.

**Она ходит с тобой**, в сон и из сна.''')
tx('''## It lives
Whatever you do with it is counted: whom it struck, what it dug, how far you fell in it. Only what you do yourself.

**At 100, 300 and 700** it can remember something. It gives a start in your hand then, and you hear two notes. Lay it on the table in a dome: there will be up to three memories to choose from, and all three come of what has really happened, those first of which there is most.

**With a second memory it knows you.** In other hands it is a thing like any other.

**With a third it speaks.** Rarely, in a whisper: that somebody is behind you, that it is worn out, that you have been here before.''',
   '''## Она живёт
Считается всё, что ты с ней делаешь: кого она била, что копала, с какой высоты ты в ней падал. Только то, что делаешь ты.

**На 100, 300 и 700** она может что-то запомнить. Тогда она вздрагивает в руке, и слышно две ноты. Положи её на стол в куполе: на выбор будет до трёх воспоминаний, и все три из того, что было на самом деле, сначала те, чего больше.

**Со вторым воспоминанием она узнаёт тебя.** В чужих руках это вещь как вещь.

**С третьим говорит.** Редко, шёпотом: что кто-то за спиной, что она износилась, что вы здесь уже были.''')
tx('''## It forgets
Leave it lying over a night in the water of the Forest of Anchors or deeper, and come for it on your next descent: it lies on the ground and shines for you. The memories are washed out. What it has lived through remains, and you can choose anew.

## It is not lost
If it burns, falls into the void, lies about too long or breaks, you hear it go down into deep water. It waits for you on the floor of the Twilight by the chain, and shines. A broken one has a quarter of its strength.''',
   '''## Она забывает
Оставь её на ночь в воде Леса якорей или глубже и приди за ней в следующий спуск: она лежит на дне и светится тебе. Воспоминания смоет. Прожитое останется, и выбрать можно заново.

## Она не пропадает
Сгорит, упадёт в пустоту, пролежит слишком долго или сломается, и ты услышишь, как она уходит в глубокую воду. Она ждёт тебя на дне Сумерек у цепи и светится. У сломанной останется четверть прочности.''')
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
_log('deep_memories', mc('writable_book'), 'All that can be remembered', 'Всё, что можно помнить', 'Choose the first memory for an item', 'Выберите вещи первое воспоминание')
tx("## The list\nBehind each stands what it comes of, and how much of that it takes. What a thing has not lived through the table does not offer.\n\nThe undead, cobwebs, raids, the night, nightmares and livestock are remembered by bows and crossbows too, the dark by shovels, a grudge by all armour.",
   "## Список\nПосле каждого сказано, из чего оно берётся и сколько этого нужно. Чего вещь не прожила, того стол не предложит.\n\nО мёртвых, паутине, набегах, ночи, кошмарах и стаде помнят и луки с арбалетами, о темноте и лопаты, об обиде любая броня.")
for (_en, _ks), _ru in zip(_KINDS_EN, _KINDS_RU):
    for _i in range(0, len(_ks), 5):
        tx(f'## {_en}\n' + '\n\n'.join(_tells(EN, k) for k in _ks[_i:_i + 5]), f'## {_ru}\n' + '\n\n'.join(_tells(RU, k) for k in _ks[_i:_i + 5]))

exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep3_names.py'), encoding='utf-8').read())                      # their true names

# ================================================================ the dome, and what one builds with
_log('deep_dome', 'deep_dome', 'A dome on the bottom', 'Купол на дне', 'Place a folded dome on the bottom', 'Поставьте сложенный купол на дне', 'dome passage')
tx('''## 130 m
The first dome is up. It is quiet in it and smells of home. Somebody's word swims past the glass.

## To set it down
The ferrywoman has folded domes ([[deep_ferry]]). Use one on a level stretch of bottom, and it opens by itself: a room nine blocks across, a lamp under the crown, a way in through a film on the side you stood. It is dry in there, and memory comes back as fast as in the bell.

It wants firm ground under most of its floor, and room; it does not stand at the very edge of the shaft, nor close to another dome. **Three domes** are all that one dreamer can keep in mind.

**In your own dome you may build** as you like. All of it is there when you come again. A bed in it wakes you.''',
   '''## 130 м
Стоит первый купол. В нём тихо и пахнет домом. Мимо стекла проплыло чьё-то слово.

## Как поставить
Сложенные купола есть у Паромщицы ([[deep_ferry]]). Примени один к ровному дну, и он раскроется сам: комната в девять блоков поперёк, лампа под макушкой, вход сквозь плёнку с той стороны, где ты стоял. Внутри сухо, и память возвращается так же быстро, как в колоколе.

Ему нужно твёрдое дно почти подо всем полом и место; у самого края провала и вплотную к другому куполу он не встанет. **Три купола** это всё, что один сновидец может удержать в памяти.

**В своём куполе можно строить** как угодно. Всё останется на месте до следующего раза. Кровать в нём будит.''')
tx('''## To fold it up
Take out all that you have put into it, crouch and touch the lamp under the crown. The dome is in your hands again.

## Passages
Stand in a dome, look to where another one is and set a folded passage against the glass. If it is not further than 28 blocks from middle to middle and nothing is in the way, a pipe of glass and copper is there at once.

Scissorfish cut panes out of passages, and the water comes in. One more passage set against the same glass mends it. Light keeps them off ([[deep_whales]]).''',
   '''## Как сложить
Вынеси всё, что поставил, присядь и коснись лампы под макушкой. Купол снова у тебя в руках.

## Переходы
Встань в куполе, посмотри туда, где стоит другой, и приставь сложенный переход к стеклу. Если от середины до середины не больше 28 блоков и ничего не мешает, труба из стекла и меди встанет сразу.

Рыбы-закройщики вырезают из переходов стёкла, и внутрь натекает вода. Ещё один переход, приставленный к тому же стеклу, его починит. Свет их отгоняет ([[deep_whales]]).''')

_log('deep_blocks', 'deep_brass', 'Brass and shellstone', 'Латунь и ракушечник', 'Find brass scrap on the bottom', 'Найдите на дне латунный лом',
     'brass silt pale_silt sod shellstone shellstone_bricks shellstone_brick_stairs shellstone_brick_slab shellstone_brick_wall pearl_tile brass_plating copper_plating porthole window glass pipe chain hatch lamp table_setting figurehead '
     'ship_bell tall_clock ship_wheel')
tx('''## Bill of lading
What the bottom is made of will do for a house as well.

**To dig**: silt, pale silt, sod and shellstone come away by hand anywhere in the deep, though slowly; a diving jacket helps ([[deep_street]]). Everything else down there was put there by somebody and stays where it is. **To gather**: grass, ribbonweed, clams, and whatever has been lost.

**Brass** comes from scrap, four to an ingot. Scrap lies on the Street and among the whales, scissorfish drop it, chests have ingots.

Blocks, plants, brass, letters, tin fish, umbrellas and the big finds go out into the waking world with you. Pearls, scrap, tags, buoys and folded domes stay in the pockets of the dream.''',
   '''## Опись груза
Из чего сложено дно, из того можно сложить и дом.

**Копать**: ил, светлый ил, дёрн и ракушечник поддаются руками везде в глубине, хоть и не быстро; помогает водолазная куртка ([[deep_street]]). Всё остальное там кто-то поставил, и оно останется на месте. **Собирать**: траву, лентовик, моллюсков и всё потерянное.

**Латунь** выходит из лома, четыре на слиток. Лом лежит на Улице и среди китов, его роняют рыбы-закройщики, а в сундуках попадаются слитки.

Блоки, растения, латунь, письма, жестяные рыбки, зонты и большие находки уходят с тобой в явь. Жемчужины, лом, бирки, буи и сложенные купола остаются в карманах сна.''')
spot(['deep_window', 'deep_lamp', 'deep_table_setting'], '''**A lit window** shines by itself, as if somebody were at home behind it. **The deep lamp** stands large, or, set down crouching, hangs small over a door. **A place setting** changes under an empty hand: tea, a letter on the plate, a candle for the middle of the table.''',
     '''**Горящее окно** светит само, будто за ним кто-то дома. **Глубинная лампа** стоит большой, а если ставить её пригнувшись, висит маленькой над дверью. **Накрытое место** меняется под пустой рукой: чай, письмо на тарелке, свеча на середину стола.''')
spot(['deep_figurehead', 'deep_ship_bell', 'deep_ship_wheel', 'deep_tall_clock', 'deep_piano'], '''**The big finds** stand in a house as well as on the bottom. The bell can be rung, the clock goes, though not evenly, strikes when touched, the wheel turns, and on the piano one can play: the key under your eye sounds, and the next to it is half a tone away. The figurehead does nothing. She looks ahead.''',
     '''**Большие находки** стоят дома не хуже, чем на дне. В колокол можно звонить, часы идут, хоть и неровно, и бьют, если их тронуть, штурвал поворачивается, а на рояле можно играть: звучит та клавиша, на которую смотришь, соседняя отличается на полтона. Носовая фигура ничего не делает. Она смотрит вперёд.''')
