# The words of borrowed night (1.4.0). Run from gen_data.py after lang13.py.
t(f'item.{M}.night_vial', 'Bottle of Night', 'Склянка ночи')
for _g, _en, _ru in (('bad', "Bad Dream's Nail", 'Гвоздь дурного сна'), ('midnight', 'Midnight Nail', 'Полуночный гвоздь'), ('eater', "Eater's Nail", 'Гвоздь Пожирателя'), ('sleepless', 'Sleepless Nail', 'Бессонный гвоздь'),
                     ('pin', 'Giant Drawing Pin', 'Канцелярская кнопка'), ('double', 'Two-Headed Nail', 'Гвоздь с двумя шляпками'), ('thirteenth', 'Thirteenth Nail', 'Тринадцатый гвоздь'), ('cockerel', 'Nail of the Third Cocks', 'Гвоздь третьих петухов')):
    t(f'block.{M}.{_g}_nail', _en, _ru)
for _g, _en, _ru in (('manager', "The Manager's Pendulum", 'Маятник Управляющего'), ('bogey', "The Bogey's Horns", 'Рога Буки'), ('double', 'Unfinished Tea', 'Недопитый чай')):
    t(f'block.{M}.{_g}_trophy', _en, _ru)
for _k in ('night_vial.enough', 'night_vial.full', 'moon_nail.no_moon', 'moon_nail.nailed', 'moon_nail.owed', 'moon_nail.still'):
    t(f'message.{M}.{_k}', '', '')                                                          # (what they say stands in lang14.py)
# the roll of the guards (guard/Muster.java)
for _k in ('guard.full_here', 'guard.full'):
    t(f'message.{M}.{_k}', '%s', '%s')
for _k, _en, _ru in (
    ('note', 'You have %s guards out of %s.', 'Стражей у тебя: %s, а может быть %s.'),
    ('line', '**%s**, %s. %s', '**%s**, %s. %s'),
    ('here', 'close by', 'в двух шагах'),
    ('far', '%s blocks to the %s', '%s блоков на %s'),
    ('overworld', 'in the Overworld', 'в Верхнем мире'),
    ('nether', 'in the Nether', 'в Незере'),
    ('end', 'in the End', 'в Крае'),
    ('elsewhere', 'in another world', 'в другом мире'),
    ('awake', 'On watch.', 'Сторожит.'),
    ('dozes', 'Dozing.', 'Дремлет.'),
    ('comes', 'Will be home by morning.', 'К утру будет дома.'),
    ('call', '[[%s|Call it home]]', '[[%s|Позвать домой]]'),
    ('stay', '[[%s|Let it stay]]', '[[%s|Пусть остаётся]]'),
    ('wake', '[[%s|Let it never doze]]', '[[%s|Пусть не дремлет]]'),
    ('sleepless', 'It never dozes.', 'Не дремлет никогда.')):
    t(f'sonnik.{M}.guard_muster.{_k}', _en, _ru)
