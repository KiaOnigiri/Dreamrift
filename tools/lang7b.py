# The words of the seventh stage, second part: the loom of dreams and what comes off it. Run from gen_data.py after lang7.py.
t(f'entity.{M}.woven_guardian', 'Woven Guardian', 'Тканый страж')
for name, en, ru, hen, hru in [
        ('dream_loom', 'Loom of Dreams', 'Ткацкий станок снов',
         'Set up by the bed in your own dream; it is there every night after. Weaves islands, traps and guardians out of what the plane gives.',
         'Ставится у кровати в твоём собственном сне и стоит там каждую ночь. Ткёт острова, ловушки и стражей из того, что даёт план.'),
        ('dream_snare', 'Snare of Threads', 'Силок из нитей',
         'In your own dream. Whoever came unasked and treads in it is held fast for eight seconds, and shown to you. Spent until the next night.',
         'Для своего сна. Кто пришёл без спроса и наступил, на восемь секунд обездвижен и виден тебе. Срабатывает раз за ночь.'),
        ('false_floor', 'False Floor', 'Зыбкий пол',
         'In your own dream. Bears you and your friends like stone. Under one who came unasked it is gone a moment after they step on it.',
         'Для своего сна. Тебя и друзей держит как камень. Под тем, кто пришёл без спроса, исчезает через миг после шага.'),
        ('dream_loop', 'Loop', 'Петля',
         'In your own dream. Whoever came unasked and steps into it stands where they came in again.',
         'Для своего сна. Кто пришёл без спроса и ступил в неё, снова стоит там, где вошёл.'),
        ('guardian_post', "Guardian's Post", 'Пост стража',
         'In your own dream. A woven guardian stands by it every night and goes for whoever came unasked within 24 blocks.',
         'Для своего сна. У него каждую ночь стоит тканый страж и бросается на того, кто пришёл без спроса, в 24 блоках.')]:
    t(f'block.{M}.{name}', en, ru)
    t(f'block.{M}.{name}.hint', hen, hru)
item('woven_island', 'Woven Island', 'Тканый остров',
     'Used in your own dream, it is given to the dream: an island that rises every night and keeps what you build on it.',
     'Если использовать в своём сне, остаётся в нём: остров, который поднимается каждую ночь и хранит то, что ты на нём построил.')
t('station.dreamrift.loom.blocked', 'It works only in a dream', 'Работает только во сне')
t('station.dreamrift.loom.spent', 'It works only in a dream', 'Работает только во сне')

for key, en, ru in [
        ('loom.own_dream', 'This is for your own dream, and for nowhere else', 'Это только для твоего собственного сна'),
        ('loom.loom_far', 'The loom stands by the bed: no further than %s blocks from it', 'Станок стоит у кровати: не дальше %s блоков от неё'),
        ('loom.loom_one', 'Your loom stands in this dream already', 'Твой станок уже стоит в этом сне'),
        ('loom.set', 'The loom stands. It will be here every night, with whatever is left on it.', 'Станок стоит. Он будет здесь каждую ночь, вместе с тем, что на нём осталось.'),
        ('loom.raised', 'The loom is taken up. The dream will not keep it', 'Станок поднят. Сон его больше не хранит'),
        ('loom.isles_full', 'Your dream holds %s woven islands and no more', 'Твой сон держит %s тканых острова, больше нельзя'),
        ('loom.isle_woven', 'The island is given to your dream (%s of %s). It rises with your next sleep and keeps what you build on it.',
         'Остров отдан твоему сну (%s из %s). Он поднимется со следующим сном и будет хранить то, что ты на нём построишь.'),
        ('loom.unravelled', 'Woven islands with nothing left on them have come undone: %s', 'Тканые острова, на которых ничего не осталось, распустились: %s'),
        ('loom.snared', 'A snare has you', 'Ты в силке'),
        ('loom.snare_has', 'One of your snares has someone', 'В твой силок кто-то попал'),
        ('loom.looped', 'A loop has turned you back', 'Петля вернула тебя назад'),
        ('loom.loop_has', 'One of your loops has turned someone back', 'Твоя петля кого-то вернула назад'),
        ('loom.floor_has', 'One of your false floors has given way under someone', 'Твой зыбкий пол под кем-то исчез'),
        ('loom.guardians_full', 'No more than %s guardians wake in one dream. This post will stand empty', 'В одном сне просыпается не больше %s стражей. Этот пост останется пустым'),
        ('loom.guardian_seized', 'Your guardian has laid hold of the night guest', 'Твой страж схватил ночного гостя'),
        ('morning.uninvited_seized', 'In the night a woven guardian laid hold of a stranger in your dream.', 'Ночью тканый страж схватил чужака в твоём сне.')]:
    t(f'message.{M}.{key}', en, ru)

