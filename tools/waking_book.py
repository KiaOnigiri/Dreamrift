# «A false awakening»: the section of the dream book about it. Half of it is written by the one it is about: his lines begin with '~ ', and the
# book sets them in another ink and leaning the other way. The rest is said as the whole book says it. Every number was read off the code.
# Run from gen_data.py after the other book_*.py, before book_finish().
bcat('waking', 'waking_coin', 'A False Awakening', 'Ложное пробуждение',
     'A coin that stands on its edge. Lay it under your pillow, and the next morning will not be a true one. Here is how to tell, what to look for, and who lives in your house while you sleep.\n\nNothing else in this book needs any of it, and none of it begins by itself: no coin under the pillow, no false morning.\n\n~ Half of this I wrote. I hope you do not mind: our hands are much alike.',
     'Монета, которая стоит на ребре. Положишь её под подушку, и следующее утро будет не настоящим. Здесь о том, как это заметить, что искать и кто живёт в твоём доме, пока ты спишь.\n\nДля остального в этой книге ничего отсюда не нужно, и само ничего не начинается: нет монеты под подушкой, нет и ложных утр.\n\n~ Половину этого написал я. Надеюсь, ты не против: почерк у нас почти один.')
BOOK_CATS[-1]['apart'] = True


def _wch(cid, icon, en, ru, hint_en, hint_ru, items=()):
    t(f'sonnik.{M}.waking_{cid}.title', en, ru)
    bch(f'waking_{cid}', 'waking', icon, hint_en, hint_ru, None, items)


# ================================================================ the coin
_wch('coin', 'waking_coin', 'Coin on Its Edge', 'Монета на ребре', 'Defeat the Night Terror and wake up in a bed with a headboard', 'Победите Ночного кошмара и проснитесь в кровати с изголовьем', ['waking_coin'])
tx('''## Where it comes from
On the morning after the Night Terror is beaten ([[terror]]) a coin stands on its edge on your pillow. The bed has to have a headboard ([[headboard]]); if you wake somewhere else, the coin waits.

You can take it, or leave it standing. By itself it does nothing.

~ It stood on my pillow. We have only not settled yet whose pillow it is.''',
   '''## Откуда она
Утром после победы над Ночным кошмаром ([[terror]]) на твоей подушке стоит на ребре монета. Нужна кровать с изголовьем ([[headboard]]); если ты проснулся в другом месте, монета подождёт.

Можно взять её, можно оставить стоять. Сама она ничего не делает.

~ Она стояла на моей подушке. Мы просто ещё не решили, чья это подушка.''')
tx('''## Under the pillow
Use the coin on a bed with a headboard. Its rim shows from under the pillow, and from now on **whenever you wake by your own will** in this bed, you wake into a false morning first.

Changed your mind: **crouch** and use the bed with an **empty hand**, and the coin is back. While nothing lies under the pillow there are no false mornings, and as far as you have got in them you stay.

Lost it: feel in the same way under the pillow of any bed with a headboard. It is there, and the lost one does nothing from then on.''',
   '''## Под подушку
Нажми монетой на кровать с изголовьем. Из-под подушки будет виден её краешек, и теперь каждое **пробуждение по своей воле** в этой кровати сначала приводит в ложное утро.

Раздумал: **присядь** и нажми на кровать **пустой рукой**, монета вернётся. Пока под подушкой пусто, ложных утр нет, а пройденное остаётся за тобой.

Потерял: пошарь так же под подушкой любой кровати с изголовьем. Монета там, а потерянная больше не действует.''')
tx('''## What the morning will be like
You will stand by your bed, and nobody will tell you that this is still the dream. The house is yours, but **three small things** in it are not as they were. When you find one, **stand still and look at it** until a thread sounds. After the third the morning comes apart at the seams.

Do not fear for your things: whatever you break, eat or lose there, you only dream it. To leave early, lie down in a bed there.''',
   '''## Каким будет утро
Ты встанешь у своей кровати, и никто не скажет, что это ещё сон. Дом твой, но **три мелочи** в нём не такие, как были. Нашёл: **остановись и смотри** на неё, пока не зазвенит нить. После третьей утро разойдётся по швам.

За вещи не бойся: сломанное, съеденное и потерянное там тебе только снится. Уйти раньше: ляг там в кровать.''')
tx('''## Heads, tails, edge
Toss the coin: use it in your hand.

It **falls on a side**: you are awake. Heads is a minute of luck, tails a minute of bad luck.

It **stays on its edge**: you are asleep, whatever is around you.''',
   '''## Орёл, решка, ребро
Подбрось её: используй в руке.

Она **упала на сторону**: ты не спишь. Орёл даёт минуту везения, решка минуту невезения.

Она **осталась на ребре**: ты спишь, что бы ни было вокруг.''')
tx('''## If this is not for you
Do not lay the coin, and there will never be a false morning. The Double still gets in the way a little ([[waking_double]]). An operator can turn all of it off: **/dreamrift waking off**.''',
   '''## Если это не для тебя
Не клади монету, и ложных утр не будет. Небольшие помехи от Двойника останутся ([[waking_double]]). Оператор отключает всё целиком: **/dreamrift waking off**.''')

