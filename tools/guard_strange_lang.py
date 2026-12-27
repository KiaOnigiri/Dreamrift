# The words of the door to nowhere, the hungry rug and the scarecrow. Run from gen_data.py after guard_watch_lang.py.
t(f'block.{M}.nowhere_door', 'Door to Nowhere', 'Дверь в никуда')
t(f'block.{M}.hungry_rug', 'Hungry Rug', 'Голодный коврик')
t(f'death.attack.{M}.hungry_rug', '%1$s was eaten by a rug', '%1$s: съедено ковриком')
t(f'block.{M}.scarecrow', 'Scarecrow', 'Пугало')
t(f'death.attack.{M}.scarecrow', '%1$s looked away from a scarecrow', '%1$s: не стоило отворачиваться от пугала')
for _k in ('guard.elsewhere', 'hungry_rug.not_yours', 'hungry_rug.monsters', 'hungry_rug.strangers', 'hungry_rug.no_pvp', 'scarecrow.not_yours', 'scarecrow.monsters', 'scarecrow.strangers', 'scarecrow.no_pvp'):
    t(f'message.{M}.{_k}', *(('%s', '%s') if _k.endswith('yours') else ('', '')))                                                          # (what they say stands in lang14.py)
for _k, _en, _ru in [
        ('block.nowhere_door.knock', 'Knocking from inside', 'Стучат изнутри'), ('block.nowhere_door.open', 'Door creaks', 'Скрипит дверь'), ('block.nowhere_door.shut', 'Door slams', 'Хлопает дверь'),
        ('block.nowhere_door.far', 'A door slams far away', 'Далеко хлопает дверь'), ('block.nowhere_door.lock', 'Locked door rattles', 'Дёргается запертая дверь'),
        ('block.nowhere_door.unlock', 'Lock clicks', 'Щёлкает замок'),
        ('block.hungry_rug.roll', 'Rug rolls up', 'Коврик сворачивается'), ('block.hungry_rug.smack', 'Rug smacks its lips', 'Коврик чавкает'), ('block.hungry_rug.squeeze', 'Rug squeezes', 'Коврик сжимается'),
        ('block.hungry_rug.let_go', 'Rug unrolls', 'Коврик разворачивается'), ('block.hungry_rug.sigh', 'Rug sighs', 'Коврик вздыхает'), ('block.hungry_rug.stir', 'Fringe stirs', 'Шевелится бахрома'),
        ('block.scarecrow.rustle', 'Straw rustles', 'Шуршит солома'), ('block.scarecrow.creak', 'Pole creaks', 'Скрипит жердь'), ('block.scarecrow.take', 'Somebody is gone', 'Кого-то не стало')]:
    t(f'subtitles.{M}.{_k}', _en, _ru)
