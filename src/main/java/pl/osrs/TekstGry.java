package pl.osrs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.runelite.api.Quest;

final class TekstGry
{
    private static final Pattern LINE_BREAK = Pattern.compile("(?i)<br\\s*/?>|\\R");
    private static final Pattern TAG = Pattern.compile("<[^>]*>");
    private static final Pattern STYLED_LINE = Pattern.compile("((?:<[^>]*>|\\s)*)([^<>]+?)((?:<[^>]*>|\\s)*)");
    private static final Pattern LEVEL_REQUIREMENT = Pattern.compile("(Combat )?Level (\\d+)(?: (.+))?");
    private static final Pattern QUEST_CONVERSATION = Pattern.compile(
        "((?:<[^>]*>)*)(?:I can start this (quest|miniquest) by (?:talking|speaking) to"
            + "|I (?:need to|should) (?:talk|speak) to) (.+)",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern START_LOCATION = Pattern.compile(" (?:in|at|on|near|outside) ", Pattern.CASE_INSENSITIVE);
    private static final Pattern MULTIPLE_SENTENCES = Pattern.compile("[.!?].");
    private static final Pattern QUEST_LIST_PROGRESS = Pattern.compile(
        "^((?:<[^>]*>)*)((?:Completed|Quest Points|Total Quest Points):)(?=\\s|<|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SKILL_PROGRESS = Pattern.compile(
        "^((?:<[^>]*>)*)((?:Total level|Total XP|Current XP|Experience|Next level|Remaining XP|XP to next level|Level):)"
            + "(?=\\s|<|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SKILL_ADVANCE = Pattern.compile(
        "(?:Congratulations[!,]? )?(?:you(?:'ve| have)? )?just advanced (?:an? |your )?(.+?) level[.!]?",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern NEW_SKILL_LEVEL = Pattern.compile(
        "Your (.+?) level is now (\\d{1,3})[.!]?", Pattern.CASE_INSENSITIVE);
    private static final Pattern SKILL_GUIDE = Pattern.compile("(?:View (?:the )?)?(.+?) guide", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRADE_CAPTIONS = Pattern.compile(
        "^((?:<[^>]*>)*)((?:Grand Exchange|Default quantity|Showing items|"
            + "Show items whose names contain the following text|Withdraw as|Buying|Selling|Bought|Sold|"
            + "Guide price|Quantity|Price per item|Price|Total price):)(?=\\s|<|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BANK_TITLE = Pattern.compile(
        "^((?:<[^>]*>)*)The Bank of Gielinor(?=\\s|<|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern COIN_AMOUNT = Pattern.compile(
        "^((?:\\s|<[^>]*>)*)(\\d{1,10}|\\d{1,3}(?:,\\d{3}){1,3}) coins?(?=\\s|<|$)",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern CREATE_OFFER = Pattern.compile("Create (<col=[0-9a-f]{1,8}>)(Buy|Sell)(</col>) offer",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern TRADE_AMOUNT = Pattern.compile("(Withdraw|Deposit|Buy|Sell)[ -](\\d{1,10})",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern SEARCH_RESULTS = Pattern.compile(" \\(([\\d,]+) found\\)(?=(?:<[^>]*>)*$)",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern GET_ITEMS = Pattern.compile(
        "(I (?:need to|should) (?:bring|get|find)|(?:Please )?bring me|Could you bring me)"
            + " (?:(a|an|some|\\d{1,5}) )?([^.!?]+?)([.!?])?",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern QUEST_TOPIC = Pattern.compile("(Talk about|Start|Begin) (.+?)([.!?])?",
        Pattern.CASE_INSENSITIVE);
    private static final Set<String> QUEST_NAMES = Arrays.stream(Quest.values())
        .map(quest -> quest.getName().toLowerCase(Locale.ROOT))
        .collect(Collectors.toUnmodifiableSet());

    private TekstGry() {}

    static List<String> entries(String text, boolean journal, Slownik dictionary)
    {
        if (text == null)
        {
            return List.of();
        }
        String whole = plain(LINE_BREAK.matcher(text).replaceAll(" "));
        if (whole.isEmpty())
        {
            return List.of();
        }
        if (!journal || dictionary.translate(whole) != null)
        {
            return List.of(whole);
        }
        List<String> entries = new ArrayList<>();
        for (String line : LINE_BREAK.split(text))
        {
            String entry = plain(line);
            if (!entry.isEmpty())
            {
                entries.add(entry);
            }
        }
        return entries;
    }

    static String plain(String text)
    {
        return TAG.matcher(text).replaceAll("")
            .replace("&nbsp;", " ").replace('\u00a0', ' ')
            .replace("&apos;", "'").replace("&amp;", "&")
            .replaceAll("\\s+", " ").strip();
    }

    static String translateJournal(String text, Slownik dictionary)
    {
        return translateLines(text, line -> translateLine(line, dictionary, true));
    }

    static String translateQuestList(String text, Slownik dictionary)
    {
        if (text == null || text.isBlank())
        {
            return text;
        }
        String caption = translateCaption(text, dictionary, QUEST_LIST_PROGRESS);
        return caption == null ? translateLine(text, dictionary, false) : caption;
    }

    private static String translateCaption(String text, Slownik dictionary, Pattern pattern)
    {
        Matcher progress = pattern.matcher(text);
        if (progress.find())
        {
            String caption = dictionary.translate(progress.group(2));
            if (caption != null)
            {
                return progress.group(1) + Slownik.forGameFont(caption) + text.substring(progress.end());
            }
        }
        return null;
    }

    static String translateDialogue(String text, Slownik dictionary)
    {
        if (text == null || text.isBlank())
        {
            return text;
        }
        String joined = LINE_BREAK.matcher(text).replaceAll(" ");
        String translated = translateLine(joined, dictionary, false);
        return joined.equals(translated) ? translateLines(text, line -> translateLine(line, dictionary, false)) : translated;
    }

    static String translateTradeText(String text, Slownik dictionary, Function<String, String> itemLookup)
    {
        return translateLines(text, line ->
        {
            String exact = translateStyled(line, raw ->
            {
                String entry = dictionary.translate(raw);
                return entry == null ? itemLookup.apply(raw) : entry;
            });
            return line.equals(exact) ? translateTradeLabel(line, dictionary, itemLookup) : exact;
        });
    }

    private static String translateTradeLabel(String text, Slownik dictionary, Function<String, String> itemLookup)
    {
        Matcher caption = TRADE_CAPTIONS.matcher(text);
        if (caption.find())
        {
            String title = caption.group(2);
            String translated = dictionary.translate(title);
            if (translated != null)
            {
                String value = text.substring(caption.end());
                return caption.group(1) + Slownik.forGameFont(translated) + translateTradeValue(title, value, itemLookup);
            }
        }
        Matcher bank = BANK_TITLE.matcher(text);
        if (bank.find())
        {
            return bank.group(1) + "Bank Gielinoru" + text.substring(bank.end());
        }
        Matcher offer = CREATE_OFFER.matcher(text);
        if (offer.matches())
        {
            String type = "buy".equalsIgnoreCase(offer.group(2)) ? "kupna" : "sprzedazy";
            return "Utworz oferte " + offer.group(1) + type + offer.group(3);
        }
        return translateCoinAmount(text);
    }

    private static String translateTradeValue(String title, String value, Function<String, String> itemLookup)
    {
        switch (title.toLowerCase(Locale.ROOT))
        {
            case "buying:":
            case "selling:":
            case "bought:":
            case "sold:":
                return translateStyled(value, itemLookup);
            case "guide price:":
            case "price per item:":
            case "price:":
            case "total price:":
                return translateCoinAmount(value);
            case "showing items:":
            case "show items whose names contain the following text:":
                Matcher results = SEARCH_RESULTS.matcher(value);
                if (results.find() && value.lastIndexOf("<col=") <= value.lastIndexOf("</col>", results.start()))
                {
                    return value.substring(0, results.start()) + " (wyniki: " + results.group(1) + ")"
                        + value.substring(results.end());
                }
                return value;
            default:
                return value;
        }
    }

    private static String translateCoinAmount(String text)
    {
        Matcher coins = COIN_AMOUNT.matcher(text);
        if (!coins.find())
        {
            return text;
        }
        long amount = Long.parseLong(coins.group(2).replace(",", ""));
        long last = amount % 10;
        long lastTwo = amount % 100;
        String unit = amount == 1 ? "moneta" : last >= 2 && last <= 4 && (lastTwo < 12 || lastTwo > 14)
            ? "monety" : "monet";
        String suffix = text.substring(coins.end()).replace("(no fee expected)", "(bez oplaty)")
            .replace(" per item)", " za sztuke)");
        return coins.group(1) + coins.group(2) + " " + unit + suffix;
    }

    static String translateTradeQuantity(String text, Slownik menu)
    {
        Matcher amount = TRADE_AMOUNT.matcher(text);
        if (!amount.matches())
        {
            return null;
        }
        String action = menu.translate(amount.group(1));
        return action == null ? null : action + " " + amount.group(2);
    }

    static String translateQuestPattern(String text, Slownik dictionary, NazwyGry names)
    {
        if (text == null || text.isBlank())
        {
            return text;
        }
        String joined = LINE_BREAK.matcher(text).replaceAll(" ");
        UnaryOperator<String> lineTranslator = line -> translateStyled(line, raw ->
        {
            String topic = translateQuestTopic(raw, dictionary);
            return topic == null ? translateItemRequest(raw, names) : topic;
        });
        String translated = lineTranslator.apply(joined);
        return joined.equals(translated) ? translateLines(text, lineTranslator) : translated;
    }

    static String translateSkillText(String text, Slownik dictionary, NazwyGry names)
    {
        return translateLines(text, line ->
        {
            String progress = translateCaption(line, dictionary, SKILL_PROGRESS);
            return progress == null ? translateStyled(line, raw -> translateSkillEntry(raw, dictionary, names)) : progress;
        });
    }

    private static String translateSkillEntry(String raw, Slownik dictionary, NazwyGry names)
    {
        String entry = dictionary.translate(raw);
        if (entry == null)
        {
            entry = translateSkillNotice(raw, dictionary);
        }
        if (entry == null)
        {
            entry = translateSkillGuide(raw, dictionary);
        }
        return entry == null ? names.item(raw) : entry;
    }

    private static String translateSkillNotice(String text, Slownik dictionary)
    {
        Matcher advance = SKILL_ADVANCE.matcher(text.replace('’', '\''));
        if (advance.matches())
        {
            if ("skill".equalsIgnoreCase(advance.group(1)))
            {
                return "Gratulacje! Awans o poziom!";
            }
            String skill = dictionary.translate("Skill: " + advance.group(1));
            return skill == null ? null : "Gratulacje! Nowy poziom w " + skill + ".";
        }
        Matcher level = NEW_SKILL_LEVEL.matcher(text);
        if (level.matches())
        {
            String skill = dictionary.translate("Skill: " + level.group(1));
            return skill == null ? null : "Poziom w " + skill + ": " + level.group(2) + ".";
        }
        return null;
    }

    static String translateSkillGameMessage(String text, Slownik dictionary)
    {
        return translateLines(text, line -> translateStyled(line, raw -> translateSkillNotice(raw, dictionary)));
    }

    static String translateSkillGuide(String text, Slownik dictionary)
    {
        Matcher match = SKILL_GUIDE.matcher(text);
        if (!match.matches() || dictionary.translate("Skill: " + match.group(1)) == null)
        {
            return null;
        }
        String skill = dictionary.translate(match.group(1));
        return skill == null ? null : "Poradnik: " + skill;
    }

    private static String translateItemRequest(String raw, NazwyGry names)
    {
        Matcher request = GET_ITEMS.matcher(raw);
        if (!request.matches())
        {
            return null;
        }
        String item = names.itemOrPlural(request.group(3));
        if (item == null)
        {
            return null;
        }
        String verb = request.group(1).toLowerCase(Locale.ROOT);
        String label;
        if (verb.startsWith("i "))
        {
            label = verb.endsWith("find") ? "Do znalezienia: "
                : verb.endsWith("get") ? "Do zdobycia: " : "Do przyniesienia: ";
        }
        else
        {
            label = verb.startsWith("could") ? "Czy możesz mi przynieść: "
                : verb.startsWith("please") ? "Przynieś mi, proszę: " : "Przynieś mi: ";
        }
        String amount = request.group(2);
        String quantity = amount == null || "some".equalsIgnoreCase(amount) ? ""
            : "a".equalsIgnoreCase(amount) || "an".equalsIgnoreCase(amount) ? "1 x " : amount + " x ";
        return label + quantity + item + (request.group(4) == null ? "" : request.group(4));
    }

    private static String translateQuestTopic(String raw, Slownik dictionary)
    {
        Matcher topic = QUEST_TOPIC.matcher(raw);
        if (!topic.matches())
        {
            return null;
        }
        String title = topic.group(2);
        String suffix = topic.group(3) == null ? "" : topic.group(3);
        if (!suffix.isEmpty() && QUEST_NAMES.contains((title + suffix).toLowerCase(Locale.ROOT)))
        {
            title += suffix;
            suffix = "";
        }
        if (!QUEST_NAMES.contains(title.toLowerCase(Locale.ROOT)))
        {
            return null;
        }
        String polish = dictionary.translate(title);
        if (polish == null)
        {
            return null;
        }
        String action = "talk about".equalsIgnoreCase(topic.group(1))
            ? "Porozmawiaj o zadaniu " : "Rozpocznij zadanie ";
        return action + '"' + polish + '"' + suffix;
    }

    static String translateStyled(String line, Function<String, String> lookup)
    {
        Matcher styled = STYLED_LINE.matcher(line);
        if (!styled.matches())
        {
            return line;
        }
        String translated = lookup.apply(plain(styled.group(2)));
        return translated == null ? line : styled.group(1) + Slownik.forGameFont(translated) + styled.group(3);
    }

    private static String translateLines(String text, UnaryOperator<String> translator)
    {
        if (text == null || text.isBlank())
        {
            return text;
        }
        StringBuilder result = new StringBuilder(text.length());
        Matcher breaks = LINE_BREAK.matcher(text);
        int start = 0;
        while (breaks.find())
        {
            result.append(translator.apply(text.substring(start, breaks.start())));
            result.append(breaks.group());
            start = breaks.end();
        }
        result.append(translator.apply(text.substring(start)));
        return result.toString();
    }

    private static String translateLine(String line, Slownik dictionary, boolean journal)
    {
        Matcher styled = STYLED_LINE.matcher(line);
        if (!styled.matches())
        {
            return journal ? translateQuestConversation(line, dictionary) : line;
        }
        String original = plain(styled.group(2));
        String translated = dictionary.translate(original);
        if (translated == null && journal)
        {
            Matcher level = LEVEL_REQUIREMENT.matcher(original);
            if (level.matches())
            {
                if (level.group(1) != null && level.group(3) == null)
                {
                    translated = "Poziom bojowy " + level.group(2);
                }
                else if (level.group(1) == null && level.group(3) != null)
                {
                    translated = dictionary.translate("Skill: " + level.group(3));
                    if (translated != null)
                    {
                        translated = "Poziom " + level.group(2) + " w " + translated;
                    }
                }
            }
        }
        if (translated == null)
        {
            return journal ? translateQuestConversation(line, dictionary) : line;
        }
        return styled.group(1) + Slownik.forGameFont(translated) + styled.group(3);
    }

    private static String translateQuestConversation(String line, Slownik dictionary)
    {
        Matcher start = QUEST_CONVERSATION.matcher(line);
        if (!start.matches() || MULTIPLE_SENTENCES.matcher(plain(start.group(3))).find())
        {
            return line;
        }
        String questKind = start.group(2);
        String introduction = "Rozmowa do odbycia: ";
        if (questKind != null)
        {
            introduction = questKind.equalsIgnoreCase("miniquest")
                ? "Rozmowa na początek minizadania: "
                : "Rozmowa na początek zadania: ";
        }
        String destination = start.group(3);
        Matcher location = START_LOCATION.matcher(destination);
        if (!location.find())
        {
            return start.group(1) + Slownik.forGameFont(introduction) + translatedLabel(destination, dictionary);
        }

        String separator = location.group().trim().toLowerCase(java.util.Locale.ROOT);
        String where = separator.equals("near") ? ". W pobliżu: "
            : separator.equals("outside") ? ". Przed: " : ". Miejsce: ";
        return start.group(1) + Slownik.forGameFont(introduction)
            + translatedLabel(destination.substring(0, location.start()), dictionary)
            + Slownik.forGameFont(where)
            + translatedLabel(destination.substring(location.end()), dictionary);
    }

    private static String translatedLabel(String label, Slownik dictionary)
    {
        if (label.endsWith("."))
        {
            return translateLine(label.substring(0, label.length() - 1), dictionary, false) + ".";
        }
        return translateLine(label, dictionary, false);
    }
}
