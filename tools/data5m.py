# The data of the invasion of nightmares and of the letters in bottles. Run from gen_data.py after data5l.py.
tag('items', M, 'stays_in_dreams', [f'{M}:dream', f'{M}:dreamer_workbench', f'{M}:dreamstone_pickaxe', f'{M}:dreamer_chalk', f'{M}:interpreter_monocle', f'{M}:moon_lantern', f'{M}:moon_spool',
                                    f'{M}:cloud_boots', f'{M}:waypost', f'{M}:raft', f'{M}:dreamer_rod', f'{M}:garden_bed', f'{M}:lighthouse_fire', f'{M}:first_dream', f'{M}:letter_bottle'])
station('letter_bottle', 'workbench', [(f'{M}:moon_glass', 1), (f'#{M}:dreams', 1)], 'letter_bottle', 2, 60)
imodel('letter_bottle', overrides=[{'predicate': {f'{M}:written': 1.0}, 'model': f'{M}:item/letter_bottle_written'}])
imodel('letter_bottle_written')
SOUNDS.update({'entity.great_nightmare.roar': (['great_roar_1', 'great_roar_2'], False), 'plane.invasion_begins': (['invasion_begins'], False), 'plane.invasion_ends': (['invasion_ends'], False),
               'item.letter_bottle.write': (['bottle_write'], False), 'item.letter_bottle.cast': (['bottle_cast'], False), 'item.letter_bottle.open': (['bottle_open'], False)})
