// Sport&Fit GYM — APK only (not used by the web version).
// Runs before the page: marks the app as installed (hides "Installa l'app")
// and applies the APK home-screen layout (variant C1, Dec 2026).
(function () {
  try { Object.defineProperty(navigator, 'standalone', { get: function () { return true; } }); } catch (e) {}
  var css =
    '#sfInstallBar{display:none!important}' +
    /* language switch: small, right under the status bar */
    '.lang-bar{top:2px!important;right:4px!important;padding:0 4px!important;gap:1px!important}' +
    '.lang-btn{min-height:24px!important;min-width:28px!important;padding:1px 5px!important;font-size:.78rem!important}' +
    '.lang-bar>span{font-size:.8rem!important}.lang-bar>div{height:10px!important}' +
    /* home: bigger logo, title and buttons filling the screen (C1) */
    '.sf-hero-c{padding:30px 14px 4px!important}' +
    '.sf-logo{width:min(400px,92vw)!important;max-height:min(30vh,300px)!important}' +
    '.sf-title-row{max-width:400px!important;margin-top:2vh!important}' +
    '.sf-title span{font-size:min(1.7rem,7vw)!important}' +
    '.sf-sil{height:min(84px,10vh)!important;width:min(48px,6vh)!important}' +
    '.sf-cta{max-width:400px!important;gap:1.3vh!important;margin-top:2.4vh!important}' +
    '.sf-hb{min-height:clamp(50px,7.4vh,70px)!important;font-size:min(1.8rem,7.4vw)!important}';
  function add() {
    if (document.getElementById('sf-apk-css')) return true;
    if (!document.head) return false;
    var s = document.createElement('style');
    s.id = 'sf-apk-css';
    s.textContent = css;
    document.head.appendChild(s);
    return true;
  }
  if (!add()) {
    // <head> does not exist yet at document start: add the style as soon as it appears.
    var mo = new MutationObserver(function () { if (add()) mo.disconnect(); });
    mo.observe(document, { childList: true, subtree: true });
    document.addEventListener('DOMContentLoaded', function () { add(); mo.disconnect(); });
  }
  try { if (typeof sfUpdateInstallBar === 'function') sfUpdateInstallBar(); } catch (e) {}
})();
