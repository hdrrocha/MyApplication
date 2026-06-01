---
name: git-progresso
description: Fluxo disciplinado de Git para salvar o progresso do código com segurança. Use sempre que o usuário pedir para "salvar progresso", "commitar mudanças", "versionar com Git", "fazer commit", "salvar no Git", ou após concluir uma alteração relevante e funcional que deva ser versionada em commits pequenos e bem nomeados.
---

# Salvar progresso com Git (git-progresso)

Sempre que fizer alterações importantes e funcionais no código, use Git para salvar o
progresso. Siga este fluxo **com disciplina**, em português, e nunca pule as etapas de
verificação.

## 1. Antes de alterar / antes de commitar

- Rode `git status` para entender o estado atual do repositório.
- **Nunca trabalhe sem entender o working tree.** Leia o que já está modificado,
  staged e untracked antes de qualquer mudança.
- Se já houver **mudanças do usuário** no working tree (arquivos modificados que você
  não criou nesta sessão), **não sobrescreva nem inclua no commit sem pedir
  confirmação** — pergunte antes (use AskUserQuestion ou uma pergunta direta).

## 2. Após cada mudança relevante e funcional

Antes de commitar, sempre:

1. `git diff` (e `git diff --staged`) para revisar exatamente o que mudou.
2. Rode os **testes relacionados** quando possível. Neste projeto KMP, exporte o JDK do
   Android Studio e rode os testes do módulo `shared` (ver `CLAUDE.md`):
   ```bash
   export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
   ./gradlew :shared:desktopTest
   ```
   Quando fizer sentido, rode o teste específico:
   ```bash
   ./gradlew :shared:desktopTest --tests "com.example.myapplication.<Classe>"
   ```
3. `git status` novamente para confirmar exatamente o que será incluído no commit.

## 3. Regras de commit

- Faça commits **pequenos e bem nomeados** — uma intenção por commit.
- **Nunca faça commit de código quebrado.** Build e testes relevantes devem passar.
- **Nunca faça commit de arquivos sensíveis ou gerados desnecessários:**
  - secrets, `local.properties`, `.env`, chaves/credenciais;
  - `google-services.json`, `GoogleService-Info.plist`;
  - artefatos gerados: `build/`, `.gradle/`, `*.iml`, caches.
  Se algum aparecer no `git status`, **não o adicione** (e considere sugerir o
  `.gitignore`).
- **Antes de cada commit, explique rapidamente** ao usuário o que será commitado
  (arquivos + intenção).
- **Depois do commit, mostre o hash curto + resumo:**
  ```bash
  git log -1 --oneline
  ```

## 4. Padrão de mensagem de commit (Conventional Commits)

Use sempre um destes prefixos:

- `feat:` — nova funcionalidade
- `fix:` — correção de bug
- `refactor:` — refatoração sem mudança de comportamento
- `test:` — testes
- `chore:` — manutenção / infra / build

Inclua o trailer de coautoria conforme a convenção do harness:

```
Co-Authored-By: Claude Opus 4.8 <noreply@anthropic.com>
```

## 5. Tarefas grandes → dividir em commits por etapa

Para mudanças grandes, **não faça um único commit gigante**. Divida em etapas, na ordem:

1. **Preparação / refactor seguro** (sem mudar comportamento)
2. **Mudança principal**
3. **Ajustes de UI**
4. **Testes**
5. **Cleanup**

Cada etapa é um commit próprio, pequeno e verde (testes passando).
