---
name: verify
description: Compila e testa o projeto antes de dar uma tarefa por concluída.
---

1. `./gradlew build` (JDK 21). Se não rodar, diga isso; não afirme que o build passou.
2. Se `docs/` ou o README mudaram, confira que as duas versões têm as mesmas seções e tabelas.

Relate falhas com o trecho relevante do log. Não corrija o que está fora da mudança atual sem avisar.