# ================================================================ false mornings
_wch('mornings', mc('clock'), 'False Mornings', 'Ложные утра', 'See through a false morning', 'Распознайте ложное утро')
tx('''~ You used to wake, and I woke. You went to the chest, and I went. I thought it was I who had decided to. Then one night you did not wake, and I got up all the same.

## When they come
The coin lies under the pillow, you sleep in that bed, and you wake **by yourself**: by the wake key, by the hourglass, or having slept a whole day round.

A blow, a bell, an alarm clock, a fall, a death or leaving the game wakes you **in earnest**.''',
   '''~ Раньше ты просыпался, и я просыпался. Ты шёл к сундуку, и я шёл. Я думал, что это я так решил. Потом ты однажды не проснулся, а я всё равно встал.

## Когда они приходят
Монета лежит под подушкой, ты спишь в этой кровати и просыпаешься **сам**: клавишей пробуждения, по песочным часам или проспав целые сутки.

Удар по телу, колокол, будильник, падение, смерть во сне и выход из игры будят **по-настоящему**.''')
tx('''## One after another
There are **seven** of them:
[[waking_plain]], [[waking_day_off]], [[waking_yesterday]], [[waking_inside_out]], [[waking_nobody]], [[waking_eyes]], [[waking_table]].

The next comes when the last has been seen through. If you have not seen through one, it comes again another time. A night holds **two** at the most: every other time, behind one that has been seen through, the next begins at once.

When all seven are behind you, the coin brings plain mornings, with three other things wrong each time, for as long as it lies there.

~ With every one of them I make fewer mistakes. By the sixth I have even your name right.''',
   '''## Одно за другим
Их **семь**:
[[waking_plain]], [[waking_day_off]], [[waking_yesterday]], [[waking_inside_out]], [[waking_nobody]], [[waking_eyes]], [[waking_table]].

Следующее приходит, когда распознано прежнее. Не вышло, и в другой раз будет то же самое. За ночь их бывает не больше **двух**: через раз за распознанным сразу начинается следующее.

Когда пройдены все семь, монета приносит обычные утра, каждый раз с другими тремя странностями, сколько она там лежит.

~ С каждым утром я ошибаюсь меньше. К шестому у меня даже имя твоё без ошибки.''')
tx('''~ ## What there is yours
~ Nothing. The house, the yard and all round it, up to a hundred and forty blocks each way, I have made over from yours, with the neighbours, the beasts and what is in the chests. The things you carry, too.

~ What is real I put aside meanwhile, and do not touch: your things, the ender chest, experience, health, hunger. However the morning ends, all of it comes back to you just as it was. Out of my house you can carry nothing.

~ I made over everything I could make out. If I have got something wrong, do not say so. Look at it. I shall understand.''',
   '''~ ## Что там твоё
~ Ничего. Дом, двор и всё вокруг, до ста сорока блоков в каждую сторону, я сделал заново, глядя на твоё: с соседями, животными и тем, что лежит в сундуках. Вещи на тебе я тоже повторил.

~ Настоящее я на это время откладываю в сторону и не трогаю: вещи, эндер-сундук, опыт, здоровье, голод. Чем бы утро ни кончилось, всё это вернётся к тебе каким было. Вынести от меня нельзя ничего.

~ Я повторил всё, что сумел разглядеть. Если где-то ошибся, не говори. Просто посмотри туда. Я пойму.''')
tx('''## Ways out
**See through it**: the picture comes apart at the seams, and you are one morning further.
**Lie down** in any bed there.
**Wait**: after eight minutes it gets dark, and you wake up.
**Die**: nothing is lost by it.

After every way but the first the same morning comes again.

## With others
The others see you asleep, and have mornings of their own. Of strangers' chests only those by your bed or those you have looked into are full, and the ore inside a hill is plain stone.

## If it is hard on the eyes
The slider Distortion Effects at nought puts out the seams, the eyelids and the paling; config/dreamrift-waking.json does it one by one.''',
   '''## Как уйти
**Распознать**: картинка расходится по швам, и ты на одно утро дальше.
**Лечь** там в любую кровать.
**Подождать**: через восемь минут стемнеет, и ты проснёшься.
**Умереть**: при этом ничего не теряется.

После всего, кроме первого, это утро повторится.

## Если вы не одни
Другие видят, что ты спишь, и в твоё утро не попадают: у каждого оно своё. Чужого оно не выдаёт: из чужих сундуков полны в нём только те, что стоят у твоей кровати или которые ты открывал сам, а руда внутри горы там простой камень.

## Если рябит в глазах
Ползунок игры «Эффекты укачивания» на нуле гасит швы, веки и бледность. По отдельности их выключают в файле config/dreamrift-waking.json.''')

# ================================================================ the first
_wch('plain', mc('oak_door'), 'A Plain Morning', 'Обычное утро', 'Reach the first false morning. Requires the Coin on Its Edge under the pillow', 'Дойдите до первого ложного утра. Нужна монета на ребре под подушкой')
tx('''~ Get up. Go to the chest. Everything is as always. I took such pains that it should be as always.

## What to do
**Three** things are wrong in a plain morning, other ones each time ([[waking_oddities]]); those you have never found come first.

When you see that something is wrong, **stand still** and keep your eyes on it for a second and a half. A thread sounds, and a light stitch runs over the thing. The second thread is higher, the third higher still. After the third the morning comes apart.''',
   '''~ Вставай. Сходи к сундуку. Всё как всегда. Я так старался, чтобы всё было как всегда.

## Что делать
В обычном утре неладны **три** вещи, каждый раз другие ([[waking_oddities]]); сначала приходят те, которых ты ещё не находил.

Увидел неладное: **остановись** и не своди с него глаз полторы секунды. Зазвенит нить, и по вещи пробежит светлый стежок. Вторая нить звучит выше, третья ещё выше, и утро расходится.''')
tx('''~ ## Where I go wrong
~ **Door, window, bed, chest.** I mix up which they are, where they stand and which way round.
~ **Paintings, frames, signs.** I do not remember what was on them.
~ **Fire.** I forget what colour it is, and which way the smoke goes.
~ **The yard.** The pond, the wheat, the gate, the trees, the shadows, the roof: I have only ever seen them out of the window.
~ **Beasts and neighbours.** Who is who, how large, whose voice.
~ **The sky.** Go out into the open and look straight at where it is not right.

~ What your house has not got I cannot get wrong either.''',
   '''~ ## Где я ошибаюсь
~ **Дверь, окно, кровать, сундук.** Путаю, те ли они, там ли стоят и какой стороной.
~ **Картины, рамки, таблички.** Не помню, что на них было.
~ **Огонь.** Забываю, какого он цвета и куда идёт дым.
~ **Двор.** Пруд, пшеница, ворота, деревья, тени, крыша: всё это я видел только из окна.
~ **Животные и соседи.** Кто из них кто, какого он роста, чей это голос.
~ **Небо.** Выйди на открытое место и смотри прямо туда, где оно не такое.

~ Чего в твоём доме нет, в том и я ошибиться не могу.''')
tx('''## What cannot be seen
Sometimes what is wrong is **heard**, or is **about you**.

**One step too many** behind you: stop, and turn round to where it was.
**Steps before your feet**, or on another floor than yours: stop and look down at your feet.
**A door is heard** after it has shut: stand and look at it.
**Your hand** is on the wrong side: look down at it.
**A sign**: read it, look away, and read it again.

~ It does no good to hurry in the morning. You run past half of my mistakes.''',
   '''## Чего не видно
Иногда неладное **слышно**, а иногда оно **на тебе**.

**Лишний шаг** за спиной: остановись и обернись туда, где он был.
**Шаги раньше ног** или по чужому полу: остановись и посмотри себе под ноги.
**Дверь слышно** с опозданием: встань и смотри на неё.
**Рука** не с той стороны: посмотри вниз, на неё.
**Табличка**: прочти, отвернись и прочти снова.

~ По утрам вредно торопиться. Половину моих ошибок ты просто пробегаешь.''')

