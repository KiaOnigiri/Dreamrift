# The words of the seventh stage, second part: the loom of dreams and what comes off it. Run from gen_data.py after lang7.py.
t(f'entity.{M}.woven_guardian', 'Woven Guardian', 'Тканый страж')
for name, en, ru in [('dream_loom', 'Loom of Dreams', 'Ткацкий станок снов'), ('dream_snare', 'Snare of Threads', 'Силок из нитей'), ('false_floor', 'False Floor', 'Зыбкий пол'), ('dream_loop', 'Loop', 'Петля'), ('guardian_post', "Guardian's Post", 'Пост стража')]:
    t(f'block.{M}.{name}', en, ru)
item('woven_island', 'Woven Island', 'Тканый остров')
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

t('sonnik.dreamrift.loom.note', 'Islands woven into your dream: %s of %s', 'Островов, вотканных в твой сон: %s из %s')
t('sonnik.dreamrift.traps.note', 'Snares sprung: %s · loops turned: %s · floors given way: %s', 'Сработало силков: %s · петель: %s · зыбкого пола: %s')
t('sonnik.dreamrift.guardians.note', 'Strangers your guardians laid hold of: %s · blows struck: %s', 'Чужаков схвачено твоими стражами: %s · нанесено ударов: %s')

for key, en, ru in [('block.dream_loom.work', 'A loom is worked', 'Работает ткацкий станок'), ('block.dream_loom.set', 'A loom is set up', 'Ставят ткацкий станок'),
                    ('item.woven_island.woven', 'An island is woven into a dream', 'Остров воткан в сон'), ('block.dream_snare.snaps', 'A snare closes', 'Затягивается силок'),
                    ('block.dream_loop.turns', 'A loop turns someone back', 'Петля возвращает назад'), ('block.false_floor.gives', 'A floor gives way', 'Пол уходит из-под ног'),
                    ('entity.woven_guardian.wakes', 'A woven guardian is roused', 'Просыпается тканый страж'), ('entity.woven_guardian.strikes', 'A woven guardian strikes', 'Бьёт тканый страж'),
                    ('entity.woven_guardian.hurt', 'A woven guardian is cut', 'Тканый страж ранен'), ('entity.woven_guardian.falls', 'A woven guardian comes apart', 'Тканый страж распускается')]:
    t(f'subtitles.{M}.{key}', en, ru)

t(f'death.attack.{M}.woven_guardian', '%1$s was unpicked by a Woven Guardian', '%1$s распущен тканым стражем')
