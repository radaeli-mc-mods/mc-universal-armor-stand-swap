# PRD: Universal Armor Stands Swap (all-in-one)

## Objetivo

Shift + clique direito em qualquer stand troca o equipamento do jogador com o do stand. Isso vale para o armor stand vanilla em todas as versões suportadas. Vale também para os stands do Advanced Stands e, com o Curious Armor Stands, para os curios, onde esses mods existirem.

O mod hoje é o **Amor Advanced Stands Shift Swap** (NeoForge 1.21.1, só Advanced Stands). Ele passa a se chamar **Universal Armor Stands Swap**.

## Decisões fechadas

| Tema | Decisão |
|---|---|
| Identidade | Nome **Universal Armor Stands Swap**, mod id `universal_armor_stands_swap`, pasta `universal-armor-stands-swap`. A troca acontece na fase 2. Nada foi publicado ainda, então mudar o id não quebra mundos. |
| Arquitetura | A mesma do `vertical-trapdoors`: `shared/` + `targets/<minecraft>/<loader>/`, wrapper e Java por linha, `gradle/target-conventions.gradle`, `tools/check_jar.py` e `.github/mod-pipeline.json` cumulativo. |
| Matriz final | 10 alvos: 1.20.1 Forge e Fabric · 1.21.1 NeoForge e Fabric · 26.1.2, 26.2 e 26.3 NeoForge e Fabric. |
| Integrações por alvo | **Vanilla** em todos os alvos. **Advanced Stands** só onde ele publica: 1.21.1 NeoForge e Fabric, 1.20.1 Forge e Fabric. **Curious Armor Stands** só em 1.21.1 NeoForge e 1.20.1 Forge. |
| Mãos no stand vanilla | Armadura sempre. Mãos principal e secundária só quando o stand mostra braços (`ShowArms`). |
| Clean room | Continua valendo para o Advanced Stands (ARR): nenhuma classe importada, identificação por id de texto, jar só em runtime de dev, interação só pelo clique público (proxy `FakePlayer`). O Curious Armor Stands é LGPLv3: também não copiamos código dele e usamos só a **API pública do Curios**. |

## Mapa de integrações e carregamento condicional

O padrão vem do sophisticated-addon: um registro monta as integrações uma vez, e cada uma é criada só se o mod dela estiver carregado. Classes que tocam APIs opcionais ficam isoladas e nunca são carregadas quando o mod falta.

```text
shared/   SwapRules             regras puras: o que troca com o quê, recusas, entrega (equipar, depois inventário, depois drop)
          StandIntegration      interface: matches(alvo) e swap(jogador, alvo)
          IntegrationRegistry   holder lazy; vanilla sempre, as outras só atrás de isLoaded(...)
targets/<mc>/<loader>/
          VanillaArmorStandIntegration      entidade ArmorStand (todo alvo)
          AdvancedStandsIntegration         bloco por id "advancedstands:*" + proxy FakePlayer (alvos com Advanced Stands)
          CuriosArmorStandIntegration       API do Curios na entidade ArmorStand (1.21.1 NeoForge, 1.20.1 Forge)
```

| Integração | Gate em runtime | Dependência de build | Metadata |
|---|---|---|---|
| Vanilla | sempre | nenhuma | nenhuma |
| Advanced Stands | `isLoaded("advancedstands")` | nenhuma (nem `compileOnly`). Jar só em `libs/dev-mods/<alvo>/` para runtime de dev e testes | `optional` |
| Curios | `isLoaded("curios") && isLoaded("curious_armor_stands")` | `compileOnly` da API do Curios (Maven público). O Curious Armor Stands entra só em runtime de dev | `optional` para os dois |

O mod id real do Curious Armor Stands é confirmado no jar antes da fase 4.

**Perfis de teste por alvo** (como o `backendProfile` do sophisticated-addon): `none` (só vanilla), `advancedstands`, `curios` e `all`. O CI roda `none` e `all` em todo alvo que tiver integração. Assim ele prova que o mod sobe e funciona sem nenhum mod opcional.

---

## Fase 1: armor stand vanilla no projeto atual