entry('loom', 'The loom of dreams', 'Ткацкий станок снов',
      "It is made awake, round the heart of the Eater, and set up in your own dream within nine blocks of the bed. From then on the dream keeps it: it stands there every night, with whatever was left on it. It works only in a dream. Out of dream stone, cloud wool, sleep wood, moon glass and dreams it weaves islands, snares, false floors, loops, the posts of guardians and the chest of a trial.",
      'Его делают наяву, вокруг сердца Пожирателя, и ставят в своём сне не дальше девяти блоков от кровати. С тех пор сон его хранит: он стоит там каждую ночь, вместе с тем, что на нём осталось. Работает он только во сне. Из дрёмокамня, облачной ваты, сонного дерева, лунного стекла и грёз он ткёт острова, силки, зыбкий пол, петли, посты стражей и ларец испытания.')
t('sonnik.dreamrift.loom.note', 'Islands woven into your dream: %s of %s', 'Островов, вотканных в твой сон: %s из %s')
entry('woven_island', 'Woven islands', 'Тканые острова',
      'A dream is laid out anew every sleep, and what is built in it goes with it. A woven island does not. Used in your own dream, it rises in the ring of the dream from the next sleep on, joined to the room with the bed, and whatever you build on it is there the next night, block for block. A dream holds three. It keeps blocks, not what is put inside them. An island with nothing left on it comes undone.',
      'Сон каждый раз складывается заново, и всё, что в нём построено, уходит вместе с ним. Тканый остров остаётся. Если использовать его в своём сне, со следующей ночи он поднимается в кольце сна, соединённый с комнатой у кровати, и всё, что ты на нём построишь, будет там следующей ночью, блок в блок. Сон держит три таких. Остров хранит блоки, но не то, что в них лежит. Остров, на котором ничего не осталось, распускается.')
entry('traps', 'Snares, loops and false floors', 'Силки, петли и зыбкий пол',
      'Three things against whoever comes into your dream unasked: a stranger among players, or the night guest. You and your friends walk over them and nothing happens. A snare holds for eight seconds and shows who it holds; it is spent until the next night. A loop sets one back where they came in. A false floor is gone from under them and whole again five seconds later. Set down about the bed or on a woven island, they are there every night.',
      'Три вещи против того, кто приходит в твой сон без спроса: чужого игрока или ночного гостя. Ты и твои друзья ходите по ним, и ничего не происходит. Силок держит восемь секунд и показывает, кого держит; до следующей ночи он больше не сработает. Петля возвращает туда, где вошёл. Зыбкий пол исчезает из-под ног и через пять секунд снова цел. Поставленные у кровати или на тканом острове, они стоят там каждую ночь.')
t('sonnik.dreamrift.traps.note', 'Snares sprung: %s · loops turned: %s · floors given way: %s', 'Сработало силков: %s · петель: %s · зыбкого пола: %s')
entry('guardians', 'Woven guardians', 'Тканые стражи',
      'A post set up in your own dream has a guardian standing by it every night. It goes for whoever came unasked within twenty-four blocks of the post: a player it strikes, the night guest it lays hold of, and he drops what he carried and makes off. With no one to go for it walks back. It can be cut down, and is there again the next night. No more than two wake in one dream.',
      'У поста, поставленного в твоём сне, каждую ночь стоит страж. Он бросается на того, кто пришёл без спроса и оказался в двадцати четырёх блоках от поста: игрока он бьёт, а ночного гостя хватает, и тот бросает унесённое и убегает. Когда гнаться не за кем, он идёт обратно. Его можно зарубить, и следующей ночью он снова на месте. В одном сне просыпается не больше двух.')
t('sonnik.dreamrift.guardians.note', 'Strangers your guardians laid hold of: %s · blows struck: %s', 'Чужаков схвачено твоими стражами: %s · нанесено ударов: %s')

for key, en, ru in [('block.dream_loom.work', 'A loom is worked', 'Работает ткацкий станок'), ('block.dream_loom.set', 'A loom is set up', 'Ставят ткацкий станок'),
                    ('item.woven_island.woven', 'An island is woven into a dream', 'Остров воткан в сон'), ('block.dream_snare.snaps', 'A snare closes', 'Затягивается силок'),
                    ('block.dream_loop.turns', 'A loop turns someone back', 'Петля возвращает назад'), ('block.false_floor.gives', 'A floor gives way', 'Пол уходит из-под ног'),
                    ('entity.woven_guardian.wakes', 'A woven guardian is roused', 'Просыпается тканый страж'), ('entity.woven_guardian.strikes', 'A woven guardian strikes', 'Бьёт тканый страж'),
                    ('entity.woven_guardian.hurt', 'A woven guardian is cut', 'Тканый страж ранен'), ('entity.woven_guardian.falls', 'A woven guardian comes apart', 'Тканый страж распускается')]:
    t(f'subtitles.{M}.{key}', en, ru)

t(f'death.attack.{M}.woven_guardian', '%1$s was unpicked by a Woven Guardian', '%1$s распущен тканым стражем')
