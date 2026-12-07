# Catálogo de Produtos

API REST para cadastrar, consultar, atualizar e excluir produtos de um catálogo.
Cada produto possui identificador, nome, categoria e preço.

## Tecnologias

- Java 21
- Spring Boot (Spring Web, Spring Data JPA, Bean Validation)
- PostgreSQL
- MapStruct
- Swagger UI
- Maven

## Pré-requisitos

- JDK 21 ou superior
- PostgreSQL em execução na máquina

## Configuração do banco de dados

1. Crie o banco:

   ```sql
   CREATE DATABASE catalogo_produtos;
   ```

2. Informe usuário e senha por variáveis de ambiente (se não forem definidas,
   a aplicação usa `postgres` / `postgres`):

   Linux/macOS:

   ```bash
   export DB_USER=seu_usuario
   export DB_PASSWORD=sua_senha
   ```

   Windows (PowerShell):

   ```powershell
   $env:DB_USER="seu_usuario"
   $env:DB_PASSWORD="sua_senha"
   ```

A URL de conexão está em `src/main/resources/application.properties`
(`jdbc:postgresql://localhost:5432/catalogo_produtos`). A tabela `produtos`
é criada automaticamente pelo Hibernate na primeira execução.

## Como executar

```bash
git clone https://github.com/caldas17/catalogo-produtos.git
cd catalogo-produtos
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

## Documentação e testes manuais (Swagger UI)

Com a aplicação em execução, acesse:

http://localhost:8080/swagger-ui/index.html

Pelo Swagger UI é possível chamar todos os endpoints, com exemplos
pré-preenchidos. O documento OpenAPI em JSON fica em `/v3/api-docs`.

## Funcionalidades

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| POST | `/produtos` | Cadastra um produto | 201, 400 |
| GET | `/produtos` | Lista com filtro, paginação e ordenação | 200, 400 |
| GET | `/produtos/{id}` | Consulta um produto | 200, 400, 404 |
| PUT | `/produtos/{id}` | Atualiza um produto | 200, 400, 404 |
| DELETE | `/produtos/{id}` | Exclui um produto | 204, 400, 404 |

### Regras de negócio

- Nome e categoria são obrigatórios.
- Preço maior que zero, com até 2 casas decimais.
- A listagem aceita:
    - `categoria`: filtro sem diferenciar maiúsculas de minúsculas;
    - `page` (começa em 0) e `size` (padrão 10, máximo 50);
    - `sort`: apenas `nome` ou `preco`, no formato `campo,direção`
      (ex.: `sort=preco,desc`). Outros campos retornam 400.
- Uma categoria sem produtos retorna 200 com a lista vazia.

### Exemplos

Cadastro (`POST /produtos`):

```json
{
  "nome": "Teclado mecânico",
  "categoria": "Periféricos",
  "preco": 249.90
}
```

Listagem (`GET /produtos?categoria=Periféricos&page=0&size=5&sort=preco,desc`):

```json
{
  "content": [
    { "id": 1, "nome": "Teclado mecânico", "categoria": "Periféricos", "preco": 249.90 }
  ],
  "page": { "size": 5, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```

Erro (formato padrão para todos os casos):

```json
{
  "timestamp": "2026-12-06T21:30:00.000Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos são inválidos",
  "campos": [
    { "campo": "preco", "mensagem": "O preço deve ser maior que zero" }
  ]
}
```

## Arquitetura

Aplicação em camadas:

```
Controller -> Service -> Repository -> PostgreSQL
```

- **Controller**: recebe as requisições, valida a entrada e devolve a resposta HTTP.
- **Service**: aplica as regras de negócio e coordena as operações.
- **Repository**: consulta e grava os dados (Spring Data JPA).

Estrutura de pacotes (`br.com.devforce.catalogo`):

```
controller   endpoints REST
service      regras de negócio
repository   acesso a dados
entity       entidade JPA (Produto)
dto          records de entrada e saída
mapper       conversão entre entidade e DTO (MapStruct)
exception    exceções e tratamento global de erros
config       configurações
```

## Decisões técnicas

- **DTOs com `record`**: imutáveis e concisos. A entidade JPA nunca é exposta nas respostas.
- **MapStruct**: gera o código de conversão na compilação, sem reflection.
- **Bean Validation** nos DTOs de entrada, com mensagens em português.
- **`@RestControllerAdvice`**: tratamento centralizado de exceções com corpo de erro padronizado.
- **`BigDecimal`** para o preço.
- **Filtro, ordenação e paginação executados no banco** via `Pageable`, retornando `Page<ProdutoResponse>`.
- Tamanho máximo de página (10) e lista de campos permitidos para ordenação.

## Testes

Os testes são manuais, pelo Swagger UI: cadastro válido e inválido, consulta
de id existente, inexistente e malformado, listagem com filtro, paginação e
ordenação, atualização e exclusão.