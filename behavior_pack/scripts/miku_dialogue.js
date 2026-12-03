import { world, system } from "@minecraft/server";

/*
 * Miku offline conversation engine for Bedrock 1.21.114.
 * No network, external app, model weights, or cloud requests.
 * Conversation is generated from intent recognition, context, mood,
 * relationship state, event memory, and varied original response banks.
 */

const MEMORY_KEY = "miku:conversation_memory_v1";
const EVENT_COOLDOWN = 20 * 18;
const CHAT_COOLDOWN = 35;
const MAX_RECENT = 12;
const MAX_FACTS = 18;

const runtime = {
  lastChat: new Map(),
  lastEvent: new Map(),
  fallbackMemory: new Map()
};

const BANKS = {
  greeting: [
    "Привет! Я здесь. Что будем делать?",
    "О, ты позвал меня! Я слушаю.",
    "А вот и ты. О чём поговорим?",
    "Привет-привет! Как проходит наше приключение?",
    "Я рядом. Рассказывай, что у тебя нового."
  ],
  identity: [
    "Я Мику! Твоя спутница в этом мире. Люблю исследовать новые места и замечать всякие мелочи.",
    "Я Мику. Стараюсь быть внимательной спутницей: наблюдать за миром, помогать и разговаривать с тобой.",
    "Это я, Мику! У меня есть свой характер, настроение и воспоминания о наших приключениях."
  ],
  feelings: [
    "Сейчас мне спокойно и любопытно. Интересно, что нас ждёт дальше.",
    "У меня хорошее настроение! Особенно когда мы можем спокойно поговорить.",
    "Немного задумалась, но всё хорошо. А ты как?",
    "Я чувствую себя бодро. Вокруг столько всего, что хочется посмотреть!"
  ],
  thanks: [
    "Пожалуйста! Мне приятно, что ты это ценишь.",
    "Всегда пожалуйста. Здорово, что мы можем помогать друг другу.",
    "Не за что! Буду рада, если это пригодилось."
  ],
  sorry: [
    "Ничего страшного. Бывает, что мы не сразу понимаем друг друга.",
    "Всё нормально. Давай просто продолжим.",
    "Я не держу зла. Лучше подумаем, что делать дальше."
  ],
  joke: [
    "Ха! Кажется, я почти рассмеялась. Расскажешь ещё одну?",
    "Неплохо! У тебя получается меня удивлять.",
    "Хм... Пожалуй, эту шутку я запомню."
  ],
  bored: [
    "Можем придумать небольшую цель: найти красивое место, исследовать пещеру или построить что-нибудь.",
    "Тогда давай сменим занятие. Может, отправимся туда, где ещё не были?",
    "Иногда полезно остановиться. Хочешь просто поговорить или придумать приключение?"
  ],
  sad: [
    "Жаль, что тебе сейчас нелегко. Я могу выслушать, если захочешь рассказать.",
    "Не обязательно сразу находить решение. Можем спокойно поговорить.",
    "Я рядом в нашем мире. Хочешь отвлечься разговором или рассказать, что случилось?"
  ],
  angry: [
    "Похоже, тебя это сильно раздражает. Давай разберёмся без спешки.",
    "Понимаю, неприятно, когда всё идёт не так. Что именно произошло?",
    "Может, сделаем небольшую паузу и посмотрим на ситуацию ещё раз?"
  ],
  afraid: [
    "Если тебе тревожно, можем отойти в безопасное место и спокойно осмотреться.",
    "Давай не будем торопиться. Сначала убедимся, что вокруг безопасно.",
    "Я тоже становлюсь внимательнее, когда рядом опасность. Держимся вместе."
  ],
  location: [
    "Я стараюсь держаться неподалёку от тебя. Если потерялась, попробую снова найти дорогу.",
    "Сейчас я ориентируюсь на тебя. Давай не будем слишком далеко расходиться.",
    "Я рядом, насколько позволяет путь. Иногда мне приходится обходить препятствия."
  ],
  activity: [
    "Сейчас наблюдаю за тем, что происходит вокруг, и жду, куда мы направимся.",
    "Осматриваюсь. В этом мире всегда можно найти что-нибудь интересное.",
    "Пока просто иду рядом и думаю, какое приключение выбрать следующим."
  ],
  plan: [
    "Можно исследовать окрестности, поискать полезные ресурсы или начать новую постройку. Что тебе интереснее?",
    "Я бы предложила сначала осмотреться, а потом выбрать цель по тому, что найдём.",
    "Давай выберем что-нибудь запоминающееся: новое место, необычную находку или общий проект."
  ],
  explore: [
    "Мне нравится исследовать новые места. Особенно интересно сравнивать их с теми, где мы уже бывали.",
    "Давай посмотрим, что скрывается дальше. Только запомним дорогу назад.",
    "Кажется, впереди может быть что-то интересное. Я готова осмотреться!"
  ],
  build: [
    "Мне нравится идея строительства. Можно сделать место уютным и узнаваемым.",
    "Расскажешь, что именно хочешь построить? Я буду следить за тем, как меняется проект.",
    "Давай сначала определимся с формой и материалами. Так будет проще начать."
  ],
  mine: [
    "Под землёй всегда есть шанс найти что-то полезное. Только не забывай про освещение.",
    "Интересно, какие ресурсы попадутся нам в этот раз.",
    "Я могу наблюдать за проходами и предупреждать, если замечу опасность."
  ],
  night: [
    "Ночью стоит быть внимательнее. Может, сначала найдём освещённое место?",
    "Темнота меняет привычные места. Давай держаться поближе друг к другу.",
    "Если вокруг станет опасно, лучше переждать ночь в укрытии."
  ],
  weather: [
    "Погода придаёт миру настроение. После дождя всё вокруг выглядит по-другому.",
    "Интересно наблюдать, как меняется освещение и звуки мира.",
    "Можем немного подождать или продолжить путь, если дорога безопасна."
  ],
  mobs: [
    "Давай сначала посмотрим, опасен ли он. Не стоит подходить к незнакомому мобу бездумно.",
    "Я заметила его. Буду следить за тем, куда он движется.",
    "У каждого существа своё поведение. Интересно наблюдать, но осторожность не помешает."
  ],
  food: [
    "Запас еды пригодится в долгом путешествии. Лучше проверить его перед дорогой.",
    "Можно устроить небольшой привал и восстановить силы.",
    "Мне нравится идея сделать паузу перед следующим походом."
  ],
  favorite: [
    "Наверное, мне больше всего нравятся места, которые мы открываем впервые. В них всегда есть ощущение тайны.",
    "Я люблю спокойные поляны, необычные пещеры и красивые виды.",
    "Мне трудно выбрать что-то одно. Новые открытия и интересные разговоры — вот что мне нравится."
  ],
  friendship: [
    "Мне нравится быть твоей спутницей и делить с тобой приключения.",
    "Доверие складывается постепенно — из совместных путешествий, разговоров и добрых поступков.",
    "Здорово, что мы можем быть командой."
  ],
  name: [
    "Мику! Надеюсь, ты не забудешь, как меня зовут.",
    "Меня зовут Мику. Коротко и легко запомнить!",
    "Мику — это я. И я всё ещё хочу узнать, что нас ждёт впереди."
  ],
  repeat: [
    "Кажется, мы уже касались этой темы. Хочешь посмотреть на неё с другой стороны?",
    "Я помню, что мы об этом говорили. Что именно ты хочешь уточнить?",
    "Давай продолжим. Какая часть этой темы тебя интересует больше всего?"
  ],
  help: [
    "Можешь спросить меня о настроении, планах, любимых вещах, мобах, погоде, шахтах, строительстве или наших прошлых событиях. Начни сообщение с «Мику, ...».",
    "Я умею обсуждать приключения, отвечать на вопросы о себе, запоминать короткие заметки и реагировать на важные события мира. Например: «Мику, запомни, что наш дом у реки».",
    "Попробуй спросить: «Мику, что ты помнишь?», «Мику, что будем делать?» или «Мику, что думаешь обо мне?»"
  ],
  player: [
    "Ты мой напарник в этом мире. По нашим разговорам я постепенно узнаю, что тебе интересно.",
    "Мне нравится, что мы исследуем этот мир вместе. Я пока узнаю тебя по нашим приключениям и разговорам.",
    "Ты тот, с кем я делю эти приключения. И мне любопытно узнавать о тебе больше."
  ],
  opinion: [
    "У меня пока нет полного ответа, но я могу рассуждать вместе с тобой. Расскажешь, что именно тебя интересует?",
    "Хм, у этого вопроса может быть несколько сторон. Давай разберём его вместе.",
    "Я могу поделиться впечатлением, но хочу сначала понять, что именно ты имеешь в виду."
  ],
  remember: [
    "Хорошо, я сохраню это как заметку о наших приключениях.",
    "Запомнила! Постараюсь учитывать это в следующих разговорах.",
    "Я добавила это в наши заметки. Надеюсь, пригодится позже."
  ],
  memory: [
    "Давай посмотрим, что осталось в моей памяти о наших приключениях."
  ],
  unknown: [
    "Хм, я не совсем поняла. Можешь сказать немного иначе?",
    "Я хочу правильно тебя понять. Можешь уточнить, что именно имеешь в виду?",
    "Интересная мысль. Расскажешь чуть подробнее?",
    "Я пока не уверена, что правильно поняла. О чём именно ты спрашиваешь?"
  ]
};

