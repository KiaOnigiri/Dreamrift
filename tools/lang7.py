# The words of the seventh stage: the Weaver, the anchor of a dream, the Source. Run from gen_data.py after lang6.py.
t(f'block.{M}.dream_anchor', 'Anchor of a Dream', 'Якорь сна')
t(f'block.{M}.dream_anchor.hint', 'Set down on the plane. While it stands you fall asleep straight to it, past your own dream and its edge. Used, it lets you down into your dream.',
  'Ставится на плане. Пока он стоит, ты засыпаешь сразу к нему, минуя свой сон и его край. Если его использовать, он спустит тебя в твой сон.')
t(f'item.{M}.nightmare_seed.rule', 'Carries the rule: %s', 'Несёт правило: %s')

for key, en, ru in [
        ('rank.weaver', 'The Eater of Dreams is beaten. You are a Weaver now: the Source lets you in, and a seed of nightmare carries the rule you tell it to.',
         'Пожиратель снов побеждён. Теперь ты Ткач: Исток впускает тебя, а семя кошмара несёт то правило, которое ты ему назовёшь.'),
        ('anchor.set', 'The anchor holds. From the next sleep on you will fall asleep straight to it.', 'Якорь держит. Со следующего сна ты будешь засыпать сразу к нему.'),
        ('anchor.moved', 'The anchor holds here now. The one you had before has let go.', 'Теперь якорь держит здесь. Прежний отпустил.'),
        ('anchor.pulled', 'Your anchor has drawn you to itself. Use it to go down into your own dream', 'Якорь притянул тебя к себе. Используй его, чтобы спуститься в свой сон'),
        ('anchor.home', 'Your own dream. The way out of it leads back to the anchor', 'Твой сон. Выход из него ведёт обратно к якорю'),
        ('anchor.whose', 'The anchor of %s', 'Якорь игрока %s'),
        ('anchor.not_yours', 'This is the anchor of %s. Only they can take it up', 'Это якорь игрока %s. Поднять его может только он'),
        ('anchor.adrift', 'An anchor that holds no one', 'Якорь, который никого не держит'),
        ('anchor.raised', 'The anchor is taken up. You will fall asleep into your own dream again', 'Якорь поднят. Ты снова будешь засыпать в свой сон'),
        ('anchor.not_plane', 'An anchor is set down on the plane, by one who is dreaming', 'Якорь ставят на плане, во сне'),
        ('anchor.nest', 'The nest does not let an anchor hold here', 'Гнездо не даёт якорю здесь держать'),
        ('seed.rule', 'The seed will carry the rule: %s', 'Семя понесёт правило: %s'),
        ('seed.rule_none', 'The seed is left to choose its rule itself', 'Семя само выберет себе правило'),
        ('seed.no_rules', 'Your Book of fears is empty: there is no rule you could give it', 'В твоей Книге страхов пусто: назвать семени нечего'),
        ('source.veil', 'The veil of the Source. It lets through no one but a Weaver', 'Завеса Истока. Она пропускает только Ткача'),
        ('source.turned_back', 'The Source does not let you in. Only one who has beaten the Eater of Dreams goes further up than this.',
         'Исток тебя не впускает. Дальше вверх идёт только тот, кто победил Пожирателя снов.'),
        ('source.shore', 'Your rift hangs in the Source, and it lets you stand by it. No further', 'Твой разлом висит в Истоке, и рядом с ним тебе стоять можно. Дальше нельзя'),
        ('source.deeper', 'You are %s blocks into the Source: deeper than you have ever been.', 'Ты в %s блоках от начала Истока: глубже, чем когда-либо.'),
        ('star.source', 'A star for the constellations: another thousand blocks of the Source', 'Звезда для созвездий: ещё тысяча блоков Истока')]:
    t(f'message.{M}.{key}', en, ru)

entry('weaver', 'The Weaver', 'Ткач',
      "The fourth step, and the last: one who has beaten the Eater of Dreams. The Source lets a Weaver in and no one else. A seed of nightmare in a Weaver's hand carries the rule the Weaver tells it to: crouch and use the seed to turn it to the next rule of your own Book of fears.",
      'Четвёртая ступень, последняя: тот, кто победил Пожирателя снов. Исток впускает Ткача и больше никого. Семя кошмара в руке Ткача несёт то правило, которое Ткач ему назовёт: присядь и используй семя, чтобы повернуть его к следующему правилу из своей Книги страхов.')
entry('anchor', 'The anchor of a dream', 'Якорь сна',
      'Lodestone bound in ripe onirite. Set down on the plane, it holds you: every sleep begins beside it, with nothing paid and no edge torn. Use it to go down into your own dream; the way out of the dream leads back to it. A nightmare is not skipped: on such a night you wake to the nightmare first. You have one anchor. A second one set down lets the first go.',
      'Магнетит в оправе из зрелого онирита. Поставленный на плане, он держит тебя: каждый сон начинается рядом с ним, без платы и без прорыва края. Используй его, чтобы спуститься в свой сон; выход из сна ведёт обратно к нему. Кошмар так не пропустить: в такую ночь ты сначала оказываешься в кошмаре. Якорь у тебя один. Второй, поставленный в другом месте, отпускает первый.')
t('sonnik.dreamrift.anchor.note', 'Your anchor stands at %s, %s. Sleeps begun by it: %s', 'Твой якорь стоит у %s, %s. Снов, начатых у него: %s')
entry('source', 'The Source', 'Исток',
      'Beyond the upper reaches, six thousand blocks from the middle of the plane, the streams begin. A veil stands there, and only a Weaver passes it. The Source has no end. Each thousand blocks of it is a reach, and with every reach its beasts are harder, there are more of them, and they leave more: dreams, and now and then the essence of a rare dream. Onirite lies under every second island, and deep in under three in four. The first time you come a thousand blocks deeper is a star.',
      'За верховьями, в шести тысячах блоков от середины плана, начинаются потоки. Там стоит завеса, и проходит её только Ткач. Конца у Истока нет. Каждая тысяча блоков в нём называется плёсом, и с каждым плёсом его звери крепче, их больше, и оставляют они больше: грёзы, а изредка эссенцию редкого сна. Онирит лежит под каждым вторым островом, а в глубине под тремя из четырёх. Когда ты впервые заходишь на тысячу блоков глубже, это звезда.')
t('sonnik.dreamrift.source.note', 'Your deepest: %s blocks. On this server: %s', 'Твоя глубина: %s блоков. На этом сервере: %s')
t('sonnik.dreamrift.source.note_none', 'No one on this server has gone into the Source yet', 'На этом сервере в Исток ещё никто не заходил')

for key, en, ru in [('block.dream_anchor.set', 'An anchor takes hold', 'Якорь берётся'), ('block.dream_anchor.pull', 'An anchor draws its dreamer in', 'Якорь притягивает сновидца'),
                    ('dream.weaver', 'A loom is worked', 'Работает ткацкий станок'), ('dream.source.veil', 'A veil turns someone back', 'Завеса не пускает'),
                    ('dream.source.deeper', 'Water runs somewhere below', 'Где-то внизу течёт вода'), ('item.nightmare_seed.rule', 'A seed is told its rule', 'Семени называют правило')]:
    t(f'subtitles.{M}.{key}', en, ru)
