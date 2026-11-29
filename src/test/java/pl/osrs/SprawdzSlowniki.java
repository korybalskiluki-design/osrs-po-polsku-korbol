package pl.osrs;

import java.util.List;

public final class SprawdzSlowniki
{
    private SprawdzSlowniki() {}

    public static void main(String[] args)
    {
        Slownik menu = new Slownik("menu.tsv");
        Slownik text = new Slownik("teksty.tsv");
        Slownik messages = new Slownik("komunikaty.tsv");
        Slownik items = new Slownik("przedmioty.tsv");
        Slownik monsters = new Slownik("potwory.tsv");
        Slownik descriptions = new Slownik("opisy.tsv");
        String markup = "<col=990000>I need a bucket of milk, a pot of flour and an egg.</col>"
            + "<br/><br>New text without a translation.<br>";

        expect("Otworz bank", Slownik.forGameFont(menu.translate("Bank")));
        expect(List.of("I need a bucket of milk, a pot of flour and an egg.", "New text without a translation."),
            TekstGry.entries(markup, true, text));
        expect(List.of("Can I ask you something?"),
            TekstGry.entries("Can I ask you<br>something?", false, text));
        expect(List.of(), TekstGry.entries("<br> &nbsp; <br/>", true, text));
        expect("Mogę cię o coś zapytać?", text.translate("Can I ask you something?"));
        expect(null, text.translate("New text without a translation."));
        expect("<col=990000>Wschodzi Krwawy Ksiezyc</col>",
            TekstGry.translateJournal("<col=990000>The Blood Moon Rises</col>", text));
        expect("<col=0000ff>Wymagania:</col><br><str>Poziom 74 w wyrebie drewna</str><br/>Unknown line",
            TekstGry.translateJournal("<col=0000ff>Requirements:</col><br><str>Level 74 Woodcutting</str><br/>Unknown line", text));
        expect("Poziom bojowy 110", TekstGry.translateJournal("Combat Level 110", text));
        expect("Sprawy na fali", text.translate("Current Affairs"));
        expect("Rozmowa na poczatek zadania: Ivy Sophista. Miejsce: Taverley.",
            TekstGry.translateJournal("I can start this quest by talking to Ivy Sophista in Taverley.", text));
        expect("Rozmowa na poczatek zadania: <col=990000>goblinscy generalowie</col>. Miejsce: <col=990000>Wioska Goblinow</col>.",
            TekstGry.translateJournal("I can start this quest by talking to <col=990000>the Goblin Generals</col>"
                + " in <col=990000>Goblin Village</col>.", text));
        expect("Musze porozmawiac z kucharzem w zamku Lumbridge.",
            TekstGry.translateJournal("I need to speak to the Cook in Lumbridge Castle.", text));
        expect("Chce kupic wiecej miejsc w banku.",
            TekstGry.translateDialogue("I'd like to buy<br>more bank slots.", text));
        expect("Tak.<br/>Unknown.<br>Nie.", TekstGry.translateDialogue("Yes.<br/>Unknown.<br>No.", text));
        expect("Ojciec Aereck przyslal mnie do ciebie.",
            TekstGry.translateDialogue("Father Aereck sent me<br>to talk to you.", text));
        expect("Banan", items.translate("Banana"));
        expect("Mikstura modlitwy (4)", items.translate("Prayer potion(4)"));
        expect("Bicz z Otchłani", items.translate("abyssal whip"));
        expect("Demon z Otchłani", monsters.translate("Abyssal demon"));
        expect("Zielony smok", monsters.translate("Green dragon"));
        expect("<col=ff0000>Wschodzi Krwawy Ksiezyc</col>",
            TekstGry.translateQuestList("<col=ff0000>The Blood Moon Rises</col>", text));
        expect("Punkty zadan: <col=ffff00>319/357</col>",
            TekstGry.translateQuestList("Quest Points: <col=ffff00>319/357</col>", text));
        expect("Ukonczone: 173/192", TekstGry.translateQuestList("Completed: 173/192", text));
        expect("Mmm, wyglada smakowicie.", TekstGry.translateDialogue("Mmm this looks tasty.", descriptions));
        expect("4 dawki mikstury modlitwy.",
            TekstGry.translateDialogue("4 doses of Prayer restore  potion.", descriptions));
        NazwyGry names = new NazwyGry();
        expect("Porozmawiaj o zadaniu \"Wschodzi Krwawy Ksiezyc\".",
            TekstGry.translateQuestPattern("Talk about The Blood Moon Rises.", text, names));
        expect("Rozpocznij zadanie \"Poszukiwany!\"",
            TekstGry.translateQuestPattern("Start Wanted!", text, names));
        expect("Przynies mi, prosze: 4 x Banan.",
            TekstGry.translateQuestPattern("Please bring me 4 bananas.", text, names));
        expect("I need to bring 4 mystery widgets.",
            TekstGry.translateQuestPattern("I need to bring 4 mystery widgets.", text, names));
        expect("<col=00ff00>Gratulacje! Nowy poziom w wedkarstwie.</col><br>Poziom w wedkarstwie: 73.",
            TekstGry.translateSkillText("<col=00ff00>Congratulations! You've just advanced a Fishing level.</col>"
                + "<br>Your Fishing level is now 73.", text, names));
        expect("Laczny poziom: <col=ffff00>2277</col>",
            TekstGry.translateSkillText("Total level: <col=ffff00>2277</col>", text, names));
        Slownik trade = new Slownik("handel.tsv");
        expect("Bank Gielinoru (GE: 12M, HA: 8M)",
            TekstGry.translateTradeText("The Bank of Gielinor (GE: 12M, HA: 8M)", trade, names::item));
        expect("Widoczne przedmioty: <col=ff0000>Banana</col> (wyniki: 5)",
            TekstGry.translateTradeText("Showing items: <col=ff0000>Banana</col> (5 found)", trade, names::item));
        expect("Widoczne przedmioty: <col=ff0000>Banana (5 found)</col>",
            TekstGry.translateTradeText("Showing items: <col=ff0000>Banana (5 found)</col>", trade, names::item));
        expect("Utworz oferte <col=ff9040>kupna</col>",
            TekstGry.translateTradeText("Create <col=ff9040>Buy</col> offer", trade, names::item));
        expect("Cena za sztuke: <col=ffff00>250,000 monet</col>",
            TekstGry.translateTradeText("Price per item: <col=ffff00>250,000 coins</col>", trade, names::item));
        expect("Kupowanie: <col=ff9040>Banan</col><br>1 / 2",
            TekstGry.translateTradeText("Buying: <col=ff9040>Banana</col><br>1 / 2", trade, names::item));
        expect("1 moneta<br>2 monety<br>12 monet<br>22 monety<br>2,147,483,647 monet",
            TekstGry.translateTradeText("1 coin<br>2 coins<br>12 coins<br>22 coins<br>2,147,483,647 coins",
                trade, names::item));
        expect("Wypłać 864", TekstGry.translateTradeQuantity("Withdraw-864", menu));
        expect("Zadanie ukonczone!", TekstGry.translateQuestList("You have completed a quest!", text));
        expect("Laczne punkty zadan: 319", TekstGry.translateQuestList("Total Quest Points: 319", text));
        expect("Drzwi są zamknięte na klucz.", messages.translate(TekstGry.plain("<col=ff0000>The door is locked.</col>")));
        expect(null, messages.translate("Unknown game notice."));
        System.out.println("Menu, journalling and game message dictionaries passed.");
    }

    private static void expect(Object expected, Object actual)
    {
        if (!java.util.Objects.equals(expected, actual))
        {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
