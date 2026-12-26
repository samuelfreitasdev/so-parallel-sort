[English](development.md) | **Português**

# Desenvolvimento

## Requisitos

| Ferramenta | Versão |
|---|---|
| JDK | 21 |
| Gradle | 9.9.4, baixado pelo `./gradlew` |

## Comandos

| Comando | O que faz |
|---|---|
| `./gradlew build` | compila e testa |
| `./gradlew test` | roda os testes |
| `./gradlew run` | ordena os arquivos de `input/` |
| `./gradlew demo` | serve a demonstração em http://localhost:8765 |
| `./gradlew benchmark` | mede a ordenação e grava os resultados mostrados no site |
| `./gradlew site` | gera a demonstração estática em `build/site` |
| `python3 tools/figures.py` | redesenha as figuras de `docs/images` |

`./gradlew jmh` (ou `make jmh`) roda os benchmarks JMH de `src/jmh/kotlin`, da ordenação e das estratégias de
leitura. Leva alguns minutos.

## Docker e Make

`make up` serve esta página:

![A página da demonstração](images/demo.pt-BR.png)

| Comando | O que faz | Precisa de |
|---|---|---|
| `make help` | lista todos os alvos | |
| `make up` / `make down` | inicia e para a demonstração em http://localhost:8765 | Docker |
| `make docker-sort` | ordena `input/` em um contêiner, em `build/docker/output.txt` | Docker, JDK 21 para o `make data` |
| `make data` / `make run` | gera os arquivos de entrada e os ordena | JDK 21 |
| `make build` / `make demo` / `make site` | compila e testa, serve a demonstração, gera o site estático | JDK 21 |

A porta da demonstração é publicada apenas neste computador. Outra porta: `DEMO_PORT=9000 make up`.

## Arquivos de entrada

Um inteiro por linha, de `input/arquivo0.txt` a `input/arquivo9.txt` (10 arquivos). `input/` não é versionada. Como no enunciado, arquivos colocados na própria pasta do projeto
(`arquivo0.txt` e os demais ao lado do `build.gradle.kts`) são usados no lugar. Um
arquivo ausente encerra o programa com `FileNotFoundException`.

## Testes

| Teste | Tipo | O que confere |
|---|---|---|
| `LinkedListTest` | unitário | inserção, tamanho e iteração |
| `ParallelMergeSortTest` | unitário | mesmos números, em ordem, de 0 a 20 threads, incluindo 1.000.000 de números |
| `DataReaderTest`, `DataWriterTest` | unitário | leitura, escrita e linhas inválidas |
| `AppDataGeneratorTest` | unitário | arquivos e quantidade de números gerados |
| `AppIntegrationTest` | integração | dos arquivos gerados à saída ordenada, e arquivo de entrada ausente |
| `DemoTest` | demonstração | eventos gravados e respostas do servidor |
| `OperatingSystemConceptsTest` | conceitos | exclusão mútua, condição de corrida evitada pelo lock, `join` e limite do pool de threads |

Os testes gravam apenas em pastas temporárias.

Dois limites interrompem uma execução travada:

| Limite | Valor | Onde |
|---|---|---|
| Por teste | 5 a 30 segundos | `@Test(timeout = ...)` |
| Task `test` inteira | 2 minutos | `build.gradle.kts` |

## Integração contínua

`.github/workflows/ci.yml` roda `./gradlew build` no JDK 21 em todo pull request e em todo push para a `master`. O job é
interrompido após 10 minutos. Quando falha, os relatórios de teste ficam anexados à execução.
