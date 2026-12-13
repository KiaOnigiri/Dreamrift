# The words of the invasion of nightmares and of the letters in bottles. Run from gen_data.py after lang5l.py.
t(f'entity.{M}.great_nightmare', 'Great Nightmare', 'Большой кошмар')
t(f'entity.{M}.bottle', 'Letter in a Bottle', 'Письмо в бутылке')
for key, en, ru in [
        ('invasion.begins', 'Too many nightmares have been left unbeaten. A Great Nightmare is abroad on the plane, and while it lives there are fewer dreams in every dream.',
         'Непобеждённых кошмаров накопилось слишком много. По плану идёт Большой кошмар, и пока он жив, грёз во всех снах меньше.'),
        ('invasion.abroad', 'A Great Nightmare is abroad on the plane. There are fewer dreams in this dream for it.', 'По плану идёт Большой кошмар. Из-за него в этом сне меньше грёз.'),
        ('invasion.near', 'The Great Nightmare is near', 'Большой кошмар рядом'),
        ('invasion.share', 'The Great Nightmare has fallen. Your share: %s dreams and %s trophies of nightmare', 'Большой кошмар пал. Твоя доля: %s грёзы и %s трофея кошмара'),
        ('invasion.share_essence', 'The Great Nightmare has fallen. Your share: %s dreams, %s trophies of nightmare, and the essence of a rare dream',
         'Большой кошмар пал. Твоя доля: %s грёзы, %s трофея кошмара и эссенция редкого сна'),
        ('invasion.ends', 'The Great Nightmare has fallen. It was beaten by: %s. Dreams are whole again.', 'Большой кошмар пал. Его победили: %s. Сны снова полны.'),
        ('star.great', 'A star for the constellations: the Great Nightmare is beaten', 'Звезда для созвездий: Большой кошмар побеждён'),
        ('bottle.cast', 'The stream takes the bottle', 'Поток уносит бутылку'),
        ('bottle.not_plane', 'A letter is let go down a stream of the plane', 'Письмо пускают по потоку на плане снов'),
        ('bottle.no_stream', 'There is no stream near enough', 'Рядом нет потока'),
        ('bottle.own', 'Your own letter. It is in your hand again', 'Твоё собственное письмо. Оно снова у тебя в руке'),
        ('bottle.reads', 'In the bottle is a letter: «%s» — %s', 'В бутылке письмо: «%s» — %s'),
        ('bottle.reads_old', 'In the bottle is a note, faded with age: «%s»', 'В бутылке выцветшая от времени записка: «%s»'),
        ('bottle.was_read', 'Your letter in a bottle has been read by %s', 'Твоё письмо в бутылке прочёл игрок %s')]:
    t(f'message.{M}.{key}', en, ru)
t(f'command.{M}.invasion.on', 'Invasions of nightmares are on', 'Нашествия кошмаров включены')
t(f'command.{M}.invasion.off', 'Invasions of nightmares are off; if a Great Nightmare was abroad, it is gone', 'Нашествия кошмаров выключены; если по плану шёл Большой кошмар, его больше нет')
t(f'screen.{M}.letter', 'A letter for the bottle', 'Письмо для бутылки')
t(f'screen.{M}.letter.hint', 'A few words for whoever finds the bottle. Whoever it is will see your name under them.', 'Несколько слов тому, кто найдёт бутылку. Под ними он увидит твоё имя.')

for n, (en, ru) in enumerate([
        ('The streams all run one way in the end: to the middle of the plane. Let a bottle go, and that is where it is bound.', 'Все потоки в конце концов текут в одну сторону: к середине плана. Пусти бутылку, и она поплывёт туда.'),
        ('Where the fireflies lie dark, something walked before you. I went the other way.', 'Где светляки лежат погасшие, там до тебя кто-то прошёл. Я пошёл в другую сторону.'),
        ('A quiet backwater saved me twice. They do not come in there.', 'Тихая заводь спасла меня дважды. Туда они не заходят.'),
        ('I counted islands until I fell asleep inside my sleep. Do not count islands.', 'Я считал острова, пока не уснул внутри сна. Не считай острова.'),
        ('The Sandman never says where he gets his sand. I have stopped asking.', 'Песочник не говорит, где берёт песок. Я перестал спрашивать.'),
        ('The further up the streams, the worse the company. The ore is worth it.', 'Чем выше по потокам, тем хуже попутчики. Руда того стоит.'),
        ('Whoever finds this: I was here, I was asleep, and it was beautiful.', 'Кто бы это ни нашёл: я был здесь, я спал, и это было красиво.'),
        ('I let a bottle go every night. This is the ninth. Nobody answers, and I go on writing.', 'Я пускаю по бутылке каждую ночь. Эта девятая. Никто не отвечает, а я всё пишу.'),
        ('The whales do not mind being stood on. I asked.', 'Киты не против, когда на них стоят. Я спрашивал.'),
        ('Somewhere the first of us is still asleep. Walk softly.', 'Где-то до сих пор спит первый из нас. Ступай тише.'),
        ('Do not strike a lost dream. Touch it, and it will follow you.', 'Не бей заблудший сон. Коснись его, и он пойдёт за тобой.'),
        ('The plane is as far across as the waking world. Remember that before you set out on foot.', 'План в поперечнике такой же, как явь. Вспомни об этом, прежде чем идти пешком.')]):
    t(f'letter.{M}.old.{n}', en, ru)