> **Status (2026-12-11): implementada; falta só a validação em jogo.** `build` verde. Com o Advanced Stands 2.0.0, `runGameTest` passa 26 testes no perfil `all` (13 do Advanced Stands e 13 vanilla) e 13 no perfil `none` (`-PtestProfile=none`). A mesma suíte também passa com o 1.0.0. Com o handler de entidade desligado, 9 testes vanilla falham. Os 4 que continuam passando verificam justamente que nada muda: clique normal, stand `Marker`, modo aventura e o registro de integrações. Na 2.0.0, o armor stand passou a devolver só a peça da altura clicada; isso exigiu mudar como o swap esvazia o stand (detalhes no [PLAN.md](PLAN.md)).

O projeto continua de alvo único (NeoForge 1.21.1, mod id atual), sem lib de terceiros.

**Escopo**
1. Extrair a interface `StandIntegration` e o `IntegrationRegistry`. O código atual vira `AdvancedStandsIntegration`, criado só quando `advancedstands` estiver carregado.
2. `VanillaArmorStandIntegration`, acionado por `PlayerInteractEvent.EntityInteractSpecific`. É o caminho de `ArmorStand#interactAt`, que precisa ser cancelado para o vanilla não pegar ou colocar uma peça no mesmo clique.
   - Lê e escreve direto com `getItemBySlot` e `setItemSlot`. O vanilla não precisa de proxy.
   - Troca a armadura sempre e as mãos só com `isShowArms()`.
   - Respeita os **slots travados** (`DisabledSlots`, usados em mapas de aventura). A leitura é por um accessor declarado em access transformer, não por NBT, para continuar portável às 26.x.
   - Ignora stands `Marker`, jogadores em modo espectador e stands que o jogador não pode usar (`mayBuild`).
   - Item que não serve no slot (por exemplo `getEquipmentSlotForItem` diferente) fica com o jogador.
   - Encantamento de **Maldição da Vinculação** não sai do jogador fora do criativo, igual ao vanilla.
3. As regras comuns de entrega (equipar, depois inventário, depois drop) e o filtro de `BlockItem` na mão saem de `StandSwapper` para `SwapRules`. As duas integrações usam essas mesmas regras.
4. Revalidar o comportamento black-box no **Advanced Stands 2.0.0**, a versão atual (os testes de hoje usam o 1.0.0), e atualizar o jar de dev. *(Feito: o esvaziamento do armor stand mudou e a suíte passa na 2.0.0 e na 1.0.0.)*

**Game tests novos**: armadura completa ↔ completa; jogador ↔ stand vazio; mãos com e sem `ShowArms`; slot travado não troca; Maldição da Vinculação fica no jogador; sem agachar mantém o comportamento vanilla; stand `Marker` é ignorado; inventário cheio dropa sem perder item. Os 12 testes atuais do Advanced Stands continuam passando.

**Aceite**: `build` e `runGameTest` verdes nos perfis `none` e `all`. Validação manual no cliente feita por você.

---

## Fase 2: arquitetura multiloader, só 1.21.1

> **Status (2026-12-11): implementada; falta só a validação em jogo.** `verifyAll` verde: `neoforge-1.21.1` e `fabric-1.21.1` fazem build limpo, passam 13/13 GameTests no perfil `none` e passam no `check_jar.py`. No perfil `all`, com o Advanced Stands 2.0.0 e o Architectury 13.0.8 do loader, os dois passam 26/26. Com o handler desligado, 9 testes falham nos dois loaders (exit 1).
>
> O alvo 1.21.1 usa Gradle 9.4.0, Loom 1.15.5 e ModDevGradle 2.0.148, as versões dos alvos 26.x dos projetos irmãos. Foi preciso por causa do jar Fabric do Advanced Stands 2.0.0: ele foi gerado com o Loom 1.14 e o Loom 1.9.2 se recusa a remapear mods mais novos que ele. Esse jar também exige Fabric Loader 0.19.2 ou mais novo, então o runtime de dev usa o 0.19.2 (`fabric_loader_dev_version`) e o mod continua declarando o mínimo 0.17.2.
>
> Desvios do desenho original:
> - `VanillaArmorStandIntegration`, `AdvancedStandsIntegration` e `StandSwapper` ficaram em `targets/1.21.1/src/main/java`, compartilhados pelos dois loaders da mesma versão (como os mixins do `vertical-trapdoors`), em vez de duplicados em `neoforge/` e `fabric/`. O que muda por loader é só o `StandPlatform` (`isModLoaded` e `fakePlayer`), os hooks de clique e o access transformer ou widener.
> - `SwapRules` e `StandKind` estão em `shared/`, mas `SwapRules#isBound` usa os componentes de encantamento do 1.21: na fase 3 isso passa para o módulo do alvo.
> - Os cenários de teste viraram métodos públicos estáticos em `targets/1.21.1/src/gametest` (`VanillaScenarios`, `AdvancedStandsScenarios`). Um `ScenarioSuite` os registra por `@GameTestGenerator` nos dois loaders, e o Advanced Stands só entra quando o mod está carregado.
> - O CI roda só o perfil `none`: o jar do Advanced Stands é ARR e não pode ser commitado. O perfil `all` roda localmente.

