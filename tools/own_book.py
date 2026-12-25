# What the dream book says of a number of one's own and of the wing beyond the hundredth. Two chapters stand among those of the hotel, for one may come upon them on the first floor or
# on the plane; the rest have a section of their own, which is there from the night the Porter offers a key without a number. The numbers here are those of the code.
# Run from gen_data.py after hotel_book.py, by the same words (bcat, bch, tx, craft, spot, mob).

# ---------------------------------------------------------------- among the chapters of the hotel
bch('wing_postcards', 'hotel', 'wing_postcard', 'Read a postcard found in the hotel', 'Прочитайте открытку, найденную в отеле', title=('Postcards Never Sent', 'Неотправленные открытки'), items=['wing_postcard'])
tx('''Somebody wrote eleven postcards in this hotel and sent none of them. On each of the ten floors one lies in a drawer, a suitcase or a wardrobe, with whatever else has been left there. The last is not on any floor: it is in a room whose number the hotel does not have.

Use a postcard to look at it, and click it to turn it over.

You find the postcard of a floor only until you have read it. One that you have missed is hidden again the next night, in another room of the same floor.

Read in the order of the floors, they tell who built the hotel and why it has no thirteenth room.''',
   '''Кто-то написал в этом отеле одиннадцать открыток и ни одной не отправил. На каждом из десяти этажей одна лежит в ящике, чемодане или шкафу, вместе с тем, что там забыли другие. Последняя не на этаже: она в номере, которого в отеле нет.

Используй открытку, чтобы рассмотреть её, и щёлкни по ней, чтобы перевернуть.

Открытка этажа попадается, пока ты её не прочитал. Если пропустил, следующей ночью она будет спрятана снова, в другой комнате того же этажа.

Прочитанные по порядку этажей, они рассказывают, кто построил отель и почему в нём нет тринадцатого номера.''')

bch('wing_door', 'hotel', 'hotel_door_lamp', 'Come upon the revolving door on a river of dreams', 'Встретьте вращающуюся дверь на реке снов', title=('The Revolving Door', 'Вращающаяся дверь'))
tx('''On about one night in three, while you are on the common plane ([[plane]]), a revolving door comes up out of a river of dreams near you. Light falls through its wings, and a waltz is heard from inside. It turns for a minute and a quarter and goes down again.

Push a wing, and it takes you in: you are in the lobby of the hotel ([[hotel_lobby]]), without a card or a deposit. The rest of the night is spent there.

It takes nobody in by itself: one can always walk past.''',
   '''Примерно в одну ночь из трёх, пока ты на общем плане ([[plane]]), рядом из реки снов поднимается вращающаяся дверь. Сквозь створки падает свет, изнутри слышен вальс. Она крутится минуту с четвертью и уходит обратно.

Толкни створку, и она впустит тебя: ты в холле отеля ([[hotel_lobby]]), без визитки и без задатка. Остаток ночи пройдёт там.

Сама она никого не забирает: мимо можно пройти всегда.''')

# ---------------------------------------------------------------- a section of its own
bcat('own', 'own_key', 'Beyond No. 100', 'За сотым номером',
     'A room of your own behind any door you choose, and a corridor that does not end.',
     'Собственный номер за любой дверью, какую выберешь, и коридор, который не кончается.')
BOOK_CATS[-1]['apart'] = True

