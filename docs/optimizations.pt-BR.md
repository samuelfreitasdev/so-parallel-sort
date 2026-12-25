[English](optimizations.md) | **Português**

# Otimizações

O build (Gradle 9.9.4, Kotlin 2.5.0, JDK 21), a ordenação e as diferenças para o enunciado já foram feitos. Os demais
itens continuam pendentes.

## Ordenação: feito

A ordenação agora usa intercalação com laço, um pool com a quantidade de threads pedida, tamanho mínimo de pedaço e o
tamanho da lista para achar o meio.

Mediana de 11 execuções após aquecimento, Mac de 8 núcleos, JDK 21, Kotlin 2.5.0, com um benchmark temporário fora do
repositório. Os valores mudam em outras máquinas. "Antes" é o código anterior, em que o valor era a profundidade da
divisão.

| Threads | 10.000 antes | 10.000 agora | 110.011 antes | 110.011 agora | 1.000.000 agora |
|---|---|---|---|---|---|
| 1 | 0,99 ms | 0,82 ms | 16,7 ms | 13,3 ms | 223 ms |
| 2 | 1,02 ms | 0,88 ms | 17,2 ms | 8,3 ms | 112 ms |
| 4 | 1,03 ms | 0,79 ms | 17,7 ms | 7,0 ms | 77 ms |
| 8 | 1,54 ms | 1,50 ms | 17,3 ms | 5,6 ms | 87 ms |
| 20 | 8,75 ms | 1,48 ms | 186,7 ms | 6,9 ms | 79 ms |

Com 10.000 números, as threads não trazem ganho: a lista é pequena demais para compensar o custo de iniciá-las. Antes,
1.000.000 de números terminavam em `StackOverflowError`.

## Diferenças para o enunciado: feito

O programa agora lê 10 arquivos com 10 threads ao mesmo tempo, ordena com 1, 2, 4 ... 20 threads e grava
`output.txt`. O gerador grava 10 arquivos com exatamente a quantidade de valores pedida.

Resta uma diferença: o enunciado coloca os arquivos no diretório do programa, e o código os lê de `input/`.

## Leitura e escrita

- `DataReader` nunca fecha o arquivo.
- Uma linha inválida ou vazia encerra a thread de leitura com exceção, e o programa segue com dados parciais.
- O semáforo é obtido uma vez por número. Ler cada arquivo em uma lista própria e juntá-las uma única vez reduz a
  disputa, se a regra de "lista compartilhada" do enunciado ainda permitir.
- `semaphore.acquire()` está dentro do `try`: se for interrompido, libera uma permissão que não obteve.

## Medição

- Uma execução por valor, sem aquecimento: as primeiras incluem o tempo do compilador do Java (JIT). Usar aquecimento
  e a mediana de várias execuções.
- Usar `System.nanoTime()`; hoje ordenações curtas aparecem como 0 ou 1 ms.

## Testes

- Cobrir a leitura e a escrita de arquivos.

## Build e repositório

- Adicionar CI para compilar e testar.
- Ignorar `output.tx` / `output.txt` no Git e remover os arquivos soltos `.idea/$CACHE_FILE$` e
  `.idea/$PRODUCT_WORKSPACE_FILE$`.

## Ordem sugerida

Primeiro a medição, depois os erros de leitura.
