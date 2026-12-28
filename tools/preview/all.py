"""Dumps and draws every creature of the mod: python3 tools/preview/all.py <out dir> [names...]"""
import os, subprocess, sys, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from render import turnaround, strip
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity')
P = 'com.windykindy49.dreamrift.'
M, R, E = P + 'client.model.', P + 'client.render.', P + 'entity.'
DUMP = os.environ.get('DUMP', os.path.join(ROOT, 'build', 'dump.sh'))       # a script that runs Dump.java with the game's classes on the path

# name: (model class, entity class, [textures: main then glowing layers], [pose samples])
WALK = ['0,0,0,0,0,0', '0,0,20,0,0,0', '0.8,0.7,40,15,5,0', '2.4,0.7,60,-15,0,0', '4.0,0.7,80,0,0,0', '0,0,100,0,0,0.5']
STEP = ['%.2f,0.8,%d,0,0,0' % (i * 1.18, 200 + i * 5) for i in range(4)]
SPEC = {
    'sandman': (M + 'SandmanModel', E + 'SandmanEntity', ['sandman'], ['0,0,60,0,0,0', '0,0,10,0,0,0', '0,0,18,0,0,0', '0,0,26,0,0,0'] + STEP + ['0,0,60,0,0,0.25', '0,0,60,0,0,0.6']),
    'lost_trader': (M + 'SandmanModel', E + 'SandmanEntity', ['lost_trader'], WALK[:1]),
    'dream_moth': (M + 'DreamMothModel', E + 'DreamMothEntity', ['dream_moth'], ['0,0,%s,0,0,0' % t for t in (0, 0.7, 1.4, 2.1, 2.8, 3.5, 22.4, 23)]),
    'drowser': (M + 'DrowserModel', E + 'DrowserEntity', ['drowser', 'drowser_glow'], ['0,0,0,0,0,0', '0,0,25,0,0,0', '0,0,50,0,0,0', '0.5,0.6,75,20,0,0', '0.5,0.6,95,0,0,0;setAttacking=true', '0,0,98,0,0,0']),
    'sleepless': (M + 'SleeplessModel', E + 'SleeplessEntity', ['sleepless', 'sleepless_eyes'], ['0,0,5,0,0,0', '0,0,30,0,0,0', '0,0,47,0,0,0', '0,0,52,0,0,0'] + STEP + ['0.5,0.5,60,0,0,0;setAttacking=true', '0.5,0.5,64,0,0,0.5']),
    'sleepless_toy': (M + 'SleeplessModel', E + 'SleeplessEntity', ['sleepless_toy', 'sleepless_toy_eyes'], ['0,0,5,0,0,0', '0,0,30,0,0,0'] + STEP + ['0.5,0.5,60,0,0,0;setAttacking=true']),
    'nightmare': (M + 'NightmareModel', E + 'NightmareEntity', ['nightmare', 'nightmare_eyes'], ['0,0,0,0,0,0', '0,0,85,0,0,0'] + ['%s;MODE~1' % x for x in STEP] + ['0,0,20,0,0,0;MODE~2', '0,0,20,0,0,0;MODE~0;HELD~true', '0,0,20,0,0,0.2;HELD~false', '0,0,20,0,0,0.6']),
    'night_terror': (M + 'TerrorModel', E + 'NightTerrorEntity', ['night_terror', 'night_terror_eyes'], ['0,0,0,0,0,0', '0,0,40,0,0,0', '0.5,0.6,60,10,0,0', '0,0,20,0,0,0;STATE~1', '0,0,20,0,0,0;STATE~2', '0,0,20,0,0,0;STATE~3', '0,0,20,0,0,0;STATE~4', '0,0,20,0,0,0;STATE~5', '0,0,20,0,0,0.5;STATE~0']),
    'terror_shadow': (M + 'TerrorModel', E + 'TerrorShadowEntity', ['terror_shadow', 'night_terror_eyes'], ['0,0,0,0,0,0', '0.5,0.6,60,10,0,0', '0,0,20,0,0,0.5']),
    'wandering_nightmare': (M + 'WandererModel', E + 'WanderingNightmareEntity', ['wandering_nightmare', 'wandering_nightmare_eyes'], ['0,0,0,0,0,0', '0,0,35,0,0,0'] + STEP + ['0,0,20,0,0,0.5', '0.5,0.3,20,0,0,0;WEAK~true']),
    'great_nightmare': (M + 'GreatNightmareModel', E + 'WanderingNightmareEntity', ['great_nightmare', 'great_nightmare_eyes'], ['0,0,0,0,0,0;GREAT~true', '0,0,35,0,0,0'] + STEP + ['0,0,20,0,0,0.5']),
    'dream_eater': (M + 'EaterModel', E + 'DreamEaterEntity', ['dream_eater', 'dream_eater_glow'], ['0,0,0,0,0,0;STATE~1', '0,0,30,25,0,0'] + STEP + ['0,0,20,0,0,0;jawNow:=1;jawBefore:=1', '0,0,20,0,0,0;jawNow:=0;jawBefore:=0;STATE~2', '0,0,20,0,0,0;STATE~0']),
    'sky_whale': (M + 'SkyWhaleModel', E + 'SkyWhaleEntity', ['sky_whale'], ['0,0,%d,0,0,0' % t for t in (0, 30, 60, 90)] + ['0,0.8,120,0,0,0']),
    'sky_whale_withered': (M + 'SkyWhaleModel', '-', ['sky_whale_withered'], []),
    'cloud_sheep': (M + 'CloudSheepModel', '-', ['cloud_sheep'], []),
    'whale_calf': (M + 'WhaleCalfModel', '-', ['whale_calf'], []),
    'nightmareling': (M + 'NightmarelingModel', '-', ['nightmareling', 'nightmareling_eyes'], []),
    'dream_firefly': (M + 'FireflyModel', '-', ['dream_firefly'], []),
    'rag_guardian': (R + 'DreamersRenderers$Doll', E + 'RagGuardianEntity', ['rag_guardian'], ['0,0,0,0,0,0'] + STEP + ['0,0,10,0,0,0;ALARMED~true', '0,0,13,0,0,0']),
    'woven_guardian': (M + 'Figures$Woven', E + 'WovenGuardianEntity', ['woven_guardian', 'woven_guardian_eyes'], ['0,0,0,0,0,0', '0,0,120,0,0,0'] + STEP + ['0,0,10,0,0,0;ROUSED~true', '0,0,14,0,0,0', '0,0,10,0,0,0.3', '0,0,10,0,0,0.7']),
    'raft': (R + 'ToolRenderers$Raft', '-', ['raft'], []),
    'sleepwalker': (M + 'Figures$Sleepwalker', E + 'SleepwalkerEntity', ['sleepwalker', 'sleepwalker_glow'], ['0,0,0,0,0,0', '0,0,40,0,0,0'] + STEP + ['0,0,10,0,0,0;AWAKE~true', '2.0,0.8,14,0,0,0']),
    'sleepwalker_awake': (M + 'Figures$Sleepwalker', E + 'SleepwalkerEntity', ['sleepwalker_awake', 'sleepwalker_awake_glow'], ['0,0,0,0,0,0;AWAKE~true', '0,0,40,20,0,0'] + STEP + ['0,0,10,0,0,0.3', '0,0,10,0,0,0.6']),
    'first_dreamer': (M + 'Figures$Elder', E + 'FirstDreamerEntity', ['first_dreamer'], ['sit:0,0,0.05,false', 'sit:40,0.6,-0.2,false', 'sit:40,-1.1,0,false', 'sit:75,0,0.42,true', 'sit:40,0,-0.6,false', 'sit:40,0,0.5,false']),
    'uninvited': (M + 'Figures$Intruder', E + 'UninvitedEntity', ['uninvited'], ['0,0,0,0,0,0;MODE~0;STATE~0', '0,0,30,0,0,0'] + STEP + ['0,0,20,0,0,0;STATE~1', '2.0,0.9,20,0,0,0;STATE~2', '0,0,20,0,0,0;STATE~0;MODE~1', '0,0,20,0,0,0;MODE~2']),
    'crypt_guard': (M + 'Figures$Guard', E + 'CryptGuardEntity', ['crypt_guard', 'crypt_guard_eyes'], ['0,0,0,0,0,0', '0,0,40,0,0,0'] + STEP + ['0,0,10,0,0,0.4', '0,0,10,0,0,0.7', '0,0,10,0,0,0;KNEELING~true', '0,0,10,0,0,0;KNEELING~false;asleep', '0,0,60,0,0,0']),
    'passerby': ('player', '-', ['passerby'], []),
}

