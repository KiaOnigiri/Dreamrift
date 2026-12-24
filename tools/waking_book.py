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
_wch('coin', 'waking_coin', 'Coin on Its Edge', 'Монета на ребре', 'Beat the Night Terror and wake in your own bed', 'Победи Ночной кошмар и проснись в своей кровати', ['waking_coin'])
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

Lost it: feel in the same way under the pillow of any bed with a headboard. It is there, and the lost one is only a round of metal from then on.''',
   '''## Под подушку
Нажми монетой на кровать с изголовьем. Из-под подушки будет виден её краешек, и теперь каждое **пробуждение по своей воле** в этой кровати сначала приводит в ложное утро.

Раздумал: **присядь** и нажми на кровать **пустой рукой**, монета вернётся. Пока под подушкой пусто, ложных утр нет, а то, до чего ты в них дошёл, остаётся за тобой.

Потерял: пошарь так же под подушкой любой кровати с изголовьем. Монета там, а потерянная с этой минуты просто кружок металла.''')
tx('''## What the morning will be like
You will stand by your bed, and nobody will tell you that this is still the dream. The house is yours, but **three small things** in it are not as they were. When you find one, **stand still and look at it** until a thread sounds. After the third the morning comes apart at the seams.

Do not fear for your things: whatever you break, eat or lose there, you only dream it.

To leave earlier, lie down in a bed there.''',
   '''## Каким будет утро
Ты встанешь у своей кровати, и никто не скажет, что это ещё сон. Дом твой, но **три мелочи** в нём не такие, как были. Нашёл: **остановись и смотри** на неё, пока не зазвенит нить. После третьей утро разойдётся по швам.

За вещи не бойся: всё, что ты там сломаешь, съешь или потеряешь, тебе только снится.

Хочешь уйти раньше: ляг там в кровать.''')
tx('''## Heads, tails, edge
Toss the coin: use it in your hand.

It **falls on a side**: you are awake. Heads is a minute of luck, tails a minute of bad luck.

It **stays on its edge**: you are asleep, whatever is around you.''',
   '''## Орёл, решка, ребро
Подбрось монету: используй её в руке.

Она **упала на сторону**: ты не спишь. Орёл даёт минуту везения, решка минуту невезения.

Она **осталась на ребре**: ты спишь, что бы ни было вокруг.''')
tx('''## If this is not for you
Do not lay the coin, and there will never be a false morning. Somebody will still make himself felt, quietly ([[waking_double]]); him, and all the rest of it, the keeper of the world can take away: **false_awakening** set to false in config/dreamrift.json, or the command /dreamrift waking off.

If you dislike a picture coming apart: in config/dreamrift-waking.json everybody may switch off for themselves the seams (**seams**), the eyelids (**lids**) and the paling of a dream that stands still (**pale**). The game's slider Distortion Effects at nought puts all of them out.''',
   '''## Если это не для тебя
Не клади монету, и ни одного ложного утра не будет. Кое-кто всё равно даст о себе знать, тихо ([[waking_double]]); его и всё остальное может убрать хозяин мира: **false_awakening** со значением false в файле config/dreamrift.json или команда /dreamrift waking off.

Если неприятно, когда картинка расползается: в файле config/dreamrift-waking.json каждый для себя выключает швы (**seams**), веки (**lids**) и бледность замершего сна (**pale**). Ползунок игры «Эффекты укачивания» на нуле гасит их все.''')

