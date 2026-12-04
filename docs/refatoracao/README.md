# Log de refatoração

## 1. Busca de livros na Open Library (etapa 2)

- **Antes:** [`antes/OpenLibraryService.java`](antes/OpenLibraryService.java), cópia do commit `e4e5194`. O método `buscarLivros` vai da linha 58 à 157.
- **Depois:** `service/OpenLibraryService.java`, `service/busca/*` e `config/OpenLibraryConfig.java`.
- **Rede de segurança:** os 23 testes de `OpenLibraryServiceTest` foram escritos antes da mudança. Depois dela, só o `setUp` mudou (deixou de usar reflexão e passou a injetar pelo construtor). Nenhuma verificação mudou.

### Code smells encontrados

| Smell (Fowler) | Onde, no arquivo antigo | Evidência |
|---|---|---|
| Long Method | `buscarLivros` | 54 LOC, complexidade ciclomática 23 (CK) |
| Large Class / Divergent Change | `OpenLibraryService` | Uma classe muda por 5 motivos: validação, tradução das tags, cache, cliente HTTP, conversão do JSON. TCC = 0,0 |
| Switch Statements (condicional por tipo) | linhas 71, 90, 100 e 106 | `tipoBusca.equals(...)` em 4 pontos. Um tipo novo obrigaria a mexer nos 4 |
| Primitive Obsession | parâmetro `tipo` | `"titulo"` e `"tag"` como strings soltas pelo método |
| Magic Number | linha 106 | `? 10 : 20` |
| Duplicated Code | blocos `catch` | `"Não foi possível consultar o Open Library"` repetido |
| Dois mapas paralelos | `cache` e `cacheSalvoEm` | Os dois precisam ser atualizados juntos, em sincronia |
| Dependência criada no construtor | `new RestTemplate(...)` | Impede substituir o HTTP em teste (os testes precisaram de reflexão) |

### Técnicas aplicadas

| Técnica (Fowler) | Resultado |
|---|---|
| Replace Conditional with Polymorphism | `EstrategiaBusca` → `BuscaPorTitulo` / `BuscaPorTag` (Strategy) |
| Replace Constructor with Factory | `EstrategiaBuscaFactory.criar(tipo)` (Factory) |
| Extract Interface | `CatalogoLivros` |
| Extract Class | `OpenLibraryCatalogo` (HTTP + conversão) e `CatalogoLivrosCacheProxy` (cache, Proxy) |
| Move Field | `TRADUCOES_TAGS` → `BuscaPorTag`; configuração do `RestTemplate` → `OpenLibraryConfig` |
| Extract Method | `montarUri`, `consultar`, `temTitulo`, `autores`, `capa`, `isbns`, `estaValida` |
| Replace Magic Number with Symbolic Constant | limites 10/20 viraram `limite()` de cada estratégia |
| Extract Constant | `FALHA_NA_CONSULTA` |
| Combinar os mapas paralelos em um record | `Map<String, Entrada>` com `record Entrada(livros, salvaEm)` |
| Injeção de dependência (DIP) | `RestTemplate`, `Clock` e `CatalogoLivros` chegam pelo construtor |

### Comportamento novo que passou a ser testável

Com o `Clock` injetado, `CatalogoLivrosCacheProxyTest` verifica a expiração do cache após 10 minutos. Antes não havia como testar isso sem esperar 10 minutos de verdade.

### Métricas

Ver `docs/metricas/`. Os números de depois são medidos na etapa 5.
