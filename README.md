# Dreamrift / Разлом снов

A Fabric mod for Minecraft 1.20.1 about night and dreams. Fall asleep by a dreamer's headboard and wake inside your own dream, put
together from the places you live in and from what the day brought. Beyond the edge of the dream lies the plane of dreams, where
every sleeper of the world has a rift. Nothing changes for a player who has not found the devices.

Everything the mod does is written in its in-game book, the Sonnik: 284 chapters in 21 sections, in English and Russian. The book
is the documentation; this file only says how to install, set up and build the mod.

## Installing

- Minecraft 1.20.1, Fabric Loader 0.15 or newer, Fabric API.
- Put the jar into `mods`. It is needed on the server and on every client.
- Optional: EMI, REI or JEI show what the mod's stations and its forge make. With Trinkets the dreamer's amulet and the
  sleepwalker's mask can be worn in its slots. With Origins and Windy Origins a Dreamwalker is a Walker from the start.

## Settings

Three files in `config`, written by the mod on first start:

- `dreamrift.json`: how open the dreams of players are to one another (`mode`: peaceful, neighbourly or war, and each line of the
  table by itself), invasions, seepage, whether the night may be slept through while somebody dreams, which worlds have rifts on the
  plane, behaviour beside land-claim mods, whether the game's "experimental settings" question is passed over (`world_warning`),
  whether the hotel of the side chapter "The Thirteenth Hour" stands in dreams (`hotel`: on, gentle or off), whether there are the
  side chapters of false awakenings (`false_awakening`), of deep sleep (`deep_sleep`) and under the bed (`under_the_bed`), and whether
  dreams have wonders in them (`wonders`).
- `dreamrift-numbers.json`: 408 numbers of the mod (how long, how many, how much, how far, how fast), and the life and the blow of
  each of its creatures. `dreamrift-numbers.txt` beside it says what each number is and what it may be.
- `dreamrift-sound.json`, on each player's own computer: whether dreams and the plane answer with an echo and hearing sinks as one falls asleep (`echo`), whether the mod plays its own
  music (`music`), whether something is heard far off now and then (`far_things`), whether one's heart is heard near a nightmare (`heart`).
  How loud all this is, the game's own sliders set.

Two more are each player's own as well. `dreamrift-waking.json` switches off the picture coming apart at the seams (`seams`), the eyelids
(`lids`) and the paling of a dream that stands still (`pale`); the game's slider for distortion effects at zero does the same.
`dreamrift-deep.json` switches off what forgetting takes from the screen in the deep, one thing at a time (`forget_names`, `forget_numbers`,
`forget_colours`, `forget_faces`, `forget_oneself`), the view turning over (`turn_over`), and the haze and the bubbles (`sway`).

Commands, for operators: `/dreamrift mode [peaceful|neighbourly|war]`, `/dreamrift invasion [on|off]`, `/dreamrift seepage [on|off]`,
`/dreamrift hotel [on|gentle|off]`, `/dreamrift waking [on|off]`, `/dreamrift deep [on|off|where|open|pier|layer|memory]`,
`/dreamrift bed [on|off]`, `/dreamrift numbers`, `/dreamrift numbers reload`.

## Data packs

Four kinds of things are described by data, a file each, and a data pack can add its own. The files that come with the mod are the
examples: `src/main/resources/data/dreamrift/`

- `dreamrift_dreams/`: what the dream of a kind of creature is built of.
- `dreamrift_places/`: the dream of a building: what one who falls asleep inside it with a travel pillow comes into.
- `dreamrift_diary/`: an event of the day (a creature killed, a block broken, a dimension entered, an advancement earned) and the
  islet it puts into the night's dream.
- `dreamrift_forge/`: a pairing of the oniric forge: the property, the kind of thing, the catalysts.

A file that is described badly is left out, and the log says what is wrong with it.

## Building

JDK 17 or newer and Gradle 8 (the build uses Fabric Loom 1.11).

    gradle build                 # build/libs/Dreamrift-<version>+mc1.20.1.jar
    gradle build -Pselftest      # the same with the self-test in it (never to be shipped)

What lies under `src/main/resources` is generated: recipes, loot, tags, models, the language files and the book come from
`tools/gen_data.py` (run it after changing anything in `tools/`), textures from `tools/paint.py`, which runs every painter in
order (Python 3 with Pillow), sounds from `tools/gen_sounds.py` (NumPy, SciPy, onnxruntime, ffmpeg, and the two voices named below laid in `tools/sound/voices`; `python3 tools/gen_sounds.py <names>` makes only those). `tools/gen_numbers.py` names the constants that `dreamrift-numbers.json` sets and writes
`core/NumbersTable.java`.

The self-test runs on a dedicated server: `-Ddreamrift.selftest=1`, on a superflat world, difficulty easy. Its sittings are the
classes `DevSelfTest*` under `src/selftest`.

## License

MIT. See `LICENSE`.