bch('own_key', 'own', 'own_key', 'Be offered the key without a number', 'Получите от портье ключ без номера', title=('The Key without a Number', 'Ключ без номера'), items=['own_key'])
tx('''## Any number you like
When the clock of the hotel has stopped, the Porter takes a key without a number off its hook and asks you for one. Any number from 1 to 9999 will do if nobody else on the server has it. Only 13 will not, nor 113, nor any other that ends so: the hotel has no such rooms.

If you leave the board without an answer, he asks again the next night. Until then the key waits at every desk of the hotel, under the sign of a key.

With the number you get the key and a plate for a door ([[own_door]]). Both are yours for good and come home with you, however the night ends.

## At the desk
Under the same sign the Porter keeps the sheet of your number. He takes tips, and dreams out of the vials you carry.
**A plate** for another door: 4 tips.
**A second key** for a friend: 6 tips ([[own_second]]).
**A new key** if the old one is lost: 10 tips. The lock is changed, and the old key fits it no longer.
**Another number**: 13 tips. The plates on your doors change by themselves.
**The suite**, 17 by 17 blocks: 40 tips and 64 dreams.
**The penthouse**, 33 by 33 blocks: 100 tips and 192 dreams.''',
   '''## Любое число
Когда часы отеля остановились, Портье снимает с крючка ключ без номера и просит назвать число. Подойдёт любое от 1 до 9999, если его не занял кто-то другой на сервере. Не подойдёт только 13, а с ним 113 и все, что кончаются так же: таких номеров в отеле нет.

Если закрыть дощечку, не ответив, он спросит на следующую ночь. До тех пор ключ ждёт у любой стойки отеля, под значком с ключом.

Вместе с числом ты получаешь ключ и табличку на дверь ([[own_door]]). Они твои насовсем и вернутся с тобой, чем бы ни кончилась ночь.

## У стойки
Под тем же значком Портье держит лист твоего номера. Берёт он чаевые и грёзы из фиалов, что при тебе.
**Табличка** на ещё одну дверь: 4 чаевых.
**Второй ключ** для друга: 6 чаевых ([[own_second]]).
**Новый ключ**, если старый потерян: 10 чаевых. Замок меняют, и старый ключ к нему больше не подходит.
**Другое число**: 13 чаевых. Таблички на твоих дверях меняются сами.
**Люкс**, 17 на 17 блоков: 40 чаевых и 64 грёзы.
**Пентхаус**, 33 на 33 блока: 100 чаевых и 192 грёзы.''')

bch('own_door', 'own', 'own_plate', 'Get a plate with your own number', 'Получите табличку со своим номером', title=('A Door of Your Own', 'Своя дверь'), items=['own_plate'])
tx('''## The plate
Use the plate on any door in the waking world. It takes root overnight: hung before midnight, it has grown into the door by dawn; hung later, it needs the next night too. You can have three such doors.

To take a plate down, crouch and use it with an empty hand. If somebody breaks the door, the plate drops with it.

## The key
Your number is there between sunset and dawn. At night use the key on your door. It opens, and you see your room through it; walk in ([[own_room]]). To leave, use the door from inside, and you are back where you came in.

The key does not turn by day, in a door whose plate has not taken root, or for 10 seconds after a blow, given or taken.

## While you are inside
The number on the door glows and light falls from under it. Anybody can see that, wait there and knock, and the knock is heard in the room. If the door is broken, you are thrown out in front of it, with all your things.

## Asleep
A door of yours that stands within five blocks of your bed is in your own dream as well, and with the key on you, you find your doors on the common plane, on firm ground not far from where they really stand ([[plane]]). They open there too.
Out of a dream you can take into the room only what would wake up with you, and out of the room into a dream only what crosses between layers. Everything else waits at the threshold and is given back: the things of the dream when you return to it, the things of the room when you come in awake.''',
   '''## Табличка
Используй табличку на любой двери наяву. Она приживается за ночь: если повесить до полуночи, к рассвету она срослась с дверью, если позже, понадобится и следующая ночь. Таких дверей у тебя может быть три.

Чтобы снять табличку, присядь и используй её пустой рукой. Если дверь сломают, табличка выпадет вместе с ней.

## Ключ
Твой номер есть только между закатом и рассветом. Ночью используй ключ на своей двери. Она откроется, и сквозь неё видна твоя комната; заходи ([[own_room]]). Чтобы выйти, используй дверь изнутри: окажешься там же, где вошёл.

Ключ не поворачивается днём, в двери, где табличка ещё не прижилась, и 10 секунд после удара, твоего или по тебе.

## Пока ты внутри
Число на двери светится, и из-под неё идёт свет. Это видно каждому: у двери можно ждать, в неё можно постучать, и в комнате это слышно. Если дверь сломают, тебя выбросит перед ней, со всеми вещами.

## Во сне
Твоя дверь, которая стоит не дальше пяти блоков от кровати, есть и в твоём сне, а на общем плане, если ключ при тебе, свои двери стоят на твёрдой земле, недалеко от тех мест, где они на самом деле ([[plane]]). Там они тоже открываются.
Из сна в номер можно внести только то, что проснулось бы вместе с тобой, а из номера в сон только то, что проходит между слоями. Остальное ждёт у порога, и его вернут: вещи сна, когда вернёшься в сон, вещи номера, когда придёшь наяву.''')

