# The words of the second stage of deep sleep: the Forest of Anchors, the Silence, what a thing remembers. Run at the end of deep_lang.py; the same voice: what has happened, what is needed, how much of it.
for _k, _en, _ru in [
        ('silver_silt', 'Silver Silt', 'Серебристый ил'), ('black_silt', 'Black Silt', 'Чёрный ил'), ('anchor_iron', 'Anchor Iron', 'Якорное железо'), ('tether', 'Tether', 'Привязь'), ('dream', 'Tethered Dream', 'Сон на привязи'),
        ('anchor', 'Anchor', 'Якорь'), ('ledger', 'Tether Ledger', 'Журнал привязей'), ('phone', 'Telephone', 'Телефон')]:
    t(f'block.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [
        ('shackle', 'Anchor Shackle', 'Якорная скоба'), ('harpoon', 'Harpoon with a Line', 'Гарпун с тросом'), ('anchorman_spawn_egg', 'Anchorman Spawn Egg', 'Яйцо призыва якорника'),
        ('photo.where.layer3', 'Forest of Anchors', 'Лес якорей'), ('photo.where.layer4', 'Silence', 'Безмолвие')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)

for _k, _en, _ru in [('anchorman', 'Anchorman', 'Якорник'), ('hook', 'Hook', 'Крюк'), ('harpoon', 'Harpoon', 'Гарпун'), ('loose_dream', 'Loose Dream', 'Сорвавшийся сон')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)

# ---- the book of the office: whose dream is on which chain
t(f'screen.{M}.deep_ledger', 'Tether Ledger', 'Журнал привязей')
t(f'screen.{M}.deep_ledger.head.0', 'Whose', 'Чей сон'); t(f'screen.{M}.deep_ledger.head.1', 'Whose', 'Чей сон')
for _i, (_en, _ru, _wen, _wru) in enumerate([
        ('Baker, Mill St.', 'Пекарь с Мельничной', 'a house in the rain', 'дом под дождём'), ('Boy, six', 'Мальчик, шесть лет', 'a train', 'поезд'), ('Lighthouse keeper', 'Смотритель маяка', 'a cat', 'кошка'),
        ('Fifth floor', 'Кто-то с пятого этажа', 'snow', 'снег'), ('Singing teacher', 'Учительница пения', 'a boat', 'лодка'), ('Two sisters, one', 'Две сестры, один', 'a swing', 'качели'), ('Night nurse', 'Ночная сиделка', 'a bed', 'кровать'),
        ('Ferrywoman', 'Паромщица', 'a boat for two', 'лодка на двоих'), ('', '', 'their house', 'свой дом'), ('Engine driver', 'Машинист', 'a train', 'поезд'), ('No name given', 'Имя не названо', 'a lighthouse', 'маяк'),
        ('Grey cat', 'Серый кот', 'a window sill', 'подоконник'), ('Postman', 'Почтальон', 'a house in the rain', 'дом под дождём'), ('Same as 12', 'Тот же, что 12', 'the same house', 'тот же дом')]):
    if _en:
        t(f'ledger.{M}.deep.who.{_i}', _en, _ru)
    t(f'ledger.{M}.deep.what.{_i}', _wen, _wru)

# ---- signs
t(f'sign.{M}.deep.office', 'Tethers', 'Привязи'); t(f'sign.{M}.deep.office2', 'open at night', 'по ночам'); t(f'sign.{M}.deep.tether', '\u2116 %s', '\u2116 %s')

# ---- what the game says
for _k, _en, _ru in [
        ('gift.3', 'Forest of Anchors completed. In dreams you are now knocked back half as far. Maximum memory: %s', 'Лес якорей пройден. Во снах вас теперь отталкивают вдвое слабее. Максимум памяти: %s'),
        ('gift.4', "Silence completed. In dreams nightmares can't hear you sneak. Maximum memory: %s", 'Безмолвие пройдено. Во снах кошмары не слышат, как вы крадётесь. Максимум памяти: %s')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)