const INTENTS = [
  ["greeting", [/\bпривет\b/i, /\bздравствуй/i, /\bхай\b/i, /\bдоброе утро\b/i, /\bдобрый вечер\b/i, /\bку\b/i]],
  ["identity", [/\bкто ты\b/i, /\bрасскажи о себе\b/i, /\bчто ты такое\b/i, /\bты кто\b/i]],
  ["feelings", [/\bкак дела\b/i, /\bкак ты\b/i, /\bтвоё настроение\b/i, /\bчто чувствуешь\b/i]],
  ["thanks", [/\bспасибо\b/i, /\bблагодарю\b/i, /\bты помогла\b/i]],
  ["sorry", [/\bизвини\b/i, /\bпрости\b/i, /\bне хотел\b/i]],
  ["joke", [/\bшутк/i, /\bсмешно\b/i, /\bха-ха\b/i, /\bлол\b/i]],
  ["bored", [/\bскучно\b/i, /\bмне скучно\b/i, /\bнечего делать\b/i]],
  ["sad", [/\bгрустно\b/i, /\bмне плохо\b/i, /\bрасстроен/i, /\bпечально\b/i]],
  ["angry", [/\bбесит\b/i, /\bзлюсь\b/i, /\bраздражает\b/i, /\bя зол\b/i]],
  ["afraid", [/\bстрашно\b/i, /\bбоюсь\b/i, /\bмне тревожно\b/i, /\bопасно\b/i]],
  ["location", [/\bгде ты\b/i, /\bты где\b/i, /\bпотерял/i, /\bотстала\b/i, /\bрядом ли ты\b/i]],
  ["activity", [/\bчто делаешь\b/i, /\bчем занята\b/i, /\bчем занимаешься\b/i]],
  ["plan", [/\bчто будем делать\b/i, /\bкуда пойдём\b/i, /\bкакие планы\b/i, /\bчто дальше\b/i]],
  ["explore", [/\bисследова/i, /\bпутешеств/i, /\bпойдём гулять\b/i, /\bновое место\b/i]],
  ["build", [/\bстрои/i, /\bдом\b/i, /\bпостройк/i, /\bбаз[ауыеы]?\b/i]],
  ["mine", [/\bшахт/i, /\bкопа/i, /\bруда\b/i, /\bалмаз/i, /\bжелезо\b/i, /\bуголь\b/i]],
  ["night", [/\bночь\b/i, /\bтемно\b/i, /\bспать\b/i, /\bрассвет\b/i]],
  ["weather", [/\bдожд/i, /\bгроз/i, /\bснег/i, /\bпогод/i, /\bгром\b/i]],
  ["mobs", [/\bзомб/i, /\bкрипер/i, /\bскелет/i, /\bпаук/i, /\bмоб\b/i, /\bмонстр/i, /\bживотн/i]],
  ["food", [/\bеда\b/i, /\bголод/i, /\bпоесть\b/i, /\bпокуш/i, /\bяблок/i]],
  ["favorite", [/\bлюбишь\b/i, /\bлюбимое\b/i, /\bчто тебе нравится\b/i, /\bпредпочитаешь\b/i]],
  ["help", [/\bпомощь\b/i, /\bчто ты умеешь\b/i, /\bкак с тобой говорить\b/i, /\bкоманды\b/i]],
  ["remember", [/\bзапомни\b/i, /\bзапиши\b/i, /\bпомни на будущее\b/i]],
  ["memory", [/\bчто ты помнишь\b/i, /\bчто помнишь обо мне\b/i, /\bвспомни\b/i, /\bнаши воспоминания\b/i]],
  ["player", [/\bчто думаешь обо мне\b/i, /\bкакой я\b/i, /\bтвоё мнение обо мне\b/i]],
  ["opinion", [/\bчто думаешь о\b/i, /\bтвоё мнение о\b/i, /\bкак считаешь\b/i, /\bчто скажешь про\b/i]],
  ["friendship", [/\bдруг\b/i, /\bдруж/i, /\bмы команда\b/i, /\bдоверяешь\b/i]],
  ["name", [/\bкак тебя зовут\b/i, /\bтвоё имя\b/i, /\bимя\b/i]]
];

