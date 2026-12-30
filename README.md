# 🇳🇵 Introducing Amit Keyboard v0.3.0

[![Amit Keyboard for Android. A 58.4 KB offline keyboard showing the Roman spelling batau and Nepali choices बताऊ and बताउ.](screenshots/introduction.png)](screenshots/features.png)

Type **English and Nepali** on one familiar QWERTY layout. Try `namaste` for **नमस्ते**, or tap the original spelling to keep it in English. Everything works offline, with no ads, tracking or bloatware.

<!-- release:start -->

**[Download v0.3.0 for Android](https://github.com/Adwrells/amit-keyboard/releases/download/v0.3.0/Amit-Keyboard-0.3.0.apk)** · 58.4 KB APK · Android 8.0+

[Release notes](https://github.com/Adwrells/amit-keyboard/releases/tag/v0.3.0) · [SHA-256 checksum](https://github.com/Adwrells/amit-keyboard/releases/download/v0.3.0/SHA256SUMS.txt) · [All releases](https://github.com/Adwrells/amit-keyboard/releases)

<!-- release:end -->

[Typing guide](#typing-guide) · [Letter tables](#nepali-alphabet) · [Screenshots](#screenshots) · [Feature poster](screenshots/features.png) · [Build instructions](#build-on-windows)

## At a glance

| | What you get |
| --- | --- |
| 🇳🇵 **Smart typing** | Live Devanagari conversion, 11 vowels, 33 base consonants, half letters, conjuncts and both Latin and Nepali digits. Expand the suggestion strip to see more readings. |
| 💬 **Word choices** | Syllable and context suggestions work independently. Opt in to rank alternatives by how often you select them. |
| 🦀 **Lightweight design** | Rust handles basic phonetics with a Java fallback. No third-party runtime dependencies. Choose Light, Dark, AMOLED, Glass light or Glass dark. |
| ⌨️ **Quick controls** | Hold Space to switch languages, slide on Space to move the cursor, or hold Backspace to keep deleting. |
| 🔒 **Privacy** | No internet permission or cloud processing. Password fields bypass predictions. Optional learning uses SHA-256 word identifiers and AES-GCM encryption for counts, with the key in Android Keystore. Reset learning anytime. |

### What we tested

| Internal check | Result |
| --- | --- |
| Rust and Java on the Android emulator | 25,000 matching conversions |
| Typing and editing | 436,386 synthetic assertions and 1,759 Nepali alphabet cases passed |
| Encrypted storage | 17 checks passed, including rejection of wrong keys and tampered data |
| Release APK | SHA-256, APK signature and signing certificate verified |

These are project tests. Independent security review is still pending. [See the test conditions](#performance) or [share feedback](https://github.com/Adwrells/amit-keyboard/issues).

**Upgrading from the public v0.2.0 release?** Install the new APK over it. Both releases use the same signing key.

**Switching from a test build?** The new APK uses a different signing key. Uninstalling the old test build removes local preferences and learned counts. Enable and select Amit Keyboard again after installing.

## What changed in v0.3.0

| Try this | What happens |
| --- | --- |
| Type `Sanchay` after `namaste` | The visible alternative stays **सञ्चै**. Expand to choose **सञ्चय**. Space still accepts **सन्छय**. For the greeting, type `sanchai` for **सञ्चै** directly. |
| Type `sancho` | Choose **सञ्चो** or expand for **सन्चो**. The keyboard skips the extra **सञ्छो** variant. |
| Type `nagar`, `kamal` or `mandir` | Space accepts **नगर**, **कमल** or **मन्दिर**. The old literal readings remain available. |
| Compare `bharat` and `bhaarat` | Use **भरत** or **भारत**. Double the first vowel for the long sound. |
| Tap `?123` | The first page includes `*` and `"`. Use the second page for brackets, `_`, `=` and more. |

Sound matching considers one nasal cluster at a time. It adds alternatives only when a slot is free. Exact words and explicit `xv` joins take priority. The separate vowel rule changes some defaults for unlisted words. Check the live reading before accepting a name.

Romanized Nepali also works in supported web text boxes, subject lines, names, postal addresses and filters. Email addresses, URLs and passwords stay in Latin mode.

## Screenshots

| Light | Dark | AMOLED |
| --- | --- | --- |
| ![Light keyboard showing batau, बताऊ and बताउ](screenshots/light.png) | ![Dark keyboard with Romanized Nepali on Space](screenshots/dark.png) | ![AMOLED keyboard with a black background](screenshots/amoled.png) |

<details>
<summary>See the three-step setup and practice field</summary>

<img src="screenshots/setup.png" alt="Amit Keyboard setup at step three with a practice field and typing tips" width="300">

</details>

Captured with v0.2.0 on the Android API 37 emulator. Each theme shows the same three choices for `batau`.

## Typing guide

Open **Amit Keyboard → Typing language** and tap **English** or **Romanized Nepali**. The highlighted choice and Space label stay in sync. Your choice is saved for the next session.

Check the label on **Space**. Hold it and release without moving to switch between English and Romanized Nepali. Tap each sequence from left to right. Use lowercase unless you want a capital letter in the Latin spelling.

**No diacritics needed.** Type `Ksa` or `ks` and tap **क्ष**. Space alone keeps the direct reading (`Ksa` → क्सा). The same shortcut works in `ksi` → क्षि and `ksitij` → क्षितिज as suggestions. Type `s` for स, श or ष, `jna` for ज्ञ and `sri` for श्री. Expand the alternatives if needed. For direct input, use `ksh`, `gy` and `shrii`.

For marked Roman letters, tap plain keys and choose the intended alternative. Try `t` → ट, `th` → ठ, `d` → ड, `dh` → ढ, `n` → ण / ङ / ञ, `i` → ई, `u` → ऊ and `r` → ऋ. The direct reading stays first. For example, `ti` keeps ति and offers टि. Exact dictionary words take priority.

**Long vowels and alternate spellings.** Type `ii` or `ee` for ई and `uu` or `oo` for ऊ. The same endings work after consonants, as in `kii` → की and `kuu` → कू. For ऋ, कृ, अं and अः, use `rri`, `krri`, `axm` and `axh` directly or select the alternative after `ri`, `kri`, `am` and `ah`. Try `kshitij` → क्षितिज, `jigyasa` → जिज्ञासा, `gyan` → ज्ञान and `shrii` → श्री without spaces.

### Type hi, हि or हाइ

<img src="screenshots/hi.png" width="480" alt="Illustration of the h and i keys with the Latin greeting hi and Nepali हाइ">

| What you want | What to tap |
| --- | --- |
| hi | In English, tap `h` then `i`. In Nepali mode, tap the original `hi` in the left slot. |
| Hi | Tap Shift, `h`, `i`. In Nepali mode select `Hi` on the left. |
| हि | Type `hi` and tap Space. |
| ही | Type `hi` and select ही. |
| हाइ or हाई | Type `hi`, tap the arrow above the keys, then choose the spelling. |
| आए | Type `aae` and tap Space. Choose आये if that is the spelling you want. |

Space accepts the live reading and adds one space. To keep typing without adding a space, tap the displayed reading directly. You can replace a word after Space until you begin the next word. If learning is on, alternatives may move, so look for the text instead of a fixed slot.

### Try a few words

| English meaning | Tap | Nepali |
| --- | --- | --- |
| Hello | `namaste` | नमस्ते |
| What’s up? | `ke` Space `chha` then `?123` and `?` | के छ? |
| Tell me | `malai` Space `batau` or `bataau` | मलाई बताऊ |
| Home | `ghar` | घर |
| Friend | `sathi` | साथी |
| Thank you | `dhanyabad` | धन्यवाद |
| I go home | `ma` Space `ghar` Space `janchu` | म घर जान्छु |
| Water | `paani` | पानी |
| Me too | `ma` Space `pani` | म पनि |
| School | `school` | स्कूल |
| Nepali | `nepali` | नेपाली |

For mixed text such as **Hi साथी**, type `Hi` in Romanized Nepali, choose the Latin spelling, tap Space, then type `sathi`. To keep any English word unchanged, use the left suggestion or switch to English.

### Keyboard controls

| Action | Result |
| --- | --- |
| Tap Space | Accept the current reading and insert a space |
| Hold Space and release | Switch between English and Romanized Nepali |
| Hold Space and drag left or right | Move the cursor |
| Hold Backspace | Keep deleting until you lift your finger |
| Tap the suggestion arrow | See more readings when available |
| Press a letter | See it above your finger, except in password fields |
| Tap the theme icon | Choose Light, Dark, AMOLED, Glass light or Glass dark |

In Romanized Nepali, try `ghar` → **घर**, `aae` → **आए** or `00125` → **००१२५**. You can change a suggestion after pressing Space until you start the next word.

## Nepali alphabet

Tap **।** beside Space to end a sentence in Romanized Nepali, as in **म घर जान्छु।** Switch to `?123` for a dot. English keeps its usual period.

[Open the full-size chart](screenshots/nepali-letters.png) or use the tables below to look up a letter. These shortcuts are specific to Amit Keyboard.

<img src="screenshots/nepali-letters.png" width="600" alt="Romanized Nepali key sequences for vowels, consonants, signs and joined letters">



### स्वरवर्ण · Independent vowels

| Vowel | Tap alone | Sign | Example | Tap |
|---|---|---|---|---|
| अ | `a` | Inherent vowel | क | `k` |
| आ | `aa` | ◌ा | का | `ka` |
| इ | `i` | ◌ि | कि | `ki` |
| ई | `ee` or `ii` | ◌ी | की | `kee` or `kii` |
| उ | `u` | ◌ु | कु | `ku` |
| ऊ | `oo` or `uu` | ◌ू | कू | `koo` or `kuu` |
| ऋ | `rri` | ◌ृ | कृ | `krri` |
| ए | `e` | ◌े | के | `ke` |
| ऐ | `ai` | ◌ै | कै | `kai` |
| ओ | `o` | ◌ो | को | `ko` |
| औ | `au` | ◌ौ | कौ | `kau` |

क and ख are consonants (व्यञ्जन). The Roman labels are keyboard taps. Type `k` for क or `kh` for ख. Adding `a` gives का or खा with the vowel sign ा. The short i mark appears to the left in कि even though you tap `k` before `i`.

### व्यञ्जनवर्ण · 33 basic consonants

| Group | Letters and taps |
|---|---|
| क वर्ग | क `k`　ख `kh`　ग `g`　घ `gh`　ङ `ng` |
| च वर्ग | च `c`　छ `ch`　ज `j`　झ `jh`　ञ `ny` |
| ट वर्ग | ट `tt`　ठ `tth`　ड `dd`　ढ `ddh`　ण `nn` |
| त वर्ग | त `t`　थ `th`　द `d`　ध `dh`　न `n` |
| प वर्ग | प `p`　फ `ph`　ब `b`　भ `bh`　म `m` |
| अन्तःस्थ | य `y`　र `r`　ल `l`　व `v` |
| ऊष्म | श `sh`　ष `ss`　स `s`　ह `h` |

Additional single-key shortcuts include `q` or `x` for क, `z` for ज, `f` for फ and `w` for व. Use doubled letters to distinguish ट from त, ड from द, ण from न and ष from स. Shift changes the Latin spelling but does not select a different Nepali consonant.

### चिह्न · Signs

| Sign | With अ | With क | Tap suffix |
| --- | --- | --- | --- |
| अनुस्वार ◌ं | अं `axm` | कं `kxm` | `xm` |
| चन्द्रबिन्दु ◌ँ | अँ `axn` | कँ `kxn` | `xn` |
| विसर्ग ◌ः | अः `axh` | कः `kxh` | `xh` |
| हलन्त ◌् | — | क् `kxv` | `xv` |

अं and अः commonly appear beside vowels on school charts. They combine अ with a sign. The dotted circle shows where a mark attaches. Do not type the circle.

### आधा अक्षर · Half letters

In Romanized Nepali, add `xv` after a consonant to type a halant. Keep typing in the same word to join the next consonant. For example, `k` → क, `kxv` → क्, `kxvr` → क्र, `kxvri` → क्रि. Backspace removes one Roman key at a time. The font determines whether a joined form or a visible halant appears.

| Group | Half letters and taps |
| --- | --- |
| क वर्ग | क् `kxv`　ख् `khxv`　ग् `gxv`　घ् `ghxv`　ङ् `ngxv` |
| च वर्ग | च् `cxv`　छ् `chxv`　ज् `jxv`　झ् `jhxv`　ञ् `nyxv` |
| ट वर्ग | ट् `ttxv`　ठ् `tthxv`　ड् `ddxv`　ढ् `ddhxv`　ण् `nnxv` |
| त वर्ग | त् `txv`　थ् `thxv`　द् `dxv`　ध् `dhxv`　न् `nxv` |
| प वर्ग | प् `pxv`　फ् `phxv`　ब् `bxv`　भ् `bhxv`　म् `mxv` |
| अन्तःस्थ | य् `yxv`　र् `rxv`　ल् `lxv`　व् `vxv` |
| ऊष्म | श् `shxv`　ष् `ssxv`　स् `sxv`　ह् `hxv` |

Try `kxvss` → क्ष, `txvr` → त्र, `jxvny` → ज्ञ and `shxvr` → श्र. Use `txvt` for त्त because `tt` gives ट.

### संयुक्त अक्षर · Joined letters

| Letter | Parts | Tap |
|---|---|---|
| क्ष | क् + ष | `ksh` |
| त्र | त् + र | `tr` |
| ज्ञ | ज् + ञ | `gy` |
| श्र | श् + र | `shr` |
| क्र | क् + र | `kr` |
| क्त | क् + त | `kt` |
| क्क | क् + क | `kk` |

Type **क्षितिज** directly with `kshitij`. For an unfamiliar word, you can still commit each syllable by selecting its suggestion without a space.

### अङ्क · Digits

Tap `?123` in a normal text field. In Romanized Nepali, `0123456789` produces **०१२३४५६७८९**. Select the original number to keep Latin digits. For example, `00125` offers **00125** and **००१२५**. Tap `ABC` to return. Numeric-only and password fields bypass suggestions.

| English | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Nepali | ० | १ | २ | ३ | ४ | ५ | ६ | ७ | ८ | ९ |

<details>
<summary>Practice all 462 consonant and sign combinations</summary>

The next two tables cover 33 consonants × 14 endings. Use the full sequence shown in each cell. For **गै**, **दै** and **भै**, select the alternate reading after typing `gai`, `dai` or `bhai`. Space accepts the words गाई, दाइ and भाइ instead.

#### Long आ through ए

| Base | ◌ा | ◌ि | ◌ी | ◌ु | ◌ू | ◌ृ | ◌े |
|---|---|---|---|---|---|---|---|
| क | का `kaa` | कि `ki` | की `kee` | कु `ku` | कू `koo` | कृ `krri` | के `ke` |
| ख | खा `khaa` | खि `khi` | खी `khee` | खु `khu` | खू `khoo` | खृ `khrri` | खे `khe` |
| ग | गा `gaa` | गि `gi` | गी `gee` | गु `gu` | गू `goo` | गृ `grri` | गे `ge` |
| घ | घा `ghaa` | घि `ghi` | घी `ghee` | घु `ghu` | घू `ghoo` | घृ `ghrri` | घे `ghe` |
| ङ | ङा `ngaa` | ङि `ngi` | ङी `ngee` | ङु `ngu` | ङू `ngoo` | ङृ `ngrri` | ङे `nge` |
| च | चा `caa` | चि `ci` | ची `cee` | चु `cu` | चू `coo` | चृ `crri` | चे `ce` |
| छ | छा `chaa` | छि `chi` | छी `chee` | छु `chu` | छू `choo` | छृ `chrri` | छे `che` |
| ज | जा `jaa` | जि `ji` | जी `jee` | जु `ju` | जू `joo` | जृ `jrri` | जे `je` |
| झ | झा `jhaa` | झि `jhi` | झी `jhee` | झु `jhu` | झू `jhoo` | झृ `jhrri` | झे `jhe` |
| ञ | ञा `nyaa` | ञि `nyi` | ञी `nyee` | ञु `nyu` | ञू `nyoo` | ञृ `nyrri` | ञे `nye` |
| ट | टा `ttaa` | टि `tti` | टी `ttee` | टु `ttu` | टू `ttoo` | टृ `ttrri` | टे `tte` |
| ठ | ठा `tthaa` | ठि `tthi` | ठी `tthee` | ठु `tthu` | ठू `tthoo` | ठृ `tthrri` | ठे `tthe` |
| ड | डा `ddaa` | डि `ddi` | डी `ddee` | डु `ddu` | डू `ddoo` | डृ `ddrri` | डे `dde` |
| ढ | ढा `ddhaa` | ढि `ddhi` | ढी `ddhee` | ढु `ddhu` | ढू `ddhoo` | ढृ `ddhrri` | ढे `ddhe` |
| ण | णा `nnaa` | णि `nni` | णी `nnee` | णु `nnu` | णू `nnoo` | णृ `nnrri` | णे `nne` |
| त | ता `taa` | ति `ti` | ती `tee` | तु `tu` | तू `too` | तृ `trri` | ते `te` |
| थ | था `thaa` | थि `thi` | थी `thee` | थु `thu` | थू `thoo` | थृ `thrri` | थे `the` |
| द | दा `daa` | दि `di` | दी `dee` | दु `du` | दू `doo` | दृ `drri` | दे `de` |
| ध | धा `dhaa` | धि `dhi` | धी `dhee` | धु `dhu` | धू `dhoo` | धृ `dhrri` | धे `dhe` |
| न | ना `naa` | नि `ni` | नी `nee` | नु `nu` | नू `noo` | नृ `nrri` | ने `ne` |
| प | पा `paa` | पि `pi` | पी `pee` | पु `pu` | पू `poo` | पृ `prri` | पे `pe` |
| फ | फा `phaa` | फि `phi` | फी `phee` | फु `phu` | फू `phoo` | फृ `phrri` | फे `phe` |
| ब | बा `baa` | बि `bi` | बी `bee` | बु `bu` | बू `boo` | बृ `brri` | बे `be` |
| भ | भा `bhaa` | भि `bhi` | भी `bhee` | भु `bhu` | भू `bhoo` | भृ `bhrri` | भे `bhe` |
| म | मा `maa` | मि `mi` | मी `mee` | मु `mu` | मू `moo` | मृ `mrri` | मे `me` |
| य | या `yaa` | यि `yi` | यी `yee` | यु `yu` | यू `yoo` | यृ `yrri` | ये `ye` |
| र | रा `raa` | रि `ri` | री `ree` | रु `ru` | रू `roo` | रृ `rrri` | रे `re` |
| ल | ला `laa` | लि `li` | ली `lee` | लु `lu` | लू `loo` | लृ `lrri` | ले `le` |
| व | वा `vaa` | वि `vi` | वी `vee` | वु `vu` | वू `voo` | वृ `vrri` | वे `ve` |
| श | शा `shaa` | शि `shi` | शी `shee` | शु `shu` | शू `shoo` | शृ `shrri` | शे `she` |
| ष | षा `ssaa` | षि `ssi` | षी `ssee` | षु `ssu` | षू `ssoo` | षृ `ssrri` | षे `sse` |
| स | सा `saa` | सि `si` | सी `see` | सु `su` | सू `soo` | सृ `srri` | से `se` |
| ह | हा `haa` | हि `hi` | ही `hee` | हु `hu` | हू `hoo` | हृ `hrri` | हे `he` |

#### ऐ through औ and four signs

| Base | ◌ै | ◌ो | ◌ौ | ◌ं | ◌ँ | ◌ः | ◌् |
|---|---|---|---|---|---|---|---|
| क | कै `kai` | को `ko` | कौ `kau` | कं `kxm` | कँ `kxn` | कः `kxh` | क् `kxv` |
| ख | खै `khai` | खो `kho` | खौ `khau` | खं `khxm` | खँ `khxn` | खः `khxh` | ख् `khxv` |
| ग | गै `gai` | गो `go` | गौ `gau` | गं `gxm` | गँ `gxn` | गः `gxh` | ग् `gxv` |
| घ | घै `ghai` | घो `gho` | घौ `ghau` | घं `ghxm` | घँ `ghxn` | घः `ghxh` | घ् `ghxv` |
| ङ | ङै `ngai` | ङो `ngo` | ङौ `ngau` | ङं `ngxm` | ङँ `ngxn` | ङः `ngxh` | ङ् `ngxv` |
| च | चै `cai` | चो `co` | चौ `cau` | चं `cxm` | चँ `cxn` | चः `cxh` | च् `cxv` |
| छ | छै `chai` | छो `cho` | छौ `chau` | छं `chxm` | छँ `chxn` | छः `chxh` | छ् `chxv` |
| ज | जै `jai` | जो `jo` | जौ `jau` | जं `jxm` | जँ `jxn` | जः `jxh` | ज् `jxv` |
| झ | झै `jhai` | झो `jho` | झौ `jhau` | झं `jhxm` | झँ `jhxn` | झः `jhxh` | झ् `jhxv` |
| ञ | ञै `nyai` | ञो `nyo` | ञौ `nyau` | ञं `nyxm` | ञँ `nyxn` | ञः `nyxh` | ञ् `nyxv` |
| ट | टै `ttai` | टो `tto` | टौ `ttau` | टं `ttxm` | टँ `ttxn` | टः `ttxh` | ट् `ttxv` |
| ठ | ठै `tthai` | ठो `ttho` | ठौ `tthau` | ठं `tthxm` | ठँ `tthxn` | ठः `tthxh` | ठ् `tthxv` |
| ड | डै `ddai` | डो `ddo` | डौ `ddau` | डं `ddxm` | डँ `ddxn` | डः `ddxh` | ड् `ddxv` |
| ढ | ढै `ddhai` | ढो `ddho` | ढौ `ddhau` | ढं `ddhxm` | ढँ `ddhxn` | ढः `ddhxh` | ढ् `ddhxv` |
| ण | णै `nnai` | णो `nno` | णौ `nnau` | णं `nnxm` | णँ `nnxn` | णः `nnxh` | ण् `nnxv` |
| त | तै `tai` | तो `to` | तौ `tau` | तं `txm` | तँ `txn` | तः `txh` | त् `txv` |
| थ | थै `thai` | थो `tho` | थौ `thau` | थं `thxm` | थँ `thxn` | थः `thxh` | थ् `thxv` |
| द | दै `dai` | दो `do` | दौ `dau` | दं `dxm` | दँ `dxn` | दः `dxh` | द् `dxv` |
| ध | धै `dhai` | धो `dho` | धौ `dhau` | धं `dhxm` | धँ `dhxn` | धः `dhxh` | ध् `dhxv` |
| न | नै `nai` | नो `no` | नौ `nau` | नं `nxm` | नँ `nxn` | नः `nxh` | न् `nxv` |
| प | पै `pai` | पो `po` | पौ `pau` | पं `pxm` | पँ `pxn` | पः `pxh` | प् `pxv` |
| फ | फै `phai` | फो `pho` | फौ `phau` | फं `phxm` | फँ `phxn` | फः `phxh` | फ् `phxv` |
| ब | बै `bai` | बो `bo` | बौ `bau` | बं `bxm` | बँ `bxn` | बः `bxh` | ब् `bxv` |
| भ | भै `bhai` | भो `bho` | भौ `bhau` | भं `bhxm` | भँ `bhxn` | भः `bhxh` | भ् `bhxv` |
| म | मै `mai` | मो `mo` | मौ `mau` | मं `mxm` | मँ `mxn` | मः `mxh` | म् `mxv` |
| य | यै `yai` | यो `yo` | यौ `yau` | यं `yxm` | यँ `yxn` | यः `yxh` | य् `yxv` |
| र | रै `rai` | रो `ro` | रौ `rau` | रं `rxm` | रँ `rxn` | रः `rxh` | र् `rxv` |
| ल | लै `lai` | लो `lo` | लौ `lau` | लं `lxm` | लँ `lxn` | लः `lxh` | ल् `lxv` |
| व | वै `vai` | वो `vo` | वौ `vau` | वं `vxm` | वँ `vxn` | वः `vxh` | व् `vxv` |
| श | शै `shai` | शो `sho` | शौ `shau` | शं `shxm` | शँ `shxn` | शः `shxh` | श् `shxv` |
| ष | षै `ssai` | षो `sso` | षौ `ssau` | षं `ssxm` | षँ `ssxn` | षः `ssxh` | ष् `ssxv` |
| स | सै `sai` | सो `so` | सौ `sau` | सं `sxm` | सँ `sxn` | सः `sxh` | स् `sxv` |
| ह | है `hai` | हो `ho` | हौ `hau` | हं `hxm` | हँ `hxn` | हः `hxh` | ह् `hxv` |

</details>

## Prediction settings

<img src="screenshots/context.png" width="300" alt="After म, typing ga offers गर्छु alongside ga and गा">

Open **Amit Keyboard → Suggestions**. You can change each feature separately.

| Control | Default | Try it |
| --- | --- | --- |
| Syllable suggestions | On | Type `batau` without hyphens. Space accepts **बताऊ**. Tap **बताउ** for the reading ब + ता + उ. Try `banau` → बनाउ and `sikau` → सिकाउ as alternatives. |
| Context suggestions | On | Type `ma`, Space, then `ga`. Look for **गर्छु**. After म, `pani` gives **पनि**. Use `paani` for **पानी**. |
| Learn from suggestion taps | Off | Choose a built-in alternative repeatedly to move it higher among alternatives. |

Context uses a few handwritten cues from the previous word. It can miss the intended meaning. The leftmost choice always preserves the original Roman letters.

### Optional learning

Enable **Learn from suggestion taps** in setup to promote frequently chosen built-in Nepali alternatives. The original spelling and Space reading stay fixed. Counts stay on the device in an encrypted table. Reset suggestions or turn off learning to clear them. No network service is involved.

## Performance

<!-- typing-summary:start -->

**Android emulator · API 37 · earlier build.** All 240 synthetic edits drew the expected text. These timings include a 35 ms simulated press for letters. Backspace fires on touch-down.

| Action | Median | P95 |
|---|---:|---:|
| English letter | 64.15 ms | 82.30 ms |
| English Backspace | 27.50 ms | 36.07 ms |
| Nepali letter | 62.65 ms | 74.87 ms |
| Nepali Backspace | 27.96 ms | 36.24 ms |

> **Timing limits** · This short repeated sequence measured touch-down to editor draw. It does not measure spelling accuracy, sustained typing, the latest build or Galaxy S23 performance.

<!-- typing-summary:end -->

<!-- checks:start -->

**Local checks · 2026-12-20 UTC** — 1759 alphabet cases, 369 focused checks, 436386 synthetic assertions and 17 storage checks passed. The test APK passed signing and packaged manifest checks. Independent security review remains pending.

<!-- checks:end -->

The release-signed APK upgraded from v0.2.0 on an offline API 37 x86_64 emulator. It passed 12 sound checks, 27 vowel checks, 17 editing checks and language switching. The Windows and Android probes each matched Rust and Java on 25,000 synthetic inputs. The earlier latency figures do not measure this release or physical phone performance.

## Build on Windows

Use PowerShell 7, JDK 17 and the Android SDK. The tested toolchain uses SDK Platform 37.0 and Build-Tools 36.0.0. For native builds, install Rust with rustup and Android NDK r30. Set `ANDROID_NDK_HOME` to the extracted NDK directory if it differs from `$ANDROID_HOME/ndk/android-ndk-r30`. Set `JAVA_HOME` or put the JDK on your path. Set `ANDROID_HOME` if your SDK is outside the standard Android Studio location.

```powershell
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
./tests/check.ps1
./tests/native.ps1  # Windows x64, Rust MSVC toolchain and JAVA_HOME
./build.ps1
# To build only the Java fallback instead, run ./build.ps1 -JavaOnly
```

The checks include 1,759 mandatory Nepali tap sequences, synthetic editing and stress tests, encrypted storage checks and Android registration checks. They need only the JDK and PowerShell. The build reruns them, compiles the Rust core, JNI bridge, Java sources and resources, and produces an aligned **unsigned** APK at `out/Amit-unsigned.apk`. No Gradle or third-party runtime libraries are required. R8 shortens code names, so keep `mapping.txt` from the build folder in `out` to read crash reports.

## Try it on Android

For a source build, sign the unsigned APK with your own test key using [Android's signing tools](https://developer.android.com/tools/apksigner). For the smallest APK, add `--v1-signing-enabled false --v3-signing-enabled false` to `apksigner sign`. Android 8.0 and later accept v2 signatures. Install it on a test device or emulator, then open **Amit Keyboard** from the app drawer. The setup screen guides you through enabling it, choosing it as your input method and trying the practice field.

## Privacy and limitations

The keyboard requests no network permission. It processes text on the device and stores language and theme preferences. Password fields bypass predictions. The small built-in vocabulary supports phonetic readings, prefix suggestions and simple typo matching. Some words and ambiguous spellings will need manual selection.

The app targets Android API 35 with a minimum of API 26. Emulator checks do not establish compatibility or performance on every phone.

### What happens with unfamiliar words?

The [engine](src/Engine.java) includes 120 Roman spellings in its `WORDS` table. Some are variants of the same word. For unknown input it combines sounds into Devanagari and offers nearby spellings when available. The first slot keeps the exact Latin input. Predictions are approximate and Space accepts the current reading.

Try unfamiliar names one syllable at a time if the suggested reading misses. Coverage still needs independent review.

## Feedback

Help improve Amit Keyboard by [opening an issue](https://github.com/Adwrells/amit-keyboard/issues). For a spelling suggestion, share a made-up Romanized example and the Nepali word you expected. For a bug, include your phone model, Android version and steps to reproduce it.
