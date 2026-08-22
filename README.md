# Estoque Spring Boot Query

API REST para gerenciamento de estoque, materiais, categorias e movimentações de entrada e saída. O projeto usa Spring Boot, Spring Data JPA e MySQL, incluindo consultas agregadas para apoiar o acompanhamento financeiro e operacional do estoque.

## Funcionalidades

- cadastrar, listar, consultar, atualizar e excluir categorias;
- cadastrar, listar, consultar, atualizar e excluir materiais;
- cadastrar, listar, consultar, atualizar e excluir movimentações;
- cadastrar, listar, consultar, atualizar e excluir tipos de movimentação;
- registrar entradas de materiais com atualização automática da quantidade;
- listar saídas em ordem decrescente de data;
- consultar movimentações consolidadas por período;
- identificar materiais com nível mínimo ou máximo;
- listar materiais com maior volume de saída.

## Modelo de dados

```text
Categoria 1 ──── N Material 1 ──── N Movimentacao N ──── 1 TipoMovimentacao
```

### Categoria

- `idcategoria`;
- `nome_cat`.

### Material

- `idmaterial`;
- `nome`;
- `descricao`;
- `unidadeMedida`;
- `valor_unit`;
- `quantidade`;
- `categoria`.

### Movimentação

- `idmovimentacao`;
- `dtmovimentacao`;
- `quantidade`;
- `material`;
- `tipoMovimentacao`.

### Tipo de movimentação

- `idtipo`;
- `descricao`, normalmente `Entrada` ou `Saida`.

## Regras de estoque

- o valor unitário deve ser positivo;
- a quantidade do material não pode ser negativa;
- a categoria é obrigatória;
- o limite máximo considerado é 100 unidades;
- uma entrada que ultrapasse 100 unidades é rejeitada;
- materiais com quantidade entre 1 e 20 são classificados como `MINIMO`;
- materiais com quantidade maior ou igual a 100 são classificados como `MAXIMO`;
- os demais materiais são classificados como `NORMAL`.

## Tecnologias

- Java 25;
- Spring Boot 4.1.0;
- Spring Web MVC;
- Spring Data JPA;
- Jakarta Bean Validation;
- MySQL;
- Maven Wrapper;
- JUnit e Spring Boot Test.

## Estrutura do projeto

```text
estoqueSpringBootQuerry/
├── pom.xml
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/example/estoque/
    │   │   ├── EstoqueApplication.java
    │   │   ├── controllers/
    │   │   │   ├── CategoriaController.java
    │   │   │   ├── MaterialController.java
    │   │   │   ├── MovimentacaoController.java
    │   │   │   └── TipoMovimentacaoController.java
    │   │   ├── DTO/EntradaDTO.java
    │   │   ├── entities/
    │   │   └── repositories/
    │   └── resources/application.properties
    └── test/
        └── java/com/example/estoque/
            └── EstoqueApplicationTests.java
```

## Requisitos

- JDK 25;
- MySQL Server em execução;
- banco de dados `estoque`;
- Maven Wrapper ou Maven instalado;
- IDE com suporte a Spring Boot.

## Configuração do banco

A configuração atual usa:

```text
URL: jdbc:mysql://localhost:3306/estoque
Usuário: root
Senha: root
Porta da aplicação: 8081
```

O Hibernate está configurado com `ddl-auto=update`, podendo atualizar as tabelas a partir das entidades. Em produção, prefira migrations versionadas e não mantenha credenciais no arquivo de configuração.

## Como executar

Na raiz do projeto:

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux ou macOS

```bash
./mvnw spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8081
```

Também é possível executar `EstoqueApplication` diretamente pela IDE.

## Endpoints CRUD

Todos os recursos possuem `GET /`, `GET /{id}`, `POST /`, `PUT /{id}` e `DELETE /{id}`.

| Recurso               | Rota base       |
| --------------------- | --------------- |
| Categorias            | `/categoria`    |
| Materiais             | `/material`     |
| Movimentações         | `/movimentacao` |
| Tipos de movimentação | `/tipo`         |

Exemplo de categoria:

```json
{
  "nome_cat": "Material de escritório"
}
```

Exemplo de material:

```json
{
  "nome": "Caneta azul",
  "descricao": "Caneta esferográfica",
  "unidadeMedida": "unidade",
  "valor_unit": 2.5,
  "quantidade": 40,
  "categoria": {
    "idcategoria": 1
  }
}
```

Exemplo de tipo:

```json
{
  "descricao": "Entrada"
}
```

## Endpoints de consultas

### Valor total por categoria

```http
GET /material/porCat
```

Calcula `quantidade × valor_unit` e agrupa o resultado pelo nome da categoria.

### Limites do estoque

```http
GET /material/limite
```

Retorna nome, quantidade, percentual do limite de 100 unidades e status do material.

### Registrar entrada

```http
POST /movimentacao/entrada
Content-Type: application/json
```

Corpo:

```json
{
  "idMaterial": 1,
  "quantidade": 10
}
```

A operação localiza o material, valida o limite máximo, atualiza a quantidade e cria uma movimentação do tipo `Entrada` com a data atual.

### Listar saídas

```http
GET /movimentacao/saida
```

Retorna apenas movimentações cujo tipo possui descrição `Saida`, ordenadas da mais recente para a mais antiga.

### Consolidar movimentações por período

```http
GET /movimentacao/periodo?inicio=2026-01-01T00:00:00&fim=2026-12-31T23:59:59
```

Para cada material, a consulta retorna:

1. nome do material;
2. unidade de medida;
3. total de entradas;
4. total de saídas;
5. saldo no período;
6. valor financeiro das entradas;
7. valor financeiro das saídas.

### Maiores saídas por período

```http
GET /movimentacao/maior-saida?inicio=2026-01-01T00:00:00&fim=2026-12-31T23:59:59
```

Retorna, em ordem decrescente de quantidade, o nome do material, o total de saída e o valor financeiro das saídas.

## Testes

Execute os testes do projeto:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

O teste atual verifica se o contexto do Spring Boot é carregado.

## Observações

- A API não possui autenticação ou autorização.
- A criação de movimentação comum salva o registro, mas o endpoint genérico não atualiza automaticamente o estoque; a regra de atualização está implementada em `/movimentacao/entrada`.
- As consultas de saída dependem da descrição exatamente igual a `Saida`.
- O campo `descricao` do tipo de movimentação diferencia entrada e saída por texto.
- Os endpoints retornam entidades JPA diretamente em várias operações; DTOs podem ser usados para controlar melhor o contrato da API.
- O tratamento de erros ainda usa exceções genéricas em alguns controllers.

## Objetivo

Praticar construção de APIs REST com Spring Boot, relacionamentos JPA, validação de entidades, consultas JPQL agregadas e regras de controle de estoque.
