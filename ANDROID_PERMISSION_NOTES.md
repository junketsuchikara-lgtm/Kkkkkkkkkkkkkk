# Permissões e serviços

- POST_NOTIFICATIONS: Solicita autorização para notificações no Android 13+.
- WAKE_LOCK: Mantém CPU ativa durante operações definidas.
- RECORD_AUDIO: Grava áudio ou habilita chamadas de voz/vídeo.
- MODIFY_AUDIO_SETTINGS: Altera roteamento e configurações de áudio.
- SYSTEM_ALERT_WINDOW: Autorizar exibição sobre outros apps.

Uma permissão declarada não é autorização concedida. Health Connect precisa da biblioteca/API Health Connect e do fluxo de autorização próprio; as permissões android.permission.health.* não são solicitadas pelo diálogo genérico desta base. Acessibilidade, VPN, leitor de notificações e administração do dispositivo exigem consentimento e implementação específica. Os componentes gerados são pontos de partida.

Tipos de serviço selecionados: mediaProjection. Verifique elegibilidade, regras de tempo e início em segundo plano na documentação Android.
