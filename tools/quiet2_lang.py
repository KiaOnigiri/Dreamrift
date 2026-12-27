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
