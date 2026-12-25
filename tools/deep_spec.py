"""Those who live in the deep, for the viewer that looks at creatures without the game (tools/preview/all.py): name: (model, entity, pictures, poses)."""
M = 'com.windykindy49.dreamrift.deep.client.model.'
SPEC = {
    'lamp_jelly': (M + 'LampJellyModel', '-', ['deep/lamp_jelly_0', 'deep/lamp_jelly_0_glow'], ['pulse:%s,%s' % (s, a) for s, a in ((0, 0), (0.08, 10), (0.16, 20), (0.4, 40), (0.7, 60), (0.95, 80))]),
    'tailor_fish': (M + 'TailorFishModel', '-', ['deep/tailor_fish'], ['swim:%s,%s,%s,0' % p for p in ((0, 0, 0), (8, 0.4, 0), (16, 0.8, 0), (24, 1, 0), (30, 1, 0.6), (36, 1, 1))]),
    'diver': (M + 'DiverModel', '-', ['deep/diver', 'deep/diver_glow'], ['walk:%s,%s,%s,%s,%s,%s,%s,%s,%s,%s' % p for p in ((0, 0, 0, 0, 0, 'false', 0, 'false', 'false', 'false'), (2, 0.4, 20, 20, 0, 'false', 0, 'false', 'false', 'false'),
              (5.7, 0.4, 40, -20, 0, 'false', 0, 'false', 'false', 'false'), (9.4, 0.4, 60, 0, 0, 'false', 0, 'false', 'false', 'false'), (0, 0, 30, 0, 10, 'true', 0, 'false', 'false', 'false'), (0, 0, 30, 0, 0, 'false', 0.4, 'false', 'false', 'false'),
              (0, 0, 30, 30, 0, 'false', 0, 'false', 'true', 'false'), (0, 0, 30, 0, -10, 'false', 0, 'false', 'true', 'true'))]),
    'diver_named': (M + 'DiverModel', '-', ['deep/diver_named', 'deep/diver_named_glow'], ['walk:0,0,30,30,0,false,0,false,true,false']),
    'ferrywoman': (M + 'FerrywomanModel', '-', ['deep/ferrywoman'], ['knit:%s,%s,%s,%s,%s,%s' % p for p in ((0, 0, 24, 'false', 'false', 'false'), (4, 0, 24, 'false', 'false', 'false'), (8, 30, 10, 'true', 'false', 'false'), (13, -50, 0, 'true', 'false', 'false'),
              (20, 20, 5, 'true', 'true', 'false'), (30, 0, 20, 'false', 'false', 'true'), (34, 0, 20, 'false', 'false', 'true'))] + ['asleep:0', 'asleep:35']),
    'fallen_whale': (M + 'FallenWhaleModel', '-', ['deep/fallen_whale', 'deep/fallen_whale_glow'], ['pose:0,0,0', 'pose:20,7,0', 'pose:40,31,1']),
    'bell': (M + 'BellModel', '-', ['deep/bell', 'deep/bell_glow'], ['pose:0,0,0,0,0', 'pose:-1,1,0.3,0.6,0.5']),
    'bundle': (M + 'BundleModel', '-', ['deep/bundle'], []),
    'suit': (M + 'SuitModel', '-', ['../models/armor/deep_suit'], []),
    'anchorman': (M + 'AnchormanModel', '-', ['deep/anchorman', 'deep/anchorman_glow'], ['pose:%s,%s,%s,%s,%s' % p for p in ((0, 0, 0, 0, 0), (20, 0.4, 0, 0, 0), (30, 0.9, 0, 0, 0), (40, 0, 1, 10, 0), (46, 0, 1, 17, 0), (60, 0, 2, 40, 0),
              (66, 0, 2, 46, 1), (70, 0, 3, 17, 0), (80, 0, 3, 24, 0), (90, 0, 3, 34, 0), (100, 0, 4, 40, 0), (110, 0, 4, 152, 0))]),
    'hook': (M + 'ThrownModels$Hook', '-', ['deep/hook'], []),
    'harpoon': (M + 'ThrownModels$Harpoon', '-', ['deep/harpoon'], []),
    'angler': (M + 'AnglerModel', '-', ['deep/angler'], ['pose:%s,%s,%s,%s' % p for p in ((0, 0, 0, 0), (30, 0, 30, 0), (60, 1, 2, 0), (62, 1, 4, 0), (66, 1, 8, 0), (90, 1, 32, 0), (120, 2, 8, 0), (140, 2, 26, 0), (160, 0, 0, 12))]),
    'passing': (M + 'PassingModel', '-', ['deep/passing'], ['pose:%s,%s' % p for p in ((0, 0), (35, 0), (70, 0), (105, 1))]),
    'goldfish': (M + 'GoldfishModel', '-', ['deep/goldfish'], []),
    'swing': (M + 'SwingModel', '-', ['deep/swing'], []),
}
