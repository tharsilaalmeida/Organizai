# Diagrama de Permissões e Controle de Acesso — Organizaí

```mermaid
graph TD
    A[Início do App] --> B{Existe Administrador?}
    B -- Não --> C[Executar Seed: Criar Admin Master Padrão]
    B -- Sim --> D[Tela de Login]
    C --> D
    
    D --> E[Usuário Insere Credenciais]
    E --> F{Autenticação Válida?}
    F -- Não --> G[Erro: Credenciais Inválidas]
    F -- Sim --> H{Usuário Ativo?}
    H -- Não --> I[Acesso Bloqueado: Conta Desativada]
    H -- Sim --> J{Tipo de Usuário}

    J -- ADMINISTRADOR --> K[Acesso Total: Tarefas + Painel Administrativo]
    J -- COMUM --> L[Acesso Operacional: Tarefas e Calendário]

    K --> M[Tentativa de Gerenciar Usuários]
    M --> N[PermissionChecker valida Permissao.GERENCIAR_USUARIOS]
    N --> O[Acesso Permitido ao Painel Admin]

    L --> P[Tentativa de Acessar Painel Admin]
    P --> Q[PermissionChecker bloqueia]
    Q --> R[Redirecionamento / Acesso Negado]
```
