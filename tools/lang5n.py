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

entry('double', 'Your double', 'Твой двойник',
      "The plane remembers how you walked it. If in one sleep you went at least sixty blocks along it on foot and ended at least forty from where you began, then the next time you come out onto the plane a shadow in your own shape stands where that way began. Touch it, and it runs the same way, a little faster than a walk and slower than a run; a light stands over the end of the way. Be there before it, and the dreams it carries are yours: half of what you gathered in the sleep of that walk, never fewer than four nor more than sixteen. If it is there first, it is gone with them. Each way is run once.",
      'План помнит, как ты по нему шёл. Если за один сон ты прошёл по нему пешком не меньше шестидесяти блоков и закончил не ближе сорока от того места, где начал, то в следующий раз, когда ты выйдешь на план, там, где этот путь начинался, стоит тень в твоём собственном облике. Коснись её, и она побежит тем же путём, чуть быстрее шага и медленнее бега; над концом пути стоит свет. Окажись там раньше неё, и грёзы, которые она несёт, твои: половина того, что ты собрал за сон той прогулки, но не меньше четырёх и не больше шестнадцати. Если она будет там первой, она исчезнет вместе с ними. Каждый путь пробегают один раз.')
t('sonnik.dreamrift.double.note', 'Doubles you have outrun: %s', 'Обогнано двойников: %s')
entry('inner_dream', 'A dream within a dream', 'Сон во сне',
      "One plain dream of a creature in eight has a second rift, far from the way in, hanging the wrong way up. Step into it, and you are in a small dream where weight runs the other way: the ground is overhead, you fall up to it and walk under it, and a jump is a jump down. Twice the dreams of the dream below hang there, and at its far end the scrap of that creature's dream, always, and a loose page of the dream book. But its ground has two holes in it, and an edge: step off, and you fall on up and out of sleep, as off the edge of any dream. There is no flying there. A pale rift by the place you came in leads back.",
      'В одном обычном сне существа из восьми вдали от входа висит второй разлом, вверх ногами. Шагни в него, и ты окажешься в маленьком сне, где тяжесть перевёрнута: земля над головой, ты падаешь на неё вверх и ходишь под ней, а прыжок получается вниз. Там висит вдвое больше грёз, чем в сне ниже, а в дальнем конце всегда лежит обрывок сна этого существа и отдельная страница Сонника. Но в той земле две дыры и есть край: оступись, и ты упадёшь дальше вверх и выпадешь из сна, как с края любого сна. Летать там нельзя. Бледный разлом рядом с местом, где ты вошёл, ведёт обратно.')
t('sonnik.dreamrift.inner_dream.note', 'Dreams within dreams you have been in: %s', 'Снов во сне, где ты побывал: %s')

for key, en, ru in [('entity.double.runs', 'A double sets off', 'Двойник срывается с места'), ('entity.double.won', 'A double is outrun', 'Двойник обогнан'),
                    ('entity.double.lost', 'A double fades', 'Двойник тает'), ('dream.inner_enter', 'Weight turns over', 'Тяжесть переворачивается'),
                    ('dream.inner_leave', 'Weight rights itself', 'Тяжесть встаёт на место')]:
    t(f'subtitles.{M}.{key}', en, ru)
