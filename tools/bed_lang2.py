# «Under the bed»: the words of the later nights, in both languages. Run from bed_lang.py.
def bed_words_later():
    I, B, E, S = f'item.{M}.bed_', f'block.{M}.bed_', f'entity.{M}.bed_', f'message.{M}.bed.'
    for k, en, ru in [
            ('black_button', 'Black Button', 'Чёрная пуговица'), ('cup', 'China Cup', 'Фарфоровая чашка'), ('cocoa', 'Cup of Cocoa', 'Чашка какао'), ('needle', 'Needle', 'Игла'), ('scrap', 'Scrap of Cloth', 'Лоскут ткани'),
            ('rapier', 'Needle Rapier', 'Шпага из иглы'), ('fur', 'Tuft of Fur', 'Клок меха'), ('silk', 'Silk', 'Шёлк'), ('hook', 'Bent Pin', 'Гнутая булавка'), ('seed', 'Sunflower Seed', 'Семечка'),
            ('lavender', 'Lavender Sachet', 'Саше лаванды'), ('slippers', 'Slippers', 'Тапочки'), ('parachute', 'Handkerchief Parachute', 'Парашют из платка'), ('grapple', 'Spool with a Pin', 'Катушка с булавкой'),
            ('wear_hat', 'Hat', 'Шляпа'), ('wear_scarf', 'Scarf', 'Шарф'), ('wear_robe', 'Dressing Gown', 'Халат'), ('wear_jumper', 'Jumper', 'Свитер'), ('wear_shirt', 'Shirt', 'Рубашка'), ('wear_belt', 'Belt', 'Ремень'), ('wear_trousers', 'Trousers', 'Брюки'),
            ('vial', 'Vial “Small”', 'Пузырёк «Маленький»'),
            ('badge_4', 'Badge of Courage: the Fourth Night', 'Значок храбрости: четвёртая ночь'), ('badge_5', 'Badge of Courage: the Fifth Night', 'Значок храбрости: пятая ночь'),
            ('badge_6', 'Badge of Courage: the Sixth Night', 'Значок храбрости: шестая ночь'), ('badge_7', 'Badge of Courage: the Seventh Night', 'Значок храбрости: седьмая ночь')]:
        t(I + k, en, ru)
    for k, en, ru in [
            ('sewn_button', 'Black Button', 'Чёрная пуговица'), ('candle', 'Candle Stub', 'Огарок свечи'), ('camphor', 'Mothball', 'Нафталин'), ('camphor_snow', 'Mothball Dust', 'Нафталиновая крошка'), ('looking_glass', 'Looking Glass', 'Зеркало'),
            ('doll_paper', "Doll's House Wallpaper", 'Обои кукольного дома'), ('doll_floor', "Doll's House Floor", 'Пол кукольного дома'), ('doll_rail', 'Banister', 'Перила'), ('doll_step', 'Stair', 'Ступенька'), ('doll_knob', 'Door Knob', 'Дверная ручка'),
            ('doll_flowers', 'Window Box', 'Цветочный ящик'), ('doll_ladder', 'Attic Ladder', 'Лестница на чердак'), ('doll_chair', "Doll's Chair", 'Кукольный стул'), ('doll_stool', "Doll's Stool", 'Кукольный табурет'),
            ('doll_armchair', "Doll's Armchair", 'Кукольное кресло'), ('doll_sofa', "Doll's Sofa", 'Кукольный диван'), ('doll_bed', "Doll's Bed", 'Кукольная кровать'), ('doll_table', "Doll's Table", 'Кукольный стол'),
            ('doll_stand', "Doll's Side Table", 'Кукольный столик'), ('doll_post', 'Bedpost', 'Столбик кровати'), ('doll_cradle', "Doll's Cradle", 'Кукольная колыбель'), ('doll_counter', "Doll's Cupboard", 'Кукольная тумба'),
            ('doll_sink', "Doll's Sink", 'Кукольная раковина'), ('doll_stove', "Doll's Stove", 'Кукольная плита'), ('doll_dresser', "Doll's Dresser", 'Кукольный буфет'), ('doll_tub', "Doll's Bathtub", 'Кукольная ванна'),
            ('doll_vanity', "Doll's Dressing Table", 'Кукольный туалетный столик'), ('doll_press', "Doll's Wardrobe", 'Кукольный шкаф'), ('doll_bookcase', 'Painted Books', 'Нарисованные книги'), ('doll_trunk', "Doll's Trunk", 'Кукольный сундук'),
            ('doll_hatbox', 'Hat Box', 'Шляпная коробка'), ('doll_rolls', 'Rolls of Cloth', 'Рулоны ткани'), ('doll_shelf', "Doll's Shelf", 'Кукольная полка'), ('doll_picture', 'Framed Picture', 'Картина в раме'),
            ('doll_buttons', 'Card of Buttons', 'Картонка с пуговицами'), ('doll_plates', 'Laid Plates', 'Накрытые тарелки'), ('doll_teaset', "Doll's Tea Set", 'Кукольный сервиз'), ('doll_cake', 'Plaster Cake', 'Гипсовый торт'),
            ('doll_roast', 'Plaster Roast', 'Гипсовое жаркое'), ('doll_plant', 'Paper Flowers', 'Бумажные цветы'), ('doll_candles', "Doll's Candlestick", 'Кукольный подсвечник'), ('doll_sconce', "Doll's Wall Candle", 'Кукольная настенная свеча'),
            ('doll_lamp', "Doll's Lamp", 'Кукольная лампа'), ('doll_hearth', 'Paper Fire', 'Бумажный огонь'), ('doll_clock', "Doll's Clock", 'Кукольные часы'), ('doll_rack', "Doll's Coat Stand", 'Кукольная вешалка'),
            ('doll_piano', "Doll's Piano", 'Кукольное пианино'), ('doll_sewing', "Doll's Sewing Machine", 'Кукольная швейная машинка'), ('doll_cutting', 'Cut Cloth', 'Раскроенная ткань'), ('doll_pins', "Doll's Pincushion", 'Кукольная игольница'),
            ('doll_form', "Tailor's Dummy", 'Портновский манекен'), ('doll_mirror', "Doll's Mirror", 'Кукольное зеркало'), ('doll_tiny', "Doll's Doll's House", 'Кукольный дом кукольного дома'), ('doll_blocks', "Doll's Blocks", 'Кукольные кубики'),
            ('doll_glass', 'Magnifying Glass', 'Увеличительное стекло'), ('switch', 'Switch', 'Выключатель'), ('fairy', 'Fairy Lights', 'Гирлянда'), ('star_lamp', 'Star Night Light', 'Ночник со звёздами')]:
        t(B + k, en, ru)
    for k, en, ru in [('doll', 'Doll without an Eye', 'Кукла без глаза'), ('seamstress', 'Seamstress', 'Портниха'), ('moth', 'Moth', 'Моль'), ('hamster', 'Hamster', 'Хомяк'), ('hook', 'Bent Pin', 'Гнутая булавка'), ('sitter', 'The One on the Chair', 'Тот, кто на стуле'), ('hand', 'Hand', 'Рука'), ('bogey', 'Bogeyman', 'Бука')]:
        t(E + k, en, ru)
    t(f'effect.{M}.bed_small', 'Small', 'Маленький')
    t(f'container.{M}.bed.cheeks', "Hamster's Cheeks", 'Щёки хомяка')
    for k, en, ru in [
            ('seamstress.sees', 'I can see now. I mend toys and trade for buttons', 'Теперь вижу. Чиню игрушки и меняю вещи на пуговицы'),
            ('mend_price', 'Repair costs %s buttons', 'Ремонт стоит %s пуговицы'),
            ('wear_put', 'Put into the basket: %s of %s', 'Убрано в корзину: %s из %s'), ('wear_back', 'Clothes returned to the chair', 'Одежда вернулась на стул'),
            ('lost_found', '%s found. It will be under your bed in the morning', 'Найдено: %s. Утром эта вещь будет под вашей кроватью'), ('bogey_far', 'Too far from the face', 'Слишком далеко от морды'), ('bogey_guards', 'The bogeyman now guards your sleep. Nightmares come half as often', 'Бука сторожит ваш сон. Кошмары снятся вдвое реже')]:
        t(S + k, en, ru)
    t(f'companion.{M}.bogey', 'The bogeyman', 'Бука')
    t(S + 'bogey_joins', 'New companion: the bogeyman. It follows you both in dreams and in the waking world', 'Новый спутник: Бука. Он следует за вами и во сне, и наяву')
    t(S + 'bogey_grew', 'The bogeyman has scared your enemies away. It can do so once a night', 'Бука распугал врагов. Он может это раз за ночь')
    t(f'screen.{M}.bed.bogey', 'The bogeyman is no longer scary', 'Бука больше не страшный')
    for k, en, ru in [('with', 'Take it along', 'Забрать с собой'), ('with.what', 'A companion. Once a night it grows and scares enemies away', 'Спутник. Раз за ночь вырастает и прогоняет врагов'),
                      ('with.instead', 'A companion instead of: %s. Once a night it grows and scares enemies away', 'Спутник вместо прежнего (%s). Раз за ночь вырастает и прогоняет врагов'),
                      ('guards', 'Leave it under the bed', 'Оставить под кроватью'), ('guards.what', 'It guards your sleep: nightmares come half as often', 'Сторожит сон: кошмары снятся вдвое реже')]:
        t(f'screen.{M}.bed.bogey.{k}', en, ru)
    # what is heard, as the game puts it
    for k, en, ru in [
            ('doll_idle', 'Doll hums', 'Кукла напевает'), ('doll_up', 'Doll gets up', 'Кукла встаёт'), ('doll_feels', 'Doll feels about', 'Кукла шарит'), ('doll_grab', 'Doll grabs', 'Кукла хватает'),
            ('doll_no', 'Doll refuses', 'Кукла отказывается'), ('doll_hurt', 'Doll cracks', 'Кукла трескается'), ('doll_falls', 'Doll falls apart', 'Кукла разбивается'), ('seamstress', 'Seamstress mumbles', 'Портниха бормочет'),
            ('sews', 'Sewing machine works', 'Стучит швейная машинка'), ('thread_snaps', 'Thread snaps', 'Нитка рвётся'), ('pour', 'Cocoa pours', 'Льётся какао'), ('toy_piano', 'Toy piano plays', 'Играет пианино'), ('knock', 'Knocking', 'Стук в дверь'),
            ('rapier', 'Rapier lunges', 'Выпад шпагой'), ('moth_flies', 'Moth flutters', 'Моль шелестит крыльями'), ('moth_eats', 'Moth chews', 'Моль грызёт ткань'), ('moth_hurt', 'Moth hurts', 'Моль ранена'), ('moth_falls', 'Moth dies', 'Моль погибает'),
            ('moth_burns', 'Moth burns', 'Моль сгорает'), ('scratches', 'Something scratches', 'Кто-то скребётся'), ('hamster_squeaks', 'Hamster squeaks', 'Хомяк пищит'), ('hamster_sniffs', 'Hamster sniffs', 'Хомяк принюхивается'),
            ('hamster_eats', 'Hamster eats', 'Хомяк ест'), ('hamster_cheeks', 'Hamster opens its cheeks', 'Хомяк открывает щёки'), ('hook_flies', 'Pin flies', 'Булавка летит'), ('hook_holds', 'Pin catches', 'Булавка цепляется'), ('reel', 'Spool turns', 'Катушка крутится'),
            ('wood_far', 'Hangers clink', 'Звякают вешалки'), ('sitter_idle', 'Clothes whisper', 'Одежда шепчет'), ('sitter_up', 'Clothes get up', 'Одежда встаёт'), ('sitter_step', 'Heavy footsteps', 'Тяжёлые шаги'), ('sitter_drags', 'Cloth drags', 'Ткань волочится'),
            ('sitter_grabs', 'Hangers grab', 'Вешалки хватают'), ('sitter_throws', 'Something is thrown', 'Бросок'), ('sitter_torn', 'Seams tear', 'Рвутся швы'), ('sitter_hurt', 'Hangers rattle', 'Гремят вешалки'), ('sitter_falls', 'Clothes fall', 'Одежда падает'),
            ('hand_step', 'Fingers tap', 'Пальцы стучат'), ('hand_grabs', 'Hand grabs', 'Рука хватает'), ('hand_shrinks', 'Hand draws back', 'Рука прячется'), ('shrinks', 'Someone shrinks', 'Кто-то уменьшается'),
            ('bogey_comes', 'Something rises from under the bed', 'Кто-то встаёт из-под кровати'), ('bogey_breath', 'Bogeyman breathes', 'Бука дышит'), ('bogey_step', 'Floor shakes', 'Пол трясётся'), ('bogey_growls', 'Bogeyman growls', 'Бука рычит'),
            ('bogey_idle', 'Bogeyman mutters', 'Бука бормочет'), ('bogey_claps', 'Bogeyman claps', 'Бука хлопает в ладоши'), ('bogey_shakes', 'Bogeyman shakes itself', 'Бука отряхивается'), ('bogey_laughs', 'Bogeyman laughs', 'Бука смеётся'),
            ('bogey_grows', 'Bogeyman grows', 'Бука растёт'), ('bogey_shrinks', 'Bogeyman shrinks', 'Бука уменьшается'), ('bogey_sulks', 'Bogeyman sulks', 'Бука дуется'), ('bogey_small', 'Bogeyman mumbles', 'Бука ворчит'), ('star_lamp', 'Star light clicks', 'Щёлкает ночник')]:
        t(f'subtitles.{M}.bed.{k}', en, ru)


bed_words_later()
