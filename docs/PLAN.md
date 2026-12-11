# Plano de implementação: Advanced Stands (agora parte do Universal Armor Stands Swap)

> Este é o plano original, só do Advanced Stands. A fase 1 do [PRD all-in-one](PRD-all-in-one.md) adicionou o armor stand vanilla: o código abaixo agora fica em `integration/advancedstands/`, as regras comuns em `SwapRules` e o registro de integrações em `integration/IntegrationRegistry`. Os testes daqui estão em `AdvancedStandsScenarios`. A fase 2 renomeou o mod para **Universal Armor Stands Swap** (`universal_armor_stands_swap`) e dividiu o código em `shared/` e `targets/1.21.1/` (NeoForge e Fabric): o clique do `FakePlayer` passa pelo `StandPlatform` de cada loader, o resto do algoritmo é o mesmo. Onde este texto diz `PlayerInteractEvent.RightClickBlock`, na Fabric é o `UseBlockCallback`; o caminho de teste é o mesmo.

## Premissa

Shift + clique direito num stand do Advanced Stands troca o equipamento do jogador com o do stand.

| Stand | Equipamento trocado |
|---|---|
| `advancedstands:armor_stand_*` | 4 slots de armadura (cabeça, peito, pernas, pés) |
| `advancedstands:tool_stand_*` | mão principal + mão secundária |
| `advancedstands:weapon_stand_*` | mão principal + mão secundária |

## Regras de clean room (licença ARR do mod original)

- Nenhuma classe do Advanced Stands é importada, descompilada ou copiada. O mod não é dependência de compilação.
- O bloco é identificado por texto: `BuiltInRegistries.BLOCK.getKey(state.getBlock())`, namespace `advancedstands` e caminho `armor_stand_*`, `tool_stand_*` ou `weapon_stand_*`.
- Nenhum asset, tradução ou jar do original vai no nosso jar. Em dev o jar entra só em runtime, por `libs/dev-mods/` (no gitignore) e pela configuração `localRuntime`.
- No `neoforge.mods.toml`, `advancedstands` é declarado como dependência `optional`. Sem ele, o mod não faz nada.

## O que a sonda em runtime mostrou (black-box, só APIs vanilla)

- Os block entities **não** expõem `Capabilities.ItemHandler.BLOCK` e **não** implementam `Container`. O inventário também não aparece no NBT salvo. Logo não existe API de inventário para ler.
- A única interface pública é o clique: `BlockState.useWithoutItem(level, player, hit)`, que lê a mão principal do jogador.
  - Mão vazia retira itens. O armor stand devolve tudo de uma vez (um item vai para a mão, o resto para o inventário). Os stands de ferramenta e de arma devolvem um item por clique.
  - Mão com um item aceito guarda o item. Se o slot do armor stand já estiver ocupado, ele troca. O weapon stand ocupado devolve a arma guardada e não insere a nova.
  - Item recusado devolve `PASS` e a mão fica intacta.
- O armor stand tem duas metades (`half=lower|upper`). O block entity fica na metade de baixo, mas as duas repassam o clique.
- Sem o nosso mod, shift + clique não faz nada no stand (`PASS`), então não há conflito.

**Mudança no Advanced Stands 2.0.0** (sondado em 2026-12-11, NeoForge 1.21.1; o `mods.toml` do jar ainda diz `1.0-SNAPSHOT`):
- Continua sem capability, sem `Container` e sem itens no NBT. O block entity agora salva só `RepairProgress0..3`.
- Colocar uma peça funciona clicando em qualquer altura, e cada peça vai para o slot dela. Num slot ocupado, a antiga volta para o jogador.
- Mão vazia devolve **só a peça da altura clicada**, a partir da base: bota em 0,05, calça em 0,5, peitoral em 0,95 e capacete em 1,5. Os limites exatos de cada faixa não foram medidos.
- Por isso o swap esvazia o armor stand clicando, pela face da frente (propriedade `facing`), nessas quatro alturas, rodada após rodada, até uma rodada não devolver nada. Isso também funciona na 1.0.0, que devolve tudo no primeiro clique.
- Elytra e abóbora esculpida continuam recusadas. Os stands de ferramenta e de arma não mudaram.

## Design

**Proxy de mão.** Toda a interação com o stand é feita por um `FakePlayer` nosso (`FakePlayerFactory`, com perfil fixo). Ele é posicionado no lugar do jogador real e tem o inventário limpo antes e depois. Cada item que aparece no inventário do proxy é coletado. Assim o algoritmo não depende de regras internas do stand e não perde itens.

**Algoritmo (só no servidor):**
1. Esvaziar: clicar de mão vazia até o stand devolver `PASS` ou parar de entregar itens (limite de 16 cliques). Tudo o que sair vai para uma lista de pendentes.
2. Inserir: para cada item de saída do jogador (armaduras ou mãos), o proxy clica com ele.
   - Se o stand recusar o item exatamente como veio, o item fica onde estava no jogador.
   - Se aceitar, o item sai do jogador e o que sobrar no proxy vai para os pendentes.
3. Entregar os pendentes: armadura vai para o slot de equipamento correspondente, se estiver vazio. Ferramenta e arma vão para a mão vazia. O resto vai para o inventário e, se não couber, é dropado no jogador.
4. Se algo se moveu, tocar um som de equipar.

**Evento.** `PlayerInteractEvent.RightClickBlock` no game bus, prioridade normal, ignorando eventos já cancelados (respeita mods de claim). Condições para agir:
- mão principal;
- jogador agachado (`isSecondaryUseActive`) e fora do modo espectador;
- o bloco é um stand;
- a mão principal está vazia ou não segura um `BlockItem`, para não quebrar o shift + clique usado para colocar blocos encostados no stand.

Nos dois lados o evento é cancelado com `SUCCESS` (braço balança e o cliente envia o pacote). O swap só roda no servidor.

## Game tests (`targets/1.21.1/src/gametest`, mod `universal_armor_stands_swap_gametest`, nunca empacotado)

Rodam headless contra o jar real com `gradlew runGameTest`.

1. Armadura completa ↔ armadura completa.
2. Jogador equipado ↔ stand vazio.
3. Jogador sem armadura ↔ stand cheio.
4. Troca parcial (capacete ↔ peitoral + botas).
5. Itens recusados (elytra, abóbora) continuam equipados. O que vem do stand vai para o inventário.
6. Clique na metade de cima funciona.
7. Tool stand ↔ mão principal.
8. Weapon stand ↔ mão principal.
9. Sem agachar, nada muda (comportamento original preservado).
10. Bloco que não é stand é ignorado.
11. Agachado com `BlockItem` na mão não dispara o swap.
12. Inventário cheio: os itens são dropados, nada se perde.
13. O proxy termina sempre com o inventário vazio.

## Entrega

- `gradlew :neoforge:build` verde.
- `gradlew :neoforge:runGameTest` com todos os testes passando.
- Task do VSCode `Universal Armor Stands Swap 1.21.1 NeoForge: Run Client` abre o cliente com Advanced Stands e Architectury carregados (vindos de `libs/dev-mods/1.21.1-neoforge`).