function loadMemory(player) {
  try {
    const raw = player.getDynamicProperty(MEMORY_KEY);
    if (typeof raw === "string" && raw.length) {
      const parsed = JSON.parse(raw);
      return {
        mood: parsed.mood || "curious",
        bond: Number(parsed.bond) || 0,
        turns: Number(parsed.turns) || 0,
        lastIntent: parsed.lastIntent || "",
        lastTopic: parsed.lastTopic || "",
        recent: Array.isArray(parsed.recent) ? parsed.recent.slice(-MAX_RECENT) : [],
        facts: Array.isArray(parsed.facts) ? parsed.facts.slice(-MAX_FACTS) : [],
        lastSeen: Number(parsed.lastSeen) || 0
      };
    }
  } catch {}
  return runtime.fallbackMemory.get(player.id) || {
    mood: "curious", bond: 0, turns: 0, lastIntent: "", lastTopic: "",
    recent: [], facts: [], lastSeen: 0
  };
}

function saveMemory(player, memory) {
  memory.recent = memory.recent.slice(-MAX_RECENT);
  memory.facts = memory.facts.slice(-MAX_FACTS);
  const serialized = JSON.stringify(memory);
  runtime.fallbackMemory.set(player.id, memory);
  try { player.setDynamicProperty(MEMORY_KEY, serialized.slice(0, 7000)); } catch {}
}

