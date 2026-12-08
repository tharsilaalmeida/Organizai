# 🤖 Registro de Uso de IA - Organizaí

Este documento registra como a Inteligência Artificial foi utilizada no desenvolvimento do projeto **Organizaí**, garantindo transparência e rastreabilidade das decisões técnicas.

## 📝 Diário de Bordo

### [22/05/2024] - Estruturação e Persistência Inicial
- **Auxílio na Estruturação:** Utilização de IA para definir a hierarquia de pastas do projeto Android e criação da base dos arquivos de documentação (`README.md`, `PRD.md`, `CANVAS.md`).
- **Geração da Entidade de Dados:** A IA gerou o código da entidade `Tarefa` (Room Entity), aplicando as anotações necessárias e tipos de dados otimizados (como `Long` para datas) para integração com componentes do Material Design 3.
- **Padronização de Mensagens:** Refinamento do sistema de tratamento de erros para garantir uma comunicação clara com o usuário.
    - **Mensagem Padrão:** *"Não foi possível carregar os dados. Tente novamente."*

### [08/12/2026] - Refinamento de UI, Tematização e Persistência Dinâmica
- **Ingrid (Design):** Prompt utilizado para geração do Design System no Compose, definindo paleta de cores acessível e tipografia padrão Material 3.
- **Lavinya (Dados & UI):** Prompts para refatoração do `CalendarScreen` para suporte a datas dinâmicas via `java.time` e correção de fluxo de dados entre `ViewModel` e `HomeScreen` para seleção de matérias.
- **Isadora (Entidades):** Prompt para migração e unificação de campos da entidade `Tarefa` para a entidade `Task`, adicionando prioridade e suporte a timestamps.
- **Tharsila (Arquitetura):** Prompt para limpeza de arquivos residuais de build e configuração de migração do banco de dados Room para a versão 2.

---
*Este log é atualizado a cada nova funcionalidade implementada com suporte de ferramentas de IA.*
