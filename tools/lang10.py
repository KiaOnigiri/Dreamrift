# The words of the dreams that are bottled to be run. Run from gen_data.py after lang7b.py.
for name, en, ru, hen, hru in [
        ('trial_chest', 'Chest of the Trial', 'Ларец испытания',
         'A Weaver sets it on a woven island of their own dream: that is the end of the dream others will run. What you lay in it is what they find. One to a dream.',
         'Ткач ставит его на тканом острове своего сна: это конец сна, который будут проходить другие. Что положишь в него, то они и найдут. Один на сон.'),
        ('trial_board', 'Board of Trials', 'Доска испытаний',
         'Stands in the middle of a quiet backwater. Read it to be told the dreams that go about in flasks, and who ran each quickest.',
         'Стоит посреди тихой заводи. Прочти её, чтобы узнать, какие сны ходят во флаконах и кто прошёл каждый быстрее всех.')]:
    t(f'block.{M}.{name}', en, ru)
    t(f'block.{M}.{name}.hint', hen, hru)
item('dream_flask', 'Flask for a Dream', 'Флакон для сна',
     'Hold it to the chest of your trial, in your own dream: it takes the dream as it stands. Passes between the layers of itself.',
     'Поднеси к ларцу испытания в своём сне: он наберёт сон таким, как он есть. Сам проходит между слоями.')
t(f'item.{M}.dream_flask.of', 'A dream of %s', 'Сон игрока %s')
t(f'item.{M}.dream_flask.of_sandman', "A dream out of the Sandman's sack", 'Сон из мешка Песочника')
t(f'item.{M}.dream_flask.full', 'Drink it: your next sleep leads into this dream. One run.', 'Выпей: следующий сон приведёт в этот сон. Одно прохождение.')
t(f'item.{M}.dream_flask.proof', 'A proof draught: only the author can drink it. Until they reach the chest, no one else is given this dream.',
  'Пробный: выпить может только автор. Пока он сам не дойдёт до ларца, этот сон никому не достанется.')
t(f'item.{M}.memory_shard.camp', 'his camp', 'его стоянка')
t(f'item.{M}.memory_shard.camp.says', 'A shard of the memory of the Uninvited: here he lies asleep while he walks in the dreams of others', 'Осколок памяти Незваного: здесь он спит, пока ходит по чужим снам')
t(f'command.{M}.seepage.on', 'Dreams seep into the waking world', 'Сны просачиваются в явь')
t(f'command.{M}.seepage.off', 'Dreams do not seep into the waking world', 'Сны в явь не просачиваются')

