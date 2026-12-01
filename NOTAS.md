## JGraphX 4.3.0

Primeiro release do fork, com base em `jgraph/jgraphx` `v4.2.2`. O foco é manutenção: build moderno, testes e refatorações.

### Requisitos
- **Java 17 ou superior** (antes era Java 1.5).

### Build e testes
- Build só com Maven; `build.xml` (Ant), Travis e `lib/jgraphx.jar` foram removidos.
- Fontes no layout padrão: `src/main/java`, `src/main/resources`, `src/test/java`.
- CI no GitHub Actions com JDK 17 e 21.
- Testes com JUnit 5: de 0 para 80, incluindo testes de caracterização (golden files) do `mxSvgCanvas`.
- Corrigido o jar que saía sem ícones e traduções (`NullPointerException` em `mxGraphComponent`).

### Refatorações
- **`mxSvgCanvas`:** `drawShape` dividido em um método por forma.
- **Análise de grafos (exemplo `GraphEditor`):** algoritmos tirados de `EditorMenuBar` para `GraphAnalysisStrategy`.
- **`mxEdgeStyle.OrthConnector`:** refatorado e coberto por `mxEdgeStyleOrthConnectorTest`.
- **Coleções legadas:** `Hashtable` trocado por `HashMap`/`Map` em 34 arquivos. Os registros globais passaram a usar `ConcurrentHashMap`.
- **`Class.newInstance()`** (depreciado) trocado por `getDeclaredConstructor().newInstance()`.

### Segurança
- O codec XML só carrega classes de pacotes registrados com `mxCodecRegistry.addPackage` ou liberadas com `mxCodecRegistry.addAllowedClass`. Antes, qualquer nome de classe vindo do XML era carregado e instanciado.

### Mudanças incompatíveis
- Métodos públicos agora recebem ou retornam `Map` em vez de `Hashtable`:
  - `mxGraphView.getStates`/`setStates`
  - `mxGraph.validateCell`
  - em `mxGraphComponent`: `updateComponents`, `updateCellOverlays`, `removeAllComponents`, `removeAllOverlays`, `validateGraph`
- XML com classes fora dos pacotes padrão (`com.mxgraph`, `com.mxgraph.util`, `com.mxgraph.model`, `com.mxgraph.view`, `java.lang`, `java.util`) não vira mais objeto. Para continuar decodificando, registre o pacote com `addPackage` ou a classe com `addAllowedClass`.
- A ordem de iteração dos mapas mudou, por exemplo a ordem dos estilos no XML do `mxStylesheetCodec`.

### Arquivos
- `jgraphx-4.3.0.jar`: biblioteca.
- `jgraphx-4.3.0-sources.jar`: código-fonte.

Evidências de cada refatoração estão em [`evidences/`](https://github.com/rphmauriciodev/jgraphx/tree/fb2720eee/evidences).

### Contribuidores
@rphmauriciodev, @vicenteandrades, @RomualdoJunior7, @Ebertdev, @Eber-devmaster