bch('own_room', 'own', 'own_window', 'Enter a number of one of the guests', 'Войдите в чей-нибудь собственный номер', title=('Your Number', 'Твой номер'), items=['own_window'])
tx('''## The thirteenth hour
It is always the same hour in here. No creature appears, no phantom comes, and behind the window there is rain or stars.

The first time you find the room furnished. All of it is made of ordinary blocks: move it, break it, take it along, build what you like instead. Only the outermost wall and the door cannot be broken.

Furnaces, hoppers and crops work only while somebody is inside. What lies in the chests stays there.

## Three sizes
**The number**: 9 by 9 blocks, 5 high.
**The suite**: 17 by 17 blocks, 7 high.
**The penthouse**: 33 by 33 blocks, 12 high, with windows onto the sky of the plane.
You pay the Porter for a larger one ([[own_key]]), and it is ready when nobody is inside. The door stays where it is, the other walls move away from it, and what you have built stays in its place.

## Dawn
Half a minute before dawn the clock strikes, a little later there is a knock, and at dawn all who are inside stand in front of the door they came by.

## Nothing happens to you here
Guests cannot strike one another in the room. Nobody dies in it either: at the last moment you are outside your door with half a heart and all your things.

## Sleep
In an ordinary bed the night passes as it does at home. By a dreamer's headboard you fall asleep and dream, and your body stays in the room. For a guest whose card is a permanent guest's ([[hotel_guest_card]]), nobody can strike or rob a body that sleeps there while the door holds. Your respawn point does not change.''',
   '''## Тринадцатый час
Здесь всегда один и тот же час. Мобы не появляются, фантомы не прилетают, за окном дождь или звёзды.

В первый раз комната обставлена. Всё в ней из обычных блоков: переставляй, ломай, уноси с собой, строй вместо этого своё. Нельзя сломать только самую внешнюю стену и дверь.

Печи, воронки и посевы работают, только пока внутри кто-то есть. То, что лежит в сундуках, остаётся на месте.

## Три размера
**Номер**: 9 на 9 блоков, высота 5.
**Люкс**: 17 на 17 блоков, высота 7.
**Пентхаус**: 33 на 33 блока, высота 12, с окнами на небо плана.
За больший платят Портье ([[own_key]]), а готов он будет, когда внутри никого нет. Дверь остаётся на месте, остальные стены от неё отодвигаются, построенное тобой стоит где стояло.

## Рассвет
За полминуты до рассвета бьют часы, чуть позже раздаётся стук, а на рассвете все, кто был внутри, стоят перед той дверью, в которую вошли.

## Здесь с тобой ничего не случится
Гости не могут ударить друг друга в этой комнате. Умереть в ней тоже нельзя: в последний миг окажешься за своей дверью, с половиной сердца и со всеми вещами.

## Сон
В обычной кровати ночь проходит так же, как дома. У изголовья сновидца ты засыпаешь и видишь сон, а тело остаётся в комнате. Если у хозяина карта постоянного гостя ([[hotel_guest_card]]), спящее там тело нельзя ни ударить, ни обокрасть, пока цела дверь. Точка возрождения не меняется.''')
craft('own_window', 'Glass in a brass frame, for this house or any other. In your number whatever glass you set into the outer wall is a window: behind it there is rain, or stars.', 'Стекло в латунной раме для этого дома и для любого другого. В номере окном становится любое стекло, вставленное во внешнюю стену: за ним дождь или звёзды.')

bch('own_second', 'own', 'own_key_second', 'Order a second key at the desk', 'Закажите у стойки второй ключ', title=('A Key for a Friend', 'Ключ для друга'), items=['own_key_second'])
tx('''For 6 tips the Porter cuts a second key to your number ([[own_key]]), three at the most.

Whoever has one opens your doors at night, whether you are in or not, and can do in the room whatever you can. Only a plate they cannot take down.

**To take a key back**, strike it out on the sheet at the desk; beside it is the name of whoever used it last. It fits nothing from then on, and what its holder left at the threshold goes to the lost and found.''',
   '''За 6 чаевых Портье делает второй ключ к твоему номеру ([[own_key]]). Таких ключей может быть три.

У кого он есть, тот ночью открывает твои двери, дома ты или нет, и в комнате может всё то же, что и ты. Нельзя ему только снять табличку.

**Чтобы отобрать ключ**, вычеркни его на листе у стойки. Рядом стоит имя того, кто пользовался им последним. С этой минуты ключ ни к чему не подходит, а оставленное его владельцем у порога переходит в бюро находок.''')

