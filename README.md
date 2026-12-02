# Anything Gear (Fabric, Minecraft 26.3)

Zbroj a nástroje z 16 materiálů (144 předmětů). Všechno se craftí klasickými tvary (helma = 5 kusů, hrudník = 8, kalhoty = 7, boty = 4, nástroje + stick).

## Build
Potřebuješ JDK 25.
1. Nejjednodušší: na https://fabricmc.net/develop vygeneruj šablonu pro 26.3 a z ní si vezmi `gradlew`, `gradlew.bat` a složku `gradle/wrapper`
   (nebo spusť `gradle wrapper --gradle-version 9.5.1`).
2. `./gradlew build`  ->  hotový mod je v `build/libs/anythinggear-1.0.0.jar`
3. Do `mods/` dej tento jar + Fabric API (0.165.0+26.3 nebo novější).
4. Textury/recepty/překlady znovu vygeneruješ: `python3 tools/generate_assets.py` (Pillow).

## Schopnosti (celá sada 4 kusů na sobě)
| Sada | Schopnost |
|---|---|
| Peří | Slow Falling při pádu |
| Seno | žádné fall damage |
| Cukrová třtina | Speed II |
| Redstone | Speed I |
| Amethyst | mezi železem a redstonem |
| Obsidián | imunita vůči výbuchům |
| Smaragd | Hero of the Village + Luck II |
| TNT | F = výbuch každých 10 s, nositeli nic |
| End crystal | F (i držení) = výbuchy bez cooldownu (4 ticky), nositeli nic |
| Uhlí | F = okamžitě vypálí celý stack v ruce (ingoty, maso, cokoli) |
| Láva | chůze po lávě (Shift = potopit), Fire Resistance |
| Voda | chůze po vodě (Shift = potopit), nekonečný dech, Dolphin's Grace |

Nástroje: Láva = podpálí zasaženého, Voda = silný odhoz, TNT = výbuch při každém zásahu (a těžení), End crystal = totéž 2x silnější.
Výbuchy nerozbíjejí bloky (`Abilities.EXPLOSIONS_BREAK_BLOCKS`).

## Poznámky
- Klávesa je ve výchozím stavu **F**, což je i "prohodit ruce". V Options > Controls si jednu z nich přepiš.
- Chůze po tekutinách běží na klientovi. Na dedikovaném serveru dej `allow-flight=true`, jinak může vyhodit za "floating".
- Zbroj pro děti (baby) nemá vlastní texturu, takže se na nich nezobrazí.
- Statistiky jsou v `Mat.java`, texty a ingredience v `tools/generate_assets.py`.