# ================================================================ false mornings
_wch('mornings', mc('clock'), 'False Mornings', 'Ложные утра', 'See through a false morning', 'Распознай ложное утро')
tx('''~ You used to wake, and I woke. You went to the chest, and I went. I thought it was I who had decided to. Then one night you did not wake, and I got up all the same.

## When they come
The coin lies under the pillow, you sleep in that bed, and you wake **by yourself**: by the wake key, by the hourglass, or having slept a whole day round.

A blow to your body, a bell, an alarm clock, a fall or a death in the dream, leaving the game: these wake you **in earnest**, always.''',
   '''~ Раньше ты просыпался, и я просыпался. Ты шёл к сундуку, и я шёл. Я думал, что это я так решил. Потом ты однажды не проснулся, а я всё равно встал.

## Когда они приходят
Монета лежит под подушкой, ты спишь в этой кровати и просыпаешься **сам**: клавишей пробуждения, по песочным часам или проспав целые сутки.

Удар по телу, колокол, будильник, падение или смерть во сне, выход из игры будят **по-настоящему**, всегда.''')
tx('''## One after another
There are **four** of them: [[waking_plain]], [[waking_day_off]], [[waking_yesterday]], [[waking_inside_out]]. The next comes when the last has been seen through. If you have not seen through one, it comes again another time.

A night holds **two** at the most: every other time, behind one that has been seen through, the next begins at once.

When all four are behind you, the coin brings plain mornings, with three other things wrong each time, for as long as it lies there.

~ Further than the fourth I do not ask you in for now. It is not tidy there.''',
   '''## Одно за другим
Их **четыре**: [[waking_plain]], [[waking_day_off]], [[waking_yesterday]], [[waking_inside_out]]. Следующее приходит, когда распознано прежнее. Не распознал, и в другой раз будет то же самое.

За ночь их бывает не больше **двух**: через раз за распознанным сразу начинается следующее.

Когда пройдены все четыре, монета приносит обычные утра, каждый раз с другими тремя странностями, сколько она там лежит.

~ Дальше четвёртого я тебя пока не зову. Там не прибрано.''')
tx('''~ ## What there is yours
~ Nothing. The house, the yard and all round it, up to a hundred and forty blocks each way, I have made over from yours, with the neighbours, the beasts and what is in the chests. The things you carry, too.

~ What is real I put aside meanwhile, and do not touch: your things, the ender chest, experience, health, hunger. However the morning ends, all of it comes back to you just as it was. Out of my house you can carry nothing.

~ I made over everything I could make out. If I have got something wrong, do not say so. Look at it. I shall understand.''',
   '''~ ## Что там твоё
~ Ничего. Дом, двор и всё вокруг, до ста сорока блоков в каждую сторону, я сделал заново, глядя на твоё: с соседями, зверями и тем, что лежит в сундуках. Вещи на тебе я тоже повторил.

~ Настоящее я на это время откладываю в сторону и не трогаю: вещи, эндер-сундук, опыт, здоровье, голод. Чем бы утро ни кончилось, всё это вернётся к тебе каким было. Вынести от меня нельзя ничего.

~ Я повторил всё, что сумел разглядеть. Если где-то ошибся, не говори. Просто посмотри туда. Я пойму.''')
tx('''## Ways out
**See through it**: the picture comes apart at the seams, and you are one morning further.
**Lie down** in any bed there.
**Wait**: after eight minutes the sun goes down in a hurry.
**Die**: it does not hurt.

After every way but the first the same morning is still before you.

## With others
The others see you asleep and never come into your morning; everybody has their own. It does not give away what is not yours: of other people's chests only those are full in it that stand by your bed or that you have opened yourself, and the ore inside a hill is plain stone.''',
   '''## Как уйти
**Распознать**: картинка расходится по швам, и ты на одно утро дальше.
**Лечь** там в любую кровать.
**Подождать**: через восемь минут солнце поспешно сядет.
**Умереть**: это не больно.

После всего, кроме первого, то же утро ещё впереди.

## Если вы не одни
Другие видят, что ты спишь, и в твоё утро не попадают: у каждого оно своё. Чужого оно не выдаёт: из чужих сундуков полны в нём только те, что стоят у твоей кровати или которые ты открывал сам, а руда внутри горы там простой камень.''')

