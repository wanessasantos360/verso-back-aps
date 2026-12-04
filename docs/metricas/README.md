# Métricas

Ferramentas: [CK 0.7.0](https://github.com/mauricioaniche/ck) para acoplamento, coesão e complexidade; JaCoCo 0.8.16 para cobertura.

## Como reproduzir

Na raiz do projeto, com o jar do CK baixado do Maven Central (`com.github.mauricioaniche:ck:0.7.0`, classificador `jar-with-dependencies`):

```powershell
java -jar ck-0.7.0-jar-with-dependencies.jar src/main/java false 0 false docs/metricas/<antes|depois>/
.\mvnw.cmd test   # relatório de cobertura em target/site/jacoco/index.html
```

Colunas usadas do CK: `cbo` (acoplamento), `lcom*` e `tcc` (coesão), `wmc` (soma da complexidade ciclomática da classe; na tabela de métodos é a complexidade do método).

## Linha de base (antes da refatoração), 04/12/2026

### Complexidade ciclomática

| | Valor |
|---|---|
| Média por método (100 métodos) | 1,44 |
| Máxima | 23 (`OpenLibraryService.buscarLivros`) |

Métodos com CC ≥ 3:

| Classe | Método | CC | LOC |
|---|---|---|---|
| OpenLibraryService | buscarLivros | 23 | 54 |
| OpenLibraryService | converterLivro | 7 | 9 |
| PerfilService | preencherDados | 7 | 14 |
| ComentarioService | idDoLivro | 3 | 6 |
| UsuarioService | atualizar | 3 | 8 |

### Acoplamento e complexidade por camada

| Camada | Classes | CBO médio | WMC médio |
|---|---|---|---|
| controller | 6 | 11,83 | 6,83 |
| service | 6 | 7,83 | 14,83 |
| model | 5 | 11,00 | 0,20 |
| repository | 5 | 1,60 | 1,00 |
| dto | 12 | 3,75 | 0,33 |

O CBO dos models fica alto porque o CK conta as anotações JPA e Lombok como dependências.

### OpenLibraryService

| CBO | RFC | WMC | LCOM* | TCC | LOC |
|---|---|---|---|---|---|
| 8 | 48 | 31 | 0,62 | 0,0 | 83 |

### Cobertura (JaCoCo)

| Instruções | Ramos |
|---|---|
| 13,3% | 0% |

A cobertura vem toda de `DemoApplicationTests`, que só sobe o contexto da aplicação.
