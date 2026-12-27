# The words of the sixth stage: the nest of the Eater of Dreams. Run from gen_data.py after lang5n.py.
t(f'entity.{M}.dream_eater', 'Eater of Dreams', 'Пожиратель снов')
t(f'block.{M}.gnawed_dreamstone', 'Gnawed Dreamstone', 'Обглоданный дрёмокамень')
t(f'block.{M}.offering_bowl', 'Bowl of the Nest', 'Чаша гнезда')
t(f'block.{M}.belly_wall', 'Wall of the Small Dream', 'Стенка малого сна')
t(f'block.{M}.belly_seam', 'Seam of the Small Dream', 'Шов малого сна')
t(f'block.{M}.eater_trophy', 'Head of the Eater of Dreams', 'Голова Пожирателя снов')
item('eater_trophy', 'Head of the Eater of Dreams', 'Голова Пожирателя снов')
item('eater_heart', 'Heart of the Eater', 'Сердце Пожирателя')
item('sleepwalker_mask', "Sleepwalker's Mask", 'Маска лунатика')
item('weaver_mantle', "Weaver's Mantle", 'Мантия ткача')
item('eater_fang', 'Fang of the Eater', 'Клык Пожирателя')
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

t('sonnik.dreamrift.offerings.note', 'Put into the bowl: %s of 3', 'Положено в чашу: %s из 3')
t('sonnik.dreamrift.offerings.note_open', 'The maw is open to you', 'Пасть открыта для тебя')
t('sonnik.dreamrift.eater.note', 'Times you have beaten it: %s', 'Побед над ним: %s')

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
