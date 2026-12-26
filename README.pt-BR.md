[English](README.md) | **Português**

# Ordenação paralela de uma lista encadeada

[![CI](https://github.com/samuelfreitasdev/so-parallel-sort/actions/workflows/ci.yml/badge.svg)](https://github.com/samuelfreitasdev/so-parallel-sort/actions/workflows/ci.yml)
[![Licença: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

Trabalho de Sistemas Operacionais: ler inteiros de vários arquivos para uma lista encadeada, ordená-la em paralelo,
medir o tempo da ordenação com diferentes quantidades de threads e gravar o resultado em um arquivo. Feito em Kotlin.

**[Veja a demonstração online](https://samuelfreitasdev.github.io/so-parallel-sort/)** (ela reproduz execuções gravadas, sem instalar nada).

![A demonstração: leitura com lock, ordenação por quatro threads e tempo por quantidade de threads](docs/images/demo.pt-BR.png)

## De uma ordenação lenta a um ganho de 5 vezes

Este foi um trabalho de disciplina de 2019, depois modernizado. Ao medir, a ordenação paralela não funcionava:

| Problema encontrado | Correção | Resultado (máquina com 8 núcleos) |
|---|---|---|
| o "número de threads" era a profundidade da divisão, então com 20 a lista era dividida até sobrar um número só: mais de cem mil tarefas | um pool com exatamente N threads e um tamanho mínimo de pedaço | 110.011 números com 20 threads: de 186,7 ms para 4,7 ms |
| a intercalação recursiva estourava a pilha | intercalação com laço | 1.000.000 de números agora são ordenados |
| a última intercalação rodava em uma única thread | intercalação paralela, que corta as duas listas por faixas de valores | 1.000.000 de números: 204 ms com 1 thread, 41 ms com 8 |

Um array ordenado por `Arrays.parallelSort` ainda é cerca de 2,4 vezes mais rápido, mesmo pagando a cópia da lista para
ele e de volta: seguir ponteiros custa caro para o cache do processador.

![Com 20 threads o código antigo era 11 vezes mais lento que com uma; hoje é mais rápido](docs/images/before-after.pt-BR.svg)

Preencher a lista rende outra lição: compartilhar menos foi melhor que tirar o lock. Veja os [conceitos de SO](docs/os-concepts.pt-BR.md).

![Tempos de quatro formas de dez threads preencherem uma lista](docs/images/strategies.pt-BR.svg)

## Como funciona

![Dez threads leem dez arquivos para uma lista encadeada, que é ordenada em paralelo e gravada](docs/images/flow.pt-BR.svg)

![A lista é dividida, ordenada por quatro threads e intercalada](docs/images/fork-join.pt-BR.svg)

## Demonstração

Uma página local que mostra a leitura com o lock (e a condição de corrida sem ele), a ordenação paralela thread por
thread e o tempo por quantidade de threads.

```bash
./gradlew demo
```

Depois abra http://localhost:8765.

Com Docker e sem JDK:

```bash
make up
```

## Documentação

- [Conceitos de SO](docs/os-concepts.pt-BR.md): o que é aplicado e onde
- [Arquitetura](docs/architecture.pt-BR.md): como o programa funciona
- [Referências e bibliografia](docs/references.pt-BR.md)
- [Desenvolvimento](docs/development.pt-BR.md): requisitos, comandos e testes
- [Otimizações](docs/optimizations.pt-BR.md): o que foi corrigido e o que está pendente, com medições

## Início rápido

Precisa do JDK 21. Veja [Desenvolvimento](docs/development.pt-BR.md).

```bash
mkdir -p input && for i in $(seq 0 9); do jot -r 1000 0 999999 > input/arquivo$i.txt; done
```

```bash
./gradlew run
```

O `jot` vem com o macOS. Os números ordenados são gravados em `output.txt`.

## O enunciado

### Descrição do problema

Ler números inteiros de vários arquivos, adicioná-los em uma lista encadeada na memória, ordená-la e escrever a lista
em um arquivo. O objetivo é usar paralelismo sempre que possível para diminuir o tempo de execução.

### Entrada

10 arquivos com inteiros gerados aleatoriamente, cada um com no mínimo mil; depois, repetir com 5 mil e 10 mil. Todos
os arquivos têm a mesma quantidade de inteiros. São nomeados `arquivo0.txt` ... `arquivo9.txt` e devem estar no
diretório do programa.

### Primeira etapa: leitura

Criar 10 threads, uma para cada arquivo. Cada uma lê os inteiros do seu arquivo e os adiciona na mesma lista
encadeada, então o acesso à lista deve ser controlado. Os números são gerados sem ordenação e a inserção na lista não
deve ser ordenada.

### Segunda etapa: ordenação

O programa recebe a quantidade de threads e ordena a lista encadeada em paralelo, com qualquer algoritmo. Nem sempre o
melhor algoritmo serial é o melhor paralelo. Ao final, a lista deve estar ordenada na memória.

### Terceira etapa: análise de desempenho

Ordenar toda a lista com uma thread, depois com duas, e seguir aumentando de 2 em 2 até 20 threads.

### Saída

Escrever a lista ordenada em `output.txt`; o tamanho dele deve ser a soma dos tamanhos das entradas. Informar o tempo
total de ordenação de cada execução, desconsiderando leitura e escrita dos arquivos.

## Contribuindo

Contribuições são bem-vindas: veja [CONTRIBUTING.pt-BR.md](CONTRIBUTING.pt-BR.md), o
[Código de Conduta](CODE_OF_CONDUCT.pt-BR.md) e a [Política de Segurança](SECURITY.pt-BR.md). As mudanças estão no
[CHANGELOG](CHANGELOG.pt-BR.md).

## Licença

Publicado sob a [Licença MIT](LICENSE).
