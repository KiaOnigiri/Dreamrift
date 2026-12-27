# The words of the quiet hour. Run from gen_data.py after bed_lang.py.
t(f'itemGroup.{M}.quiet', 'Dreamrift: The Quiet Hour', 'Разлом снов: Тихий час')
t(f'block.{M}.quiet_chair', "Watchman's Chair", 'Стул дежурного')
t(f'block.{M}.quiet_bed', 'Bed', 'Кровать')
t(f'item.{M}.quiet_pillow', 'Pillow', 'Подушка')
t(f'item.{M}.quiet_moonlight', 'Drop of Moonlight', 'Капля лунного света')
t(f'entity.{M}.quiet_seat', "Watchman's Chair", 'Стул дежурного')
t(f'entity.{M}.quiet_ward', 'Sleeper', 'Спящий')
t(f'entity.{M}.quiet_light', 'Drop of Moonlight', 'Капля лунного света')
t(f'entity.{M}.quiet_sleepless', 'Sleepless', 'Бессонный')
t(f'entity.{M}.quiet_mosquito', 'Mosquito', 'Комар')
t(f'entity.{M}.quiet_drop', 'Drop', 'Капля')
t(f'message.{M}.quiet.leaves', 'The sleeper will be left alone. Press again to wake up', 'Спящий останется один. Нажмите ещё раз, чтобы проснуться')
t(f'command.{M}.quiet.on', 'The Quiet Hour is enabled', 'Тихий час включён')
t(f'command.{M}.quiet.off', 'The Quiet Hour is disabled', 'Тихий час отключён')
# what one who sleeps says in his sleep to somebody who has never sat by a cradle
t(f'quiet.{M}.not_yet.villager', 'Mm… not by me… sit with a little one first…', 'Мм… не у меня… сначала малыша досиди…')

for _k, _en, _ru in (
        ('quiet.nods_off', 'Somebody nods off', 'Кто-то клюёт носом'), ('quiet.stroke', 'The clock strikes', 'Бьют часы'), ('quiet.gate', 'The dark comes up', 'Поднимается темнота'),
        ('quiet.stirs', 'Sleeper stirs', 'Спящий ворочается'), ('quiet.mumbles', 'Sleeper mumbles', 'Спящий бормочет'), ('quiet.tuck', 'A blanket is drawn up', 'Поправляют одеяло'),
        ('quiet.rock', 'A bed is rocked', 'Качают кровать'), ('quiet.whimper', 'Child whimpers', 'Ребёнок хнычет'), ('quiet.wakes', 'Sleeper wakes', 'Спящий просыпается'), ('quiet.morning', 'It grows light', 'Светает'),
        ('quiet.breath', 'Sleeper breathes', 'Спящий дышит'), ('quiet.breath_out', 'Sleeper breathes', 'Спящий дышит'), ('quiet.whistle', 'Sleeper snores', 'Спящий храпит'), ('quiet.snore', 'Sleeper snores', 'Спящий храпит'), ('quiet.melt', 'Something dark melts away', 'Тает темнота'), ('quiet.seep', 'Something goes into a wall', 'Что-то уходит в стену'),
        ('quiet.lit', 'Moonlight takes hold', 'Лунный свет разгорается'), ('quiet.dim', 'Too little light', 'Света не хватает'), ('quiet.light', 'Moonlight is gathered', 'Собран лунный свет'),
        ('item.quiet_pillow.puff', 'Pillow strikes', 'Удар подушкой'), ('block.quiet_chair.sit', 'Chair creaks', 'Скрипит стул'), ('entity.quiet_sleepless.whisper', 'Sleepless whispers', 'Шепчет Бессонный'),
        ('entity.quiet_mosquito.whine', 'Mosquito rings', 'Звенит комар'), ('entity.quiet_mosquito.bite', 'Mosquito stings', 'Комар кусает'), ('entity.quiet_mosquito.death', 'Mosquito is slapped', 'Комар прихлопнут'),
        ('entity.quiet_drop.plip', 'Something drips', 'Капает'), ('entity.quiet_drop.death', 'Drop bursts', 'Капля лопается'),
        ('quiet.lullaby.box', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.harp', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.bow', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.hum', 'Lullaby', 'Колыбельная'),
        ('quiet.lullaby.bells', 'Lullaby', 'Колыбельная'), ('quiet.lullaby.clock', 'A clock ticks', 'Тикают часы'), ('quiet.air', 'Night', 'Ночь')):
    t(f'subtitles.{M}.{_k}', _en, _ru)
