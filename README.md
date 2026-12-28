# Dreamrift

A Fabric mod for Minecraft 1.20.1 about night and dreams. Fall asleep by a dreamer's headboard and wake inside your own dream, put
together from the places you live in and from what the day brought. Beyond the edge of the dream lies the plane of dreams, where
every sleeper of the world has a rift. Nothing changes for a player who has not found the devices.

Everything the mod does is written in its in-game book, the Sonnik: 443 chapters in 24 sections, in English and Russian. The book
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
  whether the hotel of the side chapter "The Thirteenth Hour" stands in dreams (`hotel`: on, gentle or off), whether its guests may have
  numbers of their own behind the doors of their houses (`own_rooms`), whether there are the
  side chapters of false awakenings (`false_awakening`), of deep sleep (`deep_sleep`), under the bed (`under_the_bed`) and of the quiet hour
  (`quiet_hours`), and whether dreams have wonders in them (`wonders`).
- `dreamrift-numbers.json`: 989 numbers of the mod (how long, how many, how much, how far, how fast), and the life and the blow of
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
`/dreamrift bed [on|off]`, `/dreamrift quiet [on|off]`, `/dreamrift ownrooms [on|off]`, `/dreamrift guestbook erase <guest>`, `/dreamrift hotel rooms`,
`/dreamrift hotel room <room>`, `/dreamrift numbers`, `/dreamrift numbers reload`.

## Data packs

Seven kinds of things are described by data, a file each, and a data pack can add its own. The files that come with the mod are the
examples: `src/main/resources/data/dreamrift/`

- `dreamrift_dreams/`: what the dream of a kind of creature is built of.
- `dreamrift_places/`: the dream of a building: what one who falls asleep inside it with a travel pillow comes into.
- `dreamrift_diary/`: an event of the day (a creature killed, a block broken, a dimension entered, an advancement earned) and the
  islet it puts into the night's dream.
- `dreamrift_forge/`: a pairing of the oniric forge: the property, the kind of thing, the catalysts.
- `dreamrift_hotel_rooms/`: a room of the hotel (below).
- `dreamrift_hotel_decor/`: what rooms are dressed in: the numbers it is for and, under `values`, the block or the part of a name for
  every word in braces that the rooms use (`{paper}`, `{wood}`, `{floor}`, `{runner}`, `{cloth}`…).
- `dreamrift_hotel_floors/`: what is asked for behind the ten numbers of a floor, how often the staff come and who.

A file that is described badly is left out, and the log says what is wrong with it; a room of the hotel that was to take the place of one
of the mod's own leaves that one where it was. `docs/DATA.md` has the fields of the first four.

### A room for the hotel

`examples/hotel_rooms` is a data pack with two rooms: put the folder into `datapacks` of a world, and guests come to them.

A room is a box. The way in is a gap one block wide and two high in its near wall, where z is 0 (the north side); the door that leads on is
hung by the hotel in a gap of the same size in the far wall. What lies between is up to you.

**Built in the game.** Build the room with its walls, floor and ceiling. Put a structure block in the mode "Data" into the lower half of each
gap and write `in` into the one and `out` into the other. Save it with a structure block in the mode "Save" as `mypack:cabin`, and copy
`generated/mypack/structures/cabin.nbt` from the folder of the world into `data/mypack/structures/` of the data pack. Then
`data/mypack/dreamrift_hotel_rooms/cabin.json`:

```json
{
  "structure": "mypack:cabin",
  "numbers": [1, 60],
  "weight": 10,
  "behind": "dreamrift:hotel.behind.snore",
  "dress": {
    "minecraft:white_wool": "dreamrift:hotel_wallpaper_{paper}",
    "minecraft:red_carpet": "dreamrift:hotel_runner_{runner}"
  },
  "args": {"part": "plain", "staff": ["bellhop"]}
}
```

Words on signs, paintings, frames and what is in them are kept. A chest or a barrel with a loot table, or with things in it, is searched once,
like the drawers of the hotel. Blocks named in `dress` are replaced by those of the decor the room has that night.

**Drawn in layers.** Instead of `structure` a room has `size` (width, height, length), a `palette` of single characters and `layers` from the floor
up, each of them rows from the near wall to the far one; `spots` name the two gaps: `["in", 2, 1, 0]`, `["out", 2, 1, 5]`. See `closet.json`.

