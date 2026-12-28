# The words of the second part of the quiet hour. Run from quiet_lang.py.
# ---------------------------------------------------------------- five minutes more
t(f'message.{M}.quiet.five', 'Sit down on your chair, and the night goes on. Wait, and it is morning', 'Сядьте на свой стул, и ночь продлится. Подождёте, и наступит утро')
t(f'quiet.{M}.five.first', 'Mm… five more minutes…', 'Мм… ещё пять минуточек…')
for _k, (_en, _ru) in enumerate((('Just five… and that is all…', 'Ну ещё пять… и всё, честно…'), ('It is dark out there still…', 'Там же темно ещё…'), ('Somebody turn the sun off…', 'Выключите солнце…'), ('Who ever thought of mornings…', 'Кто вообще придумал утро…'))):
    t(f'quiet.{M}.five.again.{_k}', _en, _ru)
t(f'quiet.{M}.five.cat', 'Mrr… *a paw over the nose*', 'Мрр… *лапа на нос*')
# ---------------------------------------------------------------- oneself, and a friend
t(f'quiet.{M}.not_yet.self', 'Mm… watch over myself… not yet…', 'Мм… себя сторожить… рано ещё…')
t(f'quiet.{M}.not_yet.friend', 'Mm… not me… not yet…', 'Мм… не меня… рано ещё…')
t(f'quiet.{M}.enough.self', 'Mm… enough of me for tonight…', 'Мм… хватит меня на сегодня…')
t(f'quiet.{M}.enough.friend', 'Mm… enough for tonight… thank you…', 'Мм… на сегодня хватит… спасибо…')
t(f'message.{M}.enter.watched', 'Somebody sits by their bed and lets nobody pass', 'У кровати кто-то сидит и никого не пускает')
# (what one lies awake over oneself)
for _k, (_en, _ru) in enumerate((('the gate is still open', 'калитка осталась открытой'), ('was that a creeper', 'это был крипер?'), ('the furnace is still on', 'печь так и горит'), ('which chest was it in', 'в каком это сундуке'),
        ('a torch would have done it', 'факела бы хватило'), ('the dog is still sitting there', 'собака так и сидит там'), ('one more block, then bed', 'ещё один блок и спать'), ('the roof is not finished', 'крыша не доделана'),
        ('everybody saw that', 'все это видели'), ('where is the other boot', 'где второй сапог'))):
    t(f'quiet.{M}.thought.own.{_k}', _en, _ru)
t(f'quiet.{M}.thought.own.died', 'my things are still at %s, %s', 'мои вещи так и лежат на %s, %s')
t(f'quiet.{M}.thought.own.levels', '%s levels, and what for', 'уровней уже %s, а толку')
# ---------------------------------------------------------------- the book of watches
t(f'item.{M}.quiet_logbook', 'Book of Watches', 'Книга дежурств')
_G = f'gui.{M}.quiet_logbook.'
for _k, _en, _ru in (('empty', 'Nothing in it yet. After the first watch there will be', 'Пока пусто. Первая запись появится после первого дежурства'), ('nights', 'Nights', 'Ночи'), ('longest', 'By their own bed', 'У своей кровати'),
        ('longest.title', 'Who has watched the longest over themselves', 'Кто дольше всех сторожил самого себя'), ('longest.empty', 'Nobody so far. The chair has to stand by your own bed', 'Пока никто. Стул надо поставить у своей кровати'),
        ('day', 'day %s', 'день %s'), ('hours', '%s h', '%s ч'), ('more', '+%s × 5 min', '+%s × 5 мин')):
    t(_G + _k, _en, _ru)
# ---------------------------------------------------------------- somebody of iron, and one of plush
t(f'quiet.{M}.not_yet.golem', '*looks at the chair, and shakes his head*', '*смотрит на стул и качает головой*')
t(f'quiet.{M}.enough.golem', '*creaks: enough for tonight*', '*скрипит: на сегодня хватит*')
t(f'quiet.{M}.five.golem', '*a creak, in which one makes out «five minutes»*', '*скрежет, в котором слышно «пять минут»*')
t(f'entity.{M}.quiet_plush_giant', 'Plush Giant', 'Плюшевый великан')
t(f'item.{M}.quiet_plush_giant', 'Plush Giant', 'Плюшевый великан')
t(f'viewer.{M}.quiet_watch.golem', 'Left by an Iron Golem you have watched over', 'Оставит железный голем, чей сон вы берегли')
t(f'message.{M}.quiet.plush.not_yours', 'He belongs to %s', 'Он принадлежит %s')