bch('wing_beyond', 'own', 'hotel_door_navy', 'Enter room 101 of the hotel', 'Войдите в номер 101', title=('The Wing without End', 'Бесконечное крыло'))
tx('''Once somebody of your party has stopped the clock of the hotel, the door on the landing after No. 100 has a number: 101. The corridor goes on behind it, and nobody has found its end.

**The rooms** are those of all the floors, in no order. In almost every second plain room something is wrong that has nothing to do with it; each of these things has a chapter here once you have met it.
**The landings** come after every tenth number, and the lift has a page for every hundred.
**The staff** keep to the same rules and give the same signs, but the signs go by faster: 1.2 times as fast up to No. 200, and a little faster with every hundred, up to 1.6 times.
**A mistake** takes you back one number more than below, two more after No. 200, three more after No. 300.
**No. 113** does not exist, nor does 213. Behind 112 and 212 one can stand still as behind 12 ([[hotel_room_thirteen]]).

The guest book says who has been farthest, ever and in one night.''',
   '''Как только кто-то из твоей компании остановил часы отеля, на двери площадки после номера 100 появляется число: 101. За ней коридор идёт дальше, и конца его никто не нашёл.

**Комнаты** здесь со всех этажей, вперемешку. Почти в каждой второй обычной что-то не так, хотя к ней самой это не относится; о каждой такой странности здесь есть глава, когда ты её встретил.
**Площадки** стоят после каждого десятого номера, а в лифте своя страница для каждой сотни.
**Персонал** держится тех же правил и подаёт те же знаки, но быстрее: до номера 200 в 1,2 раза, дальше с каждой сотней ещё немного, до 1,6 раза.
**Ошибка**, за которую возвращают назад, возвращает на один номер дальше, чем внизу, после 200 на два, после 300 на три.
**Номера 113** нет, и 213 тоже. За 112 и 212 можно постоять не двигаясь, как за двенадцатым ([[hotel_room_thirteen]]).

В гостевой книге записано, кто дошёл дальше всех и кто больше всего прошёл за одну ночь.''')

bch('wing_two', 'own', 'hotel_door_walnut', 'Enter room 201 of the hotel', 'Войдите в номер 201', title=('Two at Once', 'Две сразу'))
tx('''From No. 201 on two things are wrong at once in a plain room, and one more than its own in an odd one.

Two that would get in each other's way never come together, so there is always a way through, and each keeps to its own rule as if it were alone.

**Stop at the door.** Listen, look round, and when you have found one thing, look for the other.

In cosy rooms and on landings all is well.''',
   '''После номера 200 в обычной комнате не так сразу две вещи, а в особой ещё одна, кроме её собственной.

Две такие, что мешали бы друг другу, вместе не попадаются, поэтому пройти можно всегда, и каждая держится своего правила, как если бы была одна.

**Постой у двери.** Прислушайся, осмотрись, и когда нашёл одну странность, ищи вторую.

В уютных номерах и на площадках всё так, как должно быть.''')

bch('wing_waltz', 'own', 'hotel_piano', 'Get through a room where a waltz is played', 'Пройдите номер, в котором играет вальс', title=('Strayed Music', 'Заблудившийся вальс'))
mob('hotel_dancer', 'Two shadows from the ballroom have wandered into somebody\'s room and dance round the middle of it.', 'Две тени из бального зала забрели в чужую комнату и танцуют посреди неё.', scale=26)
tx('''**Walk only while the music plays.**

It plays for three and a half to seven and a half seconds and is silent for two or three. You always hear it run down first.

Whoever moves in the silence has the couple after them. Their touch costs two hearts and takes you back to the door.''',
   '''**Иди, только пока играет музыка.**

Она играет от трёх с половиной до семи с половиной секунд, замедляется и на две-три секунды смолкает. Перед тишиной всегда слышно, как она замедляется.

За тем, кто шевельнулся в тишине, пара идёт следом. Прикосновение стоит двух сердец, и ты снова у двери, в которую вошёл.''')