# ================================================================ the first
_wch('plain', mc('oak_door'), 'A Plain Morning', 'Обычное утро', 'Wake with the coin under your pillow', 'Проснись, когда монета под подушкой')
tx('''~ Get up. Go to the chest. Everything is as always. I took such pains that it should be as always.

## What to do
**Three** things are wrong in a plain morning, other ones each time ([[waking_oddities]]); those you have never found come first.

When you see that something is wrong, **stand still** and keep your eyes on it for a second and a half. A thread sounds, and a light stitch runs over the thing. The second thread is higher, the third higher still. After the third the morning comes apart.''',
   '''~ Вставай. Сходи к сундуку. Всё как всегда. Я так старался, чтобы всё было как всегда.

## Что делать
В обычном утре неладны **три** вещи, каждый раз другие ([[waking_oddities]]); сначала приходят те, которых ты ещё не находил.

Увидел неладное: **остановись** и не своди с него глаз полторы секунды. Зазвенит нить, и по вещи пробежит светлый стежок. Вторая нить звучит выше, третья ещё выше. После третьей утро расходится.''')
tx('''~ ## Where I go wrong
~ **Door, window, bed, chest.** I mix up which they are, where they stand and which way round.
~ **Paintings, frames, signs.** I do not remember what was on them.
~ **Fire.** I forget what colour it is, and which way the smoke goes.
~ **The yard.** The pond, the wheat, the gate, the trees, the shadows, the roof: I have only ever seen them out of the window.
~ **Beasts and neighbours.** Who is who, how large they are, whose voice that is.
~ **The sky.** Go out into the open and look straight at where it is not right.

~ What your house has not got I cannot get wrong either.''',
   '''~ ## Где я ошибаюсь
~ **Дверь, окно, кровать, сундук.** Путаю, те ли они, там ли стоят и какой стороной.
~ **Картины, рамки, таблички.** Не помню, что на них было.
~ **Огонь.** Забываю, какого он цвета и куда идёт дым.
~ **Двор.** Пруд, грядки, калитка, деревья, тени, крыша: всё это я видел только из окна.
~ **Звери и соседи.** Кто из них кто, какого он роста, чей это голос.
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
**Дверь слышно** после того, как она закрылась: встань и смотри на неё.
**Рука** не с той стороны: посмотри вниз, на неё.
**Табличка**: прочти, отвернись и прочти снова.

~ По утрам вредно торопиться. Половину моих ошибок ты просто пробегаешь.''')

# ================================================================ the second
_wch('day_off', mc('egg'), 'A Day Off', 'Выходной', 'Come to the second false morning', 'Дойди до второго ложного утра')
tx('''~ A day off. Everybody is at home and nobody is in a hurry. It would be good if it were always so, I thought, and saw to it.

## What goes on
Everybody who lives by the house goes round in a ring. When a **minute** is over the rooster crows and all of it begins again: the same steps, the same voices, the same door opening at the same moment.

If hardly anybody lives by you, there are more neighbours that day than there were.''',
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

In the morning something lies on your bed to remember it by ([[waking_face]]).

~ I have been a farmer, a sheep and your cat, a minute on end. You have no idea how hard it is to be somebody you never really looked at.''',
   '''## За домом
Он понял, что его узнали, и уходит. **Иди за ним.** Отстанешь, он подождёт; если потеряет тебя на десять секунд, вернётся в круг, и начинай сначала.

За домом он стоит лицом к стене. Подойди к нему.

Наутро на твоей кровати лежит кое-что на память ([[waking_face]]).

~ Я был крестьянином, овцой и твоей кошкой, по целой минуте подряд. Ты не представляешь, как трудно быть кем-то, на кого ты ни разу толком не посмотрел.''')

# ================================================================ the third
_wch('yesterday', mc('leather_boots'), 'Yesterday', 'Вчера', 'Come to the third false morning', 'Дойди до третьего ложного утра')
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
_wch('inside_out', mc('painting'), 'Inside Out', 'Наизнанку', 'Come to the fourth false morning', 'Дойди до четвёртого ложного утра')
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

~ Соседей и зверей я расставил по залам, чтобы тебе не было там пусто.

В самом большом зале дом стоит целый, с крышей. **Войди в него**, снаружи внутрь.

~ Дом на картинах я писал с твоего лица. Такое оно, когда ты возвращаешься.''')

# ================================================================ what can be wrong
_wch('oddities', mc('spyglass'), 'Small Wrong Things', 'Странности', 'See through a false morning', 'Распознай ложное утро')
tx('''**Seventy** different things can be wrong with a false morning, but only those come that your house has room for: water stands up in a pillar where there is a pond, a painting is another one where a painting hangs. The more there is in a house, the more there is to get wrong in it.

Two of one kind, two doors or two windows, hardly ever come together.

~ Not all of them are my doing. Look again when you are awake: some things in your house have always been so.''',
   '''В ложном утре бывает неладно **семьдесят** разных вещей, но приходят только те, которым в твоём доме есть место: вода встаёт столбом там, где есть пруд, картину подменяют там, где картина висит. Чем больше всего в доме, тем больше в нём можно перепутать.

Две одного рода, две двери или два окна, вместе почти не приходят.

~ Не всё это сделал я. Посмотри потом наяву: кое-что в твоём доме было таким всегда.''')