item('letter_bottle', 'Bottle for a Letter', 'Бутылка для письма', 'Use it to write a few words. A written bottle is let go down a stream of the plane.', 'Используй, чтобы написать несколько слов. Бутылку с письмом пускают по потоку на плане.')
t(f'item.{M}.letter_bottle.written', 'Letter in a Bottle', 'Письмо в бутылке')
t(f'item.{M}.letter_bottle.written.hint', 'Use it by a stream of the plane to let it go. Sneak and use it to write it over.', 'Используй у потока на плане, чтобы пустить по течению. Используй крадучись, чтобы переписать.')

entry('invasion', 'Invasion of nightmares', 'Нашествие кошмаров',
      "Nightmares that are not beaten do not go away. Every villager or pet whose sleep turns bad is counted, one for each, for the whole server; a nightmare of your own that you were driven out of and did not solve counts for three. A sleeper healed takes one off the count, a nightmare of your own solved takes three. When the count comes to twelve, a Great Nightmare is abroad on the plane. It comes up in the lower reaches if anyone is walking there, and otherwise where the walkers are, and goes from rift to rift. While it lives, two dreams of every five are missing from every dream. It is fought together. When it falls, everyone who struck it has thirty-two dreams and two trophies of nightmare, and one time in four the essence of a rare dream (one who is not dreaming at that hour has it on next falling asleep); the count begins again from nothing, and for three days nothing is counted. Players who have not taken up dreaming are not told of it and not touched by it, and a server may turn invasions off.",
      'Непобеждённые кошмары никуда не деваются. Каждый житель или питомец, чей сон стал дурным, идёт в общий счёт сервера за одного; твой собственный кошмар, из которого тебя выгнали и который ты не разгадал, идёт за трёх. Вылеченный спящий снимает со счёта одного, разгаданный собственный кошмар снимает трёх. Когда счёт доходит до двенадцати, по плану идёт Большой кошмар. Он появляется в низовьях, если там кто-то ходит, а если нет, то там, где есть сновидцы, и идёт от разлома к разлому. Пока он жив, из каждых пяти грёз в каждом сне не хватает двух. Бьют его сообща. Когда он падёт, каждый, кто его ударил, получит тридцать две грёзы и два трофея кошмара, а в одном случае из четырёх ещё и эссенцию редкого сна (кто в этот час не спит, получит своё, когда уснёт в следующий раз); счёт начнётся с нуля, и три дня в него ничего не идёт. Игрокам, которые не занялись сновидением, о нём не сообщают, и их он не трогает, а сервер может нашествия отключить.')
t('sonnik.dreamrift.invasion.note', 'Great Nightmares you had a hand in beating: %s. The count of the server now: %s of %s', 'Больших кошмаров побеждено с твоим участием: %s. Счёт сервера сейчас: %s из %s')
t('sonnik.dreamrift.invasion.note_abroad', 'A Great Nightmare is abroad on the plane now. Beaten with your hand in it before: %s', 'Большой кошмар сейчас идёт по плану. Побеждено с твоим участием раньше: %s')
entry('bottles', 'Letters in bottles', 'Письма в бутылках',
      "A bottle for a letter is made on the dreamer's workbench, two at a time, of a piece of moon glass and a dream. Use it and write a few words, up to ninety-six letters; then use it by a stream of the plane, and the stream takes it. From then on the streams keep your letter, and now and then a bottle with it drifts past some other walker; three may read it, and after the third it is gone. A bottle that comes down the stream to you is taken with a touch: you read the letter, the first time it gives you two to four dreams, and the empty bottle is yours for a letter of your own. No more than two come to you in one sleep. When the streams hold no letter of another's that you have not read, they carry the notes of dreamers who walked here before you: there are twelve of them.",
      'Бутылку для письма делают на верстаке сновидца, сразу две, из куска лунного стекла и грёзы. Используй её и напиши несколько слов, до девяноста шести знаков; потом используй у потока на плане, и поток её унесёт. С этого часа твоё письмо хранят потоки, и время от времени бутылка с ним проплывает мимо какого-нибудь другого сновидца; прочесть его могут трое, после третьего оно пропадает. Бутылку, которая приплыла к тебе, берут касанием: ты читаешь письмо, в первый раз оно даёт от двух до четырёх грёз, а пустая бутылка остаётся тебе под собственное письмо. За один сон к тебе приплывёт не больше двух. Когда у потоков нет для тебя непрочитанного чужого письма, они носят записки сновидцев, ходивших здесь до тебя: их двенадцать.')
t('sonnik.dreamrift.bottles.note', 'Letters you have let go: %s. Bottles you have opened: %s. Times your letters were read: %s', 'Отпущено писем: %s. Открыто бутылок: %s. Твои письма прочли раз: %s')

for key, en, ru in [('entity.great_nightmare.roar', 'The Great Nightmare roars', 'Ревёт Большой кошмар'), ('plane.invasion_begins', 'Something vast wakes', 'Просыпается что-то огромное'),
                    ('plane.invasion_ends', 'A great weight lifts', 'Спадает большая тяжесть'), ('item.letter_bottle.write', 'A letter is written', 'Пишется письмо'),
                    ('item.letter_bottle.cast', 'A bottle is let go', 'Бутылка пущена по течению'), ('item.letter_bottle.open', 'A bottle is uncorked', 'Откупорена бутылка')]:
    t(f'subtitles.{M}.{key}', en, ru)
