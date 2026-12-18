# Como Contribuir com o SpecKit Studio

Obrigado pelo interesse em contribuir com o **SpecKit Studio**!

## Pré-requisitos de Desenvolvimento
- **IntelliJ IDEA** (Community ou Ultimate)
- **JDK** compatível com a versão alvo do projeto (Java 17 ou Java 21)
- **Plugin DevKit** (já incluso no IntelliJ IDEA)

## Configurando o Ambiente Local

1. Faça um fork do repositório e clone localmente:
   ```bash
   git clone <URL_DO_REPOSITORIO>
   cd speckit-studio

## Executando e Testando
- Testes automatizados: `./gradlew test`
- Sandbox do IntelliJ: `./gradlew runIde`
- Validação de compatibilidade: `./gradlew verifyPlugin`
- Pacote `.zip`: `./gradlew buildPlugin`
