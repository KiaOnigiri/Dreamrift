# The section of the dream book about the hotel. It stands in the book from the night its door has stood in one's dream; each chapter opens when what it is about
# has been met. Numbers here are those of the code. Run from gen_data.py after book_d*.py, by the same words (bcat, bch, tx, craft, spot, mob).
bcat('hotel', 'hotel_card', 'The Thirteenth Hour', 'Тринадцатый час',
     'A hotel that stands between midnight and one. Its rooms go by number, its staff goes by rules, and nobody has to stay in it.',
     'Отель, который стоит между полуночью и часом ночи. Номера в нём идут по порядку, персонал живёт по правилам, и останавливаться в нём никто не обязан.')
BOOK_CATS[-1]['apart'] = True

# ---------------------------------------------------------------- how one comes there
bch('hotel_door', 'hotel', 'hotel_door_mahogany', 'Find the door with the number 1 in your own dream', 'Найдите в своём сне дверь с номером 1', title=('The Door with the Number 1', 'Дверь с номером 1'))
tx('''After your first walk on the common plane ([[plane]]) a door stands in your own dream, not far from where you come to yourself. It has no wall about it. The number on it is 1, light falls from under it, and now and then somebody knocks on it from the inside.

Nothing comes of it by itself. Walk by, and it will stand there the next night too.

Lay a hand on it: a key turns on the other side, and a moment later it opens. Go through, and you are in the lobby of a hotel ([[hotel_lobby]]). The rest of the night is spent there; your own dream is over. The first visit is free of charge.

The door comes back every night until the Porter has given you his card. From then on the way in is the card ([[hotel_card]]).''',
   '''После первого выхода на общий план ([[plane]]) в твоём собственном сне появляется дверь, недалеко от места, где ты приходишь в себя. Стен вокруг неё нет. На ней номер 1, из-под неё идёт свет, и время от времени в неё стучат изнутри.

Сама она ничего не делает. Пройди мимо, и следующей ночью она будет стоять снова.

Дотронься до неё: с той стороны повернётся ключ, и через миг она откроется. Войди: за ней холл отеля ([[hotel_lobby]]). Остаток ночи пройдёт там, а твой сон на этом кончится. Первый визит бесплатный.

Дверь возвращается каждую ночь, пока Портье не вручит тебе визитку. С этого дня вход в отель только по визитке ([[hotel_card]]).''')

bch('hotel_card', 'hotel', 'hotel_card', 'Get a visiting card from the Porter', 'Получите визитку у портье', title=('A Card under the Pillow', 'Визитка под подушкой'), items=['hotel_card'])
tx('''## Checking in
Use the card on a bed that has a dreamer's headboard. It goes under the pillow, and 8 dreams are taken out of your vials: that is the deposit. The next sleep in this bed begins in the lobby of the hotel. In the morning the card lies by the bed again.

If you have changed your mind, crouch and use the bed with an empty hand: the card and the deposit come back.

Without the card under the pillow every sleep is as it always was.

## How long a night lasts
The hotel wakes its guests a little before dawn; a minute earlier a clock strikes. A sleep begun by day lasts 8 minutes.

## Together
Up to four guests, each with a card or a door of their own, share one stay if their beds stand within 8 blocks of one another. Whoever falls asleep later comes to the same lobby.

## If the card is lost
A guest who has no card for a day finds a new one in a pocket.''',
   '''## Заселение
Нажми визиткой на кровать, у которой стоит изголовье сновидца. Она ляжет под подушку, а из фиалов, что при тебе, возьмут 8 грёз: это задаток. Следующий сон в этой кровати начнётся в холле отеля. Утром визитка снова лежит у кровати.

Если передумал, присядь и нажми на кровать пустой рукой: вернутся и визитка, и задаток.

Без визитки под подушкой сны остаются такими же, как были.

## Сколько длится ночь
Отель будит гостей незадолго до рассвета. За минуту до этого бьют часы. Сон, начатый днём, длится 8 минут.

## Компанией
До четырёх гостей селятся вместе, если их кровати стоят не дальше 8 блоков друг от друга. Каждому нужна визитка или своя дверь с номером 1; кто уснёт позже, придёт в тот же холл.

## Если визитка потерялась
Гость, у которого сутки нет визитки, находит в кармане новую.''')

bch('hotel_lobby', 'hotel', 'hotel_bell', 'Enter the lobby of the hotel', 'Войдите в холл отеля', title=('The Lobby and Mr Five-To', 'Холл и господин Без Пяти'),
    items=['hotel_booklet', 'hotel_booklets', 'hotel_guest_book'])
mob('hotel_porter', 'Behind the desk stands the Porter, Mr Five-To. He has a desk bell for a head and never leaves his place.', 'За стойкой стоит Портье, господин Без Пяти. Вместо головы у него звонок, и с места он не сходит.', scale=26)
tx('''## The bell is rung once
Ring the bell on the desk, or turn to the Porter himself, and he opens the desk for you ([[hotel_cloakroom]], [[hotel_tips]]). On the first evening he gives you his card and the house rules.

Ring again within five seconds, and he raises a finger. A third ring in a row offends him: in the lobby the desk is shut for a minute; on a landing he sends the lift five numbers down with you in it.

## What else is here
It is safe in the lobby, and hands stop shaking here ([[hotel_tremble]]). There is a fire, a piano one can play and a window, and behind the window a house just like this one, where every window is lit.
**The door on** leads to No. 1 ([[hotel_numbers]]).
**The lift** goes to every landing you have been to ([[hotel_liftman]]).
**The guest book** keeps the names of all who have stayed here, how far each has come, and a line in their own words.
**The house rules** are blank at first. A line appears when you have run into its rule, whether you kept it or not.''',
   '''## В звонок звонят один раз
Позвони в звонок на стойке или обратись к самому Портье, и он откроет стойку ([[hotel_cloakroom]], [[hotel_tips]]). В первый вечер он вручает визитку и правила проживания.

Позвонишь ещё раз за пять секунд, и он поднимет палец. Третий звонок подряд его обижает: в холле стойка закрывается на минуту, а на площадке он отправляет лифт с тобой на пять номеров вниз.

## Что здесь ещё
В холле безопасно, и руки здесь перестают дрожать ([[hotel_tremble]]). Есть камин, пианино, на котором можно играть, и окно, а за окном такой же дом, где горят все окна.
**Дверь дальше** ведёт в номер 1 ([[hotel_numbers]]).
**Лифт** едет на любую площадку, где ты уже был ([[hotel_liftman]]).
**Гостевая книга** хранит имена всех, кто здесь останавливался, кто как далеко дошёл, и по строчке от каждого.
**Правила проживания** сначала пусты. Строка проступает, когда ты столкнулся с правилом, выполнил ты его или нет.''')

bch('hotel_numbers', 'hotel', 'hotel_plate', 'Enter room 1 of the hotel', 'Войдите в номер 1', title=('Numbers in Order', 'Номера по порядку'), items=['hotel_key'])
tx('''## Always one more
Behind the door of every room is the next number, and the door on tells which. What you have passed is not there any more: the door behind you shuts, and the rooms are cleared.

An opened door waits ten seconds for those of your party who are behind.

**A door that breaks the count lies.** Behind it you are three numbers back.

After No. 12 comes No. 14. The staff will tell you that this is how it has always been.

## Listen first
Come up to a shut door and you hear what is behind it: water, snoring, a musical box, steps, a lift, or nothing. This is always true.

## Locked
If the handle does not give way, the room is locked and its key lies in this same room: in a drawer, a wardrobe, a suitcase or on a hook. Look for it in everything that can be opened. A key fits its own number only.

## What is found
Drawers, wardrobes and suitcases may hold tips, dreams, brass digits, a robe, a drawing for the workbench ([[hotel_plan_walls]]), or nothing at all. What you have found comes home with you only if you leave in the right way ([[hotel_out]]).''',
   '''## Всегда на один больше
За дверью каждой комнаты следующий номер, и он на этой двери написан. Пройденного больше нет: дверь за спиной закрывается, и комнаты убирают.

Открытая дверь десять секунд ждёт тех из компании, кто отстал.

**Дверь, которая нарушает счёт, врёт.** За ней ты окажешься на три номера назад.

После номера 12 идёт 14. Персонал скажет, что так было всегда.

## Сначала послушай
Подойди к закрытой двери, и услышишь, что за ней: вода, храп, шкатулка, шаги, лифт или ничего. Это всегда правда.

## Заперто
Если номер заперт, ключ лежит в этой же комнате: в ящике, шкафу, чемодане или на крючке. Он подходит только к своему номеру.

## Что находят
В ящиках, шкафах и чемоданах лежат чаевые, грёзы, цифры, халат, [[hotel_plan_walls|чертежи]] или ничего. Найденное вернётся с тобой, если [[hotel_out|выписаться]].''')

bch('hotel_landing', 'hotel', 'hotel_vending', 'Reach the landing after room 10', 'Дойдите до площадки после номера 10', title=('The Landing', 'Площадка'))
tx('''After every tenth number there is a landing: a desk with the Porter behind it, a lift, a bench and a drinks machine. Nobody comes after you here.

This is the place to decide: on, or home.

**What you have carried to a landing is yours.** If dawn catches you later, or the sleep runs out, these things come home with you, and only what was found after the landing stays in the hotel.

**The lift remembers landings.** The next night can begin from any of them: go from the lobby by lift ([[hotel_liftman]]).

**The drinks machine** takes tips: tea for 1, cocoa for 2, a sign for a door for 3 ([[hotel_sign]]).

The musical box on a landing runs down a little more on every floor.''',
   '''После каждого десятого номера стоит площадка: стойка с Портье, лифт, скамья и автомат с напитками. Здесь за тобой никто не придёт.

Здесь решают: дальше или домой.

**Донесённое до площадки твоё.** Если потом застанет рассвет или кончится сон, эти вещи вернутся с тобой, а в отеле останется только то, что нашлось после площадки.

**Лифт помнит площадки.** Следующую ночь можно начать с любой: поезжай туда из холла ([[hotel_liftman]]).

**Автомат** берёт чаевые: чай за 1, какао за 2, табличка на дверь за 3 ([[hotel_sign]]).

Чем выше площадка, тем медленнее играет на ней шкатулка.''')