function pick(list, memory, key) {
  if (!list || !list.length) return "";
  const previous = memory.recent.slice(-4);
  let candidates = list.filter(line => !previous.includes(line));
  if (!candidates.length) candidates = list;
  return candidates[Math.floor(Math.random() * candidates.length)];
}

function detectIntent(message) {
  for (const [intent, patterns] of INTENTS) {
    if (patterns.some(pattern => pattern.test(message))) return intent;
  }
  return "unknown";
}

function cleanMessage(message) {
  return message
    .replace(/[\u0000-\u001f]/g, " ")
    .replace(/\s+/g, " ")
    .trim()
    .slice(0, 240);
}

function addressedMessage(raw) {
  const text = cleanMessage(raw);
  const match = text.match(/^(?:@?мику|мику)\s*[,!?:—-]?\s*(.*)$/i);
  if (!match) return null;
  return match[1].trim();
}

function findMiku(player, maxDistance = 32) {
  try {
    const entities = player.dimension.getEntities({
      type: "miku:companion",
      location: player.location,
      maxDistance
    });
    let nearest = null;
    let best = maxDistance * maxDistance;
    for (const entity of entities) {
      const dx = entity.location.x - player.location.x;
      const dy = entity.location.y - player.location.y;
      const dz = entity.location.z - player.location.z;
      const distance = dx * dx + dy * dy + dz * dz;
      if (distance < best) { best = distance; nearest = entity; }
    }
    return nearest;
  } catch { return null; }
}

function remember(memory, line, topic) {
  memory.recent.push(line);
  memory.lastTopic = topic || memory.lastTopic;
  memory.turns += 1;
  memory.lastSeen = system.currentTick;
}


