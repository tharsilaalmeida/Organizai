# Guia de Migração e Pendências para o Firebase — Organizaí

Este documento detalha o que está estruturado e o passo a passo necessário para migrar a persistência local e autenticação para o Firebase no futuro.

## O que já está pronto
- **Abstrações de Arquitetura:** As interfaces `AuthDataSource` e `UsuarioRemoteDataSource` separam a lógica de negócios da implementação de banco de dados ou nuvem.
- **Modelo de Dados:** A entidade `User` possui os campos padrão (`uid`, `nome`, `email`, `senhaHash`, `tipoUsuario`, `ativo`, `dataCriacao`), perfeitamente compatíveis com a futura coleção `usuarios` do Firestore.

---

## Passo a Passo para Integrar o Firebase

1. **Adicionar o Google Services e dependências no Gradle (`app/build.gradle`):**
   ```groovy
   id 'com.google.gms.google-services'
   
   dependencies {
       implementation platform('com.google.firebase:firebase-bom:32.8.0')
       implementation 'com.google.firebase:firebase-auth-ktx'
       implementation 'com.google.firebase:firebase-firestore-ktx'
   }
   ```
2. **Adicionar o arquivo de configuração:**
   - Colocar o `google-services.json` fornecido pelo administrador/responsável na pasta `app/`.
3. **Criar novas implementações:**
   - Criar `FirebaseAuthDataSource` implementando `AuthDataSource`.
   - Criar `FirestoreUsuarioRemoteDataSource` implementando `UsuarioRemoteDataSource`.
4. **Injeção de Dependências:**
   - Trocar as instâncias locais (`LocalAuthDataSource`, `LocalUsuarioRemoteDataSource`) pelas instâncias do Firebase no container de dependências ou Factory, sem alterar nenhuma linha nas telas (`UI`) ou `ViewModels`.

---

## Estrutura da Coleção "usuarios" no Firestore
- Coleção raiz: `usuarios`
  - Documento ID: `uid` (gerado pelo Firebase Auth)
    - `nome` (String)
    - `email` (String)
    - `tipoUsuario` (String: "ADMINISTRADOR" ou "COMUM")
    - `ativo` (Boolean)
    - `dataCriacao` (Timestamp / Long)

---

## Rascunho de Regras de Segurança do Firestore
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /usuarios/{userId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth != null && 
        (request.auth.uid == userId || get(/databases/$(database)/documents/usuarios/$(request.auth.uid)).data.tipoUsuario == 'ADMINISTRADOR') &&
        !request.resource.data.diff(resource.data).affectedKeys().hasAny(['tipoUsuario', 'ativo']);
    }
  }
}
```
