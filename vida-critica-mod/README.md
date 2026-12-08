# Vida Critica (mod Fabric, 1.21.11, so no cliente)

Quando a vida fica em 3 coracoes (6 de vida) ou menos, as bordas da tela ficam vermelhas e a mira vira vermelha.
Quanto menos vida, mais forte. Cada jogador instala na propria pasta `mods` (precisa do Fabric Loader e do Fabric API).
O servidor nao precisa de nada.

## Comandos (dentro do jogo)
- `/vidacritica borda <cor>`  e  `/vidacritica mira <cor>`: cor por nome (vermelho, azul, verde, amarelo, laranja, roxo, rosa, ciano, branco, preto) ou hexadecimal (`FF0000`).
- `/vidacritica coracoes <n>`: com quantos coracoes comeca (padrao 3).
- `/vidacritica forca <0.1-1>`, `/vidacritica pulso`, `/vidacritica ligar|desligar`, `/vidacritica resetar`.
- `/vidacritica testar`: mostra o efeito por 6 segundos, mesmo com vida cheia.

As opcoes ficam salvas em `config/vidacritica.json`.
