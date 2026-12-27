# The words of the second part of the quiet hour. Run from quiet_lang.py.
# ---------------------------------------------------------------- five minutes more
t(f'message.{M}.quiet.five', 'Sit down on your chair, and the night goes on. Wait, and it is morning', 'Сядьте на свой стул, и ночь продлится. Подождёте, и наступит утро')
t(f'quiet.{M}.five.first', 'Mm… five more minutes…', 'Мм… ещё пять минуточек…')
for _k, (_en, _ru) in enumerate((('Just five… and that is all…', 'Ну ещё пять… и всё, честно…'), ('It is dark out there still…', 'Там же темно ещё…'), ('Somebody turn the sun off…', 'Выключите солнце…'), ('Who ever thought of mornings…', 'Кто вообще придумал утро…'))):
    t(f'quiet.{M}.five.again.{_k}', _en, _ru)
t(f'quiet.{M}.five.cat', 'Mrr… *a paw over the nose*', 'Мрр… *лапа на нос*')
# ---------------------------------------------------------------- the book of watches
t(f'item.{M}.quiet_logbook', 'Book of Watches', 'Книга дежурств')
_G = f'gui.{M}.quiet_logbook.'
for _k, _en, _ru in (('empty', 'Nothing in it yet. After the first watch there will be', 'Пока пусто. Первая запись появится после первого дежурства'), ('nights', 'Nights', 'Ночи'), ('longest', 'By their own bed', 'У своей кровати'),
        ('longest.title', 'Who has watched the longest over themselves', 'Кто дольше всех сторожил самого себя'), ('longest.empty', 'Nobody so far. The chair has to stand by your own bed', 'Пока никто. Стул надо поставить у своей кровати'),
        ('day', 'day %s', 'день %s'), ('hours', '%s h', '%s ч'), ('more', '+%s × 5 min', '+%s × 5 мин')):
    t(_G + _k, _en, _ru)
for _k, _en, _ru in (('quiet.ticks_back', 'A clock is put back', 'Переводят часы назад'),):
    t(f'subtitles.{M}.{_k}', _en, _ru)
