# The words of the ruins of forgotten dreams, the riddles of the oddities, the garden and the order for two. Run from gen_data.py after lang5g.py.
t(f'block.{M}.riddle_door', 'Door Without Walls', 'Дверь без стен')
t(f'block.{M}.moon_dial', 'Moon Dial', 'Лунный круг')
t(f'block.{M}.garden_bed', 'Garden Bed of Sleep', 'Сонная грядка')
item('garden_bed', 'Garden Bed of Sleep', 'Сонная грядка')
item('lighthouse_fire', 'Lighthouse Fire', 'Огонь маяка')
t(f'item.{M}.lighthouse_fire.keeper', 'Kept by: %s', 'Маяк держит: %s')
t(f'entity.{M}.weak_nightmare', 'Weak Nightmare', 'Слабый кошмар')
t(f'screen.{M}.note', 'What will you write here?', 'Что ты здесь напишешь?')
t(f'sign.{M}.ruin', 'The dream of', 'Сон игрока')
for key, en, ru in [
        ('ruin.of', 'The ruin of a dream: it was %s who dreamt it', 'Руина сна. Этот сон видел %s'),
        ('ruin.nameless', 'The ruin of a forgotten dream', 'Руина забытого сна'),
        ('ruin.own', 'This was yours once. You stopped going there, and it faded', 'Когда-то это было твоим. Ты перестал там бывать, и оно угасло'),
        ('ruin.notes_full', 'There is no room left to write here', 'Здесь больше негде писать'),
        ('ruin.back', 'While you were away your dream lay in ruin on the plane. It has come back to you.', 'Пока тебя не было, твой сон лежал руиной на плане. Он вернулся к тебе.'),
        ('ruin.back.guests', 'Those who walked in it: %s', 'В нём побывали: %s'),
        ('ruin.back.notes', 'Notes they left you: %s. They lie where they were written.', 'Записок тебе оставили: %s. Они лежат там, где были написаны.'),
        ('ruin.off', 'Your dream will not lie in ruin on the plane while you are away, and your forgotten places will not be raised there.',
         'Пока тебя нет, твой сон не ляжет руиной на плане, и твои забытые места там не поднимутся.'),
        ('ruin.on', 'If you are away for long, your dream may lie in ruin on the plane until you come back.', 'Если тебя долго не будет, твой сон может лечь руиной на плане, пока ты не вернёшься.'),
        ('riddle.step', 'The moon grows: %s of %s', 'Луна растёт: %s из %s'),
        ('riddle.wrong', 'The moon does not grow that way. It is new again', 'Луна так не растёт. Она снова новая'),
        ('riddle.solved', 'The moon is full. The island gives up what it hid', 'Луна полная. Остров отдаёт то, что прятал'),
        ('riddle.again', 'This island has already given you what it hid', 'Этот остров уже отдал тебе то, что прятал'),
        ('riddle.dial', 'Four doors, four moons. Doors passed: %s of %s', 'Четыре двери, четыре луны. Пройдено дверей: %s из %s'),
        ('garden.elsewhere', 'A garden bed is kept only in your own dream', 'Грядка держится только в твоём собственном сне'),
        ('garden.far', 'Too far from the bed of the dream: this part of it is not the same from night to night', 'Слишком далеко от постели сна: эта его часть от ночи к ночи меняется'),
        ('garden.many', 'A dream keeps no more than %s beds', 'Сон держит не больше %s грядок'),
        ('fire.alone', 'This lighthouse burns already. Its fire can be carried to another, if someone stays here to keep it',
         'Этот маяк уже горит. Его огонь можно унести к другому, если кто-то останется здесь держать маяк'),
        ('fire.hands', 'Your hands are full', 'У тебя заняты руки'),
        ('fire.taken', 'You carry the fire of the lighthouse. %s keeps it: bring the fire to a dark lighthouse', 'Ты несёшь огонь маяка. %s его держит: донеси огонь до тёмного маяка'),
        ('fire.keep', '%s has taken fire from this lighthouse. Stay by it until it is brought to another', '%s взял огонь из этого маяка. Оставайся рядом, пока его не донесут до другого'),
        ('fire.brought', 'The fire is brought: a second lighthouse burns. The Sandman will hear of it', 'Огонь донесён: горит второй маяк. Песочник об этом узнает'),
        ('fire.arrived', '%s has brought the fire to another lighthouse. The Sandman will hear of it', '%s донёс огонь до другого маяка. Песочник об этом узнает'),
        ('fire.gone.left', 'The fire of the lighthouse is gone: it does not leave the plane', 'Огонь маяка погас: он не покидает план'),
        ('fire.gone.out', 'The fire is gone: the lighthouse it came from has gone out', 'Огонь погас: маяк, из которого его взяли, потух'),
        ('fire.gone.keeper', 'The fire is gone: no one keeps the lighthouse it came from', 'Огонь погас: маяк, из которого его взяли, никто не держит'),
        ('order.pair', 'For two: one keeps a lit lighthouse, the other carries its fire to a dark one', 'На двоих: один держит горящий маяк, другой несёт его огонь к тёмному')]:
    t(f'message.{M}.{key}', en, ru)

t('sonnik.dreamrift.forgotten_dreams.note', 'Ruins you have walked in: %s', 'Руин, в которых ты побывал: %s')
t('sonnik.dreamrift.riddles.note', 'Riddles you have solved: %s', 'Разгадано загадок: %s')

for key, en, ru in [
        ('plane.ruin_enter', 'A ruin sighs', 'Руина вздыхает'), ('plane.riddle_step', 'A door rings', 'Звенит дверь'), ('plane.riddle_wrong', 'A door falls silent', 'Дверь замолкает'),
        ('plane.riddle_solved', 'A riddle opens', 'Загадка открывается'), ('dream.garden_grow', 'Something grows', 'Что-то растёт')]:
    t(f'subtitles.{M}.{key}', en, ru)
