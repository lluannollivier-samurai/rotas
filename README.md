# App Rotas de Entregas (Android)

Aplicativo Android **simples e offline** para controle individual de rotas e entregas do dia.

Este projeto foi preparado para você **subir manualmente no GitHub** e **gerar o APK pelo GitHub Actions** (sem precisar instalar Android Studio no computador).

---

## 1) O que o aplicativo faz

O app foi feito para uso individual (um entregador), com tela simples, em português, e pensado para uso na rua (cores com bom contraste para ajudar a leitura no sol/luz forte).

### Funcionalidades incluídas (1ª versão)

- **Início / Minhas rotas**
  - Criar nova rota
  - Ver a rota atual (data e status)
  - Ver totais: total, concluídas, canceladas e pendentes
  - Continuar rota em andamento
  - Acessar histórico e configurações

- **Criar nova rota**
  - Data preenchida automaticamente
  - Nome opcional da rota (ex.: "Rota manhã", "Centro")
  - Salva a rota e vai para o cadastro de entregas

- **Cadastro de entregas**
  - Cadastro manual de endereço, número e cidade (bairro opcional)
  - Campos opcionais: cliente, nº da ordem de serviço, telefone, observações
  - Adicionar várias entregas na mesma rota
  - Mostrar quantidade de entregas cadastradas
  - Editar ou excluir entregas antes e durante a rota
  - Adicionar novas entregas mesmo depois de iniciar a rota

- **Organizar rota**
  - Lista numerada
  - Alterar ordem arrastando e soltando (toque e segure no item/ícone ☰)
  - Adicionar ou excluir entregas
  - Salva a ordem escolhida e inicia a rota
  - **Não calcula rota automática por distância** (organização manual)

- **Rota em andamento**
  - Mostra progresso e totais (pendentes, concluídas, canceladas)
  - Destaca automaticamente a próxima entrega pendente (na ordem definida)
  - Botões para concluir, cancelar ou editar a entrega
  - Ver lista completa
  - Adicionar novas entregas durante o expediente
  - Salvamento automático das alterações

- **Lista de entregas**
  - Separada em 3 grupos: **Pendentes**, **Concluídas**, **Canceladas**
  - Pendentes ficam no topo
  - Ao concluir, a entrega vai para o final do grupo de concluídas
  - Canceladas ficam em seção separada
  - Reorganizar manualmente as pendentes (arrastar e soltar)
  - Desfazer conclusão ou cancelamento (a entrega volta para pendentes)

- **Cancelamento de entrega**
  - Exige escolher um motivo antes de confirmar
  - Motivos padrão: cliente ausente; endereço incorreto; cliente recusou o recebimento; estabelecimento fechado; problema no produto ou pedido; outro
  - Se escolher "Outro", pode escrever o motivo
  - Campo de descrição adicional opcional
  - Registra motivo, data e hora do cancelamento
  - Permite desfazer cancelamento

- **Resumo e finalização da rota**
  - Mostra data, total, concluídas, canceladas, pendentes e percentual de conclusão
  - Permite voltar para a rota ou finalizá-la
  - Permite finalizar mesmo com pendentes (com confirmação)
  - Salva no histórico

- **Histórico de rotas**
  - Lista rotas anteriores por data (mais recentes primeiro)
  - Mostra totais de cada dia
  - Consulta detalhes de rota antiga
  - Mostra concluídas, canceladas e pendentes
  - Mostra motivos dos cancelamentos
  - Rotas finalizadas não são apagadas ao criar nova rota

- **Configurações**
  - Tema claro/escuro
  - Gerenciar motivos de cancelamento (ativar/desativar, adicionar, remover personalizados)
  - Exportar backup dos dados
  - Restaurar backup
  - Exibir versão do app

### Regras importantes atendidas

- Funciona **sem internet** (offline)
- Dados salvos **localmente** no celular (SQLite)
- Salvamento automático das alterações
- **Sem limite artificial** de 30 entregas (depende do espaço do aparelho)
- Rotas antigas **não são apagadas** ao criar uma nova rota
- O app pede confirmação antes de finalizar rota e antes de ações destrutivas
- O backup inclui rotas, entregas, status, ordem, motivos de cancelamento e datas/horários

---

## 2) O que você precisa (bem simples)

Você só precisa de:

1. Uma conta no **GitHub** (gratuita)
2. Este projeto (a pasta com os arquivos)
3. Um celular Android para instalar o APK

> Você **não precisa** instalar Android Studio, Java ou nada no seu computador para gerar o APK. O GitHub faz isso automaticamente.

---

## 3) Como subir o projeto manualmente no GitHub (passo a passo)

### Passo 1 — Criar um repositório no GitHub
1. Acesse https://github.com e faça login
2. Clique no botão **"+"** (canto superior direito) > **New repository**
3. Dê um nome (ex.: `app-rotas-entregas`)
4. Deixe como **Public** ou **Private** (qualquer um funciona para Actions)
5. **Não** marque "Add a README" (porque este projeto já tem)
6. Clique em **Create repository**