for key, en, ru in [
        ('weaver', 'Only a Weaver lays a trial', 'Испытание собирает только Ткач'),
        ('on_isle', 'It stands on a woven island of your dream, and nowhere else', 'Он ставится на тканом острове твоего сна и больше нигде'),
        ('one', 'Your dream has its chest of the trial already', 'В твоём сне уже стоит ларец испытания'),
        ('not_yours', 'This is not your trial to lay', 'Это не твоё испытание'),
        ('gone', 'The dream that was in it is gone', 'Сна, который в нём был, больше нет'),
        ('locked', 'The nightmare of this dream holds the lid down. Answer its rule', 'Кошмар этого сна держит крышку. Разгадай его правило'),
        ('seed_blank', 'Turn the seed to a rule first: sneak and use it in your hand', 'Сначала выбери семени правило: присядь и примени его в руке'),
        ('rule_unsolved', 'A rule you have not answered yourself cannot be laid on a trial', 'Правило, которое ты не разгадал сам, в испытание не положить'),
        ('rule_twice', 'This rule lies on the trial already', 'Это правило уже лежит на испытании'),
        ('rules_full', 'A trial carries no more than %s rules', 'В испытании не больше %s правил'),
        ('rule_laid', 'The rules of the trial: %s. They go into the dream with the next flask you fill', 'Правила испытания: %s. Они войдут в сон со следующим набранным флаконом'),
        ('rules_none', 'No rule lies on the trial', 'На испытании нет ни одного правила'),
        ('rules_cleared', 'The rules are taken off the trial. The seeds are spent', 'Правила сняты с испытания. Семена потрачены'),
        ('no_rules', 'none', 'нет'),
        ('flask_full', 'There is a dream in this flask already', 'В этом флаконе уже есть сон'),
        ('flask_empty', 'It is empty. Hold it to the chest of your trial, in your own dream', 'Он пуст. Поднеси его к ларцу испытания в своём сне'),
        ('state_open', 'The trial is not bottled yet. Rules: %s', 'Испытание ещё не набрано во флакон. Правила: %s'),
        ('state_unproven', 'The dream as it stands has not been run by you. Rules: %s', 'Сон в нынешнем виде ты ещё не прошёл. Правила: %s'),
        ('state_proven', 'You have run this dream: it can be bottled for others. Rules: %s', 'Этот сон тобой пройден: его можно набирать для других. Правила: %s'),
        ('filled', 'The dream is in the flask. Rules: %s. Whoever drinks it runs it once', 'Сон во флаконе. Правила: %s. Кто выпьет, пройдёт его один раз'),
        ('proof', 'A proof draught. Rules: %s. Drink it and run your dream to its chest: until then no one else is given it',
         'Пробный флакон. Правила: %s. Выпей и дойди в своём сне до ларца: до тех пор он никому не достанется'),
        ('unproven', 'Its author has not run this dream yet', 'Автор сам ещё не прошёл этот сон'),
        ('awake_only', 'It is drunk awake, before lying down', 'Его пьют наяву, перед тем как лечь'),
        ('already', 'A dream waits for your next sleep already', 'Один сон уже ждёт твоего следующего сна'),
        ('drunk', 'The dream is in you. Your next sleep leads into it instead of your own', 'Сон в тебе. Следующий сон приведёт в него, а не в твой собственный'),
        ('begun', 'A dream of %s. Rules: %s. Its chest is the end of it', 'Сон игрока %s. Правила: %s. Его ларец и есть конец'),
        ('begun_sandman', "A dream out of the Sandman's sack. Rules: %2$s. Its chest is the end of it", 'Сон из мешка Песочника. Правила: %2$s. Его ларец и есть конец'),
        ('rule_answered', 'The rule is answered: %s. The chest is free', 'Правило разгадано: %s. Ларец свободен'),
        ('proven', 'You have run your own dream, in %s. It can be bottled for others now', 'Ты прошёл собственный сон за %s. Теперь его можно набирать для других'),
        ('passed', 'The trial is run: %s', 'Испытание пройдено: %s'),
        ('passed_by', '%s has run your dream in %s', '%s прошёл твой сон за %s'),
        ('lost', 'The dream slipped away before its chest. Nothing is lost but the flask', 'Сон ускользнул раньше, чем ты дошёл до ларца. Потерян только флакон'),
        ('board.title', 'Dreams that go about in flasks', 'Сны, что ходят во флаконах'),
        ('board.dream', 'A dream of %s. Rules: %s', 'Сон игрока %s. Правила: %s'),
        ('board.unrun', '  no one has run it yet', '  его ещё никто не прошёл'),
        ('board.mark', '  %s. %s, %s', '  %s. %s, %s'),
        ('board.none', 'No Weaver of this world has bottled a dream yet', 'Ни один Ткач этого мира ещё не набрал сон во флакон'),
        ('board.sandman', "Of the Sandman's own dreams %s of %s have been run; the quickest run is %s's, %s", 'Из снов самого Песочника пройдено %s из %s; самое быстрое прохождение у %s, %s'),
        ('board.yours', 'You have run %s; your quickest took %s', 'Ты прошёл %s; самое быстрое заняло %s')]:
    t(f'message.{M}.trial.{key}', en, ru)
entry('trials', 'Dreams to go', 'Сны на вынос',
      'A Weaver can make of their own dream a dream for others to run. The islands that came off the loom, with the traps and guardians on them, are the way; one or two rules of nightmare may lie on it; a chest of the trial on one of the islands is the end. The dream is bottled in a flask, and whoever drinks the flask comes into that dream with their next sleep instead of their own. The author runs it first: until they have reached their own chest, no one else is given it.',
      'Ткач может сделать из своего сна сон, который будут проходить другие. Острова со станка вместе с ловушками и стражами на них составляют путь; на него можно положить одно или два правила кошмара; ларец испытания на одном из островов служит концом. Сон набирают во флакон, и тот, кто выпил флакон, со следующим сном попадает не в свой сон, а в этот. Первым его проходит автор: пока он сам не дошёл до своего ларца, сон никому не достанется.')
t('sonnik.dreamrift.trials.note', 'Your dream is bottled and run by you. Runs begun: %s · quickest: %s · dreams of others you have run: %s',
  'Твой сон набран и пройден тобой. Начато прохождений: %s · самые быстрые: %s · чужих снов пройдено тобой: %s')
t('sonnik.dreamrift.trials.note_unproven', 'Your dream is bottled, and you have yet to run it yourself. Runs begun: %s · quickest: %s · dreams of others you have run: %s',
  'Твой сон набран, но ты сам его ещё не прошёл. Начато прохождений: %s · самые быстрые: %s · чужих снов пройдено тобой: %s')
t('sonnik.dreamrift.trials.note_none', 'You have bottled no dream of your own. Dreams of others you have run: %s', 'Своего сна ты во флакон не набирал. Чужих снов пройдено тобой: %s')
t(f'message.{M}.ruin.scrap', 'A scrap of somebody\'s dream lies here', 'Здесь лежит обрывок чьего-то сна')
