# The chapters about the floors 61 to 100. hotel_book.py asks for them where they belong, a part at a time.
def late_floors():
    bch('hotel_night', 'hotel', 'hotel_sconce', 'Enter room 61 of the hotel', 'Войдите в номер 61', title=('After Lights Out', 'Отбой'))
    tx('''Numbers 61 to 70. The lamps are out. A lamp comes on when somebody walks by it, and burns on behind you; what lies ahead is dark.

**A trail of light shows where you have been.** Not only to you: the luggage cart puts out every lamp it passes ([[hotel_cart]]).

The chairs stand on the tables and the curtains are drawn, but the staff is not asleep. Up here **two of them may come at once.** If the wall knocks while the Matron makes her round, answer it from the bed: you may strike, but not get up ([[hotel_matron]], [[hotel_neighbour]]).

From this floor on a plate with a sign may hang on the handle of a door ([[hotel_fears]]).''',
       '''Номера с 61 по 70. Свет погашен. Лампа загорается, когда мимо неё проходят, и горит у тебя за спиной дальше. Впереди темно.

**По огням видно, где ты был.** И видно не только тебе: багажная тележка гасит каждую лампу, мимо которой едет ([[hotel_cart]]).

Стулья стоят на столах, шторы задёрнуты, но персонал не спит. На этих этажах **могут прийти двое сразу.** Если стена застучала во время обхода Кастелянши, отвечай прямо из кровати: стучать можно, вставать нельзя ([[hotel_matron]], [[hotel_neighbour]]).

Начиная с этого этажа на ручке двери может висеть табличка с рисунком ([[hotel_fears]]).''')

    bch('hotel_fears', 'hotel', 'minecraft:writable_book', 'Enter a room of the hotel that has a sign of fear on its door', 'Войдите в номер, на двери которого висит знак страха', title=('Signs of Fear', 'Знаки страха'))
    tx('''The house has read your Book of fears ([[fears]]). Above No. 60 a small plate may hang on the handle of a door. Behind that door the rule of a nightmare holds, but only of one that everybody in your party has already worked out.

What helped then helps now.''',
       '''Отель прочёл твою Книгу страхов ([[fears]]). Выше номера 60 на ручке двери может висеть табличка с рисунком. За такой дверью действует правило кошмара, но только того, который уже разгадал каждый из вас.

Что помогло тогда, поможет и здесь.''')
    tx('''**A running man**, the Chase. It comes after you, and faster if you run. Look at it until it is gone.
**Two eyes**, the Dark. Every lamp you do not look at goes out. Reach the door while one still burns.
**A door ajar**, the Doors. The door on leads back into the room. Leave by the one you came in by.
**A falling man**, the Fall. The floor gives way behind you and the door stays shut. Let yourself drop.
**A bell crossed out**, the Silence. Go quietly to the door; the bell that stands there drives it away.
**A clock**, Being Late. Do not stir for nine strokes, and the door opens.
**Two men**, the Double. He has in his hand what you have in yours. Put your weapon away and wait.
**A boot in waves**, the Mire. The carpet holds you. Stand still till it lets go, then walk a stretch.
**A house**, a Familiar Face. Three Porters. Touch the one who has no shadow.''',
       '''**Бегущий человек**, Погоня. За тобой идут, а если бежать, то бегут. Смотри туда, пока не исчезнет.
**Два глаза**, Тьма. Каждая лампа, на которую не смотришь, гаснет. Успей к двери, пока горит хоть одна.
**Приоткрытая дверь**, Двери. Дверь дальше ведёт обратно в комнату. Выйди в ту, в которую вошёл.
**Падающий человек**, Падение. Пол за тобой осыпается, а дверь заперта. Падай.
**Перечёркнутый звонок**, Тишина. Дойди тихо до двери: звонок, который там стоит, всё прогонит.
**Часы**, Опоздание. Не шевелись девять ударов, и дверь откроется.
**Двое**, Двойник. У него в руке то же, что у тебя. Убери оружие и подожди.
**Сапог в волнах**, Трясина. Ковёр держит. Постой, пока отпустит, и пройди ещё немного.
**Дом**, Знакомое лицо. Перед тобой три Портье. Дотронься до того, у кого нет тени.''')

    bch('hotel_luggage', 'hotel', 'hotel_luggage', 'Enter room 71 of the hotel', 'Войдите в номер 71', title=('The Luggage Floor', 'Багажный этаж'), items=['hotel_luggage', 'hotel_leather_tan'])
    tx('''Numbers 71 to 80. Everything that guests have ever left behind is brought here. Suitcases stand in stacks, the stacks in rows, and between the rows there are streets.

**One can walk into a large suitcase.** Behind the coats there may be somebody's room, or a way out on the other side ([[hotel_room_cases]]).

**A stack** is looked through all at once, like a chest of drawers.

**Not all of it is luggage.** Some of it only looks like that ([[hotel_room_watchers]]).

A cart that nobody needs any more may stand by a wall here or on the floor below: use it, and it is yours ([[hotel_luggage_cart]]).''',
       '''Номера с 71 по 80. Сюда свозят всё, что гости когда-либо забыли. Чемоданы стоят стопками, стопки рядами, а между рядами получились улицы.

**В большой чемодан можно войти.** За пальто может оказаться чья-то комната или выход с другой стороны ([[hotel_room_cases]]).

**Стопку** чемоданов обыскивают сразу всю, как комод.

**Не всё здесь багаж.** Кое-кто только похож ([[hotel_room_watchers]]).

У стены здесь или этажом ниже может стоять тележка, которая никому больше не нужна. Нажми на неё, и она твоя ([[hotel_luggage_cart]]).''')

    bch('hotel_yesterday', 'hotel', 'hotel_clock', 'Enter room 81 of the hotel', 'Войдите в номер 81', title=('Yesterday', 'Вчерашний этаж'))
    tx('''Numbers 81 to 90. Every other room here is one you went through on your last night in the hotel: the same walls, the same furniture. The drawers you looked into stand open, and there is nothing in them.

**Somebody is there already.** It is you, on your way through last night. It goes where you went and stops where you stopped, over and over. Prints light up on the carpet three seconds before its feet come down on them.

**Keep off its way**, or stand quite still and let it pass through you. Whoever walks into it is struck.

If there was no last night, the house makes one up for you.

Your echo is about on this floor as well ([[hotel_echo]]).''',
       '''Номера с 81 по 90. Каждая вторая комната здесь та, через которую ты прошёл в свою прошлую ночь в отеле: те же стены, та же мебель. Ящики, куда ты заглядывал, стоят открытыми, и в них пусто.

**Там уже кто-то есть.** Это ты, каким проходил тут вчера. Он идёт, где шёл ты, останавливается, где останавливался ты, и так раз за разом. Следы загораются на ковре за три секунды до его шага.

**Не стой у него на пути** или замри, и он пройдёт сквозь тебя. Кто налетит на него сам, получит удар.

Если прошлой ночи не было, отель придумает её за тебя.

Твоё эхо на этом этаже тоже не редкость ([[hotel_echo]]).''')

    bch('hotel_yours', 'hotel', 'minecraft:oak_planks', 'Enter room 91 of the hotel', 'Войдите в номер 91', title=('Your Own Floor', 'Твой этаж'))
    tx('''Numbers 91 to 99. By now the house knows you well enough to build for you. From number to number there is less wallpaper and more of what your bedroom walls are made of. Some rooms are places your dreams remember.

**One thing from home stands where you would never have put it**: in a wall, on a wardrobe, under the ceiling. The door on is locked until you find it and touch it.

It is only a copy. Nothing changes at home.''',
       '''Номера с 91 по 99. Отель знает тебя уже достаточно, чтобы строить для тебя. От номера к номеру обоев всё меньше, а того, из чего сложены стены твоей спальни, всё больше. Некоторые комнаты это места, которые помнят твои сны.

**Одна вещь из дома стоит там, куда ты бы её не поставил**: в стене, на шкафу, под потолком. Дверь дальше заперта, пока ты её не найдёшь и не дотронешься.

Это только копия. Дома ничего не меняется.''')

    bch('hotel_hall', 'hotel', 'hotel_marble', 'Enter the ballroom of room 100', 'Войдите в бальный зал номера 100', title=('No. 100: The Ballroom', 'Номер 100: бальный зал'), items=['hotel_marble', 'hotel_crystal'])
    tx('''Behind No. 99 is a cloakroom with a Porter, a lift and an umbrella stand. Through its arch you come into a hall as round as a dial, with thirteen columns for its thirteen hours. Those who have overslept too often dance there, and a grandfather clock stands in the middle of the floor.

**Nothing begins here by itself.** Look round, listen to the waltz, and check out at the desk if that is enough for you.

**In the umbrella stand** there is a cane for everybody who has come without a weapon.

**Lay a hand on the clock** or ring the bell in the hall, and you have asked for the Manager ([[hotel_manager]]).''',
       '''За номером 99 гардероб с Портье, лифтом и подставкой для зонтов. Через арку выходишь в зал, круглый, как циферблат: тринадцать колонн по числу делений. Там танцуют те, кто проспал слишком много раз, а посреди пола стоят напольные часы.

**Само здесь ничего не начинается.** Осмотрись, послушай вальс и, если этого хватит, выпишись у стойки.

**В подставке для зонтов** найдётся трость для каждого, кто пришёл без оружия.

**Дотронься до часов** или позвони в звонок в зале, и ты вызвал Управляющего ([[hotel_manager]]).''')

