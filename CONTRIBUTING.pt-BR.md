[English](CONTRIBUTING.md) | **Português**

# Como contribuir

Relatos de erro, ideias, documentação e código são bem-vindos, em inglês ou português.

## Regras básicas

- Seja gentil: o projeto segue o [Código de Conduta](CODE_OF_CONDUCT.pt-BR.md).
- Abra uma issue antes de uma mudança grande, para discutir a abordagem.
- Problemas de segurança vão pelo [SECURITY](SECURITY.pt-BR.md), nunca em issue pública.
- Este é um trabalho de disciplina: a lista encadeada e as demais regras do [README](README.pt-BR.md) fazem parte dele.

## Preparando o ambiente

Requisito: JDK 21.

```shell
./gradlew build   # compila e testa
```

Veja [docs/development.pt-BR.md](docs/development.pt-BR.md) para executar o programa.

## Fazendo uma mudança

1. Faça um fork e crie uma branch a partir da `master` (`feature/...`, `fix/...`, `docs/...`).
2. Mantenha o foco.
3. Adicione ou atualize testes. Todo teste tem timeout.
4. Rode `./gradlew build`.
5. Documentação: atualize inglês **e** português, e o [CHANGELOG](CHANGELOG.pt-BR.md) para mudanças visíveis.
6. Abra um pull request com o template. O CI precisa estar verde.

Ao contribuir você concorda em publicar o trabalho sob a [Licença MIT](LICENSE).
