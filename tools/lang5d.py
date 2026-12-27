# The words of the fifth stage, third part: the dreams of players. Run from gen_data.py after lang5c.py.
for name, en, ru in [('dream_catcher', 'Dream Catcher', 'Ловец снов'), ('rag_guardian', 'Rag Guardian', 'Тряпичный страж'), ('watch_mirror', 'Watching Mirror', 'Дозорное зеркало'),
                     ('dream_mail', 'Post of Dreams', 'Сонная почта')]:
    t(f'block.{M}.{name}', en, ru)
item('dream_key', 'Key to a Dream', 'Ключ от сна')
t('item.dreamrift.dream_key.of', 'Key to the Dream of %s', 'Ключ от сна: %s')
item('dreamer_amulet', "Dreamer's Amulet", 'Амулет сновидца')
item('sleep_thread', 'Thread of Sleep', 'Нить сна')
item('viewing_mirror', 'Viewing Mirror', 'Смотровое зеркало')
item('moon_compass', 'Moon Compass', 'Лунный компас')
t('item.dreamrift.moon_compass.to.1', 'Points to the nearest rift', 'Указывает на ближайший разлом')
t('item.dreamrift.moon_compass.to.2', 'Points to the one the thread is tied to', 'Указывает на того, к кому привязана нить')
t('item.dreamrift.memory_shard', 'Shard of Memory', 'Осколок воспоминания')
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

for key, en, ru in [('dream.stranger', 'Someone enters the dream', 'Кто-то входит в сон'), ('ambient.memory_shard', 'A memory rings', 'Звенит воспоминание'), ('dream.shard_take', 'A memory is taken', 'Воспоминание взято'),
                    ('dream.thread_tie', 'A thread is tied', 'Нить привязана'), ('dream.watched', 'Whispering', 'Шёпот'), ('block.dream_catcher.tremble', 'Dream catcher trembles', 'Ловец снов дрожит'),
                    ('entity.rag_guardian.jingle', 'Rag guardian rings', 'Тряпичный страж звенит'), ('block.dream_mail.drop', 'A letter is posted', 'Письмо опущено')]:
    t(f'subtitles.{M}.{key}', en, ru)
t('message.dreamrift.seed.their_light', 'A night light burns by their bed: the seed does not take', 'У его кровати горит ночник: семя не приживается')
t('message.dreamrift.seed.their_already', 'A bad dream is waiting for them already', 'Дурной сон его и так уже ждёт')