# whose form is not told by the method of the common name
METHOD = {'sleepless_toy': 'toyModelData'}

# ---- the hotel
H, HE = P + 'hotel.client.HotelModels$', P + 'hotel.entity.'
SPEC.update({
    'hotel_porter': (H + 'Porter', HE + 'PorterEntity', ['hotel_porter', 'hotel_porter_eyes'], ['0,0,0,20,0,0', '0,0,190,0,0,0', '0,0,10,0,0,0;MOOD~1;moodAge:=20', '0,0,10,0,0,0;MOOD~2;moodAge:=20', '0,0,30,0,0,0;MOOD~3;moodAge:=30', '0,0,10,0,0,0;MOOD~4;moodAge:=20', '0.6,0.7,10,0,0,0;MOOD~0', '3.7,0.7,14,-20,0,0']),
    'hotel_bellhop': (H + 'Bellhop', HE + 'BellhopEntity', ['hotel_bellhop', 'hotel_bellhop_eyes'], ['0,0,10,0,0,0', '0,0,40,25,0,0'] + ['%.2f,0.9,%d,0,0,0;STATE~1' % (i * 1.5, 200 + i * 5) for i in range(4)] + ['0,0,20,0,0,0;STATE~2;stateAge:=30', '0,0,20,0,0,0;STATE~3',
                      '0,0,20,0,0,0;STATE~4;stateAge:=20', '1.0,0.9,20,0,0,0;STATE~5;stateAge:=20', '0,0,20,0,0,0;STATE~6;stateAge:=18', '0,0,20,0,0,0;STATE~7;stateAge:=18', '0,0,20,0,0,0;STATE~9;stateAge:=18;stood:=0;stoodBefore:=0', '0.8,0.6,20,0,0,0;STATE~9;stateAge:=18']),
    'hotel_cart': (H + 'Cart', HE + 'CartEntity', ['hotel_cart', 'hotel_cart_light'], ['0,0,0,0,0,0', '0,0,10,0,0,0;roll:=1.5;rollBefore:=0', '0,0,15,0,0,0;roll:=3;rollBefore:=1.5', '0,0,20,0,0,0;roll:=3;rollBefore:=4.5']),
    'hotel_liftman': (H + 'Liftman', HE + 'LiftmanEntity', ['hotel_liftman'], ['0,0,10,0,0,0', '0,0,40,20,0,0', '0,0,270,0,0,0', '0,0,10,0,0,0;asked:=1;askedBefore:=1', '0,0,17,0,0,0']),
    'hotel_cat': (H + 'Cat', HE + 'HotelCatEntity', ['hotel_cat', 'hotel_cat_eyes'], ['0,0,10,0,0,0;STATE~2'] + ['%.2f,0.6,%d,0,0,0' % (i * 1.6, 200 + i * 5) for i in range(4)] + ['0,0,10,0,0,0;STATE~0', '0,0,40,30,0,0', '0,0,10,0,0,0;STATE~1', '0,0,60,0,0,0', '0,0,10,0,0,0;STATE~3;stateAge:=10']),
    'hotel_dancer': (H + 'Dancers', HE + 'DancerEntity', ['hotel_dancer_0', 'hotel_dancer_eyes'], ['0,0,0,0,0,0', '0,0,10,0,0,0;spin:=40;spinBefore:=40', '0,0,20,0,0,0;spin:=90;spinBefore:=90', '0,0,20,0,0,0;STATE~1', '0,0,20,0,0,0;STATE~2']),
    'hotel_paperer': (H + 'Paperer', HE + 'PapererEntity', ['hotel_paperer', 'hotel_paperer_eyes'], ['0,0,10,0,0,0', '0,0.5,14,0,0,0', '0,1,20,0,0,0', '0,1,27,0,0,0', '1,1,30,0,0,0', '1,1,33,0,0,0']),
    'hotel_matron': (P + 'hotel.client.UpperModels$Matron', HE + 'MatronEntity', ['hotel_matron'], ['0,0,10,0,0,0;STATE~0', '2.0,0.5,30,20,0,0;STATE~0', '0,0,20,0,0,0;STATE~1;stateAge:=30', '0,0,20,0,0,0;STATE~2;stateAge:=20', '0,0,20,0,0,0;STATE~3;stateAge:=20', '0,0,20,0,0,0;STATE~4;stateAge:=12',
                     '0,0,20,0,0,0;STATE~5;stateAge:=22', '4.0,0.6,50,-20,0,0;STATE~6']),
    'hotel_oversleeper': (P + 'hotel.client.UpperModels$Oversleeper', HE + 'OversleeperEntity', ['hotel_oversleeper_0'], ['0,0,10,0,0,0;STATE~3', '1.5,0.7,20,0,0,0;STATE~3', '4.0,0.7,30,0,0,0;STATE~3', '0,0,20,0,0,0;STATE~0;PLACE~0', '0,0,20,0,0,0;STATE~0;PLACE~3', '0,0,20,0,0,0;STATE~0;PLACE~2',
                          '0,0,20,0,0,0;STATE~2;PLACE~3;stateAge:=12', '0,0,20,0,0,0;STATE~4;PLACE~3;stateAge:=11', '0,0,20,0,0,0;STATE~5;PLACE~3;stateAge:=14']),
    'hotel_neighbour': (P + 'hotel.client.UpperModels$Arm', '-', ['hotel_neighbour'], []),
    'hotel_giant': (P + 'hotel.client.UpperModels$GiantHead', '-', ['hotel_giant'], []),
    'hotel_giant_arm': (P + 'hotel.client.UpperModels$GiantArm', '-', ['hotel_giant_arm'], []),
    'hotel_manager': (P + 'hotel.client.LateModels$Manager', HE + 'ManagerEntity', ['hotel_manager'], ['0,0,40,0,0,0;ACT~0;actAge:=40;swing:=5;swingBefore:=5;age:=100', '0,0,40,0,0,0;ACT~1;actAge:=14;swing:=5;swingBefore:=5;age:=200', '0,0,40,0,0,0;ACT~1;actAge:=29;swing:=5;swingBefore:=5;age:=300', '0,0,40,0,0,0;ACT~1;actAge:=45;swing:=5;swingBefore:=5;age:=400', '0,0,40,0,0,0;ACT~2;actAge:=10;swing:=5;swingBefore:=5;age:=500', '0,0,40,0,0,0;ACT~2;actAge:=15;swing:=10;swingBefore:=10;age:=600', '0,0,40,0,0,0;ACT~2;actAge:=10;swing:=5;swingBefore:=5;guard:=1;guardBefore:=1;age:=560', '0,0,40,0,0,0;ACT~4;actAge:=14;swing:=5;swingBefore:=5;guard:=1;guardBefore:=1;age:=960', '0,0,40,0,0,0;ACT~11;actAge:=14;swing:=5;swingBefore:=5;guard:=1;guardBefore:=1;age:=5960', '0,0,40,0,0,0;ACT~3;actAge:=4;swing:=5;swingBefore:=5;age:=700', '0,0,40,0,0,0;ACT~4;actAge:=9;swing:=5;swingBefore:=5;age:=800', '0,0,40,0,0,0;ACT~4;actAge:=14;swing:=5;swingBefore:=5;age:=900', '0,0,40,0,0,0;ACT~4;actAge:=16;swing:=5;swingBefore:=5;age:=1000', '0,0,40,0,0,0;ACT~4;actAge:=19;swing:=5;swingBefore:=5;age:=1100', '0,0,40,0,0,0;ACT~5;actAge:=9;swing:=5;swingBefore:=5;age:=1200', '0,0,40,0,0,0;ACT~5;actAge:=15;swing:=5;swingBefore:=5;age:=1300', '0,0,40,0,0,0;ACT~5;actAge:=20;swing:=5;swingBefore:=5;age:=1400', '0,0,40,0,0,0;ACT~6;actAge:=14;swing:=5;swingBefore:=5;age:=1500', '0,0,40,0,0,0;ACT~6;actAge:=23;swing:=5;swingBefore:=5;age:=1600', '0,0,40,0,0,0;ACT~7;actAge:=8;swing:=5;swingBefore:=5;age:=1700', '0,0,40,0,0,0;ACT~8;actAge:=20;swing:=5;swingBefore:=5;age:=1800', '0,0,40,0,0,0;ACT~9;actAge:=3;swing:=5;swingBefore:=5;age:=1900', '0,0,40,0,0,0;ACT~9;actAge:=40;swing:=5;swingBefore:=5;age:=2000', '0,0,40,0,0,0;ACT~10;actAge:=4;swing:=5;swingBefore:=5;age:=2100', '0,0,40,0,0,0;ACT~11;actAge:=20;swing:=5;swingBefore:=5;age:=2200', '0,0,40,0,0,0;ACT~12;actAge:=25;swing:=5;swingBefore:=5;age:=2300', '0,0,40,0,0,0;ACT~12;actAge:=110;swing:=5;swingBefore:=5;age:=2400', '0,0,40,0,0,0;ACT~13;actAge:=12;swing:=5;swingBefore:=5;age:=2500']),
    'hotel_clock_hand': (P + 'hotel.client.LateModels$Hand', '-', ['hotel_clock_hand'], []),
    'hotel_luggage_cart': (P + 'hotel.client.LateModels$Trolley', '-', ['hotel_luggage_cart'], []),
    'hotel_livery_trousers': (P + 'hotel.client.HotelWorn$Trousers', '-', ['hotel_livery_trousers'], []),
    'hotel_livery_shoes': (P + 'hotel.client.HotelWorn$Shoes', '-', ['hotel_livery_shoes'], []),
    'hotel_robe': (P + 'hotel.client.HotelWorn$Robe', '-', ['hotel_robe'], []),
    'hotel_cover': (H + 'Cover', '-', ['hotel_cover'], []),
    'hotel_slippers': (P + 'hotel.client.HotelWorn$Slippers', '-', ['hotel_slippers'], []),
})

