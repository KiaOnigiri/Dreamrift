# The words of the ruins of forgotten dreams, the riddles of the oddities, the garden and the order for two. Run from gen_data.py after lang5g.py.
t(f'block.{M}.riddle_door', 'Door Without Walls', 'Дверь без стен')
t(f'block.{M}.moon_dial', 'Moon Dial', 'Лунный круг')
t(f'block.{M}.garden_bed', 'Garden Bed of Sleep', 'Сонная грядка')
item('garden_bed', 'Garden Bed of Sleep', 'Сонная грядка', 'Set down by the bed of your own dream, it is there again every night. Sleep grass and saplings grow on it while you sleep.',
     'Поставь у постели в своём сне: она будет там каждую ночь. Сон-трава и саженцы растут на ней, пока ты спишь.')
item('lighthouse_fire', 'Lighthouse Fire', 'Огонь маяка', 'Carry it to a dark lighthouse. It burns only while your companion keeps the lighthouse it came from.',
     'Донеси до тёмного маяка. Горит, только пока твой спутник держит маяк, из которого его взяли.')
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

entry('forgotten_dreams', 'Ruins of forgotten dreams', 'Руины забытых снов',
      'The dream of one who has not come for thirty days tears loose and comes to rest on an island of the plane: their places stand there in ruin, with the shadows of their last day frozen where they were left. Where no one has gone, the ruin is one of your own places that faded because you stopped going there. Weak nightmares nest in a ruin. Nothing in it tells where anything is, and its chests are empty shapes; what you may carry off is dreams and one harmless shard. Put chalk to its floor while sneaking to leave a note. When the owner comes back, the ruin returns to their dream with the notes and the names of its guests. Where the server is peaceful, ruins bear no names. /dreamruin off keeps your own dream from ever lying there.',
      'Сон того, кто не приходил тридцать дней, отрывается и ложится на остров плана: его места стоят там в руинах, а тени его последнего дня застыли там, где он их оставил. Если никто не уходил, руина собирается из твоих же мест, которые угасли, потому что ты перестал там бывать. В руине гнездятся слабые кошмары. Ничто в ней не говорит, где что находится, а сундуки в ней только с виду сундуки; унести можно грёзы и один безобидный осколок. Мелом по её полу, крадучись, пишется записка. Когда хозяин возвращается, руина уходит в его сон вместе с записками и именами гостей. В мирном режиме руины безымянны. Команда /dreamruin off запрещает твоему сну туда ложиться.')
t('sonnik.dreamrift.forgotten_dreams.note', 'Ruins you have walked in: %s', 'Руин, в которых ты побывал: %s')
entry('riddles', 'Riddles of the oddities', 'Загадки странностей',
      'On some islands four doors without walls stand about a moon dial, and over each a moon: new, crescent, half, full. Walk through them as the moon grows. A wrong door, and the moon is new again. The island then gives up what it hides: dreams, and now and then a scrap of a rare dream. Each island pays each dreamer once.',
      'На иных островах вокруг лунного круга стоят четыре двери без стен, и над каждой луна: новая, серп, половина, полная. Пройди сквозь них так, как луна растёт. Ошибёшься дверью, и луна снова новая. Тогда остров отдаёт спрятанное: грёзы, а изредка обрывок редкого сна. Каждый остров платит каждому один раз.')
t('sonnik.dreamrift.riddles.note', 'Riddles you have solved: %s', 'Разгадано загадок: %s')
entry('garden', 'The garden of your dream', 'Сад во сне',
      'A dream is made anew every night, but a garden bed set down near the bed of your own dream is remembered, with what grew on it. On the dreamer\'s workbench: dreamstone, cloud wool and sleep grass. A sapling on a bed comes up into a sleep tree while you sleep; sleep grass seeds itself onto bare beds beside it and sheds a tuft now and then. A dream keeps eight beds. Further from the bed the dream is not the same from night to night, and a bed there will not hold.',
      'Сон каждую ночь собирается заново, но грядка, поставленная у постели в твоём собственном сне, запоминается вместе с тем, что на ней росло. На верстаке сновидца: дрёмокамень, облачная вата и сон-трава. Саженец на грядке, пока ты спишь, вырастает в сонное дерево; сон-трава сама засевает голые грядки рядом и время от времени роняет пучок. Сон держит восемь грядок. Дальше от постели сон от ночи к ночи меняется, и грядка там не удержится.')
entry('pair_orders', 'The order for two', 'Заказ на двоих',
      'When another walker is out on the plane, the Sandman\'s board asks one thing more. One of you stays by a lit lighthouse and keeps it; the other reaches into its hearth with an empty hand, takes its fire and carries it to a dark lighthouse, which lights for nothing. If the keeper leaves, the fire goes out. Both are paid.',
      'Когда на плане есть ещё один странник, доска Песочника просит об одном деле сверх обычных. Один остаётся у горящего маяка и держит его; другой пустой рукой берёт из очага огонь и несёт к тёмному маяку, и тот загорается даром. Если держащий уйдёт, огонь погаснет. Платят обоим.')

for key, en, ru in [
        ('plane.ruin_enter', 'A ruin sighs', 'Руина вздыхает'), ('plane.riddle_step', 'A door rings', 'Звенит дверь'), ('plane.riddle_wrong', 'A door falls silent', 'Дверь замолкает'),
        ('plane.riddle_solved', 'A riddle opens', 'Загадка открывается'), ('dream.garden_grow', 'Something grows', 'Что-то растёт')]:
    t(f'subtitles.{M}.{key}', en, ru)
