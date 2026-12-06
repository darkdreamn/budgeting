# Budgeting API - Assistente Financeiro com Spring Boot e Spring AI

API REST de controle de orçamento financeiro integrada a um modelo de linguagem 
local via **Spring AI** e **Ollama**. A aplicação interpreta comandos em linguagem 
natural para registrar despesas/receitas e consultar transações armazenadas 
em banco de dados, conectando a IA a funções reais da aplicação por meio 
de **Tool Calling**.

---
## O que o projeto faz

* **Interpretação de comandos em linguagem natural:** recebe frases enviadas pelo 
cliente (ex.: *"Paguei 42.80 na padaria"* ou *"Quanto gastei com padaria?"*) 
via endpoint REST.

* **Acionamento de funções reais (`@Tool`):** utiliza o `ChatClient` do Spring AI 
para decidir quando cadastrar uma nova transação, listar o histórico ou pesquisar 
gastos por termo/categoria.

* **Validação e proteção contra entradas inválidas:** bloqueia comandos vazios ou 
compostos apenas por pontuação antes de acionar o modelo e valida valores 
numéricos antes de persistir no banco.

* **Persistência de dados:** salva e consulta transações (`Transaction`) em banco 
H2 utilizando Spring Data JPA.

---
## Tecnologias utilizadas

* **Java 21**
* **Spring Boot 4.1.0** (Web MVC, Spring Data JPA, DevTools)
* **Spring AI 2.0.0** (`ChatClient` e Tool Calling)
* **Ollama** (modelo local `llama3.2`)
* **Banco de dados H2** (em memória, com console web habilitado `localhost:8080/h2-console`)
* **Lombok** e **Maven**

---
## Melhoria implementada

* **Separação entre cadastro e consulta:** criação das ferramentas
`registerTransaction`, `listTransactions` e `searchTransactions`, evitando que perguntas de consulta gerem registros indevidos no banco.

* **Regras de comportamento e validações:** inclusão de instruções explícitas 
no `defaultSystem` (sem exemplos numéricos que induzam alucinações), 
filtro por expressão regular no `BudgetingService` para entradas sem texto/números 
e validação de valores positivos (`BigDecimal`) antes de salvar no H2.

* **Organização de pacotes:** divisão clara de responsabilidades entre 
`controller`, `service`, `tool`, `model` e `repository`.

---
## Como executar a aplicação

### Pré-requisitos
* **Java 21** instalado
* **Maven** (ou wrapper `./mvnw`)
* **Ollama** instalado e em execução local

### Passo a passo

1. **Inicie o Ollama e baixe o modelo configurado:**
   ```bash
   ollama run llama3.2

2. **Execute a aplicação Spring Boot**

### Para testar o fluxo principal
1. **Registrar uma transação via comando em texto**
* Requisição: `POST http://localhost:8080/api/budget/command`
* Body (raw > Text): paguei 30.80 na padaria
* Resultado esperado: a IA aciona a ferramenta `registerTransaction`, 
salva o registro no H2 e confirma o cadastro na resposta.

2. Consultar gastos
* Requisição: `POST http://localhost:8080/api/budget/command`
* Body (raw > Text): Consultar valor da padaria
* Resultado esperado: a IA aciona `searchTransactions` e retorna a quantidade 
de transações encontradas e o valor total somado, sem criar um novo registro.

3. Testar validação de entrada inválida
* Requisição: `POST http://localhost:8080/api/budget/command`
* Body (raw > Text): ?
* Resultado esperado: a API retorna uma orientação pedindo um comando válido, 
sem acionar ferramentas nem gravar dados no banco.

4. Listar todas as transações persistidas
* Requisição: `GET http://localhost:8080/api/budget/transactions`
* Resultado esperado: retorna um JSON com todas as transações registradas na tabela `tb_transaction`.

--- 
## O que aprendi durante o desafio

* Como configurar o Spring AI com modelos locais via Ollama `(application.yaml)` e ajustar parâmetros como temperatura e prompt de sistema.

* A diferença prática entre extrair texto manualmente do LLM e usar Tool Calling `(@Tool)` para conectar a IA a métodos Java tipados e seguros.

* Como modelos locais menores podem copiar números de exemplos do prompt ou tentar forçar chamadas de ferramentas quando recebem 
entradas ambíguas — e como mitigar isso combinando engenharia de prompt, expressões regulares e validações no código Java.

* Como estruturar uma API Spring Boot mantendo separação clara entre camada HTTP, orquestração de IA, ferramentas de negócio e persistência.

---
## Próximos passos (evoluções futuras)

* Adicionar transcrição de áudio (Speech-to-Text) e síntese de voz (Text-to-Speech) nos endpoints.
* Implementar testes automatizados de integração com RestAssured e MockMvc.