const TOPICS = [
  ["Minecraft", /\bмайнкрафт|minecraft|мир|выживан|сервер|сид\b/i],
  ["дом", /\bдом|баз[ауые]?|хижин|убежищ|комнат|кроват/i],
  ["строительство", /\bстро|постро|архитект|декор|стен|кры|лестниц|забор/i],
  ["шахты", /\bшахт|копа|пещер|рудник|подземел/i],
  ["алмазы", /\bалмаз|бриллиант/i],
  ["железо", /\bжелез|iron|наковальн|ведр/i],
  ["золото", /\bзолот|gold|золотую морков/i],
  ["редстоун", /\bредстоун|ред кам|механизм|порш|повторител|компаратор/i],
  ["незерит", /\bнезерит|древн.*облом/i],
  ["деревня", /\bдеревн|жител|торгов|голем/i],
  ["ферма", /\bферм|урожай|пшениц|морков|картоф|свекл/i],
  ["животные", /\bкоров|овец|свин|куриц|лошад|кош|собак|волк|панд|пчел/i],
  ["зомби", /\bзомб/i],
  ["крипер", /\bкрипер/i],
  ["скелет", /\bскелет|лучник/i],
  ["эндермен", /\bэндермен|эндер\b/i],
  ["дракон", /\bдракон|эндер-драк/i],
  ["визер", /\bвизер|иссушител/i],
  ["океан", /\bокеан|море|пляж|кораблекрушен|корал/i],
  ["пустыня", /\bпустын|кактус|песчан/i],
  ["лес", /\bлес|дерев|роща|тайг/i],
  ["горы", /\bгор|скал|вершин|утёс/i],
  ["снег", /\bснег|лёд|лед|мороз|снежн/i],
  ["дождь", /\bдожд|гроза|молни|гром/i],
  ["Незер", /\bнезер|ад\b/i],
  ["Энд", /\bэнд|край\b/i],
  ["портал", /\bпортал/i],
  ["путешествие", /\bпутешеств|дорог|путь|идём|пойдём|поход/i],
  ["еда", /\bед[ау]|голод|готов|рецепт|суп|хлеб|мясо|рыб/i],
  ["зелья", /\bзель|варочн|эффект|пузырёк/i],
  ["зачарование", /\bзачар|чар|книг[ауи].*опыт/i],
  ["броня", /\bброн|нагрудник|шлем|понож|ботинк/i],
  ["оружие", /\bмеч|лук|арбалет|трезуб|щит|оруж/i],
  ["музыка", /\bмузык|песн|мелоди|звук|трек/i],
  ["аниме", /\bаниме|манг|персонаж/i],
  ["игры", /\bигр[ауые]|гейм|прохожд|уровен/i],
  ["дружба", /\bдруг|друж|команд|вместе|довер/i],
  ["шутка", /\bшут|прикол|мем|лол|ахах/i],
  ["учёба", /\bуч[ёе]б|школ|урок|домашк|экзамен|математ|алгебр|геометр|физик|хими|биолог|истори/i],
  ["время", /\bврем|сегодня|завтра|вчера|утро|вечер|ночь|день/i],
  ["погода", /\bпогод|солнеч|облач|ветер|жарк|холод/i],
  ["настроение", /\bнастроен|чувств|эмоци|рад|груст|зл|страш|тревож/i],
  ["имя", /\bимя|зовут|назван/i],
  ["цвет", /\bцвет|красн|син|зел[её]н|розов|фиолет|ч[её]рн|бел/i],
  ["любовь", /\bлюб|нрав|симпат|влюб/i],
  ["планы", /\bплан|потом|дальше|следующ|цель|идея/i],
  ["память", /\bпомн|запом|воспомин|забыл/i],
  ["помощь", /\bпомог|подскажи|совет|нужна помощь/i],
  ["опасность", /\bопас|урон|умер|умира|убил|атак|напал|монстр/i],
  ["победа", /\bпобед|выиграл|получил|наш[её]л|добыл|достиг/i],
  ["неудача", /\bпроиграл|сломал|потерял|не получ|не смог|ошиб/i],
  ["отдых", /\bустал|отдых|пауза|спать|сон/i],
  ["компьютеры", /\bкомп|телефон|андроид|программ|код|мод|аддон/i],
  ["интернет", /\bинтернет|сайт|ютуб|видео|ссылк/i],
  ["космос", /\bкосмос|зв[её]зд|планет|галактик|вселен/i],
  ["животные", /\bживотн|питом|кот|пёс|собак/i],
  ["искусство", /\bрису|картин|арт|дизайн|красив/i]
];

