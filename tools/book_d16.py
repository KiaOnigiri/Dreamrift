# The detailed pages of the invasion of nightmares and of the letters in bottles.
at('invasion')
tx('''## The count
The whole server keeps one count. It grows:

**by one** each time the sleep of a villager or a pet turns bad (dark sparks over the sleeper, see [[healing]]);

**by three** each time a dreamer is driven out of a nightmare of their own without solving it ([[nightmare]]).

It falls by one for a sleeper healed and by three for a nightmare of one's own solved, never below nothing. At **twelve** the invasion begins. Every dreamer who is awake is told, and one who lies down later is told on falling asleep.

This chapter's note, on its first page, shows the count as it stands now.''',
   '''## Счёт
Счёт у всего сервера один. Он растёт:

**на один** каждый раз, когда сон жителя или питомца становится дурным (тёмные искры над спящим, см. [[healing]]);

**на три** каждый раз, когда сновидца выгоняют из его собственного кошмара, а он его не разгадал ([[nightmare]]).

Вылеченный спящий снимает со счёта один, разгаданный собственный кошмар три; ниже нуля счёт не идёт. На **двенадцати** начинается нашествие. Каждому сновидцу, который не спит, об этом сообщают, а тому, кто ляжет позже, скажут при засыпании.

Заметка этой главы, на первой её странице, показывает счёт на сейчас.''')
mob('wandering_nightmare', '''## The Great Nightmare
A wandering nightmare ([[wanderers]]) grown old, more than twice the size of the others: nothing is left of its face but the skull, and its horns still glow at the ends. It has **300** points of life, which is 150 hearts, and its blow is 10 before armour. It walks a little slower than the common kind, sees a dreamer from forty blocks, and cannot be knocked back.

Only a blow harms it: a fall, the void and the like do nothing to it. Its life is shown across the top of the screen while it is in sight.''',
    '''## Большой кошмар
Состарившийся блуждающий кошмар ([[wanderers]]), больше чем вдвое крупнее прочих: от морды остался один череп, а концы рогов ещё тлеют. У него **300** единиц здоровья, то есть 150 сердец, а удар без брони снимает 10. Ходит он чуть медленнее обычного, сновидца видит за сорок блоков, и отбросить его нельзя.

Вредит ему только удар: падение, пустота и прочее ему нипочём. Пока он на виду, его здоровье показано полосой вверху экрана.''', scale=13, variant=1)
tx('''## Where it is
It comes up on a stream forty to seventy blocks from a walker: in the lower reaches if anyone is walking there, and otherwise by any walker. You hear it roar, and a line says it is near.

Left alone it goes **from rift to rift**, like its lesser kin, and falls on any dreamer it sees. A quiet backwater is closed to it as to all of them ([[backwater]]).

If every walker is more than 96 blocks from it for ten seconds, it is no longer standing on the plane. It is abroad still, with the wounds it has: come within 96 blocks of where it was and it stands there again. If no walker is within 320 blocks of that spot, it sets out anew beside one of them.''',
   '''## Где он
Он появляется на потоке в сорока–семидесяти блоках от сновидца: в низовьях, если там кто-то ходит, а если нет, то возле любого сновидца. Слышен его рёв, и строка сообщает, что он рядом.

Сам по себе он идёт **от разлома к разлому**, как его младшая родня, и нападает на любого сновидца, которого видит. Тихая заводь закрыта для него, как и для всех них ([[backwater]]).

Если все сновидцы десять секунд держатся дальше 96 блоков от него, на плане он больше не стоит. Но он никуда не делся, и раны при нём: подойди ближе 96 блоков к месту, где он был, и он снова там. Если в 320 блоках от этого места нет ни одного сновидца, он заново выходит рядом с кем-нибудь из них.''')
tx('''## The fight
While it has someone to hunt, every fifteen seconds another wandering nightmare comes out of its shadow, unless two are within twenty-four blocks of it already.

It does not heal and does not go away by itself: what one sleep took off it stays off for the next, and for whoever comes after you. Whoever has struck it once in this invasion is counted among those who fought.

**While it lives**, of every five dreams that would have hung in a dream the second and the fourth are missing. That is so in your own dreams, in the dreams of creatures and in the dreams of places alike.''',
   '''## Бой
Пока ему есть за кем охотиться, каждые пятнадцать секунд из его тени выходит ещё один блуждающий кошмар, если только в двадцати четырёх блоках от него их уже не двое.

Он не лечится и сам не уходит: что с него сняли за один сон, то снято и на следующий, и для того, кто придёт после тебя. Кто ударил его хоть раз за это нашествие, тот считается участником.

**Пока он жив**, из каждых пяти грёз, которые висели бы во сне, второй и четвёртой нет. Так и в твоих собственных снах, и в снах существ, и в снах мест.''')
spot(['dream', 'nightmare_trophy', 'dream_essence'], '''## What it leaves
It drops nothing. When it falls, each of those who fought has **32 dreams** and **2 trophies of nightmare**, and one time in four the **essence of a rare dream**; the first time, also a star for the constellations ([[constellations]]).

A fighter who is dreaming has the share at once. One who has woken or left has it on next falling asleep.

Then the count is nothing again, and for three days of the waking world nothing is added to it.''',
     '''## Что после него остаётся
С него ничего не падает. Когда он пал, каждый участник получает **32 грёзы** и **2 трофея кошмара**, а в одном случае из четырёх ещё и **эссенцию редкого сна**; в первый раз вдобавок звезду для созвездий ([[constellations]]).

Участник, который в это время спит, получает долю сразу. Тот, кто проснулся или вышел, получит её, когда уснёт в следующий раз.

После этого счёт снова нулевой, и три дня яви в него ничего не идёт.''')
tx('''## For the keeper of a server
Invasions are on unless turned off. **/dreamrift invasion off** turns them off and takes away the Great Nightmare if one is abroad; **/dreamrift invasion on** turns them back on; **/dreamrift invasion** says which it is. The same is the line **invasion** in config/dreamrift.json.

With invasions off nothing is counted.''',
   '''## Хозяину сервера
Нашествия включены, пока их не выключат. **/dreamrift invasion off** выключает их и убирает Большой кошмар, если он сейчас на плане; **/dreamrift invasion on** включает снова; **/dreamrift invasion** говорит, как сейчас. То же самое задаёт строка **invasion** в config/dreamrift.json.

Когда нашествия выключены, счёт не ведётся.''')

