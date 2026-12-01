# Evidências — Refatoração 2: `EditorMenuBar.AnalyzeGraph`

## Antes vs Depois

| Métrica | Antes (`5bfeb73e5`) | Depois |
|---|---|---|
| CCN de `AnalyzeGraph.actionPerformed` | **49** ([01](01-antes-inventario-e-metricas.txt)) | **2** (`executeAnalysis` = 2, `presentResult` = 2; [03](03-depois-inventario-e-metricas.txt)) |
| Cadeia `if / else if` sobre `AnalyzeType` | 21 ramos em um método de 327 linhas ([01](01-antes-inventario-e-metricas.txt)) | **0** — despacho via `EnumMap<AnalyzeType, GraphAnalysisStrategy>` (`GraphAnalysisStrategies`) |
| Técnicas aplicadas | Método monolítico acoplando evento, cálculo e `System.out` | Replace Conditional with Polymorphism + Strategy Map + Extract Function |
| Tamanho da classe `AnalyzeGraph` | 351 linhas | 56 linhas em `EditorMenuBar.java` + `GraphAnalysisStrategy.java` (21) + `GraphAnalysisStrategies.java` (520) ([03](03-depois-inventario-e-metricas.txt)) |
| Paridade dos 21 casos de `AnalyzeType` | Linha de base registrada ([02](02-antes-saida-21-casos.log)) | **100% idêntica** — `diff -u` sem diferenças, mesmo SHA-256 ([04](04-depois-saida-21-casos.log), [05](05-depois-diff-antes-vs-depois.txt)) |
| Compilação de `examples/` (`--release 17`) | Compila com `javac` | `javac_exit_code=0` no JDK 21 ([03](03-depois-inventario-e-metricas.txt)) |
| Suíte `mvn test` no JDK 21 | Falhava em `mxResourcesTest` com locale `pt_BR` | **77/77 testes passando (`BUILD SUCCESS`)** em `en_US` e `pt_BR` ([06](06-depois-mvn-test-jdk21.log)) |

## Arquivos

| Arquivo | Conteúdo |
|---|---|
| `01-antes-inventario-e-metricas.txt` | Inventário do commit `5bfeb73e5`: contagem de linhas, os 21 valores de `AnalyzeType` e os 48 desvios que geram CCN = 49 em `actionPerformed` |
| `02-antes-saida-21-casos.log` | Saída capturada antes da refatoração para todos os 21 casos de `AnalyzeType` (incluindo erros `StructuralException`, mutações de grafo e caminho intermediário no Floyd-Roy-Warshall) |
| `03-depois-inventario-e-metricas.txt` | Inventário após a refatoração (`git diff --stat`, contagem de linhas/desvios e compilação dos exemplos com `javac --release 17`) |
| `04-depois-saida-21-casos.log` | Saída capturada após a refatoração usando exatamente o mesmo harness de caracterização |
| `05-depois-diff-antes-vs-depois.txt` | Verificação `sha256sum` + `diff -u` entre `02-antes-saida-21-casos.log` e `04-depois-saida-21-casos.log` (`diff_exit_code=0`) |
| `06-depois-mvn-test-jdk21.log` | Execução completa de `mvn -B -o test` no JDK 21 tanto no locale padrão quanto simulando `pt_BR` (`77/77`, `BUILD SUCCESS`) |

## Achados durante a coleta

1. **Responsabilidade de UI em `AnalyzeGraph`**: diferentemente da classe vizinha `EditorMenuBar.InsertGraph` (que abre `GraphConfigDialog`), `AnalyzeGraph` não abre diálogos Swing — a mistura original era entre despacho de `ActionEvent`, lógica/mutação de grafos e apresentação direta em `System.out`. A extração de `GraphAnalysisStrategy` + `executeAnalysis` + `presentResult` isola o cálculo da camada de saída.
2. **Falha dependente de locale em `mxResourcesTest`**: ao rodar `mvn test` em ambiente `pt_BR`, `mxResourcesTest.mxResourcesResolveChaveDoBundlePadrao` falhava porque `ResourceBundle.getBundle(..., Locale.ENGLISH)` não encontra `graph_en.properties` e faz fallback para o locale padrão do SO (`graph_pt.properties`) antes de alcançar `graph.properties`. A troca para `Locale.ROOT` em `mxResourcesTest.java` garante o teste do bundle raiz em qualquer locale.
