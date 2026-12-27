# The words of the double and of the dream within a dream. Run from gen_data.py after lang5m.py.
t(f'entity.{M}.double', 'Your Double', 'Твой двойник')
t(f'effect.{M}.inversion', 'Weight Turned Over', 'Перевёрнутая тяжесть')
for key, en, ru in [
        ('double.waits', 'Where you set out the night before, your double is waiting. Touch it, and it will run the way you went then.',
         'Там, где ты вышел на план прошлой ночью, ждёт твой двойник. Коснись его, и он побежит тем же путём, каким ты шёл тогда.'),
        ('double.runs', 'Your double runs. Be at the end of that way before it: the light stands over the place.', 'Двойник бежит. Окажись в конце того пути раньше него: над этим местом стоит свет.'),
        ('double.won', 'You were there first. The dreams your double carried are yours: %s', 'Ты был там первым. Грёзы, которые нёс двойник, твои: %s'),
        ('double.lost', 'Your double was there first, and is gone with what it carried', 'Двойник был там первым и исчез вместе с тем, что нёс'),
        ('double.other', 'The double of %s. It waits for no one else', 'Двойник игрока %s. Никого другого он не ждёт'),
        ('inner.enter', 'A dream within a dream. Here one falls up', 'Сон во сне. Здесь падают вверх'),
        ('inner.fell', 'You fell up out of the dream within the dream, and out of sleep with it.', 'Ты выпал вверх из сна во сне, а с ним и из сна вообще.'),
        ('rift.deeper', 'A second rift, the wrong way up. Behind it is another dream', 'Второй разлом, вверх ногами. За ним ещё один сон'),
        ('rift.shallower', 'The way back into the dream below', 'Обратный путь в сон, что ниже')]:
    t(f'message.{M}.{key}', en, ru)

t('sonnik.dreamrift.double.note', 'Doubles you have outrun: %s', 'Обогнано двойников: %s')
t('sonnik.dreamrift.inner_dream.note', 'Dreams within dreams you have been in: %s', 'Снов во сне, где ты побывал: %s')

for key, en, ru in [('entity.double.runs', 'A double sets off', 'Двойник срывается с места'), ('entity.double.won', 'A double is outrun', 'Двойник обогнан'),
                    ('entity.double.lost', 'A double fades', 'Двойник тает'), ('dream.inner_enter', 'Weight turns over', 'Тяжесть переворачивается'),
                    ('dream.inner_leave', 'Weight rights itself', 'Тяжесть встаёт на место')]:
    t(f'subtitles.{M}.{key}', en, ru)
