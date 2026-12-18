# SpecKit Studio

**SpecKit Studio** é um plugin open-source para IntelliJ IDEA (e outras IDEs da IntelliJ Platform) que cria uma ponte visual entre o fluxo de **Spec-Driven Development (SDD)** do **Spec Kit**, a CLI `specify` e os seus agentes de IA favoritos.

> ⚠️ **Aviso:** Este é um projeto independente da comunidade, não sendo afiliado ou endossado oficialmente pelo GitHub.

## Funcionalidades (MVP)

- **Tool Window lateral (`SpecKit Studio`):** exibe automaticamente as features encontradas na pasta configurada (padrão `.specify/`) agrupando `constitution.md`, `spec.md`, `plan.md` e `tasks.md`.
- **Abertura rápida:** clique duplo em qualquer artefato para abri-lo diretamente no editor.
- **Auto-refresh via VFS:** a árvore é atualizada automaticamente quando arquivos são criados, editados ou removidos.
- **Pipeline visual na Toolbar:** botões rápidos para `Init`, `Constitution`, `Specify`, `Clarify`, `Plan`, `Tasks` e `Implement`.
- **Integração com a CLI `specify`:** executa comandos em segundo plano com atualização automática dos arquivos.
- **Configuração de execução e Agente de IA:** escolha entre `Shell / Terminal integrado`, `Agente CLI (execução interna)` (Claude Code, Gemini CLI, Codex CLI ou customizado) ou `Apenas copiar (Chat da IDE)`.
- **Configurações por projeto:** em `Settings → Tools → SpecKit Studio`.
