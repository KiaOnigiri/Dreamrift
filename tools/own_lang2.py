# The words of the wing beyond the hundredth number. Read at the end of own_lang.py, in its names.
for n, en, ru in [
        ('wing_postcard', 'Postcard', 'Открытка'), ('wing_case', 'Cloakroom Suitcase', 'Чемодан с камерой хранения'), ('wing_view', 'Window with a View', 'Окно с видом'), ('wing_chain', 'Door Chain', 'Дверная цепочка'),
        ('wing_tag', 'Brass Tag "13"', 'Латунная бирка «13»')]:
    ti(n, en, ru)
tb('wing_gift', 'Parcel', 'Посылка')
tb('wing_exit', 'Exit Sign', 'Указатель выхода')
t(f'tooltip.{M}.wing_view', 'Pair %s', 'Пара %s')
for n, en, ru in [('wing_view', 'Window with a View', 'Окно с видом'), ('wing_chain', 'Door Chain', 'Дверная цепочка'), ('wing_cat', 'Cat Thirteen', 'Кот Тринадцатый'), ('wing_door', 'Revolving Door', 'Вращающаяся дверь')]:
    t(f'entity.{M}.{n}', en, ru)
for _l in '''
ambient.wing.step_behind | Footsteps behind you | Шаги за спиной
ambient.wing.turned | Somebody gasps | Кто-то ахает
ambient.wing.vacated | Room is vacated | Номер освобождают
block.wing_gift.open | Parcel opens | Посылка открывается
block.wing_chain.holds | Door chain holds | Дверная цепочка держит
block.wing_chain.slide | Door chain slides | Дверная цепочка скользит
block.wing_view.wake | Window clears | Окно проясняется
item.wing_postcard.turn | Postcard turns over | Открытку переворачивают
item.wing_tag.clink | Tag clinks | Бирка звякает
entity.wing_door.rise | Revolving door rises | Вращающаяся дверь всплывает
entity.wing_door.turn | Revolving door turns | Вращающаяся дверь крутится
entity.wing_door.sink | Revolving door sinks | Вращающаяся дверь тонет
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'subtitles.{M}.{_k}', _e, _r)

# ---------------------------------------------------------------- the guest book
for k, en, ru in [('ever', 'All time', 'За всё время'), ('night', 'One night', 'За одну ночь'), ('rooms', 'Rooms', 'Номеров'), ('said', 'Comments', 'Отзывы'), ('day', 'Day %s', 'День %s')]:
    t(f'screen.{M}.hotel_book.{k}', en, ru)
t(f'command.{M}.guestbook.erased', "%s's comment has been erased from the guest book", 'Отзыв игрока %s удалён из гостевой книги')
t(f'command.{M}.guestbook.nothing', '%s has no comment in the guest book', 'В гостевой книге нет отзыва игрока %s')

# ---------------------------------------------------------------- for whoever writes rooms
for k, en, ru in [('rooms', 'Hotel rooms: %s, problems: %s', 'Комнат отеля: %s, замечаний: %s'), ('room.none', 'There is no hotel room %s', 'Нет комнаты отеля %s'),
                  ('room.outside', 'This command only works in the hotel', 'Команда работает только в отеле'), ('room.not_here', 'The next door cannot be changed from here', 'Отсюда следующую дверь изменить нельзя'),
                  ('room.set', 'The next door leads to %s', 'Следующая дверь ведёт в %s')]:
    t(f'command.{M}.hotel.{k}', en, ru)

# ---------------------------------------------------------------- the booklet "House Rules": what can be untrue in a room besides its own
for k, en, ru in [
        ('wing_waltz', 'If a waltz is heard in the room, move only while it plays.', 'Если в номере слышен вальс, двигайтесь, только пока он играет.'),
        ('wing_steps', 'If somebody is walking behind you, do not look back.', 'Если за вами идут, не оборачивайтесь.'),
        ('wing_clock', 'If a clock strikes, leave the room before the thirteenth stroke. With every stroke a lamp goes out.', 'Если бьют часы, выйдите из номера до тринадцатого удара. С каждым ударом гаснет лампа.'),
        ('wing_dark', 'These lamps burn only while nobody moves.', 'Эти лампы горят, только пока никто не движется.'),
        ('wing_feather', 'In this room you weigh almost nothing. Hold on to your hat.', 'В этом номере вы почти ничего не весите. Придерживайте шляпу.'),
        ('wing_liar', 'If there is one door too many, count. The number of the right one follows.', 'Если дверей больше, чем нужно, считайте. Номер верной идёт следующим.')]:
    t(f'hotel.{M}.rule.{k}', en, ru)

# ---------------------------------------------------------------- the postcards: what is printed under the picture, and what is written on the back. Ten are his. The last is hers
_CARDS = [
    ('The Thirteenth Hour Hotel, from the street', 'Отель «Тринадцатый час». Вид с улицы',
     'My dear. The doctor says you are only fast asleep. I am a clockmaker, I can count, and between midnight and one I have found an hour too many. There is nobody in it but you. A girl ought not to be alone in an empty hour, so I have put up a house there. Ten rooms so far, and a hall with a fire. Papa',
     'Милая моя. Доктор говорит, что ты просто крепко спишь. Я часовщик, я умею считать, и между полуночью и часом ночи я нашёл лишний час. В нём никого, только ты. Негоже девочке одной в пустом часу, поэтому я поставил там дом. Пока десять комнат и холл с камином. Папа'),
    ('Second floor, corridor', 'Второй этаж. Коридор',
     'Yours is number thirteen, with a window full of stars. You always liked that number, to spite your grandmother. The cat came by himself and will not leave. I have hung a tag on his collar but had no time to strike the number on it: he will not sit still. Sleep. I am near. That is me ticking behind the wall.',
     'Твоя комната тринадцатая, с окном на звёзды. Ты всегда любила это число назло бабушке. Кот пришёл сам и уходить не хочет. Я повесил ему на ошейник бирку, а число выбить не успел: он не сидит смирно. Спи. Я рядом, это я тикаю за стенкой.'),
    ('Third floor, the laundry', 'Третий этаж. Прачечная',
     'We have guests. It turns out that a good many people get lost in this hour. I have taken on a matron: she tucks them in and sees to it that nobody is woken. She overdoes it, but the linen is as white as snow. Yours is changed every evening, the set with the blue hem.',
     'У нас появились постояльцы. Оказывается, в этом часу теряется много народу. Я нанял кастеляншу: она подтыкает одеяла и следит, чтобы никого не разбудили. Перегибает палку, зато бельё белое как снег. Тебе каждый вечер стелят свежее, с синей каймой.'),
    ('Fourth floor, the baths', 'Четвёртый этаж. Купальня',
     'It rained all night, and I had forgotten to shut a window again. The fourth floor is waist deep. The guests do not complain: they have overslept and have not noticed. One of them sleeps in his armchair, and the armchair floats. You would have laughed. I sat up and listened in case you did.',
     'Всю ночь лил дождь, а я опять забыл закрыть окно. На четвёртом этаже теперь по пояс. Постояльцы не жалуются: они заспались и не заметили. Один спит в кресле, а кресло плавает. Ты бы смеялась. Я не ложился, слушал, не засмеёшься ли.'),
    ('Fifth floor, seen from below', 'Пятый этаж. Вид снизу',
     'Do you remember hanging head down off the sofa and telling me there was more room on the ceiling? I have built the fifth floor that way. The carpenters swore, the stairs had to be hung. The gentleman next door knocks on the wall to ask when it will end. I knock back as many times. It seems to calm him.',
     'Помнишь, ты свешивалась с дивана вниз головой и говорила, что на потолке просторнее? Пятый этаж я построил так. Плотники ругались, лестницу пришлось подвешивать. Сосед стучит в стену, спрашивает, когда это кончится. Я стучу в ответ столько же раз. Его это успокаивает.'),
    ('Sixth floor, the winter garden', 'Шестой этаж. Зимний сад',
     'A tree has taken root in the garden, and doors grow on it. In the evening the size of a fingernail, by morning the size of a hand. I open every one of them, for behind some door you may be awake already. So far there has been another corridor each time. Never mind. I build faster than they grow.',
     'В саду прижилось дерево, на котором растут двери. Вечером с ноготь, к утру с ладонь. Я открываю каждую: вдруг за какой-нибудь ты уже проснулась. Пока за всеми был ещё один коридор. Ничего. Я строю быстрее, чем они растут.'),
    ('Seventh floor, evening lights', 'Седьмой этаж. Вечернее освещение',
     'The lamps go out by themselves now, one after another, from the stairs to your door. It is not the wiring, it is me: I am getting old. I have made a clock to keep the house when I am gone, a tall one, in tails. It can bow. I have taught it to count and to look after the guests. To say goodbye I have not taught it yet.',
     'Лампы теперь гаснут сами, одна за другой, от лестницы к твоей двери. Это не проводка, это я старею. Я собрал часы, которые присмотрят за домом без меня: высокие, во фраке. Умеют кланяться. Я научил их считать и беречь гостей. Прощаться пока не научил.'),
    ('Eighth floor, the cloakroom', 'Восьмой этаж. Камера хранения',
     'Whatever people lose in their dreams ends up in our cloakroom: teeth, examinations, the other boot. Your mitten was there too, on shelf thirteen. It was warm. So you had been there not long before. So you walk about the house while I am asleep. Do mind the stairs.',
     'Всё, что люди теряют во сне, попадает к нам в камеру хранения: зубы, экзамены, второй ботинок. Там лежала и твоя варежка, на полке тринадцать. Она была тёплая. Значит, ты заходила совсем недавно. Значит, ты гуляешь по дому, пока я сплю. Осторожнее на лестнице.'),
    ('Ninth floor, the echo', 'Девятый этаж. Эхо',
     'On the ninth floor you hear yourself five seconds late. I said, "Good night." Five seconds later somebody said it back, and it was not my voice. I sat there till morning and said it again and again, but nobody else answered. The floor is like ice. I have laid a carpet, in case you come barefoot.',
     'На девятом этаже слышишь сам себя с опозданием на пять секунд. Я сказал: «Спокойной ночи». Через пять секунд мне ответили, и голос был не мой. Я просидел там до утра и всё повторял, но больше никто не отозвался. Пол как лёд. Я постелил ковёр: вдруг ты придёшь босиком.'),
    ('Tenth floor, a room', 'Десятый этаж. Номер',
     'Today your bed was empty. The blanket on the floor, the window open, the cat on the sill. You have woken up, and I was so busy building that I did not hear it. I have taken number thirteen off the doors on every floor: nobody is to be put there, you may want it again some day. The clock is in charge. I am off to look for you.',
     'Сегодня твоя кровать пустая. Одеяло на полу, окно открыто, кот на подоконнике. Ты проснулась, а я так увлёкся стройкой, что не услышал. Число тринадцать я снял с дверей на всех этажах: пусть никого туда не селят, вдруг тебе ещё понадобится. Часы остаются за старшего. Я пошёл тебя искать.'),
    ('No. 1313, the view from the window', '№ 1313. Вид из окна',
     'Papa. I woke up, and grew up, and came back for you. I followed your postcards from floor to floor and found you here, asleep in my chair. We are going home. Let the house stand: many people still have a night to wait out. The cat stays, he likes it here. I have struck his number for him, you never had the time. Whoever gets this far, hang it on his collar. And do not forget to wake up.',
     'Папа. Я проснулась, выросла и вернулась за тобой. Шла по твоим открыткам с этажа на этаж и нашла тебя здесь, в моём кресле. Ты спал. Мы идём домой. Дом пусть стоит: многим ещё надо переждать ночь. Кот остаётся, ему тут нравится. Число ему я выбила, ты всё не успевал. Кто дойдёт сюда, повесьте ему на ошейник. И не забудьте проснуться.'),
]
for _i, (_fe, _fr, _be, _br) in enumerate(_CARDS, 1):
    t(f'postcard.{M}.{_i}.front', _fe, _fr)
    t(f'postcard.{M}.{_i}.back', _be, _br)