bch('wing_steps', 'own', 'hotel_slippers', 'Get through a room with somebody\'s steps behind you', 'Пройдите номер, слыша за спиной чужие шаги', title=('Steps behind You', 'Шаги за спиной'))
tx('''A few paces from the door you hear that somebody is walking behind you. They walk when you walk, and stop a moment after you have stopped.

**Do not look round.** Nothing happens to anybody who walks on to the next door.

Whoever looks back sees nobody. The lamps go out, and you stand at the door you came in by. If you have to turn, turn to the side, never to where you have come from.''',
   '''В нескольких шагах от двери становится слышно, что за тобой кто-то идёт. Идёт, пока идёшь ты, и останавливается чуть позже тебя.

**Не оборачивайся.** Тому, кто просто дойдёт до следующей двери, ничего не будет.

Кто оглянулся, не увидит никого. Лампы погаснут, и ты снова у двери, в которую вошёл. Если нужно повернуть, поворачивай вбок, но не туда, откуда пришёл.''')

bch('wing_clock', 'own', 'hotel_clock', 'Leave a room before its clock has struck thirteen', 'Выйдите из номера прежде, чем часы пробьют тринадцать', title=('Until the Clock Has Struck', 'Пока бьют часы'))
tx('''A clock ticks in the wall by the far door. At equal intervals it strikes, and with every stroke lamps go out, first those by the way in, last those by the way on.

**Be gone before the thirteenth stroke.** There is time enough to walk through the room four times, and more in a room where something has to be found.

With the thirteenth stroke the room is vacated, and you with it: one number back, and as many more as the wing adds ([[wing_beyond]]).''',
   '''В стене у дальней двери тикают часы. Через равные промежутки они бьют, и с каждым ударом гаснут лампы: сначала у входа, последними у следующей двери.

**Уйди до тринадцатого удара.** Времени хватит, чтобы пройти комнату четыре раза, а там, где нужно что-то найти, его больше.

С тринадцатым ударом номер освобождают, и тебя вместе с ним: на один номер назад и ещё на столько, сколько добавляет крыло ([[wing_beyond]]).''')

bch('wing_dark', 'own', 'hotel_sconce', 'Get through a room whose lamps go out as you walk', 'Пройдите номер, где лампы гаснут от шагов', title=('Timid Lamps', 'Пугливые лампы'))
tx('''The lamps burn as long as nobody in the room moves. At the first step they go out.

**Stand for a moment, look, remember, and go.** Less than a second after everybody has stopped they are lit again.

Walking in the dark does you no harm, but your hands begin to shake ([[hotel_tremble]]), and what else there is in the room is not seen in the dark either.''',
   '''Лампы горят, пока никто в комнате не двигается. От первого шага они гаснут.

**Постой, осмотрись, запомни и иди.** Меньше чем через секунду после того, как все остановились, они загораются снова.

В темноте с тобой ничего не случится, но начинают дрожать руки ([[hotel_tremble]]), а всего остального, что есть в комнате, в темноте тоже не видно.''')

bch('wing_feather', 'own', 'minecraft:feather', 'Get through a room where you weigh almost nothing', 'Пройдите номер, где вы почти ничего не весите', title=('Light as a Feather', 'Легче пера'))
tx('''Dust hangs in the air of this room and does not fall, and neither do you: a jump carries you up to the ceiling, and you come down slowly.

By itself this is only pleasant, and what stands on top of a wardrobe can be reached.

**Walk and do not jump** when there is somebody in the room to be careful of: in the air one can neither stop nor hide.''',
   '''Пыль в этой комнате висит в воздухе и не оседает, и с тобой то же самое: прыжок уносит под потолок, а вниз опускаешься медленно.

Само по себе это только приятно, и до того, что лежит на шкафу, можно достать.

**Иди и не прыгай**, если в комнате есть кого остерегаться: в воздухе не остановишься и не спрячешься.''')

