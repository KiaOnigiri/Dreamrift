"""The data pack of the README: two rooms for the hotel, one built in the game and saved as a structure, one drawn in layers. It is written twice: into examples/hotel_rooms, for whoever
writes rooms, and among the resources of the self-test, which puts the pack into its world and walks through both.
    python3 tools/own_example.py"""
import gzip, json, os, shutil, struct
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')

# ------------------------------------------------------------------------------------------------ the game's own binary format, as much of it as a structure needs
class Byte(int): pass
class Short(int): pass
class Dbl(float): pass
def tag(v):
    return 1 if isinstance(v, Byte) else 2 if isinstance(v, Short) else 3 if isinstance(v, int) else 6 if isinstance(v, float) else 8 if isinstance(v, str) else 9 if isinstance(v, (list, tuple)) else 10
def name(s):
    b = s.encode('utf-8'); return struct.pack('>H', len(b)) + b
def body(v):
    t = tag(v)
    if t in (1, 2, 3): return struct.pack({1: '>b', 2: '>h', 3: '>i'}[t], int(v))
    if t == 6: return struct.pack('>d', v)
    if t == 8: return name(v)
    if t == 9: return struct.pack('>bi', tag(v[0]) if v else 0, len(v)) + b''.join(body(x) for x in v)
    return b''.join(struct.pack('>b', tag(x)) + name(k) + body(x) for k, x in v.items()) + b'\0'
def nbt(v): return gzip.compress(b'\x0a' + name('') + body(v), mtime=0)

# ------------------------------------------------------------------------------------------------ a cabin
W, H, L = 9, 6, 9
cells, kept, folk = {}, {}, []
def put(x, y, z, block, data=None, **props):
    cells[x, y, z] = ('minecraft:' + block, {k: str(v) for k, v in props.items()})
    kept.pop((x, y, z), None)
    if data: kept[x, y, z] = data
for x in range(W):
    for z in range(L):
        put(x, 0, z, 'spruce_planks'); put(x, H - 1, z, 'spruce_planks')
        edge = (x in (0, W - 1)) + (z in (0, L - 1))
        for y in range(1, H - 1):
            if edge == 2: put(x, y, z, 'stripped_spruce_log', axis='y')
            elif edge == 1: put(x, y, z, 'white_wool' if y > 1 else 'spruce_planks')      # (white wool is paper in the hotel: see "dress")
for z in (0, L - 1):                                                                       # the way in and the way on: a gap one block wide and two high
    for y in (1, 2): del cells[4, y, z]
put(4, 1, 0, 'structure_block', {'id': 'minecraft:structure_block', 'mode': 'DATA', 'metadata': 'in'}, mode='data')
put(4, 1, L - 1, 'structure_block', {'id': 'minecraft:structure_block', 'mode': 'DATA', 'metadata': 'out'}, mode='data')
for z in range(1, L - 1): put(4, 1, z, 'red_carpet')
put(1, 1, 1, 'red_bed', facing='north', part='head', occupied='false'); put(1, 1, 2, 'red_bed', facing='north', part='foot', occupied='false')
put(2, 1, 1, 'barrel', facing='up', open='false')
put(2, 2, 1, 'lantern', hanging='false', waterlogged='false')
put(1, 1, 5, 'chest', {'id': 'minecraft:chest', 'LootTable': 'minecraft:chests/village/village_snowy_house'}, facing='east', type='single', waterlogged='false')
put(1, 1, 7, 'bookshelf'); put(2, 1, 7, 'bookshelf'); put(1, 2, 7, 'bookshelf')
put(2, 2, 7, 'potted_spruce_sapling')
for z, back in ((1, 'north'), (3, 'south')): put(7, 1, z, 'spruce_stairs', facing=back, half='bottom', shape='straight', waterlogged='false')
put(7, 1, 2, 'spruce_fence', north='false', south='false', east='false', west='false', waterlogged='false'); put(7, 2, 2, 'spruce_pressure_plate', powered='false')
put(7, 1, 5, 'furnace', facing='west', lit='false'); put(7, 1, 6, 'barrel', {'id': 'minecraft:barrel', 'Items': [{'Slot': Byte(0), 'id': 'minecraft:sweet_berries', 'Count': Byte(5)}]}, facing='west', open='false')
put(4, 4, 4, 'lantern', hanging='true', waterlogged='false')
put(6, 3, 1, 'spruce_wall_sign', {'id': 'minecraft:sign', 'front_text': {'messages': ['{"text":""}', '{"text":"Knock"}', '{"text":"before you leave"}', '{"text":""}'], 'color': 'black', 'has_glowing_text': Byte(0)}}, facing='south', waterlogged='false')
folk.append(((7.96875, 3.5, 6.5), (7, 3, 6), {'id': 'minecraft:item_frame', 'Facing': Byte(4), 'Item': {'id': 'minecraft:clock', 'Count': Byte(1)}, 'ItemRotation': Byte(0), 'Invisible': Byte(0), 'Fixed': Byte(0)}))
palette, blocks = [], []
for (x, y, z), (block, props) in sorted(cells.items(), key=lambda c: (c[0][1], c[0][2], c[0][0])):
    look = {'Name': block, **({'Properties': props} if props else {})}
    if look not in palette: palette.append(look)
    blocks.append({'pos': [x, y, z], 'state': palette.index(look), **({'nbt': kept[x, y, z]} if (x, y, z) in kept else {})})
