# The words of the fifth stage, fourth part: the workbench, the things for the plane, the rapids, and the things of ripe onirite. Run from gen_data.py after lang5d.py.
for name, en, ru in [('dreamer_workbench', "Dreamer's Workbench", 'Верстак сновидца'), ('hidden_glaze', 'Hidden Thread of Light', 'Скрытый приток'), ('plane_cache', 'Cache of the Plane', 'Тайник плана'),
                     ('moon_bridge', 'Bridge of Moon Thread', 'Мост из лунной нити'), ('waypost', 'Waypost', 'Путевая вешка'), ('rapids_gate', 'Gate of the Rapids', 'Створ порогов'),
                     ('rapids_chest', 'Chest of the Rapids', 'Сундук порогов'), ('memory_pin', 'Memory Fastener', 'Закреп воспоминания'), ('twin_chest', 'Twin Chest', 'Двойной ларец'),
                     ('dream_globe', 'Globe with a Dream', 'Шар со сном')]:
    t(f'block.{M}.{name}', en, ru)
t(f'block.{M}.dreamer_workbench.hint', 'Works only in a dream or on the plane. Makes the things for the plane out of what the plane gives.',
  'Работает только во сне и на плане. Делает вещи для плана из того, что даёт сам план.')
t(f'block.{M}.waypost.hint', 'Set up on a stream or an island of the plane, and given a name. Whoever touches it finds it on their moon compass.',
  'Ставится на потоке или острове плана и получает имя. Кто коснулся вешки, находит её на своём лунном компасе.')
t(f'block.{M}.twin_chest.hint', 'Set down in the waking world; its twin stands in your own dream. Nine places, the same in both. Dreams themselves it will not carry.',
  'Ставится в яви, а двойник появляется в твоём личном сне. Девять мест, общих для обоих. Сами грёзы ларец не носит.')
t(f'block.{M}.dream_globe.hint', 'Use it in your dream to take in the piece of it around you. Set down in the waking world, it shows that piece small.',
  'Примени во сне, и шар запомнит кусок сна вокруг тебя. Поставленный в яви, он показывает этот кусок миниатюрой.')
t('item.dreamrift.dream_globe.full', 'A dream is kept in it', 'В нём хранится сон')
t('item.dreamrift.dream_globe.empty', 'Empty', 'Пуст')
item('dreamstone_pickaxe', 'Dreamstone Pickaxe', 'Кирка из дрёмокамня', 'Made in a dream and stays in dreams. Onirite gives way to it sooner than to bare hands.',
     'Сделана во сне и остаётся во снах. Онирит поддаётся ей быстрее, чем голым рукам.')
item('dreamer_chalk', "Dreamer's Chalk", 'Мел сновидца', 'Draws an arrow of light on the ground. Only you and those you share dreams with see it. Crouch to rub one out.',
     'Рисует на земле светящуюся стрелку. Её видишь ты и те, с кем ты делишь сны. Присев, стираешь метку.')
item('interpreter_monocle', "Interpreter's Monocle", 'Монокль толкователя', 'On the plane, look towards a rift and use it: whose it is, whether it is sealed, whether the dream is quiet.',
     'На плане посмотри в сторону разлома и примени: чей он, запечатан ли и спокоен ли сон за ним.')
item('moon_lantern', 'Moon Lantern', 'Лунный фонарь', 'Held on the plane, it shows hidden threads of light and the caches they lead to.', 'В руке на плане показывает скрытые притоки и тайники, к которым они ведут.')
item('moon_spool', 'Spool of Moon Thread', 'Катушка лунной нити', 'At an edge, weaves a bridge straight ahead over the void, sixteen blocks at most. It melts in five minutes.',
     'У края ткёт мост прямо вперёд через пустоту, до шестнадцати блоков. Через пять минут мост тает.')
item('cloud_boots', 'Cloud Boots', 'Облачные сапоги', 'The streams do not carry you off, and cloud wool bears you up. Crouch to sink through it.',
     'Течение тебя не сносит, а облачная вата держит. Присядь, чтобы провалиться сквозь неё.')