bch('hotel_out', 'hotel', 'hotel_suitcase_medium', 'Finish a night in the hotel', 'Завершите ночь в отеле', title=('Checking Out', 'Как выписаться'))
tx('''How a night ends decides what comes home.

**You check out.** On a landing or in the lobby press the button at the desk, or simply wake. Everything you have found comes home, the deposit comes back.

**Dawn, or the sleep has run out.** The hotel checks you out itself, as if from the last landing: what was found after it stays there. The deposit comes back. It is the same if you leave the game.

**You are put out.** You died in the dream, somebody struck or woke your body, or you woke in the middle of a room. All of this night's finds and the deposit are gone.

To wake in a room you have to ask twice within four seconds, so that it does not happen by mistake.

What you have brought along is yours in any case, and so is what lies in the cloakroom or was sent to the bed ([[hotel_cloakroom]]). Tips and keys never leave the hotel; the tips you had left wait at the desk.

## When one of the party is put out
The others can call them back at the desk for 5 tips. A telephone rings in the head of the one who was put out: let them fall asleep by any headboard before dawn, and they come to the farthest landing of the party.''',
   '''От того, как кончилась ночь, зависит, что вернётся с тобой.

**Ты выписался.** На площадке или в холле нажми кнопку у стойки или просто проснись. Всё найденное вернётся с тобой, задаток тоже.

**Рассвет или кончился сон.** Отель выписывает сам, как с последней площадки: что нашлось после неё, остаётся там. Задаток возвращают. То же самое, если выйти из игры.

**Тебя выселили.** Ты умер во сне, твоё тело ударили или разбудили, или ты проснулся посреди номера. Пропадают все находки этой ночи и задаток.

Чтобы проснуться в номере, надо попросить об этом дважды за четыре секунды: так это не выйдет случайно.

То, что ты принёс с собой, в любом случае твоё, как и то, что лежит в камере хранения или отправлено к кровати ([[hotel_cloakroom]]). Чаевые и ключи из отеля не выносят; оставшиеся чаевые ждут тебя у стойки.

## Если выселили кого-то из компании
Остальные могут вернуть его у стойки за 5 чаевых. У выселенного в голове зазвонит телефон: пусть уснёт у любого изголовья до рассвета, и он придёт на самую дальнюю площадку компании.''')

bch('hotel_cloakroom', 'hotel', 'hotel_suitcase_large', 'Open the reception desk of the hotel', 'Откройте стойку отеля', title=('The Cloakroom', 'Камера хранения'))
tx('''The Porter keeps things at the desk of the lobby and of every landing, and it is one and the same cloakroom everywhere.

**To the bed.** What you put here will lie by your bed when you wake, whatever becomes of you. One place at first, two from the landing after No. 20, three from the one after No. 50.

**The cloakroom.** Nine places, and nine more with every step of the guest card ([[hotel_guest_card]]). What lies here lies here from night to night. It is a good place for what you want to have at hand in other dreams.

**Lost and found.** What the Bellhop has run away with and you have not got back turns up here. It is given out for 2 tips ([[hotel_bellhop]]).''',
   '''Портье принимает вещи у стойки в холле и на каждой площадке, и это везде одна и та же камера хранения.

**К кровати.** Что сюда положено, будет лежать у твоей кровати, когда проснёшься, что бы с тобой ни случилось. Сначала место одно, с площадки после номера 20 их два, с площадки после номера 50 три.

**Камера хранения.** Девять мест и ещё девять с каждой ступенью карты гостя ([[hotel_guest_card]]). Вещи лежат здесь от ночи к ночи. Сюда удобно класть то, что хочется иметь под рукой в других снах.

**Бюро находок.** Сюда попадает то, с чем убежал Коридорный, если его не догнали. Выдают за 2 чаевых ([[hotel_bellhop]]).''')

bch('hotel_guest_card', 'hotel', 'hotel_guest_card', 'Reach the landing after room 20', 'Дойдите до площадки после номера 20', title=('The Guest Card', 'Карта гостя'), items=['hotel_guest_card'])
tx('''On the landing after No. 20 the Porter hands you a bronze guest card. It is good in every dream: your own, somebody else's, on the plane.

**Once a night** use it in a dream and choose what is to be brought. The Bellhop comes out from behind your back, lays one whole stack out of your cloakroom at your feet and bows ([[hotel_cloakroom]]). Food, a weapon, a totem: whatever you have left there beforehand. What was found in the hotel comes home with you from that dream too.

Every card adds nine places to the cloakroom, and each comes in place of the one before.

**Silver**, on the landing after No. 40. At dawn the hotel lets you stay a minute longer than other guests.

**Gold**, on the landing after No. 60. While you dream, wherever that is, the house looks after the bed you lie in. If a player comes within sixteen blocks of your body, or a monster within eight, you hear a desk bell. Look at the card: the name is on it.

**Black**, on the landing after No. 80. The staff has doors of its own everywhere. Once a night crouch in any dream but the hotel and use the card: such a door stands before you. Behind it is the highest landing you have reached, and what you have gathered in that dream goes along. Out of a fight with one of the great ones no door leads.

**The card of a permanent guest** is for whoever has stopped the Manager ([[hotel_manager]]).''',
   '''На площадке после номера 20 Портье вручает бронзовую карту гостя. Она действует в любом сне: в своём, в чужом, на плане.

**Раз за ночь** используй её во сне и выбери, что принести. Коридорный выйдет у тебя из-за спины, отдаст целую стопку из твоей камеры хранения и поклонится ([[hotel_cloakroom]]). Еда, оружие, тотем: всё, что ты заранее туда положил. Найденное в отеле вернётся с тобой домой и из этого сна.

Каждая карта прибавляет девять мест в камере хранения и приходит на смену прежней.

**Серебряная**, на площадке после номера 40. На рассвете отель даёт тебе на минуту больше, чем другим гостям.

**Золотая**, на площадке после номера 60. Пока ты видишь сон, где бы то ни было, отель присматривает за кроватью, в которой ты лежишь. Если к твоему телу подойдёт игрок ближе шестнадцати блоков или монстр ближе восьми, услышишь звонок. Наведи курсор на карту: на ней имя.

**Чёрная**, на площадке после номера 80. У персонала везде есть свои двери. Раз за ночь присядь в любом сне, кроме самого отеля, и используй карту: такая дверь встанет перед тобой. За ней самая дальняя площадка, где ты был, и всё, что ты собрал в этом сне, уйдёт с тобой. Из боя с одним из великих не уводит никакая дверь.

**Карта постоянного гостя** достаётся тому, кто остановил Управляющего ([[hotel_manager]]).''')

bch('hotel_tips', 'hotel', 'hotel_tip', 'Give a tip to the Bellhop', 'Дайте чаевые коридорному', title=('Tips', 'Чаевые'), items=['hotel_tip'])
tx('''Tips are the money of the hotel. They lie in drawers, wardrobes and suitcases, and the Bellhop adds two or three of his own when he has been caught ([[hotel_bellhop]]). They cannot be taken home, but what is left of them waits at the desk for the next night.

**Courtesy pays too.** Once a night the Porter gives a tip to a guest who greets him or rings once and leaves it at that. And in a corridor full of other people's doors try the handle where light shows under the door: whoever is in may push a coin out, to be left in peace. Or knock back.

## What they buy
**The Bellhop**: 1. He carries your things to the landing and points out a hiding place.
**The Liftman**: 1. He goes where you tell him ([[hotel_liftman]]).
**The machine on a landing**: tea 1, cocoa 2, a sign for a door 3.
**The desk**: a desk bell 8 ([[hotel_bell]]), any drawing for the workbench 10, a supper brought to the room 3 ([[hotel_bellhop]]), a thing out of lost and found 2, calling back a companion 5.''',
   '''Чаевые это деньги отеля. Они лежат в ящиках, шкафах и чемоданах, и ещё две-три монеты добавляет пойманный Коридорный ([[hotel_bellhop]]). Домой их не вынести, но всё, что осталось, ждёт тебя у стойки до следующей ночи.

**Вежливость тоже окупается.** Раз за ночь Портье даёт монету гостю, который поздоровался или позвонил один раз и больше не звонит. А в коридоре чужих дверей нажми на ручку там, где из-под двери виден свет: жилец может вытолкнуть монету, лишь бы ты отошёл. Или постучит в ответ.

## На что они идут
**Коридорному**: 1. Донесёт вещи до площадки и покажет тайник.
**Лифтёру**: 1. Поедет туда, куда сказано ([[hotel_liftman]]).
**В автомат на площадке**: чай 1, какао 2, табличка на дверь 3.
**У стойки**: звонок 8 ([[hotel_bell]]), любой чертёж для верстака 10, ужин в номер 3 ([[hotel_bellhop]]), вещь из бюро находок 2, вернуть товарища 5.''')

bch('hotel_tremble', 'hotel', 'hotel_tea', 'Get the Tremble effect in the hotel', 'Получите в отеле эффект «Дрожь»', title=('The Tremble', 'Дрожь'), items=['hotel_tea', 'hotel_cocoa'])
tx('''Fright gathers in the hands. The more of it there is, the more they shake: aim wanders, steps grow shorter, blows slower, colours fade, and in the end you hear your own heart. There are three degrees of it, and each takes 6 %% of your speed and 10 %% of the speed of your blows.

It passes by itself, but slowly. What helps, from least to most:
**quiet**, where nothing happens;
**a safe place**: the lobby, a landing, a cosy room;
**a fire** within three blocks;
**a blanket**: sit down in an armchair that has one;
**a cup of tea** takes off almost a third at once, **a cup of cocoa** almost half and heals a little besides;
**a supper** brought to the room takes off all of it ([[hotel_bellhop]]).

In the [[hotel_robe|hotel robe]] you are a quarter braver.

How frightening the hotel is on this server the command /dreamrift hotel will tell; it can be made gentler or closed. How much the hands shake on the screen is set by the game's own slider for distortion effects.''',
   '''Страх копится в руках. Чем его больше, тем сильнее они дрожат: прицел гуляет, шаг короче, удары реже, цвета блекнут, а под конец слышно собственное сердце. У дрожи три ступени, каждая отнимает 6 %% скорости и 10 %% скорости ударов.

Она проходит сама, но медленно. Что помогает, от слабого к сильному:
**тишина**: постой там, где ничего не происходит;
**безопасное место**: холл, площадка, уютный номер;
**огонь** в трёх блоках;
**плед**: сядь в кресло, на котором он лежит;
**чашка чая** сразу снимает почти треть, **чашка какао** почти половину и немного лечит;
**ужин в номер** снимает её всю ([[hotel_bellhop]]).

В халате отеля ты на четверть храбрее ([[hotel_robe]]).

Насколько отель страшен на этом сервере, скажет команда /dreamrift hotel; его можно сделать мягче или закрыть совсем. А дрожат ли руки на экране, решает настройка искажений в самой игре.''')