for _k, _en, _ru in (('quiet.ticks_back', 'A clock is put back', 'Переводят часы назад'), ('quiet.golem.nod', 'Iron Golem nods off', 'Железный голем клюёт носом'), ('quiet.golem.groan', 'Iron groans', 'Скрежещет железо'),
        ('quiet.golem.turn', 'The whole house shakes', 'Дом ходит ходуном'), ('quiet.golem.rust', 'Iron rusts', 'Ржавеет железо'), ('quiet.golem.polish', 'A sleeve on iron', 'Рукав трёт железо'),
        ('entity.quiet_plush_giant.sigh', 'Plush Giant sighs', 'Вздыхает плюшевый великан'), ('entity.quiet_plush_giant.seam', 'Seams creak', 'Скрипят швы'), ('entity.quiet_plush_giant.hug', 'Plush Giant hugs somebody', 'Обнимает плюшевый великан'),
        ('entity.quiet_plush_giant.step', 'Soft steps', 'Мягкие шаги')):
    t(f'subtitles.{M}.{_k}', _en, _ru)

# ---------------------------------------------------------------- he under the sculk, and his heart
t(f'quiet.{M}.not_yet.warden', '*somebody large turns over down there: you are nobody to him yet*', '*под скалком кто-то огромный ворочается: вы ему пока никто*')
t(f'quiet.{M}.enough.warden', '*not a sound from down there: enough for tonight*', '*под скалком ни звука: на сегодня хватит*')
t(f'quiet.{M}.five.warden', '*a sigh that makes the floor shake. Nobody has ever refused him anything*', '*вздох, от которого дрожит пол. Ему ещё никто не отказывал*')
for _k, (_en, _ru) in enumerate((('a step', 'шаг'), ('who is there', 'кто там'), ('again', 'опять'), ('it dripped', 'капнуло'), ('there', 'вон там'), ('I heard that', 'я слышал'), ('hush', 'тише'), ('somebody breathes', 'кто-то дышит'))):
    t(f'quiet.{M}.thought.warden.{_k}', _en, _ru)
t(f'viewer.{M}.quiet_watch.warden', 'Left by the Warden you have watched over', 'Оставит Хранитель, чей сон вы берегли')
t(f'block.{M}.quiet_sleeping_heart', 'Sleeping Heart', 'Спящее сердце')
for _k, _en, _ru in (('quiet.warden.breath', 'Warden breathes in his sleep', 'Хранитель дышит во сне'), ('quiet.warden.turn', 'Warden stirs in his sleep', 'Хранитель ворочается во сне'), ('quiet.warden.purr', 'Warden rumbles contentedly', 'Хранитель довольно урчит'),
        ('quiet.warden.sink', 'Warden wakes', 'Хранитель проснулся'), ('block.quiet_sleeping_heart.beat', 'A heart beats', 'Бьётся сердце'), ('block.quiet_sleeping_heart.sleep', 'Heart falls asleep', 'Сердце засыпает'),
        ('block.quiet_sleeping_heart.wake', 'Heart wakes', 'Сердце просыпается')):
    t(f'subtitles.{M}.{_k}', _en, _ru)

# ---------------------------------------------------------------- the forge, the sack, the cocoon; who comes for them, and who comes of it
for _n, _en, _ru in (('quiet_thief', 'Thief', 'Воришка'), ('quiet_magpie', 'Magpie', 'Сорока'), ('quiet_moon_moth', 'Moon Moth', 'Лунный мотыль')):
    t(f'entity.{M}.{_n}', _en, _ru)