| Field | Meaning | If left out |
|---|---|---|
| `numbers` | the first and the last number it may come up behind; beyond the hundredth, rooms of all floors come up, and one with `[101, 1000000]` only there | never comes up |
| `weight` | how often it comes up beside the others | 10 |
| `mood` | `uneasy`, `scary` or `cozy` | `uneasy` |
| `kind` | who runs it: `plain` for a room with nothing untrue in it, or any of the kinds of the hotel; some of those go by `spots` of their own, and `/dreamrift hotel rooms` names the ones that are missing | `plain` |
| `decor` | a decor of its own, by name | one of its floor |
| `behind` | the sound that is heard through its door | silence |
| `mirror` | whether it may be laid mirrored | `true` |
| `args.part` | what it may be asked for as, one or several: `plain`, `key` (the door is locked and the key lies in something that can be searched), `odd`, `dread`, `cozy` | `plain` |
| `args.staff` | who may come in: `bellhop`, `cart`, `paperer`, `matron`, `neighbour`, `oversleeper`, `echo`; two at once: `matron+neighbour` | nobody |
| `args.twists` | what else may be untrue in it beyond the hundredth number: `waltz`, `steps`, `clock`, `dark`, `feather`, `liar`, `locked` | what its kind allows |
| `args.beyond` | `false` keeps it out of the numbers beyond the hundredth | `true` |

After `/reload`, `/dreamrift hotel rooms` says how many rooms there are and what is wrong with them: a gap that is walled up, a block or a sound
that does not exist, a spot outside the room, no way on foot from one door to the other. `/dreamrift hotel room mypack:cabin`, given in the
hotel, has the next door lead into that room.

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

MIT. See `LICENSE`. The faces of the dream book are drawn from Liberation Serif and Kurale and are under the SIL Open Font License 1.1, as those are:
`src/main/resources/assets/dreamrift/font/ofl.txt`.