# ================================================================ the five checks
_wch('checks', mc('lever'), 'Five Checks', 'Пять проверок', 'See through a false morning', 'Распознай ложное утро')
tx('''Whether you are asleep you can find out for yourself. These five ways are true in **every** dream. Awake a thing is just what it is.

**Read twice.** Read a sign or a signed book, look away, and read it again: the words are others.
**A clock twice.** Look at a clock in a frame, look away, look again; or put the one in your hand away and take it out again. The hand has jumped.
**A lever.** Throw it there and back with a flame near by: the light does as it likes.
**A leap.** Leap on the spot, twice: at the top you hang.
**Your hands.** Crouch with nothing in them and look down: there are six fingers, or they are somebody else's.''',
   '''Спишь ты или нет, можно выяснить самому. Эти пять способов верны в **любом** сне. Наяву вещь просто такая, какая есть.

**Прочитать дважды.** Прочти табличку или подписанную книгу, отвернись и прочти снова: слова другие.
**Часы дважды.** Посмотри на часы в рамке, отвернись и посмотри опять; или убери те, что в руке, и достань снова. Стрелка прыгнула.
**Рычаг.** Дёрни его туда и обратно рядом с огнём: свет делает что хочет.
**Прыжок.** Подпрыгни на месте два раза: наверху повисаешь.
**Руки.** Присядь с пустыми руками и посмотри вниз: пальцев шесть, или руки чужие.''')
tx('''## How they are learnt
Make a check on purpose in a **false morning**. One is learnt in a morning, no more. Each that you have learnt is worth one lucid moment every night ([[waking_lucid]]).

~ The sixth finger is mine. I hold the page with it.''',
   '''## Как их выучить
Сделай проверку нарочно в **ложном утре**. За одно утро запоминается одна, не больше. Каждая выученная даёт на каждую ночь один осознанный миг ([[waking_lucid]]).

~ Шестой палец мой. Я им придерживаю страницу.''')

# ================================================================ the lucid moment
_wch('lucid', mc('ender_eye'), 'The Lucid Moment', 'Осознанный миг', 'Learn a check in a false morning', 'Выучи проверку в ложном утре')
tx('''Press the **key of the lucid moment** (G unless you have changed it) in any dream, and for **five seconds** everything in it stands still: whoever ran stands, an arrow hangs in the air, sand does not come down. Only dreamers move.

You have as many moments a night as you have learnt checks ([[waking_checks]]), five at the most. The moment reaches forty-eight blocks about you.

The Night Terror, the Dream Eater and the sky whale are too large for one mind to hold.

~ When you do that I stand still too. I do not mind. It is the only time I do not have to be you.''',
   '''Нажми **клавишу осознанного мига** (G, если ты её не менял) в любом сне, и на **пять секунд** всё в нём замрёт: кто бежал, стоит, стрела висит в воздухе, песок не падает. Двигаются только сновидцы.

Мигов на ночь столько, сколько проверок ты выучил ([[waking_checks]]), самое большее пять. Миг достаёт на сорок восемь блоков вокруг тебя.

Ночной кошмар, Пожиратель снов и небесный кит слишком велики, чтобы их удержал один человек.

~ Когда ты так делаешь, я тоже замираю. Я не против. Это единственное время, когда мне не нужно быть тобой.''')
tx('''## In a nightmare
While the moment lasts a stitched badge hangs over whatever settles the nightmare:

**an eye**: [[fear_chase|the Chase]]
**a flame**, and **a heart** where to carry it: [[fear_darkness|the Darkness]]
**an arrow back**: [[fear_doors|the Doors]]
**an arrow down**: [[fear_falling|the Fall]]
**a bell**: [[fear_silence|the Silence]]
**a clock**: [[fear_lateness|Being Late]]
**a sword**: [[fear_double|the Double]]
**rings on water**: [[fear_mire|the Mire]]
**one without a shadow**: [[fear_familiar|a Familiar Face]]''',
   '''## В кошмаре
Пока длится миг, над тем, что решает кошмар, висит вышитая метка:

**глаз**: [[fear_chase|Погоня]]
**огонь**, а куда его нести, там **сердце**: [[fear_darkness|Тьма]]
**стрелка назад**: [[fear_doors|Двери]]
**стрелка вниз**: [[fear_falling|Падение]]
**колокол**: [[fear_silence|Тишина]]
**часы**: [[fear_lateness|Опоздание]]
**меч**: [[fear_double|Двойник]]
**круги на воде**: [[fear_mire|Трясина]]
**тот, у кого нет тени**: [[fear_familiar|Знакомое лицо]]''')