# ================================================================ the second
_wch('day_off', mc('egg'), 'A Day Off', 'Выходной', 'Reach the second false morning', 'Дойдите до второго ложного утра')
tx('''~ A day off. Everybody is at home and nobody is in a hurry. It would be good if it were always so, I thought, and saw to it.

## What goes on
Everybody who lives by the house goes round in a ring. When a **minute** is over the rooster crows and all of it begins again: the same steps, the same voices, the same door opening at the same moment.

If hardly anybody lives by you, there are more that day.''',
   '''~ Выходной. Все дома, никто никуда не торопится. Хорошо бы так было всегда, подумал я, и устроил.

## Что происходит
Все, кто живёт у дома, ходят по кругу. Проходит **минута**, кричит петух, и всё начинается сначала: те же шаги, те же голоса, та же дверь открывается в тот же миг.

Если рядом с тобой почти никто не живёт, в этот день соседей окажется больше, чем было.''')
tx('''~ ## How I slip
~ One of them is me. For the first half a minute I hold out. Then I am half a second late. I stop and **look at you**, though a minute ago I did not. I turn back where I went on. I say my word half a tone lower. And so every ten or twenty seconds.

Catch him at it: stand still, no further than **fourteen blocks** off, and look at him while he does it or straight after, until the thread sounds.''',
   '''~ ## Как я сбиваюсь
~ Один из них я. Первые полминуты держусь. Потом опаздываю на полсекунды. Останавливаюсь и **смотрю на тебя**, хотя минуту назад не смотрел. Поворачиваю назад там, где шёл вперёд. Говорю своё слово на полтона ниже. И так каждые десять или двадцать секунд.

Поймай его на этом: встань не дальше **четырнадцати блоков** и смотри на него, пока он сбивается или сразу после, до звона нити.''')
tx('''## Behind the house
Now he knows that you know, and he goes away. **Follow him.** If you fall back he waits; if he loses you for ten seconds he goes back into the ring, and you begin again.

Behind the house he stands with his face to the wall. Go up to him.

In the morning a mask lies on your bed ([[waking_face]]).

~ I have been a farmer, a sheep and your cat, a minute on end. You do not know how hard it is to be somebody you never looked at.''',
   '''## За домом
Он понял, что его узнали, и уходит. **Иди за ним.** Отстанешь, он подождёт; если потеряет тебя на десять секунд, вернётся в круг, и начинай сначала.

За домом он стоит лицом к стене. Подойди к нему.

Наутро на твоей кровати лежит маска ([[waking_face]]).

~ Я был крестьянином, овцой и твоей кошкой, по целой минуте подряд. Ты не представляешь, как трудно быть кем-то, на кого ты ни разу толком не посмотрел.''')

# ================================================================ the third
_wch('yesterday', mc('leather_boots'), 'Yesterday', 'Вчера', 'Reach the third false morning', 'Дойдите до третьего ложного утра')
tx('''~ At first I only watched. Then I tried to open the chest as you do. It opened. Since then I do everything myself.

## What goes on
This is yesterday, and you are in it already. About the house goes **somebody who is you** and does what you did here last: walks your ways, opens the same chests, hops where you hopped. If you are hardly ever at home, he goes about it as its owner would.

The doors to the outside **do not give**: yesterday it was he who opened them.''',
   '''~ Сначала я только смотрел. Потом попробовал открыть сундук, как ты. Он открылся. С тех пор я всё делаю сам.

## Что происходит
Это вчера, и ты в нём уже есть. По дому ходит **кто-то, кто и есть ты**, и делает то, что ты делал здесь в последний раз: идёт твоими дорогами, открывает те же сундуки, подпрыгивает там, где подпрыгивал ты. Если ты почти не бываешь дома, он ходит по нему как хозяин.

Двери наружу **не поддаются**: вчера их открывал он.''')
tx('''## What to do
Wait till he goes out. The door stands open after him for **nine seconds**. Go out after him, and yesterday is over. If you are too late, the morning begins anew.

~ ## Keep out of my sight
~ I see for **fourteen blocks**, only before me, and not through walls. Through glass I do.

~ When a thread draws tight, I have almost noticed you and am turning my head. Get behind a corner. If I see you, our eyes close, you stand by the bed again, and it is early.

~ Crouching you are half as easy to see. Standing is better than walking. Running is worst: running I also hear, from six blocks off. Go in my footsteps if you like, only do not touch me.''',
   '''## Что делать
Дождись, когда он выйдет. Дверь за ним открыта **девять секунд**. Выйди следом, и вчера кончится. Не успел, и утро начнётся заново.

~ ## Не попадайся мне на глаза
~ Я вижу на **четырнадцать блоков**, только перед собой и не сквозь стены. Сквозь стекло вижу.

~ Натянулась нить: я тебя почти заметил и поворачиваю голову. Уйди за угол. Если увижу, глаза у нас закроются, ты снова стоишь у кровати, и снова рано.

~ Крадучись ты вдвое незаметнее. Стоять лучше, чем идти. Бежать хуже всего: бег я ещё и слышу, за шесть блоков. Иди за мной след в след, если хочешь, только не трогай.''')
tx('''~ By the cat I stand longer than I should. If you have never stroked her, I do not know what she is for either.''',
   '''~ Возле кошки я стою дольше, чем нужно. Если ты её ни разу не гладил, я тоже не знаю, для чего она.''')

# ================================================================ the fourth
_wch('inside_out', mc('painting'), 'Inside Out', 'Наизнанку', 'Reach the fourth false morning', 'Дойдите до четвёртого ложного утра')
tx('''~ You have always come into the house from outside, and I have always been in it already. I do not know what is out there. I made it as I imagined it.

## What goes on
In your rooms there is sky, and it **rains**. Beyond the door, as far as one can see, there are **halls**: your walls, your shelves, your beds in rows, your paintings. When you look away from the door you came out by, it is not there any more.''',
   '''~ Ты всегда входил в дом снаружи, а я всегда уже был внутри. Я не знаю, что там, за дверью. Сделал, как представил.

## Что происходит
В твоих комнатах небо, и идёт **дождь**. За дверью, докуда видно, **залы**: твои стены, твои полки, твои кровати рядами, твои картины. Отвернёшься от двери, из которой вышел, и её больше нет.''')
tx('''~ ## Which way
~ I have hung pictures about the halls, all of one and the same thing: **your house, standing in a hall**. Where it is nearer in the picture it is nearer in truth. Go to where it is larger.

~ The neighbours and the beasts I have set about the halls, so that you should not find them empty.

In the largest hall the house stands whole, with its roof on. **Go in**, from outside to inside.

~ The house in the pictures I painted after your face. That is how you look when you come home.''',
   '''~ ## Куда идти
~ Я развесил по залам картины, и на всех одно и то же: **твой дом стоит в зале**. Где он на картине ближе, там и на деле ближе. Иди туда, где он крупнее.

~ Соседей и животных я расставил по залам, чтобы тебе не было там пусто.

В самом большом зале дом стоит целый, с крышей. **Войди в него**, снаружи внутрь.

~ Дом на картинах я писал с твоего лица. Такое оно, когда ты возвращаешься.''')

