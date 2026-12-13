# The words of another's memory and of the story of the First Dreamer. Run from gen_data.py after lang5h.py.
t(f'block.{M}.memory_seam', "Seam of Another's Memory", 'Шов чужой памяти')
t(f'block.{M}.memory_heart', "Knot of Another's Memory", 'Узел чужой памяти')
t(f'block.{M}.first_lectern', 'Reading Stand of the Last Pier', 'Пюпитр последней пристани')
t(f'block.{M}.first_dream', 'The First Dream', 'Первая грёза')
item('first_dream', 'The First Dream', 'Первая грёза', 'Set it down in your own dream. Touch it once a sleep, and it dreams a little for you.',
     'Поставь в своём сне. Коснись её раз за сон, и она немного погрезит за тебя.')
t(f'entity.{M}.first_dreamer', 'The First Dreamer', 'Первый сновидец')
t(f'place.{M}.last_pier', 'The last pier', 'Последняя пристань')
t(f'place.{M}.maze', "Another's memory", 'Чужая память')
for key, en, ru in [
        ('maze.enter', "Another's memory. These walls remember someone, and it is not you", 'Чужая память. Эти стены кого-то помнят, и не тебя'),
        ('maze.firm', "Another's memory cannot be taken apart", 'Чужую память не разобрать'),
        ('maze.heart', 'The knot comes loose. The memory gives up what it still held', 'Узел распускается. Память отдаёт то, что ещё держала'),
        ('maze.again', 'This memory has already given you what it held', 'Эта память уже отдала тебе то, что держала'),
        ('page.found', 'You have come upon a page of an old story: %s. Read it.', 'Тебе попалась страница старой истории: %s. Прочти её.'),
        ('story.whole', 'All twelve pages are read. The story names an island beyond the Source, and the way to the last pier before it is on your moon compass now.',
         'Все двенадцать страниц прочитаны. История называет остров за Истоком, и путь к последней пристани перед ним теперь записан на твоём лунном компасе.'),
        ('first.veil', 'You look at the island and cannot keep it in your eyes. It is known only to one who has read whose it is',
         'Ты смотришь на остров и не можешь удержать его в глазах. Его узнаёт только тот, кто дочитал, чей он'),
        ('first.stand_blank', 'A reading stand, and nothing on it. Twelve pages were meant to lie here', 'Пюпитр, и на нём пусто. Здесь должны лежать двенадцать страниц'),
        ('first.stand_short', 'You have not read it all: %s pages of %s. The bridge is woven of all twelve', 'Ты прочёл не всё: страниц %s из %s. Мост ткётся из всех двенадцати'),
        ('first.bridge', 'You say the twelve pages over the stand. A bridge is woven of what you have read', 'Ты повторяешь над пюпитром двенадцать страниц. Из прочитанного ткётся мост'),
        ('first.bridge_stands', 'The bridge already stands', 'Мост уже стоит'),
        ('first.says.1', '«You came over a bridge of pages. So they are still read.»', '«Ты пришёл по мосту из страниц. Значит, их ещё читают.»'),
        ('first.says.2', '«I went too far up. From here no river carries one back.»', '«Я ушёл слишком далеко вверх. Отсюда ни одна река не несёт обратно.»'),
        ('first.says.3', '«Does my body still breathe? Then it dreams without me. And that dream is hungry.»', '«Моё тело ещё дышит? Значит, оно видит сон без меня. И этот сон голоден.»'),
        ('first.says.4', '«You have not brought the way back. Only a weaver brings that.»', '«Дорогу назад ты не принёс. Её приносит только ткач.»'),
        ('first.says.5', '«Do they still burn candles at my head, down there?»', '«Там, внизу, у моего изголовья ещё жгут свечи?»'),
        ('first.says.6', '«Go while your bridge stands. I am used to waiting.»', '«Иди, пока стоит твой мост. Я привык ждать.»'),
        ('first.gift', 'He opens his hand. In it is a small light: the first dream he ever carried out of sleep. «It does not light my way any more. Take it.»',
         'Он разжимает ладонь. В ней маленький свет: первая грёза, которую он когда-то вынес из сна. «Мне она больше не светит. Возьми.»'),
        ('first.keep', 'The first dream has dreamt for you: %s dreams', 'Первая грёза погрезила за тебя: грёз %s'),
        ('first.keep_done', 'It has dreamt for you already in this sleep', 'За этот сон она уже погрезила за тебя'),
        ('first.keep_home', 'It dreams only in the dream of its keeper', 'Она грезит только во сне того, кто её хранит')]:
    t(f'message.{M}.{key}', en, ru)

entry('alien_memory', "Another's memory", 'Чужая память',
      "What the Eater bit out of the dreams it passed on its way up, and did not finish. A wide island of the upper reaches with a maze on it, stuck together out of pieces of dreams that were never yours: a hall runs into a cellar, a cellar into a temple. Some walls are seams of thread. Every three quarters of a minute the seams stir, then some come undone and others are drawn tight, and the way you came by is gone; but there is always a way, and no one is ever walled in. The walls cannot be broken. Onirite lies in the floor. In the middle is the knot it is all tied in: touch it, and it gives you once what the memory still holds: dreams, one crystal of raw onirite, a thing or two of the plane, and two times in five a scrap of a rare dream.",
      'То, что Пожиратель откусил от чужих снов по дороге вверх и не доел. Широкий остров в верховьях, и на нём лабиринт, сшитый из кусков снов, которые никогда не были твоими: зал переходит в погреб, погреб в храм. Часть стен здесь швы из нитей. Каждые три четверти минуты швы шевелятся, потом одни распускаются, а другие стягиваются, и дороги, которой ты пришёл, уже нет; но дорога есть всегда, и замуровать здесь никого нельзя. Стены не ломаются. В полу лежит онирит. В середине узел, которым всё это завязано: коснись его, и он один раз отдаст тебе то, что память ещё держит: грёзы, один кристалл сырого онирита, вещь-другую с плана и в двух случаях из пяти обрывок редкого сна.')