at('bottles')
tx('''## Writing
Use an empty bottle and a scrap of paper opens. Type up to **96** letters, one line; the number in the corner says how many are left. Done keeps the letter in the bottle. Bottles stack, but one is written at a time: the rest of the stack stay empty.

To write a letter over, use the written bottle while sneaking. A letter wiped to nothing leaves an empty bottle.

Whoever reads the letter sees your name under it. What players send down the streams is also written into the log of the server.''',
   '''## Как написать
Используй пустую бутылку, и откроется листок. Набери до **96** знаков в одну строку; число в углу показывает, сколько ещё осталось. «Готово» оставляет письмо в бутылке. Бутылки складываются в стопку, но пишется одна: остальные в стопке остаются пустыми.

Чтобы переписать письмо, используй бутылку с письмом крадучись. Письмо, стёртое дочиста, оставляет пустую бутылку.

Тот, кто прочтёт письмо, увидит под ним твоё имя. Всё, что игроки пускают по потокам, пишется ещё и в журнал сервера.''')
tx('''## Letting it go
On the plane, use the written bottle while looking at a stream within eight blocks, or while standing on one. The stream takes it and carries it the way all streams run ([[streams]]), faster than it carries a walker.

From that moment the letter is kept by the streams, whatever becomes of the bottle. The streams keep 64 letters; when a sixty-fifth is sent, the oldest is forgotten.

Take your own bottle off the water again and the letter is yours once more, and the streams keep it no longer.''',
   '''## Как пустить
На плане используй бутылку с письмом, глядя на поток не дальше восьми блоков или стоя на нём. Поток забирает её и несёт туда, куда текут все потоки ([[streams]]), быстрее, чем несёт сновидца.

С этой минуты письмо хранят потоки, что бы ни стало с самой бутылкой. Хранят они 64 письма; когда отправлено шестьдесят пятое, самое старое забывается.

Сними свою бутылку с воды, и письмо снова твоё, а потоки его больше не хранят.''')
tx('''## Finding one
While you walk the plane, once in a long while a bottle is set on the stream some way above you and comes down past you. It carries a letter of another player that you have not read; when there is none, one of the twelve notes of the dreamers before, each of which comes to you once.

Touch the bottle to take it. Read for the first time, a letter gives **2 to 4 dreams**. The empty bottle is yours either way.

If the one who wrote it is on the server, they are told that you read it, and from then on you remember them by the letter ([[dream_of_you]]).

A bottle no one comes near drifts on and is gone; the letter in it is not lost.''',
   '''## Как найти
Пока ты ходишь по плану, изредка на поток выше тебя по течению ставится бутылка и проплывает мимо. В ней письмо другого игрока, которого ты ещё не читал; если такого нет, то одна из двенадцати записок прежних сновидцев, и каждая приходит к тебе один раз.

Коснись бутылки, чтобы взять её. Прочитанное в первый раз письмо даёт **от 2 до 4 грёз**. Пустая бутылка остаётся тебе в любом случае.

Если автор письма сейчас на сервере, ему сообщат, что ты его прочёл, а ты с этого часа помнишь его по письму ([[dream_of_you]]).

Бутылка, к которой никто не подошёл, уплывает и пропадает; письмо в ней при этом не теряется.''')
