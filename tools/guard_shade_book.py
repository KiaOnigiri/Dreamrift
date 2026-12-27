# The chapters of one's own shadow and of the storyteller, in the section of those who stand watch. The words stand in book/<language>/guard.txt. Run from gen_data.py after guard_strange_book.py.
bch('guard_shadow', 'guard', 'shadow_pin', items=['shadow_pin'])
mob('pinned_shadow', scale=34); tx(); tx(); craft('shadow_pin')
bch('guard_storyteller', 'guard', 'storyteller', items=['storyteller'])
tx(); tx(); tx(); tx(); craft('storyteller')
