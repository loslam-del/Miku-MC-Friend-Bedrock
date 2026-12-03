package dev.miku.friend.dialogue;

import dev.miku.friend.data.MikuMemory;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Context-aware Russian dialogue. Lines are original and intentionally data-driven. */
public final class MikuDialogue {
    private static final Map<String, List<String>> LINES = Map.ofEntries(
        Map.entry("greeting", List.of("Привет! Я рада тебя видеть.", "О, ты вернулся! Чем займёмся?", "Привет-привет! Я здесь.", "Как хорошо, что ты рядом!")),
        Map.entry("mining", List.of("Кажется, здесь можно найти что-нибудь интересное.", "Будь внимателен, мы уже близко к ресурсам.", "Давай осмотрим это место.")),
        Map.entry("danger", List.of("Осторожно, рядом опасность!", "Давай держаться поближе.", "Я заметила угрозу. Будь внимателен.")),
        Map.entry("happy", List.of("Ура! Получилось!", "Это было здорово!", "Мне нравится наше приключение.")),
        Map.entry("food", List.of("Перекусить было бы неплохо.", "Запасы еды лучше проверять заранее.", "После долгой прогулки я бы не отказалась от отдыха.")),
        Map.entry("weather", List.of("Погода меняется. Давай посмотрим, что будет дальше.", "Когда идёт дождь, мир звучит совсем иначе.", "Надеюсь, скоро снова выглянет солнце.")),
        Map.entry("home", List.of("Здесь уютно. Можно немного передохнуть.", "Мне нравится место, которое мы можем назвать домом.", "Давай запомним дорогу обратно.")),
        Map.entry("follow", List.of("Я рядом, не потеряюсь!", "Хорошо, иду за тобой.", "Подожди меня, я догоню!")),
        Map.entry("thanks", List.of("Всегда пожалуйста!", "Мне приятно помогать тебе.", "Рада, что пригодилась.")),
        Map.entry("unknown", List.of("Я слушаю. Расскажешь немного подробнее?", "Хочу понять тебя правильно. Что ты имеешь в виду?", "Интересно! Продолжай, пожалуйста."))
    );

    private MikuDialogue() {}

    public static String reply(String input, MikuMemory memory) {
        String s = input == null ? "" : input.toLowerCase(Locale.ROOT);
        String topic;
        if (containsAny(s, "привет", "здравствуй", "хай", "ку")) topic = "greeting";
        else if (containsAny(s, "руда", "шахт", "копа", "добыч", "пещер")) topic = "mining";
        else if (containsAny(s, "опас", "страш", "монстр", "моб", "враг")) topic = "danger";
        else if (containsAny(s, "еда", "голод", "поесть", "хлеб", "мясо")) topic = "food";
        else if (containsAny(s, "дожд", "погод", "гроз", "снег")) topic = "weather";
        else if (containsAny(s, "дом", "база", "кроват", "отдых")) topic = "home";
        else if (containsAny(s, "иди", "следуй", "за мной", "пойдём", "пойдем")) topic = "follow";
        else if (containsAny(s, "спасибо", "благодар")) topic = "thanks";
        else if (containsAny(s, "ура", "круто", "получилось", "класс")) topic = "happy";
        else topic = "unknown";

        memory.noteTopic(topic);
        if (topic.equals("happy") || topic.equals("thanks") || topic.equals("greeting")) memory.strengthenBond();
        String remembered = memory.recall("owner_name");
        List<String> options = LINES.get(topic);
        String line = options.get(ThreadLocalRandom.current().nextInt(options.size()));
        if (!remembered.isBlank() && topic.equals("greeting") && ThreadLocalRandom.current().nextInt(3) == 0) {
            return remembered + ", " + line;
        }
        return line;
    }

    private static boolean containsAny(String text, String... fragments) {
        for (String fragment : fragments) if (text.contains(fragment)) return true;
        return false;
    }
}
