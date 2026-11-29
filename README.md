# OSRS po polsku (Korbol)

Społecznościowe spolszczenie Old School RuneScape dla RuneLite. Wtyczka tłumaczy często używane opcje menu oraz rozpoznany tekst dialogów i otwartych dzienników zadań.

## Wersja robocza 0.9

Tytuł, rozpoznane wiersze dziennika i przetłumaczone odpowiedzi dialogowe pojawiają się wewnątrz okien gry. Wtyczka zachowuje znaczniki koloru i przekreślenia oraz przywraca angielski tekst po narysowaniu klatki. Rozpoznane komunikaty systemowe trafiają do panelu nad czatem. W ustawieniach można niezależnie włączyć menu, dialogi i dzienniki oraz komunikaty systemowe.

Boczna lista zadań pokazuje przetłumaczone tytuły i liczniki wraz z natywnymi kolorami i stanem ukończenia. Rozpoznane komunikaty wywołane przez „Zbadaj” są tłumaczone w czacie gry. Dla tej funkcji dostępny jest osobny przełącznik.

Rozpoznane etykiety działają w panelu i poradniku umiejętności. Komunikat o awansie tłumaczy nazwę umiejętności i zachowuje uzyskany poziom. Przy oknie NPC wtyczka tłumaczy rozpoznaną nazwę rozmówcy. W dialogach i dziennikach prośby o przyniesienie znanego przedmiotu mogą korzystać ze słownika nazw, a wybory dotyczące znanego zadania korzystają z przetłumaczonego tytułu.

Bank, punkt depozytowy, ekran ofert i historia Wielkiej Giełdy mają polskie etykiety. Wtyczka zachowuje liczby, separatory, kolory i treść wpisaną do wyszukiwarki. Rozpoznane nazwy przedmiotów mogą się pojawić po polsku na ekranie oferty. Ceny zachowują swoją wartość, a nazwa jednostki odmienia się jako „moneta”, „monety” lub „monet”.

Opcjonalny licznik pokazuje liczbę dopasowanych, różnych wpisów wśród odczytanych tekstów dialogu lub dziennika w bieżącym oknie. Komunikaty systemowe i menu są poza tym pomiarem. Wynik z jednego okna nie opisuje całej gry. Do oceny celu 90% potrzebna jest próbka ekranów i sesji obejmująca różne zadania i aktywności.

| W grze | Z wtyczką |
| --- | --- |
| Talk-to | Porozmawiaj |
| Bank | Otworz bank |
| Examine | Zbadaj |
| Click here to continue | Kliknij, aby kontynuować |

Menu, dialogi i dzienniki korzystają z podstawowych liter łacińskich. Panel komunikatów RuneLite wyświetla polskie znaki. Słownik obejmuje tytuły wszystkich 220 pozycji z katalogu `Quest` w RuneLite 1.13.8, wliczając minizadania i podzadania. Wspólne reguły tłumaczą między innymi sposób rozpoczęcia zadania i wymagane poziomy umiejętności. Pozostałe wpisy dziennika i kwestie NPC zależą od pokrycia słownika.

Rozpoznane nazwy przedmiotów i potworów są tłumaczone w menu gry, w tym po kliknięciu prawym przyciskiem na przedmiot w ekwipunku albo na ziemi. Kolor nazwy, dawka lub liczba ładunków pozostają widoczne. Angielska nazwa jest przywracana po narysowaniu klatki, dzięki czemu inne dodatki mogą jej używać w swoich operacjach. Osobne etykiety wtyczek, takich jak Ground Items, mają własne źródła tekstu.

Wtyczka zawiera gotowe słowniki i reguły tłumaczeń. Działa bez dodatkowej instalacji i bez połączeń z usługami tłumaczeniowymi. Kwestie i wpisy bez dopasowania wyświetlają się w oryginale.

## Instalacja po publikacji

Po przyjęciu projektu wyszukaj w Plugin Hub **OSRS po polsku (Korbol)** i kliknij **Install**.

## Rozwój słownika