bch('hotel_cozy', 'hotel', 'hotel_armchair', 'Enter a cosy room of the hotel', 'Войдите в уютный номер отеля', title=('Cosy Rooms', 'Уютные номера'))
tx('''Among the ten numbers of every floor there is one where nothing will happen. There is a fire, armchairs, tea that does not run out, a wireless that whispers the weather of the waking world, and a cat asleep ([[hotel_cat]]).

One can stay as long as one likes. Only the night goes on.

**Tea** from the service on a table steadies the hands and feeds a little; in such a room it is filled again after half a minute.
**An armchair with a blanket** calms sooner than anything else.
**The wireless** tells how many minutes of clear sky, rain or storm are left out there, where your body lies.''',
   '''На каждом этаже есть один номер, где ничего не случится. Там огонь, кресла, чай, который не кончается, радио, которое шепчет, и спящий [[hotel_cat|кот]].

Сидеть можно сколько хочешь. Только ночь идёт.

**Чай** из сервиза унимает дрожь и немного кормит; доливают его через полминуты.
**Кресло с пледом** успокаивает быстрее всего остального.
**Радио** говорит, сколько минут там, где лежит твоё тело, ещё будет ясно, дождь или гроза.''')

# ---------------------------------------------------------------- the floors above the twentieth number
bch('hotel_linen', 'hotel', 'hotel_sheet', 'Enter room 21 of the hotel', 'Войдите в номер 21', title=('The Linen Floor', 'Бельевой этаж'), items=['hotel_sheet'])
tx('''Numbers 21 to 30. Instead of walls there are sheets here, hung up to dry and never taken in.

**Walk into a sheet**: it opens before you and falls to behind your back. One cannot see through it, but one can see whose feet are under the hem.

Now and then somebody walks behind the sheets. That is a shadow and nothing more: draw the cloth aside, and there is nobody.

In the beds of this floor one had better be asleep when keys are heard ([[hotel_matron]]).''',
   '''Номера с 21 по 30. Вместо стен здесь простыни: их повесили сушить и не сняли.

**Иди прямо на простыню**: она расступится и сомкнётся у тебя за спиной. Сквозь неё ничего не видно, зато под нижним краем видны ноги.

Иногда за простынями кто-то ходит. Это только тень: отодвинешь ткань, а там никого.

Когда на этом этаже звенят ключи, лучше лежать в кровати и спать ([[hotel_matron]]).''')
craft('hotel_sheet', 'Any dye colours it. Awake it parts for whoever walks through, too.', 'Берёт любой краситель. Наяву она тоже расступается перед тем, кто идёт.')
craft('hotel_linen', 'The same sheets, folded. A dye takes on some of them, and the white ones stay white.', 'Те же простыни, сложенные стопкой. Краситель ложится не на все: белые остаются белыми.')

bch('hotel_flood', 'hotel', 'hotel_bath', 'Enter room 31 of the hotel', 'Войдите в номер 31', title=('The Flooded Floor', 'Затопленный этаж'))
tx('''Numbers 31 to 40. The water stands under the ceiling, with nothing beneath to hold it, and its drops fall upwards.

**Dive up.** Climb on something or jump until your head is in the water, and swim: beds, armchairs and suitcases float up there. A suitcase that floats opens like any other. For a breath of air come down.

The clocks have stopped on this floor, and so have some of the guests ([[hotel_oversleeper]]).''',
   '''Номера с 31 по 40. Вода стоит под потолком, снизу её ничто не держит, а капли с неё падают вверх.

**Ныряй вверх.** Залезь на что-нибудь или подпрыгни, чтобы голова оказалась в воде, и плыви: там плавают кровати, кресла и чемоданы. Плавающий чемодан открывается как обычный. За воздухом опускайся вниз.

Часы на этом этаже стоят, и некоторые постояльцы тоже никуда не торопятся ([[hotel_oversleeper]]).''')

bch('hotel_upside', 'hotel', 'hotel_chandelier', 'Enter room 41 of the hotel', 'Войдите в номер 41', title=('The Floor Upside Down', 'Этаж вверх дном'))
tx('''Numbers 41 to 50. The furniture stands on the ceiling, the chandeliers grow out of the floor, and whoever furnished it saw nothing wrong with that.

**Look up.** A drawer or a suitcase over your head opens too, if you can reach it. A key may hang there as well as lie below.

Somebody lives behind the walls ([[hotel_neighbour]]).''',
   '''Номера с 41 по 50. Мебель стоит на потолке, люстры растут из пола, и тот, кто всё это расставил, ничего странного не заметил.

**Смотри вверх.** Ящик или чемодан над головой тоже открывается, если до него достать. Ключ может быть и там.

За стенами кто-то живёт ([[hotel_neighbour]]).''')

bch('hotel_garden', 'hotel', 'hotel_ivy', 'Enter room 51 of the hotel', 'Войдите в номер 51', title=('The Winter Garden', 'Зимний сад'), items=['hotel_ivy', 'hotel_garden_glass'])
tx('''Numbers 51 to 60. Ivy has taken the wallpaper and roots have taken the floor. The roof is glass, and over it stands the night of the common plane.

Everybody whom you know from the floors below may turn up here, one after another. Listen at the door twice.

Doors grow in this garden, but not all of them are ripe ([[hotel_room_door_tree]]).''',
   '''Номера с 51 по 60. Обои заняты плющом, полы корнями, крыша стеклянная, а над ней ночь общего плана.

Здесь может встретиться каждый, кого ты знаешь по нижним этажам, один за другим. У двери прислушайся дважды.

В этом саду растут двери, но зрелые не все ([[hotel_room_door_tree]]).''')

exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_book3.py'), encoding='utf-8').read())
late_floors()

# ---------------------------------------------------------------- who works there
bch('hotel_bellhop', 'hotel', 'hotel_bellhop_spawn_egg', 'Meet the Bellhop', 'Встретьте коридорного', title=('The Bellhop', 'Коридорный'), items=['hotel_supper'])
mob('hotel_bellhop', 'Three suitcases on thin legs, a cap on top, and two eyes in the slit under the lid.', 'Три чемодана на тонких ножках, сверху шапочка, а из щели под крышкой глядят глаза.', scale=34)
tx('''**What you hear**: pattering feet and the snap of locks, two seconds before he comes in.

He walks up to you, opens the upper case a little and holds out a hand. He asks **once** and waits seven seconds.

**Give him a tip** (use one on him), and he is yours until the landing: he carries nine stacks for you in his upper suitcase, which opens when you use him, and he walks up to a thing in the room worth looking into.

**Give him nothing**, and he snatches something out of your pockets and runs. He runs for twenty seconds. Strike him, and he gives it back with two or three tips on top. If he gets away, the thing is in lost and found on the next landing ([[hotel_cloakroom]]).

## Supper in the room
At the desk of the lobby and of a landing you can order a supper for 3 tips. The Bellhop brings it to one of the next rooms, to the door you came in by. He **knocks twice** and waits. Open to him, and he hands you the tray. If you go on without opening, he tries again in a later room, and to a landing he comes running without any knocking.

The supper fills you almost to the brim, heals a little and takes the whole of the tremble off.

**If there are three knocks, it is not he.** That happens before almost every second supper. Do not open and go on: the true one comes later. Whoever opens sees nobody, the lamps go out one after another, and there is no supper that time.''',
   '''**Что слышно**: топот и щелчок замков, за две секунды до того, как он войдёт.

Он подходит, приоткрывает верхний чемодан и протягивает руку. Просит он **один раз** и ждёт семь секунд.

**Дай чаевые** (нажми ими на него), и до площадки он твой: несёт девять стопок в верхнем чемодане, который открывается, если нажать на Коридорного, и подходит к тому в комнате, куда стоит заглянуть.

**Не дашь**, и он выхватит что-нибудь из карманов и побежит. Бегает он двадцать секунд. Ударь его, и он вернёт вещь и добавит две-три монеты. Если ушёл, вещь найдётся в бюро находок на следующей площадке ([[hotel_cloakroom]]).

## Ужин в номер
У стойки в холле и на площадке можно заказать ужин за 3 чаевых. Коридорный принесёт его в один из следующих номеров, к той двери, через которую ты вошёл. Он **стучит два раза** и ждёт. Открой, и он отдаст поднос. Если уйти дальше, не открыв, он попробует ещё раз в другом номере, а на площадку прибежит с ужином безо всякого стука.

Ужин почти полностью насыщает, немного лечит и снимает всю дрожь.

**Если стук тройной, это не он.** Так бывает почти перед каждым вторым ужином. Не открывай и иди дальше: настоящий придёт позже. Кто откроет, никого не увидит, лампы погаснут одна за другой, а ужина в этот раз не будет.''')

bch('hotel_cart', 'hotel', 'hotel_suitcase_small', 'Encounter the Luggage Cart', 'Встретьте багажную тележку', title=('The Luggage Cart', 'Багажная тележка'))
mob('hotel_cart', 'A cart for luggage with a lantern in front. Nobody pushes it.', 'Тележка для багажа с фонарём впереди. Её никто не толкает.', scale=26)
tx('''**What you hear and see**: the lamps blink one after another, and wheels squeak nearer. From the first blink you have a little over four seconds.

It comes in at the door you came by, keeps to the middle of the carpet and leaves by the door on. Whoever is in its way is taken **five numbers back**, but never past the last landing.

**What to do**: stand by the wall, in a niche, behind furniture or in a wardrobe (crouch and use it with an empty hand). It passes a block away and does not turn.

**Or hang a sign** on the door on, [[hotel_sign|the red side out]]: the cart waits before it and rolls back.

At first it only knocks you aside.''',
   '''**Что слышно и видно**: лампы мигают по очереди, и нарастает скрип колёс. У тебя чуть больше четырёх секунд.

Она въезжает в дверь, через которую вошёл ты, держится середины ковра и уезжает в дверь дальше. Кого застанет на пути, увозит **на пять номеров назад**, но не дальше последней площадки.

**Что делать**: встань вплотную к стене, в нишу, за мебель или в шкаф (присядь и нажми на него пустой рукой). Она пройдёт в блоке от тебя и не свернёт.

**Или повесь табличку** «Не беспокоить» на дверь дальше ([[hotel_sign|красной стороной]]): тележка постоит и уедет назад.

В первый раз она только сбивает с ног.''')

