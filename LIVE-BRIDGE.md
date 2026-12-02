# Ponte do site — window.NexusNative

Disponível apenas dentro do app e apenas para páginas das origens confiáveis (HTTPS + host configurado). Em navegador comum o objeto não existe: use um fallback.

## Captura de tela (consentimento pedido na hora)
```js
if (window.NexusNative) {
  window.addEventListener('nexus-capture', e => console.log(e.detail)); // started | denied | stopped | error | unavailable
  NexusNative.startCapture();   // chame num clique; abre o consentimento do Android
  NexusNative.isCapturing();
  NexusNative.stopCapture();
  NexusNative.requestPermissions();
}
```

## Sua bolinha por cima de outros apps (só quando o site pedir)
O app só fornece uma janela transparente e sem moldura por cima dos outros apps; quem desenha, arrasta e redimensiona é a SUA página.

No site principal:
```js
async function ativarBolinha() {
  if (!window.NexusNative) return;
  if (!NexusNative.hasOverlayPermission()) { NexusNative.requestOverlayPermission(); return; } // aguarde 'nexus-overlay'
  NexusNative.showBubbleSized(location.origin + '/?bolinha=1', 72, 72); // tamanho em px CSS (dp)
}
window.addEventListener('nexus-overlay', e => { if (e.detail === 'granted') ativarBolinha(); }); // granted | denied
window.addEventListener('nexus-message', e => console.log('da bolinha:', e.detail));
// NexusNative.sendToBubble(JSON.stringify({...})); NexusNative.hideBubble(); NexusNative.isBubbleOpen();
```

Na página da bolinha (a mesma origem, ex.: /?bolinha=1; use fundo transparente: html,body{background:transparent}):
```js
// window.NexusOverlay existe só dentro da janela flutuante
const el = document.getElementById('bolinha'); let sx, sy, drag = false, moved = false;
el.addEventListener('pointerdown', e => { drag = true; moved = false; sx = e.clientX; sy = e.clientY; el.setPointerCapture(e.pointerId); });
el.addEventListener('pointermove', e => { if (!drag) return; const dx = e.clientX - sx, dy = e.clientY - sy; if (Math.abs(dx) + Math.abs(dy) > 3) moved = true; NexusOverlay.moveBy(dx, dy); });
el.addEventListener('pointerup', () => { drag = false; if (!moved) abrirOuFecharPainel(); });
function abrirOuFecharPainel() { NexusOverlay.resizeTo(300, 420); /* ou volte para 72, 72 */ }
// NexusOverlay.moveTo(x, y); NexusOverlay.resizeTo(w, h); NexusOverlay.send(json); NexusOverlay.close();
window.addEventListener('nexus-message', e => console.log('do app principal:', e.detail));
```

## Variáveis de ambiente (ex.: API de anúncios)
```js
const url = NexusNative.getEnv('ADS_API_URL');   // string vazia se não existir ou se a origem não for confiável
const key = NexusNative.getEnv('ADS_API_KEY');
const todas = JSON.parse(NexusNative.getEnvJson());
// fetch(url, { headers: { Authorization: 'Bearer ' + key } })
```
As variáveis ficam em Recursos nativos → Variáveis de ambiente. Tudo o que está no app pode ser extraído do APK: não use chave secreta.

Observações:
- O Android pede a permissão "Sobrepor outros aplicativos" numa tela do sistema; o site recebe o evento nexus-overlay ao voltar.
- A bolinha só fica viva fora do app enquanto o processo estiver ativo (por exemplo, durante a captura de tela).
- A janela não abre teclado. Tamanhos e deslocamentos são em px CSS (dp).
