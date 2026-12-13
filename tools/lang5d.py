# The words of the fifth stage, third part: the dreams of players. Run from gen_data.py after lang5c.py.
for name, en, ru in [('dream_catcher', 'Dream Catcher', 'Ловец снов'), ('rag_guardian', 'Rag Guardian', 'Тряпичный страж'), ('watch_mirror', 'Watching Mirror', 'Дозорное зеркало'),
                     ('dream_mail', 'Post of Dreams', 'Сонная почта')]:
    t(f'block.{M}.{name}', en, ru)
t(f'block.{M}.dream_catcher.hint', 'By the bed: seals your rift on the plane. Only one with your key comes in that way.', 'У кровати: запечатывает твой разлом на плане. Этим путём войдёт только тот, у кого твой ключ.')
t(f'block.{M}.rag_guardian.hint', 'By the bed: in your dream it walks at the heels of whoever came unasked, ringing.', 'У кровати: в твоём сне ходит по пятам за незваным гостем и звенит.')
t(f'block.{M}.watch_mirror.hint', 'On a wall: from your own dream you see the room where it hangs. Three at most.', 'На стене: из своего сна видно комнату, где оно висит. Не больше трёх.')
t(f'block.{M}.dream_mail.hint', 'A written book dropped in goes to the player its title names. They find it in their next dream.', 'Опущенная подписанная книга уходит игроку, чьё имя стоит в названии. Он найдёт её в следующем сне.')
item('dream_key', 'Key to a Dream', 'Ключ от сна', 'Turn it once to make it yours, then give it to a friend: your dream is open to them, sealed or not.',
     'Поверни один раз, чтобы он стал твоим, и отдай другу: твой сон для него открыт, запечатан он или нет.')
t('item.dreamrift.dream_key.of', 'Key to the Dream of %s', 'Ключ от сна: %s')
item('dreamer_amulet', "Dreamer's Amulet", 'Амулет сновидца', 'Carried: you learn the name of whoever looks out of your eyes from a dream.', 'При себе: узнаёшь имя того, кто смотрит твоими глазами из сна.')
item('sleep_thread', 'Thread of Sleep', 'Нить сна', "Use inside a player's dream to tie it to them. For three days you can look out of their eyes with the viewing mirror.",
     'Примени во сне игрока, чтобы привязать к нему. Три дня можно смотреть его глазами через смотровое зеркало.')
item('viewing_mirror', 'Viewing Mirror', 'Смотровое зеркало', 'On the plane: shows the waking world under your feet. Crouching: looks out of the eyes of the one your thread is tied to.',
     'На плане: показывает явь под ногами. Присев: смотрит глазами того, к кому привязана нить.')
item('moon_compass', 'Moon Compass', 'Лунный компас', 'On the plane its needle turns to the one your thread is tied to, or to the nearest rift.', 'На плане стрелка указывает на того, к кому привязана нить, или на ближайший разлом.')
t('item.dreamrift.moon_compass.to.1', 'Points to the nearest rift', 'Указывает на ближайший разлом')
t('item.dreamrift.moon_compass.to.2', 'Points to the one the thread is tied to', 'Указывает на того, к кому привязана нить')
t('item.dreamrift.memory_shard', 'Shard of Memory', 'Осколок воспоминания')
t('item.dreamrift.memory_shard.hint', 'Use to read it.', 'Примени, чтобы прочесть.')
t('item.dreamrift.memory_shard.named', 'Shard of Memory: %s (%s)', 'Осколок воспоминания: %s (%s)')
for kind, en, ru, says_en, says_ru in [
        ('bed', 'the bed', 'кровать', '%s sleeps here:', '%s спит здесь:'), ('death', 'the last death', 'последняя смерть', '%s died here last:', '%s в последний раз погиб здесь:'),
        ('chest', 'a chest', 'сундук', 'A chest of %s stands here:', 'Сундук игрока %s стоит здесь:'), ('kills', 'the killed', 'убитые', '%s has killed, the latest first:', '%s убил, последние первыми:')]:
    t(f'item.dreamrift.memory_shard.{kind}', en, ru)
    t(f'item.dreamrift.memory_shard.{kind}.says', says_en, says_ru)
