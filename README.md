# Clínica Simpson — Programação Web II - 2026.2
Autora: Samantha Beca - 
github: samanthabeca@gmail.com

Aplicação web para gestão de uma clínica: cadastro de pessoas e profissionais, agenda, agendamentos, consultas, prontuários, definição de senha e confirmação de presença por e-mail.

## Tecnologias e pré-requisitos

- Java **25** (versão definida no `pom.xml`);
- Git;
- conexão com a internet na primeira execução, para que o Maven baixe as dependências;
- não é necessário instalar banco de dados: o projeto usa H2 em memória.

O projeto já contém o Maven Wrapper. Em sistemas Unix/Linux/macOS, caso necessário, torne-o executável:

```bash
chmod +x mvnw
```

## Configuração de e-mail

Para que todos os recursos funcionem corretamente, configure o SMTP antes de iniciar a aplicação. Ele é utilizado para:

- enviar o link de definição/redefinição de senha de uma conta;
- enviar o lembrete com o link de confirmação ou cancelamento de presença na consulta.

O projeto foi preparado para usar o [Mailtrap](https://mailtrap.io/). O Mailtrap disponibiliza um sandbox gratuito: os e-mails são recebidos e inspecionados na caixa de entrada do serviço, simulando o envio real sem entregá-los aos destinatários externos. É apropriado para desenvolvimento e testes.

1. Crie uma conta no Mailtrap e uma inbox de sandbox.
2. Na área de SMTP da inbox, copie `Host`, `Port`, `Username` e `Password`.
3. Crie o arquivo local `.env` a partir de `.env.exemplo` e preencha os valores. O arquivo `.env` já é ignorado pelo Git e não deve ser versionado.

```bash
cp .env.exemplo .env
```

```bash
export MAILTRAP_HOST='host-copiado-do-mailtrap'
export MAILTRAP_PORT='porta-copiada-do-mailtrap'
export MAILTRAP_USERNAME='usuario-copiado-do-mailtrap'
export MAILTRAP_PASSWORD='senha-copiada-do-mailtrap'
export MAIL_FROM='no-reply@clinicasimpson.local'
export CLINICA_URL_BASE='http://localhost:8080'
```

> O Spring Boot lê variáveis de ambiente do processo; ele não carrega arquivos `.env` automaticamente. No terminal, carregue o arquivo antes de executar a aplicação:

```bash
source .env
```

Na IDE, use os mesmos pares nome/valor na configuração de execução (Run/Debug Configuration > Environment variables). Se houver suporte a arquivos `.env`, configure-o para exportar essas variáveis ao processo.

### Variáveis disponíveis

| Variável | Obrigatória para e-mail | Descrição |
| --- | --- | --- |
| `MAILTRAP_HOST` | Sim | Host SMTP copiado da inbox do Mailtrap. |
| `MAILTRAP_PORT` | Sim | Porta SMTP copiada da inbox do Mailtrap. |
| `MAILTRAP_USERNAME` | Sim | Usuário SMTP da inbox. |
| `MAILTRAP_PASSWORD` | Sim | Senha SMTP da inbox. Nunca a publique. |
| `MAIL_FROM` | Sim | Remetente exibido nas mensagens. |
| `CLINICA_URL_BASE` | Sim | URL pública/base da aplicação, usada nos links dos e-mails. Em desenvolvimento: `http://localhost:8080`. |
| `CONFIRMATION_REMINDER_INTERVAL_MS` | Não | Intervalo, em milissegundos, para verificar lembretes de confirmação. O padrão é `30000`. |

Em ambiente publicado, `CLINICA_URL_BASE` deve corresponder ao domínio e protocolo reais da aplicação, por exemplo `https://clinica.exemplo.br`; caso contrário, os links enviados por e-mail não funcionarão para os usuários.

## Executando a aplicação

Com as variáveis carregadas, inicie:

```bash
./mvnw spring-boot:run
```

Depois, acesse:

- Aplicação: [http://localhost:8080](http://localhost:8080)
- Console do H2: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

Para o console H2, use a URL JDBC `jdbc:h2:mem:dbname`, usuário `admin` e senha `123`.

## Dados de desenvolvimento

Na inicialização, `src/main/resources/import.sql` carrega usuários, pacientes, médicos, especialidades e perfis de demonstração. Os logins usam os e-mails cadastrados, como `rui@mail.com` (paciente), `maria@mail.com` (médica) e `sam@mail.com` (administradora). A senha inicial desses dados é `123`.

O banco H2 é executado em memória e está configurado com `create-drop`; portanto, seus dados são recriados a partir do `import.sql` sempre que a aplicação é reiniciada. Não use essa configuração como persistência de produção.

## Testes

Execute a suíte automatizada com:

```bash
./mvnw test
```

## Segurança e boas práticas

- Não inclua senhas, tokens ou credenciais SMTP em arquivos versionados.
- Mantenha `.env` apenas no ambiente local/servidor. O arquivo `.env.exemplo` deve conter somente valores de exemplo.
- O H2 Console é útil apenas para desenvolvimento. Em produção, desabilite-o, use banco persistente e forneça uma configuração própria de segurança e e-mail.