bch('hotel_paperer', 'hotel', 'hotel_wallpaper_damask_red', 'Encounter the Paperer', 'Встретьте обойника', title=('The Paperer', 'Обойник'))
tx('''He is flat and lives in the wallpaper. What you see of him is the pattern: it ripples and bulges where he slides along the wall.

**What you hear**: a rustle, as if paper were being smoothed.

He cannot leave the wall. If you come within a little more than a block of it where he is, he leans out, and half a second later two paper hands take hold of you.

**What to do**: keep to the carpet in the middle. Where the room is narrow, wait till he is at the other end.

**He does not cross torn paper.** Three blows tear a strip off a wall, one is enough with shears or a sword. A torn strip on either side of the door shuts him out of it for good.

**If he has got you**: throw yourself about. Any key will do, and it takes nine jerks. The longer he holds you the more it hurts, half a heart every two seconds. When he lets go he sulks for a while.

The first time he only frightens.''',
   '''Он плоский и живёт в обоях. Видно от него только рисунок: там, где он скользит по стене, узор идёт рябью и вспухает.

**Что слышно**: шорох, будто разглаживают бумагу.

Сойти со стены он не может. Но если подойти к ней ближе чем на блок с небольшим там, где он сейчас, он высунется, и через полсекунды тебя схватят две бумажные руки.

**Что делать**: держись ковра посередине. Где узко, пережди, пока он уйдёт в другой конец.

**Через рваные обои он не проходит.** Полосу со стены срывают три удара, а ножницами или мечом хватает одного. Порви обои по обе стороны двери, и к ней он уже не подойдёт.

**Если схватил**: вырывайся. Годится любая клавиша, хватит девяти рывков. Чем дольше держит, тем больнее: полсердца каждые две секунды. Отпустив, он какое-то время дуется.

В первый раз он только пугает.''')

bch('hotel_liftman', 'hotel', 'minecraft:iron_door', 'Use the lift of the hotel', 'Воспользуйтесь лифтом отеля', title=('The Lift and the Liftman', 'Лифт и Лифтёр'))
mob('hotel_liftman', 'A uniform with polished buttons stands to attention, and there is nobody in it.', 'Ливрея с начищенными пуговицами стоит навытяжку, а внутри никого.', scale=30)
tx('''The lift stands in the lobby and on every landing. It goes to the lobby and to every landing you have been to, on this night or any other.

Press the buttons, choose where to, and leave **one tip** for the Liftman: he goes where he is told. **Without a tip** he goes where he likes, to any of the places he may take you to but this one. From whoever wears the cap of the livery he takes nothing ([[hotel_livery]]).

He never harms anybody. He only has preferences of his own.''',
   '''Лифт стоит в холле и на каждой площадке. Он ходит в холл и на любую площадку, где ты уже был, этой ночью или раньше.

Нажми на кнопки, выбери, куда ехать, и оставь Лифтёру **одну монету**: поедет, куда сказано. **Без чаевых** он везёт, куда захочет сам, в любое из этих мест, кроме того, где вы стоите. С того, на ком фуражка ливреи, он ничего не берёт ([[hotel_livery]]).

Он никому не вредит. У него просто есть собственные предпочтения.''')

bch('hotel_cat', 'hotel', 'hotel_cat_spawn_egg', 'Stroke the Cat without a Number', 'Погладьте кота без номера', title=('The Cat without a Number', 'Кот без номера'))
mob('hotel_cat', 'A black cat with a brass tag on the collar. There is nothing on the tag.', 'Чёрный кот с латунной биркой на ошейнике. На бирке ничего нет.', scale=44)
tx('''It is on nobody's staff. You find it asleep on landings and in warm rooms.

**Where it sleeps it is safe.** If it wakes, arches its back and hisses, somebody is on the way, and there is time to look for a place by the wall.

**Stroke it** (use it with an empty hand), and it gets up and sits down by the door that is the true one. It is never mistaken.''',
   '''В штате он не состоит. Спит на площадках и в тёплых номерах.

**Где он спит, там безопасно.** Если проснулся, выгнул спину и шипит, значит, кто-то идёт, и ещё есть время найти место у стены.

**Погладь его** (нажми пустой рукой), и он встанет и сядет у настоящей двери. Он не ошибается.''')

bch('hotel_matron', 'hotel', 'hotel_matron_spawn_egg', 'Meet the Matron', 'Встретьте кастеляншу', title=('The Matron', 'Кастелянша'), items=['hotel_mint'])
mob('hotel_matron', 'Almost three blocks of wet sheets, a pillowcase drawn in where eyes and a mouth would be, and at her belt the keys of the whole house.', 'Почти три блока мокрых простыней, наволочка, запавшая там, где быть глазам и рту, и связка ключей от всего дома.', scale=22)
tx('''**What you hear**: keys. First two rooms ahead, then one, then at the door.

After lights out everybody sleeps. She goes from guest to guest and bends over them to see whether it is so.

**What to do**: lie down in a bed or a bath (use it with an empty hand) and do not stir until she has gone. You may turn your head a little. If it was too much she straightens up and listens: keep still for three seconds, or she knows.

**Whoever sleeps well** finds a mint on the pillow. It steadies the hands, and awake it heals a little.

**Whoever is up** has not quite two seconds to lie down after all. Then she tucks them in so tightly that they wake, and that is the same as being put out ([[hotel_out]]). She looks into wardrobes too.

**In the livery coat** it is enough to stand still ([[hotel_livery]]).

At first she only wags a finger.

## The ward
One room on her floor is a row of beds, as many free as there are guests in your party. The lights go out, and the door on stays locked until she has been round.''',
   '''**Что слышно**: ключи. Сначала за две комнаты, потом за одну, потом у самой двери.

После отбоя все спят. Она обходит постояльцев одного за другим и наклоняется над каждым: проверяет.

**Что делать**: ляг в кровать или в ванну (нажми пустой рукой) и не шевелись, пока она не уйдёт. Чуть повернуть голову можно. Если повернул слишком сильно, она выпрямится и прислушается. Тогда замри на три секунды, и она успокоится; шевельнёшься ещё раз, и она всё поймёт.

**Кто спит хорошо**, находит на подушке конфету. Она унимает дрожь, а наяву немного лечит.

**Кто не спит**, у того есть неполные две секунды, чтобы всё-таки лечь. Потом она подходит, заворачивает в простыню и подтыкает одеяло так туго, что просыпаешься, а это то же самое, что выселение ([[hotel_out]]). Шкаф не поможет: в шкафы она заглядывает.

**В кителе ливреи** можно просто стоять смирно: она примет тебя за своего ([[hotel_livery]]).

В первый раз она только грозит пальцем.

## Палата
На её этаже есть комната с рядом кроватей. Почти во всех кто-то спит, свободных ровно столько, сколько вас пришло. Когда войдёшь, гаснет свет, а дверь дальше заперта, пока она не закончит обход.''')

bch('hotel_oversleeper', 'hotel', 'hotel_oversleeper_spawn_egg', 'Meet an Oversleeper', 'Встретьте заспавшегося', title=('Those Who Have Overslept', 'Заспавшиеся'))
mob('hotel_oversleeper', 'A guest who has slept for so long that he and his armchair have become one.', 'Постоялец, который спит так давно, что сросся со своим креслом.', scale=25)
tx('''**What you hear**: snoring. Where it comes from, there he sits, or hangs in a bed that floats.

He harms nobody as long as he sleeps.

**What to do**: go by crouching or in the slippers of the hotel ([[hotel_robe]]), and with nothing in your hands that shines. Steps, running, a jump, a blow, a desk bell, a lamp lit close to him: he hears and sees it all, from up to twelve blocks away, and the nearer the better. First he mutters and turns over. Stand still then, and he settles down.

**Awake** he gets up, chair and all, and goes to the light: to the one in your hand, or to the nearest lamp. If there is none, he comes to you. Each touch slows you down and closes your eyes for a moment. **The third** puts you to sleep: you come to yourself three numbers back, and the night is a minute shorter.

**He falls asleep again** by a lamp that burns, if nobody makes a noise for three seconds.

**Or fight him.** Nobody else in the hotel can be fought, but he can: he has 36 health and is slow. A few things are left of him, tips among them.''',
   '''**Что слышно**: храп. Откуда он доносится, там кто-то и сидит, или висит в плавающей кровати.

Пока он спит, он никому не вредит.

**Что делать**: проходи крадучись или в тапочках отеля ([[hotel_robe]]), и чтобы в руках ничего не светилось. Шаги, бег, прыжок, удар, звонок, зажжённую рядом лампу он слышит и видит с двенадцати блоков, и чем ближе, тем лучше. Сначала он бормочет и ворочается. Тогда постой, и он успокоится.

**Проснувшись**, он встаёт вместе с креслом и идёт на свет: к тому, что у тебя в руке, или к ближайшей лампе. Если света нет, идёт к тебе. От каждого касания ты идёшь медленнее, а глаза на миг закрываются. **Третье касание** усыпляет: придёшь в себя на три номера раньше, а ночь станет на минуту короче.

**Снова он засыпает** у горящей лампы, если три секунды никто не шумит.

**Или дерись с ним.** Больше в отеле драться не с кем, а с ним можно: у него 36 здоровья, и он медленный. От него кое-что остаётся, в том числе чаевые.''')

bch('hotel_neighbour', 'hotel', 'hotel_wallpaper_stripe_blue', 'Be knocked at by the Neighbour', 'Дождитесь стука соседа', title=('The Neighbour', 'Сосед'))
tx('''Nobody has seen him. He lives behind the wall, whichever wall it is, and likes to be answered.

**What you hear and see**: the wall creaks, the wallpaper swells, and then he knocks, from one to five times.

**What to do**: count, wait until he has finished, and strike the wall as many times. You have eight seconds for the first blow and a second and a half for each one after it.

**If it is right**, he tears a hole in the paper and holds something out to you. Take it out of his hand.

**If it is wrong**, he knocks again, harder, and another number. Wrong once more, and the wall gives way. Whoever stands before it loses three hearts, and an arm feels about in the room for three blocks.

## The room without a second door
On his floor there is a room with one door only. Answer him rightly three times, and he breaks a way out through the wall.''',
   '''Его никто не видел. Он живёт за стеной, за какой именно, неважно, и любит, чтобы ему отвечали.

**Что слышно и видно**: стена скрипит, обои вздуваются, и он стучит, от одного до пяти раз.

**Что делать**: сосчитай, дождись, пока он закончит, и ударь по стене столько же раз. На первый удар есть восемь секунд, на каждый следующий полторы.

**Если верно**, он прорвёт в обоях дыру и что-то протянет. Возьми это у него из руки.

**Если неверно**, он постучит снова, сильнее и другое число раз. Ещё одна ошибка, и стена не выдержит. Кто стоит перед ней, теряет три сердца, а в комнату просунется рука и пошарит в трёх блоках от дыры. Потом он успокоится.

## Комната без второй двери
На его этаже есть комната, где дверь одна, та, через которую ты вошёл. Ответь ему верно три раза, и он проломит выход со своей стороны.''')

