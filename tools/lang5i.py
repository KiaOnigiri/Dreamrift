# The words of another's memory and of the story of the First Dreamer. Run from gen_data.py after lang5h.py.
t(f'block.{M}.memory_seam', "Seam of Another's Memory", 'Шов чужой памяти')
t(f'block.{M}.memory_heart', "Knot of Another's Memory", 'Узел чужой памяти')
t(f'block.{M}.first_lectern', 'Reading Stand of the Last Pier', 'Пюпитр последней пристани')
t(f'block.{M}.first_dream', 'The First Dream', 'Первая грёза')
item('first_dream', 'The First Dream', 'Первая грёза')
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

t('sonnik.dreamrift.alien_memory.note', 'Knots you have loosed: %s', 'Распущено узлов: %s')
t('sonnik.dreamrift.story.note', 'Pages read: %s of %s', 'Прочитано страниц: %s из %s')
t('sonnik.dreamrift.first_island.note', 'Nights you have come to him: %s', 'Ночей, когда ты к нему приходил: %s')

for key, en, ru in [
        ('plane.maze_enter', "Another's memory stirs", 'Шевелится чужая память'), ('plane.maze_whisper', 'Voices behind a wall', 'Голоса за стеной'),
        ('plane.maze_stir', 'Seams stir', 'Шевелятся швы'), ('plane.maze_shift', 'The maze turns', 'Лабиринт перестраивается'), ('plane.maze_heart', 'A knot comes loose', 'Распускается узел'),
        ('dream.page_found', 'A page writes itself', 'Страница пишет себя'), ('dream.story_whole', 'A story comes whole', 'История сложилась'),
        ('plane.veil_turn', 'An island turns someone back', 'Остров не пускает'), ('plane.first_bridge', 'A bridge is woven', 'Ткётся мост'),
        ('entity.first_dreamer.speak', 'The First Dreamer speaks', 'Первый сновидец говорит'), ('entity.first_dreamer.gift', 'A hand opens', 'Разжимается ладонь')]:
    t(f'subtitles.{M}.{key}', en, ru)
