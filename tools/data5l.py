# The data of the night guests: the dream of the Uninvited, and the sounds of him and of the figures out of memory.
dream('uninvited', entities=[f'{M}:uninvited'], radius=8, ground=mc('coarse_dirt'), soil=mc('dirt'),
      scatter=[{'block': mc('dead_bush'), 'chance': 0.035}, {'block': mc('gray_carpet'), 'chance': 0.02}], motes=8, shades=0, dark=True)
SOUNDS.update({'entity.uninvited.reach': (['uninvited_reach'], False), 'entity.uninvited.flee': (['uninvited_flee'], False),
               'entity.uninvited.speak': (['uninvited_speak_1', 'uninvited_speak_2'], False), 'entity.figure.touch': (['figure_touch'], False)})