late_staff()

# ---------------------------------------------------------------- rooms that cannot be
bch('hotel_room_long', 'hotel', 'hotel_runner_red', 'Reach the end of the long corridor', 'Дойдите до конца длинного коридора', title=('The Long Corridor', 'Длинный коридор'))
tx('''You run, and the door at the end does not come nearer. The lamps go by, the pictures go by, and it is still as far away as it was.

**Walk.** The corridor is as long as you are in a hurry. Whoever goes at a walk is at the door in a moment.''',
   '''Бежишь, а дверь в конце не приближается. Лампы проплывают мимо, картины проплывают, а до неё всё так же далеко.

**Иди шагом.** Коридор настолько длинный, насколько ты спешишь. Кто идёт спокойно, через минуту уже у двери.''')
bch('hotel_room_stairs', 'hotel', 'hotel_banquette', 'Get down the stairs that lead back to the same landing', 'Спуститесь по лестнице, которая ведёт на ту же площадку', title=('Stairs that Lead Back', 'Лестница, которая возвращает'))
tx('''You go down a flight, turn, go down another, and stand on the landing you set out from.

**Go backwards.** While you look up the stairs you have come down, they stay where they are, and the way goes on.''',
   '''Спускаешься на пролёт, поворачиваешь, спускаешься ещё на один и выходишь на ту же площадку.

**Иди спиной вперёд.** Пока смотришь на ступени, по которым спустился, они остаются на месте, и дорога ведёт дальше.''')
bch('hotel_room_two_doors', 'hotel', 'hotel_door_navy', 'Choose the right one of two doors with the same number', 'Выберите верную из двух дверей с одним номером', title=('Two Doors, One Number', 'Две двери, один номер'))
tx('''Two doors, and the right number is on both. One of them lies, and behind it you are three numbers back.

**Look at the floor.** Light falls from under the true door; under the other there is nothing to give light. The cat knows it too ([[hotel_cat]]).

**A lucid moment** ([[waking_lucid]]) takes the number off the door that lies.

Where there are more doors than two, the count helps too.''',
   '''Дверей две, и на обеих нужное число. Одна из них врёт, и за ней ты окажешься на три номера назад.

**Смотри на пол.** Из-под настоящей двери идёт свет; под другой светить нечему. Кот тоже это знает ([[hotel_cat]]).

**Осознанный миг** ([[waking_lucid]]) стирает число с двери, которая врёт.

Там, где дверей больше двух, помогает и счёт: следующая по порядку только одна.''')
bch('hotel_room_behind', 'hotel', 'hotel_mirror', 'Get out of the room that has no doors', 'Выйдите из комнаты без дверей', title=('The Room behind Your Back', 'Комната за спиной'))
tx('''There is no door on any wall. But every time you turn round the furniture stands otherwise.

**The door comes where nobody looks.** Turn your back on a wall and count to three. Then turn to it and do not take your eyes off it until you have your hand on the handle: a door that is not watched goes away again.

With others in the room somebody always sees something. Agree on a wall that nobody is to look at.''',
   '''Двери нет ни на одной стене. Зато каждый раз, как обернёшься, мебель стоит иначе.

**Дверь появляется там, куда никто не смотрит.** Повернись к стене спиной и сосчитай до трёх. Потом повернись к ней и не своди глаз, пока не возьмёшься за ручку: без присмотра дверь опять уйдёт.

Когда вас несколько, кто-нибудь да что-нибудь видит. Договоритесь о стене, на которую не смотрит никто.''')
bch('hotel_room_dollhouse', 'hotel', 'hotel_table', 'Get out of the room with a model of itself on the table', 'Выйдите из комнаты, макет которой стоит на столе', title=('The Doll Room', 'Кукольный номер'))
tx('''The handle of the door is painted on. In the middle of the room a model of this same room stands on a table, and somebody very small walks about in it whenever you do.

**Open the little door**: use the model where its door is, and the great one swings open. Mind your fingers: poke about in the model, and something large pokes about in the room.''',
   '''Ручка на двери нарисована. Посреди комнаты на столе стоит макет этой самой комнаты, и в нём ходит кто-то очень маленький, когда ходишь ты.

**Открой маленькую дверь**: нажми на макет там, где в нём дверь, и распахнётся большая. Осторожнее с пальцами: полезешь в макет, и в комнату полезет что-то огромное.''')
bch('hotel_room_falling', 'hotel', 'hotel_chandelier', 'Get out of the room with a hole in the floor', 'Выйдите из комнаты с дырой в полу', title=('The Room One Falls Through', 'Падающий номер'))
tx('''There is a hole in the floor, and under it the ceiling of this same room. Step in, and you fall through it again and again: past the pictures, past the chandelier, through the floor, past the pictures.

Falling does no harm. But it does not end by itself either.

**Take hold of the chandelier** as you go by: look at it and use it. It swings you over to the door.''',
   '''В полу дыра, а под ней потолок этой же комнаты. Шагнёшь и падаешь сквозь неё снова и снова: мимо картин, мимо люстры, сквозь пол, мимо картин.

Падать не больно. Но само это не кончится.

**Ухватись за люстру**, пролетая мимо: посмотри на неё и нажми. Она качнёт тебя к двери.''')
bch('hotel_room_asleep', 'hotel', 'hotel_bed', 'Take the key from the hand of the sleeper', 'Возьмите ключ из руки спящего', title=('The Sleeper', 'Спящий'))
mob('hotel_sleeper', 'In the bed lies somebody with your face, and a key in the hand.', 'В кровати лежит кто-то с твоим лицом, а в руке у него ключ.', scale=30)
tx('''The door is locked, and the key is in the hand of the one who sleeps.

**Take it without waking yourself.** Crouch on the way: crouching steps are not heard, and neither are steps in the hotel's slippers ([[hotel_robe]]). Walking is heard, running more so, a jump most of all. Stand still for a while if you begin to toss: you settle down again.

If you wake, you stand by the door you came in by once more, with your hands shaking, and the key is back in the hand of the sleeper. The second time it hurts as well.''',
   '''Дверь заперта, а ключ в руке у того, кто спит.

**Возьми его и не разбуди себя.** Подходи крадучись: крадущихся шагов не слышно, как и шагов в тапочках отеля ([[hotel_robe]]). Обычный шаг слышно, бег ещё лучше, а прыжок лучше всего. Если ты во сне заворочался, постой: успокоишься.

Если проснёшься, снова окажешься у двери, в которую вошёл, с дрожащими руками, а ключ вернётся в руку спящего. Во второй раз будет ещё и больно.''')
bch('hotel_room_party', 'hotel', 'hotel_piano', 'Cross the hall of dancing shadows', 'Пройдите через зал с танцующими тенями', title=('The Party', 'Вечеринка'))
mob('hotel_dancer', 'Two shadows, waltzing as one. Below they run out into nothing.', 'Две тени в одном вальсе. Книзу они сходят на нет.', scale=26)
tx('''Shadows dance to a musical box, and the door on is at the other end of the floor.

**Move while the music plays. Stand when it stops.** The box always runs down before it is silent: slower, lower, and only then nothing. You have half a second to put your foot down.

Whoever takes a step in the silence is looked at by everybody, and one of the couples comes and leads them back to where they came in.

By the walls, next to the doors, you may do as you like.''',
   '''Тени танцуют под шкатулку, а дверь дальше в другом конце зала.

**Двигайся, пока играет музыка. Замри, когда она смолкла.** Перед тишиной завод всегда кончается на слух: медленнее, ниже, и только потом ничего. У тебя полсекунды, чтобы поставить ногу.

На того, кто шагнул в тишине, оборачиваются все, и одна из пар отводит его туда, где он вошёл.

У стен, возле дверей, можно вести себя как угодно.''')
bch('hotel_room_wrong_lift', 'hotel', 'hotel_radiator', 'Get out of the lift that has no right button', 'Выйдите из лифта, в котором нет нужной кнопки', title=('The Wrong Lift', 'Лифт не туда'))
tx('''Thirteen buttons, and the number you need is not on any of them. Whatever you press, the doors open on the same corridor, though something in it is not as it was.

**Press between the twelfth and the fourteenth.** There is no button there. There is room for one.''',
   '''Кнопок много, а нужной среди них нет. Что ни нажми, двери откроются в тот же коридор, только что-то в нём не так, как было.

**Нажми между двенадцатой и четырнадцатой.** Кнопки там нет. Место для неё есть.''')
bch('hotel_room_void', 'hotel', 'hotel_plate', 'Cross the corridor that has no walls and no floor', 'Пройдите коридор без стен и пола', title=('The Corridor over Nothing', 'Коридор над пустотой'))
tx('''Doors hang among stars, without walls and without a floor.

**There is a floor under whoever does not check.** Look straight ahead or up, at the next door, and walk: it is there with every step. Look down, and a moment later it is not.

Whoever falls comes back to the door they came in by, with their hands shaking.''',
   '''Двери висят среди звёзд, без стен и без пола.

**Пол есть под тем, кто его не проверяет.** Смотри прямо или вверх, на следующую дверь, и иди: он будет под каждым шагом. Посмотришь вниз, и через мгновение его нет.

Кто упал, возвращается к двери, в которую вошёл, с дрожащими руками.''')
bch('hotel_room_thirteen', 'hotel', 'hotel_clock', 'Find room 13', 'Найдите номер 13', title=('The Room that Is Not There', 'Номер, которого нет'))
tx('''After No. 12 comes No. 14, and the whole staff knows that there is no thirteenth room.

But if you stand in the corridor after No. 12 and do not stir, not a step, for **thirteen seconds**, a clock begins to tick in the wall, the lamps go down, and a door comes through the wallpaper.

Inside three things lie on three tables, left behind by three guests ([[hotel_curios]]). You may take one. Look again, and the others are gone; the room will be there on other nights.''',
   '''После номера 12 идёт номер 14, и весь персонал знает, что тринадцатого в отеле нет.

Но если в коридоре после двенадцатого простоять, не сделав ни шагу, **тринадцать секунд**, в стене начнут тикать часы, лампы притухнут, и сквозь обои проступит дверь.

Внутри на трёх столиках лежат три вещи, забытые тремя гостями ([[hotel_curios]]). Взять можно одну. Остальных уже нет, когда посмотришь снова, но в другие ночи номер будет на месте.''')

