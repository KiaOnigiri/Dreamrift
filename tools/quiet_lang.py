# The words of the quiet hour. Run from gen_data.py after bed_lang.py.
t(f'itemGroup.{M}.quiet', 'Dreamrift: The Quiet Hour', 'Разлом снов: Тихий час')
t(f'block.{M}.quiet_chair', "Watchman's Chair", 'Стул дежурного')
t(f'block.{M}.quiet_bed', 'Bed', 'Кровать')
t(f'item.{M}.quiet_pillow', 'Pillow', 'Подушка')
t(f'item.{M}.quiet_moonlight', 'Drop of Moonlight', 'Капля лунного света')
t(f'entity.{M}.quiet_seat', "Watchman's Chair", 'Стул дежурного')
t(f'entity.{M}.quiet_ward', 'Sleeper', 'Спящий')
t(f'entity.{M}.quiet_light', 'Drop of Moonlight', 'Капля лунного света')
t(f'entity.{M}.quiet_sleepless', 'Sleepless', 'Бессонный')
t(f'entity.{M}.quiet_mosquito', 'Mosquito', 'Комар')
t(f'entity.{M}.quiet_drop', 'Drop', 'Капля')
t(f'entity.{M}.quiet_creak', 'Creak', 'Скрип')
t(f'entity.{M}.quiet_draught', 'Draught', 'Сквозняк')
t(f'entity.{M}.quiet_shadow', 'Shadow on the Chest', 'Тень на груди')
t(f'entity.{M}.quiet_thought', 'Thought', 'Мысль')
t(f'entity.{M}.quiet_alarm', 'Alarm Clock', 'Будильник')
t(f'entity.{M}.quiet_cat', 'Cat at Four in the Morning', 'Кот в четыре утра')
t(f'item.{M}.quiet_silver_hour', 'Silver Hour', 'Серебряный час')
t(f'item.{M}.quiet_felt_soles', 'Felt Soles', 'Войлочные подошвы')
t(f'item.{M}.quiet_felt_soles.under', 'On felt soles', 'На войлочных подошвах')
t(f'item.{M}.quiet_owl_lens', "Owl's Lens", 'Линза для совы')
t(f'item.{M}.quiet_moon_feed', 'Moonflower Feed', 'Удобрение для луноцвета')
t(f'item.{M}.quiet_plan_thrower', 'Plan of a Pillow Thrower', 'Чертёж подушкомёта')
t(f'item.{M}.quiet_plan_box', 'Plan of a Lullaby Box', 'Чертёж шкатулки-колыбельницы')
t(f'item.{M}.quiet_earplugs', 'Earplugs', 'Беруши')
t(f'item.{M}.quiet_earplugs.in', 'In the ears', 'В ушах')
t(f'item.{M}.quiet_sleep_mask', 'Sleep Mask', 'Маска для сна')
t(f'item.{M}.quiet_nightcap', 'Nightcap', 'Ночной колпак')
t(f'item.{M}.quiet_rattle', 'Rattle', 'Погремушка')
t(f'block.{M}.quiet_night_light', 'Night Light', 'Ночник')
t(f'block.{M}.quiet_pillow_thrower', 'Pillow Thrower', 'Подушкомёт')
t(f'block.{M}.quiet_lullaby_box', 'Lullaby Box', 'Шкатулка-колыбельница')
t(f'block.{M}.quiet_cat_cushion', 'Cushion of a Cat on Duty', 'Подушечка дежурного кота')
t(f'entity.{M}.quiet_watch_cat', 'Cat on Duty', 'Дежурный кот')
t(f'entity.{M}.quiet_watchman', 'Night Watchman', 'Ночной смотритель')
t(f'quiet.{M}.watchman.first', 'So it was you who sat up all night. What rings in your pocket are hours, honest silver ones. I take those, and nothing else', 'Так это вы досидели до утра. В кармане звенят часы, честные, серебряные. Их я и беру, а больше ничего')
t(f'entity.{M}.quiet_cockerel', 'The First Cockerel', 'Первый петух')
t(f'entity.{M}.quiet_pillow_shot', 'Pillow', 'Подушка')
t(f'block.{M}.cockerel_trophy', 'Weathervane of the First Cockerel', 'Флюгер Первого петуха')
t(f'block.{M}.quiet_spent_light', 'Light Blown Out', 'Задутый огонёк')
# what one lies awake over: the thoughts have these about them
for _k, (_en, _ru) in enumerate((('what if', 'а вдруг'), ('tomorrow', 'завтра'), ('I should have said', 'надо было сказать'), ('did I lock it', 'я закрыл дверь?'), ('and then', 'и тогда'), ('why did I', 'ну зачем я'), ('what time is it', 'который час'), ('don\'t forget', 'не забыть'),
        ('ten years ago', 'десять лет назад'), ('what did they mean', 'что он имел в виду'), ('again', 'опять'), ('the money', 'деньги'), ('everyone saw', 'все видели'), ('it\'s too late', 'уже поздно'), ('four hours left', 'осталось четыре часа'), ('sleep, sleep', 'спи, спи'))):
    t(f'quiet.{M}.thought.{_k}', _en, _ru)