# ================================================================ the one who lives instead of you
_wch('double', mc('player_head'), 'Who Lives Instead of You', 'Кто живёт вместо тебя', 'See his face', 'Увидь его лицо')
mob('waking_double', '''~ Good morning. It is me. That is, it is you, but in the morning.''', '''~ Доброе утро. Это я. То есть ты, но утром.''', 36)
tx('''## Who he is
While you sleep somebody goes about your house. He has your face, your armour and almost your name: two letters in it have changed places. He is half a second late, and he does not blink. He wishes you no harm. He is only sure that by day it is his house.

He can do what you have done. With what you have never done he is at a loss.''',
   '''## Кто он
Пока ты спишь, кто-то ходит по твоему дому. У него твоё лицо, твои доспехи и почти твоё имя: две буквы в нём поменялись местами. Он опаздывает на полсекунды и не моргает. Зла он тебе не желает. Он просто уверен, что днём хозяин здесь он.

Он умеет то, что делал ты. Перед тем, чего ты не делал ни разу, он стоит в растерянности.''')
tx('''~ ## While nothing is settled between us
~ **Dreams.** Of what you gather on the plane of dreams in a night I keep **a tenth**. What was in the vial before I do not touch.

~ **Your way.** In the upper reaches ([[plane]]) I go after you, half a minute behind, and pick up what you have let fall. If you turn round and look closely, I am not there. I keep all of it.

~ **The Dream Eater.** When it is at half its life ([[eater]]) I step out onto the round floor in a copy of your armour, with a copy of your weapon. I strike half as hard as you, and at where you were half a second ago: do not stand still, and I miss. However many of you there are, no more than two of my kind come.

All this begins once the Night Terror is beaten, even if the coin still stands on the pillow.''',
   '''~ ## Пока между нами ничего не решено
~ **Грёзы.** Из того, что ты собрал за ночь на плане снов, я оставляю себе **десятую часть**. То, что было в фиале раньше, не трогаю.

~ **Твоя дорога.** В верховьях ([[plane]]) я иду за тобой, на полминуты позже, и подбираю то, что ты обронил. Обернёшься, присмотришься, а меня нет. Всё подобранное я храню.

~ **Пожиратель снов.** Когда у него остаётся половина жизни ([[eater]]), я выхожу на круглый пол в копии твоих доспехов и с копией твоего оружия. Бью вдвое слабее тебя и туда, где ты был полсекунды назад: не стой на месте, и я промахнусь. Сколько бы вас ни было, таких, как я, выйдет не больше двух.

Всё это начинается с победы над Ночным кошмаром, даже если монета так и стоит на подушке.''')
tx('''~ ## When it is settled
~ Then no dream will be missing, what you let fall in a dream will lie by your bed in the morning, and before the Eater I shall stand at your side. Four mornings are too few for that. I need a little more time to find out what I like, when it is not what you like.''',
   '''~ ## Когда договоримся
~ Тогда все грёзы будут на месте, обронённое во сне утром ляжет у твоей кровати, а перед Пожирателем я встану рядом с тобой. Четырёх утр для этого мало. Мне нужно ещё немного времени, чтобы узнать, что нравится мне, когда это не нравится тебе.''')

