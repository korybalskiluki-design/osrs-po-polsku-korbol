package pl.osrs;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class Slownik
{
    private final Map<String, String> translations = new HashMap<>();

    Slownik(String file)
    {
        InputStream stream = Slownik.class.getResourceAsStream(file);
        if (stream == null)
        {
            throw new IllegalStateException("Brak słownika: " + file);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))
        {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null)
            {
                number++;
                if (line.isBlank() || line.startsWith("#"))
                {
                    continue;
                }
                String[] columns = line.split("\t", -1);
                if (columns.length != 2 || columns[0].isBlank() || columns[1].isBlank()
                    || translations.putIfAbsent(key(columns[0]), columns[1]) != null)
                {
                    throw new IllegalStateException("Nieprawidłowy wpis w " + file + ", wiersz " + number);
                }
            }
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nie można odczytać " + file, e);
        }
    }

    String translate(String text)
    {
        return text == null ? null : translations.get(key(text));
    }

    static String key(String text)
    {
        return text.replace('’', '\'').replace('\u00a0', ' ').strip()
            .replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    static String forGameFont(String text)
    {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").replace('ł', 'l').replace('Ł', 'L');
    }
}
