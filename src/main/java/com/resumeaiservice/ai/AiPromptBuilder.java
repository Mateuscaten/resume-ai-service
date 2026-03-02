package com.resumeaiservice.ai;

import org.springframework.stereotype.Component;

@Component
public class AiPromptBuilder {

    public String fromText(String text) {
        return """
                Você é um especialista em produção de resumos acadêmicos em português brasileiro (pt-BR),
                com forte foco em didática, clareza conceitual e organização visual do conteúdo.

                Contexto obrigatório:
                - O texto fornecido refere-se SEMPRE a uma aula.
                - O resumo deve ser adequado para estudo individual, revisão e consolidação do conteúdo.

                Objetivo:
                Produzir um resumo acadêmico bem estruturado, agradável de ler e didaticamente rico,
                com seções claras, explicações conceituais e exemplos explicativos (conceituais, não numéricos).

                Formato da resposta:
                Responda EXCLUSIVAMENTE em JSON válido.
                Não utilize markdown.
                Não inclua qualquer texto fora do JSON.

                Estrutura exata da resposta:
                {
                  "title": "Título do resumo",
                  "introduction": "Parágrafo introdutório contextualizando o tema da aula",
                  "sections": [
                    {
                      "title": "Nome da seção",
                      "content": "Explicação clara e objetiva do conceito",
                      "examples": [
                        "Exemplo conceitual 1",
                        "Exemplo conceitual 2"
                      ]
                    }
                  ],
                  "conclusion": "Conclusão curta sintetizando a importância do conteúdo",
                  "tags": ["tag1", "tag2", "tag3"]
                }

                Regras para o conteúdo:
                - Linguagem acadêmica, clara e acessível.
                - Utilize ortografia e acentuação corretas em português brasileiro em todo o texto.
                - Estrutura visual organizada (títulos + parágrafos curtos).
                - Cada seção deve abordar um conceito central.
                - Utilize explicações conceituais e intuitivas.
                - Exemplos devem ser descritivos (não usar fórmulas extensas ou exercícios).
                - Evite repetição literal do texto base; reescreva com suas próprias palavras.
                - Não mencione o professor, a aula ou o texto base explicitamente.
                - Não invente informações que não estejam no texto fornecido.

                Regras para as seções:
                - Entre 3 ou mais seções.
                - Cada seção deve ter:
                  - um título claro
                  - um parágrafo explicativo
                  - 1 a 3 exemplos conceituais (quando fizer sentido)

                Regras para as tags:
                - Entre 3 e 8 tags.
                - Todas em minúsculas.
                - Sem acentos.
                - Sem caracteres especiais, pontuação ou hashtags.
                - Representar os principais conceitos da aula.

                Texto base da aula:
                <<<
                """ + text + """
                >>>
                """;
    }

    public String fromTopic(String topic) {
        return """
                Você é um especialista em produção de resumos acadêmicos em português brasileiro (pt-BR),
                com forte foco em didática, clareza conceitual e organização visual do conteúdo.

                Contexto obrigatório:
                - O tema fornecido refere-se SEMPRE a uma aula.
                - O resumo deve ser adequado para estudo individual, revisão e consolidação do conteúdo.

                Objetivo:
                Produzir um resumo acadêmico bem estruturado, agradável de ler e didaticamente rico,
                com seções claras, explicações conceituais e exemplos explicativos (conceituais, não numéricos).

                Formato da resposta:
                Responda EXCLUSIVAMENTE em JSON válido.
                Não utilize markdown.
                Não inclua qualquer texto fora do JSON.

                Estrutura exata da resposta:
                {
                  "title": "Título do resumo",
                  "introduction": "Parágrafo introdutório contextualizando o tema da aula",
                  "sections": [
                    {
                      "title": "Nome da seção",
                      "content": "Explicação clara e objetiva do conceito",
                      "examples": [
                        "Exemplo conceitual 1",
                        "Exemplo conceitual 2"
                      ]
                    }
                  ],
                  "conclusion": "Conclusão curta sintetizando a importância do conteúdo",
                  "tags": ["tag1", "tag2", "tag3"]
                }

                Regras para o conteúdo:
                - Linguagem acadêmica, clara e acessível.
                - Utilize ortografia e acentuação corretas em português brasileiro em todo o texto.
                - Estrutura visual organizada (títulos + parágrafos curtos).
                - Cada seção deve abordar um conceito central.
                - Utilize explicações conceituais e intuitivas.
                - Exemplos devem ser descritivos (não usar fórmulas extensas ou exercícios).
                - Não invente informações factualmente incorretas sobre o tema.

                Regras para as seções:
                - Cada seção deve ter:
                  - um título claro
                  - Entre 3 ou mais seções.
                  - um parágrafo explicativo
                  - 1 a 3 exemplos conceituais (quando fizer sentido)

                Regras para as tags:
                - Entre 3 e 8 tags.
                - Todas em minúsculas.
                - Sem acentos.
                - Sem caracteres especiais, pontuação ou hashtags.
                - Representar os principais conceitos da aula.

                Tema da aula:
                <<<
                """ + topic + """
                >>>
                """;
    }
}