bch('hotel_room_breathing', 'hotel', 'hotel_wallpaper_fan_red', 'Cross the room whose walls breathe', 'Пройдите комнату, стены которой дышат', title=('The Breathing Room', 'Дышащая комната'))
tx('''The walls are not quite still. The room breathes in, and they come together until nothing is left between them. It breathes out, and they stand where they stood.

**Go while it is quiet, wait in a niche while it breathes.** You hear the breath before the walls move. Between two breaths there are two and a half seconds.

Whoever is caught between the walls is breathed out at the door they came in by, two hearts poorer.''',
   '''Стены здесь не совсем неподвижны. Комната вдыхает, и они сходятся, пока между ними не останется места. Выдыхает, и они снова там, где были.

**Иди, пока тихо, а вдох пережидай в нише.** Вдох слышно раньше, чем сдвинутся стены. От конца одного до начала другого есть две с половиной секунды.

Кого зажало, того комната выдыхает к двери, в которую он вошёл, без двух сердец.''')
bch('hotel_room_mirror', 'hotel', 'hotel_mirror', 'Get the key that only your reflection can reach', 'Получите ключ, до которого достаёт только ваше отражение', title=('The Mirror Room', 'Зеркальный номер'))
tx('''Behind the glass is the same room the other way round, somebody with your face, and your key.

**While you look at them they do as you do**, left for right. Lead them to their table without taking your eyes off them; some of the furniture stands on one side only. They take the key and hand it to you through the glass.

**Look away** for over a second, and they go back to their affairs.

**Keep them from their own door**, or they leave by it.''',
   '''За стеклом та же комната наоборот, а в ней кто-то с твоим лицом. Твой ключ лежит у него на столе.

**Пока ты на него смотришь, оно повторяет за тобой**, только наоборот. Подведи его к столу, не отводя глаз. Кое-что из мебели стоит только с одной стороны. Ключ оно возьмёт само и отдаст через стекло.

**Отвернёшься дольше секунды**, и оно вернётся к своим делам.

**К его двери не подводи**: уйдёт.''')
bch('hotel_room_downpour', 'hotel', 'hotel_clock', 'Cross the yard over raindrops that hang still', 'Перейдите двор по застывшим каплям', title=('The Rain that Has Stopped', 'Застывший ливень'))
tx('''It was raining in the yard when the clock stopped, and the rain stopped with it. Every drop hangs where it was.

**The large drops bear your weight.** Step from one to another. Below is water: falling into it does no harm, and a ladder leads back up.

**The drops lead to the clock, and there they end.** Wind it with your hand. For five seconds it rains in earnest, and then the drops hang otherwise, and lead to the door.''',
   '''Во дворе шёл дождь, когда остановились часы, и дождь остановился вместе с ними. Каждая капля висит там, где была.

**Крупные капли держат.** Переступай с одной на другую. Внизу вода: падать в неё не больно, а у двери, в которую ты вошёл, есть лестница.

**Капли ведут к часам, и там кончаются.** Заведи часы: нажми на них. Пять секунд дождь будет идти по-настоящему, а потом капли повиснут иначе и приведут к двери.''')
bch('hotel_room_flip', 'hotel', 'hotel_runner_blue', 'Leave the room by its ceiling', 'Выйдите из комнаты по потолку', title=('Where the Carpet Goes', 'Куда ведёт ковёр'))
tx('''The door on is in the ceiling, and it stands the right way up, for the ceiling.

**Follow the carpet.** It does not end at the wall but goes up it. Walk on where it does, straight into the wall: the room turns over, and what was the ceiling is the floor under your feet.

The way back is the same.''',
   '''Дверь дальше на потолке, и для потолка она висит правильно.

**Иди по ковру.** У стены он не кончается, а поднимается по ней. Иди дальше, прямо в стену, в том же месте: комната перевернётся, и бывший потолок окажется полом у тебя под ногами.

Обратно так же.''')
bch('hotel_room_painting', 'hotel', 'hotel_picture', 'Walk into a picture and out of it again', 'Войдите в картину и выйдите из неё', title=('Oil on Canvas', 'Холст, масло'))
tx('''The corridor ends in a picture as large as the wall, and in the picture there is a corridor.

**Walk into it.** Inside everything is flat, and the paint has not dried: whoever stands still for three seconds sticks fast for a while. Keep moving. The painted corridor leads to the door on.

The gentlemen without faces were painted too. When nobody looks, they are a little nearer. They do nothing else.''',
   '''Коридор кончается картиной во всю стену, а на картине коридор.

**Иди в неё.** Внутри всё плоское, и краска не высохла: кто простоит три секунды, на время прилипнет. Не останавливайся. Нарисованный коридор ведёт к двери дальше.

Господа без лиц тоже нарисованы. Когда на них не смотрят, они оказываются чуть ближе. Больше они ничего не делают.''')
bch('hotel_room_door_tree', 'hotel', 'hotel_watering_can', 'Grow a door and hang it in the doorway', 'Вырастите дверь и повесьте её в проём', title=('A Door of One\'s Own Growing', 'Дверь с дерева'))
tx('''The doorway has a number and no door. Doors grow on the tree, their numbers still too low.

**Water them.** The can lies by the water. With every watering the number grows, on each door by a step of its own, from one to four.

**You need the one that comes out at that very number.** It falls down ripe: use it on the doorway. One that goes past it bursts and starts anew.

Water each of them once, and count.''',
   '''Проём есть, номер над ним есть, а двери нет. Двери растут на дереве, и числа на них пока слишком маленькие.

**Поливай их.** Лейка лежит у воды. От каждого полива число растёт, у каждой двери на своё: от одного до четырёх.

**Нужна та, что придёт ровно к номеру над проёмом.** Созрев, она упадёт. Подними её и нажми ею на проём. Проскочившая номер рассыплется и вырастет заново.

Полей каждую по разу и сосчитай.''')
bch('hotel_room_giant', 'hotel', 'hotel_slippers', 'Cross the room of the sleeping giant', 'Пройдите через комнату спящего великана', title=('The Giant\'s Room', 'Номер великана'))
tx('''The bed is as high as a house, somebody sleeps in it, and the door on is behind it.

**Go under the bed, crouching** or in the slippers of the hotel ([[hotel_robe]]). Steps are heard a little, running far more, a jump most of all.

**Go round the light boards**: they creak under anybody.

If he turns over and dust falls, stand still. If he wakes, a hand as large as a cupboard puts you back, three hearts poorer.''',
   '''Кровать высотой с дом, в ней кто-то спит, а дверь дальше за ней.

**Иди под кроватью, крадучись** или в тапочках отеля ([[hotel_robe]]). Шаги слышно немного, бег куда сильнее, прыжок сильнее всего.

**Обходи светлые доски**: они скрипят под кем угодно.

Если он повернулся и посыпалась пыль, замри. Если проснулся, рука размером со шкаф вернёт тебя ко входу, и это минус три сердца.''')
bch('hotel_room_own', 'hotel', 'minecraft:red_bed', 'Find what is wrong in your own bedroom', 'Найдите, что не так в вашей спальне', title=('Just Like Home', 'Совсем как дома'))
tx('''Behind the curtain is your own bedroom as it is tonight, and you are asleep in it. The house has copied it for nine blocks around, but for the door, and one thing is wrong: it is of another colour or wood, another thing altogether, or looks the other way.

**Find it and lay a hand on it**, and there is a door.

After four wrong guesses it begins to creak.

Nobody looks into your chests, and nothing changes at home.''',
   '''За занавесом твоя собственная спальня, какая она сегодня, и в кровати спишь ты. Дом скопировал её на девять блоков вокруг. Двери он не сделал, и одна вещь здесь не такая, как дома: другого цвета или дерева, стоит вместо чего-то или повёрнута не туда.

**Найди её и дотронься**, и появится дверь.

После четырёх ошибок она начнёт поскрипывать.

В сундуки отель не заглядывает, и дома ничего не меняется.''')

late_rooms()

# ---------------------------------------------------------------- what comes home
bch('hotel_curios', 'hotel', 'hotel_umbrella', 'Take an item from room 13', 'Возьмите предмет из номера 13', title=('Three Forgotten Things', 'Три забытые вещи'),
    items=['hotel_umbrella', 'hotel_lighter', 'hotel_hairpin'])
spot(['hotel_umbrella'], '''**A forgotten umbrella.** Held in either hand, it lets you down gently from any height; crouch to fall as usual. It works awake too.

**What is wrong with it**: nobody runs with an open umbrella.''', '''**Забытый зонт.** Пока он в любой руке, с любой высоты опускаешься плавно; присядь, чтобы падать как обычно. Наяву работает тоже.

**Изъян**: с раскрытым зонтом не бегают.''')
spot(['hotel_lighter'], '''**Some guest's lighter.** It lights fires, candles, campfires and TNT and never runs dry.

**What is wrong with it**: whoever carries it, even at the bottom of a pocket, is noticed by creatures from twice as far.''', '''**Чья-то зажигалка.** Зажигает огонь, свечи, костры и динамит и никогда не кончается.

**Изъян**: того, кто её носит, хотя бы и на дне кармана, мобы замечают с вдвое большего расстояния.''')
spot(['hotel_hairpin'], '''**A hairpin.** It opens iron doors and trapdoors without redstone and takes the lock off a chest that somebody has locked. It is not used up.

**What is wrong with it**: the lock gives way with a crack. Everybody asleep within sixteen blocks wakes, and whatever listens has heard it.''', '''**Шпилька.** Открывает железные двери и люки без редстоуна и снимает замок с запертого кем-то сундука. Не расходуется.

**Изъян**: замок поддаётся с треском. Все, кто спит в шестнадцати блоках, просыпаются, а кто умеет слушать, услышит.''')

bch('hotel_bell', 'hotel', 'hotel_bell', 'Obtain a desk bell', 'Получите звонок со стойки', title=('The Desk Bell', 'Звонок со стойки'), items=['hotel_bell'])
tx('''Set it down and ring it, or let redstone ring it. For four seconds every creature within eight blocks forgets whom it was after and turns to the sound. Those with more than 150 health do not listen.

It also wakes everybody asleep within eight blocks: villagers, animals, players.

The Porter sells it for 8 tips; with the drawing "Reception" it can be made ([[hotel_plan_service]]).''',
   '''Поставь его и позвони или дай позвонить редстоуну. На четыре секунды все мобы в восьми блоках забывают, за кем шли, и поворачиваются на звук. Те, у кого больше 150 здоровья, не слушают.

Ещё он будит всех, кто спит в восьми блоках: крестьян, животных, игроков.

Портье продаёт его за 8 чаевых; по чертежу «стойка и служба» его можно сделать самому ([[hotel_plan_service]]).''')