t('item.dreamrift.memory_shard.at', '%s %s %s, %s', '%s %s %s, %s')
t('item.dreamrift.memory_shard.empty', '  it was empty', '  в нём было пусто')
for name, en, ru in [('memory_shard', 'Shard of Memory', 'Осколок воспоминания'), ('echo', 'Echo', 'Отголосок'), ('rag_guardian', 'Rag Guardian', 'Тряпичный страж')]:
    t(f'entity.{M}.{name}', en, ru)

t('command.dreamrift.mode.is', 'The dreams of players are open to one another in the way: %s', 'Сны игроков открыты друг другу по режиму: %s')
t('command.dreamrift.mode.set', 'The way of the server is now: %s', 'Режим сервера теперь: %s')
t('command.dreamrift.mode.peaceful', 'peaceful', 'мирный')
t('command.dreamrift.mode.neighbourly', 'neighbourly', 'соседский')
t('command.dreamrift.mode.war', 'war', 'военный')
for key, en, ru in [
        ('enter.no_dream', 'There is no dream of theirs to go into', 'У него сейчас нет своего сна, в который можно войти'),
        ('enter.no_headboard', 'You have never slept under a headboard: dreams are closed to you', 'Ты ещё не спал с изголовьем: сны для тебя закрыты'),
        ('enter.weary', 'You are too broken to sleep', 'Ты слишком разбит, чтобы уснуть'),
        ('enter.not_lucid', 'To go into the dream of a player by their body, uninvited, one must be Lucid', 'Чтобы без спроса войти в сон игрока у его тела, нужно быть Осознанным'),
        ('enter.key', 'On this server one comes into the dream of a player only with their key', 'На этом сервере в сон игрока входят только с его ключом'),
        ('enter.sealed', 'The rift is sealed: a dream catcher hangs by their bed. Only their key opens it', 'Разлом запечатан: у его кровати висит ловец снов. Откроет только его ключ'),
        ('enter.stranger', 'Someone has come into your dream', 'В твой сон кто-то вошёл'),
        ('shard.gone', 'This memory belongs to no one any more', 'Это воспоминание уже ничьё'),
        ('shard.rule', 'On this server such a memory is not to be taken', 'На этом сервере такое воспоминание не взять'),
        ('shard.one', 'One shard from one dream in a night: you have yours', 'Один осколок из одного сна за ночь: свой ты уже взял'),
        ('shard.taken', 'You have taken a shard of the memory of %s', 'Ты взял осколок воспоминания игрока %s'),
        ('shard.missing', 'Something has been taken out of your dream', 'Из твоего сна что-то забрали'),
        ('seed.rule', 'On this server a seed does not take in the dream of a player', 'На этом сервере семя не приживается во сне игрока'),
        ('seed.left', 'The seed is left. Their next dream will be a nightmare', 'Семя оставлено. Его следующий сон будет кошмаром'),
        ('thread.nowhere', "A thread of sleep is tied inside another's dream: a player's, a villager's or a pet's", 'Нить сна привязывают внутри чужого сна: игрока, жителя или питомца'),
        ('thread.wild', 'A thread holds only on a player, a villager or a creature that has an owner', 'Нить держится только на игроке, жителе или существе, у которого есть хозяин'),
        ('gaze.taut', 'The thread draws taut: the one it is tied to is far off. Look again in a moment', 'Нить натягивается: тот, к кому она привязана, далеко. Взгляни ещё раз через мгновение'),
        ('thread.tied', 'The thread is tied to %s. It will hold three days', 'Нить привязана к игроку %s. Продержится три дня'),
        ('key.is', 'This is the key to the dream of %s', 'Это ключ от сна игрока %s'),
        ('key.no_dream', 'You have no dream to make a key to: sleep under a headboard first', 'У тебя ещё нет сна, от которого делать ключ: сначала усни с изголовьем'),
        ('key.made', 'The key is yours now. Give it to whom you trust', 'Теперь это твой ключ. Отдай его тому, кому веришь'),
        ('mirror.plane', 'The viewing mirror shows the waking world only from the plane', 'Смотровое зеркало показывает явь только с плана'),
        ('mirror.hung', 'The mirror hangs. Its reflection will stand in your dream (%s of %s)', 'Зеркало повешено. Его отражение будет стоять в твоём сне (%s из %s)'),
        ('mirror.waking', 'From your own dream you will see this room in its reflection', 'Из своего сна ты увидишь эту комнату в его отражении'),
        ('mirror.gone', 'The mirror this reflected hangs there no longer', 'Зеркала, которое здесь отражалось, там больше нет'),
        ('gaze.rest', 'Your eyes must rest: %s s', 'Глазам нужен отдых: %s с'),
        ('gaze.no_thread', 'No thread of yours is tied to anyone who is here', 'Ни одна твоя нить не привязана к тому, кто сейчас здесь'),
        ('gaze.asleep', 'They are asleep: a sleeper sees nothing of the waking world', 'Он спит: спящий яви не видит'),
        ('gaze.key', 'On this server one looks out of the eyes of a player only with their key', 'На этом сервере глазами игрока смотрят только с его ключом'),
        ('gaze.nothing', 'There is nothing under you to see', 'Под тобой нечего видеть'),
        ('watched.by', '%s is looking out of your eyes', '%s смотрит твоими глазами'),
        ('mail.how', 'Drop in a written and signed book. Its title is the name of the one it is for', 'Опусти сюда подписанную книгу. Её название и есть имя адресата'),
        ('mail.unknown', 'No dreamer by the name of %s is known here, or their post is full', 'Сновидца по имени %s здесь не знают, или его почта полна'),
        ('mail.sent', 'The letter is on its way to %s. They will find it in their next dream', 'Письмо ушло игроку %s. Он найдёт его в следующем сне'),
        ('mail.came', 'Letters have come: %s', 'Пришли письма: %s'),
        ('morning.guest', 'Someone was in your dream this night', 'Этой ночью в твоём сне кто-то был'),
        ('morning.taken', 'Something was taken out of your dream this night', 'Этой ночью из твоего сна что-то забрали'),
        ('morning.taken_what', 'Taken out of your dream: the memory of %s', 'Из твоего сна забрали воспоминание: %s'),
        ('morning.seed', 'Something was left in your dream. The next one will be bad', 'В твоём сне что-то оставили. Следующий будет дурным')]:
    t('message.dreamrift.' + key, en, ru)
