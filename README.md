# دليل POV للكويت — ملف التسليم

## شنو هذا المشروع
صفحة ويب وحدة (index.html) فيها دليل أماكن الكويت لحساب @pov.kw: 9 أقسام و158 مكان.
الفكرة: ينزل فيديو بالإنستغرام/تيك توك، المتابع يكتب كلمة بالكومنت، ويوصله رابط الصفحة بالدايركت عن طريق ManyChat (مع التحقق من الفولو).

## الملفات
- `index.html` — الصفحة كاملة بملف واحد (التصميم، اللوقوات، الصورة كلها داخله). ما تحتاج أي ملف ثاني.

## شلون تعدّل المحتوى
كل البيانات داخل `index.html` في قسم مكتوب عليه «البيانات — عدّل هني بس»:
- `LAST_UPDATE` — تاريخ آخر تحديث (غيّره مع كل تعديل).
- `CATEGORIES` — الأقسام والأماكن. لإضافة مكان: أضف اسمه داخل `items`.
- لتمييز مكان جديد بشارة NEW: اكتبه هكذا `{n:"اسم المكان", isNew:true}`.
- `LOGOS_R` — لوقوات دائرية (من حسابات الأماكن)، و`LOGOS` — لوقوات من المواقع الرسمية. المفتاح هو اسم المكان بالضبط مثل ما هو في `items`، والقيمة صورة base64.
- المكان اللي ما له لوقو يطلع له مربع فيه أول حرفين من اسمه تلقائياً.

## الإنجليزي (EN / ع)
الزائر يختار اللغة من زر EN فوق، وبتطبيق الأندرويد من القائمة بعد. العربي هو الافتراضي، والاختيار ينحفظ بالجهاز. رابط يفتح إنجليزي على طول: `https://sayyerkw.com/?lang=en`
- **قسم جديد:** اكتب `en` داخل `CATEGORIES` مثل باقي الأقسام.
- **مكان جديد اسمه عربي:** أضف اسمه الإنجليزي في `NAME_EN` (أول ملف `index.html`). بدونه يطلع اسمه بالعربي حتى بالإنجليزي. الأماكن اللي اسمها إنجليزي ما تحتاج شي.
- **تصنيف جديد في `TAGS` أو نص جديد بالصفحة:** أضف ترجمته في `UI_EN`.
- قبل أي تعديل خذ آخر نسخة من `index.html` من فرع `main`، عشان ما ينمسح الإنجليزي بنسخة قديمة.

## الهوية
- اللون الأساسي: #425644
- الحساب: @pov.kw (إنستغرام وتيك توك)
- الخطوط: Tajawal للعربي و Sora للإنجليزي

## أماكن بدون لوقو لين الحين (43)
ORU The Roastery، EQ Café، Clay، Fat Cap، Black Tap، The Burger Company، Moo Burger، Wimpy، Maki، Sakura، Bar Fres، Piatti، Riccardo، Delizio، SOLO Pizza Napulitana، Jamawar، Bukhara، Taal، Aventura Mall، Marina Mall، Boulevard Mall، The Walk – Ardiya، Marina Crescent، Winter Wonderland Kuwait، K-Land، Luna Park، MAR by Safir، Mandarino by the Regency، Jon، وكل قسم القهاوي الكويتية والتراثية (14).

## ملاحظات تحتاج مراجعة
- آخر اسم بقسم الترفيه «Jon» يبين ناقص.
- Giulia by Vigonovo عليها لوقو Vigonovo نفسه.
- لوقو WK مأخوذ من حساب wkwk.clips — يتأكد إنه الرسمي.
- Mr. Holmes Bakehouse و Melenzane مكررين بقسمين (مثل اللستة الأصلية).

## النشر
الصفحة منشورة حالياً على:
- https://sayyerkw.com (الرابط المعتمد، دومين محمد عايد بحسابه في Cloudflare)
- https://sayyer.rakaztech.com (الرابط السابق، يظل شغال)
- https://pov.rakaztech.com (الرابط القديم، يظل شغال عشان تطبيقات SAYYER)
- (مستودع GitHub: rakaztech/pov-guide، والدومين عند Namecheap بحساب ركاز)
التحديث على هالروابط يحتاج صلاحية على المستودع. بدونها، ارفع `index.html` على أي استضافة ثانية.

## شلون تكمل بكلود
ارفع `index.html` وهذا الملف بمحادثة جديدة وقول: «هذي صفحة دليل POV، أبي أعدل عليها» واطلب التعديل.

## مهم
لا تمسح ولا تغيّر ملف `CNAME` — هو اللي يربط الصفحة بالدومين sayyerkw.com. أي رفع على فرع `main` يطلع على الموقع خلال دقيقة تقريباً.

## محركات البحث والذكاء الاصطناعي
- داخل `<head>` في `index.html`: وصف الصفحة، كلمات البحث، صورة المشاركة (`og.jpg`) وبيانات منظمة (schema.org). قائمة الأقسام والأماكن للبيانات المنظمة تنبني تلقائياً من `CATEGORIES`.
- `robots.txt` يفتح الموقع لكل محركات البحث والمساعدات الذكية (Google، Bing، ChatGPT، Claude، Perplexity، Apple) ويخفي صفحة الإحصائيات.
- `sitemap.xml` و `llms.txt` و `llms-full.txt` تتحدث تلقائياً مع كل تعديل على `index.html` (ملف `.github/workflows/seo.yml`)، ويتبلّغ Bing عن طريق IndexNow. لا تعدّلها يدوي.
- ملف `eb772ca43067167eaa0f115445938d0a.txt` هو مفتاح IndexNow، لا تمسحه.

## الدومينات
- sayyerkw.com هو الدومين النهائي (دومين محمد عايد بحسابه في Cloudflare). مربوط مباشرة على GitHub Pages عن طريق ملف `CNAME`.
- pov.rakaztech.com و sayyer.rakaztech.com يعرضون نفس الموقع عن طريق Cloudflare Workers (حساب Rakaz Tech) بدون تحويل. لا تشيلهم: تطبيقات SAYYER الحالية مربوطة على pov.rakaztech.com.
- كل الروابط الرسمية داخل الموقع (canonical و og:url و schema و sitemap و robots) لازم تأشر على sayyerkw.com.
