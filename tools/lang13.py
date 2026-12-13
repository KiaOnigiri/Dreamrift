# The words of 1.0.0: what creatures remember and the map folded from three shards; the seed in a raid captain's dream. Run from gen_data.py after lang12.py.
for name, en, ru in [
        ('chart', 'a temple or a village he has charted', 'храм или деревня, которые он наносил на карту'),
        ('stronghold', 'the stronghold', 'крепость'),
        ('shipwreck', 'the ship it went down with', 'корабль, с которым он утонул'),
        ('outpost', 'the outpost it came from', 'аванпост, откуда он пришёл')]:
    t(f'memory.{M}.place.{name}', en, ru)
t(f'item.{M}.memory_shard.place', 'a place', 'место')
t(f'item.{M}.memory_shard.place.says', '%s remembers a place:', '%s помнит место:')
t(f'item.{M}.memory_shard.place.fold', "%s shards of what one kind of creature remembers fold on the interpreter's table into a map to the place",
  '%s осколка памяти существ одного вида складываются на столе толкователя в карту к этому месту')
t(f'item.{M}.memory_map', 'Map by memory: %s', 'Карта по памяти: %s')
t(f'message.{M}.memory.lies', '%s remembers a place. A shard of that memory lies in this dream', '%s помнит одно место. Осколок этой памяти лежит в этом сне')
t(f'message.{M}.memory.need', 'It takes %s shards of what one kind of creature remembers, all on you', 'Нужно %s осколка памяти существ одного вида, и все при себе')
t(f'message.{M}.memory.faint', 'The memory is too faint: no such place is to be found from where it slept', 'Память слишком бледная: от того места, где он спал, такого места не найти')
t(f'message.{M}.seed.captain', 'The seed takes. The captain will wake from a bad dream, and the omen of him will be a weak one', 'Семя прижилось. Вожак проснётся от дурного сна, и знамение от него будет слабым')
t(f'message.{M}.seed.captain_has', 'There is a seed in this dream already', 'В этом сне семя уже есть')
t(f'message.{M}.raid.omen', 'The omen on you is a weak one: the raid it brings will come weakened', 'Знамение на тебе слабое: набег от него придёт ослабленным')
t(f'message.{M}.raid.weak', 'The raid comes out of a bad dream: its raiders are weak and slow', 'Набег приходит из дурного сна: его разбойники слабы и медлительны')
