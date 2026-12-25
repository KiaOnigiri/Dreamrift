# The chapter for one who keeps a server or a world (0.29.0): the two files, the numbers, Peaceful, and the game's question about experimental settings.
at('keeper')
tx('''## Two files
What a server sets for itself lies in two files in the folder **config**, and both are written by the mod the first time it starts.

**dreamrift.json**: how open the dreams of players are to one another ([[modes]]), whether there are invasions ([[invasion]]) and seepage ([[seepage]]), whether the night may be slept through in beds while somebody dreams, which worlds have rifts on the plane, and how the mod behaves beside a mod that guards land. Each line has a line of words over it that says what it may be.

**dreamrift-numbers.json**: the numbers. They are told of on the next page.

The commands below are for operators.''',
   '''## Два файла
То, что сервер задаёт для себя, лежит в двух файлах в папке **config**; оба мод пишет сам при первом запуске.

**dreamrift.json**: насколько сны игроков открыты друг другу ([[modes]]), бывают ли нашествия ([[invasion]]) и просачивание ([[seepage]]), можно ли проспать ночь в кроватях, пока кто-то видит сон, у каких миров есть разломы на плане и как мод ведёт себя рядом с модом, охраняющим землю. Над каждой строкой стоит строка со словами о том, чем она может быть.

**dreamrift-numbers.json**: числа. О них на следующей странице.

Команды ниже — для операторов.''')
_NUMBERS = str(len(_re.findall(r'Numbers\.expose\(', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'core', 'NumbersTable.java'), encoding='utf-8').read())))
tx('''## The numbers
**Every number in this book is the number the mod was made with.** A server may set most of them otherwise: how long things last, how many of a thing there may be, what things cost and give, how far they reach, how fast and how strong the creatures of the mod are. There are ''' + _NUMBERS + ''' such numbers, and two more for each creature of the mod that has a life of its own: its life and, if it strikes, its blow.

They stand in **config/dreamrift-numbers.json**, one line a number. Beside it lies **dreamrift-numbers.txt**: of each number it says what it is, what the mod was made with, and the least and the most it may be. A number asked for beyond those is held to them, and the log says so. A line taken out of the file comes back as the mod was made.

**/dreamrift numbers** says how many are set otherwise, and which.

**/dreamrift numbers reload** reads the file again without a restart. The creatures already in the world are given their new life and blow at once.

Whoever joins the server is sent its numbers, so what their game shows agrees with what the server does.''',
   '''## Числа
**Всякое число в этой книге — то, с которым мод сделан.** Большую их часть сервер может задать по-своему: сколько что длится, сколько чего бывает сразу, что сколько стоит и даёт, как далеко достаёт, как быстры и сильны существа мода. Таких чисел ''' + _NUMBERS + ''', и ещё по два на каждое существо мода, у которого есть своя жизнь: его жизнь и, если оно бьёт, его удар.

Они лежат в **config/dreamrift-numbers.json**, по строке на число. Рядом лежит **dreamrift-numbers.txt**: о каждом числе там сказано, что это, каким оно сделано в моде и какими наименьшим и наибольшим может быть. Число за этими пределами приводится к ним, и об этом пишется в журнал. Строка, убранная из файла, возвращается такой, какой сделана в моде.

**/dreamrift numbers** говорит, сколько чисел задано иначе и какие.

**/dreamrift numbers reload** читает файл заново без перезапуска. Существа, которые уже есть в мире, сразу получают новые жизнь и удар.

Каждому, кто входит на сервер, его числа отправляются, так что его игра показывает то же, что делает сервер.''')
tx('''## What is not a number
**The lie of the plane and of a dream**: where the streams run and how wide they are, how big an island is, how far apart places stand. A world is laid by those once, and would not outlive their changing.

**The Great Nightmare** is a wandering nightmare with a life of its own: it is the number **invasion.health**, not the life of wandering nightmares. **The Dream Eater** likewise: **eater.life**, and **eater.life_more** for each fighter beyond the first.

A creature cannot have more than 1024 of life in this game, whatever is asked.''',
   '''## Что не число
**То, как лежат план и сон**: где идут потоки и какой они ширины, как велик остров, как далеко друг от друга стоят места. Мир укладывается по ним один раз и их перемены не пережил бы.

**Большой кошмар** — блуждающий кошмар со своей жизнью: это число **invasion.health**, а не жизнь блуждающих кошмаров. **Пожиратель снов** так же: **eater.life** и **eater.life_more** за каждого бойца сверх первого.

Больше 1024 жизни у существа в этой игре не бывает, что бы ни было задано.''')
tx('''## On Peaceful
The game takes its monsters away on Peaceful. The mod's places are built upon its creatures, so **those that stand in a place stay**: the nightmare of a dream and the Shades of dreams, the guard before the sealed door and the sleeping guards of an Abode, the Night Terror and its shadow, the wandering nightmares of the plane, the Dream Eater.

**Their blows do a player no harm on Peaceful**: that is the game's own rule for the blow of a creature, and it holds here. What is not a creature's blow still hurts: the punishment of a nightmare's rule is one.

**What comes of itself into the waking world does not come on Peaceful**: the Sleepless, neither out of the dark woods nor to one who holds back the dawn, and the Shade that three stains raise by a bed.''',
   '''## На мирной сложности
На мирной сложности игра убирает своих монстров. Места мода построены на его существах, поэтому **те, что стоят на месте, остаются**: кошмар сна и Тени снов, страж перед запечатанной дверью и спящие стражи Обители, Ночной кошмар и его тень, блуждающие кошмары плана, Пожиратель снов.

**Их удары на мирной сложности игроку не вредят**: это правило самой игры для удара существа, и здесь оно действует. То, что не удар существа, ранит по-прежнему: таково наказание по правилу кошмара.

**То, что само приходит в явь, на мирной сложности не приходит**: Бессонные, ни из тёмных лесов, ни к тому, кто удерживает рассвет, и Тень, которую поднимают у кровати три пятна.''')
tx('''## The game's question about a world
A world that has a dimension of a mod's in it is called experimental by the game, and each time such a world is opened alone the game asks whether to go on: "Worlds using Experimental Settings are not supported". A world with this mod always has two such dimensions, the dreams and the plane.

**The mod passes that question over**: the world simply opens. Nothing else about the world is changed by this.

To have the question back, set the line **world_warning** in config/dreamrift.json to **show**.''',
   '''## Вопрос игры о мире
Мир, в котором есть измерение из мода, игра называет экспериментальным и каждый раз, когда такой мир открывают в одиночной игре, спрашивает, продолжать ли: «Миры с экспериментальными настройками не поддерживаются». В мире с этим модом таких измерений всегда два: сны и план.

**Мод этот вопрос пропускает**: мир просто открывается. Больше в мире от этого ничего не меняется.

Чтобы вопрос вернулся, поставь в строке **world_warning** файла config/dreamrift.json значение **show**.''')
at('sonnik')
tx('''## Where a thing comes from
A thing that no recipe makes says under its name where it comes from: a line that begins **Where from**. Thirty things have such a line: what falls from the creatures of dreams and how often, what lies in chests, what the Sandman sells, what is caught, mined or grown.

The chapters of this book say the same at more length.''',
   '''## Откуда берётся вещь
Вещь, которую не делает ни один рецепт, под своим названием говорит, откуда она берётся: это строка, которая начинается со слова **Откуда**. Такая строка есть у тридцати вещей: что падает с существ снов и как часто, что лежит в сундуках, что продаёт Песочник, что ловят, добывают и выращивают.

В главах этой книги то же сказано подробнее.''')
tx('''## With a mod that shows recipes
If EMI, REI or JEI is installed, it shows what this mod makes otherwise than by a plain recipe, each kind under its own heading:

**The four stations**: the spinning wheel ([[thread]]), the still ([[essence]]), the dreamer's workbench ([[workbench]]) and the loom of dreams ([[loom]]), with when each of them works and how long the work takes.

**The oniric forge**: every pairing, with the things it can be set into, the crystal and the catalysts, and the thing as it comes out with the property in it ([[forge]]).

**Three recipes the game cannot show of itself**: threading the needle ([[needle]]), the moon notch ([[sockets]]) and the oniric setting ([[setting]]).

None of these mods is needed: every recipe is in this book.''',
   '''## С модом, показывающим рецепты
Если установлен EMI, REI или JEI, он показывает всё, что этот мод делает не простым рецептом, каждый вид под своим заголовком:

**Четыре станка**: прялку ([[thread]]), перегонный куб ([[essence]]), верстак сновидца ([[workbench]]) и ткацкий станок снов ([[loom]]), и для каждого, когда он работает и сколько длится работа.

**Онирическую кузню**: каждое сочетание, с вещами, в которые его можно вложить, кристаллом и катализаторами, и вещь, какой она выходит, уже со свойством ([[forge]]).

**Три рецепта, которые игра сама показать не может**: вдевание нити в иглу ([[needle]]), лунную насечку ([[sockets]]) и онирическую оправу ([[setting]]).

Ни один из этих модов не нужен: все рецепты есть в этой книге.''')
