# The words of borrowed night (1.4.0). Run from gen_data.py after lang13.py.
t(f'item.{M}.night_vial', 'Bottle of Night', 'Склянка ночи')
for _g, _en, _ru in (('bad', "Bad Dream's Nail", 'Гвоздь дурного сна'), ('midnight', 'Midnight Nail', 'Полуночный гвоздь'), ('eater', "Eater's Nail", 'Гвоздь Пожирателя'), ('sleepless', 'Sleepless Nail', 'Бессонный гвоздь')):
    t(f'block.{M}.{_g}_nail', _en, _ru)
for _k in ('night_vial.enough', 'night_vial.full', 'moon_nail.no_moon', 'moon_nail.nailed', 'moon_nail.owed'):
    t(f'message.{M}.{_k}', '', '')                                                          # (what they say stands in lang14.py)