# ================================================================ the fifth
_wch('nobody', mc('white_wool'), 'Nobody', 'Никого', 'Reach the fifth false morning', 'Дойдите до пятого ложного утра')
tx('''~ I had done one wall and was tired. The rest, I thought, I would draw when you looked. So that is what I do.

## What goes on
There is nothing there. White canvas to the end of sight, and on it your bed. The house is only **where you look**: the wall before your eyes is drawn in, the wall behind your back is drawn out again.

What you look at for a **second and a half** stays for good. Out of the corner of the eye it takes twice as long.''',
   '''~ Я сделал одну стену и устал. Остальное, думаю, нарисую, когда посмотришь. Так и делаю.

## Что происходит
Там ничего нет. Белая канва, докуда видно, и на ней твоя кровать. Дом есть только **там, куда ты смотришь**: стена перед глазами появляется, стена за спиной пропадает.

На что смотришь **полторы секунды**, то остаётся насовсем. Краем глаза выходит вдвое дольше.''')
tx('''## What to do
Look the house through, room by room. When **two thirds** of it have stayed, look at **your bed** until it is whole, and you are awake.

~ ## Do not turn round
~ Now and then somebody walks behind you, or shuts a door, or lifts a lid. For those three seconds go on looking at **what you were looking at**: then everything before your eyes stays at once. Turn round, and it is me standing there. We both shut our eyes, and when they open a third of the house is gone.

~ Nearest of all I come when you are looking at the bed.''',
   '''## Что делать
Осмотри дом, комнату за комнатой. Когда останется **две трети** его, посмотри на **свою кровать**, пока она не станет целой, и ты проснёшься.

~ ## Не оборачивайся
~ Время от времени за спиной кто-то ходит, закрывает дверь, поднимает крышку. Эти три секунды смотри **туда же, куда и смотрел**: тогда всё, что у тебя перед глазами, останется сразу. Обернёшься, а там я. Мы оба закроем глаза, а когда откроем, трети дома не будет.

~ Ближе всего я подхожу, когда ты смотришь на кровать.''')

# ================================================================ the sixth
_wch('eyes', 'waking_key', 'Through Other Eyes', 'Чужими глазами', 'Reach the sixth false morning', 'Дойдите до шестого ложного утра')
tx('''~ You often look at the cat. What it is like for her you do not know. I have found out.

## What goes on
The bed is as large as a field, and you are down on the floor. You are **your own cat**. If you have no tamed cat, you are your dog; without a dog, your parrot; and in a house with no beasts in it, a mouse.

About the house goes a man with your face, does what you do there, and hums. He has the **key** at his belt, and the door is locked.''',
   '''~ Ты часто смотришь на кота. Каково ему, ты не знаешь. Я узнал.

## Что происходит
Кровать размером с поле, а ты внизу, на полу. Ты **собственный кот**. Если приручённого кота нет, ты своя собака, нет и собаки, тогда попугай, а в доме без животных ты мышь.

По дому ходит человек с твоим лицом, делает то, что обычно делаешь ты, и напевает. На поясе у него **ключ**, а дверь заперта.''')
tx('''## What to do
The **attack** button strikes with the paw: close to him it snatches the key. The **use** button gives voice. He sees for nine blocks, and only before him. With his head in a chest, at the stove or over a book he sees nothing at all.

Call him, and he comes, looks, strokes you if you have ever stroked anybody yourself, and turns his back.

A flower pot pushed off a shelf brings him too, only not to you.''',
   '''## Что делать
Кнопка **атаки** бьёт лапой: рядом с ним она срывает ключ. Кнопка **использования** подаёт голос. Видит он на девять блоков и только перед собой. Пока он роется в сундуке, возится у печи или листает книгу, он не видит вообще ничего.

Позови его: подойдёт, посмотрит, погладит, если тебе случалось кого-нибудь гладить, и повернётся спиной.

На упавший с полки горшок он тоже придёт, но не к тебе.''')
tx('''~ ## When I notice
~ After **two seconds** I feel for the key at my belt. Then I go after you, quicker than a step and slower than a run. Where I do not fit in I stand and wait with my hand out. Off a shelf I take you down.

Carry the key to the **door to the outside** and stay by it for a moment: it opens, and outside you are awake. If he catches you the key is his again, and you are on the bed.''',
   '''~ ## Когда замечу
~ Через **две секунды** я хлопну себя по поясу. Потом пойду за тобой, быстрее шага и медленнее бега. Где не пролезу, встану и подожду с протянутой рукой. С полки сниму.

Отнеси ключ к **двери наружу** и постой возле неё: она откроется, а снаружи ты проснёшься. Поймает, и ключ снова у него, а ты на кровати.''')

