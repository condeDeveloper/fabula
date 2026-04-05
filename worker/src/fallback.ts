import type { StoryRequest, StoryResponse } from "./types";

/**
 * Locally-generated fallback stories in Brazilian Portuguese.
 * Used when the AI call fails or returns invalid/unrepaired output.
 * Templates are matched by theme keywords; the generic template catches everything else.
 */
export function buildFallbackStory(req: StoryRequest): StoryResponse {
  const name = req.childName;
  const theme = req.theme.toLowerCase();

  if (containsAny(theme, ["dragão", "dragao", "castelo", "floresta encantada", "fada", "duende", "mágica", "magica"])) {
    return makeFlorestaMagica(name);
  }

  if (containsAny(theme, ["espaço", "espaco", "lua", "estrela", "foguete", "planeta", "astronauta", "céu", "ceu"])) {
    return makeViagemLua(name);
  }

  if (containsAny(theme, ["praia", "mar", "peixe", "sereia", "onda", "areia", "oceano", "rio", "lago"])) {
    return makePraiaBrasileira(name);
  }

  if (containsAny(theme, ["animal", "bicho", "passaro", "pássaro", "tucano", "arara", "onça", "onca", "macaco", "tartaruga", "borboleta"])) {
    return makeAmazoniaAmiga(name);
  }

  return makeNoiteEstrelada(name);
}

// ── Templates ─────────────────────────────────────────────────────────────────

function makeFlorestaMagica(name: string): StoryResponse {
  return {
    title: `${name} e a Floresta Encantada`,
    story: `Numa tarde dourada, ${name} encontrou uma portinha pequenininha na raiz de uma árvore muito antiga. A portinha tinha um puxador em forma de folha brilhante.\n\n${name} abriu devagar. Lá dentro havia uma clareira cheia de vagalumes dançando, e o ar cheirava a jasmim e mel.\n\nUm grilo de colete verde se aproximou sorrindo. "Estávamos esperando por você," ele disse com voz melodiosa.\n\nO grilo mostrou a biblioteca de bolotas, onde livros minúsculos contavam histórias de sementes que viraram árvores. Mostrou também o palco de cogumelos, onde grilos tocavam música suave toda noite.\n\n"Por que vocês vivem aqui?" perguntou ${name}.\n\n"Porque alguém com um coração bondoso cuidou desta árvore," respondeu o grilo. "E onde há bondade, a mágica fica para sempre."\n\nQuando a primeira estrela apareceu lá fora, ${name} disse boa noite ao grilo e voltou para casa com o coração quentinho.`,
    magicWords: [
      { word: "clareira", meaning: "um espaço aberto e iluminado dentro de uma floresta, como uma janela no meio das árvores" },
      { word: "melodioso", meaning: "algo com um som muito bonito e suave, que faz bem aos ouvidos" },
      { word: "bondade", meaning: "o hábito de ser gentil e cuidar das pessoas e dos animais ao redor" },
    ],
  };
}

function makeViagemLua(name: string): StoryResponse {
  return {
    title: `${name} e a Viagem à Lua`,
    story: `Toda noite, ${name} olhava pela janela e ficava imaginando como seria tocar a lua. Numa noite de céu bem estrelado, um foguetinho prateado — do tamanho de uma bicicleta — apareceu flutuando lá fora, com um bilhetinho: "Para viajantes curiosos. Só esta noite."\n\n${name} entrou com cuidado. O foguete zunziu baixinho e subiu pelas nuvens até o céu de veludo.\n\nA lua era diferente do que ${name} imaginava: coberta de grama prateada e florzinhas que tilintavam como sininhos. No meio havia uma casinha redonda de pedra-da-lua.\n\nUm velho astrônomo de olhos bondosos abriu a porta. "Ah, ${name}! Estava esperando uma visita. Fico sozinho contando estrelas."\n\nJuntos contaram constelações e tomaram chocolate quente que sabia a luz de estrela. Quando os olhinhos de ${name} começaram a piscar, o astrônomo colocou uma pluma brilhante no bolso.\n\n"Para você sempre encontrar o caminho de volta," ele disse.\n\nO foguete trouxe ${name} de volta bem na hora de dormir, com o coração cheio de maravilhas.`,
    magicWords: [
      { word: "constelação", meaning: "um grupo de estrelas que, juntas, formam um desenho no céu" },
      { word: "astrônomo", meaning: "uma pessoa que estuda as estrelas e os planetas" },
      { word: "veludo", meaning: "algo muito macio e suave, como o céu escuro de uma noite tranquila" },
    ],
  };
}

