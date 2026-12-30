# Colony Revive

Addon de MineColonies para Minecraft 1.21.1 (NeoForge).

Revive um colono morto: clique com o botao direito no tumulo dele segurando uma maca dourada.

## Sobre o item usado

Por padrao o addon aceita a maca dourada comum (`minecraft:golden_apple`). Se quiser usar a
maca dourada encantada (`minecraft:enchanted_golden_apple`), troque o valor no arquivo
`data/colonyrevive/tags/item/revival_items.json`. A comparacao e feita pelo item, entao
qualquer maca dourada encantada serve, sem depender dos encantamentos dela.

1. Abra esta pasta no IntelliJ IDEA e aguarde o Gradle importar o projeto.
2. No painel Gradle, execute `Tasks > build > build`.
3. O mod sai em `build/libs/colonyrevive-1.0.0.jar`.

Para testar pelo IntelliJ, execute a tarefa `runClient`.

Para trocar o item usado, edite
`src/main/resources/data/colonyrevive/tags/item/revival_items.json`.

As versoes das dependencias ficam em `gradle.properties`.