O objetivo é validar a arquitetura nova sem mudar a jogabilidade.

**Escopo**
1. Renomear para **Universal Armor Stands Swap** (`universal_armor_stands_swap`, pacote `com.radaeli.universalarmorstandsswap`) e mover a pasta.
2. Montar a estrutura do `vertical-trapdoors`:
   - `gradle.properties` de identidade na raiz e `gradle/target-conventions.gradle`;
   - `targets/1.21.1/` com wrapper próprio e os módulos `neoforge` (ModDevGradle) e `fabric` (Loom);
   - `tools/check_jar.py` e `.github/mod-pipeline.json` com os dois alvos.
3. Mover para `shared/` o que não depende de loader: `SwapRules`, `StandIntegration`, `IntegrationRegistry` e a detecção por id de texto (`StandKind`). O código de `shared/` precisa compilar em **Java 17**, por causa da fase 3.
4. Hooks por loader:
   - **NeoForge**: `RightClickBlock`, `EntityInteractSpecific`, `FakePlayerFactory` e `ModList`.
   - **Fabric**: `UseBlockCallback`, `UseEntityCallback`, `FakePlayer` da Fabric API e `FabricLoader.isModLoaded`. O equivalente ao access transformer é um access widener.
5. Game tests nos dois loaders:
   - **NeoForge**: a suíte atual, com o source set `gametest`.
   - **Fabric**: `fabric-gametest-api-v1`, com os mesmos cenários.
   - Os helpers de cenário vão para um módulo de teste compartilhado, para os casos não serem duplicados.
6. Perfis de runtime por alvo e `libs/dev-mods/<minecraft>-<loader>/` para os jars do Advanced Stands e do Architectury de cada loader.
7. Tasks do VS Code por alvo: Build, Run Client e Run GameTests, para NeoForge e Fabric.

**Aceite**: dois alvos verdes (`neoforge-1.21.1` e `fabric-1.21.1`), com todos os testes das fases 0 e 1 passando nos dois, nos perfis `none` e `all`. `check_jar.py` confirma que cada jar não carrega classes de outro loader nem nenhum jar ou asset de terceiros.

---

## Fase 3: portar para 1.20.1 e estender o vanilla às 26.x

> **Status (2026-12-12): feita.** Os dez alvos existem, com vanilla, Advanced Stands nos quatro alvos onde ele tem release e Curios no Forge 1.20.1.
> - **Código comum entre alvos**: `shared/` não nomeia mais API que mudou entre versões; o que mudou fica atrás de `TargetSupport` (uma cópia por alvo, mesmas assinaturas). A integração do Advanced Stands foi para `shared/`. Os alvos 26.2 e 26.3 reaproveitam os fontes do 26.1.2 por `common_target` em `gradle.properties` e só guardam o que difere. `advanced_stands=false` tira a integração do alvo.
> - **26.x**: os GameTests viraram entradas de registro (`TEST_FUNCTION` mais `FunctionGameTestInstance` no NeoForge, métodos anotados no Fabric, com guarda contra divergência). Mudanças de API: `Identifier`, `KeyMapping.Category`, `ClientPacketDistributor`, `ValueOutput`/`ValueInput`, `EntityTypes` e `EntityInteract` (26.2), SDL no lugar de GLFW e `spawnAtLocation` (26.3).
> - **Sonda do Advanced Stands 1.20.1** (jar 2.0.0, caixa-preta, Forge e Fabric com resultado idêntico): o armor stand recebe cada peça no próprio slot clicando em qualquer altura, devolve a antiga se o slot estiver ocupado, recusa elytra e abóbora, e de mão vazia devolve só a peça da altura clicada (0,05, 0,5, 0,95 e 1,5). O tool stand aceita ferramenta (picareta) e recusa espada, arco e escudo. O weapon stand aceita espada e, ocupado, devolve a guardada sem pegar o item da mão. É o mesmo comportamento do 1.21.1, então o algoritmo foi reaproveitado.
> - **Curious Armor Stands 1.20-5.1.0 (jar real)**: o handler dele atende qualquer clique direito no armor stand e, no Forge, o `ordering` do `mods.toml` não garante que o nosso rode antes (mods são construídos em paralelo): 10 cenários falharam. A correção registra os nossos listeners no common setup e registra os dele de novo depois.

