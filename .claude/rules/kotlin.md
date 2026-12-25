---
paths:
  - "src/**/*.kt"
  - "*.gradle.kts"
---

# Kotlin e concorrência

- Indentação com 4 espaços, estilo `official` do Kotlin (`gradle.properties`).
- Imports explícitos, sem curinga, no código novo.
- Feche arquivos com `use { }`.
- Estrutura compartilhada entre threads precisa de controle de acesso explícito.
- Recursão proporcional ao tamanho da lista estoura a pilha: prefira laço.
- O número de threads pedido deve ser o número de threads usado (pool próprio, não o `commonPool`).
- O tempo medido é só o da ordenação, sem leitura nem escrita.
