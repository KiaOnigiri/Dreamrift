# The words of the night guests and of the figures out of memory. Run from gen_data.py after lang5k.py.
t(f'entity.{M}.uninvited', 'The Uninvited', 'Незваный')
t(f'entity.{M}.figure', 'Figure out of Memory', 'Фигура из памяти')
t(f'entity.{M}.figure.named', '%s, as remembered here', '%s, как его здесь помнят')
for key, en, ru in [
        ('uninvited.caught', 'The Uninvited drops what he had on him and is gone', 'Незваный роняет всё, что при нём было, и исчезает'),
        ('uninvited.caught_with', 'He lets go of your memory. It is back where it lay', 'Он выпускает твоё воспоминание. Оно снова там, где лежало'),
        ('uninvited.returned', 'Someone has woken the Uninvited. The memories he carried off are yours again.', 'Незваного разбудили. Унесённые им воспоминания снова твои.'),
        ('uninvited.woken', 'The Uninvited starts awake, and then there is no one there', 'Незваный вздрагивает, просыпается, и его уже нет'),
        ('uninvited.bundle', "His bundle: dreams out of other people's sleep, and a scrap of someone's dream", 'Его узел: грёзы из чужих снов и обрывок чьего-то сна'),
        ('uninvited.taken_back', 'You take back what is yours: %s', 'Ты забираешь своё: %s'),
        ('uninvited.seeded', 'The seed takes. The Uninvited will have his own sleep to mind for a long while', 'Семя принялось. Незваному теперь долго будет не до чужих снов'),
        ('uninvited.seeded_already', 'One seed is growing here already', 'Здесь уже растёт одно семя'),
        ('uninvited.says.idle.1', '«You. Here. Nobody comes here.»', '«Ты. Здесь. Сюда никто не ходит.»'),
        ('uninvited.says.idle.2', '«I do not take much. One memory. You have so many.»', '«Я беру немного. Одно воспоминание. У тебя их столько.»'),
        ('uninvited.says.idle.3', '«My own ran out long ago. One has to dream of something.»', '«Свои у меня давно кончились. Надо же о чём-то видеть сны.»'),
        ('uninvited.says.idle.4', '«Wake me, and I will not remember you. That is the worst of it.»', '«Разбудишь меня, и я тебя не вспомню. Это хуже всего.»'),
        ('uninvited.says.bundle', '«That is not yours! ...Though it is not mine either.»', '«Это не твоё! ...Впрочем, и не моё.»'),
        ('uninvited.says.taken_back', '«Take it. I know the way to you now anyhow.»', '«Бери. Дорогу к тебе я всё равно уже знаю.»'),
        ('uninvited.says.seeded', '«Do not. I sleep badly enough as it is.»', '«Не надо. Я и так плохо сплю.»'),
        ('morning.uninvited_turned', 'In the night someone stood a long while at your rift. The dream catcher did not let him in.', 'Ночью кто-то долго стоял у твоего разлома. Ловец снов его не пустил.'),
        ('morning.uninvited_rung', 'In the night the rag guardian rang a stranger out of your dream.', 'Ночью тряпичный страж вызвонил чужака из твоего сна.'),
        ('morning.uninvited_seed_failed', 'In the night someone left a seed by your bed. It did not take.', 'Ночью кто-то оставил семя у твоей постели. Оно не принялось.'),
        ('morning.robbed', 'There is no calm in you this morning: a part of your memory is with the Uninvited. While you sleep he sleeps too, not far from your bed, and on the plane his rift hangs over him.',
         'Покоя этим утром нет: часть твоей памяти у Незваного. Пока ты спишь, спит и он, недалеко от твоей постели, и на плане над ним висит его разлом.'),
        ('figure.you.fought', 'This is how %s remembers you: with your hand raised', 'Таким тебя помнит %s: с занесённой рукой'),
        ('figure.you.traded', 'This is how %s remembers you: holding something out', 'Таким тебя помнит %s: ты что-то протягиваешь'),
        ('figure.you.shared', 'This is how %s remembers you: waving, out of a dream you shared', 'Таким тебя помнит %s: ты машешь рукой из общего сна'),
        ('figure.you.wrote', 'This is how %s remembers you: by your letter', 'Таким тебя помнит %s: по твоему письму'),
        ('figure.other.fought', '%2$s remembers %1$s: they fought', '%2$s помнит игрока %1$s: они дрались'),
        ('figure.other.traded', '%2$s remembers %1$s: they traded', '%2$s помнит игрока %1$s: они торговали'),
        ('figure.other.shared', '%2$s remembers %1$s: they shared a dream', '%2$s помнит игрока %1$s: они делили сон'),
        ('figure.other.wrote', '%2$s remembers %1$s: by a letter', '%2$s помнит игрока %1$s: по письму'),
        ('figure.mine.fought', 'You remember %s: you fought', 'Ты помнишь игрока %s: вы дрались'),
        ('figure.mine.traded', 'You remember %s: you traded', 'Ты помнишь игрока %s: вы торговали'),
        ('figure.mine.shared', 'You remember %s: you shared a dream', 'Ты помнишь игрока %s: вы делили сон'),
        ('figure.mine.wrote', 'You remember %s: by a letter', 'Ты помнишь игрока %s: по письму')]:
    t(f'message.{M}.{key}', en, ru)

t('sonnik.dreamrift.uninvited.note', 'He has come: %s. Driven off: %s. He holds of yours: %s', 'Приходил: %s. Прогнан: %s. Твоего у него: %s')
t('sonnik.dreamrift.dream_of_you.note', 'Dreams you have met yourself in: %s', 'Снов, где ты встретил себя: %s')

for key, en, ru in [('entity.uninvited.reach', 'A stranger reaches for something', 'Чужак к чему-то тянется'), ('entity.uninvited.flee', 'A stranger flees', 'Чужак бежит'),
                    ('entity.uninvited.speak', 'The Uninvited mutters', 'Незваный бормочет'), ('entity.figure.touch', 'A memory stirs', 'Шевелится память')]:
    t(f'subtitles.{M}.{key}', en, ru)
