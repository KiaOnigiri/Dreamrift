# The data of the companions: the collar, and their sounds.
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass', f'{M}:memory_fastener', f'{M}:dream_globe',
                                   f'{M}:companion_collar'])
shaped('companion_collar', [' T ', 'TOT', ' T '], {'T': f'{M}:dream_thread', 'O': f'{M}:mature_onirite'}, 'companion_collar')
imodel('companion_collar')
SOUNDS.update({'entity.companion.fed': (['companion_fed'], False), 'entity.companion.bound': (['companion_bound'], False), 'entity.companion.scatter': (['companion_scatter'], False),
               'entity.companion.collar': (['collar_on'], False), 'entity.companion.nightmareling': (['nightmareling_chitter'], False), 'entity.companion.calf_catch': (['calf_catch'], False)})
