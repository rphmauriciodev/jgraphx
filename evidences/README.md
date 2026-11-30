# Evidências — Refatoração 1: Migração do build (manutenção adaptativa)

## Antes vs Depois

| Métrica | Antes (`832e3b179`) | Depois |
|---|---|---|
| `mvn test` em JDK atual | **BUILD FAILURE**: `Source option 5 is no longer supported` ([01](01-antes-mvn-test-jdk25.log)) | **BUILD SUCCESS** no JDK 17 e 21 (CI, [04](04-ci-github-actions-resumo.txt), [05](05-ci-github-actions-log.log)) e no JDK 25 local ([03](03-depois-mvn-package-jdk25.log)) |
| Versão Java alvo | 1.5 | 17 (`maven.compiler.release`; bytecode major 61, [06](06-depois-jar-manifest-recursos.txt)) |
| Sistemas de build | 2 (Ant `build.xml` + Maven `pom.xml`) ([02](02-antes-inventario.txt)) | 1 (Maven) |
| Binário versionado | `lib/jgraphx.jar` (603 KB) | nenhum (`target/` no `.gitignore`) |
| CI | Travis `ant all` (travis-ci.org desativado em 2021) | GitHub Actions, matriz JDK 17/21 |
| Nº de testes | 0 | 34 no CI (commit `82fb86b`) → 40 na árvore atual |
| Layout de fontes | `src/` misturando `.java` e recursos | `src/main/java`, `src/main/resources`, `src/test/java` |
| Javadoc | `ant doc` | `mvn javadoc:javadoc` → `target/reports/apidocs` |
| Exemplos (`ant editor`) | via Ant | comandos no README; `GraphEditor` abre ([07](07-depois-grapheditor.png)) |

## Arquivos

| Arquivo | Conteúdo |
|---|---|
| `01-antes-mvn-test-jdk25.log` | `mvn -B test` no commit original. Rodado no JDK 25 local; o erro é o mesmo no 17/21, pois `-source 5` foi removido no JDK 9 |
| `02-antes-inventario.txt` | `pom.xml` com 1.5, `build.xml`, `.travis.yml`, `lib/jgraphx.jar`, 0 arquivos de teste |
| `03-depois-mvn-package-jdk25.log` | `mvn -B clean package javadoc:javadoc` na árvore atual: 40 testes, BUILD SUCCESS |
| `04-ci-github-actions-resumo.txt` | `gh run view 46338749855`: jobs JDK 17 e JDK 21 verdes |
| `05-ci-github-actions-log.log` | Trechos do log do CI: `java-version`, `Tests run: 34`, `BUILD SUCCESS` por JDK |
| `06-depois-jar-manifest-recursos.txt` | Manifest do jar, bytecode Java 17 e recursos (ícones, traduções) empacotados |
| `07-depois-grapheditor.png` | Exemplo `GraphEditor` rodando com o jar gerado pelo Maven |

## Achado durante a coleta

No commit `82fb86b` os 14 recursos da biblioteca (4 `.gif` e 10 `.properties`) estavam em
`src/main/java`. O Maven não empacota arquivos que não sejam `.java` dessa pasta, então o jar saía sem ícones e
sem traduções, e o `GraphEditor` falhava com `NullPointerException` em `mxGraphComponent.<clinit>`. Os testes
passavam porque nenhum carregava recursos. Correção: mover os arquivos para `src/main/resources` e adicionar
`mxResourcesTest` (6 casos), que agora trava essa regressão.
