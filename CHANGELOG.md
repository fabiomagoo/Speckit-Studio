# Changelog

Todas as mudanças notáveis deste projeto serão documentadas neste arquivo.

## [0.1.0] - Em desenvolvimento (MVP)

### Adicionado
- Tool Window lateral **SpecKit Studio** com árvore de features e artefatos Markdown
- Abertura rápida de arquivos `.md` com clique duplo
- Monitoramento automático da pasta `.specify/` via VFS (`BulkFileListener`)
- Execução da CLI `specify init` via `GeneralCommandLine`
- Modos de execução configuráveis: Shell/Terminal integrado, Agente CLI interno (Claude Code, Gemini CLI, Codex CLI, Customizado) e Apenas copiar
- Tela de configurações em `Settings → Tools → SpecKit Studio`
- Testes automatizados de unidade para todos os serviços e listener VFS