function makePraiaBrasileira(name: string): StoryResponse {
  return {
    title: `${name} e o Canto do Mar`,
    story: `${name} adorava sentar na beira da praia, deixar os pés na areia molhada e escutar o barulho das ondas. Numa manhã, o mar cantou de volta.\n\nEra uma melodia suave, subindo e descendo com as ondas, e parecia chamar o nome de ${name}. Um barquinho de palha trançada apareceu flutuando até a margem, sozinho.\n\n${name} entrou, e o barco deslizou pela água brilhante. Embaixo, na água cristalina, dava para ver um mundo inteiro: jardins de coral colorido, cardumes de peixes prateados e uma baleia enorme que nadava devagar e tranquila nas profundezas.\n\nA baleia emergiu perto e falou com uma voz grave que parecia uma canção de ninar. "Olá, criança da terra. Você ouve o canto?"\n\n"Ouço sim," disse ${name}. "O que ele diz?"\n\n"Diz que o mar é grato," respondeu a baleia. "Por toda criança que para para escutá-lo."\n\n${name} ficou quietinho ouvindo por um bom tempo. Quando o barco virou em direção à praia, ${name} entendeu que parar e prestar atenção no mundo é uma das coisas mais mágicas que existe.`,
    magicWords: [
      { word: "melodia", meaning: "um conjunto de sons bonitos que formam uma música" },
      { word: "cardume", meaning: "um grupo de muitos peixes nadando juntos, como uma nuvem debaixo d'água" },
      { word: "cristalino", meaning: "tão limpo e transparente que dá para ver direitinho o que tem dentro" },
    ],
  };
}

function makeAmazoniaAmiga(name: string): StoryResponse {
  return {
    title: `${name} e os Amigos da Floresta`,
    story: `${name} estava caminhando por uma trilha sombreada quando ouviu um barulho de asas. Uma arara azul pousou num galho bem na frente, piscou um olho grande e disse: "Você se perdeu?"\n\n"Um pouquinho," admitiu ${name} com um sorrisinho.\n\n"Então venha comigo," convidou a arara. "Conheço todos os caminhos desta floresta."\n\nJuntos passaram por uma cachoeira que fazia um barulho gentil como uma música, viram um tucano de bico colorido que distribuía sementes para as árvores, e pararam para ver borboletas azuis dançando no raio de sol que entrava pelas folhas.\n\n"Esta floresta é tão grande," disse ${name} maravilhado.\n\n"E cada bichinho tem um papel," explicou a arara. "Quando cuidamos uns dos outros, a floresta fica forte e bonita para sempre."\n\nQuando o sol começou a se pôr cor de laranja, a arara guiou ${name} de volta para casa. Aquela noite, ${name} dormiu sonhando com folhas verdes, asas coloridas e o barulho suave da cachoeira.`,
    magicWords: [
      { word: "sombreada", meaning: "uma trilha ou lugar protegido do sol pelas folhas das árvores, bem fresquinho" },
      { word: "maravilhado", meaning: "ficar com os olhos bem abertos de tanta coisa bonita para ver" },
      { word: "cachoeira", meaning: "água de rio que cai de uma altura, fazendo um barulhinho de música" },
    ],
  };
}

function makeNoiteEstrelada(name: string): StoryResponse {
  return {
    title: `A Noite Estrelada de ${name}`,
    story: `Na hora de dormir, ${name} foi até a janela e viu que o céu estava cheio de estrelas — mais do que nunca. Parecia que alguém tinha espalhado faíscas de ouro no veludo escuro lá de cima.\n\nDe repente, uma estrela desceu devagarinho e pousou no parapeito da janela. Era pequenininha, cintilante, e sorria com uma luz quentinha.\n\n"Vim te desejar boa noite," disse a estrela com voz suave.\n\n"Você não vai se perder voltando?" perguntou ${name}.\n\n"Nunca," respondeu a estrela. "Cada estrela conhece o seu lugar no céu. E você também tem o seu lugar quentinho aqui."\n\nA estrela deu um saltinho e subiu de volta para o céu, piscando uma última vez para ${name}. Com o coração em paz, ${name} voltou para a cama, fechou os olhos e deixou o sono chegar, embalado pelo brilho suave lá de fora.`,
    magicWords: [
      { word: "cintilante", meaning: "algo que brilha com luzinhas que parecem dançar, como uma estrela no céu" },
      { word: "parapeito", meaning: "a beirinha da janela, onde você apoia os braços para olhar lá fora" },
      { word: "embalado", meaning: "ser levado aos poucos para o sono, com calma e carinho, como num balanço" },
    ],
  };
}

// ── Helpers ───────────────────────────────────────────────────────────────────

function containsAny(text: string, keywords: string[]): boolean {
  return keywords.some((kw) => text.includes(kw));
}
