// يبني ملفات محركات البحث والذكاء الاصطناعي من بيانات index.html:
// sitemap.xml و llms.txt و llms-full.txt. يشتغل تلقائياً مع كل تعديل على الدليل (GitHub Actions).
import fs from "node:fs";
import vm from "node:vm";

const SITE = "https://sayyer.rakaztech.com";
const html = fs.readFileSync(new URL("../index.html", import.meta.url), "utf8");

const grab = (name, open, close) => {
  const start = html.indexOf(`const ${name} = ${open}`);
  if (start < 0) return open === "[" ? [] : {};
  let depth = 0, i = html.indexOf(open, start), inStr = null;
  for (; i < html.length; i++) {
    const ch = html[i];
    if (inStr) { if (ch === "\\") { i++; continue; } if (ch === inStr) inStr = null; continue; }
    if (ch === '"' || ch === "'" || ch === "`") { inStr = ch; continue; }
    if (ch === open) depth++;
    else if (ch === close && --depth === 0) break;
  }
  return vm.runInNewContext("(" + html.slice(html.indexOf(open, start), i + 1) + ")");
};

const CATEGORIES = grab("CATEGORIES", "[", "]");
const EXPIRES = grab("EXPIRES", "{", "}");
const IG = grab("IG", "{", "}");
const TAGS = grab("TAGS", "{", "}");
const MENU = grab("MENU", "{", "}");
const MAPQ = grab("MAPQ", "{", "}");
const LAST_UPDATE = (html.match(/const LAST_UPDATE = "([^"]*)"/) || [])[1] || "";

const today = new Date(Date.now() + 3 * 3600e3).toISOString().slice(0, 10);
const nameOf = it => (typeof it === "string" ? it : it.n);
const cats = CATEGORIES.map(c => ({ ...c, items: c.items.filter(it => !EXPIRES[nameOf(it)] || EXPIRES[nameOf(it)] >= today) }));
const total = cats.reduce((s, c) => s + c.items.length, 0);
const maps = n => "https://www.google.com/maps/search/?api=1&query=" + encodeURIComponent((MAPQ[n] || n) + " Kuwait");

// ---------- sitemap.xml ----------
fs.writeFileSync(new URL("../sitemap.xml", import.meta.url),
`<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url><loc>${SITE}/</loc><lastmod>${today}</lastmod><changefreq>weekly</changefreq><priority>1.0</priority></url>
  <url><loc>${SITE}/llms.txt</loc><lastmod>${today}</lastmod><changefreq>weekly</changefreq><priority>0.3</priority></url>
  <url><loc>${SITE}/llms-full.txt</loc><lastmod>${today}</lastmod><changefreq>weekly</changefreq><priority>0.3</priority></url>
</urlset>
`);

// ---------- llms.txt ----------
const intro = `# POV — دليل الكويت (POV Kuwait Guide)

> دليل محدّث باستمرار لأفضل المطاعم والكافيهات والأماكن السياحية وأماكن التمشي في الكويت، من حساب @pov.kw على إنستغرام وتيك توك. فيه ${cats.length} قسم و${total} مكان.
> A continuously updated guide to the best restaurants, cafés, tourist attractions and things to do in Kuwait, curated by @pov.kw (Instagram & TikTok): ${cats.length} categories, ${total} places.

- الموقع / Website: ${SITE}/
- آخر تحديث / Last updated: ${LAST_UPDATE}
- إنستغرام / Instagram: https://www.instagram.com/pov.kw
- تيك توك / TikTok: https://www.tiktok.com/@pov.kw
`;

let short = intro + `\n## الأقسام / Categories\n\n`;
for (const c of cats) short += `- [${c.ar} — ${c.en}](${SITE}/#${c.id}) (${c.items.length}): ${c.items.map(nameOf).join("، ")}\n`;
short += `\n## Optional\n\n- [القائمة الكاملة مع الروابط / Full list with links](${SITE}/llms-full.txt)\n`;
fs.writeFileSync(new URL("../llms.txt", import.meta.url), short);

// ---------- llms-full.txt ----------
let full = intro;
for (const c of cats) {
  full += `\n## ${c.icon} ${c.ar} — ${c.en} (${c.items.length})\n\n`;
  for (const it of c.items) {
    const n = nameOf(it), bits = [];
    if (typeof it !== "string" && it.isNew) bits.push("جديد / New");
    if (TAGS[n]) bits.push(TAGS[n]);
    if (IG[n]) bits.push(`Instagram: https://www.instagram.com/${IG[n]}`);
    if (MENU[n]) bits.push(`Menu: ${MENU[n]}`);
    bits.push(`Map: ${maps(n)}`);
    full += `- **${n}** — ${bits.join(" · ")}\n`;
  }
}
fs.writeFileSync(new URL("../llms-full.txt", import.meta.url), full);
console.log(`ok: ${cats.length} categories, ${total} places, ${today}`);