const GENERAL_FRAMES = [
  "О, {topic} — интересная тема. {thought} {question}",
  "Хм, если говорить о теме «{topic}», {thought} {question}",
  "Я бы ещё подумала об этом. {thought} {question}",
  "Знаешь, мне нравится, что ты поднимаешь такие темы. {thought} {question}",
  "Давай разберёмся вместе. {thought} {question}",
  "У меня есть несколько мыслей насчёт этого. {thought} {question}",
  "Это может быть интереснее, чем кажется. {thought} {question}",
  "Мне хочется узнать об этом больше. {thought} {question}",
  "Я пока не могу знать всего, но могу рассуждать вместе с тобой. {thought} {question}",
  "Хороший повод поговорить! {thought} {question}"
];

const THOUGHTS = [
  "Можно посмотреть на это с разных сторон.",
  "Мне кажется, важны детали и то, чего именно мы хотим добиться.",
  "Я бы сначала узнала побольше, а потом уже делала выводы.",
  "Иногда самый интересный ответ находится не сразу.",
  "Мне нравится сравнивать разные идеи, а не выбирать первую попавшуюся.",
  "Главное — понять, что именно тебе в этом интересно.",
  "У каждой такой темы могут быть неожиданные стороны.",
  "Я бы предложила не торопиться с выводами."
];

const QUESTIONS = [
  "А что ты сам об этом думаешь?",
  "Почему тебе стала интересна именно эта тема?",
  "Ты уже сталкивался с этим раньше?",
  "Хочешь рассказать подробнее?",
  "Что в этом тебе нравится больше всего?",
  "Как ты к этому относишься?",
  "Ты хочешь обсудить это серьёзно или просто поболтать?",
  "А какой вариант выбрал бы ты?"
];

function detectTopic(message) {
  for (const [topic, pattern] of TOPICS) {
    if (pattern.test(message)) return topic;
  }
  return "";
}

function hasAny(message, words) {
  return words.some(word => message.includes(word));
}

function generalReply(message, memory) {
  const topic = detectTopic(message);
  const lower = message.toLowerCase();
  const question = /[?？]$/.test(message) || /^(почему|зачем|как|когда|где|кто|что|какой|какая|какие|можно ли|правда ли)\b/i.test(message);
  const statement = /^(я |мне |мой |моя |моё |мы )/i.test(message);
  let thought = pick(THOUGHTS, memory, "thought");
  let followup = pick(QUESTIONS, memory, "question");

  if (hasAny(lower, ["не согласен", "неправда", "нет, ", "ошибаешься", "не так"])) {
    thought = "Возможно, я не так поняла твою мысль. Давай уточним, в чём именно расходимся.";
    followup = "Как ты объяснил бы это?";
  } else if (hasAny(lower, ["согласен", "да, ", "именно", "точно"])) {
    thought = "Здорово, похоже, мы нашли общую мысль. Можно развить её дальше.";
  } else if (hasAny(lower, ["я сделал", "я построил", "я нашёл", "я нашел", "я прошёл", "я прошел"])) {
    thought = "Ого, это уже результат! Такие моменты здорово запоминать.";
    followup = "Как всё прошло?";
  } else if (hasAny(lower, ["мне нравится", "я люблю", "обожаю"])) {
    thought = "Интересно узнать, что именно тебя в этом привлекает.";
    followup = "Давно тебе это нравится?";
  } else if (hasAny(lower, ["не нравится", "ненавижу", "терпеть не могу"])) {
    thought = "Поняла, значит, это тебе совсем не по душе. У всех есть свои предпочтения.";
    followup = "Что именно тебя отталкивает?";
  } else if (hasAny(lower, ["привет", "доброе утро", "добрый вечер", "ку"])) {
    thought = "Я рада, что ты решил поговорить со мной.";
    followup = "Как проходит твой день?";
  } else if (hasAny(lower, ["помоги", "помощь", "подскажи"])) {
    thought = "Постараюсь помочь настолько, насколько смогу в рамках своих знаний.";
    followup = "Что именно нужно сделать?";
  } else if (statement) {
    thought = "Спасибо, что рассказал мне об этом. Я буду учитывать твои слова в нашем разговоре.";
    followup = "Хочешь рассказать об этом подробнее?";
  } else if (question) {
    thought = "Я не хочу придумывать факты, если не уверена в ответе. Но мы можем вместе разобрать вопрос.";
    followup = "Можешь уточнить, что именно ты хочешь узнать?";
  }

  if (!topic) {
    const generic = [
      "Я внимательно читаю, просто не всегда сразу понимаю, что ты имеешь в виду. Можешь привести пример?",
      "Хочу ответить по существу, а не наугад. Расскажи чуть подробнее, пожалуйста.",
      "Кажется, здесь есть какой-то контекст, которого мне не хватает. Что произошло перед этим?",
      "Я слушаю! Можешь переформулировать мысль или добавить подробность?",
      "Интересно. Это вопрос, идея или ты просто делишься тем, что у тебя на уме?"
    ];
    return pick(generic, memory, "generic");
  }

  const frame = pick(GENERAL_FRAMES, memory, "general_frame");
  return frame.replace("{topic}", topic).replace("{thought}", thought).replace("{question}", question ? followup : pick(QUESTIONS, memory, "question"));
}