**3A. 1.20.1, com vanilla e Advanced Stands nos dois loaders**
- `targets/1.20.1/`, Java 17:
  - **Forge**: ForgeGradle, reobf e refmap se houver Mixin;
  - **Fabric**: Loom com `remapJar`.
  - Pins iniciais seguem os do `vertical-trapdoors`.
- Hooks Forge 1.20.1: `PlayerInteractEvent.RightClickBlock`, `EntityInteractSpecific`, `FakePlayerFactory` e `ModList`. A API de `InteractionResult` e de componentes de item de 1.20.1 entra nos pontos de diferença.
- Sondar o comportamento do Advanced Stands 2.0.0 em Forge e Fabric 1.20.1 antes de ligar a integração. Não dá para presumir que é igual ao do 1.21.1.
- Game tests: os mesmos cenários. Forge pelo GameTest server e Fabric pela `fabric-gametest-api`.

**3B. 26.1.2, 26.2 e 26.3, só vanilla, NeoForge e Fabric**
- Seis alvos novos, com Java 25 e wrappers por linha iguais aos do `vertical-trapdoors`. Não há integração com Advanced Stands nem com Curios.
- As mudanças de API das 26.x são isoladas no módulo do alvo:
  - persistência (`ValueOutput`);
  - `ResourceLocation` e identificadores;
  - assinaturas de interação.
- Rodar os testes vanilla em cada alvo.

**Aceite**: 10 alvos verdes no CI cumulativo. Os testes vanilla passam em todos, e os do Advanced Stands passam nos quatro alvos onde ele existe. As tasks do VS Code estão atualizadas para cada alvo.

---

## Fase 4: Curios no armor stand vanilla (1.21.1 NeoForge e 1.20.1 Forge)

> **Status (2026-12-12): feita para o 1.21.1 NeoForge e portada para o 1.20.1 Forge (validada com o jar real do Curious Armor Stands, ver fase 3); falta a validação em jogo.** A sondagem do Curious Armor Stands 8.0.1 (jar de 1.21.1) mostrou:
> - O mod é só dados e um handler de clique. `data/curious_armor_stands/curios/entities/slots.json` dá ao `minecraft:armor_stand` o tipo de slot `curio`, e o handler de `EntityInteractSpecific` equipa e retira curios **sem exigir shift**. O mod id é `curious_armor_stands` e o jar declara licença MIT.
> - Ele guarda o que o stand mostra nos **slots cosméticos** (`getCosmeticStacks`) do tipo `curio`, não nos normais. A troca é entre os stacks normais do jogador e os cosméticos do stand.
> - Os 7 slots extras (8 no total) vêm de um modificador permanente `curious_armor_stands:slots` (+7), aplicado só no primeiro clique normal. Como o shift + clique cancela o evento antes dele, a integração aplica o mesmo modificador (mesmo id) antes de trocar.
> - O stand só tem o tipo `curio`, que aceita um curio de qualquer tipo (o `getItemStackSlots` do item só precisa ser não vazio), e o jogador tem um tipo por categoria (head, ring, necklace...). Por isso a troca **não é por tipo de slot em comum** (o desenho original, que foi descartado depois do teste em jogo com um Artifacts no slot `head`, que nunca era tocado): o stand devolve tudo o que guarda e recebe os curios de todos os tipos do jogador, nos 8 slots, e o que veio do stand vai para um slot livre e válido do jogador (o `curio` genérico primeiro) ou, se não houver, para o inventário e, se estiver cheio, para o chão. O que sobra além dos 8 slots fica com o jogador.
> - Para o handler dele não pegar o shift + clique, o mod declara `ordering="BEFORE"` para `curious_armor_stands` e roda antes. Sem isso, 6 testes falham (mutação verificada).
>
> Desvios do desenho original:
> - O clique agora roda **todas** as integrações que aceitam o alvo, e `swapBlock` e `swapEntity` retornam um booleano. O som e a sincronização acontecem uma vez só no `ShiftSwapHandler`. É assim que armadura, mãos e curios trocam num clique, com uma entrega só.
> - O Curios tem de ser instalado com **NeoForge 21.1.265 ou mais novo** no runtime de dev (`neoforge_dev_version`); o mod continua declarando o mínimo 21.1.236.
> - **Duas ações, dois keybinds** (pedido depois do teste em jogo): `SwapAction.EQUIPMENT` (armadura e mãos, e o Advanced Stands) e `SwapAction.CURIOS`, as duas com SHIFT esquerdo por padrão e remapeáveis. O keybind de curios só é registrado quando a integração de Curios está instalada. O cliente lê as teclas direto do teclado (o mapa de teclas do vanilla guarda um bind por tecla, e esses dividem o shift com o agachar) e avisa o servidor, por um pacote opcional, a cada mudança. O servidor guarda o último estado por jogador; quem nunca avisou (cliente sem o mod) troca agachado, como antes. Verificado no NeoForge; o Fabric repassa o estado da tecla aos outros binds da mesma tecla e **não foi testado em jogo**.
> - O perfil de teste ganhou os valores `advancedstands`, `curios` (Curios + Curious Armor Stands), `curiosonly` e `all`. O Curios vem do Maven público (só a API para compilar); o jar do Curious Armor Stands fica em `libs/dev-mods/1.21.1-neoforge/`. O CI continua só com `none`.

