"""The numbers of one's own shadow and of the teller of tales that a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_N = 'guard/shade/'
TABLE += [('guard', _N + 'PinnedShadowEntity.java', 'LATE STRENGTH REACH SHOOTS LIGHT'), ('guard', _N + 'StorytellerEntity.java', 'PAGE MOST HEARS VOICE'), ('guard', _N + 'Tales.java', 'LETTERS')]
OWN.update({
    'PinnedShadowEntity.LATE': ('guard.shadow_late', 'By how many ticks a pinned shadow is behind whoever it belongs to.'),
    'PinnedShadowEntity.STRENGTH': ('guard.shadow_strength', 'How hard it strikes and shoots, of what its owner would do: 1 is as hard.'),
    'PinnedShadowEntity.REACH': ('guard.shadow_reaches', 'How far it strikes, in blocks.'),
    'PinnedShadowEntity.SHOOTS': ('guard.shadow_shoots', 'How far it shoots, in blocks.'),
    'PinnedShadowEntity.LIGHT': ('guard.shadow_light', 'Where the light is as strong as this no shadow can be pinned, and one that is there is wiped out.'),
    'StorytellerEntity.PAGE': ('guard.story_page', 'For how long a storyteller reads one page, in ticks.'),
    'StorytellerEntity.MOST': ('guard.story_pages', 'How many pages of a book it reads at the most: a story has as many places in a night as pages are read of it.'),
    'StorytellerEntity.HEARS': ('guard.story_heard_at', 'How far it is heard, in blocks.'),
    'StorytellerEntity.VOICE': ('guard.story_voice', 'For how many listeners a night one storyteller has a voice, whatever books are put on it.'),
    'Tales.LETTERS': ('guard.story_letters', 'A page with fewer letters than this holds nobody.'),
})
BOUNDS.update({'PinnedShadowEntity.LATE': (0, 60), 'PinnedShadowEntity.STRENGTH': (0, 10), 'PinnedShadowEntity.REACH': (1, 16), 'PinnedShadowEntity.SHOOTS': (1, 48), 'PinnedShadowEntity.LIGHT': (1, 16),
               'StorytellerEntity.PAGE': (20, 2400), 'StorytellerEntity.MOST': (1, 16), 'StorytellerEntity.HEARS': (2, 32), 'StorytellerEntity.VOICE': (1, 1000), 'Tales.LETTERS': (1, 500)})