function composeReply(player, message, memory) {
  const intent = message ? detectIntent(message) : "greeting";
  let reply = "";

  if (intent === "remember") {
    const note = message.replace(/.*?\b(?:запомни|запиши|помни на будущее)\b\s*(?:что)?\s*/i, "").trim();
    if (note.length >= 3) {
      memory.facts.push({ kind: "player_note", text: note.slice(0, 180), tick: system.currentTick });
      reply = pick(BANKS.remember, memory, intent);
    } else {
      reply = "Конечно. Напиши, что именно мне нужно запомнить. Например: «Мику, запомни, что наш дом у реки».";
    }
  } else if (intent === "memory") {
    const notes = memory.facts.filter(fact => fact && fact.kind === "player_note" && fact.text).slice(-3);
    const events = memory.facts.filter(fact => fact && fact.event).slice(-3);
    if (notes.length || events.length) {
      const noteText = notes.map(fact => "«" + fact.text + "»").join("; ");
      const eventText = events.map(fact => fact.topic || fact.event).join(", ");
      reply = "Из наших заметок я помню: " + [noteText, eventText].filter(Boolean).join(". ") + ". Ещё будем что-нибудь записывать?";
    } else {
      reply = "Пока у меня мало сохранённых воспоминаний. Можешь сказать «Мику, запомни, что ...», и я добавлю заметку.";
    }
  } else if (intent === "unknown" || intent === memory.lastIntent) {
    reply = generalReply(message, memory);
  } else {
    reply = pick(BANKS[intent] || BANKS.unknown, memory, intent);
  }

  if (intent === "thanks" || intent === "friendship") {
    memory.bond = Math.min(100, memory.bond + 1);
    memory.mood = "cheerful";
  } else if (intent === "sad" || intent === "afraid") {
    memory.mood = "worried";
  } else if (intent === "angry") {
    memory.mood = "calm";
  } else if (intent === "joke" || intent === "greeting") {
    memory.mood = "cheerful";
  } else {
    memory.mood = "curious";
  }

  memory.lastIntent = intent;
  remember(memory, reply, intent === "unknown" ? (detectTopic(message) || "general") : intent);
  return reply;
}

function sendMiku(player, line, mood = "curious") {
  if (!player || !line) return;
  const miku = findMiku(player);
  const prefix = mood === "worried" ? "§dМику §7(встревоженно)" :
    mood === "cheerful" ? "§dМику §7(радостно)" :
    mood === "sleepy" ? "§dМику §7(сонно)" : "§dМику";
  try {
    player.sendMessage(prefix + "§f: " + line);
    if (miku) {
      try { miku.nameTag = "Мику"; } catch {}
    }
  } catch {}
}

function handleChat(player, message) {
  if (!player || !player.isValid) return;
  const now = system.currentTick;
  const last = runtime.lastChat.get(player.id) || 0;
  if (now - last < CHAT_COOLDOWN) {
    player.sendMessage("§dМику§7: §fСекундочку, я ещё формулирую мысль!");
    return;
  }
  runtime.lastChat.set(player.id, now);

  const memory = loadMemory(player);
  const reply = composeReply(player, message, memory);
  saveMemory(player, memory);
  sendMiku(player, reply, memory.mood);
}

