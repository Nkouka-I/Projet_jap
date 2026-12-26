# Liste des kana et de leurs romaji

Référence pour le script d'insertion (T3). Hiragana et katakana ont les mêmes romaji : chaque ligne du tableau donne donc **deux** kana à insérer.

- Le **premier** romaji, en gras, est le **principal** (`est_principal = 1`).
- Les suivants sont **acceptés** (`est_principal = 0`).

**Total : 104 kana par alphabet, soit 208 lignes dans la table `kana`.**

## Décisions du PO

| Question | Décision |
|---|---|
| Romaji principal de ぢ / ヂ | **ji** (même prononciation que じ) |
| Romaji principal de づ / ヅ | **zu** (même prononciation que ず) |
| Romaji principal de を / ヲ | **wo**, pour le distinguer de お *(hypothèse, à valider avec le client à la Sprint Review)* |
| ん / ン | **n** principal, **nn** accepté, comme au clavier japonais *(hypothèse, à valider)* |
| Petit っ / ッ | **Exclu** : il ne se lit pas seul, il double la consonne suivante |
| ヴ et katakana étendus (ファ, ティ…) | **Exclus du Sprint 1**, ajoutés au Product Backlog |
| ぢゃ, ぢゅ, ぢょ | **Exclus** : très rares, et se lisent comme じゃ, じゅ, じょ |
| ゐ, ゑ (anciens kana) | **Exclus** : plus utilisés |

## 1. Kana de base (46)

`accent = 'aucun'`, `est_combinaison = 0`

| Hiragana | Katakana | Romaji |
|---|---|---|
| あ | ア | **a** |
| い | イ | **i** |
| う | ウ | **u** |
| え | エ | **e** |
| お | オ | **o** |
| か | カ | **ka** |
| き | キ | **ki** |
| く | ク | **ku** |
| け | ケ | **ke** |
| こ | コ | **ko** |
| さ | サ | **sa** |
| し | シ | **shi**, si |
| す | ス | **su** |
| せ | セ | **se** |
| そ | ソ | **so** |
| た | タ | **ta** |
| ち | チ | **chi**, ti |
| つ | ツ | **tsu**, tu |
| て | テ | **te** |
| と | ト | **to** |
| な | ナ | **na** |
| に | ニ | **ni** |
| ぬ | ヌ | **nu** |
| ね | ネ | **ne** |
| の | ノ | **no** |
| は | ハ | **ha** |
| ひ | ヒ | **hi** |
| ふ | フ | **fu**, hu |
| へ | ヘ | **he** |
| ほ | ホ | **ho** |
| ま | マ | **ma** |
| み | ミ | **mi** |
| む | ム | **mu** |
| め | メ | **me** |
| も | モ | **mo** |
| や | ヤ | **ya** |
| ゆ | ユ | **yu** |
| よ | ヨ | **yo** |
| ら | ラ | **ra** |
| り | リ | **ri** |
| る | ル | **ru** |
| れ | レ | **re** |
| ろ | ロ | **ro** |
| わ | ワ | **wa** |
| を | ヲ | **wo**, o |
| ん | ン | **n**, nn |

## 2. Kana avec dakuten (20)

`accent = 'dakuten'`, `est_combinaison = 0`

| Hiragana | Katakana | Romaji |
|---|---|---|
| が | ガ | **ga** |
| ぎ | ギ | **gi** |
| ぐ | グ | **gu** |
| げ | ゲ | **ge** |
| ご | ゴ | **go** |
| ざ | ザ | **za** |
| じ | ジ | **ji**, zi |
| ず | ズ | **zu** |
| ぜ | ゼ | **ze** |
| ぞ | ゾ | **zo** |
| だ | ダ | **da** |
| ぢ | ヂ | **ji**, di |
| づ | ヅ | **zu**, du |
| で | デ | **de** |
| ど | ド | **do** |
| ば | バ | **ba** |
| び | ビ | **bi** |
| ぶ | ブ | **bu** |
| べ | ベ | **be** |
| ぼ | ボ | **bo** |

## 3. Kana avec handakuten (5)

`accent = 'handakuten'`, `est_combinaison = 0`

| Hiragana | Katakana | Romaji |
|---|---|---|
| ぱ | パ | **pa** |
| ぴ | ピ | **pi** |
| ぷ | プ | **pu** |
| ぺ | ペ | **pe** |
| ぽ | ポ | **po** |

## 4. Combinaisons sans accent (21)

`accent = 'aucun'`, `est_combinaison = 1`

| Hiragana | Katakana | Romaji |
|---|---|---|
| きゃ | キャ | **kya** |
| きゅ | キュ | **kyu** |
| きょ | キョ | **kyo** |
| しゃ | シャ | **sha**, sya |
| しゅ | シュ | **shu**, syu |
| しょ | ショ | **sho**, syo |
| ちゃ | チャ | **cha**, tya |
| ちゅ | チュ | **chu**, tyu |
| ちょ | チョ | **cho**, tyo |
| にゃ | ニャ | **nya** |
| にゅ | ニュ | **nyu** |
| にょ | ニョ | **nyo** |
| ひゃ | ヒャ | **hya** |
| ひゅ | ヒュ | **hyu** |
| ひょ | ヒョ | **hyo** |
| みゃ | ミャ | **mya** |
| みゅ | ミュ | **myu** |
| みょ | ミョ | **myo** |
| りゃ | リャ | **rya** |
| りゅ | リュ | **ryu** |
| りょ | リョ | **ryo** |

## 5. Combinaisons avec dakuten (9)

`accent = 'dakuten'`, `est_combinaison = 1`

| Hiragana | Katakana | Romaji |
|---|---|---|
| ぎゃ | ギャ | **gya** |
| ぎゅ | ギュ | **gyu** |
| ぎょ | ギョ | **gyo** |
| じゃ | ジャ | **ja**, jya, zya |
| じゅ | ジュ | **ju**, jyu, zyu |
| じょ | ジョ | **jo**, jyo, zyo |
| びゃ | ビャ | **bya** |
| びゅ | ビュ | **byu** |
| びょ | ビョ | **byo** |

## 6. Combinaisons avec handakuten (3)

`accent = 'handakuten'`, `est_combinaison = 1`

| Hiragana | Katakana | Romaji |
|---|---|---|
| ぴゃ | ピャ | **pya** |
| ぴゅ | ピュ | **pyu** |
| ぴょ | ピョ | **pyo** |

## Romaji partagés entre plusieurs kana

Ces romaji ne doivent être insérés **qu'une fois** dans la table `romaji` (sa colonne `transcription` est `UNIQUE`), puis reliés à chaque kana concerné :

| Romaji | Kana |
|---|---|
| ji | じ, ぢ (et ジ, ヂ) |
| zu | ず, づ (et ズ, ヅ) |
| o | お, を (et オ, ヲ) |

⚠️ **Pour Mob (T7) et pour le futur QCM (US3)** : じ et ぢ ont le même romaji principal *ji*. Une question de QCM ne doit jamais proposer deux fois la même réponse.