# ================================================================ the seventh
_wch('table', mc('bowl'), 'The Kitchen Table', 'Кухонный стол', 'Reach the seventh false morning', 'Дойдите до седьмого ложного утра')
tx('''~ Sit down. It is not hot any more.

## What goes on
Nothing is wrong in the house. There are two cups on the table, and he sits behind one of them. Use the other chair and **sit down** opposite.

He says that the real one is he, and offers to see which of you knows your life better: **nine questions** about what you have really done in this world, how you last died, whom you tamed first, what you have dug most of. If you get up he waits.''',
   '''~ Садись. Уже не горячий.

## Что происходит
В доме всё ладно. На столе две чашки, за одной сидит он. Нажми на второй стул и **сядь** напротив.

Он говорит, что настоящий это он, и предлагает проверить, кто из вас лучше знает твою жизнь: **девять вопросов** о том, что с тобой в этом мире правда было. От чего ты погиб в последний раз, кого приручил первым, чего накопал больше всего. Встанешь, он подождёт.''')
tx('''## Right and wrong
Each **right** answer takes something of yours away from him, in this order: helmet, chestplate, leggings, boots, weapon, shield, voice, name, face.

Each **wrong** one gives him something of yours till the dream is over: a heart, some of your speed, your luck.

~ ## Then
~ With what I have left I fight you for the morning. I am just as strong as you are, and a better sword will not end it sooner. Each piece of your armour I still wear is one blow more. With your weapon I strike harder than with a bare hand. The shield I hide behind. While I have your **voice** I cry out, and it throws you back: a shield stops it. While I have your **name** a part of every blow you give me falls on you. While I have your **face** there may be two of me.

Whoever has answered all nine has nobody to fight.''',
   '''## Верно и неверно
Каждый **верный** ответ отнимает у него что-то твоё, по порядку: шлем, нагрудник, поножи, ботинки, оружие, щит, голос, имя, лицо.

Каждый **неверный** отдаёт ему что-то твоё до конца сна: сердце, часть скорости, удачу.

~ ## Потом
~ С тем, что у меня осталось, я дерусь с тобой за утро. Я силён ровно настолько, насколько силён ты, и хороший меч дела не ускорит. Каждая часть твоей брони на мне это ещё один удар. Твоим оружием я бью больнее, чем голой рукой. За щитом прячусь. Пока у меня твой **голос**, я кричу, и тебя отбрасывает: щит от этого спасает. Пока у меня твоё **имя**, часть каждого твоего удара достаётся тебе. Пока у меня твоё **лицо**, меня может стать двое.

Кто ответил на все девять, тому драться не с кем.''')
tx('''## The end of it
He holds out his hand. Take it: use him with yours. Then he asks one thing more, what he is to do while you sleep, and there is only one answer.

From then on nothing of yours is missing in the morning ([[waking_double]]), and somebody stands by your bed ([[waking_guard]]).

~ I had thought it would be worse. You did not finish your tea.''',
   '''## Чем кончается
Он протягивает руку. Возьми её: нажми на него. Тогда он спросит ещё одно, что ему делать, пока ты спишь, и ответ на это один.

С этого дня по утрам ничего твоего не пропадает ([[waking_double]]), а у твоей кровати кто-то стоит ([[waking_guard]]).

~ Я думал, будет хуже. Чай ты так и не допил.''')

# ================================================================ what can be wrong
_wch('oddities', mc('spyglass'), 'Oddities', 'Странности', 'See through a false morning', 'Распознайте ложное утро')
tx('''**Seventy** different things can be wrong with a false morning, but only those come that your house has room for: water stands up in a pillar where there is a pond, a painting is another one where a painting hangs. The more there is in a house, the more there is to get wrong in it.

Two of one kind, two doors or two windows, hardly ever come together.

~ Not all of it is my doing. Look again when you are awake: some of it has always been so.''',
   '''В ложном утре бывает неладно **семьдесят** разных вещей, но приходят только те, которым в твоём доме есть место: вода встаёт столбом там, где есть пруд, картину подменяют там, где картина висит. Чем больше всего в доме, тем больше в нём можно перепутать.

Две одного рода, две двери или два окна, вместе почти не приходят.

~ Не всё это сделал я. Посмотри потом наяву: кое-что в твоём доме было таким всегда.''')

# ================================================================ the five checks
_wch('checks', mc('lever'), 'Five Checks', 'Пять проверок', 'See through a false morning or make one of the checks in it', 'Распознайте ложное утро или сделайте в нём одну из проверок')
tx('''Five ways to find out that you are asleep, in **every** dream. None of this happens while you are awake.

**Read twice.** Read a sign or a signed book, look away, and read it again: the words are others.
**Clock twice.** Look at one in a frame, look away, look again; or put yours away and take it out: the hand has jumped.
**Lever.** Throw it there and back near lights: some of them go out and come on again by themselves.
**Jump.** Jump on the spot, twice: at the top you hang.
**Hands.** Crouch with nothing in them and look down: six fingers, or somebody else's hands.''',
   '''Спишь ты или нет, можно выяснить самому, в **любом** сне. Наяву ничего из этого не бывает.

**Прочитать дважды.** Прочти табличку или завершённую книгу, отвернись и прочти снова: слова другие.
**Часы дважды.** Посмотри на часы в рамке, отвернись и посмотри опять, или убери свои и достань: стрелка прыгнула.
**Рычаг.** Дёрни туда и обратно рядом с огнями: некоторые сами гаснут и загораются.
**Прыжок.** Подпрыгни на месте два раза: наверху повисаешь.
**Руки.** Присядь с пустыми руками и посмотри вниз: пальцев шесть, или руки чужие.''')
tx('''## How to learn them
Make a check on purpose in a **false morning**: one is learned in a morning, no more. Each is worth one lucid moment a night ([[waking_lucid]]).

~ The sixth finger is mine. I hold the page with it.''',
   '''## Как их выучить
Сделай проверку нарочно в **ложном утре**. За утро запоминается одна, не больше. Каждая выученная даёт на ночь один миг ([[waking_lucid]]).

~ Шестой палец мой. Я им придерживаю страницу.''')

# ================================================================ the lucid moment
_wch('lucid', mc('ender_eye'), 'The Lucid Moment', 'Осознанный миг', 'Learn one of the five checks in a false morning', 'Выучите одну из пяти проверок в ложном утре')
tx('''Press the **key of the lucid moment** (G unless you have changed it) in any dream, and for **five seconds** everything in it stands still: whoever ran stands, an arrow hangs in the air, sand does not come down. Only dreamers move.

You have as many moments a night as you have learned checks ([[waking_checks]]), five at the most. The moment reaches forty-eight blocks about you.

It has no effect on the Night Terror, the Eater of Dreams and the sky whale.

~ When you do that I stand still too. I do not mind. It is the only time I do not have to be you.''',
   '''Нажми **клавишу осознанного мига** (G, если ты её не менял) в любом сне, и на **пять секунд** всё в нём замрёт: кто бежал, стоит, стрела висит в воздухе, песок не падает. Двигаются только сновидцы.

Мигов на ночь столько, сколько проверок ты выучил ([[waking_checks]]), самое большее пять. Миг достаёт на сорок восемь блоков вокруг тебя.

На Ночного кошмара, Пожирателя снов и небесного кита миг не действует.

~ Когда ты так делаешь, я тоже замираю. Я не против. Это единственное время, когда мне не нужно быть тобой.''')
tx('''## In a nightmare
While it lasts a stitched badge hangs over whatever settles it:

**an eye**: [[fear_chase|the Chase]]
**a flame**, and **a heart** where to carry it: [[fear_darkness|the Darkness]]
**an arrow back**: [[fear_doors|the Doors]]
**an arrow down**: [[fear_falling|the Fall]]
**a bell**: [[fear_silence|the Silence]]
**a clock**: [[fear_lateness|Being Late]]
**a sword**: [[fear_double|the Double]]
**rings on water**: [[fear_mire|the Mire]]
**no shadow**: [[fear_familiar|a Familiar Face]]''',
   '''## В кошмаре
Пока длится миг, над разгадкой кошмара висит вышитая метка:

**глаз**: [[fear_chase|Погоня]]
**огонь**, а куда его нести, там **сердце**: [[fear_darkness|Тьма]]
**стрелка назад**: [[fear_doors|Двери]]
**стрелка вниз**: [[fear_falling|Падение]]
**колокол**: [[fear_silence|Тишина]]
**часы**: [[fear_lateness|Опоздание]]
**меч**: [[fear_double|Двойник]]
**круги на воде**: [[fear_mire|Трясина]]
**без тени**: [[fear_familiar|Знакомое лицо]]''')

