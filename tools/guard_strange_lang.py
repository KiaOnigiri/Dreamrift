# The words of the door to nowhere, the hungry rug and the scarecrow. Run from gen_data.py after guard_watch_lang.py.
t(f'block.{M}.nowhere_door', 'Door to Nowhere', 'Дверь в никуда')
for _k in ('guard.elsewhere',):
    t(f'message.{M}.{_k}', '', '')                                                          # (what they say stands in lang14.py)
for _k, _en, _ru in [
        ('block.nowhere_door.knock', 'Knocking from inside', 'Стучат изнутри'), ('block.nowhere_door.open', 'Door creaks', 'Скрипит дверь'), ('block.nowhere_door.shut', 'Door slams', 'Хлопает дверь'),
        ('block.nowhere_door.far', 'A door slams far away', 'Далеко хлопает дверь'), ('block.nowhere_door.lock', 'Locked door rattles', 'Дёргается запертая дверь'),
        ('block.nowhere_door.unlock', 'Lock clicks', 'Щёлкает замок')]:
    t(f'subtitles.{M}.{_k}', _en, _ru)
