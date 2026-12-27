# The words of the fifth stage, fourth part: the workbench, the things for the plane, the rapids, and the things of ripe onirite. Run from gen_data.py after lang5d.py.
for name, en, ru in [('dreamer_workbench', "Dreamer's Workbench", 'Верстак сновидца'), ('hidden_glaze', 'Hidden Thread of Light', 'Скрытый приток'), ('plane_cache', 'Cache of the Plane', 'Тайник плана'),
                     ('moon_bridge', 'Bridge of Moon Thread', 'Мост из лунной нити'), ('waypost', 'Waypost', 'Путевая вешка'), ('rapids_gate', 'Gate of the Rapids', 'Створ порогов'),
                     ('rapids_chest', 'Chest of the Rapids', 'Сундук порогов'), ('memory_pin', 'Memory Fastener', 'Закреп воспоминания'), ('twin_chest', 'Twin Chest', 'Двойной ларец'),
                     ('dream_globe', 'Globe with a Dream', 'Шар со сном')]:
    t(f'block.{M}.{name}', en, ru)
t('item.dreamrift.dream_globe.full', 'A dream is kept in it', 'В нём хранится сон')
item('dreamstone_pickaxe', 'Dreamstone Pickaxe', 'Кирка из дрёмокамня')
item('dreamer_chalk', "Dreamer's Chalk", 'Мел сновидца')
item('interpreter_monocle', "Interpreter's Monocle", 'Монокль толкователя')
item('moon_lantern', 'Moon Lantern', 'Лунный фонарь')
item('moon_spool', 'Spool of Moon Thread', 'Катушка лунной нити')
item('cloud_boots', 'Cloud Boots', 'Облачные сапоги')
item('raft', 'Raft of Sleep Wood', 'Плот из сонного дерева')
item('dreamer_rod', "Dreamer's Rod", 'Удочка сновидца')
item('sleep_fish', 'Sleep Fish', 'Сонная рыба')
item('memory_fastener', 'Memory Fastener', 'Закреп воспоминания')
t('item.dreamrift.setting', 'In an oniric setting', 'В онирической оправе')
t('item.dreamrift.setting.of', 'In an oniric setting: goes into dreams with %s', 'В онирической оправе: ходит в сны с игроком %s')
t('item.dreamrift.moon_compass.to.3', 'Points to the waypost: %s', 'Указывает на вешку: %s')
t('item.dreamrift.memory_shard.twin', 'things from the twin chest', 'вещи из двойного ларца')
for name, en, ru in [('chalk_mark', 'Chalk Mark', 'Метка мелом'), ('dream_bobber', 'Float', 'Поплавок'), ('raft', 'Raft', 'Плот')]:
    t(f'entity.{M}.{name}', en, ru)
t('screen.dreamrift.waypost', 'What is this waypost called?', 'Как назвать эту вешку?')
t('station.dreamrift.workbench.blocked', 'It works only in a dream or on the plane', 'Работает только во сне и на плане')
t('station.dreamrift.workbench.spent', 'It works only in a dream or on the plane', 'Работает только во сне и на плане')

