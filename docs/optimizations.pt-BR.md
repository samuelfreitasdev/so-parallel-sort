[English](optimizations.md) | **Português**

# Otimizações

O build (Gradle 9.9.4, Kotlin 2.5.0, JDK 21), a ordenação e as diferenças para o enunciado já foram feitos. Os demais
itens continuam pendentes.

## Ordenação: feito

A ordenação usa intercalação com laço, um pool com a quantidade de threads pedida, tamanho mínimo de pedaço, o tamanho
da lista para achar o meio e intercalação paralela para pedaços grandes.

Mediana de 11 execuções após aquecimento, Mac de 8 núcleos, JDK 21, Kotlin 2.5.0. Os valores mudam em outras máquinas.

| Threads | 10.000 | 110.011 | 1.000.000 |
|---|---|---|---|
| 1 | 0,76 ms | 13,2 ms | 204 ms |
| 2 | 0,69 ms | 7,7 ms | 105 ms |
| 4 | 0,60 ms | 5,0 ms | 58 ms |
| 8 | 0,70 ms | 4,1 ms | 41 ms |
| 20 | 0,78 ms | 4,7 ms | 42 ms |

A primeira versão levava 186,7 ms para 110.011 números com 20 threads e estourava a pilha com 1.000.000. Antes da
intercalação paralela, 8 threads levavam de 74 a 87 ms para 1.000.000.

## Lista encadeada contra array

O `./gradlew benchmark` também copia os números para um array, ordena com `Arrays.parallelSort` e monta a lista de novo.
Com 1.000.000 de números isso leva 62 ms com 1 thread e 17 ms com 8, contra 200 ms e 41 ms da lista. O enunciado pede
uma lista encadeada, então ela fica; a comparação mostra quanto isso custa.

## Diferenças para o enunciado: feito

O programa agora lê 10 arquivos com 10 threads ao mesmo tempo, ordena com 1, 2, 4 ... 20 threads e grava
`output.txt`. O gerador grava 10 arquivos com exatamente a quantidade de valores pedida.

Resta uma diferença: o enunciado coloca os arquivos no diretório do programa, e o código os lê de `input/`.

## Leitura e escrita

- Uma linha inválida ou vazia encerra a thread de leitura com exceção, e o programa segue com dados parciais.
- O lock é obtido uma vez por número. Ler cada arquivo em uma lista própria e juntá-las uma única vez reduz a disputa,
  se a regra de "lista compartilhada" do enunciado ainda permitir.

## Medição

- Uma execução por valor, sem aquecimento: as primeiras incluem o tempo do compilador do Java (JIT). Usar aquecimento
  e a mediana de várias execuções.
- Usar `System.nanoTime()`; hoje ordenações curtas aparecem como 0 ou 1 ms.

## Testes

- Cobrir a leitura concorrente sob carga, com arquivos maiores.

## Build e repositório

- Remover os arquivos soltos `.idea/$CACHE_FILE$` e
  `.idea/$PRODUCT_WORKSPACE_FILE$`.

## Ordem sugerida

Primeiro a medição, depois os erros de leitura.