item('raft', 'Raft of Sleep Wood', 'Плот из сонного дерева', 'Set it on a stream of the plane. The stream carries it; the rapids are run on it.', 'Ставится на поток плана. Поток несёт его сам; на нём проходят пороги.')
item('dreamer_rod', "Dreamer's Rod", 'Удочка сновидца', 'Cast onto a stream of the plane. When the float dips and rings, reel in at once.', 'Забрасывается на поток плана. Когда поплавок нырнёт и звякнет, сразу подсекай.')
item('sleep_fish', 'Sleep Fish', 'Сонная рыба', 'The still makes the essence of a fish’s dream of it. The Sandman asks for one now and then.', 'Перегонный куб делает из неё эссенцию рыбьего сна. Иногда её просит Песочник.')
item('memory_fastener', 'Memory Fastener', 'Закреп воспоминания', 'Use it standing on an island of your own dream: that place will not fade from it, even if you stop going there.',
     'Примени, стоя на острове своего сна: это место не угаснет, даже если ты перестанешь там бывать.')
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

entry('workbench', "The dreamer's workbench", 'Верстак сновидца',
      'Two planks of sleep wood and two dreams, put together in the hand. It works only in a dream or on the plane, and makes what the plane asks for out of the plane itself. What is made on it stays in dreams.',
      'Две доски сонного дерева и две грёзы, собранные в руках. Работает только во сне и на плане и делает нужное плану из самого плана. Сделанное на нём остаётся во снах.')
entry('building', 'Nothing is built here', 'Здесь не строят',
      'One builds in one’s own dream. On the plane only the things made for it can be set down: a workbench, a waypost. A bridge is woven, not built. What the plane grew itself can be broken.',
      'Строят в своём сне. На плане ставится только сделанное для него: верстак, вешка. Мост не строят, а ткут. То, что план вырастил сам, ломать можно.')
entry('chalk', "The dreamer's chalk", 'Мел сновидца',
      'Dreamstone and dreams on the workbench. It draws an arrow of light where you point, turned the way you face. You see it, and those who share dreams with you. A mark lasts a day and a night.',
      'Дрёмокамень и грёзы на верстаке. Рисует светящуюся стрелку там, куда укажешь, в ту сторону, куда ты смотришь. Её видишь ты и те, кто делит с тобой сны. Метка живёт сутки.')
entry('monocle', "The interpreter's monocle", 'Монокль толкователя',
      'Moon glass and dreams. Look towards a rift from far off and use it: it tells whose dream lies behind, whether a dream catcher seals it, and whether a nightmare walks there.',
      'Лунное стекло и грёзы. Посмотри издали в сторону разлома и примени: он скажет, чей сон за ним, запечатан ли он ловцом и ходит ли там кошмар.')
entry('moon_lantern', 'The moon lantern', 'Лунный фонарь',
      'Moon glass and sleep wood. Some islands have a thread of light leading off them that is not there until this lantern shines on it. At its end, in the stone, a cache. The thread goes ten seconds after the light.',
      'Лунное стекло и сонное дерево. От некоторых островов отходит приток, которого нет, пока на него не упал свет фонаря. В конце, в камне, тайник. Приток гаснет через десять секунд после света.')
entry('spool', 'Moon thread', 'Лунная нить',
      'Cloud wool and dreams. Stand at an edge and use the spool: a bridge a block wide is woven straight ahead, up to sixteen blocks or until it meets something. It melts in five minutes. A spool has eight bridges in it.',
      'Облачная вата и грёзы. Встань у края и примени катушку: вперёд соткётся мост в один блок, до шестнадцати блоков или до препятствия. Через пять минут он тает. В катушке восемь мостов.')
entry('boots', 'Cloud boots', 'Облачные сапоги',
      'Cloud wool and sleep wood. In them the streams do not carry you, so you can stand and look. Cloud wool holds you up like ground; crouch and you go through it as before.',
      'Облачная вата и сонное дерево. В них поток не сносит, и можно стоять и смотреть. Облачная вата держит как земля; присядешь и провалишься, как раньше.')
entry('waypost', 'Wayposts', 'Путевые вешки',
      'A post with a name, set up on a stream or an island; crouch and touch yours to rename it. Crouch and use the moon compass to turn it from one waypost to the next. A friend who touches the post finds it on theirs too.',
      'Столб с именем на потоке или острове; присев, коснись своей, чтобы переименовать. Присев, примени лунный компас, и он повернётся к следующей вешке. Друг, коснувшись вешки, найдёт её и на своём.')
entry('raft', 'The raft', 'Плот',
      'Four logs of sleep wood and cloud wool. Set on a stream, it goes where the stream goes and faster if you row. Off the streams it drags like a boat on dry land. Where a stream steps up a block, it rides up the step.',
      'Четыре бревна сонного дерева и облачная вата. На потоке идёт туда, куда поток, а на вёслах быстрее. Вне потока волочится, как лодка по суше. Где поток поднимается на блок, плот въезжает на ступень.')
