# The words of the sixth stage: the nest of the Eater of Dreams. Run from gen_data.py after lang5n.py.
t(f'entity.{M}.dream_eater', 'Eater of Dreams', 'Пожиратель снов')
t(f'block.{M}.gnawed_dreamstone', 'Gnawed Dreamstone', 'Обглоданный дрёмокамень')
t(f'block.{M}.offering_bowl', 'Bowl of the Nest', 'Чаша гнезда')
t(f'block.{M}.belly_wall', 'Wall of the Small Dream', 'Стенка малого сна')
t(f'block.{M}.belly_seam', 'Seam of the Small Dream', 'Шов малого сна')
t(f'block.{M}.eater_trophy', 'Head of the Eater of Dreams', 'Голова Пожирателя снов')
item('eater_trophy', 'Head of the Eater of Dreams', 'Голова Пожирателя снов', 'A statue for a shelf. Held up and used in the air, it goes into your own dream and stands there for good.',
     'Статуя на полку. Если использовать её, держа в руке, она уйдёт в твой собственный сон и останется там насовсем.')
item('eater_heart', 'Heart of the Eater', 'Сердце Пожирателя', 'It still beats, slowly, in time with nobody. Whoever took it out of the Eater is a Weaver. The loom of dreams is built round it.',
     'Оно всё ещё бьётся, медленно и ни с чем не в лад. Тот, кто вынул его из Пожирателя, стал Ткачом. Вокруг него собирают ткацкий станок снов.')
item('sleepwalker_mask', "Sleepwalker's Mask", 'Маска лунатика',
     'Fall asleep in it: when you go out onto the plane, your body gets up and walks to where you stand there. Pace of the body: %s. A leash by the bed holds it.',
     'Усни в ней: когда выйдешь на план, твоё тело встанет и пойдёт туда, где ты там стоишь. Шаг тела: %s. Привязь у кровати его удержит.')
item('weaver_mantle', "Weaver's Mantle", 'Мантия ткача',
     'Fall asleep in it: a fall into the void of the plane does not wake you, it sets you back on the stream you left. Times in one sleep: %s.',
     'Усни в ней: падение в пустоту плана тебя не разбудит, а вернёт на поток, с которого ты сошёл. Раз за один сон: %s.')
item('eater_fang', 'Fang of the Eater', 'Клык Пожирателя',
     'In dreams. Every blow takes dreams: from another dreamer %s of those they carry, from a creature one, %s in all. A nightmare of any kind it bites deeper: by %s.',
     'Для снов. Каждый удар забирает грёзы: у другого сновидца %s из тех, что при нём, у существа одну, всего %s. Кошмар любого рода он кусает глубже: на %s.')
t('item.dreamrift.eater.level', 'A thing of the Eater, level %s', 'Вещь Пожирателя, уровень %s')
for key, en, ru in [('south', 'south', 'на юг'), ('south_west', 'south-west', 'на юго-запад'), ('west', 'west', 'на запад'), ('north_west', 'north-west', 'на северо-запад'),
                    ('north', 'north', 'на север'), ('north_east', 'north-east', 'на северо-восток'), ('east', 'east', 'на восток'), ('south_east', 'south-east', 'на юго-восток')]:
    t(f'message.{M}.wind.{key}', en, ru)