# the guards of one's own
SPEC.update({
    'stone_owl': (P + 'guard.watch.client.StoneOwlModel', '-', ['stone_owl', 'stone_owl_eyes'],        # yaw, pitch, roll, ears, wings, lid
                  ['pose:0,0,0,0.5,0,0', 'pose:55,4,0,1,0,0', 'pose:-120,0,8,0.8,0,1', 'pose:180,0,0,0.5,0,0', 'pose:20,8,-20,0.6,0,0', 'pose:0,6,0,0.1,0,2', 'pose:0,-14,0,0.2,1,3', 'pose:0,0,0,0.3,0,3']),
    'nowhere_door': (P + 'guard.strange.client.NowhereDoorModel', '-', ['nowhere_door'], ['pose:0,1,0', 'pose:0.5,1,0', 'pose:1,1,0', 'pose:1,-1,0', 'pose:0,1,1.5']),      # open, to which side, shakes
    'scarecrow': (P + 'guard.strange.client.ScarecrowModel', '-', ['scarecrow'], ['pose:%d,%d' % (k, (0, -20, 0, 40, 0, 0, 0, 0)[k]) for k in range(8)]),      # which of its eight ways of standing, how far its head is turned
})

def dump(name, out):
    model, entity, _, samples = SPEC[name]
    path = os.path.join(out, name + '.json')
    args = [DUMP, model, METHOD.get(name, 'texturedModelData'), entity] + (samples if entity != '-' or samples and samples[0].startswith('pose:') else [])
    r = subprocess.run(args, capture_output=True, text=True)
    err = [l for l in r.stderr.splitlines() if 'JAVA_TOOL_OPTIONS' not in l and '_JAVA_OPTIONS' not in l and '_JAVA_OPTIONS' not in l and l.strip()]
    if err:
        print(name, 'stderr:', '\n'.join(err[:12]))
    lines = [l for l in r.stdout.splitlines() if l.startswith('{"model"')]
    if lines:
        open(path, 'w').write(lines[-1])
    else:
        print(name, 'NOT DUMPED', r.stdout[-300:])
    return path