def late_staff():
    bch('hotel_echo', 'hotel', 'minecraft:amethyst_shard', 'Meet your own echo', 'Встретьте собственное эхо', title=('The Echo', 'Эхо'))
    tx('''It is you, ten seconds ago. It goes where you went and has in its hand what you had.

**What you hear**: your own steps, once more, behind you. **What you see**: the prints of your feet go on shining until it has trodden in them.

**Do not walk back over your track.** If you run into your echo, it strikes with the weapon you were holding, and the better the weapon, the more it hurts.

**If it has caught up with you, stand still** for a little more than a second. It comes up, goes into you, and is gone. If you walk on, a new one sets out after you.

To a landing or a cosy room nobody is followed.

The first time it only frightens.

**It can be of use.** Whatever you do, somebody will do again in ten seconds ([[hotel_room_cords]]).''',
       '''Это ты десять секунд назад. Эхо идёт там, где шёл ты, и держит то, что держал ты.

**Что слышно**: твои же шаги, ещё раз, за спиной. **Что видно**: отпечатки твоих ног светятся, пока оно в них не наступит.

**Не возвращайся по своим следам.** Если налетишь на своё эхо, оно ударит тем оружием, которое было у тебя в руке, и чем оно лучше, тем больнее.

**Если догнало, замри** чуть больше чем на секунду. Оно подойдёт, войдёт в тебя, и его не станет. Пойдёшь дальше, и следом выйдет новое.

На площадку и в уютный номер эхо не ходит.

В первый раз оно только пугает.

**Оно может и пригодиться.** Всё, что ты сделаешь, через десять секунд кто-то сделает ещё раз ([[hotel_room_cords]]).''')

    bch('hotel_manager', 'hotel', 'hotel_grand_clock', 'Meet Mr Thirteen', 'Встретьте господина Тринадцать', title=('Mr Thirteen, the Manager', 'Управляющий, господин Тринадцать'), items=['hotel_cane'])
    mob('hotel_manager', 'A grandfather clock in a tailcoat. The dial is his face, its hands his moustache, and behind a glass door in his chest swings the pendulum.',
        'Напольные часы во фраке. Циферблат у него лицо, стрелки усы, а в груди за стеклянной дверцей качается маятник.', scale=17)
    tx('''Only the pendulum can be hurt, and the door before it is shut.

**Three knocks within a second open it.** One hand is too slow: the case minds each hand twice a second. Friends can knock with you. If you are alone, he helps you to a partner himself.

**He winds his watch**, and the last five seconds go by once more. Everybody stands where they stood, your health is what it was, and so is his. He does again exactly what he did. In your place stands your echo and knocks when you knocked. If he has been opened in the middle of winding, he does it the next time **with his back to whoever is nearest**.

**So knock, and when time has been put back, knock at the same moment as your echo.**

The open door gives you about five seconds, and time stands still meanwhile. When he is up again he keeps **his left hand on the door**: till he takes it off, or needs it for his bills, his bell or his watch, knocking is no use.

He has 240 health, and 288 more for each further guest.''',
       '''Ранить можно только маятник, а дверца перед ним закрыта.

**Она распахивается от трёх ударов за одну секунду.** Одной рукой не успеть: удары одной руки засчитываются два раза в секунду. Вместе с тобой могут стучать друзья. А если ты один, напарника он даст тебе сам.

**Он заводит карманные часы**, и последние пять секунд проходят ещё раз. Все стоят, где стояли, здоровье у тебя прежнее, у него тоже. Он в точности повторяет то, что делал. А на твоём месте стоит твоё эхо и бьёт тогда, когда бил ты. Если дверцу открыли, пока он заводил часы, в следующий раз он отвернётся от того, кто ближе, **спиной**.

**Поэтому бей, а когда время вернётся, бей одновременно с эхом.**

Дверца открыта около пяти секунд, и всё это время часы стоят. Поднявшись, он прижимает её **левой ладонью**: пока не уберёт руку или пока она не понадобится ему для счетов, колокольчика или часов, стучать бесполезно.

У него 240 здоровья и ещё по 288 за каждого следующего гостя.''')
    tx('''## What he does
**He draws the cane back over his shoulder**: a sweep half round him, nearly five blocks wide. Step back, or behind him.
**He goes down on his knees and leaps**: a ring runs out over the floor. Jump over it.
**He pulls a sheaf of paper out of his coat**: bills, three times. Step aside.
**He rings a little bell**: one of the staff comes, and any of them can knock him down as well as you.
The cart comes from behind you, straight at him: get out of its way at the last moment, and see that he is in it.
The Matron puts to bed whoever is up. If all of you lie in beds already, only he is left.
The Bellhop wants his tip. Give it to him, and he will trip his master.''',
       '''## Что он делает
**Отводит трость за плечо**: удар полукругом почти на пять блоков. Отойди или встань ему за спину.
**Приседает и подпрыгивает**: по полу расходится кольцо. Перепрыгни его.
**Достаёт из-за пазухи пачку бумаг**: это счета, три броска. Шагни в сторону.
**Звонит в колокольчик**: придёт кто-то из персонала, а сбить с ног любой из них может и самого Управляющего.
Тележка едет из-за твоей спины прямо на него: отскочи в последний миг, и пусть она доедет.
Кастелянша укладывает всех, кто на ногах. Если вы все уже лежите в кроватях, на ногах остаётся только он.
Коридорный ждёт чаевых. Дай, и он подставит начальнику ножку.''')
    tx('''## Every thirteen seconds the clock strikes
and the hall is no longer what it was. A second and a half before you can hear what is coming.
**The chandeliers sway**: floor and ceiling change places.
**The lamps flicker**: it gets dark.
**The pipes groan**: the floor is under water.
**Glass rings**: there are two of him. The one whose dial is the wrong way round is only a reflection.

## The last hour
He stands in the middle and counts down from thirteen. With every count one division of the floor breaks off, and the long hand sweeps over the rest: jump over it. Each time you open him, three hours come back. **At nought all of you are signed out**, and that is an eviction ([[hotel_out]]).''',
       '''## Каждые тринадцать секунд бьют часы,
и зал становится другим. За полторы секунды до этого слышно, каким.
**Раскачиваются люстры**: пол и потолок поменяются местами.
**Мигают лампы**: станет темно.
**Стонут трубы**: пол зальёт водой.
**Звенит стекло**: их станет двое. Тот, у кого циферблат наоборот, только отражение.

## Расчётный час
Он встаёт посреди зала и считает от тринадцати. С каждым счётом от пола откалывается одно деление, а по остальным метёт длинная стрелка: прыгай через неё. Каждый раз, когда открываешь дверцу, возвращаются три деления. **На нуле всех выписывают**, и это выселение ([[hotel_out]]).''')
    tx('''## If you lose
nothing is lost but the night. He is a clock again and stands in the middle of the floor.

## If he stops
the hall applauds. Those who danced there go home. Everybody who was in it gets his watch ([[hotel_watch]]), a key to another's room ([[hotel_strange_key]]), 13 tips, 13 dreams and the card of a permanent guest ([[hotel_guest_card]]), and the door at the far end of the hall is no longer locked.

He can be asked for again on any other night.''',
       '''## Если проиграть,
пропадёт только эта ночь.

## Если он остановится,
зал будет аплодировать, а танцоры отправятся домой. Каждый участник боя получит его часы ([[hotel_watch]]), ключ от чужого номера ([[hotel_strange_key]]), 13 чаевых, 13 грёз и карту постоянного гостя ([[hotel_guest_card]]), а дверь в дальнем конце зала отопрётся.

Позвать его можно и в другую ночь.''')