t(f'message.{M}.quiet.leaves', 'The sleeper will be left alone. Press again to wake up', 'Спящий останется один. Нажмите ещё раз, чтобы проснуться')
t(f'command.{M}.quiet.on', 'The Quiet Hour is enabled', 'Тихий час включён')
t(f'command.{M}.quiet.off', 'The Quiet Hour is disabled', 'Тихий час отключён')
# what one who sleeps says in his sleep to somebody who has never sat by a cradle
t(f'quiet.{M}.not_yet.villager', 'Mm… not by me… sit with a little one first…', 'Мм… не у меня… сначала малыша досиди…')

for _k, _en, _ru in (
        ('quiet.nods_off', 'Somebody nods off', 'Кто-то клюёт носом'), ('quiet.stroke', 'The clock strikes', 'Бьют часы'), ('quiet.gate', 'The dark comes up', 'Поднимается темнота'),
        ('quiet.stirs', 'Sleeper stirs', 'Спящий ворочается'), ('quiet.mumbles', 'Sleeper mumbles', 'Спящий бормочет'), ('quiet.tuck', 'A blanket is drawn up', 'Поправляют одеяло'),
        ('quiet.rock', 'A bed is rocked', 'Качают кровать'), ('quiet.whimper', 'Child whimpers', 'Ребёнок хнычет'), ('quiet.wakes', 'Sleeper wakes', 'Спящий просыпается'), ('quiet.morning', 'It grows light', 'Светает'),
        ('quiet.breath', 'Sleeper breathes', 'Спящий дышит'), ('quiet.breath_out', 'Sleeper breathes', 'Спящий дышит'), ('quiet.whistle', 'Sleeper snores', 'Спящий храпит'), ('quiet.snore', 'Sleeper snores', 'Спящий храпит'), ('quiet.melt', 'Something dark melts away', 'Тает темнота'), ('quiet.seep', 'Something goes into a wall', 'Что-то уходит в стену'),
        ('quiet.lit', 'Moonlight takes hold', 'Лунный свет разгорается'), ('quiet.dim', 'Too little light', 'Света не хватает'), ('quiet.light', 'Moonlight is gathered', 'Собран лунный свет'),
        ('item.quiet_pillow.puff', 'Pillow strikes', 'Удар подушкой'), ('block.quiet_chair.sit', 'Chair creaks', 'Скрипит стул'), ('entity.quiet_sleepless.whisper', 'Sleepless whispers', 'Шепчет Бессонный'),
        ('entity.quiet_mosquito.whine', 'Mosquito rings', 'Звенит комар'), ('entity.quiet_mosquito.bite', 'Mosquito stings', 'Комар кусает'), ('entity.quiet_mosquito.death', 'Mosquito is slapped', 'Комар прихлопнут'),
        ('entity.quiet_drop.plip', 'Something drips', 'Капает'), ('entity.quiet_drop.death', 'Drop bursts', 'Капля лопается'),
        ('entity.quiet_creak.step', 'Floorboard creaks', 'Скрипит половица'), ('entity.quiet_creak.hurt', 'Floorboard cracks', 'Трещит половица'), ('entity.quiet_draught.sough', 'Draught blows', 'Дует сквозняк'),
        ('entity.quiet_draught.whistle', 'Something whistles at the door', 'Свистит в щели'), ('entity.quiet_draught.blow', 'Light is blown out', 'Гаснет огонёк'), ('entity.quiet_draught.slam', 'Door slams', 'Хлопает дверь'),
        ('entity.quiet_draught.rattle', 'Door rattles', 'Дребезжит дверь'), ('entity.quiet_shadow.sit', 'Shadow sits down', 'Садится тень'), ('entity.quiet_shadow.breath', 'Sleeper gasps for air', 'Спящий тяжело дышит'),
        ('entity.quiet_shadow.shrink', 'Shadow shrinks', 'Съёживается тень'), ('entity.quiet_shadow.through', 'Blow goes through', 'Удар проходит насквозь'), ('entity.quiet_thought.mutter', 'Thought mutters', 'Бормочет мысль'),
        ('entity.quiet_thought.unravel', 'Thought unravels', 'Разматывается мысль'), ('entity.quiet_thought.undone', 'Thought comes to nothing', 'Мысль размотана'), ('entity.quiet_thought.break', 'Thought breaks up', 'Мысль распадается'),
        ('entity.quiet_alarm.tick', 'Alarm clock ticks', 'Тикает будильник'), ('entity.quiet_alarm.tock', 'Alarm clock ticks', 'Тикает будильник'), ('entity.quiet_alarm.ring', 'Alarm clock rings', 'Звенит будильник'),
        ('entity.quiet_alarm.spring', 'Alarm clock falls apart', 'Разваливается будильник'), ('entity.quiet_alarm.clatter', 'Something topples over', 'Что-то опрокинулось'), ('entity.quiet_alarm.smother', 'Alarm clock is muffled', 'Будильник накрыт подушкой'),
        ('entity.quiet_cat.gallop', 'Cat gallops', 'Носится кот'),
        ('item.quiet_rattle.shake', 'Rattle shakes', 'Гремит погремушка'), ('item.quiet_silver_hour.clink', 'Silver clinks', 'Звенит серебро'), ('entity.quiet_watchman.clapper', 'Watchman strikes his clapper', 'Стучит колотушка'),
        ('entity.quiet_watchman.cart', 'Cart creaks', 'Скрипит тележка'), ('entity.quiet_watchman.yes', 'Night Watchman agrees', 'Ночной смотритель соглашается'), ('entity.quiet_watchman.no', 'Night Watchman disagrees', 'Ночной смотритель не согласен'),
        ('entity.quiet_watchman.ambient', 'Night Watchman mutters', 'Ночной смотритель бормочет'), ('block.quiet_pillow_thrower.shoot', 'Pillow thrower lets go', 'Стреляет подушкомёт'), ('block.quiet_lullaby_box.wind', 'Lullaby box is wound', 'Заводят шкатулку'),
        ('block.quiet_lullaby_box.full', 'Spring is wound tight', 'Пружина заведена до упора'), ('block.quiet_lullaby_box.sing', 'Lullaby box sings', 'Поёт шкатулка'), ('block.quiet_lullaby_box.end', 'Lullaby box runs down', 'Кончился завод'),
        ('entity.quiet_pillow_shot.burst', 'Pillow bursts', 'Лопается подушка'), ('entity.quiet_pillow_shot.throw', 'Pillow is thrown', 'Летит подушка'), ('entity.quiet_pillow_shot.catch', 'Pillow is caught', 'Подушка поймана'),
        ('entity.quiet_cockerel.wings', 'Vast wings beat', 'Хлопают огромные крылья'), ('entity.quiet_cockerel.breath', 'Cockerel draws breath', 'Петух набирает воздух'), ('entity.quiet_cockerel.crow', 'First Cockerel crows', 'Кричит Первый петух'),
        ('entity.quiet_cockerel.land', 'Something heavy lands', 'Садится что-то тяжёлое'), ('entity.quiet_cockerel.fall', 'Cockerel crashes down', 'Петух рушится вниз'), ('entity.quiet_cockerel.ambient', 'Cockerel grumbles', 'Петух ворчит'),
        ('entity.quiet_cockerel.step', 'Claws scrape', 'Скребут когти'), ('entity.quiet_cockerel.aim', 'Cockerel takes aim', 'Петух прицеливается'), ('entity.quiet_cockerel.peck', 'Cockerel pecks', 'Петух клюёт'),
        ('entity.quiet_cockerel.choke', 'Crow sticks in his throat', 'Крик застревает в горле'), ('entity.quiet_cockerel.drowse', 'Cockerel drowses', 'Петух задрёмывает'), ('entity.quiet_cockerel.spit', 'Cockerel spits', 'Петух отплёвывается'),
        ('entity.quiet_cockerel.noose', 'Thread tightens', 'Затягивается нить'), ('entity.quiet_cockerel.ruffle', 'Feathers ruffle', 'Шуршат перья'), ('entity.quiet_cockerel.hurt', 'Cockerel hurts', 'Петуху больно'),
        ('entity.quiet_cockerel.death', 'Cockerel hiccups', 'Петух икает'), ('entity.quiet_cockerel.sun', 'The sun rises', 'Встаёт солнце'), ('entity.quiet_cockerel.own', 'A cock crows', 'Кукарекает петух'),
        ('block.cockerel_trophy.crow', 'Weathervane crows', 'Кукарекает флюгер'), ('block.cockerel_trophy.turn', 'Weathervane turns', 'Поворачивается флюгер'), ('quiet.lullaby.drum', 'A drum beats', 'Бьёт барабан'),
        ('quiet.lullaby.box', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.harp', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.bow', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.hum', 'Lullaby', 'Колыбельная'),
        ('quiet.lullaby.bells', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.clock', 'A clock ticks', 'Тикают часы'), ('quiet.air', 'Night', 'Ночь')):
    t(f'subtitles.{M}.{_k}', _en, _ru)