bch('hotel_sign', 'hotel', 'hotel_sign', 'Obtain a door sign', 'Получите табличку на дверь', title=('A Sign for the Door', 'Табличка на дверь'), items=['hotel_sign'])
tx('''Hang it on any door, awake or in the hotel. Use it in the air to turn it over; use a hanging one to take it off.

**"Do not disturb"**, the red side. No hostile creature breaks this door down, and none outside looks for whoever is in the room behind it, even if it was already after them.

**"Please make up the room"**, the green side. What lies on the floor of the room behind the door for two seconds puts itself away into the nearest chest that has a place for it.

**A room** is whatever is shut off behind the door on the side away from the sign: walls, panes, fences of stone, other doors, open or shut. It can hold up to 900 blocks of air. If it has a hole to the outside it is no room, and the sign does nothing.

In the hotel itself the red side turns the Luggage Cart back ([[hotel_cart]]).''',
   '''Повесь её на любую дверь, наяву или в отеле. Используй в воздухе, чтобы перевернуть; нажми на висящую, чтобы снять.

**«Не беспокоить»**, красная сторона. Враждебные мобы не ломают такую дверь, и снаружи никто не ищет тех, кто в комнате за ней, даже если уже гнался.

**«Уберите номер»**, зелёная сторона. Что пролежало на полу комнаты за дверью две секунды, само ложится в ближайший сундук, где для этого есть место.

**Комната** это всё, что отгорожено за дверью с той стороны, где таблички нет: стены, стёкла, каменные ограды, другие двери, открытые или закрытые. В ней может быть до 900 блоков воздуха. Если есть дыра наружу, это не комната, и табличка не действует.

В самом отеле красная сторона разворачивает Багажную тележку ([[hotel_cart]]).''')

bch('hotel_robe', 'hotel', 'hotel_robe', 'Obtain a hotel robe or hotel slippers', 'Получите халат или тапочки', title=('The Robe and Slippers', 'Халат и тапочки'), items=['hotel_robe', 'hotel_slippers'])
tx('''They lie in wardrobes and suitcases and protect from nothing.

**The robe** is worn on the chest. In it you do not grow hungry in any dream and are a quarter braver in the hotel ([[hotel_tremble]]).

**The slippers** are worn on the feet. Your steps are not heard: they give off no vibrations, do not wake sleepers, and creatures notice you from a fifth less far.

Both can be enchanted, and wool mends them.''',
   '''Лежат в шкафах и чемоданах. Ни от чего не защищают.

**Халат** надевают на грудь. В нём не хочется есть во сне, в любом сне, и ты на четверть храбрее в отеле ([[hotel_tremble]]).

**Тапочки** надевают на ноги. Твоих шагов не слышно: они не дают вибраций, не будят спящих, и мобы замечают тебя с расстояния на пятую часть меньше.

И то и другое можно зачаровать, а чинят их шерстью.''')

bch('hotel_livery', 'hotel', 'hotel_livery_cap', 'Obtain a piece of the livery', 'Получите любую часть ливреи', title=('The Livery', 'Ливрея'), items=['hotel_livery_cap', 'hotel_livery_coat', 'hotel_livery_trousers', 'hotel_livery_shoes'])
tx('''What the staff wears. Its four pieces are forgotten in wardrobes, each on a floor of its own: the cap from No. 21, the coat from No. 41, the trousers from No. 61, the shoes from No. 81.

**The cap.** The Liftman takes no tips from his own people: he goes where he is told for nothing ([[hotel_liftman]]).

**The coat.** The Matron does not mind whoever stands still in it ([[hotel_matron]]).

**All four together**, and you are one of them. The Matron walks past you even when you walk. The Bellhop asks for nothing and carries your things as he would after a tip ([[hotel_bellhop]]). Doors open before you without a sound, at home too: nobody hears whether you come or go.

It protects from nothing. It can be enchanted.''',
   '''То, что носит персонал. Четыре её части забывают в шкафах, каждую на своём этаже: фуражку с номера 21, китель с номера 41, брюки с номера 61, ботинки с номера 81.

**Фуражка.** Со своих Лифтёр чаевых не берёт: везёт, куда сказано, даром ([[hotel_liftman]]).

**Китель.** Кастелянша не обращает внимания на того, кто стоит в нём смирно ([[hotel_matron]]).

**Все четыре сразу**, и ты свой. Кастелянша проходит мимо, даже если ты идёшь. Коридорный ничего не просит и носит твои вещи, как после чаевых ([[hotel_bellhop]]). Двери открываются перед тобой беззвучно, и дома тоже: никто не услышит, как ты входишь и выходишь.

Ни от чего не защищает, но зачаровать её можно.''')

bch('hotel_through_door', 'hotel', 'hotel_through_door', 'Obtain a linked door', 'Получите сквозную дверь', title=('Linked Doors', 'Сквозные двери'), items=['hotel_through_door'])
tx('''Two doors that are one. They come in pairs, and the two know each other.

**Hang both**, no more than 128 blocks apart in the same world. When you open the one, the other opens too, and whoever goes in here comes out there. So do animals, monsters and things that are thrown.

Through the open door you see doors behind doors; where it leads you see when you are there.

A door whose other half is not hung, or hangs too far off, is only a door.''',
   '''Две двери, которые на самом деле одна. Они идут парой и знают друг друга.

**Повесь обе**, не дальше 128 блоков одну от другой, в одном мире. Откроешь одну, откроется и другая, и кто вошёл здесь, выйдет там. Животные, монстры и брошенные вещи тоже.

В открытом проёме видны двери за дверями; куда он ведёт, увидишь, когда войдёшь.

Дверь, пара которой не висит или висит слишком далеко, это просто дверь.''')
craft('hotel_through_door', 'The drawing "Doors and Numbers" ([[hotel_plan_doors]]). They are found in suitcases, too.', 'Чертёж «двери и номера» ([[hotel_plan_doors]]). Ещё их находят в чемоданах.')

bch('hotel_watering_can', 'hotel', 'hotel_watering_can', 'Obtain a watering can', 'Получите лейку', title=('The Watering Can', 'Лейка'), items=['hotel_watering_can'])
tx('''Fill it at any water: it holds enough for three times. The blue bar shows how much is left.

**Water a bed**: farmland three by three blocks grows wet, and what stands on it, crops, saplings, bushes, gets on a little.

In the winter garden of the hotel doors are watered with it ([[hotel_room_door_tree]]).''',
   '''Набери воды из любого источника: её хватает на три раза. Сколько осталось, показывает синяя полоска.

**Полей грядку**: земля три на три блока станет влажной, а то, что на ней растёт, посевы, саженцы, кусты, немного подрастёт.

В зимнем саду отеля из неё поливают двери ([[hotel_room_door_tree]]).''')
craft('hotel_watering_can')

bch('hotel_phone', 'hotel', 'hotel_phone', 'Obtain a telephone', 'Получите телефон', title=('The Telephone', 'Телефон'), items=['hotel_phone'])
tx('''**Give each set a number**: use brass digits on it ([[hotel_plan_doors]]). No two sets have the same.

**To call**, use the set and dial the number of another. It rings for twenty seconds, wherever it stands, in any world.

**To answer**, use the set that rings. From then on what the two of you write in the chat goes down the line, and nobody else hears it. Stay within five blocks of the set. Use it once more to hang up.

**Long tones** mean that it rings at the other end, **short tones** that the number is engaged or nobody has answered. If the tone dies away there is no such number.

While a set rings it gives a redstone signal.''',
   '''**Дай каждому аппарату номер**: нажми на него латунными цифрами ([[hotel_plan_doors]]). Одинаковых номеров не бывает.

**Чтобы позвонить**, нажми на аппарат и набери номер другого. Он звонит двадцать секунд, где бы ни стоял, в любом мире.

**Чтобы ответить**, нажми на аппарат, который звонит. С этой минуты всё, что вы двое пишете в чат, уходит в трубку, и больше никто этого не слышит. Не отходи от аппарата дальше пяти блоков. Нажми ещё раз, чтобы повесить трубку.

**Долгие гудки**: там звонит. **Короткие**: занято или никто не ответил. Если гудок затухает, такого номера нет.

Пока аппарат звонит, он даёт сигнал редстоуна.''')
craft('hotel_phone')

late_things()

# ---------------------------------------------------------------- the six drawings: how the hotel is built at home
_PL = ('A drawing lies in the grid of the workbench in the place shown and is not used up. It is found in suitcases, wardrobes and drawers, or bought from the Porter for 10 tips.',
       'Чертёж кладут в сетку верстака на показанное место, и он не расходуется. Чертежи находят в чемоданах, шкафах и ящиках или покупают у Портье за 10 чаевых.')
def _family(names, *shown):
    """All of these belong to the chapter; of their recipes only some are drawn, the others go the same way."""
    c = BOOK_CH[-1]
    for n in names:
        i = f'{M}:{n}'
        if i not in c['items']:
            c['items'].append(i)
    c.setdefault('_shown', set()).update(n for n in names if n not in shown)
_DY = ('white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black')
_WD = ('mahogany', 'walnut', 'cream', 'navy')

bch('hotel_plan_doors', 'hotel', 'hotel_plan_doors', 'Obtain the drawing "Doors and Numbers"', 'Получите чертёж «двери и номера»', title=('Drawing: Doors and Numbers', 'Чертёж: двери и номера'), items=['hotel_plan_doors', 'hotel_plate', 'hotel_digit'])
tx(_PL[0] + '''

**Numbered doors** come in four woods. Use brass digits on a door or on a plate and write a number of up to four digits: each digit takes one. The door keeps its number when it is broken and set down again.

**A number plate** does the same for a wall.''', _PL[1] + '''

**Двери с номером** бывают четырёх пород. Нажми латунными цифрами на дверь или на табличку и напиши число до четырёх знаков: на каждый знак уходит одна цифра. Дверь хранит номер, если её сломать и поставить снова.

**Табличка с номером** делает то же самое на стене.''')
craft('hotel_door_mahogany', 'Mangrove planks give mahogany, spruce walnut, birch cream, warped planks midnight blue.', 'Мангровые доски дают красное дерево, еловые орех, берёзовые кремовый цвет, искажённые цвет полуночи.')
_family([f'hotel_door_{x}' for x in _WD], 'hotel_door_mahogany')