for key, en, ru in [
        ('nest.bitten', 'What is left of a rift. Something bit through it, and whoever slept behind it was woken. The marks of teeth point %s',
         'То, что осталось от разлома. Его прокусили, и тот, кто за ним спал, проснулся. Следы зубов показывают %s'),
        ('nest.maw_shut', 'The maw of the nest. It does not open to one who has not fed the bowl', 'Пасть гнезда. Тому, кто не наполнил чашу, она не откроется'),
        ('nest.maw_open', 'The maw is open to you. Step in', 'Пасть открыта для тебя. Шагни'),
        ('nest.way_out', 'The way back to the threshold', 'Обратный путь к порогу'),
        ('nest.took_onirite', 'The bowl takes the ripe onirite.', 'Чаша принимает зрелый онирит.'),
        ('nest.took_dreams', 'Sixty-four dreams run out of the vial into the bowl.', 'Шестьдесят четыре грёзы вытекают из фиала в чашу.'),
        ('nest.took_island', 'The island is gone out of your dream, and will not come back.', 'Остров ушёл из твоего сна и больше не вернётся.'),
        ('nest.vial_short', 'The vial holds %s dreams. The bowl wants %s', 'В фиале %s грёз. Чаше нужно %s'),
        ('nest.wants_onirite', 'The bowl wants a crystal of ripe onirite', 'Чаше нужен кристалл зрелого онирита'),
        ('nest.wants_dreams', 'The bowl wants sixty-four dreams out of a vial', 'Чаше нужны шестьдесят четыре грёзы из фиала'),
        ('nest.wants_island', 'The bowl wants an island of your own dream. Use it with nothing it can take in your hand', 'Чаше нужен остров твоего собственного сна. Используй её, когда в руке нет ничего, что она может взять'),
        ('nest.no_island', 'The third thing is an island of your own dream. Before you come here, stand in your dream on the one you can part with: the bowl takes the last you stood on.',
         'Третье подношение — остров твоего собственного сна. Прежде чем идти сюда, постой во сне на том, с которым можешь расстаться: чаша берёт последний, на котором ты стоял.'),
        ('nest.island_home', 'The last island you stood on is the one your body lies on. That one is not yours to give: stand on another.',
         'Последний остров, на котором ты стоял, — тот, на котором лежит твоё тело. Его отдать нельзя: постой на другом.'),
        ('nest.ask_island', 'The bowl will take the island of the place at %s, %s (%s). It will be gone from your dream for good. Use the bowl again to give it.',
         'Чаша возьмёт остров места у %s, %s (%s). Он исчезнет из твоего сна навсегда. Используй чашу ещё раз, чтобы отдать его.'),
        ('nest.opens', 'The bowl is full. The maw of the nest opens to you.', 'Чаша полна. Пасть гнезда открывается перед тобой.'),
        ('nest.feeding', 'The nest is feeding. It will open again when that is over', 'Гнездо кормится. Оно откроется снова, когда это кончится'),
        ('nest.inside', 'The nest. What is behind you falls away: do not stand still, and do not go back.', 'Гнездо. Всё, что у тебя за спиной, осыпается: не стой на месте и не возвращайся.'),
        ('eater.wakes', 'The Eater of Dreams wakes.', 'Пожиратель снов просыпается.'),
        ('eater.sips', 'It feeds on the dreams you carry, and they heal it. Dreams are left in the hall before the floor.',
         'Он кормится грёзами, которые ты несёшь, и они его лечат. Грёзы оставляют в зале перед ареной.'),
        ('eater.swallowed', 'You are inside it. Three seams in the walls give light: tear all three.', 'Ты внутри него. В стенках светятся три шва: порви все три.'),
        ('eater.seed', 'It chokes on the seed. Now', 'Он давится семенем. Бей'),
        ('eater.not_hungry', 'It will not take a seed just now', 'Сейчас оно семя не возьмёт'),
        ('eater.beaten', 'The Eater of Dreams is beaten. Your things of the Eater are now of level %s. What it left is yours when you wake.',
         'Пожиратель снов побеждён. Твои вещи Пожирателя теперь уровня %s. Что он оставил, достанется тебе при пробуждении.'),
        ('star.eater', 'A star for the constellations: the Eater of Dreams is beaten', 'Звезда для созвездий: Пожиратель снов побеждён'),
        ('mantle.caught', 'The mantle catches you. It will not do so again this sleep', 'Мантия подхватывает тебя. В этом сне она больше не поможет'),
        ('mantle.caught_more', 'The mantle catches you. Times left this sleep: %s', 'Мантия подхватывает тебя. Осталось раз в этом сне: %s')]:
    t(f'message.{M}.{key}', en, ru)

