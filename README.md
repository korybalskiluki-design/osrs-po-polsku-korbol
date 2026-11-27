# OSRS po polsku (Korbol)

Społecznościowe spolszczenie Old School RuneScape dla RuneLite. Pierwsza wersja tłumaczy często używane opcje menu pod prawym przyciskiem oraz wyświetla polskie napisy do rozpoznanych dialogów i tekstów dziennika zadań.

| W grze | Z wtyczką |
| --- | --- |
| Talk-to | Porozmawiaj |
| Bank | Otworz bank |
| Examine | Zbadaj |
| Click here to continue | Kliknij, aby kontynuować |

Opcje menu korzystają z podstawowych liter łacińskich. Napisy wyświetlane przez RuneLite mają polskie znaki. Teksty spoza słowników są po angielsku. Pełne dialogi i dzienniki większości zadań czekają na tłumaczenie.

Każdy z dwóch rodzajów tłumaczeń można wyłączyć w ustawieniach wtyczki. Wszystkie tłumaczenia pochodzą z dołączonych słowników. Wtyczka nie wysyła tekstu gry, czatu ani danych konta do usług zewnętrznych.

## Instalacja po publikacji

Po przyjęciu projektu wyszukaj w Plugin Hub **OSRS po polsku (Korbol)** i kliknij **Install**.

## Rozwój słownika

Plik `src/main/resources/pl/osrs/menu.tsv` zawiera opcje menu, a `teksty.tsv` dialogi i teksty dziennika. Zapisz każdą parę jako osobny wiersz UTF-8. Oddziel angielski tekst od polskiego jednym tabulatorem. Zachowaj w kluczu oryginalną pisownię i interpunkcję. Przed dodaniem wpisu sprawdź go w grze. Nazwy przedmiotów w menu pozostają po angielsku, dzięki czemu łatwo znaleźć je na wiki i giełdzie.

## Test deweloperski

Uruchom zadanie `run` z zainstalowanego Gradle (`gradle run`) albo z IntelliJ. Procedurę testowania z Jagex Account opisuje [dokumentacja RuneLite](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

W testowym kliencie włącz **OSRS po polsku (Korbol)** i kliknij bankiera prawym przyciskiem. Sprawdź polskie opcje, a następnie wybierz jedną i upewnij się, że uruchamia tę samą akcję co oryginał. Sprawdź napis dialogowy, angielski odpowiednik dla brakującego wpisu i działanie każdego przełącznika osobno. Powtórz test z włączonym Menu Entry Swapper.

## RuneLite reviewers

Community Polish translation for common right-click options, dialogues, and selected quest journal text. Menu labels are changed after entries are assembled. A text overlay reads supported widgets and shows matches from bundled dictionaries. The plugin does not change menu entry order, action types, or targets. It has no network services or new dependencies. Development entry point `pl.osrs.Start` lives in the test source set.
