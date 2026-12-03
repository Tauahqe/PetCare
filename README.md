# PetCare – Sistema de Gerenciamento de Clínica Veterinária

Aplicação de terminal em Java para gerenciar uma clínica veterinária: tutores, animais e consultas. Os dados ficam em um banco MySQL, e o endereço do tutor é preenchido automaticamente a partir do CEP, usando a API pública ViaCEP.

Projeto acadêmico da disciplina de Programação Orientada a Objetos.

**Autor:** Tauã Henrique Araujo De França

## Funcionalidades

- **Tutores:** cadastrar, listar, buscar por ID, atualizar e excluir
- **Animais:** cadastrar, listar todos, listar por tutor, buscar por ID, atualizar e excluir
- **Consultas:** registrar, listar todas e listar por animal
- **Endereço automático:** o usuário digita o CEP e o sistema preenche logradouro, bairro, cidade e UF. Se o CEP não existir ou a API falhar, o endereço pode ser digitado manualmente
- **Validações:**
  - campos obrigatórios
  - CPF com dígitos verificadores
  - e-mail em formato válido
  - telefone com 10 ou 11 dígitos
  - CEP com 8 dígitos
  - peso maior que zero
  - data de nascimento não futura
  - valor da consulta não negativo
- **Tratamento de erros:** uma entrada errada não encerra o programa; ele mostra a mensagem e pede o dado de novo

## Telas do sistema

Telas geradas a partir de uma execução do programa, com dados fictícios. Em verde, o que o usuário digitou.

### Cadastro de tutor

O CPF inválido é recusado, e o endereço é preenchido pela ViaCEP a partir do CEP.

![Terminal com o cadastro de um tutor: o CPF inválido é recusado e o endereço vem da ViaCEP](docs/tela-tutor.svg)

### Cadastro de animal

![Terminal com o cadastro de um animal: a data inexistente é recusada](docs/tela-animal.svg)

### Registro de consulta

![Terminal com o registro e a listagem de uma consulta](docs/tela-consulta.svg)

## Tecnologias

- Java 17
- Maven
- MySQL com JDBC puro
- API ViaCEP

### Dependências

O Maven baixa todas automaticamente.

| Biblioteca | Versão | Uso |
|---|---|---|
| `mysql-connector-j` | 9.1.0 | Conexão com o MySQL |
| `dotenv-java` | 3.0.0 | Leitura do arquivo `.env` |
| `gson` | 2.11.0 | Conversão do JSON da ViaCEP |

## Pré-requisitos

- JDK 17 ou superior
- Maven 3.8 ou superior (dispensável se for executar pelo IntelliJ IDEA, que já traz o Maven)
- MySQL 8 ou superior, com o usuário `root` **sem senha**
- Git
- Internet, para baixar as dependências e consultar a ViaCEP

## Como executar

### 1. Clonar o repositório

```bash
git clone https://github.com/Tauahqe/PetCare.git
cd PetCare
```

### 2. Criar o banco de dados

Com o MySQL ligado, execute na pasta do projeto:

```bash
mysql -u root -e "source sql/schema.sql"
```

O script cria o banco `petcare` e as três tabelas. Ele também pode ser aberto e executado no MySQL Workbench.

### 3. Configurar o `.env`

Copie o arquivo de exemplo:

```bash
cp .env.example .env
```

No Prompt de Comando do Windows, use `copy .env.example .env`.

Conteúdo do arquivo:

```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=petcare
DB_USER=root
DB_PASSWORD=
```

O banco não usa senha, por isso `DB_PASSWORD` fica vazio. O `.env` está no `.gitignore` e não vai para o Git.

### 4. Compilar e executar

```bash
mvn clean compile
mvn exec:java
```

Pelo IntelliJ IDEA: abra a pasta do projeto, espere o Maven baixar as dependências e execute a classe `Main`.

### 5. Usar

```
=== PetCare - Clínica Veterinária ===
1 - Tutores
2 - Animais
3 - Consultas
0 - Sair
Opção:
```

Siga esta ordem no primeiro uso: cadastre um tutor, depois um animal (com o ID do tutor) e então registre uma consulta (com o ID do animal).

Para testar, use o CPF fictício `529.982.247-25` e o CEP `01001-000`.

## Como o sistema funciona

Cada pacote tem uma responsabilidade. Os menus conversam com o usuário, os DAOs acessam o banco e o serviço acessa a API.

```mermaid
flowchart TD
    usuario([Usuário no terminal]) --> view["view<br/>menus"]
    view --> leitor["util.Leitor<br/>lê o teclado"]
    view --> dao["dao<br/>TutorDAO, AnimalDAO, ConsultaDAO"]
    view --> service["service<br/>ViaCepService"]
    leitor --> validador["util.Validador<br/>confere os dados"]
    dao --> validador
    service --> validador
    dao --> config["config<br/>ConexaoFactory"]
    env[/".env"/] --> config
    config --> banco[("MySQL<br/>petcare")]
    service --> api{{"API ViaCEP"}}
```

### Diagrama de classes

Mostra as classes principais, sem getters, setters e construtores.

