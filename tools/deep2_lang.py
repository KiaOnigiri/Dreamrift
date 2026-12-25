# The words of the second stage of deep sleep: the Forest of Anchors, the Silence, what a thing remembers. Run at the end of deep_lang.py; the same voice: what has happened, what is needed, how much of it.
for _k, _en, _ru in [
        ('silver_silt', 'Silver Silt', 'Серебристый ил'), ('black_silt', 'Black Silt', 'Чёрный ил'), ('anchor_iron', 'Anchor Iron', 'Якорное железо'), ('tether', 'Tether', 'Привязь'), ('dream', 'Tethered Dream', 'Сон на привязи'),
        ('anchor', 'Anchor', 'Якорь'), ('ledger', 'Tether Ledger', 'Журнал привязей'), ('phone', 'Telephone', 'Телефон')]:
    t(f'block.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [
        ('shackle', 'Anchor Shackle', 'Якорная скоба'), ('harpoon', 'Harpoon with a Line', 'Гарпун с тросом'), ('anchorman_spawn_egg', 'Anchorman Spawn Egg', 'Яйцо призыва якорника'),
        ('photo.where.layer3', 'Forest of Anchors', 'Лес якорей'), ('photo.where.layer4', 'Silence', 'Безмолвие')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)

for _k, _en, _ru in [('anchorman', 'Anchorman', 'Якорник'), ('hook', 'Hook', 'Крюк'), ('harpoon', 'Harpoon', 'Гарпун'), ('loose_dream', 'Loose Dream', 'Сорвавшийся сон')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)

# ---- the book of the office: whose dream is on which chain
t(f'screen.{M}.deep_ledger', 'Tether Ledger', 'Журнал привязей')
t(f'screen.{M}.deep_ledger.head.0', 'Whose', 'Чей сон'); t(f'screen.{M}.deep_ledger.head.1', 'Whose', 'Чей сон')
for _i, (_en, _ru, _wen, _wru) in enumerate([
        ('Baker, Mill St.', 'Пекарь с Мельничной', 'a house in the rain', 'дом под дождём'), ('Boy, six', 'Мальчик, шесть лет', 'a train', 'поезд'), ('Lighthouse keeper', 'Смотритель маяка', 'a cat', 'кошка'),
        ('Fifth floor', 'Кто-то с пятого этажа', 'snow', 'снег'), ('Singing teacher', 'Учительница пения', 'a boat', 'лодка'), ('Two sisters, one', 'Две сестры, один', 'a swing', 'качели'), ('Night nurse', 'Ночная сиделка', 'a bed', 'кровать'),
        ('Ferrywoman', 'Паромщица', 'a boat for two', 'лодка на двоих'), ('', '', 'their house', 'свой дом'), ('Engine driver', 'Машинист', 'a train', 'поезд'), ('No name given', 'Имя не названо', 'a lighthouse', 'маяк'),
        ('Grey cat', 'Серый кот', 'a window sill', 'подоконник'), ('Postman', 'Почтальон', 'a house in the rain', 'дом под дождём'), ('Same as 12', 'Тот же, что 12', 'the same house', 'тот же дом')]):
    if _en:
        t(f'ledger.{M}.deep.who.{_i}', _en, _ru)
    t(f'ledger.{M}.deep.what.{_i}', _wen, _wru)

# ---- signs
t(f'sign.{M}.deep.office', 'Tethers', 'Привязи'); t(f'sign.{M}.deep.office2', 'open at night', 'по ночам'); t(f'sign.{M}.deep.tether', '\u2116 %s', '\u2116 %s')

# ---- what the game says
for _k, _en, _ru in [
        ('gift.3', 'Forest of Anchors completed. In dreams you are now knocked back half as far. Maximum memory: %s', 'Лес якорей пройден. Во снах вас теперь отталкивают вдвое слабее. Максимум памяти: %s'),
        ('gift.4', "Silence completed. In dreams nightmares can't hear you sneak. Maximum memory: %s", 'Безмолвие пройдено. Во снах кошмары не слышат, как вы крадётесь. Максимум памяти: %s')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)
for _k, _en, _ru in [('deep_ferry.after.2', "Plant grass on the whale's ribs", 'Посадите траву на рёбрах кита'), ('deep_ferry.after.3', "Return the Ferrywoman's dream", 'Верните Паромщице сон'), ('deep_ferry.after_part', 'Required: %s', 'Сначала: %s')]:
    t(f'screen.{M}.{_k}', _en, _ru)
for _k, _en, _ru, _ten, _tru in [
        ('hull_3', 'Hull for 900 m', 'Корпус на 900 м', 'Maximum depth: 900 blocks', 'Предельная глубина: 900 блоков'),
        ('harpoon', 'Harpoon', 'Гарпун', 'Holds large creatures for 10 seconds and pulls in small ones and dreams, range 32 blocks. The attack key fires it and lets go',
         'Держит крупных существ 10 секунд, лёгких и сны тянет к колоколу, дальность 32 блока. Выстрел и отпускание: клавиша атаки'),
        ('sonar', 'Echo Sounder', 'Эхолот', 'Shows outlines of creatures and finds within 48 blocks on the glass, every 4 seconds', 'Раз в 4 секунды показывает на стекле силуэты существ и находок на расстоянии до 48 блоков')]:
    t(f'part.{M}.deep.{_k}', _en, _ru); t(f'part.{M}.deep.{_k}.tip', _ten, _tru)

# ================================================================ the Silence
for _k, _en, _ru in [
        ('lure', "Angler's Light", 'Огонёк удильщика'), ('silence_bottle', 'Bottle of Silence', 'Бутылка тишины'), ('sounder', 'Hand Sounder', 'Ручной эхолот'), ('goldfish_bowl', 'Goldfish Bowl', 'Банка с золотой рыбкой'),
        ('angler_spawn_egg', 'Angler Spawn Egg', 'Яйцо призыва удильщика')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [('angler', 'Angler', 'Удильщик'), ('passing', 'Passing One', 'Проплывающий'), ('goldfish', 'Goldfish', 'Золотая рыбка'), ('spark', 'Spark', 'Искра'), ('silence', 'Bottle of Silence', 'Бутылка тишины')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)
# what she says, word for word, every time
for _k, _en, _ru in [
        ('hello', 'Hello! Is this your first time here?', 'Здравствуйте! Вы у нас впервые?'),
        ('called', "Someone rang for you. I don't remember who.", 'Вам звонили. Не помню кто.'),
        ('sold', 'Thank you! What for?', 'Спасибо! А за что?'),
        ('free', 'Is that yours? Take it, take it.', 'Это ваше? Забирайте, забирайте.')]:
    t(f'goldfish.{M}.deep.{_k}', _en, _ru)
