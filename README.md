# API Perdidos e Achados — Componente 2 (Equipa 13)

Serviço web REST em Java 21 e Spring Boot para gerir objetos perdidos e achados, com base de dados MySQL.

**Membros:** Rodrigo Silva Nrº 51504; Beatriz  Antunes 51301

## Requisitos
- Java 21
- Maven
- MySQL a correr em `localhost:3306`
- Postman

## Como configurar
1. Criar a base de dados no MySQL

2. Copiar `src/main/resources/application.properties.example` para `src/main/resources/application.properties` e trocar `****` pela password do MySQL.

## Como executar
Executar a classe `PerdidosAchadosLp13Application` no Eclipse (*Run As → Java Application*) ou correr `mvn spring-boot:run`.
A API fica em `http://localhost:8080`.

## Como testar
Importar no Postman o ficheiro `LP2627_C2_Perdidos_Achados.postman_collection.json` e correr a coleção inteira (*Run collection*).

Documentação OpenAPI (Swagger): http://localhost:8080/swagger-ui.html

Endpoints
Clientes: /api/clientes
Funcionários: /api/funcionarios
Espaços: /api/espacos
Registos de acesso: /api/registos
Objetos: /api/objetos
Mensagens: /api/mensagens

A lista completa de operações está no Swagger.
