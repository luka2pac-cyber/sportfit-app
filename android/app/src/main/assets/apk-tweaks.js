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

  // "New version" dialog (design D2). Called by the Android app when a newer APK exists.
  var TXT = {
    it: { title: 'Nuova versione disponibile',
          body: 'È disponibile la versione <b>{v}</b> dell\'app Sport&amp;Fit GYM. Aggiorna per avere gli ultimi programmi e miglioramenti. I tuoi dati restano salvati.',
          ok: 'Aggiorna', later: 'Più tardi' },
    en: { title: 'New version available',
          body: 'Version <b>{v}</b> of the Sport&amp;Fit GYM app is available. Update to get the latest programs and improvements. Your data stays saved.',
          ok: 'Update', later: 'Later' }
  };
  window.sfApkUpdate = function (ver, url) {
    if (document.getElementById('sfApkUpd')) return;
    var l = 'it';
    try { l = (typeof lang !== 'undefined' && lang) || localStorage.getItem('sf_lang') || 'it'; } catch (e) {}
    var t = TXT[l === 'en' ? 'en' : 'it'];
    var F = "font-family:'Saira Condensed','Arial Narrow',sans-serif;font-weight:700;letter-spacing:.06em;text-transform:uppercase;";
    var ov = document.createElement('div');
    ov.id = 'sfApkUpd';
    ov.style.cssText = 'position:fixed;inset:0;background:rgba(0,0,0,.75);z-index:100000;display:flex;align-items:center;justify-content:center;padding:16px';
    ov.innerHTML =
      '<div role="dialog" aria-modal="true" style="width:100%;max-width:340px;background:#0d0d0d;border:1px solid rgba(255,255,255,.18);border-top:3px solid #e3001b;padding:22px 20px 18px;text-align:center;box-shadow:0 14px 40px rgba(0,0,0,.8)">' +
      '<svg viewBox="0 0 24 24" width="38" height="38" style="stroke:#e3001b;fill:none;stroke-width:2.2;stroke-linecap:round;stroke-linejoin:round"><path d="M12 3v12M7 10l5 5 5-5M5 21h14"/></svg>' +
      '<div style="' + F + 'font-size:1.6rem;color:#fff;margin:6px 0 8px">' + t.title + '</div>' +
      '<div style="font-family:Barlow,sans-serif;font-size:.95rem;line-height:1.45;color:rgba(255,255,255,.75)">' + t.body.replace('{v}', String(ver).replace(/[^0-9.]/g, '')) + '</div>' +
      '<div style="margin-top:18px;display:grid;gap:8px">' +
      '<button type="button" id="sfApkUpdOk" style="' + F + 'background:#e3001b;color:#fff;border:none;border-radius:0;font-size:1.35rem;padding:9px;cursor:pointer">' + t.ok + '</button>' +
      '<button type="button" id="sfApkUpdLater" style="' + F + 'background:transparent;color:#fff;border:1px solid #fff;border-radius:0;font-size:1.2rem;padding:7px;cursor:pointer">' + t.later + '</button>' +
      '</div></div>';
    document.body.appendChild(ov);
    document.getElementById('sfApkUpdOk').onclick = function () { ov.remove(); window.location.href = url; };
    document.getElementById('sfApkUpdLater').onclick = function () { ov.remove(); };
  };
})();
