# The deeds of the deep: a tab of their own, which is not there till one has gone down for the first time. The game grants them from deep/DeepDeeds.java; none is
# earned by a trigger of its own. Run from gen_data.py after data9.py.
def deep_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.deep.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'deep_buoy', 'task', 'Deep Sleep', 'Глубокий сон', 'Go down the branch of the stream to its end', 'Спуститесь по рукаву потока до конца'),
            ('photo', 'root', 'deep_camera', 'task', 'So as not to forget', 'Чтобы не забыть', 'Take a photograph', 'Сделайте снимок'),
            ('stranger', 'photo', 'deep_photo', 'task', 'One too many', 'Лишний', 'Take a photograph that shows someone who was not there', 'Получите снимок, на котором есть тот, кого не было рядом'),
            ('bell', 'root', 'deep_porthole', 'task', 'Four seats', 'Четыре места', 'Sit down in the diving bell', 'Сядьте в водолазный колокол'),
            ('part', 'bell', 'deep_brass', 'task', 'Rivet by rivet', 'Заклёпка за заклёпкой', 'Buy a part for the bell from the Ferrywoman', 'Установите на колокол любую часть у Паромщицы'),
            ('forgot', 'bell', 'deep_pearl', 'task', 'And who am I?', 'А я кто?', 'Lose all your memory in the water', 'Потеряйте в воде всю память'),
            ('bundle', 'forgot', 'deep_silt', 'task', 'Somebody was here', 'Здесь кто-то был', 'Pick up a bundle of items from the bottom', 'Подберите на дне узел с предметами'),
            ('layer_0', 'bell', 'deep_grass', 'task', 'Under the blanket', 'Под одеялом', 'Leave the bell in the Twilight', 'Выйдите из колокола в Сумерках'),
            ('quiet', 'layer_0', 'deep_lamp', 'task', 'Hush', 'Тише', 'Swim quietly until a lamplighter follows you', 'Плывите спокойно, пока за вами не поплывёт светильница'),
            ('name_back', 'layer_0', 'deep_net', 'task', 'On the tip of the tongue', 'Вертится на языке', 'Catch the letter fish that stole the name of an item', 'Поймайте рыб-букв, укравших название предмета'),
            ('dome', 'layer_0', 'deep_dome', 'task', 'Home is where the air is', 'Дом там, где воздух', 'Place a dome on the bottom', 'Поставьте купол на дне'),
            ('gift_0', 'layer_0', 'deep_her_umbrella', 'goal', 'It never rains here', 'Дождя здесь не бывает', 'Return the umbrella to the Ferrywoman', 'Верните Паромщице её зонт'),
            ('layer_1', 'gift_0', 'deep_window', 'task', 'The tea is still warm', 'Чай ещё тёплый', 'Leave the bell on the Street', 'Выйдите из колокола на Улице'),
            ('gift_1', 'layer_1', 'deep_tag', 'goal', 'What shall I call you?', 'Как тебя зовут?', 'Give a name to a nameless diver', 'Дайте имя водолазу без имени'),
            ('named', 'gift_1', 'deep_suit_boots', 'goal', 'Roll call', 'Перекличка', 'Give names to all four divers of the Street', 'Дайте имена всем четырём водолазам Улицы'),
            ('suit', 'named', 'deep_suit_helmet', 'goal', 'Dressed for the depth', 'Одет по глубине', 'Wear a full diving suit', 'Наденьте полный водолазный костюм'),
            ('arm', 'gift_1', 'deep_ship_bell', 'task', 'A long arm', 'Длинная рука', 'Lift a heavy item with the arm of the bell', 'Поднимите тяжёлый предмет рукой колокола'),
            ('last_note', 'layer_1', 'deep_piano', 'goal', 'The last note', 'Последняя нота', 'Play the last note of the tune on the piano of the Street', 'Сыграйте на рояле Улицы последнюю ноту мелодии'),
            ('layer_2', 'gift_1', mc('bone_block'), 'task', 'Where whales lie down', 'Где ложатся киты', "Leave the bell in the Whales' Graveyard", 'Выйдите из колокола на Кладбище китов'),
            ('gift_2', 'layer_2', 'deep_whale_shell', 'challenge', 'It remembered', 'Он вспомнил', 'Plant deep grass on all five ribs of the Fallen Whale', 'Посадите глубинную траву на все пять рёбер Падшего кита'),
            ('song', 'gift_2', 'deep_whale_shell', 'task', 'A song to take along', 'Песня с собой', 'Use a whale shell', 'Используйте китовую раковину'),
            ('layer_3', 'gift_2', 'deep_anchor', 'task', 'Moored', 'На привязи', 'Leave the bell in the Forest of Anchors', 'Выйдите из колокола в Лесу якорей'),
            ('dreams', 'layer_3', 'deep_dream', 'goal', "Other people's dreams", 'Чужие сны', 'Listen to all eight kinds of tethered dreams in one sleep', 'Послушайте за один сон все восемь видов снов на привязи'),
            ('anchorman', 'layer_3', 'deep_shackle', 'task', 'Weigh anchor', 'Якорь поднят', 'Defeat an anchorman', 'Победите якорника'),
            ('own_anchor', 'anchorman', 'deep_anchor_iron', 'goal', 'Hoist with his own anchor', 'Свой же якорь', 'Break the link of the chain or strike while the anchor is lifted', 'Перебейте звено цепи или ударьте, пока якорь поднят'),
            ('harpoon', 'layer_3', 'deep_harpoon', 'task', 'Stay a while', 'Побудь тут', 'Hold a large creature with the harpoon of the bell', 'Удержите крупное существо гарпуном колокола'),
            ('gift_3', 'anchorman', 'deep_tether', 'challenge', 'Sleep well', 'Спи спокойно', "Bring the Ferrywoman's dream to its anchor", 'Приведите сон Паромщицы к его якорю'),
            ('layer_4', 'gift_3', 'deep_black_silt', 'task', 'Can you hear it?', 'Слышишь?', 'Leave the bell in the Silence', 'Выйдите из колокола в Безмолвии'),
            ('silence_bottle', 'layer_4', 'deep_silence_bottle', 'task', 'Not a sound', 'Ни звука', 'Fill a bottle with silence', 'Наберите тишину в бутылку'),
            ('goldfish', 'layer_4', 'deep_goldfish_bowl', 'task', 'Have we met?', 'Мы знакомы?', 'Buy something from the Goldfish before she forgets you', 'Купите что-нибудь у Золотой рыбки, пока она вас не забыла'),
            ('read_first', 'layer_4', mc('name_tag'), 'goal', 'Mind the spelling', 'Проверяйте ошибки', "Come close to an Angler's light and leave unbitten", 'Подойдите к огоньку удильщика и уйдите неукушенным'),
            ('lure', 'read_first', 'deep_lure', 'goal', 'Lights out', 'Погасили свет', "Knock the light off an Angler's rod", 'Сбейте огонёк с удочки удильщика'),
            ('passed', 'layer_4', 'deep_lamp', 'goal', 'Nobody here', 'Никого нет дома', 'Let the Passing One go by without being noticed', 'Дайте Проплывающему пройти мимо и не заметить вас'),
            ('gift_4', 'layer_4', 'deep_phone', 'challenge', 'Wrong number', 'Ошиблись номером', 'Answer the telephone and listen to the end', 'Снимите трубку телефона и дослушайте до конца'),
            ('awake', 'dome', 'deep_pearl_table', 'task', 'Good morning', 'Доброе утро', 'Wake an item at a pearl table in a dome', 'Разбудите вещь на жемчужном столе в куполе'),
            ('remembers', 'awake', mc('iron_sword'), 'task', 'It has lived', 'Есть что вспомнить', 'Choose the first memory for an item', 'Выберите вещи первое воспоминание'),
            ('knows_you', 'remembers', mc('shield'), 'goal', 'Nobody but me', 'Только в моих руках', 'Choose a second memory for an item', 'Выберите вещи второе воспоминание'),
            ('speaks', 'knows_you', mc('amethyst_shard'), 'challenge', 'Did you say something?', 'Ты что-то сказал?', 'Choose a third memory for an item', 'Выберите вещи третье воспоминание'),
            ('washed', 'remembers', mc('water_bucket'), 'task', 'A clean slate', 'С чистого листа', 'Leave a woken item overnight in the water of the Forest of Anchors or deeper', 'Оставьте разбуженную вещь на ночь в воде Леса якорей или глубже'),
            ('found_again', 'awake', mc('chest'), 'goal', 'There you are', 'Вот ты где', 'Find a lost woken item on the floor of the Twilight', 'Найдите на дне Сумерек потерянную разбуженную вещь'),
            ('layer_5', 'gift_4', 'deep_drift', 'task', 'Nobody has walked here', 'Здесь никто не ходил', 'Reach the white plain under the Silence', 'Доберитесь до белой равнины под Безмолвием'),
            ('letter', 'layer_5', 'deep_addressed', 'goal', 'Return to sender', 'Адресат найден', 'Give a letter without a name to the right one', 'Отдайте письмо без имени тому, кому оно написано'),
            ('gift_5', 'letter', mc('rail'), 'challenge', 'All aboard', 'Провожающие', 'See off the train from the halt', 'Проводите поезд с полустанка'),
            ('layer_6', 'gift_5', 'deep_skin', 'task', 'Shh', 'Тс-с', 'Swim into the sea under the sea', 'Войдите в море под морем'),
            ('chain_end', 'layer_6', 'deep_chain', 'goal', 'The end of the chain', 'Конец цепи', 'Take the bell to a depth of 900 blocks', 'Опустите колокол на глубину 900 блоков'),
            ('photo_shown', 'layer_6', 'deep_photo', 'goal', 'Look at this', 'Посмотри сюда', 'Show Insomnia a photograph', 'Покажите Бессоннице снимок'),
            ('wide_awake', 'layer_6', mc('clock'), 'task', 'Wide awake', 'Сна ни в одном глазу', 'Let Insomnia open the eyelid all the way', 'Дайте Бессоннице открыть веко до конца'),
            ('insomnia', 'layer_6', 'deep_lullaby_bell', 'challenge', 'Good night', 'Спокойной ночи', 'Put Insomnia to sleep', 'Усыпите Бессонницу'),
            ('gift_6', 'insomnia', 'deep_folded', 'challenge', 'He sleeps soundly', 'Спит крепко', 'Let the Sleeper sleep on undisturbed', 'Верните Спящему крепкий сон'),
            ('murmur', 'gift_6', 'deep_tin', 'goal', 'Is anyone there?', 'Меня слышно?', 'Tell the Sleeper what the world will dream of', 'Подскажите Спящему, что приснится миру'),
            ('true_name', 'gift_6', mc('name_tag'), 'challenge', "So that's what you're called", 'Так вот как тебя зовут', 'Learn the true name of an item', 'Узнайте настоящее имя вещи')]:
        t(A_ + did + '.title', en, ru)
        t(A_ + did + '.desc', den, dru)
        d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': A_ + did + '.title'}, 'description': {'translate': A_ + did + '.desc'}, 'frame': frame,
                         'show_toast': did != 'root', 'announce_to_chat': False, 'hidden': did == 'stranger'}, 'criteria': never}
        if parent:
            d['parent'] = f'{M}:deep/{parent}'
        else:
            d['display']['background'] = f'{M}:textures/block/deep_copper_plating.png'
        w(f'{D}/{M}/advancements/deep/{did}.json', d)


deep_deeds()
