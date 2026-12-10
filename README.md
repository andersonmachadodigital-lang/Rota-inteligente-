# Rota Inteligente — protótipo 0.1

Aplicativo Android demonstrativo com simulador local de corridas.

## Gerar APK pelo GitHub (somente celular)
1. Crie um repositório novo no GitHub.
2. Envie o conteúdo desta pasta para a raiz do repositório (incluindo `.github`).
3. Abra a aba **Actions** e execute **Build Android APK** (ou aguarde o build após o push).
4. Abra a execução concluída e baixe o artefato `rota-inteligente-debug-apk`.
5. Extraia o ZIP do artefato e instale `app-debug.apk`.

## Limitações desta versão
- Não lê notificações nem a tela do Uber.
- Não exibe janela flutuante.
- Os valores de consumo, gasolina e custo operacional são referências iniciais.
- O resultado é uma estimativa, não lucro líquido contábil.
- Não aceita corridas automaticamente.

## Parâmetros de demonstração
- Consumo: 10,75 km/l
- Gasolina: R$ 5,99/l
- Custo operacional de referência: R$ 0,86/km
- Meta bruta: R$ 40/h
- Referência: R$ 2,00/km