entry('rapids', 'The rapids', 'Пороги',
      'Here and there a stream has stones standing in it, and a gate at each end. Ride a raft through the upper gate and the clock starts; at the lower it stops. The chest there pays once a night. Of those who run together, it pays the first.',
      'Кое-где в потоке стоят камни, а по концам створы. Пройди на плоту верхний створ, и время пойдёт; у нижнего оно остановится. Сундук там платит раз за ночь. Из тех, кто шёл вместе, платит первому.')
t('sonnik.dreamrift.rapids.note', 'Best time: %s. Runs: %s', 'Лучшее время: %s. Заплывов: %s')
entry('fishing', 'Fishing the streams', 'Ловля на потоке',
      'The rod is made on the workbench. Cast onto a stream and wait. The float dips and rings: reel in then, not sooner and not later. Mostly sleep fish; sometimes someone’s lost dreams, a page, a scrap of a rare dream.',
      'Удочку делают на верстаке. Забрось на поток и жди. Поплавок нырнёт и звякнет: подсекай сразу, не раньше и не позже. Чаще сонная рыба; бывают чужие грёзы, страница, обрывок редкого сна.')
t('sonnik.dreamrift.fishing.note', 'Caught: %s', 'Поймано: %s')
entry('twin_chest', 'The twin chest', 'Двойной ларец',
      'A chest, four ripe onirite, dreams. Set down in the waking world; its twin stands by your bed in your own dream. Nine places, shared. This is how the blocks of the plane reach the waking world. Break the waking one and all falls out.',
      'Сундук, четыре зрелых онирита, грёзы. Ставится в яви; двойник стоит у кровати в твоём сне. Девять общих мест. Так блоки плана попадают в явь. Сломают ларец в яви, и всё выпадет.')
entry('setting', 'The oniric setting', 'Онирическая оправа',
      'On a smithing table, with no template: a tool, a weapon or a piece of armour, and ripe onirite. The thing in a setting goes into dreams with you and back. You have one setting: a second thing puts the first out.',
      'На кузнечном столе, без шаблона: инструмент, оружие или часть брони и зрелый онирит. Вещь в оправе ходит с тобой в сны и обратно. Оправа у тебя одна: вторая вещь вытесняет первую.')
entry('fastener', 'The memory fastener', 'Закреп воспоминания',
      'Ripe onirite and dreams. Used on an island of your own dream, it holds that place there even if you no longer go to it in the waking world. Pull the head out and the place is let go.',
      'Зрелый онирит и грёзы. Применённый на острове своего сна, держит это место там, даже если в яви ты туда больше не ходишь. Выдерни головку, и место отпущено.')
entry('globe', 'A globe with a dream', 'Шар со сном',
      'Glass, ripe onirite, dreams. Carry it into your dream and use it: it takes in five blocks each way around you. Set down in the waking world, it shows that piece of dream small, turning under the glass.',
      'Стекло, зрелый онирит, грёзы. Возьми его в сон и примени: он запомнит по пять блоков в каждую сторону. Поставленный в яви, показывает этот кусок сна миниатюрой под стеклом.')

for key, en, ru in [
        ('block.dreamer_workbench.work', 'Workbench taps', 'Стучит верстак'), ('item.dreamer_chalk.draw', 'Chalk scrapes', 'Скрипит мел'),
        ('item.interpreter_monocle.look', 'Monocle clicks', 'Щёлкает монокль'), ('item.moon_lantern.reveal', 'Something shows in the light', 'Что-то проступает в свете'),
        ('item.moon_spool.weave', 'A bridge is woven', 'Ткётся мост'), ('item.dreamer_rod.cast', 'Line is cast', 'Заброшена удочка'), ('item.dreamer_rod.bite', 'Float rings', 'Звякает поплавок'),
        ('item.dreamer_rod.catch', 'Something is reeled in', 'Что-то выловлено'), ('block.plane_cache.open', 'Cache opens', 'Открывается тайник'),
        ('block.waypost.set', 'Waypost is set up', 'Поставлена вешка'), ('dream.rapids_start', 'Rapids begin', 'Начались пороги'), ('dream.rapids_finish', 'Rapids are run', 'Пороги пройдены'),
        ('block.twin_chest.open', 'Twin chest opens', 'Открывается двойной ларец'), ('item.memory_fastener.set', 'Memory is fastened', 'Воспоминание закреплено'),
        ('item.dream_globe.capture', 'Globe takes in a dream', 'Шар вбирает сон')]:
    t(f'subtitles.{M}.{key}', en, ru)