**Escopo**
1. Sondar em runtime como o Curious Armor Stands registra os curios no `ArmorStand`:
   - quais tipos de slot e quantos (a página fala em 8);
   - se o inventário vem da API do Curios (`CuriosApi.getCuriosInventory`);
   - como ele se comporta com shift + clique.
2. `CuriosArmorStandIntegration`, só com a API do Curios:
   - Para cada identificador de slot presente **nos dois** (jogador e stand), troca as pilhas por índice.
   - Respeita `canEquip` e `canUnequip` do curio (por exemplo, maldições). Um curio que não pode sair ou entrar fica onde está.
   - Um tipo de slot que só um dos lados tem não é tocado.
   - Os curios recebidos que não couberem vão para o inventário e, se não houver espaço, são dropados.
3. **Shift + clique troca armadura, mãos e todos os curios de uma vez**, num único clique e numa única entrega de itens.
4. Diferenças de API por alvo:
   - 1.21.1 usa `Optional`, 1.20.1 usa `LazyOptional`;
   - os pacotes da API mudam entre as linhas.
   - Cada alvo tem sua classe. `shared/` não importa nada do Curios.
5. Perfis `curios` e `all` nesses dois alvos.

**Game tests**: troca completa de curios; slot só de um lado é ignorado; `canUnequip` bloqueia; troca combinada armadura + curios; sem o Curious Armor Stands (só o Curios), nada acontece com curios; sem o Curios, o mod sobe normalmente.

**Aceite**: os dois alvos verdes nos perfis `none`, `curios` e `all`. Os outros 8 alvos continuam verdes e não carregam nada do Curios.

---

## Gates em todas as fases

- **Build e testes**: `build` limpo e GameTests do alvo nos perfis aplicáveis, com o CI cumulativo verde. Um teste novo só conta depois que uma mutação (desligar o handler) prova que ele falha.
- **Jar de produção**: `check_jar.py` confere identidade, loader, Java, metadata, dependências opcionais e a ausência de classes, assets ou jars de terceiros.
- **Tasks do VS Code**: cada alvo novo ganha Build, Run Client e Run GameTests.
- **Validação em jogo**: feita por você, com o jar de cada alvo.
- **Docs**: README atualizado na fase 2 (novo nome) e nas fases 3 e 4 (matriz e Curios). Sem página no `mod-docs`.

## Riscos

| Risco | Mitigação |
|---|---|
| O Advanced Stands 2.0.0 ou a versão Fabric muda o comportamento do clique | Sondagem black-box por alvo antes de ligar a integração. A integração fica desligada no alvo enquanto a sondagem não passar. |
| `shared/` em Java 17 limita a API usada nas versões novas | O que diverge fica no módulo do alvo, como no `vertical-trapdoors`. |
| O Curious Armor Stands usa tipos de slot próprios | A troca é por identificador comum aos dois lados, não por posição. |
| Mods de claim bloqueiam o `FakePlayer` | O evento não reage a cancelamentos e o proxy só age depois das checagens do jogador real. |
| Matriz de 10 alvos pesa no CI | Perfis `none` e `all` por alvo, e não a combinação de todos os perfis. |