cabin = nbt({'DataVersion': 3465, 'size': [W, H, L], 'palette': palette, 'blocks': blocks, 'entities': [{'pos': [float(c) for c in at], 'blockPos': list(cell), 'nbt': n} for at, cell, n in folk]})
CABIN = {'structure': 'mypack:cabin', 'numbers': [1, 60], 'weight': 10, 'behind': 'dreamrift:hotel.behind.snore', 'dress': {'minecraft:white_wool': 'dreamrift:hotel_wallpaper_{paper}', 'minecraft:red_carpet': 'dreamrift:hotel_runner_{runner}'},
         'args': {'part': 'plain', 'staff': ['bellhop']}}

# ------------------------------------------------------------------------------------------------ a closet
CLOSET = {'numbers': [1, 100], 'weight': 5, 'mood': 'uneasy', 'args': {'part': 'plain,key'}, 'size': [5, 5, 6],
          'palette': {'#': '{floor}', 'w': 'dreamrift:hotel_wallpaper_{paper}', '=': '{ceiling}', '|': 'dreamrift:hotel_runner_{runner}', 'n': 'dreamrift:hotel_nightstand[facing=west]',
                      'l': 'dreamrift:hotel_table_lamp[facing=west,color={shade},lit=true]', 's': 'dreamrift:hotel_suitcase_large[facing=east]'},
          'spots': [['in', 2, 1, 0], ['out', 2, 1, 5]],
          'layers': [['#####', '#####', '#####', '#####', '#####', '#####'], ['ww ww', 'w | w', 'ws|nw', 'w | w', 'w | w', 'ww ww'], ['ww ww', 'w   w', 'w  lw', 'w   w', 'w   w', 'ww ww'],
                     ['wwwww', 'w   w', 'w   w', 'w   w', 'w   w', 'wwwww'], ['=====', '=====', '=====', '=====', '=====', '=====']]}

def write(o, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(o if isinstance(o, bytes) else (words(o) + '\n').encode('utf-8'))

def words(o, deep=0):
    """JSON the way one would write it by hand: the short things on one line."""
    flat = json.dumps(o, ensure_ascii=False)
    if not isinstance(o, (dict, list)) or len(flat) + deep * 2 < 110 and not (deep == 0): return flat
    pad = '  ' * (deep + 1)
    inner = [pad + (json.dumps(k) + ': ' + words(v, deep + 1)) for k, v in o.items()] if isinstance(o, dict) else [pad + words(v, deep + 1) for v in o]
    return '{['[isinstance(o, list)] + '\n' + ',\n'.join(inner) + '\n' + '  ' * deep + '}]'[isinstance(o, list)]

if __name__ == '__main__':
    for pack in (os.path.join(ROOT, 'examples', 'hotel_rooms'), os.path.join(ROOT, 'src', 'selftest', 'resources', 'data', 'dreamrift_test', 'pack')):
        shutil.rmtree(pack, ignore_errors=True)
        write({'pack': {'pack_format': 15, 'description': 'Two rooms for the hotel'}}, os.path.join(pack, 'pack.mcmeta'))
        write(CABIN, os.path.join(pack, 'data', 'mypack', 'dreamrift_hotel_rooms', 'cabin.json'))
        write(CLOSET, os.path.join(pack, 'data', 'mypack', 'dreamrift_hotel_rooms', 'closet.json'))
        write(cabin, os.path.join(pack, 'data', 'mypack', 'structures', 'cabin.nbt'))
    print('the example of a data pack:', len(palette), 'looks,', len(blocks), 'blocks in the cabin')
