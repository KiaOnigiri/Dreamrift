# The words of the companions. Run from gen_data.py after lang5j.py.
item('companion_collar', 'Companion Collar', 'Ошейник спутника', 'Put it, in a dream, on a creature that has bound itself to you: it will follow you into the waking world.',
     'Надень во сне на существо, которое к тебе привязалось: оно пойдёт за тобой и в явь.')
t(f'entity.{M}.companion', 'Creature of the Plane', 'Существо плана')
for key, en, ru in [('firefly', 'The firefly of dreams', 'Светляк грёз'), ('calf', 'The whale calf', 'Китёнок'), ('sheep', 'The cloud sheep', 'Облачная овца'),
                    ('nightmareling', 'The nightmareling', 'Кошмарик')]:
    t(f'companion.{M}.{key}', en, ru)
for key, en, ru in [
        ('companion.wild', '%s looks at you and waits. Hold out a dream', '%s смотрит на тебя и ждёт. Протяни грёзу'),
        ('companion.knows', '%s knows you', '%s тебя узнаёт'),
        ('companion.fed_tonight', '%s has had its fill tonight. Come again in your next sleep', '%s этой ночью уже не голодает. Приходи в следующем сне'),
        ('companion.fed', '%s takes the dream out of your hand. Sleeps running: %s of %s', '%s берёт грёзу из твоей руки. Снов подряд: %s из %s'),
        ('companion.bound', '%s: this is your companion now. In dreams it keeps by you; a collar takes it into the waking world.',
         '%s: теперь это твой спутник. Во снах он рядом с тобой; в явь его выводит ошейник.'),
        ('companion.bound_second', '%s has bound itself to you. But you have a companion already (%s): put a collar on the new one, and it takes that place.',
         '%s: привязан к тебе. Но спутник у тебя уже есть (%s): надень на нового ошейник, и он займёт это место.'),
        ('collar.wild', '%s does not know you yet: a collar goes on one that has bound itself', '%s тебя ещё не знает: ошейник надевают на того, кто привязался'),
        ('collar.already', '%s wears a collar already', '%s уже в ошейнике'),
        ('collar.on', 'The collar is on. %s will follow you into the waking world: by night at your side, by day a spark at your shoulder.',
         'Ошейник надет. %s пойдёт за тобой и в явь: ночью рядом, днём искрой у плеча.'),
        ('collar.replaced', 'The collar is on. Your companion is now: %s. The one before (%s) is let go.', 'Ошейник надет. Твой спутник теперь: %s. Прежний (%s) отпущен.'),
        ('companion.shorn', 'The cloud has not grown back: it will after a full sleep', 'Облако ещё не отросло: оно вернётся после полного сна'),
        ('companion.calf_tired', 'The calf is tired: let it get its breath', 'Китёнок устал: дай ему отдышаться'),
        ('companion.calf_grows', 'The calf grows, for a little while. Step onto its back', 'Китёнок ненадолго вырастает. Ступи ему на спину'),
        ('companion.calf_caught', 'The calf has caught you', 'Китёнок подхватил тебя'),
        ('companion.scattered', 'Your companion has scattered at the blow (%s). It will be back after a full sleep', 'Спутник рассеялся от удара (%s). Он вернётся после полного сна'),
        ('companion.back', 'Your companion is back: %s', 'Спутник вернулся: %s'),
        ('companion.hint', 'The nightmareling sniffs the air and whispers: %s', 'Кошмарик принюхивается и шепчет: %s')]:
    t(f'message.{M}.{key}', en, ru)
entry('companions', 'Dream companions', 'Спутники из сна',
      'A creature of the plane can be tamed. Hold out a dream to it: one a sleep, three sleeps running, and it binds itself. The firefly of dreams lives in the lower reaches by the rifts; the cloud sheep in the groves on the islands; the whale calf swims by the whales on a night of migration; the nightmareling waits in your own dream after you have untied a nightmare. One that is bound keeps by you in dreams. A collar (ripe onirite and dream thread) takes it into the waking world: by night it is at your side, by day it sleeps as a spark at your shoulder. There is one companion: a collar on a second lets the first go. It does not fight; struck, it scatters and is back after a full sleep. In a dream the firefly leads to the nearest rift, the sheep finds lodes of dreams, the calf at a touch carries you over the void, the nightmareling whispers the rule of a nightmare. Awake by night the firefly gives light and shows the nearest sleeper, the calf catches you once a night as you fall, with the sheep noise is less likely to wake you and it can be shorn for cloud wool, and weak foes keep off from the nightmareling.',
      'Существо плана можно приручить. Протяни ему грёзу: одну за сон, три сна подряд, и оно привяжется. Светляк грёз живёт в низовьях у разломов; облачная овца в рощах на островах; китёнок плывёт рядом с китами в ночь миграции; кошмарик ждёт в твоём собственном сне после того, как ты разгадал кошмар. Привязавшийся держится рядом во снах. Ошейник (зрелый онирит и нить грёз) выводит его в явь: ночью он рядом, днём спит искрой у плеча. Спутник один: ошейник на втором отпускает первого. Он не дерётся; от удара рассеивается и возвращается после полного сна. Во сне светляк ведёт к ближайшему разлому, овца находит залежи грёз, китёнок по касанию переносит через пустоту, кошмарик шепчет правило кошмара. В яви ночью светляк светит и показывает ближайшего спящего, китёнок раз за ночь подхватывает при падении, с овцой тебя труднее разбудить шумом и её можно стричь на облачную вату, а от кошмарика слабые враги держатся подальше.')
t('sonnik.dreamrift.companions.note', 'Your companion: %s', 'Твой спутник: %s')
for key, en, ru in [('entity.companion.fed', 'A creature takes a dream', 'Существо берёт грёзу'), ('entity.companion.bound', 'A creature binds itself', 'Существо привязалось'),
                    ('entity.companion.scatter', 'A companion scatters', 'Спутник рассеивается'), ('entity.companion.collar', 'A collar clasps', 'Застёгивается ошейник'),
                    ('entity.companion.nightmareling', 'A nightmareling chitters', 'Кошмарик стрекочет'), ('entity.companion.calf_catch', 'A calf catches someone', 'Китёнок подхватывает')]:
    t(f'subtitles.{M}.{key}', en, ru)
