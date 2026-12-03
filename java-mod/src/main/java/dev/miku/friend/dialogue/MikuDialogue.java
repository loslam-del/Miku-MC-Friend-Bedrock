package dev.miku.friend.dialogue;

import dev.miku.friend.data.MikuMemory;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class MikuDialogue {
    private static final Map<String,List<String>> LINES=Map.of(
      "greeting",List.of("Привет! Я рада тебя видеть.","О, ты вернулся! Чем займёмся?","Привет-привет! Я здесь.","Как хорошо, что ты рядом!"),
      "mining",List.of("Кажется, здесь можно найти что-нибудь интересное.","Будь внимателен, мы уже близко к ресурсам.","Давай осмотрим это место."),
      "danger",List.of("Осторожно, рядом опасность!","Давай держаться поближе.","Я заметила угрозу. Будь внимателен."),
      "happy",List.of("Ура! Получилось!","Это было здорово!","Мне нравится наше приключение."),
      "unknown",List.of("Я слушаю. Расскажешь немного подробнее?","Хочу понять тебя правильно. Что ты имеешь в виду?","Интересно! Продолжай, пожалуйста.")
    );
    private MikuDialogue(){}
    public static String reply(String input,MikuMemory memory){
        String s=input==null?"":input.toLowerCase(Locale.ROOT);String topic="unknown";
        if(s.matches(".*(привет|здравствуй|хай|ку).*"))topic="greeting";
        else if(s.matches(".*(руда|шахт|копа|добыч).*"))topic="mining";
        else if(s.matches(".*(опас|страш|монстр|моб|враг).*"))topic="danger";
        else if(s.matches(".*(ура|круто|получилось|спасибо).*"))topic="happy";
        memory.noteTopic(topic);if(topic.equals("happy"))memory.strengthenBond();
        List<String> options=LINES.get(topic);return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }
}