```mermaid
classDiagram
    class Tutor {
        -int id
        -String nome
        -String cpf
        -String telefone
        -String email
        -String cep
        -String logradouro
        -String bairro
        -String cidade
        -String uf
    }
    class Animal {
        -int id
        -String nome
        -Especie especie
        -String raca
        -LocalDate dataNascimento
        -Double peso
        -Tutor tutor
    }
    class Consulta {
        -int id
        -Animal animal
        -LocalDateTime dataHora
        -String motivo
        -String diagnostico
        -BigDecimal valor
    }
    class Especie {
        <<enumeration>>
        CACHORRO
        GATO
        AVE
        ROEDOR
        REPTIL
        OUTRO
    }
    class CrudDAO~T~ {
        <<interface>>
        +inserir(T objeto) void
        +listar() List~T~
        +buscarPorId(int id) T
        +atualizar(T objeto) boolean
        +excluir(int id) boolean
    }
    class TutorDAO
    class AnimalDAO {
        +listarPorTutor(int tutorId) List~Animal~
    }
    class ConsultaDAO {
        +registrar(Consulta consulta) void
        +listar() List~Consulta~
        +listarPorAnimal(int animalId) List~Consulta~
    }
    class ViaCepService {
        +preencherEndereco(Tutor tutor, String cep) boolean
    }

    Animal "*" --> "1" Tutor : pertence a
    Consulta "*" --> "1" Animal : atende
    Animal --> Especie
    CrudDAO <|.. TutorDAO
    CrudDAO <|.. AnimalDAO
    TutorDAO ..> Tutor
    AnimalDAO ..> Animal
    ConsultaDAO ..> Consulta
    ViaCepService ..> Tutor
```

## Estrutura de pastas

```
PetCare
├── pom.xml
├── .env.example
├── .gitignore
├── README.md
├── docs                             imagens do README
├── sql
│   └── schema.sql
└── src/main/java/br/edu/poo/m0043
    ├── Main.java
    ├── config
    │   └── ConexaoFactory.java      cria as conexões com o banco
    ├── model
    │   ├── Tutor.java
    │   ├── Animal.java
    │   ├── Consulta.java
    │   └── Especie.java             enum com as espécies
    ├── dao
    │   ├── CrudDAO.java             interface com as operações do CRUD
    │   ├── TutorDAO.java
    │   ├── AnimalDAO.java
    │   └── ConsultaDAO.java
    ├── service
    │   └── ViaCepService.java       consulta a API ViaCEP
    ├── util
    │   ├── Leitor.java              lê os dados do teclado
    │   └── Validador.java           validações
    ├── exception
    │   ├── ValidacaoException.java  dado inválido
    │   └── DadosException.java      erro no banco ou na API
    └── view
        ├── MenuPrincipal.java
        ├── MenuTutor.java
        ├── MenuAnimal.java
        └── MenuConsulta.java
```

## Modelo de dados

Um tutor tem vários animais, e um animal tem várias consultas.

```mermaid
erDiagram
    tutor ||--o{ animal : possui
    animal ||--o{ consulta : recebe

    tutor {
        int id PK
        varchar nome
        char cpf UK
        varchar telefone
        varchar email
        char cep
        varchar logradouro
        varchar bairro
        varchar cidade
        char uf
    }
    animal {
        int id PK
        varchar nome
        varchar especie
        varchar raca
        date data_nascimento
        decimal peso
        int tutor_id FK
    }
    consulta {
        int id PK
        int animal_id FK
        datetime data_hora
        varchar motivo
        varchar diagnostico
        decimal valor
    }
```

- Um tutor com animais cadastrados **não pode ser excluído** (`ON DELETE RESTRICT`).
- Ao excluir um animal, as consultas dele **também são excluídas** (`ON DELETE CASCADE`).
- Espécies aceitas: `CACHORRO`, `GATO`, `AVE`, `ROEDOR`, `REPTIL` e `OUTRO`.

## Conceitos de POO aplicados

- **Encapsulamento:** atributos privados, com getters e setters
- **Associação:** `Animal` tem um `Tutor`, e `Consulta` tem um `Animal`
- **Interface e generics:** `CrudDAO<T>`, implementada por `TutorDAO` e `AnimalDAO`
- **Herança:** `ValidacaoException` e `DadosException` herdam de `RuntimeException`
- **Polimorfismo:** sobrescrita de `toString()` e dos métodos de `CrudDAO<T>`
- **Enum:** `Especie`

## API utilizada

[ViaCEP](https://viacep.com.br/): API pública e gratuita, sem cadastro nem chave.

- **Endereço:** `GET https://viacep.com.br/ws/{cep}/json/`
- **Onde é usada:** no cadastro e na atualização do tutor, pela classe `ViaCepService`

Parte da resposta para o CEP `01001000`:

```json
{
  "cep": "01001-000",
  "logradouro": "Praça da Sé",
  "bairro": "Sé",
  "localidade": "São Paulo",
  "uf": "SP"
}
```

Quando o CEP não existe, a API responde `{"erro": "true"}`.

## Problemas comuns

| Problema | Solução |
|---|---|
| `Verifique se o MySQL está ligado` | Confirme que o MySQL está rodando, que o `sql/schema.sql` foi executado e que os dados do `.env` estão certos |
| O `root` do seu MySQL tem senha | O projeto foi feito para um banco sem senha. Use uma instalação local em que o `root` não tenha senha |
| `mysql` ou `mvn` não é reconhecido como comando | Adicione a pasta `bin` do programa à variável `PATH` ou use o caminho completo |
| `release version 17 not supported` | O Maven está usando um JDK antigo. Instale o JDK 17 ou superior e ajuste a variável `JAVA_HOME` |
| `Não foi possível acessar a ViaCEP` | Verifique a internet. O cadastro continua, com o endereço digitado manualmente |
| `Já existe um tutor cadastrado com esse CPF` | Cada CPF só pode ser cadastrado uma vez |
| `Este tutor possui animais cadastrados` | Exclua os animais do tutor, ou troque o tutor deles, antes de excluí-lo |
| Acentos aparecem trocados no terminal do Windows | Execute `chcp 65001` antes de iniciar o programa ou use o terminal do IntelliJ |
