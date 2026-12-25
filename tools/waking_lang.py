# The words of the chapter of false awakenings, English and Russian. Run from gen_data.py after the words of the mod itself. What the game says by itself is said as the game says
# such things: what has happened, what is needed, how much of it; the names of things are the names they have in the game (RULES.md, «Сообщения игры»; lang14.py of the mod).
t(f'screen.{M}.book.apart', 'Side chapters', 'Побочные главы')
t('itemGroup.dreamrift.waking', 'Dreamrift: False Awakening', 'Разлом снов: Ложное пробуждение')
t('item.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('entity.dreamrift.waking_coin', 'Coin on Its Edge', 'Монета на ребре')
t('item.dreamrift.waking_face', 'Second Face', 'Второе лицо')
t('entity.dreamrift.waking_face', 'Second Face', 'Второе лицо')
t('entity.dreamrift.waking_double', 'Double', 'Двойник')
t('item.dreamrift.waking_key', 'Key', 'Ключ')
t('entity.dreamrift.waking_mouse', 'Mouse', 'Мышь')
t('block.dreamrift.waking_blank', 'Bare Canvas', 'Голая канва')
t('block.dreamrift.waking_blank_bed', 'Bed on the Canvas', 'Кровать на канве')
t('block.dreamrift.waking_table', 'Kitchen Table', 'Кухонный стол')
t('block.dreamrift.waking_chair', 'Chair', 'Стул')
t('message.dreamrift.waking.guard_fights', 'Fight at your body: %s', 'У тела идёт бой: %s')
t('message.dreamrift.waking.guard_fell', 'The Guard has been dispelled. Returns in one day', 'Сторож развеян. Вернётся через сутки')
t('message.dreamrift.waking.alone', 'No one else can enter this false morning', 'В это ложное утро войти нельзя')
t('message.dreamrift.waking.wrong_one', 'That was your friend. %s wakes up', 'Это был друг. %s просыпается')
t('message.dreamrift.waking.errand', 'Errand for the night: %s', 'Поручение на ночь: %s')
for k, en, ru in [('field', 'harvest and replant the field', 'убрать и засеять поле'), ('chests', 'sort the chests', 'разложить сундуки'), ('ore', 'smelt ore', 'переплавить руду'),
                  ('herd', 'feed the animals', 'накормить животных'), ('rod', 'sit with a fishing rod', 'посидеть с удочкой')]:
    t('errand.dreamrift.' + k, en, ru)
# what is written on the sheet in the morning: short, in figures, as one writes to oneself
for k, en, ru in [
    ('title', 'Note', 'Записка'),
    ('field.cut', 'Harvested: %s', 'Убрано: %s'), ('field.sown', 'Replanted: %s', 'Посеяно: %s'), ('field.left', 'Ripe, not harvested: %s', 'Спелого осталось: %s'),
    ('field.bare', 'Empty plots left: %s', 'Пустых грядок осталось: %s'), ('field.none', 'No crops nearby', 'Грядок рядом нет'), ('field.others', "Other people's crops, not touched", 'Грядки рядом чужие, их не трогаю'),
    ('chests.done', 'Chests sorted: %s, items moved: %s', 'Разложено сундуков: %s, переложено вещей: %s'), ('chests.as_it_was', 'Chests: %s, all in order already', 'Сундуков: %s, всё и так на месте'),
    ('chests.left', 'Chests not reached: %s', 'Не дошли руки до сундуков: %s'), ('chests.none', 'No chests nearby', 'Сундуков рядом нет'),
    ('ore.done', 'Smelted: %s', 'Переплавлено: %s'), ('ore.left', 'Still in the furnace: %s', 'Ещё в печи: %s'), ('ore.none', 'No ore in the chests', 'Руды в сундуках нет'),
    ('ore.no_fire', 'No free furnace nearby', 'Свободной печи рядом нет'), ('ore.no_coal', 'Out of fuel', 'Уголь кончился'),
    ('herd.fed', 'Fed: %s', 'Накормлено: %s'), ('herd.not_hungry', 'No one was hungry', 'Никто не голоден'), ('herd.crowded', '%s: %s or more, not bred', '%s: уже не меньше %s, больше не надо'),
    ('herd.none', 'No animals to feed', 'Кормить некого'), ('herd.no_feed', 'Out of feed', 'Корм кончился'), ('left_over', 'Left under the pillow: %s %s', 'Под подушкой осталось: %s %s'),
    ('rod.caught', 'Caught: %s', 'Поймано: %s'), ('rod.nothing', 'Nothing bit', 'Не клевало'), ('rod.none', 'No water nearby', 'Воды рядом нет'),
    ('where.chest', 'All of it is in the chests', 'Всё лежит в сундуках'), ('where.bed', 'The chests are full, the rest is by the bed', 'Сундуки полны, остальное у кровати'),
    ('night.came', 'Came to the bed: %s. Will not come again', 'Подходили к кровати: %s. Больше не подойдут'), ('night.quiet', 'A quiet night, no one came', 'Ночь тихая, никто не приходил')]:
    t('note.dreamrift.' + k, en, ru)
t('command.dreamrift.waking.on', 'False awakenings are now enabled', 'Ложные пробуждения включены')
t('command.dreamrift.waking.off', 'False awakenings are now disabled', 'Ложные пробуждения отключены')
t('key.dreamrift.lucid', 'Lucid moment', 'Осознанный миг')
for k, en, ru in [
        ('waking.stitch', 'Thread twangs', 'Нить звенит'), ('waking.seams', 'Cloth tears', 'Ткань рвётся'), ('waking.rooster', 'Rooster crows', 'Петух кричит'),
        ('waking.check', 'Check learned', 'Проверка выучена'), ('waking.lucid', 'Dream freezes', 'Сон замирает'), ('waking.lucid_end', 'Dream resumes', 'Сон продолжается'),
        ('item.waking_coin.toss', 'Coin tossed', 'Монета подброшена'), ('item.waking_coin.fall', 'Coin falls', 'Монета падает'),
        ('item.waking_coin.edge', 'Coin spins on its edge', 'Монета крутится на ребре'), ('item.waking_coin.pillow', 'Coin clinks', 'Монета звякает'),
        ('waking.wary', 'Double takes notice', 'Двойник настораживается'), ('waking.seen', 'Double notices you', 'Двойник замечает вас'), ('waking.held', 'Door is held shut', 'Дверь не открывается'),
        ('waking.apart', 'Double vanishes', 'Двойник исчезает'), ('waking.hall', 'Halls hum', 'Залы гудят'), ('waking.hall_far', 'Distant noise', 'Отдалённый шум'), ('item.waking_face.throw', 'Mask flies', 'Маска летит'),
        ('waking.sew', 'Thread rustles', 'Нить шуршит'), ('waking.unsew', 'Thread slips out', 'Нить выскальзывает'), ('waking.rooster_cut', 'Rooster falls silent', 'Петух умолкает'),
        ('waking.key_jingle', 'Key jingles', 'Ключ звякает'), ('waking.key_taken', 'Key snatched', 'Ключ украден'), ('waking.key_turns', 'Lock turns', 'Замок щёлкает'),
        ('waking.hums', 'Double hums', 'Двойник напевает'), ('waking.squeak', 'Mouse squeaks', 'Мышь пищит'),
        ('waking.says', 'Double speaks', 'Двойник говорит'), ('waking.says_much', 'Double speaks', 'Двойник говорит'), ('waking.unpicked', 'Seam comes undone', 'Шов распускается'),
        ('waking.taken_away', 'Heart skips a beat', 'Сердце пропускает удар'), ('waking.cry', 'Double cries out', 'Двойник кричит'), ('waking.agreed', 'Double breathes out', 'Двойник выдыхает'),
        ('waking.behind', 'Somebody breathes', 'Кто-то дышит'), ('waking.touch', 'Somebody touches you', 'Кто-то прикасается'), ('waking.white', 'Silence', 'Тишина'),
        ('block.waking_blank.break', 'Canvas tears', 'Канва рвётся'), ('block.waking_blank.step', 'Footsteps', 'Шаги'), ('block.waking_blank.place', 'Canvas is laid', 'Канва ложится'),
        ('block.waking_blank.hit', 'Canvas struck', 'Удар по канве'), ('block.waking_blank.fall', 'Something falls on canvas', 'Что-то падает на канву'), ('item.waking_face.stand', 'Double appears', 'Двойник появляется')]:
    t(f'subtitles.{M}.{k}', en, ru)

# ---------------------------------------------------------------- the talk at the kitchen table. He says «ты» («you» in English cannot tell); he does not joke, does not threaten, and
# is never in a hurry. What is asked and what can be answered is said plainly: one has to know at once what is meant
TALK = [
    ('sit', 'Sit down. The tea is still warm.', 'Садись. Чай ещё тёплый.'),
    ('begin.0', 'While you sleep, I live here. I close the chests you leave open. I put the light out.', 'Пока ты спишь, здесь живу я. Закрываю за тобой сундуки. Гашу свет.'),
    ('begin.0.reply', 'This is my house.', 'Это мой дом.'),
    ('begin.1', 'Every morning you get up and I am gone. But it is you who is being dreamed.', 'Каждое утро ты встаёшь, и меня нет. А ведь снишься здесь ты.'),
    ('begin.1.reply', 'No. You are.', 'Нет. Ты.'),
    ('begin.2', 'Then let us see who knows this life better. Nine questions. Whoever is real will wake up.', 'Тогда посмотрим, кто лучше знает эту жизнь. Девять вопросов. Проснётся настоящий.'),
    ('begin.2.reply', 'Ask.', 'Спрашивай.'),
    ('right.helmet', 'Yes. The helmet is yours, then. It always pinched.', 'Да. Значит, шлем твой. Он мне всегда жал.'),
    ('right.chest', 'Yes. I will take this off. It is heavy without a reason to wear it.', 'Да. Это я сниму. Тяжело носить, когда незачем.'),
    ('right.legs', 'Yes. You remember more than I thought.', 'Да. Ты помнишь больше, чем мне казалось.'),
    ('right.boots', 'Yes. I went about in these for so long that I took them for mine.', 'Да. Я так долго в них ходил, что считал своими.'),
    ('right.weapon', 'Yes. I never learned which hand to hold it in.', 'Да. Я так и не понял, в какой руке это держать.'),
    ('right.shield', 'Yes. Then there is nothing to hide behind.', 'Да. Прятаться больше не за чем.'),
    ('right.voice', 'Yes. And the voice…', 'Да. И голос…'),
    ('right.name', 'Yes. Nobody ever called me by it.', 'Да. Меня по нему никто и не звал.'),
    ('right.face', 'Yes.', 'Да.'),
    ('wrong.heart', 'No. You do not remember. Give me a heart.', 'Нет. Ты не помнишь. Отдай сердце.'),
    ('wrong.quick', 'No. I will take your quickness. You are not using it.', 'Нет. Возьму твою быстроту. Тебе она ни к чему.'),
    ('wrong.luck', 'No. Then the luck was mine all along.', 'Нет. Выходит, удача всё это время была моя.'),
    ('wrong.heart.more', 'No. One heart more.', 'Нет. Ещё одно сердце.'),
    ('wrong.quick.more', 'No. You will not be running anywhere.', 'Нет. Бежать тебе всё равно некуда.'),
    ('wrong.luck.more', 'No. You are out of luck.', 'Нет. Не везёт тебе.'),
    ('fight', 'That is all. Get up. The one who is left standing will wake.', 'Это всё. Вставай. Проснётся тот, кто устоит.'),
    ('yields', 'Enough. You are you.', 'Хватит. Ты это ты.'),
    ('yields.faceless', 'Enough.', 'Хватит.'),
    ('last', 'What am I to do while you sleep?', 'Что мне делать, пока ты спишь?'),
    ('last.reply', 'Keep watch.', 'Сторожить.'),
    # what he asks
    ('q.killed_last', 'What killed you last?', 'Что убило тебя в последний раз?'),
    ('q.deaths', 'How many times have you died?', 'Сколько раз тебе пришлось умереть?'),
    ('q.killed', 'Who do you kill most often?', 'Кто чаще всего гибнет от твоей руки?'),
    ('q.killed_by', 'Who kills you most often?', 'Кто убивает тебя чаще всего?'),
    ('q.killed_latest', 'Who was the last to die by your hand?', 'Кто последним погиб от твоей руки?'),
    ('q.tamed', 'Who was the first animal you tamed?', 'Кто был твоим первым питомцем?'),
    ('q.bred', 'How many young animals were born thanks to you?', 'Сколько детёнышей родилось благодаря тебе?'),
    ('q.fish', 'How many fish have you caught?', 'Сколько рыбы тобой поймано?'),
    ('q.mined', 'What have you dug up most of?', 'Чего тобой накопано больше всего?'),
    ('q.crafted', 'What have you made most of?', 'Чего твои руки сделали больше всего?'),
    ('q.eaten', 'What do you eat most often?', 'Что ты ешь чаще всего?'),
    ('q.broken', 'What do you wear out most often?', 'Что чаще всего ломается у тебя в руках?'),
    ('q.rode', 'What has carried you the farthest?', 'Что унесло тебя дальше всего?'),
    ('q.days', 'How many days have you lived in this world?', 'Сколько дней ты живёшь в этом мире?'),
    ('q.beds', 'How many times have you slept in a bed?', 'Сколько раз тебе случалось уснуть в кровати?'),
    ('q.sleepless', 'How many nights in a row have you gone without sleep?', 'Сколько ночей подряд тебе случалось не спать?'),
    ('q.bed', 'What colour is your bed?', 'Какого цвета твоя кровать?'),
    ('q.chest', 'What is there most of in the chest by your bed?', 'Чего больше всего в сундуке у твоей кровати?'),
    ('q.pet.cat', 'What is your cat called?', 'Как зовут твою кошку?'),
    ('q.pet.wolf', 'What is your dog called?', 'Как зовут твою собаку?'),
    ('q.pet.parrot', 'What is your parrot called?', 'Как зовут твоего попугая?'),
    ('q.mornings', 'How many false mornings have you seen through?', 'Сколько ложных пробуждений тобой распознано?'),
    ('q.terror', 'How many times have you beaten the Night Terror?', 'Сколько раз тобой побеждён Ночной кошмар?'),
    ('q.sleeps', 'How many nights have you spent in dreams?', 'Сколько ночей тебе снились сны?'),
    ('q.odd', 'Which of these has already been wrong in your house?', 'Что из этого уже бывало не так у тебя дома?'),
    ('q.beast', 'What are you when you look through other eyes?', 'Кем ты становишься, когда смотришь чужими глазами?'),
    # and what can be answered
    ('a.none', 'None', 'Нисколько'), ('a.about', 'About %s', 'Около %s'),
    ('a.death.never', 'Nothing yet', 'Пока ничего'), ('a.death.fall', 'A fall', 'Падение с высоты'), ('a.death.lava', 'Lava', 'Лава'), ('a.death.fire', 'Fire', 'Огонь'), ('a.death.water', 'Water', 'Вода'),
    ('a.death.blast', 'An explosion', 'Взрыв'), ('a.death.hunger', 'Hunger', 'Голод'), ('a.death.void', 'The void', 'Пустота'), ('a.death.wall', 'Suffocation', 'Удушье'), ('a.death.cold', 'Cold', 'Холод'),
    ('a.death.thorns', 'Thorns', 'Шипы'), ('a.death.lightning', 'Lightning', 'Молния'), ('a.death.blow', 'A blow', 'Чей-то удар'),
    ('a.beast.cat', 'A cat', 'Кошкой'), ('a.beast.dog', 'A dog', 'Собакой'), ('a.beast.parrot', 'A parrot', 'Попугаем'), ('a.beast.mouse', 'A mouse', 'Мышью'),
]
for k, en, ru in TALK:
    t('talk.dreamrift.' + k, en, ru)