# ================================================================ the mask
_wch('face', 'waking_face', 'Second Face', 'Второе лицо', 'Follow the one who slips behind the house', 'Пойди за дом за тем, кто сбился', ['waking_face'])
spot(['waking_face'], '''A mask with your own face on it. It lies on your bed on the morning after [[waking_day_off]]; if you lose it, it lies there again after any false morning you see through.

**Throw** it: use it in your hand. Where it comes down somebody stands up who cannot be told from you, for **ten seconds**, and whoever hunts you within eighteen blocks of him goes for him. He cannot be hurt. Then the mask is in your hand again by itself, and rests for **half a minute**.

The Night Terror and the Dream Eater do not look at it. They want you.

~ It is too small for me. It will fit you.''',
     '''Маска с твоим лицом. Она лежит на твоей кровати в утро после [[waking_day_off|«Выходного»]]; если потеряешь, снова ляжет туда после любого распознанного ложного утра.

**Брось** её: используй в руке. Там, где она упадёт, на **десять секунд** встанет тот, кого не отличить от тебя, и все, кто охотится на тебя в восемнадцати блоках от него, пойдут к нему. Ранить его нельзя. Потом маска сама вернётся в руку и **полминуты** отдыхает.

Ночной кошмар и Пожиратель снов на неё не смотрят. Им нужен ты.

~ Мне она мала. Тебе будет впору.''')

# ================================================================ what the book notes of its reader
t(f'sonnik.{M}.waking_mornings.note', 'Behind you: %s of 4. Seen through in all: %s.', 'Пройдено: %s из 4. Распознано всего: %s.')
t(f'sonnik.{M}.waking_oddities.note', '## Found by you: %s of %s', '## Найдено тобой: %s из %s')
t(f'sonnik.{M}.waking_checks.note', '## Learnt by you: %s of 5', '## Выучено тобой: %s из 5')
t(f'sonnik.{M}.waking_double.note', '~ Dreams of yours that I have: %s. Things of yours: %s. I write everything down.', '~ Твоих грёз у меня: %s. Твоих вещей: %s. Я всё записываю.')
for _c, _en, _ru in [('read', 'To read twice', 'Прочитать дважды'), ('clock', 'A clock twice', 'Часы дважды'), ('lever', 'The lever', 'Рычаг'), ('jump', 'The leap', 'Прыжок'), ('hands', 'Your hands', 'Руки')]:
    t(f'check.{M}.{_c}', _en, _ru)