### Passo 2 — Enviar os arquivos (upload manual pelo site)
1. Na página do repositório recém-criado, clique em **"uploading an existing file"** (ou em **Add file > Upload files**)
2. Abra a pasta do projeto no seu computador
3. Selecione **todos os arquivos e pastas** do projeto (incluindo a pasta `.github`)
4. Arraste para a área de upload do GitHub
5. Role até o final e clique em **Commit changes**

> **IMPORTANTE:** A pasta `.github/workflows/build-apk.yml` é a que faz o build automático. Se ela não for enviada, o GitHub não vai gerar o APK.

### Dica se você não conseguir enviar a pasta `.github` pelo navegador
Alguns computadores escondem pastas que começam com ponto (`.`). Se isso acontecer:
- No Windows (Explorador de Arquivos): aba **Exibir** > marque **Itens ocultos**
- No Linux: no gerenciador de arquivos, pressione `Ctrl + H` para mostrar arquivos ocultos
- No Mac: pressione `Command + Shift + .`

Depois faça o upload novamente garantindo que a pasta `.github` foi junto.

---

## 4) Como gerar o APK pelo GitHub Actions (passo a passo)

Depois que os arquivos estiverem no GitHub:

### Opção A — Build automático (ao enviar para main/master)
- Se você enviou os arquivos para a branch `main` ou `master`, o build pode iniciar automaticamente.

### Opção B — Build manual (recomendado, mais fácil de controlar)
1. No seu repositório no GitHub, clique na aba **Actions** (menu do topo)
2. Se aparecer um aviso pedindo para habilitar workflows, clique em **"I understand my workflows, go ahead and enable them"**
3. No lado esquerdo, clique em **"Build Android APK"**
4. Clique no botão **"Run workflow"** (lado direito)
5. Confirme clicando no botão verde **"Run workflow"**
6. Aguarde o build terminar (normalmente 3 a 8 minutos na primeira vez)

### Como saber se deu certo
- Um ícone amarelo girando = está construindo
- Um ícone verde (✅) = APK gerado com sucesso
- Um ícone vermelho (❌) = deu erro (veja a seção de erros abaixo)

---

## 5) Como baixar o APK gerado

1. Na aba **Actions**, clique na execução que terminou com sucesso (✅)
2. Role a página até a seção **"Artifacts"** (artefatos)
3. Clique em **`app-rotas-debug-apk`** para baixar
4. O download vem em um arquivo `.zip`
5. Extraia o `.zip` no celular ou no computador
6. Dentro dele estará o arquivo **`app-debug.apk`**

---

## 6) Como instalar o APK no celular Android

1. Envie o arquivo `app-debug.apk` para o celular (WhatsApp, cabo USB, Google Drive, etc.)
2. No celular, abra o arquivo APK
3. O Android pode mostrar um aviso de segurança (normal para apps fora da Play Store)
4. Toque em **"Configurações"** / **"Permitir desta fonte"** (ou "Instalar apps desconhecidos") e autorize
5. Volte e toque em **Instalar**
6. Pronto! O app **Rotas de Entregas** aparecerá na lista de aplicativos

> Se o celular disser "App não instalado", veja a seção de erros abaixo.

---

## 7) Como usar o app (resumo rápido)

1. Abra o app e toque em **"Criar nova rota"**
2. Confirme a data e (se quiser) dê um nome para a rota
3. Cadastre as entregas uma por uma (endereço, número e cidade são obrigatórios)
4. Toque em **"Organizar rota"** e arraste os itens para a ordem desejada
5. Toque em **"Iniciar rota"**
6. Durante o dia, use **Concluir** ou **Cancelar** em cada entrega
7. Ao terminar, toque em **"Finalizar rota"** para ver o resumo e salvar no histórico

### Dicas de uso na rua (sol/luz forte)
- O app usa cores de alto contraste (fundo claro e texto escuro) para facilitar leitura no sol
- Você também pode usar o **tema escuro** em Configurações se preferir (útil à noite)
- Aumente o brilho do celular quando estiver sob luz forte

---

## 8) Backup dos dados (muito importante)

Os dados ficam salvos **somente no celular**. Se você trocar de celular, desinstalar o app ou formatar o aparelho, os dados podem ser perdidos.

### Como fazer backup
1. Abra o app > **Configurações**
2. Toque em **"Exportar backup"**
3. Escolha onde salvar o arquivo (ex.: pasta Downloads, Google Drive, WhatsApp para você mesmo)
4. Guarde esse arquivo com segurança

### Como restaurar backup
1. Abra o app > **Configurações**
2. Toque em **"Restaurar backup"**
3. Selecione o arquivo de backup (`.json`)
4. Confirme a restauração

> **Atenção:** Restaurar um backup substitui os dados atuais do aplicativo.

---

## 9) Problemas comuns e como resolver

### A) Não aparece a aba "Actions" no GitHub
- Verifique se você está logado na sua conta
- Verifique se o repositório é seu
- Em repositórios de organização, o administrador pode ter desativado Actions

