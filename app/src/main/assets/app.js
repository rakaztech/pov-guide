// طبقة التطبيق فوق صفحة الدليل: زر القائمة («قيّم التطبيق»)، وعدّ تصفح الأماكن واللايكات لنافذة التقييم.
// الصفحة نفسها ما تتغير: نفس أقسام الموقع وترتيبه وشكله.
(function () {
  if (window.__sayyerApp || !window.SayyerApp) return;
  window.__sayyerApp = true;
  var A = window.SayyerApp;

  // ---------- عدّ التفاعل (لنافذة تقييم جوجل الرسمية) ----------
  var pl = document.getElementById("pl");
  if (pl) {
    var wasOpen = pl.classList.contains("open");
    new MutationObserver(function () {
      var open = pl.classList.contains("open");
      if (open && !wasOpen) A.placeOpened();
      if (!open && wasOpen) A.placeClosed();
      wasOpen = open;
    }).observe(pl, { attributes: true, attributeFilter: ["class"] });
  }
  document.addEventListener("click", function (e) {
    var lb = e.target.closest && e.target.closest(".like");
    if (!lb) return;
    setTimeout(function () { if (lb.classList.contains("pop")) A.placeLiked(); }, 50);
  }, true);

  // ---------- القائمة ----------
  var css = document.createElement("style");
  css.textContent = [
    ".sy-btn{position:absolute;top:14px;right:14px;z-index:5;width:40px;height:40px;border-radius:50%;border:1px solid rgba(245,242,234,.3);background:rgba(255,255,255,.06);color:#f5f2ea;display:grid;place-items:center;cursor:pointer;-webkit-tap-highlight-color:transparent;transition:transform .15s}",
    ".sy-btn:active{transform:scale(.92)}",
    ".sy-ov{position:fixed;inset:0;z-index:9998;background:rgba(29,36,30,.45);opacity:0;pointer-events:none;transition:opacity .25s}",
    ".sy-ov.open{opacity:1;pointer-events:auto}",
    ".sy-sh{position:fixed;left:0;right:0;bottom:0;z-index:9999;background:var(--cream,#f5f2ea);border-radius:22px 22px 0 0;padding:10px 20px 22px;transform:translateY(105%);transition:transform .32s cubic-bezier(.2,.8,.2,1);direction:rtl;max-width:560px;margin:0 auto;font-family:'Tajawal',system-ui,sans-serif;color:#1d241e}",
    ".sy-sh.open{transform:none}",
    ".sy-grab{width:38px;height:5px;border-radius:3px;background:rgba(0,0,0,.15);margin:0 auto 14px}",
    ".sy-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:14px}",
    ".sy-hd b{display:block;font-family:'Sora',system-ui,sans-serif;font-weight:800;font-size:22px;letter-spacing:1px}",
    ".sy-hd small{color:#6b756c;font-size:13px}",
    ".sy-x{width:36px;height:36px;border-radius:50%;border:0;background:rgba(0,0,0,.07);color:#1d241e;font-size:20px;line-height:1;cursor:pointer}",
    ".sy-rate{display:flex;align-items:center;gap:10px;width:100%;height:54px;padding:0 16px;border:0;border-radius:16px;background:#425644;color:#f5f2ea;font:700 16px 'Tajawal',sans-serif;cursor:pointer;transition:transform .15s}",
    ".sy-rate:active{transform:scale(.98)}",
    ".sy-rate .st{color:#c8a46a;font-size:18px}",
    ".sy-rate .ch,.sy-row .ch{margin-inline-start:auto;opacity:.7}",
    ".sy-list{margin-top:14px;background:#fbfaf6;border:1px solid #e3e0d5;border-radius:16px;overflow:hidden}",
    ".sy-row{display:flex;align-items:center;gap:12px;width:100%;height:50px;padding:0 14px;border:0;background:none;font:500 15px 'Tajawal',sans-serif;color:#1d241e;cursor:pointer;text-align:right}",
    ".sy-row+.sy-row{border-top:1px solid #e3e0d5}",
    ".sy-row svg{color:#425644}",
    ".sy-ft{text-align:center;margin-top:18px;color:#6b756c;font-size:11.5px}",
    ".sy-ft .rkz-wrap{margin-bottom:8px}"
  ].join("");
  document.head.appendChild(css);

  var ico = {
    menu: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M4 7h16M4 12h16M4 17h16"/></svg>',
    share: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 15V3M7 8l5-5 5 5"/><path d="M5 12v7a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-7"/></svg>',
    hand: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l7 3v6c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6z"/></svg>',
    chev: '<span class="ch">‹</span>'
  };

  var hero = document.querySelector(".hero");
  if (hero) {
    var b = document.createElement("button");
    b.className = "sy-btn"; b.type = "button"; b.setAttribute("aria-label", "القائمة");
    b.innerHTML = ico.menu;
    hero.appendChild(b);
    b.addEventListener("click", openMenu);
  }

  var ov = document.createElement("div"); ov.className = "sy-ov";
  var sh = document.createElement("div"); sh.className = "sy-sh"; sh.setAttribute("role", "dialog"); sh.setAttribute("aria-label", "القائمة");
  sh.innerHTML =
    '<div class="sy-grab"></div>' +
    '<div class="sy-hd"><div><b>SAYYER</b><small>دليلك الكامل بالكويت</small></div><button class="sy-x" type="button" aria-label="إغلاق">×</button></div>' +
    '<button class="sy-rate" type="button" data-sy="rate"><span class="st">★</span>قيّم التطبيق' + ico.chev + '</button>' +
    '<div class="sy-list">' +
      '<button class="sy-row" type="button" data-sy="share">' + ico.share + 'شارك التطبيق' + ico.chev + '</button>' +
      '<button class="sy-row" type="button" data-sy="privacy">' + ico.hand + 'سياسة الخصوصية' + ico.chev + '</button>' +
    '</div>' +
    '<div class="sy-ft"></div>';
  document.body.appendChild(ov); document.body.appendChild(sh);

  // نفس شارة Powered by Rakaz اللي بأسفل الموقع
  var ft = sh.querySelector(".sy-ft"), rk = document.querySelector("footer .rkz-wrap");
  if (rk) ft.appendChild(rk.cloneNode(true));
  var v = document.createElement("div"); v.textContent = "الإصدار " + A.version(); ft.appendChild(v);

  function openMenu() {
    ov.classList.add("open"); sh.classList.add("open");
    if (location.hash !== "#menu") history.pushState(null, "", "#menu");
  }
  function closeMenu() { ov.classList.remove("open"); sh.classList.remove("open"); }
  function dismiss() { location.hash === "#menu" ? history.back() : closeMenu(); }
  addEventListener("popstate", function () { if (location.hash !== "#menu") closeMenu(); });
  ov.addEventListener("click", dismiss);
  sh.querySelector(".sy-x").addEventListener("click", dismiss);
  sh.addEventListener("click", function (e) {
    var t = e.target.closest("[data-sy]"); if (!t) return;
    var k = t.getAttribute("data-sy");
    if (k === "rate") A.rate(); else if (k === "share") A.share(); else if (k === "privacy") A.privacy();
  });
  // سحب للأسفل يسكّر القائمة
  var y0 = null;
  sh.addEventListener("touchstart", function (e) { y0 = e.touches[0].clientY; }, { passive: true });
  sh.addEventListener("touchend", function (e) { if (y0 !== null && e.changedTouches[0].clientY - y0 > 70) dismiss(); y0 = null; }, { passive: true });
})();