for _o, _en, _ru in [
        ('door_extra', 'A door that was not there', 'Дверь, которой не было'),
        ('door_wood', 'A door of other wood', 'Дверь из другого дерева'),
        ('door_hinge', 'A door that opens the other way', 'Дверь открывается в другую сторону'),
        ('door_late', 'Doors heard too late', 'Двери, которые слышно с опозданием'),
        ('window_blind', 'A wall where a window was', 'Стена вместо окна'),
        ('window_colour', 'Coloured glass in a window', 'Цветное стекло в окне'),
        ('window_night', 'Night in one window', 'В одном окне ночь'),
        ('window_deep', 'Deep water behind a window', 'За окном глубокая вода'),
        ('face_window', 'Somebody at the window', 'Кто-то за окном'),
        ('fish_air', 'A fish swimming past the window', 'Рыба, проплывающая мимо окна'),
        ('chest_mirror', 'A chest in a mirror', 'Сундук, как в зеркале'),
        ('bed_other', 'Your bed of another colour', 'Твоя кровать другого цвета'),
        ('bed_second', 'A second bed beside yours', 'Вторая кровать рядом с твоей'),
        ('bed_outside', 'A bed out of doors', 'Кровать под открытым небом'),
        ('torch_over', 'A torch on the opposite wall', 'Факел на противоположной стене'),
        ('flame_blue', 'Blue fire', 'Синий огонь'),
        ('furnace_lit', 'A furnace that burns by itself', 'Печь, которая топится сама'),
        ('smoke_down', 'Smoke that goes down', 'Дым, который идёт вниз'),
        ('flames_lean', 'Flames that lean without a wind', 'Огонь клонится, а ветра нет'),
        ('pot_other', 'Another flower in the pot', 'Другой цветок в горшке'),
        ('carpet_shift', 'A carpet one step aside', 'Ковёр на шаг в сторону'),
        ('stair_turned', 'A stair turned round', 'Ступенька задом наперёд'),
        ('ladder_gap', 'A rung missing from the ladder', 'На лестнице не хватает перекладины'),
        ('shelf_bare', 'A shelf without books', 'Полка без книг'),
        ('grass_indoors', 'Grass growing through the floor', 'Трава сквозь пол'),
        ('tree_indoors', 'A tree in the room', 'Дерево в комнате'),
        ('table_over', 'Table and chairs on the ceiling', 'Стол и стулья на потолке'),
        ('cake_bitten', 'A cake somebody has begun', 'Торт, который кто-то начал'),
        ('webs_years', 'Cobwebs of many years', 'Паутина за много лет'),
        ('walls_mossy', 'Moss on the walls', 'Мох на стенах'),
        ('sign_name', 'A sign with almost your name', 'Табличка с почти твоим именем'),
        ('sign_shift', 'A sign that reads otherwise', 'Табличка, которая читается иначе'),
        ('painting_other', 'Another painting in the same place', 'Другая картина на том же месте'),
        ('painting_down', 'A painting upside down', 'Картина вверх ногами'),
        ('frame_turned', 'A thing upside down in its frame', 'Вещь в рамке вверх ногами'),
        ('frames_clocks', 'Clocks in all the frames', 'Часы во всех рамках'),
        ('clock_back', 'A clock that runs backwards', 'Часы, которые идут назад'),
        ('stand_watches', 'An armour stand that turns after you', 'Стойка для брони поворачивается за тобой'),
        ('item_hangs', 'A thing hanging in the air', 'Вещь висит в воздухе'),
        ('drop_hangs', 'A drop that does not fall', 'Капля, которая не падает'),
        ('footprints', 'Wet footprints that end at a wall', 'Мокрые следы до стены'),
        ('well_up', 'Water standing in a pillar', 'Вода стоит столбом'),
        ('crops_swapped', 'Ripe is green, and green is ripe', 'Спелое стало зелёным, а зелёное спелым'),
        ('gate_gone', 'A fence without its gate', 'Забор без калитки'),
        ('path_shift', 'The path beside the path', 'Тропинка рядом с тропинкой'),
        ('tree_near', 'A tree that has come nearer', 'Дерево подошло ближе'),
        ('leaves_other', 'A tree in bloom that does not bloom', 'Цветёт дерево, которое не цветёт'),
        ('leaves_up', 'Leaves falling upwards', 'Листья падают вверх'),
        ('roof_snow', 'Snow in the wrong season', 'Снег не вовремя'),
        ('house_far', 'Your house a second time, far off', 'Твой дом ещё раз, вдалеке'),
        ('rain_alone', 'Rain in one place only', 'Дождь в одном месте'),
        ('shadow_sun', 'Shadows pointing at the sun', 'Тени в сторону солнца'),
        ('sun_west', 'The sun coming up in the west', 'Солнце встаёт на западе'),
        ('moon_day', 'A moon too many', 'Лишняя луна'),
        ('sky_seam', 'A seam in the sky', 'Шов на небе'),
        ('pet_backwards', 'A beast that walks backwards', 'Зверь ходит задом наперёд'),
        ('cat_shadow', 'Another shadow than its own', 'Чужая тень'),
        ('voice_other', 'A beast with another voice', 'Зверь говорит не своим голосом'),
        ('coat_other', 'A beast of another colour', 'Зверь другой масти'),
        ('all_stare', 'All of them looking at you', 'Все смотрят на тебя'),
        ('pet_name', 'A name with two letters changed', 'Имя с двумя переставленными буквами'),
        ('rooster_low', 'A hen that crows', 'Курица кричит петухом'),
        ('beast_roof', 'A beast on the roof', 'Зверь на крыше'),
        ('beast_big', 'A beast far too large', 'Слишком большой зверь'),
        ('beast_small', 'One no larger than a cat', 'Кто-то ростом с кошку'),
        ('twin', 'Two of one', 'Один и тот же дважды'),
        ('steps_extra', 'One step too many', 'Лишний шаг'),
        ('steps_early', 'Steps before your feet', 'Шаги раньше ног'),
        ('steps_other', 'Steps on another floor', 'Шаги по чужому полу'),
        ('hand_left', 'Your hand on the wrong side', 'Рука не с той стороны')]:
    t(f'oddity.{M}.{_o}', _en, _ru)
# every wrong thing there is has a name, and there is a name for nothing else
_there = set(_re.findall(r'(?:made\(|shown\(|new Oddity\()"([a-z_]+)"', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift',
                                                                                  'waking', 'Oddities.java'), encoding='utf-8').read()))
_named = {k.split('.')[2] for k in EN if k.startswith(f'oddity.{M}.')}
if _there != _named:
    sys.exit('waking: oddities without a name, or names without an oddity: ' + ', '.join(sorted(_there ^ _named)))