Every sound and every tune is made by the scripts in `tools/sound`; none is taken from the game or from a collection. The voices say nothing in any
language: they are spoken by [Piper](https://github.com/OHF-Voice/piper1-gpl), a synthesizer of speech, with two of its voices taught on public-domain readings
from LibriVox (`en_US-norman-medium`, `en_US-kristin-medium`), from syllables made up in `tools/sound/speech.py`.

---

# Разлом снов

Мод для Minecraft 1.20.1 (Fabric) о ночи и снах. Усни у изголовья сновидца и проснись внутри собственного сна, собранного из мест,
где ты живёшь, и из того, что принёс день. За краем сна лежит план снов, где у каждого спящего в мире есть свой разлом. Для игрока,
который не нашёл приборов, ничего не меняется.

Всё, что делает мод, написано во внутриигровой книге, «Соннике»: 284 главы в 21 разделе, на русском и английском. Книга и есть
документация; здесь сказано только, как мод поставить, настроить и собрать.

## Установка

- Minecraft 1.20.1, Fabric Loader 0.15 или новее, Fabric API.
- Положи jar в `mods`. Он нужен и на сервере, и на каждом клиенте.
- По желанию: EMI, REI или JEI показывают, что делают станки мода и его кузня. С Trinkets амулет сновидца и маску лунатика
  можно носить в его слотах. С Origins и Windy Origins тот, чьё происхождение Dreamwalker, с самого начала Ходок.

## Настройки

Три файла в `config`, мод пишет их сам при первом запуске:

- `dreamrift.json`: насколько сны игроков открыты друг другу (`mode`: peaceful, neighbourly или war, и каждая строка таблицы
  отдельно), нашествия, просачивание, можно ли проспать ночь, пока кто-то видит сон, у каких миров есть разломы на плане, поведение
  рядом с модами привата, пропускать ли вопрос игры об «экспериментальных настройках» (`world_warning`), стоит ли в снах отель
  боковой главы «Тринадцатый час» (`hotel`: on, gentle или off), есть ли боковые главы о ложных пробуждениях (`false_awakening`),
  о глубоком сне (`deep_sleep`) и о том, что под кроватью (`under_the_bed`), и бывают ли в снах чудеса (`wonders`).
- `dreamrift-numbers.json`: 408 чисел мода (сколько длится, сколько бывает, сколько стоит, как далеко, как быстро) и жизнь и удар
  каждого его существа. Рядом лежит `dreamrift-numbers.txt`: что значит каждое число и каким оно может быть.
- `dreamrift-sound.json`, у каждого игрока на своём компьютере: отвечают ли сны и план эхом и гаснет ли слух, пока засыпаешь (`echo`), играет ли мод свою музыку (`music`),
  слышно ли иногда что-то вдалеке (`far_things`), слышно ли сердце рядом с кошмаром (`heart`). Насколько всё это громко, решают ползунки
  самой игры.

Ещё два тоже у каждого игрока свои. `dreamrift-waking.json` выключает расхождение картинки по швам (`seams`), веки (`lids`) и бледность
замершего сна (`pale`); ползунок игры «Эффекты укачивания» на нуле делает то же самое. `dreamrift-deep.json` выключает по отдельности то, что
забывание делает в глубине с экраном (`forget_names`, `forget_numbers`, `forget_colours`, `forget_faces`, `forget_oneself`), переворот вида
(`turn_over`), дымку и пузыри (`sway`).

Команды для операторов: `/dreamrift mode [peaceful|neighbourly|war]`, `/dreamrift invasion [on|off]`, `/dreamrift seepage [on|off]`,
`/dreamrift hotel [on|gentle|off]`, `/dreamrift waking [on|off]`, `/dreamrift deep [on|off|where|open|pier|layer|memory]`,
`/dreamrift bed [on|off]`, `/dreamrift numbers`, `/dreamrift numbers reload`.

## Датапаки

Четыре вида вещей описаны данными, по файлу на каждую, и датапак может добавить свои. Файлы самого мода служат примерами:
`src/main/resources/data/dreamrift/`

- `dreamrift_dreams/`: из чего строится сон существа того или иного вида.
- `dreamrift_places/`: сон постройки: то, куда попадает уснувший в ней с дорожной подушкой.
- `dreamrift_diary/`: событие дня (убитое существо, сломанный блок, вход в измерение, полученное достижение) и островок, который оно
  ставит в сон этой ночи.
- `dreamrift_forge/`: сочетание онирической кузни: свойство, вид вещи, катализаторы.

Плохо описанный файл пропускается, и в журнале сказано, что в нём не так.

## Сборка

JDK 17 или новее и Gradle 8 (сборка идёт на Fabric Loom 1.11).

    gradle build                 # build/libs/Dreamrift-<версия>+mc1.20.1.jar
    gradle build -Pselftest      # то же с самопроверкой внутри (не для выпуска)

То, что лежит в `src/main/resources`, сгенерировано: рецепты, лут, теги, модели, языковые файлы и книга делает `tools/gen_data.py`
(запускай после любых правок в `tools/`), текстуры `tools/paint.py`: он запускает все рисующие скрипты по порядку (нужен Python 3
с Pillow), звуки `tools/gen_sounds.py` (NumPy, SciPy, onnxruntime, ffmpeg и два голоса, названные ниже, в папке `tools/sound/voices`; `python3 tools/gen_sounds.py <имена>` делает только названные). `tools/gen_numbers.py` называет константы, которые задаёт `dreamrift-numbers.json`, и пишет `core/NumbersTable.java`.

Самопроверка идёт на выделенном сервере: `-Ddreamrift.selftest=1`, суперплоский мир, сложность easy. Её части — классы
`DevSelfTest*` в `src/selftest`.

## Лицензия

MIT. См. `LICENSE`.

Каждый звук и каждую мелодию делают скрипты в `tools/sound`; ничего не взято ни из игры, ни из сборников. Голоса не говорят ни на каком языке:
их произносит [Piper](https://github.com/OHF-Voice/piper1-gpl), синтезатор речи, двумя своими голосами, обученными на чтении LibriVox из общественного
достояния (`en_US-norman-medium`, `en_US-kristin-medium`), по слогам, придуманным в `tools/sound/speech.py`.