def textures(name, tex=TEX):
    return [(Image.open(os.path.join(tex, t + '.png')), i > 0) for i, t in enumerate(SPEC[name][2])]

def picture(name, out, tex=TEX, px=5, fresh=False):
    path = os.path.join(out, name + '.json')
    if fresh or not os.path.exists(path):
        dump(name, out)
    return turnaround(path, textures(name, tex), px=px)

def faces(name, out, tex=TEX, px=8):
    """Straight on from the front, the side and the back: for looking at a face and at what wraps round."""
    return turnaround(os.path.join(out, name + '.json'), textures(name, tex), px=px, views=((0, 0), (-90, 0), (180, 0), (-35, 20)))

def poses(name, out, tex=TEX, px=4, fresh=False, **kw):
    path = os.path.join(out, name + '.json')
    if fresh or not os.path.exists(path):
        dump(name, out)
    return strip(path, textures(name, tex), px=px, **kw)

def sheet(names, out, tex=TEX, px=4, cols=4, fresh=False):
    ims = []
    for n in names:
        i = picture(n, out, tex, px, fresh)
        k = px
        while (i.width > 460 or i.height > 300) and k > 1:
            k -= 1
            i = picture(n, out, tex, k)
        ims.append((n, i))
    cw = max(i.width for _, i in ims) + 8; ch = max(i.height for _, i in ims) + 20
    rows = (len(ims) + cols - 1) // cols
    sh = Image.new('RGBA', (cw * cols, ch * rows), (46, 42, 66, 255))
    d = ImageDraw.Draw(sh)
    for k, (n, i) in enumerate(ims):
        x, y = (k % cols) * cw, (k // cols) * ch
        sh.paste(i, (x + (cw - i.width) // 2, y + 16 + (ch - 20 - i.height) // 2))
        d.text((x + 6, y + 3), n, fill=(235, 230, 250, 255))
    return sh

if __name__ == '__main__':
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    names = sys.argv[2:] or list(SPEC)
    for n in names:
        dump(n, out)
    sheet(names, out).save(os.path.join(out, 'sheet.png'))
