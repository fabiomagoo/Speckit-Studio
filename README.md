# SpecKit Studio

**SpecKit Studio** é um plugin open-source para IntelliJ IDEA (e outras IDEs da IntelliJ Platform) que cria uma ponte visual entre o fluxo de **Spec-Driven Development (SDD)** do **Spec Kit**, a CLI `specify` e os seus agentes de IA favoritos.

> ⚠️ **Aviso:** Este é um projeto independente da comunidade, não sendo afiliado ou endossado oficialmente pelo GitHub.

## Funcionalidades (MVP)

- **Tool Window lateral (`SpecKit Studio`):** exibe automaticamente as features encontradas na pasta configurada (padrão `.specify/`) agrupando `constitution.md`, `spec.md`, `plan.md` e `tasks.md`.
- **Abertura rápida:** clique duplo em qualquer artefato para abri-lo diretamente no editor.
- **Auto-refresh via VFS:** a árvore é atualizada automaticamente quando arquivos são criados, editados ou removidos.
- **Pipeline visual na Toolbar:** botões rápidos para `Init`, `Constitution`, `Specify`, `Clarify`, `Plan`, `Tasks` e `Implement`.
- **Integração com a CLI `specify`:** executa comandos em segundo plano com atualização automática dos arquivos.
- **Envio de prompts para agentes:** copia o comando formatado (`/speckit.<fase>`) para a área de transferência e suporta envio para o terminal integrado, execução interna de agentes CLI (Claude Code, Gemini CLI, Codex CLI ou customizado) ou apenas cópia para o chat da IDE.
- **Configurações por projeto:** em `Settings → Tools → SpecKit Studio`.

## Pré-requisitos

- IntelliJ IDEA (Community ou Ultimate)
- CLI `specify` instalada localmente (opcional para navegação, necessária para o botão `Init`)

## Instalação

### Via JetBrains Marketplace
1. Abra `Settings → Plugins → Marketplace`.
2. Busque por **SpecKit Studio**.
3. Clique em **Install** e reinicie a IDE.

### Instalação manual (arquivo `.zip`)
1. Baixe o `.zip` na aba de *Releases* do repositório.
2. Abra `Settings → Plugins → ⚙️ → Install Plugin from Disk...`.
3. Selecione o arquivo baixado e reinicie a IDE.

## Uso rápido

1. Abra um projeto que contenha a pasta `.specify/` (ou clique em **Init** na barra do plugin para iniciar).
2. Abra a Tool Window **SpecKit Studio** na lateral direita da IDE.
3. Clique duas vezes em qualquer arquivo `.md` para editá-lo.
4. Use os botões da barra superior (`Constitution`, `Specify`, `Clarify`, `Plan`, `Tasks`, `Implement`) para enviar o comando correspondente ao terminal integrado.

## Configuração

Acesse `Settings → Tools → SpecKit Studio` para personalizar:
- **Caminho do executável `specify`** (padrão: `specify`)
- **Pasta raiz das specs** (padrão: `.specify`)
- **Agente padrão** (padrão: `Terminal`)
- **Atualização automática da árvore** (habilitada por padrão)

## Roadmap (Pós-MVP)

- Parser e checklist interativo de `tasks.md` com barra de progresso por feature
- *Line Markers* clicáveis na margem do editor para marcar/desmarcar tarefas
- Preview estruturado de `spec.md` e `plan.md` via Kotlin UI DSL ou JCEF
- Integração direta com o GitHub Copilot Chat

## Como contribuir

Contribuições são muito bem-vindas! Confira o arquivo [CONTRIBUTING.md](CONTRIBUTING.md) para detalhes sobre como configurar o ambiente, rodar os testes e enviar Pull Requests.

## Licença

Distribuído sob a licença **Apache License 2.0**. Consulte o arquivo `LICENSE` para mais informações.