Plik `src/main/resources/pl/osrs/menu.tsv` zawiera opcje menu, `teksty.tsv` dialogi i teksty dziennika, `przedmioty.tsv` nazwy przedmiotów, `potwory.tsv` nazwy potworów i NPC, `handel.tsv` etykiety banku i Wielkiej Giełdy, `opisy.tsv` teksty opcji „Zbadaj”, a `komunikaty.tsv` komunikaty systemowe. Zapisz każdą parę jako osobny wiersz UTF-8. Oddziel angielski tekst od polskiego jednym tabulatorem. Zachowaj w kluczu oryginalną pisownię i interpunkcję. Przed dodaniem wpisu sprawdź go w grze.

Autorzy mogą przygotować szkic z pliku UTF-8 zawierającego po jednej angielskiej kwestii w wierszu. Przy uruchomionym lokalnym Ollama z modelem `qwen2.5:7b` polecenie `gradle prepareQuestTranslations --args="kwestie-en.txt szkic.tsv"` zapisuje nowe pary do osobnego pliku. Po sprawdzeniu treści i nazw przenieś zaakceptowane wpisy do `teksty.tsv`. Narzędzie przygotowujące szkice jest dostępne w projekcie deweloperskim.

Format pergaminu porównano z transkrypcjami [Goblin Diplomacy](https://oldschool.runescape.wiki/w/Transcript:Goblin_Diplomacy/Journal) i [While Guthix Sleeps](https://oldschool.runescape.wiki/w/Transcript:While_Guthix_Sleeps/Journal). Krótkie kwestie i wybory sprawdzono m.in. w [transkrypcji The Blood Moon Rises](https://oldschool.runescape.wiki/w/Transcript:The_Blood_Moon_Rises) oraz poradnikach [Doric's Quest](https://oldschool.runescape.wiki/w/Doric%27s_Quest/Quick_guide), [One Small Favour](https://oldschool.runescape.wiki/w/One_Small_Favour/Quick_guide) i [In Aid of the Myreque](https://oldschool.runescape.wiki/w/In_Aid_of_the_Myreque). Oryginalne teksty gry należą do Jagex.

Katalog nazw przedmiotów i NPC pochodzi z lokalnych danych klienta. Kolejne krótkie wybory sprawdzono w poradnikach [The Grand Tree](https://oldschool.runescape.wiki/w/The_Grand_Tree/Quick_guide), [Fairytale I](https://oldschool.runescape.wiki/w/Fairytale_I_-_Growing_Pains/Quick_guide), [Rune Mysteries](https://oldschool.runescape.wiki/w/Rune_Mysteries/Quick_guide) i [The Restless Ghost](https://oldschool.runescape.wiki/w/The_Restless_Ghost/Quick_guide).

Opisy opcji „Zbadaj” pochodzą z lokalnego cache klienta. Kolejne wybory zweryfikowano w poradnikach [The Fremennik Trials](https://oldschool.runescape.wiki/w/The_Fremennik_Trials/Quick_guide), [Family Crest](https://oldschool.runescape.wiki/w/Family_Crest/Quick_guide), [Plague City](https://oldschool.runescape.wiki/w/Plague_City/Quick_guide) i [Fishing Contest](https://oldschool.runescape.wiki/w/Fishing_Contest).

## Test deweloperski

Uruchom zadanie `run` z zainstalowanego Gradle (`gradle run`) albo z IntelliJ. Procedurę testowania z Jagex Account opisuje [dokumentacja RuneLite](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

W testowym kliencie włącz **OSRS po polsku (Korbol)** i kliknij bankiera prawym przyciskiem. Sprawdź polskie opcje, a następnie wybierz jedną i upewnij się, że uruchamia tę samą akcję co oryginał. Sprawdź napis dialogowy, angielski odpowiednik dla brakującego wpisu i działanie każdego przełącznika osobno. Powtórz test z włączonym Menu Entry Swapper.

Otwórz dziennik zadania zawierający kilka linii, włącz licznik pokrycia i sprawdź, czy brakujące tłumaczenia obniżają wynik. Wywołaj rozpoznany komunikat gry i sprawdź, czy napis znika po kilku sekundach. Wyślij zwykłą wiadomość na czacie i upewnij się, że panel jej nie wyświetla.

## RuneLite reviewers

Community Polish translation for common menu options, item and NPC targets, dialogue, and quest journal text. The production plugin reads bundled resources and restores display changes after each frame. It performs no network calls. The development launcher and optional draft generator live in the test source set.