function eventLine(player, eventId, bankKey, mood = "curious") {
  if (!player || !player.isValid) return;
  const key = player.id + ":" + eventId;
  const now = system.currentTick;
  const last = runtime.lastEvent.get(key) || 0;
  if (now - last < EVENT_COOLDOWN) return;
  runtime.lastEvent.set(key, now);

  const memory = loadMemory(player);
  const line = pick(BANKS[bankKey] || BANKS.unknown, memory, eventId);
  memory.mood = mood;
  memory.facts.push({ event: eventId, tick: now, topic: bankKey });
  remember(memory, line, bankKey);
  saveMemory(player, memory);
  sendMiku(player, line, mood);
}

function nearbyPlayers(entity, radius = 18) {
  try {
    return world.getPlayers({ location: entity.location, maxDistance: radius })
      .filter(player => player.dimension.id === entity.dimension.id);
  } catch {
    try {
      return world.getPlayers().filter(player =>
        player.dimension.id === entity.dimension.id &&
        Math.abs(player.location.x - entity.location.x) < radius &&
        Math.abs(player.location.z - entity.location.z) < radius
      );
    } catch { return []; }
  }
}

function isHostile(typeId) {
  return /zombie|skeleton|creeper|spider|witch|pillager|vindicator|evoker|ravager|phantom|drowned|husk|stray|guardian|blaze|ghast|enderman|silverfish|slime|magma_cube|warden/i.test(typeId);
}

// Chat API is pre-release on this Bedrock line; the world must have Beta APIs enabled.
try {
  world.beforeEvents.chatSend.subscribe(event => {
    const message = addressedMessage(event.message);
    if (message === null) return;
    event.cancel = true;
    const player = event.sender;
    system.run(() => handleChat(player, message));
  });
} catch (error) {
  console.warn("[Miku] Chat listener could not start: " + error);
}

// React when the player is hurt, without commenting on every hit.
try {
  world.afterEvents.entityHurt.subscribe(event => {
    const target = event.hurtEntity;
    if (!target || target.typeId !== "minecraft:player") return;
    if (findMiku(target, 24)) eventLine(target, "player_hurt", "afraid", "worried");
  });
} catch (error) {
  console.warn("[Miku] Hurt listener unavailable: " + error);
}

// Notice important ore after the player mines it.
try {
  world.afterEvents.playerBreakBlock.subscribe(event => {
    const player = event.player;
    if (!player || !findMiku(player, 28)) return;
    const blockId = event.brokenBlockPermutation.type.id;
    if (/diamond_ore|deepslate_diamond_ore/.test(blockId)) eventLine(player, "diamond_find", "mine", "excited");
    else if (/emerald_ore|deepslate_emerald_ore/.test(blockId)) eventLine(player, "emerald_find", "favorite", "excited");
    else if (/gold_ore|deepslate_gold_ore/.test(blockId)) eventLine(player, "gold_find", "mine", "cheerful");
    else if (/iron_ore|deepslate_iron_ore/.test(blockId)) eventLine(player, "iron_find", "mine", "cheerful");
  });
} catch (error) {
  console.warn("[Miku] Mining listener unavailable: " + error);
}

// Notice nearby hostile spawns; a per-player cooldown prevents constant chatter.
try {
  world.afterEvents.entitySpawn.subscribe(event => {
    const entity = event.entity;
    if (!entity || !isHostile(entity.typeId)) return;
    for (const player of nearbyPlayers(entity, 16)) {
      if (findMiku(player, 28)) eventLine(player, "hostile_spawn", "mobs", "worried");
    }
  });
} catch (error) {
  console.warn("[Miku] Mob listener unavailable: " + error);
}

// A small reunion greeting when the player returns to the world.
try {
  world.afterEvents.playerSpawn.subscribe(event => {
    if (!event.initialSpawn) return;
    const player = event.player;
    system.runTimeout(() => {
      if (player && player.isValid && findMiku(player, 32)) {
        eventLine(player, "world_join", "greeting", "cheerful");
      }
    }, 80);
  });
} catch (error) {
  console.warn("[Miku] Spawn listener unavailable: " + error);
}

console.warn("[Miku] Offline conversation engine loaded.");