entry('eater_trail', 'Bitten rifts', 'Надкушенные разломы',
      "In the middle reaches and further up, here and there over a stream hangs what is left of a rift: dull red, with a piece bitten out of it. The Eater of Dreams did that on its way down to where the sleepers are. The dark that still runs out of such a rift runs towards the nest, and one who looks into it is told which way that is. About one stretch of stream in four has one; within five hundred blocks of a nest, one in two. There are none in the lower reaches.",
      'В среднем течении и выше над потоком то тут, то там висит то, что осталось от разлома: тускло-красное, с выкушенным куском. Это сделал Пожиратель снов по дороге туда, где спят. Тьма, которая всё ещё течёт из такого разлома, течёт в сторону гнезда, а тому, кто в него заглянет, скажут, в какой это стороне. Такой разлом есть примерно на каждом четвёртом участке потока, а в пятистах блоках от гнезда на каждом втором. В низовьях их нет.')
entry('offerings', 'What the Eater is owed', 'Три подношения',
      "On the threshold of a nest stands a bowl. The maw behind it opens to one who has put three things into the bowl. A crystal of ripe onirite: use the bowl with it in your hand. Sixty-four dreams: use the bowl with a vial that holds at least that many. And an island of your own dream: the bowl takes the last island you stood on in your dream, names it, and takes it when you use the bowl a second time. That island is gone from your dream for good, and the place it was made of is never remembered again. The island your body lies on cannot be given. The island is given once in a life; the onirite and the dreams every time you would go in.",
      'На пороге гнезда стоит чаша. Пасть за ней открывается тому, кто положил в чашу три вещи. Кристалл зрелого онирита: используй чашу, держа его в руке. Шестьдесят четыре грёзы: используй чашу с фиалом, в котором их не меньше. И остров собственного сна: чаша берёт последний остров, на котором ты стоял в своём сне, называет его и забирает, когда ты используешь её второй раз. Этот остров уходит из твоего сна навсегда, и место, из которого он был сложен, больше никогда не запомнится. Остров, на котором лежит твоё тело, отдать нельзя. Остров отдают один раз в жизни, онирит и грёзы каждый раз, когда хочешь войти.')
t('sonnik.dreamrift.offerings.note', 'Put into the bowl: %s of 3', 'Положено в чашу: %s из 3')
t('sonnik.dreamrift.offerings.note_open', 'The maw is open to you', 'Пасть открыта для тебя')
entry('nest', 'The nest', 'Гнездо',
      "There are eight nests, one to each eighth of the upper reaches. Behind the maw the nest hangs high over its threshold: four rooms, each a piece of some creature's dream with bites out of it, and narrow ways between them with a step missing. Whatever is ten blocks behind the foremost walker falls into the void, so there is no way back and no standing about. A fall out of the nest is a fall out of sleep. At the end is a hall where nothing falls: a barrel stands there, to leave dreams in, and a pale rift that leads back to the threshold. Beyond the hall is the round floor.",
      'Гнёзд восемь, по одному на каждую восьмую часть верховий. За пастью гнездо висит высоко над своим порогом: четыре комнаты, каждая из куска чьего-то сна с выкушенными дырами, и между ними узкие переходы, в каждом из которых не хватает шага. Всё, что в десяти блоках позади идущего первым, осыпается в пустоту, так что назад дороги нет и стоять некогда. Упасть из гнезда значит выпасть из сна. В конце зал, где ничего не осыпается: там стоит бочка, чтобы оставить грёзы, и бледный разлом, ведущий обратно на порог. За залом круглая арена.')