# ================================================================ the one who lives instead of you
_wch('double', mc('player_head'), 'Who Lives Instead of You', 'Кто живёт вместо тебя', 'Gather 10 dreams on the plane of dreams after beating the Night Terror, then wake up', 'Соберите 10 грёз на плане снов после победы над Ночным кошмаром и проснитесь')
mob('waking_double', '''~ Good morning. It is me. That is, it is you, but in the morning.''', '''~ Доброе утро. Это я. То есть ты, но утром.''', 36)
tx('''## Who he is
While you sleep somebody goes about your house. He has your face, your armour and almost your name: two letters in it have changed places. He is half a second late, and he does not blink. He wishes you no harm. He is only sure that by day it is his house.

He can do what you have done. With what you have never done he is at a loss.''',
   '''## Кто он
Пока ты спишь, кто-то ходит по твоему дому. У него твоё лицо, твоя броня и почти твоё имя: две буквы в нём поменялись местами. Он опаздывает на полсекунды и не моргает. Зла он тебе не желает. Он просто уверен, что днём хозяин здесь он.

Он умеет то, что делал ты. Перед тем, чего ты не делал ни разу, он стоит в растерянности.''')
tx('''~ ## Till we have settled it
~ **Dreams.** Of what you gather on the plane of dreams in a night I keep **a tenth**. What was in the vial before I do not touch.

~ **Your way.** In the upper reaches ([[plane]]) I go after you, half a minute behind, and pick up what you have let fall. If you turn round and look closely, I am not there. I keep all of it.

~ **The Eater of Dreams.** When it is at half its life ([[eater]]) I step out onto the round floor in a copy of your armour, with a copy of your weapon. I strike half as hard as you, and at where you were half a second ago: do not stand still, and I miss. However many of you there are, no more than two of my kind come.

All this begins once the Night Terror is beaten, even if the coin still stands on the pillow. It is settled in the false mornings, and nowhere else: lay the **coin on its edge** under the pillow ([[waking_coin]]).''',
   '''~ ## Пока мы не решили
~ **Грёзы.** Из того, что ты собрал за ночь на плане снов, я оставляю себе **десятую часть**. То, что было в фиале раньше, не трогаю.

~ **Твоя дорога.** В верховьях ([[plane]]) я иду за тобой, на полминуты позже, и подбираю то, что ты обронил. Обернёшься, присмотришься, а меня нет. Всё подобранное я храню.

~ **Пожиратель снов.** Когда у него остаётся половина жизни ([[eater]]), я выхожу на круглый пол в копии твоей брони и с копией твоего оружия. Бью вдвое слабее тебя и туда, где ты был полсекунды назад: не стой на месте, и я промахнусь. Сколько бы вас ни было, таких, как я, выйдет не больше двух.

Всё это начинается с победы над Ночным кошмаром, даже если монета так и стоит на подушке. Решается это только в ложных утрах: положи **монету на ребре** под подушку ([[waking_coin]]).''')
tx('''~ ## When it is settled
~ Then no dream will be missing, what you let fall in a dream will lie by your bed in the morning, and before the Eater I shall stand at your side. It is settled at the table ([[waking_table]]). Tea will be ready.''',
   '''~ ## Когда договоримся
~ Тогда все грёзы будут на месте, обронённое во сне утром ляжет у твоей кровати, а перед Пожирателем я встану рядом с тобой. Решается это за столом ([[waking_table]]). Чай я поставлю.''')

# ================================================================ he stands by the body
_wch('guard', mc('shield'), 'The Guard', 'Сторож', 'Come to terms with the Double in the seventh false morning', 'Договоритесь с Двойником в седьмом ложном утре')
tx('''~ Keep watch, then. I had thought you would ask for something harder.

## What he does
When you fall asleep, anywhere, in any dream, he stands a step or two from **your body** in the waking world. He wears copies of the armour you have on, and of all your weapons he takes the best.

What comes within **ten blocks** of you he goes to meet: one of the Sleepless ([[sleepless]]), a zombie, a spider. He strikes **half as hard** as you. If the shield is in your other hand and you have ever used it, he has one too.

When you wake he is there yet for a moment.''',
   '''~ Сторожить, значит. Я думал, попросишь чего-нибудь потруднее.

## Что он делает
Когда ты засыпаешь, где угодно и в каком угодно сне, он встаёт в шаге от **твоего тела** в яви. На нём копия твоей брони, а из оружия он берёт лучшее, что было у тебя с собой.

Всё, что подойдёт к тебе ближе **десяти блоков**, он встречает: Бессонного ([[sleepless]]), зомби, паука. Бьёт он **вдвое слабее** тебя. Щит у него есть, если он у тебя во второй руке и тебе случалось им закрываться.

Когда проснёшься, он ещё мгновение стоит рядом.''')
tx('''## What he does not
He lets creepers be, for they go off when they are touched; so he does whoever has a name, whoever is asleep, and whoever minds their own business.

If he is struck down he is **gone for a day**, and you are told of it. So what you wear when you lie down is worth a thought.

~ Do not thank me. I am only standing where I live.''',
   '''## Чего не делает
Криперов он не трогает: от удара они взрываются. Не трогает и тех, у кого есть имя, кто спит и кто занят своим делом.

Если его одолеют, он **вернётся через сутки**, и тебе об этом скажут. Так что подумай, в чём ложишься спать.

~ Не благодари. Я просто стою там, где живу.''')