t('hud.dreamrift.watched_by', '%s is looking out of your eyes', '%s смотрит твоими глазами')

entry('player_dreams', 'The dreams of players', 'Сны игроков',
      "A sleeping player's dream can be gone into: from the waking world with the spindle on their body, which takes being Lucid if you are not asked, or from the plane through their rift. Inside you are a guest. A friend, one they have agreed with or given their key, shares the dream as an ally. Anyone else is a stranger: the host sees them through walls and is stronger than they are. When the host wakes the dream stands five seconds more, then everyone is put out: who came by the plane to the plane, who came from the waking world into their own body. A player who has never slept under a headboard has no dream and no rift.",
      'В сон спящего игрока можно войти: из яви с веретеном по его телу, для чего без приглашения нужно быть Осознанным, или с плана через его разлом. Внутри ты гость. Друг, с которым он договорился или которому дал ключ, делит сон как союзник. Любой другой — чужак: хозяин видит его сквозь стены и сильнее его. Когда хозяин просыпается, сон стоит ещё пять секунд, потом всех выбрасывает: пришедших с плана на план, пришедших из яви в собственное тело. У игрока, который ни разу не спал с изголовьем, нет ни сна, ни разлома.')
entry('guests', 'Guests in your dream', 'Гости в твоём сне',
      'To every way into your dream there is an answer. A locked room keeps them from your body. A dream catcher by the bed seals your rift on the plane. A night light keeps a seed of nightmare from taking. A rag guardian rings at the heels of a stranger. In your own dream you see whoever came unasked through walls, and you are stronger. And you can always wake: then everyone is out.',
      'На каждый путь в твой сон есть ответ. Запертая комната не пускает к телу. Ловец снов у кровати запечатывает разлом на плане. Ночник не даёт прижиться семени кошмара. Тряпичный страж звенит по пятам за чужаком. В своём сне ты видишь незваного сквозь стены и сильнее его. И ты всегда можешь проснуться: тогда всех выбросит.')