def late_rooms():
    bch('hotel_room_one_lamp', 'hotel', 'hotel_table_lamp', 'Cross the hall that has light for one lamp only', 'Пройдите зал, где света хватает на одну лампу', title=('One Lamp for All', 'Одна лампа на всех'))
    tx('''The hall is dark but for a lamp by the door, and where it is dark there is no floor.

**Light the next lamp.** Boards come out of the dark around it, and the lamp behind you goes out. Its boards hold for less than a second: step over at once.

Some lamps lead nowhere: look for the next one before you light.

A fall costs a fright and puts you back at the first lamp. In a party as many lamps can burn as there are of you, so take turns.''',
       '''Горит только лампа у двери, а где темно, там нет и пола.

**Зажги рукой следующую лампу.** Вокруг неё из темноты выступят доски, а прежняя погаснет. Её доски не продержатся и секунды: переходи сразу.

Некоторые лампы ведут в никуда: прежде чем зажечь, найди глазами следующую.

Упасть только страшно: окажешься у первой лампы. Когда вас несколько, горит столько ламп, сколько вас: идите по очереди.''')
    bch('hotel_room_lights_out', 'hotel', 'hotel_bed', 'Get past the Matron on watch in the dormitory', 'Пройдите спальню, в которой дежурит кастелянша', title=('The Dormitory', 'Общая спальня'))
    tx('''Two long rows of beds, and between them the Matron walks up and down.

**Your own light gives you away.** At every lamp that comes on when you pass she turns her head, and then she comes to see.

**Pass the lamp and be gone** by the time she is there, behind a wardrobe or a screen, or lie down in a free bed: at a sleeper she only looks ([[hotel_matron]]).

A lamp that burns already does not bring her a second time.''',
       '''Два длинных ряда кроватей, и между ними ходит взад и вперёд Кастелянша.

**Тебя выдаёт твой же свет.** На каждую лампу, что загорелась рядом с тобой, она оборачивается, а потом идёт посмотреть.

**Прошёл мимо лампы, и сразу прочь**, за шкаф или ширму. Или ляг в свободную кровать: на спящего она взглянет и пойдёт дальше ([[hotel_matron]]).

На лампу, которая уже горит, она второй раз не придёт.''')
    bch('hotel_room_cases', 'hotel', 'hotel_leather_oxblood', 'Leave a room through a suitcase', 'Выйдите из комнаты через чемодан', title=('A Room in a Suitcase', 'Комната в чемодане'))
    tx('''Suitcases as tall as you are, open, full of coats. There is no other door.

**Walk in among the coats and on.** You come out in somebody's room, or in a dead end with a shelf and a hat on it.

**Read the labels.** On the case that leads on is the number of the next room. The rest lead to places where something may have been left behind.''',
       '''Чемоданы в рост человека стоят раскрытыми, внутри висят пальто. Другой двери нет.

**Войди между пальто и иди дальше.** Выйдешь в чьей-то комнате или в тупике, где только полка и шляпа.

**Читай ярлыки.** На чемодане, который ведёт дальше, номер следующей комнаты. Остальные ведут туда, где кто-нибудь мог что-нибудь забыть.''')
    bch('hotel_room_nested', 'hotel', 'hotel_suitcase_large', 'Get to the door of the room that lies in a suitcase that lies in a suitcase', 'Дойдите до двери комнаты, которая лежит в чемодане, который лежит в чемодане', title=('A Suitcase in a Suitcase', 'Чемодан в чемодане'))
    tx('''The door on is there, with the right number on it, and it is as high as your knee.

**Get into the open suitcase on the carpet.** In it is the same room, twice as large. The door comes up to your chest now.

**And once more.**''',
       '''Дверь дальше на месте, и номер на ней верный, только высотой она тебе по колено.

**Залезь в открытый чемодан на ковре.** В нём та же самая комната, но вдвое больше. Дверь теперь тебе по грудь.

**И ещё раз.**''')
    bch('hotel_room_watchers', 'hotel', 'hotel_suitcase_medium', 'Cross the room where some of the luggage is watching', 'Пройдите комнату, где часть багажа за вами наблюдает', title=('Luggage with Eyes', 'Багаж с глазами'))
    tx('''Among the stacks of suitcases stand several Bellhops with their lids shut, and none of them is on duty.

**Out of a Bellhop hangs a tie.** That is how one tells him from luggage.

**While you look at him he is luggage.** Look away, and the locks begin to snap: he is on his way. When he is close behind you there is a loud snap and one second left to turn round. Whoever does not loses something out of a pocket ([[hotel_bellhop]]).

Go backwards, or keep your back to a wall. In a party share them out between you.

If one of them carries for you already, or you wear the whole livery, the others leave you alone ([[hotel_livery]]).''',
       '''Среди стопок чемоданов стоят несколько Коридорных. Крышки у них закрыты, и ни один не на службе.

**Из Коридорного свисает галстук.** Так его и отличишь от багажа.

**Пока смотришь на него, он багаж.** Отвернёшься, и защёлкают замки: он идёт. Когда он уже вплотную за спиной, раздастся громкий щелчок, и останется секунда, чтобы обернуться. Кто не успеет, лишится чего-нибудь из карманов ([[hotel_bellhop]]).

Иди спиной вперёд или держись спиной к стене. Если вас несколько, поделите их между собой.

Если один из них уже носит твои вещи или на тебе вся ливрея, остальные тебя не тронут ([[hotel_livery]]).''')
    bch('hotel_room_two_times', 'hotel', 'hotel_clock', 'Get out of the room that stands in two days at once', 'Выйдите из комнаты, которая стоит сразу в двух днях', title=('Today and Yesterday', 'Сегодня и вчера'))
    tx('''The way is blocked: boards across a passage, plaster on the floor, a wardrobe where one ought to pass. There are clocks on the walls.

**Touch a clock**, and it is yesterday. The room is the same, but the boards have not been nailed up yet, and other things are in the way instead. Touch a clock again, and it is today.

**You stay where you stand**, only the day changes. So go round the obstacle in the day when it is not there.''',
       '''Проход закрыт: поперёк прибиты доски, на полу лежит штукатурка, а там, где надо пройти, стоит шкаф. На стенах часы.

**Дотронься до часов**, и наступит вчера. Комната та же, но доски ещё не прибили, зато мешает что-нибудь другое. Дотронься ещё раз, и снова сегодня.

**Ты остаёшься на том же месте**, меняется только день. Обходи препятствие в том дне, где его нет.''')
    bch('hotel_room_cords', 'hotel', 'hotel_cord', 'Open the door with two bell cords', 'Откройте дверь с двумя шнурами', title=('Two Cords', 'Два шнура'), items=['hotel_cord'])
    tx('''Over the door hang two lamps, and from each a wire goes along the walls to a cord at its own end of the room. The door opens when both are pulled within a second of each other.

**With a friend** that is all there is to it.

**Alone** you have your echo, which does everything after you ten seconds later ([[hotel_echo]]). Pull one cord, walk over to the other, and wait there. Keep off your own track. When your echo pulls the first cord, pull the second.''',
       '''Над дверью две лампы, и от каждой по стене идёт проволока к шнуру в своём конце комнаты. Дверь откроется, если дёрнуть за оба с разницей меньше секунды.

**Вдвоём** это просто.

**В одиночку** у тебя есть эхо, которое повторяет за тобой всё через десять секунд ([[hotel_echo]]). Дёрни за один шнур, перейди к другому и жди там. По своим следам не ходи. Когда эхо дёрнет за первый, дёргай за второй.''')
    bch('hotel_room_echo_hall', 'hotel', 'hotel_marble_dark', 'Cross the hall where your own echoes walk to and fro', 'Пройдите зал, по которому ходят ваши отражения', title=('Five Times You', 'Пять раз ты'))
    tx('''A hall, and you are in it five times over. All of them walk, each on a way of its own, and none of them looks where it is going.

**Watch the floor.** Prints light up three seconds before anybody steps there. Cross where the floor is dark.

If one of them is upon you, stand still: it goes through you ([[hotel_echo]]). Whoever runs into one is struck with their own weapon, so it is wise to put it away first.''',
       '''В зале уже есть ты, и не один, а пять. Все ходят, каждый своей дорогой, и никто не смотрит, куда идёт.

**Смотри на пол.** Следы загораются за три секунды до шага. Проходи там, где темно.

Если кто-то из них уже рядом, замри, и он пройдёт сквозь тебя ([[hotel_echo]]). Кто налетит на него сам, получит удар собственным оружием, так что разумнее сначала его убрать.''')
    bch('hotel_room_misplaced', 'hotel', 'minecraft:flower_pot', 'Find a thing from your home in a room of the hotel', 'Найдите в номере отеля вещь из своего дома', title=('Not in Its Place', 'Не на своём месте'))
    tx('''A room as there are many in the hotel, but the walls are half yours, and the door on is locked without a key.

**Somewhere stands a thing that no hotel would have**: your workbench, your chest, your furnace. Look in the walls, on top of the wardrobes, under the ceiling, on the tables.

**Touch it.** It goes home, and the door opens.''',
       '''Комната как многие другие, только стены наполовину твои, а дверь дальше заперта, и ключа нет.

**Где-то стоит вещь, которой в отеле взяться неоткуда**: твой верстак, твой сундук, твоя печь. Смотри в стенах, на шкафах, под потолком, на столах.

**Дотронься.** Она вернётся домой, а дверь откроется.''')
    bch('hotel_room_selves', 'hotel', 'hotel_armchair', 'Cross the room where you are already sitting', 'Пройдите комнату, в которой вы уже сидите', title=('One Too Many', 'Один лишний'))
    tx('''You come in and are there already: in the armchair, by the window, at the shelf. They all have your face and pay you no attention. The door on is locked.

**One of them does not belong here.** That one throws no shadow, and turns to look at you when you are not looking.

**Touch that one**, and the door opens. Touch the wrong one, and for two seconds all of them look at you.''',
       '''Входишь, а ты уже здесь: в кресле, у окна, возле полки. У всех твоё лицо, и никто не обращает на тебя внимания. Дверь дальше заперта.

**Один из них лишний.** Он не отбрасывает тени и поворачивается к тебе, пока ты не смотришь.

**Дотронься до него**, и дверь откроется. Ошибёшься, и на две секунды на тебя посмотрят все.''')