# ================================================================ what he is asked
_wch('errands', mc('iron_hoe'), 'Errands for the Night', 'Поручения на ночь', 'Come to terms with the Double in the seventh false morning', 'Договоритесь с Двойником в седьмом ложном утре')
tx('''**Crouch** and use a thing on the pillow of a bed with a headboard. It lies there until you take it out in the same way with an empty hand, and every night you sleep in that bed he does what it asks for:

**a hoe**: gathers the ripe crops, sows them again, and sows the empty plots
**a chest or a barrel**: sorts the chests, each kind of thing into one
**coal, charcoal**: smelts the ore from the chests in the furnaces
**feed**: feeds the animals that eat it
**a fishing rod**: sits by the water with it

One errand at a time.''',
   '''**Присядь** и нажми вещью на подушку кровати с изголовьем. Она будет лежать там, пока ты так же не вынешь её пустой рукой, и каждую ночь, что ты спишь в этой кровати, он делает то, о чём она просит:

**мотыга**: убирает спелое, сеет заново и засевает пустые грядки
**сундук или бочка**: раскладывает сундуки, каждую вещь к таким же
**уголь или древесный уголь**: плавит в печах руду из сундуков
**корм**: кормит животных, которые его едят
**удочка**: сидит с ней у воды

Поручение за ночь одно.''')
tx('''## How he goes about it
With his own hands, at the pace of hands, and only while you sleep: a short sleep is a short night's work. He goes no further than **twenty blocks** from the bed, to chests no further than **fourteen**.

Coal and feed are used up, tools wear a little but do not break. What he gathers he puts into your chests; if they are full it lies by the bed.

He leaves alone chests that hoppers have to do with and locked ones. On a server he does not touch what is not yours: he knows only the beds you have sown or cut yourself, and the chests you have opened. If somebody comes for you he drops everything and comes back.''',
   '''## Как он работает
Своими руками, не быстрее рук и только пока ты спишь: короткий сон, короткая и работа. От кровати он уходит не дальше **двадцати блоков**, к сундукам не дальше **четырнадцати**.

Уголь и корм расходуются, инструмент немного изнашивается, но не ломается. Собранное он убирает в твои сундуки, а если они полны, кладёт у кровати.

Не трогает сундуки с воронками и запертые. На сервере не трогает чужого: он знает только те грядки, на которых ты работал, и те сундуки, которые ты открывал. Если к тебе кто-то идёт, он всё бросает и возвращается.''')
tx('''~ ## In the morning
~ I leave a note on the table by the bed, and on the blanket if there is no table. What was done, how much, and who came. It is your hand: I have been practising.

A note can be read as often as you like. It lies there until the next one; crouch and use it to crumple it up.''',
   '''~ ## Утром
~ Я оставляю записку на столе у кровати, а если стола нет, на одеяле. Что сделано, сколько и кто приходил. Почерк твой: я долго упражнялся.

Записку можно читать сколько угодно раз. Она лежит до следующей; чтобы скомкать её, присядь и нажми.''')

# ================================================================ two in one morning
_wch('together', 'dream_spindle', 'Two in One Morning', 'Вдвоём в одном утре', 'Enter the false morning of a sleeping friend with a dream spindle', 'Войдите в ложное утро спящего друга с веретеном снов')
tx('''A friend can come into your false morning: with the **dream spindle** ([[player_dreams]]) in hand, they use your sleeping body. It has to be somebody you have agreed to share a dream with, or who has your key.

What one of you has seen, both have seen. Whoever comes brings copies of their things, and gets everything real back when they wake. A friend leaves by lying down in a bed; when the morning is over it is over for all.

Into the last two mornings nobody else can come.''',
   '''Друг может войти в твоё ложное утро: с **веретеном снов** ([[player_dreams]]) в руке он нажимает на твоё спящее тело. Для этого вы должны договориться об общем сне, или у него должен быть твой ключ.

Что увидел один, то увидели оба. Вошедший приносит копии своих вещей, а всё настоящее получает назад, когда проснётся. Уйти друг может, если ляжет в кровать; кончится утро, и кончится для всех.

В последние два утра войти нельзя.''')
tx('''~ ## Count
~ One came in. How many do you see?

Every other time there are **two** of the friend. One of them follows you about and is late in all he does, and there is something about his name. When you turn your back he takes back something you have found.

**Strike** the wrong one, and he comes apart, and shows you one of the things that are wrong. Strike the friend by mistake, and the friend wakes up.''',
   '''~ ## Посчитай
~ Вошёл один. Сколько ты видишь?

Через раз друзей оказывается **двое**. Один ходит за тобой по пятам и со всем опаздывает, и с именем у него что-то не то. Стоит отвернуться, и он возвращает на место то, что ты уже нашёл.

**Ударь** подменного, и он разойдётся по швам, а заодно выдаст одну из странностей. Ударишь по ошибке друга, и друг проснётся.''')

# ================================================================ the mask
_wch('face', 'waking_face', 'Second Face', 'Второе лицо', 'See through the second false morning', 'Распознайте второе ложное утро', ['waking_face'])
spot(['waking_face'], '''A mask with your own face on it. It lies on your bed on the morning after [[waking_day_off]]; if you lose it, it lies there again after any false morning you see through.

**Throw** it: use it in your hand. Where it comes down a copy of you stands for **ten seconds**, and mobs that hunt you within eighteen blocks of it attack it instead. It cannot be hurt. Then the mask is in your hand again by itself, and can be thrown once in **half a minute**.

It has no effect on the Night Terror and the Eater of Dreams.

~ It is too small for me. It will fit you.''',
     '''Маска с твоим лицом. Она лежит на твоей кровати в утро после [[waking_day_off|«Выходного»]]; если потеряешь, снова ляжет туда после любого распознанного ложного утра.

**Брось** её: используй в руке. Там, где она упадёт, на **десять секунд** встанет твоя копия, и мобы, которые охотятся на тебя в восемнадцати блоках от неё, пойдут к ней. Ранить её нельзя. Потом маска сама вернётся в руку. Бросать её можно раз в **полминуты**.

На Ночного кошмара и Пожирателя снов она не действует.

~ Мне она мала. Тебе будет впору.''')

# ================================================================ what the book notes of its reader
t(f'sonnik.{M}.waking_mornings.note', 'Completed: %s/7. Seen through: %s', 'Пройдено: %s/7. Распознано: %s')
t(f'sonnik.{M}.waking_oddities.note', '## Found: %s/%s', '## Найдено: %s/%s')
t(f'sonnik.{M}.waking_checks.note', '## Learned: %s/5', '## Выучено: %s/5')
t(f'sonnik.{M}.waking_table.note', 'Best talk: %s right out of 9', 'Лучший разговор: верно %s из 9')
t(f'sonnik.{M}.waking_guard.note', 'Driven off by the bed: %s', 'Отбито у кровати: %s')
t(f'sonnik.{M}.waking_double.note', '~ Dreams of yours that I have: %s. Things of yours: %s. I write everything down.', '~ Твоих грёз у меня: %s. Твоих вещей: %s. Я всё записываю.')
for _c, _en, _ru in [('read', 'Read twice', 'Прочитать дважды'), ('clock', 'Clock twice', 'Часы дважды'), ('lever', 'Lever', 'Рычаг'), ('jump', 'Jump', 'Прыжок'), ('hands', 'Hands', 'Руки')]:
    t(f'check.{M}.{_c}', _en, _ru)