bch('wing_liar', 'own', 'hotel_door_cream', 'Find a door with a wrong number in a room beyond No. 100', 'Найдите дверь с неверным числом в номере после сотого', title=('One Door Too Many', 'Лишняя дверь'))
tx('''There is one door more in the room than there should be. It hangs in the same wall as the right one or not far from it, and its number is nearly right: two digits have changed places, or it is ten too many, or one too few.

**Read the number before you touch the handle.** The next number is always greater by one, and only 13 is passed over.

Behind the wrong door you are three numbers back, and as many more as the wing adds ([[wing_beyond]]).''',
   '''В комнате на одну дверь больше, чем должно быть. Она в той же стене, что и нужная, или неподалёку, и число на ней почти верное: две цифры поменялись местами, или на десять больше, или на один меньше.

**Прочитай число, прежде чем браться за ручку.** Следующий номер всегда больше на один, пропускают только тринадцатый.

За неверной дверью ты окажешься на три номера назад и ещё на столько, сколько добавляет крыло ([[wing_beyond]]).''')

bch('wing_gifts', 'own', 'wing_case', 'Open a parcel on a landing beyond No. 100', 'Откройте посылку на площадке после сотого номера', title=('With Compliments of the House', 'С наилучшими пожеланиями'), items=['wing_case', 'wing_view', 'wing_chain', 'wing_exit'])
tx('''On the landings after No. 200, 300, 500 and 1000 a parcel with a red ribbon waits for whoever has come so far. Everybody of the party opens it for themselves, once. What is in it is yours for good and comes home with you.''',
   '''На площадках после номеров 200, 300, 500 и 1000 тех, кто дошёл, ждёт посылка с красной лентой. Каждый из компании открывает её для себя, один раз. То, что внутри, твоё насовсем и вернётся домой вместе с тобой.''')
spot(['wing_case'], '''**After No. 200: a suitcase.** Opened in the waking world, it is your cloakroom at the hotel ([[hotel_cloakroom]]), with all that you have left there. You can put things in and take them out. It is of no use to a thief: everybody finds their own things in it.''',
     '''**После номера 200: чемодан.** Открытый наяву, он — твоя камера хранения в отеле ([[hotel_cloakroom]]), со всем, что ты там оставил. Можно и класть, и забирать. Вору он ни к чему: каждый находит в нём своё.''')
spot(['wing_view'], '''**After No. 300: two windows with a view.** Hang them on walls, two blocks by two each. In the one you see what is in front of the other, however far away it hangs, in another dimension or in your own number. The picture is renewed every ten seconds while somebody is over there, and every two minutes while nobody is. Broken off the wall, a window can be hung again.''',
     '''**После номера 300: два окна с видом.** Повесь их на стены, каждое два блока на два. В одном видно то, что перед другим, как бы далеко оно ни висело, хоть в другом измерении или в твоём номере. Картина обновляется раз в десять секунд, пока там кто-то есть, и раз в две минуты, пока никого нет. Снятое со стены окно можно повесить снова.''')
spot(['wing_chain'], '''**After No. 500: two door chains.** Use one on a door from the side you are going to be on. From that side the door opens as always. From the other it opens to nobody: not to a hand, not to a villager, not to redstone. It can still be broken. A touch from the inside takes the chain off.''',
     '''**После номера 500: две дверные цепочки.** Используй цепочку на двери с той стороны, с которой останешься. С неё дверь открывается как всегда. С другой не откроется никому: ни рукой, ни жителем, ни от редстоуна. Сломать её всё ещё можно. Чтобы снять цепочку, дотронься до неё изнутри.''')
spot(['wing_exit'], '''**After No. 1000: two exit signs** that shine green by themselves, and with them the ways of the staff ([[wing_staff]]).''',
     '''**После номера 1000: два указателя выхода**, которые сами светятся зелёным, а вместе с ними служебный ход ([[wing_staff]]).''')

bch('wing_staff', 'own', 'wing_exit', 'Open the parcel after room 1000', 'Откройте посылку после номера 1000', title=('Staff Only', 'Служебный ход'))
tx('''Whoever has opened the parcel after No. 1000 may use the ways of the staff between their own doors.

In your number, touch the door **with the key in your hand**. You are asked which of your doors to leave by, and the door opens there. With an empty hand it opens where you came in, as always.

This works once a night, for the owner of the number and awake, and only to doors whose plates have taken root ([[own_door]]).''',
   '''Кто открыл посылку после номера 1000, может ходить между своими дверями служебным ходом.

В своём номере дотронься до двери **с ключом в руке**. Тебя спросят, через какую из твоих дверей выйти, и откроется она. С пустой рукой дверь, как всегда, откроется туда, откуда ты вошёл.

Служебный ход открыт раз за ночь, хозяину номера, наяву, и ведёт только к дверям, на которых прижилась табличка ([[own_door]]).''')