entry('shards', 'Shards of memory', 'Осколки воспоминаний',
      "In a player's dream lie shards of their memory, each in its place: where the bed is, where they died last, what lies in the chest they opened last, whom they have killed. They shine and ring. The owner only looks at them. A guest may carry one off, one from one dream in a night, and read it in the waking world. In the morning the host learns that something was taken, as far as the server lets it be known.",
      'Во сне игрока лежат осколки его памяти, каждый на своём месте: где кровать, где он в последний раз погиб, что лежит в последнем открытом сундуке, кого он убил. Они светятся и звенят. Хозяин на них только смотрит. Гость может унести один, один из одного сна за ночь, и прочесть в яви. Утром хозяин узнаёт, что что-то взяли, насколько это позволяет сервер.')
entry('catcher', 'The dream catcher', 'Ловец снов',
      'A hoop with a web, hung within four blocks of the bed. While you sleep beside it your rift on the plane is drawn over with threads, and no one without your key comes in that way. It does not guard your body. At night it glows; when a stranger is in your dream it darkens and trembles, and whoever is awake in the room can see it.',
      'Обруч с паутиной, повешенный не дальше четырёх блоков от кровати. Пока ты спишь рядом, твой разлом на плане затянут нитями, и без твоего ключа этим путём никто не войдёт. Тело он не охраняет. Ночью он светится; когда в твоём сне чужак, он темнеет и дрожит, и это видно тому, кто не спит в комнате.')
entry('key', 'The key to a dream', 'Ключ от сна',
      'Gold and thread of dreams, woven on the spinning wheel. Turned once in the hand, it becomes the key to your dream. Whoever carries it is your friend there: a sealed rift is open to them, and on a peaceful server it is the only way in at all.',
      'Золото и нить грёз, сотканные на прялке. Повёрнутый один раз в руке, он становится ключом от твоего сна. Кто носит его, тот в твоём сне друг: запечатанный разлом для него открыт, а на мирном сервере это вообще единственный путь внутрь.')
entry('sleep_thread', 'The thread of sleep', 'Нить сна',
      "Tied inside a player's dream, it holds for three days of the waking world. While it holds, the moon compass points to that player, and with the viewing mirror you can look out of their eyes. Spying is dear on purpose: first you must find them asleep and get in.",
      'Привязанная внутри сна игрока, она держится три дня яви. Пока она держится, лунный компас указывает на этого игрока, а через смотровое зеркало можно смотреть его глазами. Слежка намеренно дорогая: сначала его надо застать спящим и войти к нему.')
entry('gaze', 'Looking into the waking world', 'Взгляд в явь',
      'From the plane the viewing mirror shows the waking world at the spot you stand over: twenty seconds, from above, and you cannot move from there. Used crouching, it looks out of the eyes of the one your thread is tied to, if they are awake: twenty seconds, then your eyes rest a minute. What you see is pale and blurred, and sounds come as from under water. Crouch to come back sooner. Your body lies where it lay all the while.',
      'С плана смотровое зеркало показывает явь в той точке, над которой стоишь: двадцать секунд, сверху, и с места не сойти. Применённое присев, оно смотрит глазами того, к кому привязана нить, если он не спит: двадцать секунд, потом глаза минуту отдыхают. Видно бледно и размыто, звук как из-под воды. Присядь, чтобы вернуться раньше. Тело всё это время лежит там же.')
entry('watched', 'Being looked through', 'Когда смотрят твоими глазами',
      "When someone looks out of your eyes from a dream, the edge of your sight flickers and you hear a whisper. With the dreamer's amulet on you, you also see their name. The thread they tied wears through in three days.",
      'Когда кто-то смотрит твоими глазами из сна, по краям зрения проходит мерцание и слышен шёпот. С амулетом сновидца при себе ты видишь ещё и имя. Нить, которую привязали, перетирается за три дня.')
entry('echoes', 'Echoes', 'Отголоски',
      'Whoever is awake in the waking world casts a pale shape on the plane at the place where they stand. An echo tells that someone is there and nothing more: not who, not what they are doing. Players are seen from further off than creatures.',
      'Тот, кто не спит в яви, отбрасывает на план бледный силуэт в том месте, где стоит. Отголосок показывает только, что там кто-то есть: не кто, и не что он делает. Игроков видно издалека, существ только вблизи.')