entry('eater', 'The Eater of Dreams', 'Пожиратель снов',
      "It sleeps on the round floor and wakes when someone steps onto it; a few breaths later the way back is gone. Its hide turns three quarters of every blow. It bites the floor out from under you: the place smokes first, and what it bites is gone until the fight is over. It feeds on the dreams you carry, loose or in a vial, and they heal it. It swallows the nearest of you: inside is a small dream with three seams that give light; tear all three and you are out, and it is hurt and stunned. A seed of nightmare put into its mouth stuns it too. While it is stunned a blow lands whole. It is stronger for every one who came in with you, and for every time you have beaten it, up to three.",
      'Он спит на круглой арене и просыпается, когда на неё ступают; через несколько вдохов обратной дороги уже нет. Его шкура гасит три четверти каждого удара. Он выкусывает пол из-под ног: сначала место дымится, а выкушенное пропадает до конца боя. Он кормится грёзами, которые ты несёшь, россыпью или в фиале, и они его лечат. Он глотает ближайшего: внутри маленький сон с тремя светящимися швами; порви все три, и ты снаружи, а он ранен и оглушён. Семя кошмара, вложенное ему в пасть, тоже его оглушает. Пока он оглушён, удар проходит целиком. Он сильнее за каждого, кто вошёл вместе с тобой, и за каждую твою победу над ним, до трёх.')
t('sonnik.dreamrift.eater.note', 'Times you have beaten it: %s', 'Побед над ним: %s')
entry('eater_things', 'Things of the Eater', 'Вещи Пожирателя',
      "The first time it falls it leaves its heart, and a page of the story of the First Dreamer; after that, three trophies of nightmare instead. Ripe onirite it leaves every time, one to three crystals. The mask, the mantle and the fang each drop by their own throw; one you already have comes as a trophy of nightmare instead. Now and then there is the essence of a rare dream, or its head for your own dream. Their level is the number of your victories, up to three, and all of them grow together. What it left is in your hands when you wake.",
      'Когда он падёт в первый раз, он оставляет своё сердце и страницу истории Первого сновидца; после этого вместо них три трофея кошмара. Зрелый онирит он оставляет каждый раз, от одного до трёх кристаллов. Маска, мантия и клык бросаются каждый отдельно; вещь, которая у тебя уже есть, приходит трофеем кошмара. Изредка бывает эссенция редкого сна или его голова для твоего собственного сна. Их уровень равен числу твоих побед, до трёх, и растут они все разом. Оставленное окажется у тебя в руках, когда ты проснёшься.')

for key, en, ru in [('block.offering_bowl.taken', 'A bowl takes what it is given', 'Чаша принимает подношение'), ('block.offering_bowl.maw_opens', 'A maw opens', 'Открывается пасть'),
                    ('block.nest.crumbles', 'The way falls into the void', 'Путь осыпается в пустоту'), ('block.belly_seam.tears', 'A seam tears', 'Рвётся шов'),
                    ('entity.dream_eater.sleeps', 'Something vast breathes in its sleep', 'Что-то огромное дышит во сне'), ('entity.dream_eater.ambient', 'The Eater of Dreams rumbles', 'Урчит Пожиратель снов'),
                    ('entity.dream_eater.roars', 'The Eater of Dreams roars', 'Ревёт Пожиратель снов'), ('entity.dream_eater.bites', 'The Eater of Dreams bites', 'Кусает Пожиратель снов'),
                    ('entity.dream_eater.sips', 'The Eater of Dreams feeds', 'Кормится Пожиратель снов'), ('entity.dream_eater.inhales', 'The Eater of Dreams draws breath', 'Пожиратель снов втягивает воздух'),
                    ('entity.dream_eater.swallows', 'The Eater of Dreams swallows', 'Глотает Пожиратель снов'), ('entity.dream_eater.bursts', 'The Eater of Dreams is torn open', 'Пожирателя снов рвут изнутри'),
                    ('entity.dream_eater.stunned', 'The Eater of Dreams chokes', 'Давится Пожиратель снов'), ('entity.dream_eater.hurt', 'The Eater of Dreams is hurt', 'Пожиратель снов ранен'),
                    ('entity.dream_eater.dies', 'The Eater of Dreams comes apart', 'Пожиратель снов распадается'), ('item.weaver_mantle.catches', 'A mantle catches its wearer', 'Мантия подхватывает хозяина')]:
    t(f'subtitles.{M}.{key}', en, ru)

t(f'message.{M}.nest.kept', 'The nest does not give this up', 'Гнездо этого не отдаёт')
