# The words of 0.28.0: what a dreamer is told when an event of the day described by data comes into the dream. Run from gen_data.py after lang10.py.
for name, en, ru in [
        ('spawner', 'The cage you broke by day stands at the rim of your dream. It is empty', 'Клетка, которую ты разбил днём, стоит на краю сна. Она пуста'),
        ('shrieker', 'The hush of the deep has come with you into your sleep', 'Тишина глубин пришла с тобой в сон'),
        ('bastion', 'The gold of the bastion glints at the rim of your dream', 'На краю сна блестит золото бастиона'),
        ('stronghold', 'A ring that leads nowhere stands at the rim of your dream', 'На краю сна стоит кольцо, которое никуда не ведёт'),
        ('witch', 'Her cauldron stands at the rim of your dream, and she by it', 'На краю сна стоит её котёл, и она возле него')]:
    t(f'diary.{M}.{name}', en, ru)