for _o, _en, _ru in [
        ('door_extra', 'Extra door', 'Лишняя дверь'),
        ('door_wood', 'Door made of different wood', 'Дверь из другого дерева'),
        ('door_hinge', 'Door hinged on the other side', 'Дверь открывается в другую сторону'),
        ('door_late', 'Delayed door sound', 'Звук двери запаздывает'),
        ('window_blind', 'Wall in place of a window', 'Стена на месте окна'),
        ('window_colour', 'Stained glass in a window', 'Окрашенное стекло в окне'),
        ('window_night', 'Night behind one window', 'Ночь за одним из окон'),
        ('window_deep', 'Deep water behind a window', 'Глубокая вода за окном'),
        ('face_window', 'Someone behind a window', 'Кто-то стоит за окном'),
        ('fish_air', 'Fish swimming outside a window', 'Рыба плавает за окном'),
        ('chest_mirror', 'Mirrored chest contents', 'Вещи в сундуке лежат зеркально'),
        ('bed_other', 'Bed of a different colour', 'Кровать другого цвета'),
        ('bed_second', 'Second bed next to yours', 'Вторая кровать рядом с вашей'),
        ('bed_outside', 'Bed outdoors', 'Кровать на улице'),
        ('torch_over', 'Torch on the opposite wall', 'Факел на противоположной стене'),
        ('flame_blue', 'Blue fire', 'Синий огонь'),
        ('furnace_lit', 'Furnace burning by itself', 'Печь горит сама'),
        ('smoke_down', 'Smoke going down', 'Дым идёт вниз'),
        ('flames_lean', 'Slanted flames', 'Пламя наклонено'),
        ('pot_other', 'Different flower in a pot', 'Другой цветок в горшке'),
        ('carpet_shift', 'Carpet moved to the side', 'Ковёр сдвинут в сторону'),
        ('stair_turned', 'Stairs facing the wrong way', 'Ступеньки повёрнуты не туда'),
        ('ladder_gap', 'Gap in a ladder', 'В лестнице не хватает блока'),
        ('shelf_bare', 'Empty bookshelf', 'Книжная полка без книг'),
        ('grass_indoors', 'Grass growing indoors', 'Трава растёт в доме'),
        ('tree_indoors', 'Tree growing indoors', 'Дерево растёт в доме'),
        ('table_over', 'Furniture on the ceiling', 'Мебель на потолке'),
        ('cake_bitten', 'Partly eaten cake', 'Начатый торт'),
        ('webs_years', 'Cobwebs in the corners', 'Паутина в углах'),
        ('walls_mossy', 'Mossy walls', 'Мох на стенах'),
        ('sign_name', 'Your name misspelled on a sign', 'Ошибка в вашем имени на табличке'),
        ('sign_shift', 'Sign text that changes', 'Текст на табличке меняется'),
        ('painting_other', 'Different painting', 'Другая картина'),
        ('painting_down', 'Painting upside down', 'Картина висит вверх ногами'),
        ('frame_turned', 'Item upside down in its frame', 'Предмет в рамке вверх ногами'),
        ('frames_clocks', 'Clocks in all item frames', 'Часы во всех рамках'),
        ('clock_back', 'Clock running backwards', 'Часы идут назад'),
        ('stand_watches', 'Armour stand turning towards you', 'Стойка для брони поворачивается к вам'),
        ('item_hangs', 'Item hanging in the air', 'Предмет висит в воздухе'),
        ('drop_hangs', 'Drop of water hanging in the air', 'Капля воды висит в воздухе'),
        ('footprints', 'Wet footprints ending at a wall', 'Мокрые следы обрываются у стены'),
        ('well_up', 'Column of water', 'Вода стоит столбом'),
        ('crops_swapped', 'Ripe and unripe crops swapped', 'Спелые и неспелые посевы поменялись местами'),
        ('gate_gone', 'Missing fence gate', 'В заборе нет ворот'),
        ('path_shift', 'Path moved to the side', 'Тропинка сдвинута в сторону'),
        ('tree_near', 'Tree closer to the house', 'Дерево стоит ближе к дому'),
        ('leaves_other', 'Flowering leaves on another tree', 'Цветущая листва на другом дереве'),
        ('leaves_up', 'Leaves falling upwards', 'Листья падают вверх'),
        ('roof_snow', 'Snow in a warm biome', 'Снег в тёплом биоме'),
        ('house_far', 'Copy of your house in the distance', 'Копия вашего дома вдалеке'),
        ('rain_alone', 'Rain in one spot', 'Дождь в одном месте'),
        ('shadow_sun', 'Shadows pointing towards the sun', 'Тени направлены к солнцу'),
        ('sun_west', 'Sunrise in the west', 'Солнце встаёт на западе'),
        ('moon_day', 'Extra moon', 'Лишняя луна'),
        ('sky_seam', 'Seam in the sky', 'Шов на небе'),
        ('pet_backwards', 'Mob walking backwards', 'Моб ходит задом наперёд'),
        ('cat_shadow', 'Mob with a human shadow', 'У моба тень человека'),
        ('voice_other', 'Mob making the wrong sounds', 'Моб издаёт чужие звуки'),
        ('coat_other', 'Mob of a different colour', 'Моб другого окраса'),
        ('all_stare', 'All mobs looking at you', 'Все мобы смотрят на вас'),
        ('pet_name', 'Misspelled mob name', 'Ошибка в имени моба'),
        ('rooster_low', 'Chicken crowing like a rooster', 'Курица кричит петухом'),
        ('beast_roof', 'Mob on the roof', 'Моб на крыше'),
        ('beast_big', 'Oversized mob', 'Слишком большой моб'),
        ('beast_small', 'Undersized mob', 'Слишком маленький моб'),
        ('twin', 'Two identical mobs', 'Два одинаковых моба'),
        ('steps_extra', 'Extra footstep', 'Лишний звук шага'),
        ('steps_early', 'Footsteps heard too early', 'Звук шагов раньше шагов'),
        ('steps_other', 'Footsteps of another block', 'Звук шагов по другому блоку'),
        ('hand_left', 'Hand on the other side', 'Рука с другой стороны')]:
    t(f'oddity.{M}.{_o}', _en, _ru)
# every wrong thing there is has a name, and there is a name for nothing else
_there = set(_re.findall(r'(?:made\(|shown\(|new Oddity\()"([a-z_]+)"', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift',
                                                                                  'waking', 'Oddities.java'), encoding='utf-8').read()))
_named = {k.split('.')[2] for k in EN if k.startswith(f'oddity.{M}.')}
if _there != _named:
    sys.exit('waking: oddities without a name, or names without an oddity: ' + ', '.join(sorted(_there ^ _named)))