for _k, _en, _ru in [('deep_ferry.after.2', "Plant grass on the whale's ribs", 'Посадите траву на рёбрах кита'), ('deep_ferry.after.3', "Return the Ferrywoman's dream", 'Верните Паромщице сон'), ('deep_ferry.after_part', 'Required: %s', 'Сначала: %s')]:
    t(f'screen.{M}.{_k}', _en, _ru)
for _k, _en, _ru, _ten, _tru in [
        ('hull_3', 'Hull for 900 m', 'Корпус на 900 м', 'Maximum depth: 900 blocks', 'Предельная глубина: 900 блоков'),
        ('harpoon', 'Harpoon', 'Гарпун', 'Holds large creatures for 10 seconds and pulls in small ones and dreams, range 32 blocks. The attack key fires it and lets go',
         'Держит крупных существ 10 секунд, лёгких и сны тянет к колоколу, дальность 32 блока. Выстрел и отпускание: клавиша атаки'),
        ('sonar', 'Echo Sounder', 'Эхолот', 'Shows outlines of creatures and finds within 48 blocks on the glass, every 4 seconds', 'Раз в 4 секунды показывает на стекле силуэты существ и находок на расстоянии до 48 блоков')]:
    t(f'part.{M}.deep.{_k}', _en, _ru); t(f'part.{M}.deep.{_k}.tip', _ten, _tru)