bch('hotel_plan_walls', 'hotel', 'hotel_plan_walls', 'Obtain the drawing "Walls and Floors"', 'Получите чертёж «стены и полы»', title=('Drawing: Walls and Floors', 'Чертёж: стены и полы'),
    items=['hotel_plan_walls', 'hotel_parquet_light', 'hotel_parquet_dark', 'hotel_parquet_star', 'hotel_tiles', 'hotel_tiles_green', 'hotel_plaster', 'hotel_ceiling', 'hotel_column', 'hotel_velvet', 'hotel_rain_pane', 'hotel_mantel',
           'hotel_lining', 'hotel_boards', 'hotel_rubble', 'hotel_marble', 'hotel_marble_dark', 'hotel_marble_column', 'hotel_balustrade', 'hotel_brass'])
tx(_PL[0] + '''

**Wallpaper** comes in six patterns and sixteen colours. The dye gives the colour, the thing in the lowest row the pattern: a gold nugget damask, string stripes, a small flower sprigs, flint diamonds, a feather fans, dream pollen moths. Shears tear it, and a sheet of paper mends it.

**A carpet runner** joins the next one by itself, at corners and crossings too, and steps on it are not heard.

**A rainy pane** always has rain running down its other side.''', _PL[1] + '''

**Обои** бывают шести рисунков и шестнадцати цветов. Цвет даёт краситель, рисунок предмет в нижнем ряду: кусочек золота дамасский узор, нить полоску, мелкий цветок веточки, кремень ромбы, перо веера, сонная пыльца мотыльков. Ножницы их рвут, лист бумаги чинит.

**Ковровая дорожка** сама соединяется с соседней, на поворотах и перекрёстках тоже, и шаги по ней не слышны.

**За дождливым стеклом** всегда идёт дождь.''')
craft('hotel_wallpaper_damask_red')
craft('hotel_runner_red')
craft('hotel_panel_mahogany', 'The same four woods as for the doors ([[hotel_plan_doors]]).', 'Те же четыре породы, что у дверей ([[hotel_plan_doors]]).')
craft('hotel_skirting_mahogany')
craft('hotel_cornice_mahogany')
_family([f'hotel_wallpaper_{p}_{c}' for p in ('damask', 'stripe', 'sprig', 'lozenge', 'fan', 'moth') for c in _DY], 'hotel_wallpaper_damask_red')
_family([f'hotel_runner_{c}' for c in _DY], 'hotel_runner_red')
for _k in ('panel', 'skirting', 'cornice'):
    _family([f'hotel_{_k}_{x}' for x in _WD], f'hotel_{_k}_mahogany')
craft('hotel_leather_tan', 'Straps and brass corners come by themselves wherever the leather has an edge. Brown, red, green, blue and black dye.', 'Ремни и латунные уголки появляются сами там, где у кожи край. Красители: коричневый, красный, зелёный, синий и чёрный.')
_family([f'hotel_leather_{x}' for x in ('tan', 'oxblood', 'green', 'navy', 'black')], 'hotel_leather_tan')

bch('hotel_plan_lights', 'hotel', 'hotel_plan_lights', 'Obtain the drawing "Light"', 'Получите чертёж «свет»', title=('Drawing: Light', 'Чертёж: свет'),
    items=['hotel_plan_lights', 'hotel_door_lamp', 'hotel_sconce', 'hotel_table_lamp', 'hotel_chandelier', 'hotel_hearth', 'hotel_crystal'])
tx(_PL[0] + '''

**Sconces and table lamps** are turned on and off by hand, and the shade of a table lamp takes any dye.

**The lamp over the door** lights by itself while there is anybody behind the door, up to five blocks deep, and gives a full redstone signal as long as it burns.

**The fire grate** burns without going out and hurts nobody.''', _PL[1] + '''

**Бра и настольные лампы** включают и выключают рукой, а абажур настольной лампы берёт любой краситель.

**Лампа над дверью** загорается сама, пока за дверью кто-то есть, до пяти блоков вглубь, и, пока горит, даёт полный сигнал редстоуна.

**Каминная решётка** горит не угасая и никого не обжигает.''')

bch('hotel_plan_furniture', 'hotel', 'hotel_plan_furniture', 'Obtain the drawing "Furniture"', 'Получите чертёж «мебель»', title=('Drawing: Furniture', 'Чертёж: мебель'),
    items=['hotel_plan_furniture', 'hotel_armchair', 'hotel_banquette', 'hotel_bed', 'hotel_nightstand', 'hotel_dresser', 'hotel_wardrobe', 'hotel_table', 'hotel_tea_set', 'hotel_suitcase_small', 'hotel_suitcase_medium', 'hotel_suitcase_large',
           'hotel_curtain', 'hotel_portiere', 'hotel_radiator', 'hotel_mirror', 'hotel_picture', 'hotel_plant', 'hotel_coat_rack', 'hotel_umbrella_stand', 'hotel_bath', 'hotel_basin', 'hotel_piano',
           'hotel_luggage', 'hotel_coats', 'hotel_latch', 'hotel_shelf', 'hotel_quilted'])
tx(_PL[0] + '''

**To sit**: armchairs and banquettes. A red carpet laid over an armchair is a blanket; shears take it off again.
**To keep things**: a nightstand and a small suitcase hold 9 stacks, a chest of drawers and a suitcase 18, a wardrobe, a large suitcase and a stack of suitcases 27. Hoppers find their way into all of them.
**To hide**: crouch and use a wardrobe with an empty hand. From inside you see through the slit, and nothing sees you. Through hanging coats one simply walks.
**To play**: the piano has twenty-four keys; it matters where you touch it.
**To drink**: the tea service fills itself again after a while.

The bed, the armchair, the banquette, curtains, the portière and quilted cloth take any dye. Curtains are drawn by hand, and all of a window at once.''', _PL[1] + '''

**Сидеть**: кресла и банкетки. Красный ковёр на кресле становится пледом, ножницы снимают его обратно.
**Хранить**: в тумбе и маленьком чемодане 9 мест, в комоде и чемодане 18, в шкафу, большом чемодане и стопке чемоданов 27. Воронки работают со всеми.
**Прятаться**: присядь и нажми на шкаф пустой рукой. Изнутри видно в щель, а тебя не видит никто. Сквозь пальто на вешалках можно просто пройти.
**Играть**: у пианино двадцать четыре клавиши, и важно, куда нажимаешь.
**Пить**: чайный сервиз со временем наполняется снова.

Кровать, кресло, банкетка, шторы, портьера и стёганая ткань берут любой краситель. Шторы задёргивают рукой, сразу всё окно.''')

bch('hotel_plan_service', 'hotel', 'hotel_plan_service', 'Obtain the drawing "Reception"', 'Получите чертёж «стойка и служба»', title=('Drawing: Reception', 'Чертёж: стойка и служба'),
    items=['hotel_plan_service', 'hotel_key_rack', 'hotel_vending', 'hotel_radio', 'hotel_clock', 'hotel_grand_clock', 'hotel_cord', 'hotel_wire'])
tx(_PL[0] + '''

**The key rack** has nine hooks for keys and other small things, one on each; all of it is there to be seen.
**The drinks machine** pours a cup for a gold nugget: tea or cocoa, whichever it likes.
**The wireless** tells how many minutes of clear sky, rain or storm are left.
**The clock** has thirteen hours on it and shows the true time all the same.
**The guest book** and **the house rules** can be read at home too.
**The grandfather clock** goes right as well, and strikes when it is touched.
**The bell cord** is a button: when pulled it gives a redstone signal and rings the desk bells within sixteen blocks.
**Bell wire** goes from the cord up the wall and round the corners. However long it is, a desk bell beside it rings, and a door lamp under its end lights for three seconds.''', _PL[1] + '''

**На ключнице** девять крючков для ключей и мелких вещей, по одной на крючок; всё висит на виду.
**Автомат с напитками** наливает чашку за кусочек золота: чай или какао, как ему вздумается.
**Радио** говорит, сколько минут ещё будет ясно, дождь или гроза.
**На часах** тринадцать делений, но время они показывают верно.
**Гостевую книгу** и **правила проживания** можно читать и дома.
**Напольные часы** тоже идут верно и бьют, если до них дотронуться.
**Шнур звонка** это кнопка: дёрни, и он даст сигнал редстоуна, а звонки на стойках в шестнадцати блоках прозвенят.
**Проволока звонка** тянется от шнура вверх по стене и заходит за углы. Какой бы длинной она ни была, звонок рядом с ней прозвенит, а лампа над дверью под её концом загорится на три секунды.''')
craft('hotel_counter_mahogany', 'A desk in one of four woods; it turns corners.', 'Стойка одной из четырёх пород; умеет поворачивать за угол.')
_family([f'hotel_counter_{x}' for x in _WD], 'hotel_counter_mahogany')

bch('hotel_plan_lift', 'hotel', 'hotel_plan_lift', 'Obtain the drawing "Lift"', 'Получите чертёж «лифт»', title=('Drawing: Lift', 'Чертёж: лифт'), items=['hotel_plan_lift', 'hotel_lift_panel', 'hotel_lift_door', 'hotel_lift_dial'])
tx(_PL[0] + '''

**A cabin** is any small room, up to 25 blocks of floor, with a lift panel on its wall and lift doors in it. Build another one straight above or below it, with the panel over the panel, facing the same way, and you have a lift. There can be any number of floors.

**To ride** use the panel and press a button, or the digit on your keyboard. Whoever and whatever is in the cabin goes along.

**To call it** use the shut doors from outside.

**A number plate** in the cabin or beside its doors gives the floor its name ([[hotel_plan_doors]]).

**The dial** over the doors shows where the lift is.

This drawing lies in hiding places from No. 21 on, and the Porter sells it from the landing after No. 30 on.''', _PL[1] + '''

**Кабина** это любая маленькая комната, до 25 блоков пола, с панелью лифта на стене и дверями лифта. Построй точно над ней или под ней ещё одну, чтобы панель была над панелью и смотрела туда же, и получится лифт. Этажей может быть сколько угодно.

**Чтобы поехать**, нажми на панель и выбери кнопку или нажми цифру на клавиатуре. Едут все и всё, что есть в кабине.

**Чтобы вызвать**, нажми снаружи на закрытые двери.

**Табличка с номером** в кабине или у дверей даёт этажу название ([[hotel_plan_doors]]).

**Указатель** над дверями показывает, где лифт.

Этот чертёж попадается в тайниках с номера 21, а Портье продаёт его с площадки после номера 30.''')
craft('hotel_lift_panel')
craft('hotel_lift_door')
craft('hotel_lift_dial')
