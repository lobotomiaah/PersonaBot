# PersonaBot

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Discord](https://img.shields.io/badge/Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)

## Sobre o projeto

PersonaBot é um bot de RPG para Discord desenvolvido em Java e inspirado na franquia Persona, da Atlus.

O projeto tem como objetivo proporcionar uma experiência de RPG dentro do Discord, permitindo que jogadores iniciem suas jornadas, enfrentem Shadows, recebam recompensas e evoluam seus personagens.

O projeto também tem finalidade educacional, envolvendo programação orientada a objetos, gerenciamento de banco de dados e integração com APIs.

## Funcionalidades

- Registro individual de jogadores.
- Sistema de níveis e experiência.
- Sistema de economia utilizando Yen.
- Encontros aleatórios com Shadows.
- Sistema de batalhas interativas.
- Estrutura para coleção de Personas.
- Banco de dados persistente.
- Migração automática do banco de dados.
- Comandos Slash do Discord.

## Comandos

| Comando | Descrição |
|---|---|
| `/iniciar` | Inicia sua jornada na Velvet Room. |
| `/batalhar` | Procura uma Shadow para iniciar uma batalha. |

## Tecnologias utilizadas

- Java
- JDA (Java Discord API)
- SQLite
- JDBC
- Git
- IntelliJ IDEA

## Estrutura do projeto

```text
PersonaBot/
├── src/
│   └── me/
│       └── lobotomiaah/
│           └── PersonaBot/
│               ├── bot/
│               ├── database/
│               ├── model/
│               ├── Services/
│               └── Main.java
├── .gitignore
└── README.md
```

## Banco de dados

O PersonaBot utiliza SQLite para armazenar informações dos jogadores e dos elementos do RPG.

| Tabela | Finalidade |
|---|---|
| `players` | Informações, níveis, experiência e Yen dos jogadores. |
| `personas` | Catálogo de Personas. |
| `player_personas` | Personas pertencentes aos jogadores. |
| `shadows` | Informações das Shadows. |
| `shadow_drops` | Possíveis recompensas das Shadows. |

O banco de dados é criado automaticamente durante a inicialização do projeto.

## Instalação

### Requisitos

- Java 17 ou superior (recomendado).
- IntelliJ IDEA ou outra IDE compatível com Java.
- Dependências JDA e SQLite JDBC.
- Uma aplicação configurada no Discord Developer Portal.

### Clonar o repositório

```bash
git clone https://github.com/lobotomiaah/PersonaBot.git
cd PersonaBot
```

### Configuração

Configure uma variável de ambiente chamada:

```text
discord_token
```

A variável deve conter o token da sua aplicação Discord.

Nunca publique seu token no código-fonte ou no GitHub.

Após configurar as dependências e a variável de ambiente, execute a classe `Main.java`.

Para utilizar o sistema de batalhas, certifique-se de que existem Shadows cadastradas no banco de dados.

## Segurança

O projeto utiliza práticas de segurança como:

- Armazenamento de credenciais em variáveis de ambiente.
- Consultas SQL parametrizadas.
- Prevenção de registros duplicados.
- Validação de interações dos jogadores.
- Transações para atualização de experiência.
- Exclusão de arquivos sensíveis através do `.gitignore`.

## Roadmap

- [x] Integração com a API do Discord.
- [x] Banco de dados SQLite.
- [x] Registro de jogadores.
- [x] Sistema de experiência.
- [x] Sistema de economia.
- [x] Sistema básico de batalhas.
- [ ] Sistema completo de captura de Personas.
- [ ] Sistema de fusão de Personas.
- [ ] Sistema de inventário.
- [ ] Sistema de habilidades.
- [ ] Sistema de Social Links.
- [ ] Sistema de missões.
- [ ] Exploração de dungeons.
- [ ] Ranking de jogadores.
- [ ] Testes automatizados.

## Status do projeto

Em desenvolvimento.

Novas funcionalidades, correções e melhorias serão implementadas conforme o desenvolvimento do projeto.

## Desenvolvedor

**lobotomiaah**

[GitHub](https://github.com/lobotomiaah)

## Aviso legal

PersonaBot é um projeto independente, não oficial e desenvolvido por fãs para fins educacionais e de entretenimento.

Persona e seus respectivos elementos pertencem aos seus titulares, incluindo Atlus e SEGA.

Este projeto não possui vínculo oficial com essas empresas.

---

*"Welcome to the Velvet Room."*