def late_things():
    bch('hotel_luggage_cart', 'hotel', 'hotel_luggage_cart', 'Obtain a luggage cart', 'Получите багажную тележку', title=('A Luggage Cart to Keep', 'Своя багажная тележка'), items=['hotel_luggage_cart'])
    tx('''It lies folded up in wardrobes and suitcases between No. 61 and No. 80, or stands forgotten by a wall there.

**Set it down** and use it: it holds as much as two chests.

**Crouch and use it** to take it by the handle. It rolls in front of you wherever you go, over steps too. Crouch and use it once more to let go.

**Run into it**, and it rolls off by itself. It picks up to three creatures up on its way and throws them off where it stops: that hurts a little, and they are slow and weak for a few seconds afterwards. Creatures with more than 150 health it does not lift.

Break it, and it folds up again; what was in it falls out.''',
       '''Лежит сложенной в шкафах и чемоданах с 61-го по 80-й номер или стоит там забытая у стены.

**Поставь её** и нажми: места в ней как в двух сундуках.

**Присядь и нажми**, чтобы взяться за ручку. Она покатится перед тобой, куда бы ты ни шёл, и по ступеням тоже. Присядь и нажми ещё раз, чтобы отпустить.

**Наскочи на неё с разбега**, и она покатится сама. По дороге она подхватит до трёх мобов и сбросит там, где остановится: им немного больно, а потом несколько секунд они медленные и слабые. Тех, у кого больше 150 здоровья, она не поднимает.

Сломай её, и она снова сложится, а груз высыплется.''')

    bch('hotel_strange_key', 'hotel', 'hotel_strange_key', "Obtain a Key to Another's Room", 'Получите ключ от чужого номера', title=("The Key to Another's Room", 'Ключ от чужого номера'), items=['hotel_strange_key'])
    tx('''It is found between No. 71 and No. 90, and the Manager leaves one behind when he stops. A number from 1 to 13 is stamped on it.

**Strike a creature with it**, and it has been checked in: a door shuts behind it. In thirteen seconds it is back in the same place, slow and weak.
**A great one**, with more than 150 health, is not to be kept for longer than three seconds.

**A player** finds themselves in a corridor with thirteen doors. After thirteen seconds they are let out, or at once if they find the door with the number of the key. Nobody can be harmed there.

The key rests for five seconds after each use and is good for nine. It does nothing inside the hotel.''',
       '''Его находят с 71-го по 90-й номер, и ещё один остаётся от Управляющего. На ключе выбито число от 1 до 13.

**Ударь им моба**, и он заселён: за ним захлопнется дверь. Через тринадцать секунд он вернётся на то же место, медленный и слабый.
**Того, у кого больше 150 здоровья**, дольше трёх секунд не удержать.

**Игрок** окажется в коридоре с тринадцатью дверями. Через тринадцать секунд его выпустят, а если он найдёт дверь с числом с ключа, то сразу. Навредить ему там никто не может.

После каждого раза ключ отдыхает пять секунд, а всего его хватает на девять. В самом отеле он не действует.''')

    bch('hotel_watch', 'hotel', 'hotel_watch', "Obtain the Manager's Watch", 'Получите часы управляющего', title=("The Manager's Watch", 'Часы управляющего'), items=['hotel_watch'])
    tx('''It is given to whoever has stopped the Manager, once.

**Use it**, and you are where you stood five seconds ago, with the health you had then if that was more. It works in every world and in every dream, but does not carry anybody from one world into another.

**Where you were an echo stays behind.** For five seconds it does again what you did, and strikes whom you struck, with three quarters of the force.

Then the watch has to be wound up: that takes five minutes, and the bar shows how much is left. It has to be in your pocket for five seconds before it knows where to put you.''',
       '''Их получает тот, кто остановил Управляющего, и только один раз.

**Используй их**, и окажешься там, где стоял пять секунд назад, с тем здоровьем, какое было тогда, если его было больше. Работают в любом мире и в любом сне, но из одного мира в другой не переносят.

**На твоём месте останется эхо.** Пять секунд оно повторяет то, что делал ты, и бьёт того, кого бил ты, в три четверти силы.

Потом часам нужен завод: пять минут, полоска показывает, сколько осталось. Чтобы было куда возвращать, часы должны пролежать у тебя в кармане хотя бы несколько секунд.''')
