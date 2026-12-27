"""The numbers of one's own shadow and of the teller of tales that a server may set for itself. Executed by gen_numbers.py, which has TABLE, OWN and BOUNDS."""
_N = 'guard/strange/'
TABLE += [('guard', _N + 'PinnedShadowEntity.java', 'LATE STRENGTH REACH SHOOTS LIGHT')]
OWN.update({
    'PinnedShadowEntity.LATE': ('guard.shadow_late', 'By how many ticks a pinned shadow is behind whoever it belongs to.'),
    'PinnedShadowEntity.STRENGTH': ('guard.shadow_strength', 'How hard it strikes and shoots, of what its owner would do: 1 is as hard.'),
    'PinnedShadowEntity.REACH': ('guard.shadow_reaches', 'How far it strikes, in blocks.'),
    'PinnedShadowEntity.SHOOTS': ('guard.shadow_shoots', 'How far it shoots, in blocks.'),
    'PinnedShadowEntity.LIGHT': ('guard.shadow_light', 'Where the light is as strong as this no shadow can be pinned, and one that is there is wiped out.'),
})
BOUNDS.update({'PinnedShadowEntity.LATE': (0, 60), 'PinnedShadowEntity.STRENGTH': (0, 10), 'PinnedShadowEntity.REACH': (1, 16), 'PinnedShadowEntity.SHOOTS': (1, 48), 'PinnedShadowEntity.LIGHT': (1, 16)})
