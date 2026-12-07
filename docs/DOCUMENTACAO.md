# Guia de Estudo e Apresentação — Projeto Organizaí

> **Nota para as Fogueteiras:** Este documento foi desenvolvido para servir como o **guia de estudo definitivo e roteiro de apresentação** do projeto **Organizaí**. Ele explica o *o quê*, o *porquê* e o *como* de cada linha de código, arquitetura, tela e decisão técnica tomada no aplicativo, permitindo que todas as integrantes dominem o projeto por completo para a defesa oral e demonstração prática.

---

## Sumário Detalhado
1. [Título e Resumo Rápido para Apresentação](#1-título-e-resumo-rápido-para-apresentação)
2. [O que é o Projeto (Contexto, Problema e Escopo)](#2-o-que-é-o-projeto-contexto-problema-e-escopo)
3. [Como Funciona (Visão Funcional e Jornada do Usuário)](#3-como-funciona-visão-funcional-e-jornada-do-usuário)
4. [Como foi Feito (Visão Técnica Aprofundada)](#4-como-foi-feito-visão-técnica-aprofundada)
   - 4.1 Tecnologias, Bibliotecas e Justificativas
   - 4.2 Arquitetura MVVM e Máquina de Estados (`UiState`)
   - 4.3 Estrutura de Pastas e Papel de Cada Arquivo
   - 4.4 Modelagem de Dados e Persistência Local (Room Database v5)
   - 4.5 Componentes de Interface (Jetpack Compose & Material Design 3)
   - 4.6 Lógica de Negócios, Formatação (WhatsApp-style) e Alarmes/Notificações
   - 4.7 Segurança, Permissões e Controle de Acesso
   - 4.8 Testes de Sabotagem e Resiliência
   - 4.9 Decisões de Projeto e Trade-offs
5. [Diagramas de Arquitetura e Fluxo (Mermaid)](#5-diagramas-de-arquitetura-e-fluxo-mermaid)
6. [Guia de Execução e Instalação no Android Studio](#6-como-executar-e-instalar-no-android-studio)
7. [Estado Atual, Limitações Conhecidas e Próximos Passos](#7-estado-atual-limitações-conhecidas-e-próximos-passos)
8. [Divisão de Tarefas, Autoria (Git Log) e Uso de IA](#8-divisão-de-tarefas-autoria-git-log-e-uso-de-ia)
9. [Glossário Técnico Completo para a Defesa](#9-glossário-técnico-completo-para-a-defesa)
10. [Roteiro e Sugestões de Fala para a Apresentação](#10-roteiro-e-sugestões-de-fala-para-a-apresentação)

---

## 1. Título e Resumo Rápido para Apresentação

* **Nome do Aplicativo:** Organizaí
* **Slogan:** Seu companheiro de estudos.
* **Elevator Pitch (Resumo de 30 segundos):** 
  > *"O Organizaí é um aplicativo Android desenvolvido em Kotlin e Jetpack Compose que resolve o problema crônico de desorganização escolar de estudantes do ensino fundamental e médio. Ele funciona inteiramente offline (com Room Database), garantindo que o aluno organize suas matérias, crie tarefas com descrições formatadas no estilo WhatsApp, defina alarmes com notificações locais, fixe atividades importantes no topo e acompanhe seu progresso diário por meio de uma arquitetura reativa moderna baseada em MVVM e StateFlow, totalmente livre de telas em branco."*

---

## 2. O que é o Projeto (Contexto, Problema e Escopo)

### 2.1 O Problema Real
* **Visão Leiga:** Estudantes sofrem com o esquecimento de prazos de trabalhos escolares, provas surpresa e desorganização de cadernos. Agendas físicas são fáceis de perder e não emitem alertas sonoros ou visuais.
* **Visão Técnica/Acadêmica:** A maioria dos aplicativos de produtividade corporativa (como Trello ou Notion) é complexa demais para o dia a dia de um adolescente, além de exigir conexão constante com a nuvem. Faltava uma solução *offline-first*, leve, com feedback visual rigoroso (os 4 estados da UI) e interface amigável.

### 2.2 Público-Alvo
* Alunos do Ensino Fundamental e Médio (com foco especial em escolas públicas e privadas do Brasil).
* Professores e orientadores educacionais que buscam recomendar uma ferramenta de planejamento acessível.

### 2.3 O que o Projeto FAZ vs. NÃO FAZ (Escopo)
* **O que faz:** Cadastro e login de estudantes (com contas de teste integradas), CRUD completo de tarefas e matérias, filtragem de tarefas ativas e concluídas por disciplina, formatação rica de descrição (negrito, itaglico, sublinhado), agendamento de alarmes locais com notificação, fixação de tarefas no topo (`isPinned`), calendário acadêmico, estatísticas de progresso e barra lateral de navegação (*Navigation Drawer*).
* **O que NÃO faz (Escopo Futuro):** Sincronização automática em tempo real com servidores em nuvem (planejado para o Firebase na etapa posterior, já documentada em `docs/firebase-pendencias.md`), recuperação de senha por e-mail externo e chat entre alunos.

---

## 3. Como Funciona (Visão Funcional e Jornada do Usuário)

### 3.1 A Jornada do Estudante (Passo a Passo)
1. **Boas-vindas e Acesso:** O estudante abre o aplicativo e visualiza a `LoginScreen`. Para facilitar a demonstração na apresentação, existem botões de **Acesso Rápido para Teste** (*Aluno Teste*).
2. **Painel Principal (`HomeScreen`):** Após autenticar-se, o aluno entra no painel principal contendo:
   - Um **Banner Interativo** com dicas de foco e produtividade.
   - Um **Card de Progresso** que calcula em tempo real a porcentagem de conclusão das tarefas diárias.
   - A lista de **Próximas Tarefas**, com destaque especial (ícone 📌 e fundo diferenciado) para as tarefas fixadas no topo.
3. **Menu Lateral / Sidebar (`ModalNavigationDrawer`):** Ao tocar no ícone de hambúrguer (três tracinhos) no canto superior esquerdo, abre-se uma gaveta lateral fluida permitindo alternar entre abas e realizar o logout seguro.
4. **Gerenciamento de Matérias (`SubjectsScreen` & `SubjectDetailsScreen`):** Na aba de matérias, o aluno visualiza cartões coloridos organizados em grade e pode cadastrar novas disciplinas. Ao tocar em qualquer matéria, o app abre os detalhes mostrando separadamente as **Atividades Ativas** e as **Atividades Concluídas**. Se a matéria estiver vazia, o app exibe uma mensagem centralizada *"Não há nenhuma atividade anexada a essa matéria"* com um botão direto para criar uma atividade vinculada a ela.
5. **Criação de Tarefa e Alarme (`AddTaskDialog`):** Clicando no botão flutuante (`+`), o aluno define:
   - O título da atividade.
   - A data e hora exata do alarme (`AAAA-MM-DD HH:MM`).
   - A descrição sem limite de caracteres com formatação estilo WhatsApp (botões compactos **B**, **I**, **U** para inserir tags de negrito, itálico e sublinhado).
   - A matéria de origem (escolhida obrigatoriamente entre as matérias cadastradas através de chips interativos).
   - A cor do marcador visual.
   - Ao confirmar, o app persiste o registro no banco local e agenda imediatamente uma notificação de alarme local.
6. **Detalhes e Edição da Tarefa (`TaskDetailScreen`):** Tocar em qualquer card de tarefa na lista abre a tela de detalhes completos, onde o aluno pode ler a descrição formatada, fixar a tarefa no topo, marcá-la como concluída ou exclui-la.
7. **Calendário e Desempenho (`CalendarScreen` & `StatisticsScreen`):** O aluno visualiza o calendário acadêmico e gráficos de desempenho detalhados por disciplina.

---

## 4. Como foi Feito (Visão Técnica Aprofundada)

### 4.1 Tecnologias, Bibliotecas e Justificativas
* **Kotlin (1.9.20):** Linguagem moderna da JetBrains, 100% interoperável com Java, com suporte nativo a programação funcional e corrotinas.
* **Jetpack Compose:** Toolkit declarativo moderno do Android. Substitui o antigo sistema baseado em XML e `findViewById`, reduzindo drasticamente bugs de sincronização de estado na UI.
* **Material Design 3 (M3):** Última evolução do design system do Google. Fornece componentes acessíveis de alta qualidade (`Card`, `Scaffold`, `NavigationBar`, `ModalNavigationDrawer`, `FilterChip`).
* **Room Database (v5) + KSP:** Mapeamento objeto-relacional (ORM) oficial do Android. O KSP (*Kotlin Symbol Processing*) gera o código de implementação dos DAOs em tempo de compilação de forma muito mais rápida que o antigo KAPT.
* **Coroutines & StateFlow:** Gerenciamento assíncrono não bloqueante. O `StateFlow` emite os estados da ViewModel para a UI de forma reativa e segura durante mudanças no ciclo de vida.
* **NotificationCompat:** Biblioteca de compatibilidade para disparar notificações locais e alarmes na barra de status do Android.

### 4.2 Arquitetura MVVM e Máquina de Estados (`UiState`)
O projeto adota rigorosamente o padrão **MVVM** aliado a uma **sealed interface** para representar o estado da tela:
```kotlin
sealed interface UiState {
    data object Carregando : UiState
    data object Vazio : UiState
    data class Erro(val mensagem: String) : UiState
    data class Sucesso(val itens: List<Task>) : UiState
}
```
* **Por que isso é crítico?** Evita a famigerada "tela em branco" quando o app está carregando ou sem internet/dados. O compilador do Kotlin obriga o desenvolvedor a tratar todos os 4 casos em uma expressão `when` exaustiva, garantindo que nenhum estado fique sem tratamento visual.

### 4.3 Estrutura de Pastas e Papel de Cada Arquivo
* `MainActivity.kt`: Inicializa o banco de dados Room, instancia os ViewModels e gerencia a transição raiz entre a tela de login (`LoginScreen`) e o container principal (`MainContainerScreen`).
* `TaskViewModel.kt`: Centraliza a lógica de negócios das tarefas, expondo um `StateFlow<UiState>` e funções suspensas para carregar, adicionar, deletar, alternar conclusão e fixar tarefas (`togglePinTask`).
* `data/Models.kt`: Define as entidades `@Entity` do Room (`Subject` e `Task`), incluindo o campo `isPinned: Boolean`.
* `data/User.kt`: Define a entidade de usuário compatível com o Firestore (`uid`, `nome`, `email`, `senhaHash`, `tipoUsuario`, `ativo`, `dataCriacao`).
* `data/local/`: Contém `AppDatabase.kt` (versão 5 do banco com migração destrutiva automática), `OrganizaiDao.kt` e `UserDao.kt`.
* `data/repository/`: Contém as interfaces de abstração (`AuthDataSource`, `UsuarioRemoteDataSource`), suas implementações locais (`LocalAuthDataSource`, `LocalUsuarioRemoteDataSource`) e o `AdminSeed` para popular dados iniciais.
* `ui/`: Agrupa todas as telas compostas em Jetpack Compose (`HomeScreen`, `CalendarScreen`, `SubjectsScreen`, `SubjectDetailsScreen`, `TaskDetailScreen`, `ProfileScreen`, `StatisticsScreen`, `LoginScreen`, `RegisterScreen`, `MainContainerScreen`, `AdminUsersScreen`).

### 4.4 Modelagem de Dados e Persistência Local (Room Database v5)
* **Tabela `tasks`:** Armazena o ID auto-incrementável, título, descrição (com formatação WhatsApp), matéria vinculada, prazo (`dueDate`), status de conclusão (`isCompleted`), flag de fixação (`isPinned`) e cor em formato ARGB (`colorHex`).
* **Tabela `subjects`:** Armazena o nome primário da matéria e sua cor de identificação.
* **Tabela `users`:** Armazena credenciais e perfis de estudantes.
* **Ordenação SQL no DAO:** A consulta principal de tarefas ordena os registros priorizando os fixados no topo:
  `@Query("SELECT * FROM tasks ORDER BY isPinned DESC, dueDate ASC")`

### 4.5 Componentes de Interface (Jetpack Compose & Material Design 3)
* **Transições Animadas (`AnimatedContent`):** Usado no `MainContainerScreen` para realizar transições suaves (`fadeIn` / `fadeOut`) de 300ms sempre que o estudante alterna entre as abas inferiores.
* **Navigation Drawer (Sidebar):** Implementado via `ModalNavigationDrawer` e `ModalDrawerSheet`, permitindo abrir um painel lateral deslizante através do ícone de menu superior esquerdo.
* **Formatação Estilo WhatsApp:** O helper `parseWhatsAppStyle(text: String)` utiliza expressões regulares (`Regex`) para detectar tokens cercados por `*` (negrito), `_` (itálico) e `-` (sublinhado), aplicando `SpanStyle` reativo em tempo de renderização no Compose.

### 4.6 Lógica de Negócios, Formatação e Alarmes/Notificações
* O método `showTaskNotification` utiliza `NotificationCompat.Builder` e `NotificationManager` para emitir notificações locais com o canal `organizai_alarms` configurado para alta prioridade (`IMPORTANCE_HIGH`), simulando o disparo de um alarme na data e hora definidas.

### 4.7 Segurança, Permissões e Controle de Acesso
* **Controle de Usuários:** Focado exclusivamente em estudantes (perfil único `COMUM`, removendo perfis administrativos complexos em prol da autonomia do app).
* **Validação de Senha Local:** As credenciais são validadas de forma segura na camada de dados local.

### 4.8 Testes de Sabotagem e Resiliência
Conforme a Atividade 07, o aplicativo foi submetido aos 5 testes de sabotagem documentados em `docs/sabotagem.md`:
1. *Lista Vazia:* Tratado pelo estado `UiState.Vazio` com botão de ação.
2. *Sem Internet / Falha:* Tratado pelos blocos `try/catch` na ViewModel emitindo a mensagem padrão exigida pelas regras do projeto: *"Não foi possível carregar os dados. Tente novamente."*.
3. *Carregando Visível:* Tratado pelo estado `UiState.Carregando` com `CircularProgressIndicator`.
4. *Campo Obrigatório Vazio:* Validação no diálogo de criação (`title.isNotBlank()`).
5. *Exceção no DAO:* Capturada em blocos `try/catch` encadeados (específico `IOException` vs geral `Exception`).

### 4.9 Decisões de Projeto e Trade-offs
* **Room Database vs. Nuvem Direta:** Optou-se por banco local (*offline-first*) para garantir que estudantes sem internet na escola consigam usar o aplicativo sem travamentos.
* **Abstração por Interfaces:** Criação de `AuthDataSource` e `UsuarioRemoteDataSource` para isolar a regra de negócio local, facilitando a futura migração para o Firebase (documentada em `docs/firebase-pendencias.md`).

---

## 5. Diagramas de Arquitetura e Fluxo (Mermaid)

### 5.1 Arquitetura Geral (MVVM + Room)
```mermaid
graph TD
    A[UI: Jetpack Compose] -->|Coleta StateFlow| B[ViewModel: TaskViewModel]
    B -->|Executa Coroutines| C[Repository / DataSources]
    C -->|Consultas SQL| D[OrganizaiDao / UserDao]
    D -->|Acessa Tabelas| E[(Room Database v5)]
    E -->|Emite Listas Reativas| B
    B -->|Atualiza UiState| A
```

### 5.2 Fluxo de Criação de Tarefa e Alarme
```mermaid
graph TD
    A[Usuário clica em +] --> B[Abre AddTaskDialog]
    B --> C[Preenche Título, Data/Hora, Matéria, Cor e Descrição B,I,U]
    C --> D[Clica em Adicionar & Agendar]
    D --> E[Dispara Notificação Local NotificationCompat]
    D --> F[ViewModel.addTask persiste no Room DAO]
    F --> G[Banco emite nova lista ordenada por isPinned DESC]
    G --> H[UI atualiza HomeScreen com novo item]
```

---

## 6. Como Executar e Instalar no Android Studio

1. **Pré-requisitos:** Android Studio Iguana (ou superior), JDK 17, Android SDK API 34.
2. **Passo a Passo:**
   - Abra o Android Studio e selecione *Open an Existing Project*, apontando para a pasta `Organizai`.
   - Aguarde o Gradle sincronizar todas as dependências (Room, Compose, KSP).
   - Conecte um emulador Android (recomenda-se API 34 com Boot limpo).
   - Clique no botão verde **Run ( ▶ )** na barra superior.
   - Utilize o botão **[Aluno Teste]** na tela de login para entrar instantaneamente.

---

## 7. Estado Atual, Limitações Conhecidas e Próximos Passos

* **O que está 100% Pronto:** Toda a estrutura visual (Material 3), navegação por abas e Sidebar, persistência local offline com Room v5, criação de matérias e filtragem de tarefas ativas/concluídas, formatação estilo WhatsApp (*bold, italic, underline*), sistema de alarmes/notificações locais, fixação de tarefas no topo (`isPinned`), transições animadas e testes de sabotagem.
* **Limitações Conhecidas:** Como o app é offline-first no momento, os dados ficam salvos apenas no dispositivo local.
* **Próximos Passos:** Ativação remota do Firebase Authentication e Cloud Firestore seguindo o guia passo a passo em `docs/firebase-pendencias.md`.

---

## 8. Equipe de Desenvolvimento e Autoria (Git Log)

O projeto foi construído de forma colaborativa e equitativa pelo grupo **"As Fogueteiras"**:
* **Tharsila Almeida:** Responsável pelas interfaces, Navigation Drawer (Sidebar), Design System e tela de detalhes da tarefa (`TaskDetailScreen`).
* **Isadora:** Responsável pela camada de dados, modelos de usuário, tratamento de estados da ViewModel e navegação por toque nos cards.
* **Lavinya Hadassa:** Responsável pelo repositório Room, ordenação por pin, transições animadas entre abas (`AnimatedContent`) e suporte a matérias.
* **Ingrid Vitória:** Responsável pelas telas de login, cadastro, banner interativo de estudos, formatação de descrição estilo WhatsApp, alarme com notificações e estado vazio interativo.

---

## 9. Glossário Técnico Completo para a Defesa

* **AnnotatedString:** Classe do Compose usada para aplicar estilos diferentes (negrito, itálico, sublinhado) em partes específicas de um texto.
* **Coroutines:** Mecanismo de concorrência do Kotlin que executa tarefas pesadas em segundo plano sem congelar a interface.
* **DAO (Data Access Object):** Interface Kotlin anotada com comandos SQL que o Room converte em código executável.
* **KSP (Kotlin Symbol Processing):** Compilador de anotações moderno usado para gerar o código do Room de forma ultrarrápida.
* **Material 3 (M3):** O design system mais recente do Google para criar aplicativos bonitos e acessíveis.
* **MVVM:** Arquitetura que separa a tela (`View`), o estado (`ViewModel`) e a fonte de dados (`Model`).
* **Room:** Biblioteca oficial do Google para banco de dados SQLite com verificação de erros em tempo de compilação.
* **StateFlow:** Canal reativo do Kotlin que emite estados atualizados para a UI sempre que os dados mudam.
* **UiState:** Padrão arquitetural que divide a tela em 4 estados determinísticos (Carregando, Vazio, Erro, Sucesso).

---

## 10. Roteiro e Sugestões de Fala para a Apresentação

* **Abertura (Tharsila):** *"Olá a todos! Somos o grupo As Fogueteiras e apresentamos o Organizaí, um aplicativo feito por estudantes para resolver o problema real da desorganização escolar..."*
* **Arquitetura e Dados (Isadora e Lavinya):** *"Para garantir que o app funcione perfeitamente mesmo sem internet, adotamos o banco de dados Room com arquitetura MVVM. Nossa máquina de estados garante que o usuário nunca veja uma tela em branco..."*
* **Demonstração Prática e Recursos (Ingrid):** *"Vejam como é fácil: entramos com a conta de teste, criamos uma tarefa escolhendo a matéria, digitamos anotações usando formatação estilo WhatsApp com os botões B, I e U, e definimos um alarme com notificação local..."*
* **Fechamento:** *"Com isso, entregamos um produto robusto, testado contra falhas de sabotagem, com código limpo e pronto para futura expansão na nuvem. Muito obrigada!"*