### B) "Actions" pede para habilitar workflows
- Clique em **"I understand my workflows, go ahead and enable them"**
- Depois rode o workflow manualmente (Run workflow)

### C) Build falhou (ícone vermelho ❌)
Clique na execução com erro e depois no job "Build Debug APK" para ver o log. Erros mais comuns:

1. **Pasta `.github/workflows` não foi enviada**
   - Sintoma: o workflow nem aparece na aba Actions
   - Solução: envie a pasta `.github/workflows/build-apk.yml` para o repositório

2. **Arquivos enviados na pasta errada**
   - Sintoma: erro como "Could not find" ou "settings.gradle" não encontrado
   - Solução: a estrutura deve ficar assim na raiz do repositório:
     - `app/`
     - `.github/workflows/build-apk.yml`
     - `build.gradle.kts`
     - `settings.gradle.kts`
     - `gradle.properties`
     - `gradle/`
   - **Não** coloque tudo dentro de uma pasta extra (ex.: `meu-projeto/app/...` na raiz errada)

3. **Erro de permissão / gradle**
   - O workflow já usa `gradle` instalado pelo GitHub Actions, então isso normalmente não acontece.
   - Se acontecer, abra uma "Issue" ou rode novamente (Run workflow).

4. **Erro de SDK / build tools**
   - O workflow instala automaticamente `platforms;android-34` e `build-tools;34.0.0`.
   - Se o GitHub estiver com instabilidade temporária, tente rodar o workflow de novo.

5. **Erro de memória**
   - Raro no GitHub Actions. O projeto já define `org.gradle.jvmargs=-Xmx2048m`.

### D) O APK não aparece em "Artifacts"
- O build precisa terminar com ✅ (sucesso)
- Se terminou com erro, não gera artefato
- Artefatos ficam disponíveis por um tempo limitado no GitHub (padrão da conta/plano). Baixe e guarde o APK.

### E) "App não instalado" no celular
Possíveis causas:
- **Faltou espaço** no celular: libere espaço e tente de novo
- **APK corrompido no download**: baixe novamente e extraia o ZIP de novo
- **Versão antiga conflitando**: se já tinha uma versão instalada com assinatura diferente, desinstale a antiga e instale a nova (faça backup antes!)
- **Celular muito antigo**: o app exige Android 8.0 (API 26) ou superior

### F) "Não foi possível instalar / fonte desconhecida"
- Autorize a instalação de apps da fonte usada (Chrome, Arquivos, WhatsApp etc.)
- Caminho comum: Configurações > Segurança > Instalar apps desconhecidos

### G) Perdi meus dados
- Se você tinha um backup exportado, restaure em Configurações > Restaurar backup
- Sem backup, não há como recuperar (os dados eram apenas locais no aparelho, por design/offline)

### H) O app não abre após atualização
- Faça backup antes de atualizar
- Desinstale a versão antiga e instale a nova
- Restaure o backup

---

## 10) Estrutura do projeto (para referência)

```
.
├── .github/
│   └── workflows/
│       └── build-apk.yml        # Workflow do GitHub Actions (gera o APK)
├── app/
│   ├── build.gradle.kts         # Configurações do app (versão, dependências)
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml  # Declaração de telas do app
│       ├── java/com/rotas/entregas/
│       │   ├── App.kt           # Inicialização do app
│       │   ├── data/            # Banco de dados SQLite e modelos
│       │   ├── ui/              # Telas (Activities)
│       │   └── util/            # Utilitários (datas, preferências)
│       └── res/                 # Telas (layouts), cores, textos, ícone
├── gradle/                      # Configuração do Gradle
├── build.gradle.kts             # Configuração do projeto
├── gradle.properties
├── settings.gradle.kts
├── .gitignore
└── README.md
```

---

## 11) Informações técnicas (resumo)

- **Linguagem:** Kotlin
- **Interface:** Views/XML (Material 3)
- **Banco de dados local:** SQLite (sem internet, sem servidor)
- **Mínimo Android:** 8.0 (API 26)
- **Alvo:** Android 14 (API 34)
- **Build no CI:** GitHub Actions + Gradle
- **Tipo de APK gerado:** Debug (bom para uso pessoal/teste)

> O APK gerado é do tipo **debug** (assinado com chave de debug). Para uso pessoal, isso é suficiente. Para publicar na Play Store no futuro, será necessário gerar uma versão **release** assinada com sua própria chave.

---

## 12) Privacidade

- O app **não usa internet**
- O app **não coleta dados**
- O app **não tem login**
- O app **não usa GPS/mapas**
- Todos os dados ficam **somente no seu celular**

---

## 13) Próximas melhorias (ideias para o futuro)

- Exportar resumo do dia em PDF/WhatsApp
- Busca/filtro de entregas
- Campo de comprovante/foto (opcional)
- Versão release assinada para distribuição

Se precisar, peça para ajustar o app que eu evoluo o projeto.