t('sonnik.dreamrift.alien_memory.note', 'Knots you have loosed: %s', 'Распущено узлов: %s')
entry('story', 'The First Dreamer', 'Первый сновидец',
      'Twelve pages tell where the Eater of dreams came from. Four lie among the ruins of the plane: one in the first ruin you walk into, and one in every third after it. Four are in the reading rooms, one in each you have not listened to before. Four are kept in the knots of another’s memory. One lies in the dream of an ancient city. A page read stays read, and is written in here after the rest.',
      'Двенадцать страниц рассказывают, откуда взялся Пожиратель снов. Четыре лежат в руинах плана: одна в первой руине, куда ты войдёшь, и по одной в каждой третьей после неё. Четыре в читальнях, по одной в каждой, которую ты ещё не слушал. Четыре хранятся в узлах чужой памяти. Одна лежит во сне древнего города. Прочитанное остаётся прочитанным и вписывается сюда, после всего остального.')
t('sonnik.dreamrift.story.note', 'Pages read: %s of %s', 'Прочитано страниц: %s из %s')
ROMAN = ['I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'XII']
for n, (en, ru) in enumerate(STORY, 1):
    entry(f'page_{n}', f'First Dreamer, {ROMAN[n - 1]}', f'Первый сновидец, {ROMAN[n - 1]}', en, ru)

entry('last_pier', 'The last pier', 'Последняя пристань',
      'Far up, where the rivers begin, past the veil that lets only a Weaver through, one of them has a pier of dreamstone on its bank, with a gate of sleep wood under green copper, and across the void from it lies an island no stream touches. Your moon compass knows the way now. Touch the reading stand: if you have read all twelve pages a bridge is woven to the island, and melts in five minutes; touch the stand again to weave it anew. Anyone who has not read the story through cannot keep the island in their eyes, and finds themselves back on the pier.',
      'Далеко вверху, там, где начинаются реки, за завесой, которая пропускает только Ткача, у одного из потоков на берегу стоит пристань из дрёмокамня с воротами из сонного дерева под зелёной медью, а за пустотой напротив лежит остров, которого не касается ни один поток. Твой лунный компас теперь знает дорогу. Коснись пюпитра: если ты прочёл все двенадцать страниц, к острову соткётся мост, и через пять минут он растает; коснись ещё раз, и он соткётся снова. Тот, кто не дочитал историю, не может удержать остров в глазах и оказывается снова на пристани.')
entry('first_island', 'The island beyond the Source', 'Остров за Истоком',
      'What is left of a room: a floor, broken walls of timber and plaster with a window of moon glass, a shelf with a candle, a stone bed like the one in the crypt, a headboard older than any other, and one old tree that has grown through the wall and over all of it. He sits under the tree, as the last page says, and waits for someone to bring him the way back. Speak to him and he answers. The first time he gives away the first dream he ever carried out of sleep. Set it down in your own dream: once a sleep it dreams five dreams for you.',
      'То, что осталось от комнаты: пол, обломки стен из бруса и штукатурки с окном лунного стекла, полка со свечой, каменное ложе, как в крипте, изголовье старше всех прочих и одно старое дерево, которое проросло сквозь стену и накрыло всё это. Он сидит под деревом, как и сказано на последней странице, и ждёт, что кто-то принесёт ему дорогу назад. Заговори с ним, и он ответит. В первый раз он отдаёт первую грёзу, которую когда-то вынес из сна. Поставь её в своём сне: раз за сон она грезит за тебя пять грёз.')
t('sonnik.dreamrift.first_island.note', 'Nights you have come to him: %s', 'Ночей, когда ты к нему приходил: %s')

for key, en, ru in [
        ('plane.maze_enter', "Another's memory stirs", 'Шевелится чужая память'), ('plane.maze_whisper', 'Voices behind a wall', 'Голоса за стеной'),
        ('plane.maze_stir', 'Seams stir', 'Шевелятся швы'), ('plane.maze_shift', 'The maze turns', 'Лабиринт перестраивается'), ('plane.maze_heart', 'A knot comes loose', 'Распускается узел'),
        ('dream.page_found', 'A page writes itself', 'Страница пишет себя'), ('dream.story_whole', 'A story comes whole', 'История сложилась'),
        ('plane.veil_turn', 'An island turns someone back', 'Остров не пускает'), ('plane.first_bridge', 'A bridge is woven', 'Ткётся мост'),
        ('entity.first_dreamer.speak', 'The First Dreamer speaks', 'Первый сновидец говорит'), ('entity.first_dreamer.gift', 'A hand opens', 'Разжимается ладонь')]:
    t(f'subtitles.{M}.{key}', en, ru)
