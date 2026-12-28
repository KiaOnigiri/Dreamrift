# The words of one's own shadow and of the teller of tales (1.5.0). Run from gen_data.py after guard_night_lang.py.
t(f'item.{M}.shadow_pin', 'Shadow Pin', 'Булавка для тени')
t(f'entity.{M}.pinned_shadow', "One's Own Shadow", 'Своя тень')
t(f'entity.{M}.shadow_shot', 'Shadow of an Arrow', 'Тень стрелы')
t(f'death.attack.{M}.pinned_shadow', "%1$s was struck down by somebody's shadow", 'Чужая тень настигла %1$s')
for _k in ('not_yet', 'without', 'bright', 'not_yours'):
    t(f'message.{M}.shadow_pin.{_k}', '', '')                                               # (what they say stands in lang14.py)
t(f'advancement.{M}.shadow_struck.title', 'Here and There', 'И тут и там')
t(f'advancement.{M}.shadow_struck.desc', 'Let your own shadow strike a monster', 'Пусть ваша тень ударит чудовище')
t(f'block.{M}.storyteller', 'Storyteller', 'Сказочник')
for _k in ('not_yours', 'not_yet', 'nothing', 'told', 'hoarse'):
    t(f'message.{M}.storyteller.{_k}', '', '')                                              # (these too)
t(f'advancement.{M}.story_heard.title', 'And They Went Home', 'Тут и сказке конец')
t(f'advancement.{M}.story_heard.desc', 'Let monsters hear a story of yours to its end', 'Пусть чудовища дослушают вашу историю до конца')