t(f'entity.{M}.quiet_thief.tongs', 'Thief with Tongs', 'Воришка с клещами')
t(f'entity.{M}.quiet_thief.spoon', 'Thief with a Spoon', 'Воришка с ложкой')
t(f'block.{M}.quiet_cocoon', 'Cocoon', 'Кокон')
for _n, _en, _ru in (('quiet_tongs', 'Tongs', 'Клещи'), ('quiet_tongs_full', 'Tongs with an Ember', 'Клещи с жаром'), ('quiet_spoon', 'Spoon', 'Ложка'), ('quiet_spoon_full', 'Spoonful of Sand', 'Ложка с песком'),
        ('quiet_ember', 'Ember', 'Жар'), ('quiet_spoonful', 'Handful of Sand', 'Горсть песка')):
    t(f'item.{M}.{_n}', _en, _ru)
t(f'quiet.{M}.not_yet.sandman', 'Me, sleep? And who is to mind the sack? You… not yet, not yet', 'Мне — спать? А за мешком кто присмотрит? Рано ещё, рано')
t(f'quiet.{M}.enough.sandman', 'No more for tonight. Two naps in one night would be the ruin of me', 'На сегодня хватит. Две дрёмы за ночь меня разорят')
t(f'quiet.{M}.thanks.sandman', 'Forty years I have not slept like that… The dreams lie in the pockets you have when you dream, and for a week I ask less of you at my stall', 'Сорок лет так не спал… Грёзы лежат в сонных карманах, а у прилавка неделю уступлю')
t(f'viewer.{M}.quiet_watch.sack', 'What the Sandman pays for a nap in peace', 'Чем Песочник платит за спокойную дрёму')
for _k, _en, _ru in (('entity.quiet_thief.step', 'Somebody steals up on tiptoe', 'Кто-то крадётся на цыпочках'), ('entity.quiet_thief.laugh', 'Thief sniggers', 'Хихикает воришка'), ('entity.quiet_thief.hurt', 'Thief squeaks', 'Пищит воришка'),
        ('entity.quiet_thief.death', 'Thief is gone', 'Воришка исчез'), ('quiet.forge.taken', 'An ember is stolen', 'Уносят жар'), ('quiet.forge.back', 'An ember is put back', 'Жар возвращён'), ('quiet.forge.bellows', 'Bellows sigh', 'Вздыхают меха'),
        ('quiet.forge.flare', 'The forge flares up', 'Вспыхивает кузня'), ('quiet.sack.scoop', 'Sand is scooped out', 'Черпают песок'), ('quiet.sack.pour', 'Sand trickles', 'Сыплется песок'),
        ('entity.quiet_magpie.ambient', 'Magpie chatters', 'Трещит сорока'), ('entity.quiet_magpie.peck', 'Magpie pecks', 'Долбит сорока'), ('entity.quiet_magpie.hurt', 'Magpie screeches', 'Вскрикивает сорока'),
        ('block.quiet_cocoon.stir', 'Something stirs in a cocoon', 'В коконе кто-то ворочается'), ('block.quiet_cocoon.tear', 'Silk tears', 'Рвётся шёлк'), ('block.quiet_cocoon.spin', 'Silk is wound', 'Наматывают шёлк'),
        ('block.quiet_cocoon.open', 'A cocoon opens', 'Раскрывается кокон'), ('entity.quiet_moon_moth.wings', 'Large wings beat', 'Взмах больших крыльев'), ('entity.quiet_moon_moth.ambient', 'Moon Moth rustles', 'Шуршит лунный мотыль'),
        ('entity.quiet_moon_moth.hurt', 'Moon Moth is hurt', 'Лунному мотылю больно'), ('entity.quiet_moon_moth.sip', 'Moon Moth sips', 'Лунный мотыль пьёт'), ('entity.quiet_moon_moth.tire', 'Moon Moth tires', 'Лунный мотыль устал')):
    t(f'subtitles.{M}.{_k}', _en, _ru)

# ---------------------------------------------------------------- stripes
t(f'subtitles.{M}.quiet.stripe', 'A stripe is sewn on', 'Пришивают полоску')
t(f'sonnik.{M}.guard_muster.stripes', 'stripes: %s', 'полосок: %s')
t(f'death.attack.{M}.quiet_grim', '%1$s came upon a guard in a grim mood', '%1$s: страж попался грозный')
