# Iniciando o sistema
Para dar inicio ao sistema o usuário primeiro deve criar um arquivo .env, o arquivo deve ser criado na pasta raiz(mesma localização em que se encontra  o .env-example). O .env deve ser preenchido com referenciando o arquivo .env-example, substituindo os valores de exemplo por valores reais.

## construindo a imagem e iniciando o contêiner
para construir o contêiner o usuário primeiro precisa ter o [docker instalado](https://docs.docker.com/desktop/).

após isso o usuário pode usar o comando

``` 
docker compose build
```

depois que a construção da imagem e dos contêiners for concluida o usuário pode "subir" o contêiner(ele estará em funcionamento) a partir do comando 
```
docker compose up
```

depois de alguns segundos do setup de inicialização dos contêiners os serviços estarão no ar

os comandos de construição e inicialização dos contêiners podem ser feitos ambos de uma única vez pela linha de comando 

```
docker compose up --build
```

esse comando primeiro tenta construir as imagens dos contêiners e se ele conseguir executa a inicialização dos serviços.

# Os serviços

O composer de ambiente de desenvolvimento presente neste projeto contém 3 serviços, o primeiro dele é o serviço postgres que servirá de banco de dados para o sistema, o segundo é uma interface web que conectaremos ao banco criado no serviço postgres para que possamos monitorar melhor seu funcionamento, por fim o terceiro serviço é o próprio projeto LanchoneteIO feito em spring

## Conectando a interface web do PgAdmin ao serviço postgres

1- para conectar a interface web do PgAdmin ao serviço postgres precisamos primeiro acessar a página da interface, a mesma se encontra em http://localhost:portax, substitua portax pelo número da porta que vopcê configurou no arquivo .env(PGADMIN_PORT), assim será enviado a página de login do PgAdmin

![pagina login pgadmin](arquivos_readme/imgs/pgadmin/login_pgadmin.png)

a página contem um formulário com dois campos de texto:
- "Email Address / Username" este campo deve ser preenchido com o email configurado no arquivo .env(PGADMIN_EMAIL)
- "Password" deve ser preenchido com a senha configurada em .evn(PGADMIN_PASSWORD)

2- Após preencher corretamente os campos do login e clicar em "Login" o usúario é redirecionado a página inicial da interface PgAdmin

![pagina inicial pgadmin](arquivos_readme/imgs/pgadmin/p_inicial_pgadmin.png)

nela o usuário deve ir com o mouse acima do painel a esquerda onde encontrará "Servers" e interagir com ele pelo botão direito do mouse, a partir dessa interação uma lista de ações vai aparecer:

![pagina inicial pgadmin](arquivos_readme/imgs/pgadmin/server_pgadmin.png)

como mostrado na imagem ao passar o mouse pela ação "Register" irá aparecer outra lista com opções, interaja com "Server"

Após interagir com "Server" será mostrado ao usuário um formulário com  múltiplas páginas, na primeira página o usuário deve preencher o campo "Name" (pode preencher com qualquer nome, mas se indica um nome claro pois vai ser o nome que representará o servidor na interface). Depois de preencher o campo deve-se ir para a segunda página do formulário (no topo do formulário se encontram as diferentes páginas dele, o usuário deve clicar em "Connection"). Os campos devem ser preenchidos com as seguintes informações:

- "Host name/address" preenchido com o nome dado ao serviço postgres no arquivo docker-compose.yml (que foi nomeado apenas como "postgres" no nosso caso).
- "Port" preenchido com a porta configurada no .env(DB_PORT).
- "Maintenance database" preenchido com o nome do banco cadastrado no .env(DB_NAME).
- "Username" preenchido com o nome do usuário postgres cadastrado no .env(DB_USER).
- "Password" preenchido com a senha do usuário postgres cadastrado no .env(DB_USER).

![formulario pgadmin](arquivos_readme/imgs/pgadmin/form_name.png)

Se tudo foi preenchido corretamente o novo servidor estará disponível na interface pgadmin para ser usado.
![formulario pgadmin](arquivos_readme/imgs/pgadmin/form_server.png)