for key, en, ru in [
        ('only_in_dream', 'This is a thing of dreams: it does nothing here', 'Это вещь снов: здесь от неё нет толку'),
        ('plane.no_building', 'Nothing is built on the plane. Only what is made for it stands here', 'На плане не строят. Здесь стоит только то, что для него сделано'),
        ('monocle.not_plane', 'There are no rifts to look at here', 'Здесь нет разломов, на которые можно смотреть'),
        ('monocle.nothing', 'No rift that way', 'В той стороне разлома нет'),
        ('monocle.rift', 'A rift, %2$s blocks off. Behind it sleeps: %1$s', 'Разлом в %2$s блоках. За ним спит: %1$s'),
        ('monocle.look.quiet', 'The dream behind it is quiet', 'Сон за ним спокоен'),
        ('monocle.look.ragged', 'A nightmare walks the dream behind it', 'Во сне за ним ходит кошмар'),
        ('monocle.look.sealed', 'It is sealed with a dream catcher', 'Он запечатан ловцом снов'),
        ('monocle.look.fading', 'It is closing: the sleeper is waking', 'Он закрывается: спящий просыпается'),
        ('spool.no_edge', 'There is no edge ahead to weave from', 'Впереди нет края, от которого можно ткать'),
        ('rod.nothing', 'Nothing on the hook', 'На крючке пусто'),
        ('rod.not_plane', 'There is nothing to catch here: cast onto a stream of the plane', 'Здесь ловить нечего: забрасывай на поток плана'),
        ('rod.no_stream', 'Cast onto a stream, a little way off', 'Забрасывай на поток, чуть поодаль'),
        ('waypost.set', 'Waypost set up: %s', 'Вешка поставлена: %s'),
        ('waypost.known', 'Your compass will find this waypost now: %s', 'Теперь твой компас найдёт эту вешку: %s'),
        ('waypost.not_plane', 'A waypost stands only on the plane', 'Вешку ставят только на плане'),
        ('compass.no_posts', 'You know no wayposts yet', 'Ты пока не знаешь ни одной вешки'),
        ('compass.rifts', 'The compass looks for rifts again', 'Компас снова ищет разломы'),
        ('compass.post', 'The compass turns to the waypost: %s', 'Компас повёрнут к вешке: %s'),
        ('rapids.gate', 'Rapids, %s blocks. Gold: %s. Silver: %s', 'Пороги, %s блоков. Золото: %s. Серебро: %s'),
        ('rapids.best', 'Your best here: %s', 'Твоё лучшее время здесь: %s'),
        ('rapids.no_best', 'You have not run them yet. Set a raft on the stream above the gate', 'Ты их ещё не проходил. Поставь плот на поток выше створа'),
        ('rapids.go', 'The clock is running', 'Время пошло'),
        ('rapids.clock', '%s', '%s'),
        ('rapids.done.1', 'The rapids are run: %s. Bronze', 'Пороги пройдены: %s. Бронза'),
        ('rapids.done.2', 'The rapids are run: %s. Silver', 'Пороги пройдены: %s. Серебро'),
        ('rapids.done.3', 'The rapids are run: %s. Gold', 'Пороги пройдены: %s. Золото'),
        ('rapids.record', 'Your best time yet. The last one was %s', 'Это твоё лучшее время. Прежнее было %s'),
        ('rapids.beaten', 'Someone was at the foot before you: the chest is theirs', 'Кто-то пришёл к финишу раньше: сундук достался ему'),
        ('rapids.paid', 'The chest has paid you for this course tonight already', 'За эти пороги сундук сегодня уже расплатился'),
        ('rapids.chest', 'The chest by the foot gate has something for you', 'В сундуке у нижнего створа для тебя кое-что есть'),
        ('rapids.chest_empty', 'It opens for whoever has just run the rapids well', 'Он открывается тому, кто только что прошёл пороги'),
        ('rapids.lost', 'The run is broken off', 'Заплыв прерван'),
        ('twin.refused', 'The chest will not carry what belongs to dreams alone', 'Ларец не носит то, что принадлежит только снам'),
        ('twin.in_dream', 'A twin chest is set down in the waking world', 'Двойной ларец ставят в яви'),
        ('twin.second', 'Your twin chest already stands somewhere. One dreamer has one', 'Твой двойной ларец уже где-то стоит. У сновидца он один'),
        ('twin.rule', 'It is not yours, and it will not open to you', 'Он не твой и тебе не откроется'),
        ('twin.sealed', 'A dream catcher holds it shut', 'Его держит закрытым ловец снов'),
        ('fastener.done', 'This place is fastened into your dream', 'Это место закреплено в твоём сне'),
        ('fastener.not_own', 'It holds only in your own dream', 'Он держится только в твоём личном сне'),
        ('fastener.no_place', 'Stand on an island of a place you live in', 'Встань на остров места, в котором ты бываешь'),
        ('fastener.already', 'This place is fastened already', 'Это место уже закреплено'),
        ('fastener.out', 'The place is let go', 'Место отпущено'),
        ('globe.taken', 'The globe has taken in the dream around you', 'Шар запомнил сон вокруг тебя'),
        ('globe.empty', 'There is nothing here to take in', 'Здесь нечего запоминать'),
        ('order.fish', 'Bring a sleep fish', 'Принеси сонную рыбу')]:
    t('message.dreamrift.' + key, en, ru)

t('sonnik.dreamrift.rapids.note', 'Best time: %s. Runs: %s', 'Лучшее время: %s. Заплывов: %s')
t('sonnik.dreamrift.fishing.note', 'Caught: %s', 'Поймано: %s')

for key, en, ru in [
        ('block.dreamer_workbench.work', 'Workbench taps', 'Стучит верстак'), ('item.dreamer_chalk.draw', 'Chalk scrapes', 'Скрипит мел'),
        ('item.interpreter_monocle.look', 'Monocle clicks', 'Щёлкает монокль'), ('item.moon_lantern.reveal', 'Something shows in the light', 'Что-то проступает в свете'),
        ('item.moon_spool.weave', 'A bridge is woven', 'Ткётся мост'), ('item.dreamer_rod.cast', 'Line is cast', 'Заброшена удочка'), ('item.dreamer_rod.bite', 'Float rings', 'Звякает поплавок'),
        ('item.dreamer_rod.catch', 'Something is reeled in', 'Что-то выловлено'), ('block.plane_cache.open', 'Cache opens', 'Открывается тайник'),
        ('block.waypost.set', 'Waypost is set up', 'Поставлена вешка'), ('dream.rapids_start', 'Rapids begin', 'Начались пороги'), ('dream.rapids_finish', 'Rapids are run', 'Пороги пройдены'),
        ('block.twin_chest.open', 'Twin chest opens', 'Открывается двойной ларец'), ('item.memory_fastener.set', 'Memory is fastened', 'Воспоминание закреплено'),
        ('item.dream_globe.capture', 'Globe takes in a dream', 'Шар вбирает сон')]:
    t(f'subtitles.{M}.{key}', en, ru)