# ================================================================ the Silence
for _k, _en, _ru in [
        ('lure', "Angler's Light", 'Огонёк удильщика'), ('silence_bottle', 'Bottle of Silence', 'Бутылка тишины'), ('sounder', 'Hand Sounder', 'Ручной эхолот'), ('goldfish_bowl', 'Goldfish Bowl', 'Банка с золотой рыбкой'),
        ('angler_spawn_egg', 'Angler Spawn Egg', 'Яйцо призыва удильщика')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [('angler', 'Angler', 'Удильщик'), ('passing', 'Passing One', 'Проплывающий'), ('goldfish', 'Goldfish', 'Золотая рыбка'), ('spark', 'Spark', 'Искра'), ('silence', 'Bottle of Silence', 'Бутылка тишины')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)
# what she says, word for word, every time
for _k, _en, _ru in [
        ('hello', 'Hello! Is this your first time here?', 'Здравствуйте! Вы у нас впервые?'),
        ('called', "Someone rang for you. I don't remember who.", 'Вам звонили. Не помню кто.'),
        ('sold', 'Thank you! What for?', 'Спасибо! А за что?'),
        ('free', 'Is that yours? Take it, take it.', 'Это ваше? Забирайте, забирайте.')]:
    t(f'goldfish.{M}.deep.{_k}', _en, _ru)

# ================================================================ what things remember
t(f'block.{M}.deep_pearl_table', 'Pearl Table', 'Жемчужный стол')
for _k, _en, _ru in [
        ('wake', 'Wake', 'Разбудить'), ('sleep', 'Put to sleep', 'Усыпить'), ('sure', 'Are you sure?', 'Точно?'),
        ('empty', 'Place an item and %s memory pearls', 'Положите вещь и %s жемчужины памяти'),
        ('strange', 'You did not wake this item', 'Эту вещь разбудили не вы'),
        ('most', '%s items are already awake. Put one of them to sleep', 'Разбужено уже %s вещи. Усыпите одну из них'),
        ('below', 'Works only on the ocean floor, in a dry place', 'Работает только на дне океана, в сухом месте'),
        ('pearls', '%s memory pearls are needed', 'Нужны жемчужины памяти: %s'),
        ('ready', 'The item can be woken', 'Вещь можно разбудить'),
        ('awake', 'Awake: %s/%s', 'Разбужено: %s/%s'),
        ('one', 'Lived %s, memories: %s', 'Прожито %s, воспоминаний: %s'),
        ('nothing', 'It has lived enough, but there is nothing to choose from yet', 'Прожитого хватает, но выбирать пока не из чего'),
        ('lives', 'The first memory comes at %s', 'Первое воспоминание: когда прожито %s')]:
    t(f'screen.{M}.deep_pearl.{_k}', _en, _ru)
# (name, what it does, what it comes of with its count)
for _k, _en, _ru, _ten, _tru in [
        ('undead', 'Of the Dead', 'О мёртвых', 'Damage to undead +%s%%', 'Урон нежити +%s%%'),
        ('crawlers', 'Of Cobwebs', 'О паутине', 'Damage to arthropods +%s%%', 'Урон членистоногим +%s%%'),
        ('raiders', 'Of Raids', 'О набегах', 'Damage to raiders +%s%%', 'Урон участникам набегов +%s%%'),
        ('fuse', 'Of Hissing', 'О шипении', "A hit puts out a creeper's fuse", 'Удар гасит крипера'),
        ('brink', 'Of the Brink', 'О самом краю', 'Damage +%s%% at 3 hearts or fewer', 'Урон +%s%%, когда осталось 3 сердца или меньше'),
        ('first', 'Of the First Blow', 'О первом ударе', 'Damage +%s%% to those not yet hurt', 'Урон +%s%% тем, кто ещё не ранен'),
        ('crowd', 'Of the Crowd', 'О толпе', 'Damage +%s%% per foe within 6 blocks, up to four', 'Урон +%s%% за врага в 6 блоках, до четырёх'),
        ('night', 'Of the Night', 'О ночи', 'Damage +%s%% at night', 'Урон +%s%% ночью'),
        ('nightmares', 'Of Nightmares', 'О кошмарах', 'Damage to monsters in dreams +%s%%, except bosses', 'Урон чудовищам во сне +%s%%, кроме боссов'),
        ('herd', 'Of the Herd', 'О стаде', 'Animals drop one more item', 'С животных падает на предмет больше'),
        ('grove', 'Of the Forest', 'О лесе', 'Cuts logs %s%% faster', 'Рубит брёвна на %s%% быстрее'),
        ('stump', 'Of the Stump', 'О пне', 'Plants a sapling where a tree stood', 'Сажает саженец там, где стояло дерево'),
        ('depth', 'Of the Depth', 'О глубине', 'Digs %s%% faster below height 0', 'Ниже высоты 0 копает на %s%% быстрее'),
        ('vein', 'Of the Vein', 'О жиле', 'Ores give %s%% more experience', 'Из руды на %s%% больше опыта'),
        ('obsidian', 'Of Obsidian', 'Об обсидиане', 'Digs obsidian %s%% faster', 'Копает обсидиан на %s%% быстрее'),
        ('dark', 'Of the Dark', 'О темноте', 'Digs %s%% faster in complete darkness', 'В полной темноте копает на %s%% быстрее'),
        ('lava', 'Of Lava', 'О лаве', 'Fire damage -%s%% while in hand', 'Урон от огня -%s%%, пока в руке'),
        ('shore', 'Of the Shore', 'О береге', 'Digs sand, gravel and clay %s%% faster', 'Песок, гравий и глину копает на %s%% быстрее'),
        ('path', 'Of the Path', 'О тропе', 'While in hand you walk %s%% faster on paths', 'Пока в руке, по тропинкам вы идёте на %s%% быстрее'),
        ('hoard', 'Of the Hoard', 'О кладе', 'One dug block in %s holds a find', 'В одном блоке из %s есть находка'),
        ('harvest', 'Of the Harvest', 'Об урожае', 'Sows ripe crops again', 'Спелый урожай сеет заново'),
        ('downpour', 'Of the Downpour', 'О ливне', 'Soil it tills is wet at once', 'Вспаханная ею земля сразу влажная'),
        ('field', 'Of the Field', 'О поле', "You don't trample farmland while it is in the hotbar", 'Вы не топчете грядки, пока она на панели'),
        ('misses', 'Of Misses', 'О промахах', 'Arrows that hit no one come back', 'Стрела, пролетевшая мимо, возвращается'),
        ('far', 'Of the Distance', 'О дали', 'Damage +%s%% from 20 blocks or more', 'Урон +%s%% с 20 блоков и дальше'),
        ('wings', 'Of Wings', 'О крыльях', 'Damage +%s%% to those in the air', 'Урон +%s%% тем, кто в воздухе'),
        ('haste', 'Of Haste', 'О спешке', 'Draws %s%% faster', 'Натягивается на %s%% быстрее'),
        ('storm', 'Of the Storm', 'О грозе', 'Damage +%s%% in rain and thunder', 'Урон +%s%% в дождь и в грозу'),
        ('tide', 'Of the Tide', 'О приливе', 'While in hand you swim %s%% faster', 'Пока в руке, вы плывёте на %s%% быстрее'),
        ('blast', 'Of Thunder', 'О грохоте', 'Blocked explosions do not knock you back', 'Взрыв за щитом не отбрасывает'),
        ('ricochet', 'Of Arrows', 'О стрелах', 'One blocked arrow in %s flies back', 'Одна отражённая стрела из %s летит обратно'),
        ('answer', 'Of the Answer', 'О сдаче', 'Damage +%s%% for 2 seconds after a block', 'После блока урон +%s%% на 2 секунды'),
        ('hold', 'Of the Axe', 'О топоре', 'Knocked aside by an axe, it is back in %s seconds', 'Выбитый топором, снова готов через %s с'),
        ('grudge', 'Of a Grudge', 'Об обиде', 'Damage -%s%% from those who hit most often', 'Урон -%s%% от тех, кто бил чаще всех'),
        ('gaze', 'Of the Gaze', 'О взгляде', "Endermen don't mind your look", 'Эндермены не злятся на ваш взгляд'),
        ('whistle', 'Of Whistling', 'О свисте', 'Damage from projectiles -%s%%', 'Урон от снарядов -%s%%'),
        ('breath', 'Of Deep Water', 'О глубокой воде', 'Air lasts %s%% longer under water', 'Воздуха под водой хватает на %s%% дольше'),
        ('fear', 'Of Fear', 'О страхе', 'Damage -%s%% at 3 hearts or fewer', 'Урон -%s%%, когда осталось 3 сердца или меньше'),
        ('fire', 'Of the Blaze', 'О пожаре', 'Fire on you goes out twice as fast', 'Огонь на вас гаснет вдвое быстрее'),
        ('poison', 'Of Poison', 'О яде', 'Poison takes half as much', 'Яд отнимает вдвое меньше'),
        ('road', 'Of the Road', 'О дороге', 'Sprinting costs %s%% less hunger', 'Бег тратит на %s%% меньше сытости'),
        ('ladder', 'Of Ladders', 'О лестницах', 'You climb %s%% faster', 'Вы взбираетесь на %s%% быстрее'),
        ('saddle', 'Of the Saddle', 'О седле', 'Damage -%s%% while riding', 'Верхом урон -%s%%'),
        ('current', 'Of the Current', 'О течении', 'You swim %s%% faster', 'Вы плывёте на %s%% быстрее'),
        ('falls', 'Of Falls', 'О падениях', 'The first %s blocks of a fall do no harm', 'Первые %s блоков падения без урона'),
        ('sands', 'Of the Sands', 'О песках', 'You walk %s%% faster on sand, soul sand does not slow you', 'По песку вы идёте на %s%% быстрее, песок душ не держит'),
        ('ice', 'Of Ice', 'О льде', 'Ice is not slippery', 'Лёд не скользит'),
        ('embers', 'Of Embers', 'Об углях', 'Magma does not burn', 'Магма не обжигает'),
        ('wind', 'Of the Wind', 'О ветре', 'Wears out half as fast', 'Изнашивается вдвое медленнее'),
        ('wall', 'Of the Wall', 'О стене', 'Damage from crashing in flight -%s%%', 'Урон от столкновений в полёте -%s%%'),
        ('wingbeat', 'Of the Wingbeat', 'О взмахе', 'Jumping in flight pushes you on, once in %s seconds', 'Прыжок в полёте толкает вперёд, раз в %s с'),
        ('moon', 'Of the Moon', 'О луне', 'Fish bite twice as fast at full moon', 'В полнолуние клюёт вдвое быстрее'),
        ('rain', 'Of the Rain', 'О дожде', 'Luck +%s when fishing in the rain', 'Удача +%s при ловле в дождь'),
        ('junk', 'Of Junk', 'О хламе', 'Never catches junk', 'Хлам не ловится'),
        ('hand', 'Of the Hand', 'О руке', 'Wears out half as fast', 'Изнашивается вдвое медленнее'),
        ('rest', 'Of Pauses', 'О паузах', 'Cooldown %s%% shorter', 'Перезарядка на %s%% короче'),
        ('home', 'Of Home', 'О доме', 'Near your bed it mends 1 durability in %s seconds', 'У вашей кровати чинится: 1 прочность за %s с'),
        ('anvil', 'Of the Anvil', 'О наковальне', 'An anvil asks half the levels', 'Наковальня просит вдвое меньше уровней')]:
    t(f'memory.{M}.deep.{_k}', _en, _ru); t(f'memory.{M}.deep.{_k}.tip', _ten, _tru)
for _k, _en, _ru in [
        ('undead', 'Undead: %s', 'Нежить: %s'), ('crawlers', 'Arthropods: %s', 'Пауки: %s'), ('raiders', 'Raiders: %s', 'Из набегов: %s'), ('creepers', 'Creepers: %s', 'Криперы: %s'), ('brink', 'On the brink: %s', 'На грани: %s'),
        ('first', 'First blows: %s', 'Начато боёв: %s'), ('crowd', 'In a crowd: %s', 'В толпе: %s'), ('night', 'At night: %s', 'Ночью: %s'), ('nightmares', 'In dreams: %s', 'Во сне: %s'), ('herd', 'Livestock: %s', 'Скот: %s'),
        ('logs', 'Logs: %s', 'Брёвна: %s'), ('stumps', 'Trees: %s', 'Деревья: %s'), ('depth', 'Below 0: %s', 'Ниже нуля: %s'), ('ores', 'Ores: %s', 'Руда: %s'), ('obsidian', 'Obsidian: %s', 'Обсидиан: %s'), ('dark', 'In the dark: %s', 'В темноте: %s'),
        ('lava', 'Near lava: %s', 'У лавы: %s'), ('shore', 'Sand: %s', 'Песок: %s'), ('paths', 'Paths: %s', 'Тропинки: %s'), ('dug', 'Dug: %s', 'Выкопано: %s'), ('harvest', 'Harvest: %s', 'Урожай: %s'), ('tilled', 'Tilled: %s', 'Грядки: %s'),
        ('misses', 'Misses: %s', 'Промахи: %s'), ('far', 'From afar: %s', 'Издалека: %s'), ('wings', 'In the air: %s', 'На лету: %s'), ('haste', 'In haste: %s', 'Второпях: %s'), ('storm', 'In the rain: %s', 'В дождь: %s'), ('tide', 'In water: %s', 'В воде: %s'),
        ('blasts', 'Explosions: %s', 'Взрывы: %s'), ('arrows', 'Arrows: %s', 'Стрелы: %s'), ('blows', 'Blows: %s', 'Удары: %s'), ('knocked', 'Axes: %s', 'Топоры: %s'), ('hurt', 'Wounds: %s', 'Раны: %s'), ('gazes', 'Gazes: %s', 'Взгляды: %s'),
        ('shot', 'Projectiles: %s', 'Снаряды: %s'), ('under', 'Under water: %s s', 'Под водой: %s с'), ('saved', 'Narrow escapes: %s', 'Чудом живы: %s'), ('burnt', 'On fire: %s s', 'В огне: %s с'), ('poisoned', 'Poisoned: %s s', 'В яду: %s с'),
        ('walked', 'On foot: %s m', 'Пешком: %s м'), ('climbed', 'Climbed: %s m', 'По лестницам: %s м'), ('ridden', 'Riding: %s m', 'Верхом: %s м'), ('swum', 'Swimming: %s m', 'Вплавь: %s м'), ('fallen', 'Fallen: %s m', 'Падения: %s м'),
        ('sands', 'Sand: %s m', 'По песку: %s м'), ('ice', 'Ice: %s m', 'По льду: %s м'), ('embers', 'Magma: %s', 'Магма: %s'), ('flown', 'Flown: %s m', 'В полёте: %s м'), ('crashes', 'Crashes: %s', 'Об стену: %s'), ('rockets', 'Rockets: %s', 'Ракеты: %s'),
        ('moonlit', 'At night: %s', 'Ночью: %s'), ('rained', 'In the rain: %s', 'В дождь: %s'), ('junk', 'Junk: %s', 'Хлам: %s'), ('soaked', 'In the rain: %s', 'В дождь: %s'), ('used', 'Used: %s', 'В деле: %s'), ('home', 'Nights at home: %s', 'Ночей дома: %s'), ('anvil', 'On the anvil: %s', 'На наковальне: %s')]:
    t(f'memory.{M}.deep.count.{_k}', _en, _ru)
t(f'tooltip.{M}.deep_wake.knows', 'Knows: %s', 'Узнаёт: %s'); t(f'tooltip.{M}.deep_wake.line', '%s: %s', '%s: %s'); t(f'tooltip.{M}.deep_wake.awake', 'Awake', 'Разбужено')
for _k, _lines in {
        'behind': [('Behind you', 'За спиной'), ('Turn around', 'Обернись'), ('Look back', 'Сзади')],
        'worn': [("I won't last long", 'Я долго не протяну'), ('Mend me', 'Почини меня'), ('A little more and I break', 'Ещё немного, и сломаюсь')],
        'close': [('We nearly died here', 'Здесь мы чуть не погибли'), ("I don't like this place", 'Не люблю это место'), ('It was bad here', 'Тут было плохо')],
        'great': [('We won here', 'Здесь мы победили'), ('Remember who was here?', 'Помнишь, кто тут был?'), ('That was a fight', 'Вот это был бой')],
        'found': [('There were diamonds here', 'Здесь были алмазы'), ('A good place', 'Хорошее место'), ('We were lucky here', 'Тут нам повезло')],
        'fell': [('This is where we fell', 'Вот тут мы упали'), ("Careful, it's high here", 'Осторожно, тут высоко'), ('It was a long way down', 'Долго же мы летели')]}.items():
    for _i, (_en, _ru) in enumerate(_lines):
        t(f'whisper.{M}.deep.{_k}.{_i}', _en, _ru)
for _k, _en, _ru in [
        ('thing.ready', '%s: a memory can be chosen at a pearl table', '%s: можно выбрать воспоминание на жемчужном столе'),
        ('thing.waits', '%s is waiting for you on the floor of the Twilight', '%s ждёт вас на дне Сумерек'),
        ('thing.washed', '%s: memories washed away, what it lived through remains', '%s: воспоминания смыты, прожитое осталось')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)
# ---- in the mods that show recipes
for _k, _en, _ru in [
        ('deep_goldfish', 'Goldfish', 'Золотая рыбка'), ('deep_goldfish.note', 'In the Silence of the Deep Sleep, at depths from %s to %s', 'В Безмолвии Глубокого сна, на глубине от %s до %s'),
        ('deep_pearl_table.note', 'Wakes things only in the Deep Sleep, in a dry place under water', 'Будит вещи только в Глубоком сне, в сухом месте под водой')]:
    t(f'viewer.{M}.{_k}', _en, _ru)