bch('wing_thirteen', 'own', 'hotel_plate', 'Find room 1313', 'Найдите номер 1313', title=('No. 1313', 'Номер 1313'))
tx('''After No. 1312 the corridor looks like any other. Stand still in it for thirteen seconds, as after every twelfth number, and a door comes through the wallpaper.

Somebody lived here for a long time and has moved out. The cat sleeps on the bed. On the table lie the last postcard ([[wing_postcards]]) and a tag ([[wing_tag]]), both for you.

**And one more thing.** Whoever has been here may ask the Porter for the number 13: he writes it down without a word.''',
   '''Коридор после номера 1312 с виду такой же, как все. Постой в нём, не двигаясь, тринадцать секунд, как после каждого двенадцатого, и сквозь обои проступит дверь.

Здесь долго жили и съехали. На кровати спит кот. На столике лежат последняя открытка ([[wing_postcards]]) и бирка ([[wing_tag]]), и то и другое для тебя.

**И ещё одно.** Кто побывал здесь, может попросить у Портье число 13: тот запишет его без единого слова.''')

bch('wing_tag', 'own', 'wing_tag', 'Take the tag from the table in room 1313', 'Возьмите бирку со столика в номере 1313', title=('A Tag of Brass', 'Латунная бирка'), items=['wing_tag'])
tx('''A brass tag with 13 struck into it. There is one for every guest who comes there, and it is to be had nowhere else.

There is somebody in the hotel who has worn a blank one all his life ([[hotel_cat]]). When you meet him, on a landing, in the lobby or in a cosy room, use the tag on him ([[wing_cat]]).''',
   '''Латунная бирка, на которой выбито 13. Она ждёт каждого гостя, который туда дойдёт, и больше её нигде не достать.

В отеле есть тот, кто всю жизнь носит пустую ([[hotel_cat]]). Когда встретишь его, на площадке, в холле или в уютном номере, используй на нём бирку ([[wing_cat]]).''')

bch('wing_cat', 'own', 'hotel_cat_spawn_egg', 'Give the tag to the Cat without a Number', 'Отдайте бирку коту без номера', title=('Cat Thirteen', 'Кот Тринадцатый'))
mob('wing_cat', 'He has a number now, and he goes home with whoever has given it to him.', 'Теперь у него есть номер, и домой он идёт с тем, кто его дал.', scale=46)
tx('''The morning after you have given him the tag he sits beside you. If you lose sight of him, or he falls out of the world, he is back the next morning. Nothing can hurt him.

**He follows you.** Use him, and he stays where he is, and after a while falls asleep; use him again, and he comes along.

**Where he sleeps, nothing hostile comes out of the dark** within 24 blocks of him.

**When you lie down, he sleeps on your feet,** and stays there while you dream, so that nothing appears near your body. If something comes within 12 blocks of it all the same, he hisses, and you hear it in your dream.

**He hisses at whatever is behind your back,** within 12 blocks. A creeper close to him forgets what it came for.''',
   '''Наутро после того, как ты отдал ему бирку, он сидит рядом. Если потеряешь его из виду или он упадёт за край мира, следующим утром он снова здесь. Навредить ему ничто не может.

**Он ходит за тобой.** Дотронься до него, и он останется, где сидит, а немного погодя уснёт; дотронься ещё раз, и он пойдёт с тобой.

**Там, где он спит, из темноты не появляются враги** в 24 блоках вокруг.

**Когда ты ложишься, он спит у тебя в ногах** и остаётся там, пока ты видишь сон, так что рядом с телом никто не появится. Если кто-то всё же подойдёт к нему ближе 12 блоков, кот зашипит, и во сне это слышно.

**Он шипит на тех, кто у тебя за спиной,** в 12 блоках. Крипер рядом с ним забывает, зачем пришёл.''')