Every sound and every tune is made by the scripts in `tools/sound`; none is taken from the game or from a collection. The voices say nothing in any
language: they are spoken by [Piper](https://github.com/OHF-Voice/piper1-gpl), a synthesizer of speech, with two of its voices taught on public-domain readings
from LibriVox (`en_US-norman-medium`, `en_US-kristin-medium`), from syllables made up in `tools/sound/speech.py`.

---

# Разлом снов

Мод для Minecraft 1.20.1 (Fabric) о ночи и снах. Усни у изголовья сновидца и проснись внутри собственного сна, собранного из мест,
где ты живёшь, и из того, что принёс день. За краем сна лежит план снов, где у каждого спящего в мире есть свой разлом. Для игрока,
который не нашёл приборов, ничего не меняется.

Всё, что делает мод, написано во внутриигровой книге, «Соннике»: 443 главы в 24 разделах, на русском и английском. Книга и есть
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
  боковой главы «Тринадцатый час» (`hotel`: on, gentle или off), может ли постоялец иметь свой номер за дверями своего дома
  (`own_rooms`), есть ли боковые главы о ложных пробуждениях (`false_awakening`),
  о глубоком сне (`deep_sleep`), о том, что под кроватью (`under_the_bed`), и о тихом часе (`quiet_hours`), и бывают ли в снах чудеса
  (`wonders`).
- `dreamrift-numbers.json`: 989 чисел мода (сколько длится, сколько бывает, сколько стоит, как далеко, как быстро) и жизнь и удар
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
`/dreamrift bed [on|off]`, `/dreamrift quiet [on|off]`, `/dreamrift ownrooms [on|off]`, `/dreamrift guestbook erase <guest>`, `/dreamrift hotel rooms`,
`/dreamrift hotel room <room>`, `/dreamrift numbers`, `/dreamrift numbers reload`.

## Датапаки

Семь видов вещей описаны данными, по файлу на каждую, и датапак может добавить свои. Файлы самого мода служат примерами:
`src/main/resources/data/dreamrift/`

- `dreamrift_dreams/`: из чего строится сон существа того или иного вида.
- `dreamrift_places/`: сон постройки: то, куда попадает уснувший в ней с дорожной подушкой.
- `dreamrift_diary/`: событие дня (убитое существо, сломанный блок, вход в измерение, полученное достижение) и островок, который оно
  ставит в сон этой ночи.
- `dreamrift_forge/`: сочетание онирической кузни: свойство, вид вещи, катализаторы.
- `dreamrift_hotel_rooms/`: комната отеля (ниже).
- `dreamrift_hotel_decor/`: во что комнаты одеты: для каких номеров и, в `values`, блок или часть его названия для каждого слова в фигурных
  скобках, которое встречается в комнатах (`{paper}`, `{wood}`, `{floor}`, `{runner}`, `{cloth}`…).
- `dreamrift_hotel_floors/`: что требуется за десятью номерами этажа, как часто приходит персонал и кто именно.

Плохо описанный файл пропускается, и в журнале сказано, что в нём не так; если это была замена комнаты самого мода, остаётся прежняя. Поля первых четырёх описаны в `docs/DATA.md`.

### Комната для отеля

`examples/hotel_rooms` — готовый датапак с двумя комнатами: положите папку в `datapacks` мира, и они начнут встречаться постояльцам.

Комната — это коробка. Вход в неё — проём шириной в один блок и высотой в два в ближней стене, где z равен 0 (северная сторона); дверь, ведущую
дальше, отель сам вешает в такой же проём дальней стены. Всё, что между ними, — ваше дело.

**Построенная в игре.** Постройте комнату со стенами, полом и потолком. В нижнюю половину каждого проёма поставьте структурный блок в режиме
«Данные» и впишите в один `in`, в другой `out`. Сохраните постройку структурным блоком в режиме «Сохранение» под именем `mypack:cabin` и
скопируйте `generated/mypack/structures/cabin.nbt` из папки мира в `data/mypack/structures/` датапака. Затем
`data/mypack/dreamrift_hotel_rooms/cabin.json`:

```json
{
  "structure": "mypack:cabin",
  "numbers": [1, 60],
  "weight": 10,
  "behind": "dreamrift:hotel.behind.snore",
  "dress": {
    "minecraft:white_wool": "dreamrift:hotel_wallpaper_{paper}",
    "minecraft:red_carpet": "dreamrift:hotel_runner_{runner}"
  },
  "args": {"part": "plain", "staff": ["bellhop"]}
}
```

Надписи на табличках, картины, рамки и вещи в них сохраняются. Сундук или бочку с таблицей добычи или с вещами внутри обыскивают один раз, как
ящики отеля. Блоки, названные в `dress`, заменяются блоками той обстановки, которая досталась комнате этой ночью.

**Нарисованная по слоям.** Вместо `structure` у комнаты есть `size` (ширина, высота, длина), `palette` из одиночных знаков и `layers` от пола вверх,
в каждом строки от ближней стены к дальней; проёмы названы в `spots`: `["in", 2, 1, 0]`, `["out", 2, 1, 5]`. Смотрите `closet.json`.

| Поле | Что значит | Если не указано |
|---|---|---|
| `numbers` | первый и последний номер, за которыми она может встретиться; после сотого встречаются комнаты всех этажей, а комната с `[101, 1000000]` только там | не встречается |
| `weight` | как часто она выпадает по сравнению с другими | 10 |
| `mood` | `uneasy`, `scary` или `cozy` | `uneasy` |
| `kind` | кто ею управляет: `plain` — комната, в которой всё как есть, или любой другой вид комнат отеля; некоторым нужны свои метки, и каких не хватает, скажет `/dreamrift hotel rooms` | `plain` |
| `decor` | своя обстановка, по имени | одна из обстановок этажа |
| `behind` | звук, который слышен через дверь | тишина |
| `mirror` | можно ли ставить её зеркально | `true` |
| `args.part` | в каком качестве её можно позвать, одно или несколько: `plain`, `key` (дверь заперта, ключ лежит в том, что можно обыскать), `odd`, `dread`, `cozy` | `plain` |
| `args.staff` | кто может зайти: `bellhop`, `cart`, `paperer`, `matron`, `neighbour`, `oversleeper`, `echo`; двое сразу: `matron+neighbour` | никто |
| `args.twists` | что ещё в ней может быть не так после сотого номера: `waltz`, `steps`, `clock`, `dark`, `feather`, `liar`, `locked` | то, что допускает её вид |
| `args.beyond` | `false` — не встречается после сотого номера | `true` |

После `/reload` команда `/dreamrift hotel rooms` скажет, сколько в отеле комнат и что с ними не так: проём заложен, блока или звука не существует,
метка вне комнаты, от одной двери до другой не дойти пешком. Команда `/dreamrift hotel room mypack:cabin`, данная в отеле, приводит следующую
дверь в эту комнату.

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

MIT. См. `LICENSE`. Шрифты «Сонника» нарисованы по Liberation Serif и Kurale и, как они, распространяются по SIL Open Font License 1.1:
`src/main/resources/assets/dreamrift/font/ofl.txt`.

Каждый звук и каждую мелодию делают скрипты в `tools/sound`; ничего не взято ни из игры, ни из сборников. Голоса не говорят ни на каком языке:
их произносит [Piper](https://github.com/OHF-Voice/piper1-gpl), синтезатор речи, двумя своими голосами, обученными на чтении LibriVox из общественного
достояния (`en_US-norman-medium`, `en_US-kristin-medium`), по слогам, придуманным в `tools/sound/speech.py`.