entry('compass', 'The moon compass', 'Лунный компас',
      'On the plane its needle turns to the one your thread of sleep is tied to, where they stand in the waking world; if there is no such one awake, to the nearest rift that is not your own. Anywhere else the needle wanders.',
      'На плане его стрелка поворачивается к тому, к кому привязана твоя нить сна, туда, где он стоит в яви; если такого бодрствующего нет, к ближайшему разлому, кроме твоего. В любом другом месте стрелка блуждает.')
entry('watch_mirror', 'The watching mirror', 'Дозорное зеркало',
      'Hung on a wall in the waking world. In your own dream its reflection stands in the room with the bed; look into that and you see the room where the mirror hangs, without any thread. Three mirrors at most; a fourth takes the place of the oldest.',
      'Вешается на стену в яви. В твоём собственном сне его отражение стоит в комнате с кроватью; загляни в него и увидишь комнату, где висит зеркало, без всякой нити. Зеркал не больше трёх; четвёртое занимает место самого старого.')
entry('guardian', 'The rag guardian', 'Тряпичный страж',
      'A doll put by the bed. In your dream it walks; when a stranger comes it goes at their heels with its bell ringing, so that they are heard wherever they are. It does not fight and cannot be hurt.',
      'Кукла, посаженная у кровати. В твоём сне она ходит; когда приходит чужак, она идёт за ним по пятам и звенит колокольчиком, так что его слышно всюду. Она не дерётся, и ей нельзя навредить.')
entry('mail', 'The post of dreams', 'Сонная почта',
      'A written book dropped into the post goes to the player whose name is its title. They find it in their own next dream. Words are carried, not things. Nine letters may wait for one dreamer.',
      'Подписанная книга, опущенная в почту, уходит игроку, чьё имя стоит в её названии. Он находит её в своём следующем собственном сне. Переносятся слова, не вещи. Одного сновидца могут ждать девять писем.')
entry('modes', 'The three ways of a server', 'Три режима сервера',
      'How open the dreams of players are to one another is for the server to say: /dreamrift mode peaceful, neighbourly or war. War is how it stands unless someone says otherwise. Peaceful: into a dream and behind the eyes only with the key, no shards, no seeds, no putting players to sleep. Neighbourly: free unless sealed, harmless shards only, the sleeper shielded for five seconds, the host told who came and what was taken. War: everything, and the host learns only that something was taken. A player who has never slept under a headboard is closed in every way.',
      'Насколько сны игроков открыты друг другу, решает сервер: /dreamrift mode peaceful, neighbourly или war. Пока никто не сказал иначе, стоит военный. Мирный: в сон и за глаза только с ключом, осколки не берутся, семена не приживаются, игроков не усыпить. Соседский: свободно, если не запечатано, только безобидные осколки, усыплённого пять секунд нельзя ранить, хозяин узнаёт, что был гость и что взято. Военный: всё, и хозяин узнаёт только, что что-то взяли. Игрок, ни разу не спавший с изголовьем, закрыт в любом режиме.')
for key, en, ru in [('dream.stranger', 'Someone enters the dream', 'Кто-то входит в сон'), ('ambient.memory_shard', 'A memory rings', 'Звенит воспоминание'), ('dream.shard_take', 'A memory is taken', 'Воспоминание взято'),
                    ('dream.thread_tie', 'A thread is tied', 'Нить привязана'), ('dream.watched', 'Whispering', 'Шёпот'), ('block.dream_catcher.tremble', 'Dream catcher trembles', 'Ловец снов дрожит'),
                    ('entity.rag_guardian.jingle', 'Rag guardian rings', 'Тряпичный страж звенит'), ('block.dream_mail.drop', 'A letter is posted', 'Письмо опущено')]:
    t(f'subtitles.{M}.{key}', en, ru)
t('message.dreamrift.seed.their_light', 'A night light burns by their bed: the seed does not take', 'У его кровати горит ночник: семя не приживается')
t('message.dreamrift.seed.their_already', 'A bad dream is waiting for them already', 'Дурной сон его и так уже ждёт')
