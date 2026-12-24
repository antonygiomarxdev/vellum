package dev.vellum.spike;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.OverScroller;
import android.widget.TextView;

import java.text.Collator;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Data model for the App Library screen. Pure logic, no Views. */
final class Library {

    /** Counts how many times each app was opened from this launcher in the last 7 days. */
    static final class Usage {
        private static final String PREFS = "library_usage";
        private static final String KEY = "events";
        private static final long WEEK_MS = 7L * 24L * 3600L * 1000L;

        private final Context context;

        Usage(Context context) {
            this.context = context;
        }

        void record(ComponentName comp) {
            if (comp == null || context == null) {
                return;
            }
            try {
                String flat = comp.flattenToString();
                if (flat == null || flat.isEmpty()) {
                    return;
                }
                long now = System.currentTimeMillis();
                String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .getString(KEY, "");
                StringBuilder sb = new StringBuilder();
                if (raw != null && !raw.isEmpty()) {
                    String[] lines = raw.split("\n");
                    for (int i = 0; i < lines.length; i++) {
                        String line = lines[i];
                        int sep = separatorOf(line);
                        if (sep < 0) {
                            continue;
                        }
                        long t = timeOf(line);
                        if (t < 0 || now - t > WEEK_MS) {
                            continue;
                        }
                        if (sb.length() > 0) {
                            sb.append('\n');
                        }
                        sb.append(line.substring(0, sep)).append('|').append(t);
                    }
                }
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(flat).append('|').append(now);
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit().putString(KEY, sb.toString()).apply();
            } catch (Throwable t) {
                // Never crash the launcher because of usage bookkeeping.
            }
        }

        Map<ComponentName, Integer> counts() {
            Map<ComponentName, Integer> out = new HashMap<ComponentName, Integer>();
            if (context == null) {
                return out;
            }
            try {
                String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .getString(KEY, "");
                if (raw == null || raw.isEmpty()) {
                    return out;
                }
                long now = System.currentTimeMillis();
                String[] lines = raw.split("\n");
                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i];
                    int sep = separatorOf(line);
                    if (sep < 0) {
                        continue;
                    }
                    long t = timeOf(line);
                    if (t < 0 || now - t > WEEK_MS) {
                        continue;
                    }
                    ComponentName comp =
                            ComponentName.unflattenFromString(line.substring(0, sep));
                    if (comp == null) {
                        continue;
                    }
                    Integer cur = out.get(comp);
                    out.put(comp, cur == null ? Integer.valueOf(1)
                            : Integer.valueOf(cur.intValue() + 1));
                }
            } catch (Throwable t) {
                // Return whatever was collected so far.
            }
            return out;
        }

        private static int separatorOf(String line) {
            if (line == null) {
                return -1;
            }
            int i = line.lastIndexOf('|');
            if (i <= 0 || i >= line.length() - 1) {
                return -1;
            }
            return i;
        }

        private static long timeOf(String line) {
            int i = separatorOf(line);
            if (i < 0) {
                return -1L;
            }
            try {
                long t = Long.parseLong(line.substring(i + 1).trim());
                return t < 0L ? -1L : t;
            } catch (NumberFormatException e) {
                return -1L;
            }
        }
    }

    static final class Entry {
        final LauncherActivityInfo info;
        final ComponentName comp;
        final String label;
        final int category;
        final long installTime;
        final int count;

        Entry(LauncherActivityInfo info, ComponentName comp, String label, int category,
                long installTime, int count) {
            this.info = info;
            this.comp = comp;
            this.label = label;
            this.category = category;
            this.installTime = installTime;
            this.count = count;
        }
    }

    static final class Hit {
        final Entry entry;
        final Rect bounds;

        Hit(Entry entry, Rect bounds) {
            this.entry = entry;
            this.bounds = bounds;
        }
    }

    static final class Container {
        final String title;
        final int category;
        final List<Entry> entries;

        Container(String title, int category, List<Entry> entries) {
            this.title = title;
            this.category = category;
            this.entries = entries;
        }
    }

    static final class Model {
        static final int CAT_GAME = 0;
        static final int CAT_AUDIO = 1;
        static final int CAT_VIDEO = 2;
        static final int CAT_IMAGE = 3;
        static final int CAT_SOCIAL = 4;
        static final int CAT_NEWS = 5;
        static final int CAT_MAPS = 6;
        static final int CAT_PRODUCTIVITY = 7;
        static final int CAT_ACCESSIBILITY = 8;
        static final int CAT_OTHER = 9;

        static final String[] CATEGORY_TITLES = {
                "Juegos",
                "M\u00fasica",
                "Video",
                "Fotos",
                "Social",
                "Noticias",
                "Viajes",
                "Productividad",
                "Accesibilidad",
                "Otras"
        };

        static final String[] LETTERS = {
                "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
                "N", "\u00d1", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "#"
        };

        private static final Pattern MARKS = Pattern.compile("\\p{M}+");
        private static final Collator COLLATOR = createCollator();

        private static final Comparator<Entry> CMP_AZ = new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                boolean ha = "#".equals(letterOf(a.label));
                boolean hb = "#".equals(letterOf(b.label));
                if (ha != hb) {
                    return ha ? 1 : -1;
                }
                int c = COLLATOR.compare(a.label, b.label);
                if (c != 0) {
                    return c;
                }
                return flat(a).compareTo(flat(b));
            }
        };

        private static final Comparator<Entry> CMP_COUNT = new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.count != b.count) {
                    return a.count > b.count ? -1 : 1;
                }
                int c = COLLATOR.compare(a.label, b.label);
                if (c != 0) {
                    return c;
                }
                return flat(a).compareTo(flat(b));
            }
        };

        private static final Comparator<Entry> CMP_NEWEST = new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.installTime != b.installTime) {
                    return a.installTime > b.installTime ? -1 : 1;
                }
                int c = COLLATOR.compare(a.label, b.label);
                if (c != 0) {
                    return c;
                }
                return flat(a).compareTo(flat(b));
            }
        };

        final List<Entry> entriesAz;
        final List<Container> containers;
        private final String[] normAz;

        Model(List<LauncherActivityInfo> apps, Map<ComponentName, Integer> counts) {
            List<Entry> all = new ArrayList<Entry>();
            if (apps != null) {
                for (int i = 0; i < apps.size(); i++) {
                    LauncherActivityInfo info = apps.get(i);
                    if (info == null) {
                        continue;
                    }
                    ComponentName comp;
                    try {
                        comp = info.getComponentName();
                    } catch (Throwable t) {
                        comp = null;
                    }
                    if (comp == null) {
                        continue;
                    }
                    String label = labelFor(info, comp);
                    int category = categoryFor(info);
                    long installTime;
                    try {
                        installTime = info.getFirstInstallTime();
                    } catch (Throwable t) {
                        installTime = 0L;
                    }
                    int count = 0;
                    if (counts != null) {
                        Integer v = counts.get(comp);
                        if (v != null) {
                            count = v.intValue();
                        }
                    }
                    all.add(new Entry(info, comp, label, category, installTime, count));
                }
            }

            List<Entry> az = new ArrayList<Entry>(all);
            Collections.sort(az, CMP_AZ);
            entriesAz = az;
            String[] norms = new String[az.size()];
            for (int i = 0; i < az.size(); i++) {
                norms[i] = normalize(az.get(i).label);
            }
            normAz = norms;

            List<Container> cs = new ArrayList<Container>();

            List<Entry> suggested = new ArrayList<Entry>();
            for (int i = 0; i < all.size(); i++) {
                Entry e = all.get(i);
                if (e.count > 0) {
                    suggested.add(e);
                }
            }
            if (!suggested.isEmpty()) {
                Collections.sort(suggested, CMP_COUNT);
                int n = Math.min(4, suggested.size());
                cs.add(new Container("Sugerencias", -1,
                        new ArrayList<Entry>(suggested.subList(0, n))));
            }

            if (!all.isEmpty()) {
                List<Entry> recent = new ArrayList<Entry>(all);
                Collections.sort(recent, CMP_NEWEST);
                int n = Math.min(4, recent.size());
                cs.add(new Container("Agregadas recientemente", -1,
                        new ArrayList<Entry>(recent.subList(0, n))));
            }

            for (int c = 0; c < CATEGORY_TITLES.length; c++) {
                List<Entry> group = new ArrayList<Entry>();
                for (int i = 0; i < all.size(); i++) {
                    Entry e = all.get(i);
                    if (e.category == c) {
                        group.add(e);
                    }
                }
                if (group.isEmpty()) {
                    continue;
                }
                Collections.sort(group, CMP_COUNT);
                cs.add(new Container(CATEGORY_TITLES[c], c, group));
            }

            containers = cs;
        }

        List<Entry> filter(String query) {
            String nq = normalize(query);
            if (nq.isEmpty()) {
                return entriesAz;
            }
            List<Entry> first = new ArrayList<Entry>();
            List<Entry> rest = new ArrayList<Entry>();
            for (int i = 0; i < entriesAz.size(); i++) {
                String nl = normAz[i];
                if (nl.startsWith(nq)) {
                    first.add(entriesAz.get(i));
                } else if (matchesNormalized(nl, nq)) {
                    rest.add(entriesAz.get(i));
                }
            }
            first.addAll(rest);
            return first;
        }

        static String normalize(String s) {
            if (s == null) {
                return "";
            }
            String n = Normalizer.normalize(s, Normalizer.Form.NFD);
            n = MARKS.matcher(n).replaceAll("");
            return n.toLowerCase(Locale.ROOT).trim();
        }

        static boolean matches(String label, String query) {
            String nq = normalize(query);
            if (nq.isEmpty()) {
                return true;
            }
            return matchesNormalized(normalize(label), nq);
        }

        private static boolean matchesNormalized(String nl, String nq) {
            if (nl.startsWith(nq)) {
                return true;
            }
            for (int i = 1; i < nl.length(); i++) {
                if (Character.isLetterOrDigit(nl.charAt(i - 1))) {
                    continue;
                }
                if (nl.startsWith(nq, i)) {
                    return true;
                }
            }
            return false;
        }

        static String letterOf(String label) {
            if (label == null) {
                return "#";
            }
            String trimmed = label.trim();
            if (trimmed.isEmpty()) {
                return "#";
            }
            char c = trimmed.charAt(0);
            if (c == '\u00d1' || c == '\u00f1') {
                return "\u00d1";
            }
            String n = normalize(String.valueOf(c));
            if (n.length() == 1) {
                char x = n.charAt(0);
                if (x >= 'a' && x <= 'z') {
                    return String.valueOf((char) (x - 'a' + 'A'));
                }
            }
            return "#";
        }

        private static Collator createCollator() {
            Collator c = Collator.getInstance(new Locale("es"));
            c.setStrength(Collator.PRIMARY);
            return c;
        }

        private static String flat(Entry e) {
            if (e == null || e.comp == null) {
                return "";
            }
            String s = e.comp.flattenToString();
            return s == null ? "" : s;
        }

        private static String labelFor(LauncherActivityInfo info, ComponentName comp) {
            try {
                CharSequence cs = info.getLabel();
                if (cs != null) {
                    String s = cs.toString();
                    if (!s.isEmpty()) {
                        return s;
                    }
                }
            } catch (Throwable t) {
                // Fall back to the package name below.
            }
            String pkg = comp.getPackageName();
            return pkg == null ? "" : pkg;
        }

        private static int categoryFor(LauncherActivityInfo info) {
            try {
                ApplicationInfo ai = info.getApplicationInfo();
                if (ai == null) {
                    return CAT_OTHER;
                }
                switch (ai.category) {
                    case ApplicationInfo.CATEGORY_GAME:
                        return CAT_GAME;
                    case ApplicationInfo.CATEGORY_AUDIO:
                        return CAT_AUDIO;
                    case ApplicationInfo.CATEGORY_VIDEO:
                        return CAT_VIDEO;
                    case ApplicationInfo.CATEGORY_IMAGE:
                        return CAT_IMAGE;
                    case ApplicationInfo.CATEGORY_SOCIAL:
                        return CAT_SOCIAL;
                    case ApplicationInfo.CATEGORY_NEWS:
                        return CAT_NEWS;
                    case ApplicationInfo.CATEGORY_MAPS:
                        return CAT_MAPS;
                    case ApplicationInfo.CATEGORY_PRODUCTIVITY:
                        return CAT_PRODUCTIVITY;
                    case ApplicationInfo.CATEGORY_ACCESSIBILITY:
                        return CAT_ACCESSIBILITY;
                    default:
                        return CAT_OTHER;
                }
            } catch (Throwable t) {
                return CAT_OTHER;
            }
        }
    }

    // ------------------------------------------------------------------
    // App Library page (views)
    // ------------------------------------------------------------------

    static final class NamedIcon extends View {
        private final Look look;
        private final Entry entry;
        private final int iconSide;
        private final int iconLeft;
        private final float pressRadius;
        private final float textBaseline;
        private final String name;
        private final Paint bitmapPaint =
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dstRect = new RectF();
        private final RectF pressRect = new RectF();
        private Bitmap bitmap;

        NamedIcon(Look look, Entry entry, int iconSide, int viewWidth, int viewHeight) {
            super(look);
            this.look = look;
            this.entry = entry;
            this.iconSide = iconSide;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;

            iconLeft = (viewWidth - iconSide) / 2;
            int shadowMargin = look.shadowMargin();
            int baseSide = look.iconSide();
            float scale = baseSide > 0 ? (float) iconSide / (float) baseSide : 1f;
            float margin = shadowMargin * scale;
            dstRect.set(iconLeft - margin, -margin,
                    iconLeft + iconSide + margin, iconSide + margin);

            pressRadius = iconSide * 0.25f;
            pressPaint.setColor(0x4D000000);
            pressRect.set(iconLeft, 0f, iconLeft + iconSide, iconSide);

            namePaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 12f, dm));
            namePaint.setTypeface(look.typeface(500));
            namePaint.setColor(Color.WHITE);
            namePaint.setTextAlign(Paint.Align.CENTER);
            namePaint.setAntiAlias(true);
            namePaint.setShadowLayer(3f * density, 0f, 1f * density, 0x66000000);
            Paint.FontMetrics fm = namePaint.getFontMetrics();
            textBaseline = iconSide + 6f * density - fm.ascent;

            String raw = entry.label == null ? "" : entry.label;
            float avail = Math.max(0f, viewWidth - 8f * density);
            CharSequence ellipsized = TextUtils.ellipsize(raw, namePaint, avail,
                    TextUtils.TruncateAt.END);
            name = ellipsized == null ? "" : ellipsized.toString();

            setClickable(true);
            setContentDescription(entry.label);
            setOnClickListener(
                    v -> look.launch(this, entry.comp, iconLeft, 0, iconSide, iconSide));
            bitmap = look.iconBitmap(entry.comp, entry.info, this::onIconReady);
        }

        private void onIconReady() {
            Bitmap b = look.iconBitmap(entry.comp, entry.info, this::onIconReady);
            if (b != null) {
                bitmap = b;
            }
            invalidate();
        }

        Entry entry() {
            return entry;
        }

        Rect iconScreenRect() {
            int[] loc = new int[2];
            getLocationOnScreen(loc);
            return new Rect(loc[0] + iconLeft, loc[1],
                    loc[0] + iconLeft + iconSide, loc[1] + iconSide);
        }

        @Override
        public void setPressed(boolean pressed) {
            boolean wasPressed = isPressed();
            super.setPressed(pressed);
            if (wasPressed != pressed) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Bitmap b = bitmap;
            if (b != null && !b.isRecycled()) {
                canvas.drawBitmap(b, null, dstRect, bitmapPaint);
            }
            if (isPressed()) {
                canvas.drawRoundRect(pressRect, pressRadius, pressRadius, pressPaint);
            }
            if (name != null && !name.isEmpty()) {
                canvas.drawText(name, getWidth() * 0.5f, textBaseline, namePaint);
            }
        }
    }

    static final class CategoryCover extends FrameLayout {
        private final Look look;
        private final Page page;
        private ScrollLayer scroll;
        private final Paint bitmapPaint =
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint measureTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix backdropMatrix = new Matrix();
        private final RectF srcRect = new RectF();
        private final RectF dstRect = new RectF();
        private final int[] loc = new int[2];
        private final int[] originLoc = new int[2];
        private final float density;
        private final float ascent;
        private final float titleBlockH;
        private final float nameLineHeight;

        private Bitmap backdrop;
        private String title = "";
        private float titleTop;
        private float titleBaseline;
        private int width;
        private int height;
        private int topInset;
        private int bottomInset;
        private float gridLeft;
        private float colPitch;
        private float rowPitch;
        private boolean open;
        private float contentScale = 1f;
        private float pivotXInCover;
        private float pivotYInCover;
        private ValueAnimator animator;

        private final Animator.AnimatorListener animatorListener =
                new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animation) {
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        // Ignore ends from cancelled animators (animator was cleared first).
                        if (animation != animator) {
                            return;
                        }
                        animator = null;
                        if (open) {
                            setAlpha(1f);
                            contentScale = 1f;
                            scroll.setScaleX(1f);
                            scroll.setScaleY(1f);
                            invalidate();
                        } else {
                            resetClosed();
                        }
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                    }

                    @Override
                    public void onAnimationRepeat(Animator animation) {
                    }
                };

        private final ValueAnimator.AnimatorUpdateListener updateListener =
                anim -> {
                    float f = (float) anim.getAnimatedValue();
                    float frac = open ? f : 1f - f;
                    setAlpha(frac);
                    float s = 0.85f + 0.15f * frac;
                    contentScale = s;
                    scroll.setScaleX(s);
                    scroll.setScaleY(s);
                    invalidate();
                };

        CategoryCover(Look look, Page page) {
            super(look);
            this.look = look;
            this.page = page;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            density = dm.density;

            titlePaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 26f, dm));
            titlePaint.setTypeface(look.typeface(600));
            titlePaint.setColor(Color.WHITE);
            titlePaint.setTextAlign(Paint.Align.CENTER);
            titlePaint.setAntiAlias(true);
            Paint.FontMetrics fm = titlePaint.getFontMetrics();
            ascent = fm.ascent;
            titleBlockH = fm.descent - fm.ascent;
            titleTop = 12f * density;
            titleBaseline = titleTop - ascent;

            measureTextPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 12f, dm));
            measureTextPaint.setTypeface(look.typeface(500));
            Paint.FontMetrics nfm = measureTextPaint.getFontMetrics();
            nameLineHeight = nfm.descent - nfm.ascent;

            scroll = new ScrollLayer(look);
            scroll.setClipChildren(false);
            addView(scroll);
            setWillNotDraw(false);
            setClipChildren(false);
            setClickable(true);
            setOnClickListener(v -> close(true));
            scroll.setOnClickListener(v -> close(true));
            setVisibility(GONE);
        }

        void setBackdrop(Bitmap blurred, int winW, int winH) {
            backdrop = blurred;
            if (blurred != null && winW > 0 && winH > 0) {
                srcRect.set(0f, 0f, (float) blurred.getWidth(), (float) blurred.getHeight());
                dstRect.set(0f, 0f, (float) winW, (float) winH);
                backdropMatrix.setRectToRect(srcRect, dstRect, Matrix.ScaleToFit.FILL);
            } else {
                backdropMatrix.reset();
            }
            invalidate();
        }

        void setGeometry(int width, int height, int topInset, int bottomInset,
                float gridLeft, float colPitch, float rowPitch) {
            this.width = width;
            this.height = height;
            this.topInset = topInset;
            this.bottomInset = bottomInset;
            this.gridLeft = gridLeft;
            this.colPitch = colPitch;
            this.rowPitch = rowPitch;
            titleTop = topInset + 12f * density;
            titleBaseline = titleTop - ascent;
        }

        boolean isOpen() {
            return open;
        }

        void open(Container c, View origin) {
            if (c == null) {
                return;
            }
            title = c.title == null ? "" : c.title;
            cancelAnimator();
            scroll.removeAllViews();
            scroll.scrollTo(0, 0);

            List<Entry> entries = c.entries;
            int n = entries == null ? 0 : entries.size();
            int iconSide = look.iconSide();
            int viewWidth = Math.round(colPitch);
            int viewHeight = iconSide + Math.round(6f * density)
                    + (int) Math.ceil(nameLineHeight) + Math.round(4f * density);
            float firstRowTop = titleBlockH + 18f * density;

            int rows = (n + 3) / 4;
            int[][] rects = new int[n][4];
            for (int i = 0; i < n; i++) {
                Entry e = entries.get(i);
                NamedIcon icon = new NamedIcon(look, e, iconSide, viewWidth, viewHeight);
                int col = i % 4;
                int row = i / 4;
                float xF = gridLeft + col * colPitch + iconSide * 0.5f - colPitch * 0.5f;
                int x = Math.round(xF);
                int top = Math.round(firstRowTop + row * rowPitch);
                rects[i][0] = x;
                rects[i][1] = top;
                rects[i][2] = x + viewWidth;
                rects[i][3] = top + viewHeight;
                scroll.addView(icon);
            }
            scroll.setChildRects(rects);
            scroll.setFade(Math.round(titleBlockH),
                    Math.round(titleBlockH + 24f * density));
            int lastRowBottom = rows > 0
                    ? Math.round(firstRowTop + (rows - 1) * rowPitch) + viewHeight
                    : Math.round(firstRowTop);
            scroll.setContentHeight(
                    lastRowBottom + bottomInset + Math.round(24f * density));

            setVisibility(VISIBLE);
            int w = width;
            int h = height;
            measure(MeasureSpec.makeMeasureSpec(Math.max(0, w), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, h), MeasureSpec.EXACTLY));
            layout(0, 0, w, h);

            getLocationInWindow(loc);
            float px;
            float py;
            if (origin != null) {
                origin.getLocationInWindow(originLoc);
                px = originLoc[0] - loc[0] + origin.getWidth() * 0.5f;
                py = originLoc[1] - loc[1] + origin.getHeight() * 0.5f;
            } else {
                px = w * 0.5f;
                py = h * 0.5f;
            }
            pivotXInCover = px;
            pivotYInCover = py;
            // Cover itself never scales: only the background fades at full size.
            setScaleX(1f);
            setScaleY(1f);
            setPivotX(px);
            setPivotY(py);
            setAlpha(0f);
            // The scroll child scales around the origin's center in its own coords.
            scroll.setPivotX(px);
            scroll.setPivotY(py - Math.round(titleTop));
            contentScale = 0.85f;
            scroll.setScaleX(0.85f);
            scroll.setScaleY(0.85f);
            open = true;
            startAnimator();
            requestLayout();
            invalidate();
        }

        private void cancelAnimator() {
            ValueAnimator a = animator;
            animator = null;
            if (a != null) {
                a.cancel();
            }
        }

        private void startAnimator() {
            cancelAnimator();
            ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
            a.setDuration(220);
            a.addUpdateListener(updateListener);
            a.addListener(animatorListener);
            animator = a;
            a.start();
        }

        private void resetClosed() {
            setVisibility(GONE);
            setScaleX(1f);
            setScaleY(1f);
            setAlpha(1f);
            contentScale = 1f;
            scroll.setScaleX(1f);
            scroll.setScaleY(1f);
            scroll.removeAllViews();
        }

        void close(boolean animate) {
            if (!open) {
                return;
            }
            open = false;
            cancelAnimator();
            if (animate) {
                startAnimator();
            } else {
                resetClosed();
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
            int top = Math.round(titleTop);
            scroll.measure(
                    MeasureSpec.makeMeasureSpec(Math.max(0, w), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, h - top), MeasureSpec.EXACTLY));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int top = Math.round(titleTop);
            scroll.layout(0, top, r - l, b - t);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Bitmap b = backdrop;
            if (b != null && !b.isRecycled()) {
                // The cover fills the window. Its place on screen is that of the opening animation.
                canvas.drawBitmap(b, backdropMatrix, bitmapPaint);
                canvas.drawColor(0x73000000);
            } else {
                canvas.drawColor(0xCC16120F);
            }
            if (title != null && !title.isEmpty()) {
                canvas.save();
                canvas.scale(contentScale, contentScale, pivotXInCover, pivotYInCover);
                canvas.drawText(title, getWidth() * 0.5f, titleBaseline, titlePaint);
                canvas.restore();
            }
        }
    }

    static final class RowView extends View {
        private final Look look;
        private final int m;
        private final int windowWidth;
        private final int iconPx;
        private final float textX;
        private final float fontCenter;
        private final Paint bitmapPaint =
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sepPaint = new Paint();
        private final TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dstRect = new RectF();
        private Entry entry;
        private Bitmap bitmap;
        private String name = "";
        private float iconTop;
        private float nameBaseline;

        RowView(Look look, int m, int windowWidth) {
            super(look);
            this.look = look;
            this.m = m;
            this.windowWidth = windowWidth;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;
            iconPx = Math.round(40f * density);
            textX = m + iconPx + 14f * density;
            int baseSide = look.iconSide();
            float scale = baseSide > 0 ? (float) iconPx / (float) baseSide : 1f;
            float margin = look.shadowMargin() * scale;
            dstRect.set(-margin, -margin, iconPx + margin, iconPx + margin);

            namePaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 17f, dm));
            namePaint.setTypeface(look.typeface(400));
            namePaint.setColor(Color.WHITE);
            namePaint.setTextAlign(Paint.Align.LEFT);
            Paint.FontMetrics fm = namePaint.getFontMetrics();
            fontCenter = (fm.ascent + fm.descent) * 0.5f;

            pressPaint.setColor(0x14FFFFFF);
            pressPaint.setStyle(Paint.Style.FILL);
            sepPaint.setColor(0x1FFFFFFF);
            sepPaint.setStyle(Paint.Style.FILL);
            sepPaint.setAntiAlias(false);

            setClickable(true);
            setOnClickListener(v -> {
                Entry e = entry;
                if (e == null) {
                    return;
                }
                int h = getHeight();
                look.launch(this, e.comp, m, (h - iconPx) / 2, iconPx, iconPx);
            });
        }

        Entry entry() {
            return entry;
        }

        Rect iconScreenRect() {
            int[] loc = new int[2];
            getLocationOnScreen(loc);
            int top = loc[1] + (getHeight() - iconPx) / 2;
            return new Rect(loc[0] + m, top, loc[0] + m + iconPx, top + iconPx);
        }

        void bind(Entry e) {
            entry = e;
            bitmap = null;
            if (e == null) {
                name = "";
                setContentDescription(null);
                invalidate();
                return;
            }
            setContentDescription(e.label);
            if (getWidth() > 0) {
                updateName();
            }
            final Entry bound = e;
            bitmap = look.iconBitmap(e.comp, e.info, () -> onIconReady(bound));
            invalidate();
        }

        private void onIconReady(Entry bound) {
            if (entry != bound) {
                return;
            }
            Bitmap b = look.iconBitmap(bound.comp, bound.info, () -> onIconReady(bound));
            if (b != null) {
                bitmap = b;
            }
            invalidate();
        }

        private void updateName() {
            Entry e = entry;
            int w = getWidth();
            if (e == null || w <= 0) {
                return;
            }
            float avail = Math.max(0f, w - textX - m);
            String raw = e.label == null ? "" : e.label;
            CharSequence ellipsized = TextUtils.ellipsize(raw, namePaint, avail,
                    TextUtils.TruncateAt.END);
            name = ellipsized == null ? "" : ellipsized.toString();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            iconTop = (h - iconPx) * 0.5f;
            nameBaseline = h * 0.5f - fontCenter;
            if (w > 0) {
                updateName();
            }
        }

        @Override
        public void setPressed(boolean pressed) {
            boolean wasPressed = isPressed();
            super.setPressed(pressed);
            if (wasPressed != pressed) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            canvas.save();
            canvas.translate(m, iconTop);
            Bitmap b = bitmap;
            if (b != null && !b.isRecycled()) {
                canvas.drawBitmap(b, null, dstRect, bitmapPaint);
            }
            canvas.restore();
            if (!name.isEmpty()) {
                canvas.drawText(name, textX, nameBaseline, namePaint);
            }
            canvas.drawRect(textX, h - 1f, w - m, (float) h, sepPaint);
            if (isPressed()) {
                canvas.drawRect(0f, 0f, (float) w, (float) h, pressPaint);
            }
        }
    }

    static final class HeaderRowView extends View {
        private final int m;
        private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final float fontCenter;
        private String letter = "";
        private float baseline;

        HeaderRowView(Look look, int m, int windowWidth) {
            super(look);
            this.m = m;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            paint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 13f, dm));
            paint.setTypeface(look.typeface(600));
            paint.setColor(0x8CFFFFFF);
            paint.setTextAlign(Paint.Align.LEFT);
            Paint.FontMetrics fm = paint.getFontMetrics();
            fontCenter = (fm.ascent + fm.descent) * 0.5f;
            setClickable(false);
        }

        void bind(String l) {
            letter = l == null ? "" : l;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            baseline = h * 0.5f - fontCenter;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!letter.isEmpty()) {
                canvas.drawText(letter, m, baseline, paint);
            }
        }
    }

    static final class IndexBar extends View {
        interface OnLetter {
            void onLetter(String letter);
        }

        private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final float[] ys = new float[Model.LETTERS.length];
        private float cellH;
        private float colTop;
        private int activeIndex = -1;
        private OnLetter onLetter;

        IndexBar(Look look) {
            super(look);
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            density = dm.density;
            paint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 11f, dm));
            paint.setTypeface(look.typeface(600));
            paint.setColor(0xFFFF8A5B);
            paint.setTextAlign(Paint.Align.CENTER);
            setContentDescription("\u00cdndice");
        }

        void setOnLetter(OnLetter l) {
            onLetter = l;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            int n = Model.LETTERS.length;
            cellH = Math.min(n > 0 ? (float) h / n : 0f, 18f * density);
            colTop = (h - cellH * n) * 0.5f;
            Paint.FontMetrics fm = paint.getFontMetrics();
            float centerOff = (fm.ascent + fm.descent) * 0.5f;
            for (int i = 0; i < n; i++) {
                ys[i] = colTop + i * cellH + cellH * 0.5f - centerOff;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            for (int i = 0; i < Model.LETTERS.length; i++) {
                canvas.drawText(Model.LETTERS[i], cx, ys[i], paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                activeIndex = -1;
            }
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                int n = Model.LETTERS.length;
                if (cellH > 0f) {
                    int idx = (int) Math.floor((ev.getY() - colTop) / cellH);
                    if (idx < 0) {
                        idx = 0;
                    } else if (idx >= n) {
                        idx = n - 1;
                    }
                    if (idx != activeIndex) {
                        activeIndex = idx;
                        if (onLetter != null) {
                            onLetter.onLetter(Model.LETTERS[idx]);
                        }
                    }
                }
            }
            return true;
        }
    }

    static final class ListPanel extends FrameLayout {
        private final Look look;
        private final Page page;
        private final int windowWidth;
        private final int m;
        private final int indexWidth;
        private final ListView list;
        private final IndexBar index;
        private final TextView empty;
        private final List<Object> rows = new ArrayList<Object>();
        private final Map<String, Integer> firstPosOfLetter =
                new HashMap<String, Integer>();
        private final BaseAdapter adapter;
        private Model model;
        private String currentQuery = "";

        ListPanel(Look look, Page page, int windowWidth) {
            super(look);
            this.look = look;
            this.page = page;
            this.windowWidth = windowWidth;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;
            m = Math.round(0.055f * windowWidth);
            indexWidth = Math.round(28f * density);
            final int headerH = Math.round(28f * density);
            final int rowH = Math.round(60f * density);
            final int padBottom = Math.round(12f * density);

            list = new ListView(look);
            list.setDivider(null);
            list.setDividerHeight(0);
            list.setSelector(new ColorDrawable(Color.TRANSPARENT));
            list.setCacheColorHint(Color.TRANSPARENT);
            list.setOverScrollMode(View.OVER_SCROLL_NEVER);
            list.setVerticalScrollBarEnabled(false);
            list.setBackgroundColor(Color.TRANSPARENT);
            list.setClipToPadding(false);
            list.setPadding(0, 0, 0, padBottom);
            list.setFocusable(false);
            list.setFocusableInTouchMode(false);

            adapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    return rows.size();
                }

                @Override
                public Object getItem(int position) {
                    return rows.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public int getViewTypeCount() {
                    return 2;
                }

                @Override
                public int getItemViewType(int position) {
                    return rows.get(position) instanceof String ? 0 : 1;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    Object item = rows.get(position);
                    if (item instanceof String) {
                        HeaderRowView v;
                        if (convertView instanceof HeaderRowView) {
                            v = (HeaderRowView) convertView;
                        } else {
                            v = new HeaderRowView(look, m, windowWidth);
                            v.setLayoutParams(new AbsListView.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, headerH));
                        }
                        v.bind((String) item);
                        return v;
                    }
                    RowView v;
                    if (convertView instanceof RowView) {
                        v = (RowView) convertView;
                    } else {
                        v = new RowView(look, m, windowWidth);
                        v.setLayoutParams(new AbsListView.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, rowH));
                    }
                    v.bind((Entry) item);
                    return v;
                }
            };
            list.setAdapter(adapter);

            index = new IndexBar(look);
            index.setOnLetter(letter -> scrollToLetter(letter));

            empty = new TextView(look);
            empty.setText("Sin resultados");
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            empty.setTypeface(look.typeface(400));
            empty.setTextColor(0x8CFFFFFF);
            empty.setGravity(Gravity.CENTER);
            empty.setVisibility(GONE);

            addView(list, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            addView(index, new FrameLayout.LayoutParams(indexWidth,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.RIGHT | Gravity.TOP));
            addView(empty, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        }

        void setModel(Model m) {
            model = m;
            setQuery(currentQuery);
        }

        void setQuery(String q) {
            currentQuery = q == null ? "" : q;
            boolean blank = currentQuery.trim().isEmpty();
            rows.clear();
            firstPosOfLetter.clear();
            if (blank) {
                if (model != null && model.entriesAz != null) {
                    List<Entry> entries = model.entriesAz;
                    for (int i = 0; i < entries.size(); i++) {
                        Entry e = entries.get(i);
                        String letter = Model.letterOf(e.label);
                        if (!firstPosOfLetter.containsKey(letter)) {
                            firstPosOfLetter.put(letter, rows.size());
                            rows.add(letter);
                        }
                        rows.add(e);
                    }
                }
                index.setVisibility(VISIBLE);
            } else {
                if (model != null) {
                    List<Entry> filtered = model.filter(currentQuery);
                    if (filtered != null) {
                        rows.addAll(filtered);
                    }
                }
                index.setVisibility(GONE);
            }
            if (rows.isEmpty() && !blank) {
                list.setVisibility(GONE);
                empty.setVisibility(VISIBLE);
            } else {
                list.setVisibility(VISIBLE);
                empty.setVisibility(GONE);
            }
            adapter.notifyDataSetChanged();
            list.setSelection(0);
        }

        private void scrollToLetter(String letter) {
            if (letter == null) {
                return;
            }
            Integer pos = firstPosOfLetter.get(letter);
            if (pos == null) {
                int start = -1;
                for (int i = 0; i < Model.LETTERS.length; i++) {
                    if (Model.LETTERS[i].equals(letter)) {
                        start = i;
                        break;
                    }
                }
                if (start >= 0) {
                    for (int i = start + 1; i < Model.LETTERS.length; i++) {
                        Integer p = firstPosOfLetter.get(Model.LETTERS[i]);
                        if (p != null) {
                            pos = p;
                            break;
                        }
                    }
                }
            }
            int target;
            if (pos != null) {
                target = pos.intValue();
            } else {
                target = rows.isEmpty() ? 0 : rows.size() - 1;
            }
            if (target < 0) {
                target = 0;
            }
            list.setSelectionFromTop(target, 0);
        }

        Entry firstResult() {
            for (int i = 0; i < rows.size(); i++) {
                Object o = rows.get(i);
                if (o instanceof Entry) {
                    return (Entry) o;
                }
            }
            return null;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
            list.measure(MeasureSpec.makeMeasureSpec(Math.max(0, w), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, h), MeasureSpec.EXACTLY));
            index.measure(MeasureSpec.makeMeasureSpec(indexWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.max(0, h), MeasureSpec.EXACTLY));
            empty.measure(MeasureSpec.makeMeasureSpec(Math.max(0, w), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int w = r - l;
            int h = b - t;
            list.layout(0, 0, w, h);
            index.layout(w - indexWidth, 0, w, h);
            int eh = empty.getMeasuredHeight();
            int top = Math.max(0, h / 3 - eh / 2);
            empty.layout(0, top, w, top + eh);
        }
    }

    static final class Page extends FrameLayout {
        private final Look look;
        private final ScrollLayer scroll;
        private final ListPanel panel;
        private final SearchBar search;
        private final CategoryCover cover;

        private Model model;
        private boolean searching;
        private Bitmap backdrop;
        private int backdropW;
        private int backdropH;
        private int imeBottom;

        private boolean hasGeometry;
        private int widthPx;
        private int heightPx;
        private int bottomInsetPx;
        private float gridLeft;
        private float colPitch;
        private float rowPitch;

        private int containerSide;
        private int containerCorner;
        private int col0;
        private int col1;

        private int fieldL;
        private int fieldT;
        private int fieldR;
        private int fieldB;
        private int panelT;
        private int panelB;
        private int scrollH;

        Page(Look look) {
            super(look);
            this.look = look;
            setBackgroundColor(Color.TRANSPARENT);
            setClipChildren(false);
            scroll = new ScrollLayer(look);
            search = new SearchBar(look, this);
            cover = new CategoryCover(look, this);
            panel = new ListPanel(look, this,
                    look.getResources().getDisplayMetrics().widthPixels);
            panel.setVisibility(GONE);
            addView(scroll);
            addView(panel);
            addView(search);
            addView(cover);

            search.edit.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (searching) {
                        panel.setQuery(s == null ? "" : s.toString());
                    }
                }
            });
            search.edit.setOnEditorActionListener((v, actionId, event) -> {
                boolean go = actionId == EditorInfo.IME_ACTION_GO
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                                && event.getAction() == KeyEvent.ACTION_DOWN);
                if (!go) {
                    return false;
                }
                Entry e = panel.firstResult();
                if (e != null) {
                    look.launch(search, e.comp, 0, 0,
                            search.getWidth(), search.getHeight());
                }
                return true;
            });
        }

        void setApps(List<LauncherActivityInfo> allApps) {
            Map<ComponentName, Integer> counts = null;
            if (look.usage != null) {
                counts = look.usage.counts();
            }
            model = new Model(allApps, counts);
            panel.setModel(model);
            if (hasGeometry) {
                rebuildContainers();
            }
        }

        void setGeometry(int width, int height, int topInset, int bottomInset,
                float gridLeft, float colPitch, float rowPitch) {
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;
            this.widthPx = width;
            this.heightPx = height;
            this.bottomInsetPx = bottomInset;
            this.gridLeft = gridLeft;
            this.colPitch = colPitch;
            this.rowPitch = rowPitch;
            cover.setGeometry(width, height, topInset, bottomInset,
                    gridLeft, colPitch, rowPitch);

            int m = Math.round(0.055f * width);
            int cs = Math.round(0.425f * width);
            int gap = width - 2 * m - 2 * cs;
            containerSide = cs;
            containerCorner = Math.round(0.076f * width);
            col0 = m;
            col1 = m + cs + gap;

            int fieldHeight = Math.round(50f * density);
            fieldL = m;
            fieldT = topInset + Math.round(12f * density);
            fieldR = width - m;
            fieldB = fieldT + fieldHeight;
            panelT = fieldB + Math.round(12f * density);
            panelB = height - Math.max(imeBottom, bottomInset);
            scrollH = Math.max(0, height - fieldT);
            hasGeometry = true;

            scroll.setFade(fieldHeight, fieldHeight + Math.round(24f * density));
            if (model != null) {
                rebuildContainers();
            }
            requestLayout();
        }

        void setImeBottom(int px) {
            imeBottom = px;
            if (hasGeometry) {
                panelB = heightPx - Math.max(imeBottom, bottomInsetPx);
            }
            requestLayout();
        }

        void setBackdrop(Bitmap blurred, int winW, int winH) {
            backdrop = blurred;
            backdropW = winW;
            backdropH = winH;
            cover.setBackdrop(blurred, winW, winH);
        }

        // The name opens the app like the icon does, so a hold must cover it too.
        private static boolean onView(View v, int rawX, int rawY) {
            int[] at = new int[2];
            v.getLocationOnScreen(at);
            return rawX >= at[0] && rawX < at[0] + v.getWidth()
                    && rawY >= at[1] && rawY < at[1] + v.getHeight();
        }

        Hit hitEntry(int rawX, int rawY) {
            int[] loc = new int[2];
            search.getLocationOnScreen(loc);
            if (rawX >= loc[0] && rawX < loc[0] + search.getWidth()
                    && rawY >= loc[1] && rawY < loc[1] + search.getHeight()) {
                return null;
            }
            if (cover.isOpen()) {
                ViewGroup layer = cover.scroll;
                for (int i = 0; i < layer.getChildCount(); i++) {
                    View child = layer.getChildAt(i);
                    if (!(child instanceof NamedIcon) || !child.isShown()) {
                        continue;
                    }
                    NamedIcon icon = (NamedIcon) child;
                    Rect r = icon.iconScreenRect();
                    if (onView(icon, rawX, rawY)) {
                        return new Hit(icon.entry(), r);
                    }
                }
                return null;
            }
            if (searching) {
                for (int i = 0; i < panel.list.getChildCount(); i++) {
                    View child = panel.list.getChildAt(i);
                    if (!(child instanceof RowView) || !child.isShown()) {
                        continue;
                    }
                    RowView row = (RowView) child;
                    if (row.entry() == null) {
                        continue;
                    }
                    Rect r = row.iconScreenRect();
                    if (onView(row, rawX, rawY)) {
                        return new Hit(row.entry(), r);
                    }
                }
                return null;
            }
            scroll.getLocationOnScreen(loc);
            if (rawY < loc[1]) {
                return null;
            }
            for (int i = 0; i < scroll.getChildCount(); i++) {
                View child = scroll.getChildAt(i);
                if (!(child instanceof ContainerView)) {
                    continue;
                }
                ContainerView cv = (ContainerView) child;
                for (int j = 0; j < cv.getChildCount(); j++) {
                    View iconView = cv.getChildAt(j);
                    if (!(iconView instanceof LibIcon) || !iconView.isShown()) {
                        continue;
                    }
                    LibIcon icon = (LibIcon) iconView;
                    int[] iloc = new int[2];
                    icon.getLocationOnScreen(iloc);
                    Rect r = new Rect(iloc[0], iloc[1],
                            iloc[0] + icon.getWidth(), iloc[1] + icon.getHeight());
                    if (r.contains(rawX, rawY)) {
                        return new Hit(icon.entry(), r);
                    }
                }
            }
            return null;
        }

        boolean handleBack() {
            if (searching) {
                exitSearch(true);
                return true;
            }
            if (cover.isOpen()) {
                cover.close(true);
                return true;
            }
            return false;
        }

        void reset() {
            exitSearch(false);
            cover.close(false);
            EditText edit = search.edit;
            if (edit == null) {
                return;
            }
            edit.setText("");
            search.releaseFocus();
            try {
                InputMethodManager imm = (InputMethodManager) look.getSystemService(
                        Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(edit.getWindowToken(), 0);
                }
            } catch (Throwable t) {
            }
        }

        void openList() {
            if (searching) {
                return;
            }
            searching = true;
            search.setCancelVisible(true);
            EditText edit = search.edit;
            String q = edit == null || edit.getText() == null
                    ? "" : edit.getText().toString();
            panel.setQuery(q);
            panel.animate().cancel();
            panel.setVisibility(VISIBLE);
            panel.setAlpha(0f);
            panel.animate().alpha(1f).setDuration(150).start();
            scroll.animate().cancel();
            scroll.setVisibility(VISIBLE);
            scroll.setAlpha(1f);
            scroll.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                if (searching) {
                    scroll.setVisibility(INVISIBLE);
                }
            }).start();
            if (edit != null) {
                edit.post(() -> {
                    if (!searching) {
                        return;
                    }
                    try {
                        InputMethodManager imm = (InputMethodManager) look.getSystemService(
                                Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(edit, 0);
                        }
                    } catch (Throwable t) {
                    }
                });
            }
        }

        void exitSearch(boolean animate) {
            if (!searching) {
                return;
            }
            searching = false;
            panel.animate().cancel();
            scroll.animate().cancel();
            EditText edit = search.edit;
            if (edit != null) {
                edit.setText("");
                search.releaseFocus();
                try {
                    InputMethodManager imm = (InputMethodManager) look.getSystemService(
                            Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(edit.getWindowToken(), 0);
                    }
                } catch (Throwable t) {
                }
            }
            search.setCancelVisible(false);
            scroll.setVisibility(VISIBLE);
            if (animate) {
                scroll.animate().alpha(1f).setDuration(150).start();
                panel.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                    if (!searching) {
                        panel.setVisibility(GONE);
                        panel.setAlpha(1f);
                    }
                }).start();
            } else {
                scroll.setAlpha(1f);
                panel.setVisibility(GONE);
                panel.setAlpha(1f);
            }
        }

        void openCategory(Container c, View origin) {
            try {
                InputMethodManager imm = (InputMethodManager) look.getSystemService(
                        Context.INPUT_METHOD_SERVICE);
                EditText edit = search.edit;
                if (imm != null && edit != null) {
                    imm.hideSoftInputFromWindow(edit.getWindowToken(), 0);
                }
            } catch (Throwable t) {
            }
            cover.open(c, origin);
        }

        void cancelSearch() {
            exitSearch(true);
        }

        private void rebuildContainers() {
            cover.close(false);
            if (!hasGeometry || model == null) {
                return;
            }
            scroll.removeAllViews();
            List<Container> containers = model.containers;
            int n = containers == null ? 0 : containers.size();
            if (n == 0) {
                scroll.setChildRects(null);
                scroll.setContentHeight(0);
                scroll.scrollTo(0, 0);
                requestLayout();
                return;
            }
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;
            int rowGap = Math.round(18f * density);
            int firstRowTop = Math.round(50f * density) + rowGap;

            List<ContainerView> views = new ArrayList<ContainerView>(n);
            int containerHeight = 0;
            for (int i = 0; i < n; i++) {
                ContainerView cv = new ContainerView(look, containers.get(i), this,
                        containerSide, containerCorner);
                views.add(cv);
                if (i == 0) {
                    containerHeight = cv.viewHeight();
                }
            }
            int rowPitchPx = containerHeight + rowGap;
            int[][] rects = new int[n][4];
            for (int i = 0; i < n; i++) {
                int col = i % 2;
                int row = i / 2;
                int x = col == 0 ? col0 : col1;
                int top = firstRowTop + row * rowPitchPx;
                rects[i][0] = x;
                rects[i][1] = top;
                rects[i][2] = x + containerSide;
                rects[i][3] = top + containerHeight;
                scroll.addView(views.get(i));
            }
            scroll.setChildRects(rects);
            int rows = (n + 1) / 2;
            int lastBottom = firstRowTop + (rows - 1) * rowPitchPx + containerHeight;
            int contentHeight = lastBottom + bottomInsetPx + Math.round(24f * density);
            scroll.setContentHeight(contentHeight);
            scroll.scrollTo(0, 0);
            requestLayout();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
            if (hasGeometry) {
                scroll.measure(
                        MeasureSpec.makeMeasureSpec(Math.max(0, widthPx), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(scrollH, MeasureSpec.EXACTLY));
                int panelBottom = Math.max(panelT, panelB);
                panel.measure(
                        MeasureSpec.makeMeasureSpec(Math.max(0, widthPx), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.max(0, panelBottom - panelT),
                                MeasureSpec.EXACTLY));
                search.measure(
                        MeasureSpec.makeMeasureSpec(Math.max(0, fieldR - fieldL),
                                MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.max(0, fieldB - fieldT),
                                MeasureSpec.EXACTLY));
                cover.measure(
                        MeasureSpec.makeMeasureSpec(Math.max(0, widthPx), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.max(0, heightPx), MeasureSpec.EXACTLY));
            } else {
                scroll.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                panel.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                search.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                cover.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            if (hasGeometry) {
                scroll.layout(0, fieldT, widthPx, fieldT + scrollH);
                panel.layout(0, panelT, widthPx, Math.max(panelT, panelB));
                search.layout(fieldL, fieldT, fieldR, fieldB);
                cover.layout(0, 0, widthPx, heightPx);
            } else {
                int w = r - l;
                int h = b - t;
                scroll.layout(0, 0, w, h);
                panel.layout(0, 0, w, h);
                search.layout(0, 0, w, h);
                cover.layout(0, 0, w, h);
            }
        }
    }

    static final class ScrollLayer extends ViewGroup {
        private static final int INVALID_POINTER = MotionEvent.INVALID_POINTER_ID;

        private final int touchSlop;
        private final int minFlingVelocity;
        private final int maxFlingVelocity;
        private final OverScroller scroller;
        private final Paint fadePaint = new Paint();
        private final Runnable flingRunnable = new Runnable() {
            @Override
            public void run() {
                stepFling();
            }
        };

        private VelocityTracker velocityTracker;
        private int activePointerId = INVALID_POINTER;
        private float downX;
        private float downY;
        private float lastY;
        private boolean dragging;
        private boolean flinging;
        private int contentHeight;
        private int fadeH;
        private int[][] childRects;

        ScrollLayer(Context context) {
            super(context);
            ViewConfiguration config = ViewConfiguration.get(context);
            touchSlop = config.getScaledTouchSlop();
            minFlingVelocity = config.getScaledMinimumFlingVelocity();
            maxFlingVelocity = config.getScaledMaximumFlingVelocity();
            scroller = new OverScroller(context);
            fadePaint.setColor(0xFFFFFFFF);
            fadePaint.setStyle(Paint.Style.FILL);
            fadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        }

        void setContentHeight(int px) {
            contentHeight = Math.max(0, px);
            int y = getScrollY();
            int max = maxScroll();
            if (y > max) {
                scrollTo(0, max);
            } else if (y < 0) {
                scrollTo(0, 0);
            }
        }

        void setFade(int fieldBottom, int fadeLen) {
            float density = getResources().getDisplayMetrics().density;
            float start = fieldBottom - 10f * density;
            float end = fieldBottom + 24f * density;
            if (end <= start) {
                end = start + 1f;
            }
            int len = Math.max(fadeLen, (int) Math.ceil(end));
            fadeH = Math.max(0, len);
            LinearGradient gradient = new LinearGradient(0f, start, 0f, end,
                    new int[] { 0x00FFFFFF, 0xFFFFFFFF }, new float[] { 0f, 1f },
                    Shader.TileMode.CLAMP);
            fadePaint.setShader(gradient);
        }

        void setChildRects(int[][] rects) {
            childRects = rects;
        }

        private int maxScroll() {
            int max = contentHeight - getHeight();
            return max < 0 ? 0 : max;
        }

        @Override
        protected LayoutParams generateDefaultLayoutParams() {
            return new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                int[] rc = childRects != null && i < childRects.length ? childRects[i] : null;
                int cw = rc != null ? rc[2] - rc[0] : w;
                int ch = rc != null ? rc[3] - rc[1] : h;
                child.measure(
                        MeasureSpec.makeMeasureSpec(Math.max(0, cw), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.max(0, ch), MeasureSpec.EXACTLY));
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (childRects != null && i < childRects.length) {
                    int[] rc = childRects[i];
                    child.layout(rc[0], rc[1], rc[2], rc[3]);
                }
            }
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            int scrollY = getScrollY();
            if (scrollY > 0 && fadeH > 0) {
                int sc = canvas.saveLayer(0, scrollY, getWidth(), scrollY + getHeight(), null);
                super.dispatchDraw(canvas);
                canvas.translate(0, scrollY);
                canvas.drawRect(0, 0, getWidth(), fadeH, fadePaint);
                canvas.restoreToCount(sc);
            } else {
                super.dispatchDraw(canvas);
            }
        }

        private boolean shouldStartDrag(MotionEvent ev) {
            int index = ev.findPointerIndex(activePointerId);
            if (index < 0) {
                index = 0;
            }
            float x = ev.getX(index);
            float y = ev.getY(index);
            float dx = x - downX;
            float dy = y - downY;
            return Math.abs(dy) > touchSlop && Math.abs(dy) > Math.abs(dx);
        }

        private float pointerY(MotionEvent ev) {
            int index = ev.findPointerIndex(activePointerId);
            if (index < 0) {
                index = 0;
            }
            return ev.getY(index);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downX = ev.getX();
                    downY = ev.getY();
                    lastY = downY;
                    activePointerId = ev.getPointerId(0);
                    dragging = false;
                    cancelFling();
                    recycleTracker();
                    velocityTracker = VelocityTracker.obtain();
                    velocityTracker.addMovement(ev);
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (dragging) {
                        return true;
                    }
                    if (shouldStartDrag(ev)) {
                        dragging = true;
                        lastY = pointerY(ev);
                        cancelFling();
                        if (getParent() != null) {
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        return true;
                    }
                    if (velocityTracker != null) {
                        velocityTracker.addMovement(ev);
                    }
                    return false;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    activePointerId = INVALID_POINTER;
                    recycleTracker();
                    return false;
                default:
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downX = ev.getX();
                    downY = ev.getY();
                    lastY = downY;
                    activePointerId = ev.getPointerId(0);
                    dragging = false;
                    cancelFling();
                    if (velocityTracker == null) {
                        velocityTracker = VelocityTracker.obtain();
                        velocityTracker.addMovement(ev);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    if (velocityTracker != null) {
                        velocityTracker.addMovement(ev);
                    }
                    int index = ev.findPointerIndex(activePointerId);
                    if (index < 0) {
                        index = 0;
                    }
                    float x = ev.getX(index);
                    float y = ev.getY(index);
                    if (!dragging) {
                        float dx = x - downX;
                        float dy = y - downY;
                        if (Math.abs(dy) > touchSlop && Math.abs(dy) > Math.abs(dx)) {
                            dragging = true;
                            lastY = y;
                            cancelFling();
                            if (getParent() != null) {
                                getParent().requestDisallowInterceptTouchEvent(true);
                            }
                        }
                    }
                    if (dragging) {
                        int delta = Math.round(lastY - y);
                        if (delta != 0) {
                            int target = getScrollY() + delta;
                            int max = maxScroll();
                            if (target < 0) {
                                target = 0;
                            } else if (target > max) {
                                target = max;
                            }
                            if (target != getScrollY()) {
                                scrollTo(0, target);
                            }
                        }
                    }
                    lastY = y;
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    boolean wasDragging = dragging;
                    dragging = false;
                    if (velocityTracker != null) {
                        velocityTracker.addMovement(ev);
                    }
                    if (wasDragging) {
                        startFling();
                    } else {
                        performClick();
                    }
                    activePointerId = INVALID_POINTER;
                    recycleTracker();
                    return true;
                }
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    activePointerId = INVALID_POINTER;
                    recycleTracker();
                    return true;
                default:
                    return true;
            }
        }

        private void startFling() {
            VelocityTracker vt = velocityTracker;
            if (vt == null || activePointerId == INVALID_POINTER) {
                return;
            }
            int max = maxScroll();
            if (max <= 0) {
                return;
            }
            vt.computeCurrentVelocity(1000, maxFlingVelocity);
            float vy = vt.getYVelocity(activePointerId);
            if (Math.abs(vy) < minFlingVelocity) {
                return;
            }
            int velocity = Math.round(-vy);
            if (velocity == 0) {
                return;
            }
            cancelFling();
            scroller.fling(0, getScrollY(), 0, velocity, 0, 0, 0, max);
            if (!scroller.isFinished()) {
                flinging = true;
                postOnAnimation(flingRunnable);
            }
        }

        private void stepFling() {
            if (!flinging) {
                return;
            }
            if (scroller.computeScrollOffset()) {
                int y = scroller.getCurrY();
                int max = maxScroll();
                if (y < 0) {
                    y = 0;
                } else if (y > max) {
                    y = max;
                }
                scrollTo(0, y);
                if (!scroller.isFinished()) {
                    postOnAnimation(flingRunnable);
                } else {
                    flinging = false;
                }
            } else {
                flinging = false;
            }
        }

        private void cancelFling() {
            if (flinging) {
                flinging = false;
                removeCallbacks(flingRunnable);
            }
            if (!scroller.isFinished()) {
                scroller.abortAnimation();
            }
        }

        private void recycleTracker() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelFling();
            recycleTracker();
        }
    }

    static final class LibIcon extends View {
        private final Look look;
        private final Entry entry;
        private final int size;
        private final int iconSide;
        private final int shadowMargin;
        private final float pressRadius;
        private final Paint bitmapPaint =
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dstRect = new RectF();
        private final RectF pressRect = new RectF();
        private Bitmap bitmap;

        LibIcon(Look look, Entry entry, int size) {
            super(look);
            this.look = look;
            this.entry = entry;
            this.size = size;
            iconSide = look.iconSide();
            shadowMargin = look.shadowMargin();
            pressRadius = size * 0.25f;
            pressPaint.setColor(0x4D000000);
            pressRect.set(0f, 0f, size, size);
            updateDstRect();
            setClickable(true);
            setContentDescription(entry.label);
            setOnClickListener(v -> look.launch(this, entry.comp, 0, 0, getWidth(), getHeight()));
            bitmap = look.iconBitmap(entry.comp, entry.info, this::onIconReady);
        }

        Entry entry() {
            return entry;
        }

        private void updateDstRect() {
            float scale = iconSide > 0 ? (float) size / (float) iconSide : 1f;
            float m = shadowMargin * scale;
            dstRect.set(-m, -m, size + m, size + m);
        }

        private void onIconReady() {
            Bitmap b = look.iconBitmap(entry.comp, entry.info, this::onIconReady);
            if (b != null) {
                bitmap = b;
            }
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            updateDstRect();
        }

        @Override
        public void setPressed(boolean pressed) {
            boolean wasPressed = isPressed();
            super.setPressed(pressed);
            if (wasPressed != pressed) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Bitmap b = bitmap;
            if (b != null && !b.isRecycled()) {
                canvas.drawBitmap(b, null, dstRect, bitmapPaint);
            }
            if (isPressed()) {
                canvas.drawRoundRect(pressRect, pressRadius, pressRadius, pressPaint);
            }
        }
    }

    static final class SmallGrid extends View {
        private final Look look;
        private final int count;
        private final Entry[] entries;
        private final Bitmap[] bitmaps;
        private final float gap;
        private final float mini;
        private final float shadowPx;
        private final float pressRadius;
        private final Paint bitmapPaint =
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dstRect = new RectF();
        private final RectF pressRect = new RectF();

        SmallGrid(Look look, Container c, List<Entry> next, int size, Page page) {
            super(look);
            this.look = look;
            int iconSide = look.iconSide();
            int shadowMargin = look.shadowMargin();
            gap = size * 0.08f;
            mini = (size - 3f * gap) / 2f;
            float scale = iconSide > 0 ? mini / (float) iconSide : 1f;
            shadowPx = shadowMargin * scale;
            pressRadius = size * 0.25f;
            int n = next == null ? 0 : Math.min(4, next.size());
            count = n;
            entries = new Entry[n];
            bitmaps = new Bitmap[n];
            for (int i = 0; i < n; i++) {
                entries[i] = next.get(i);
            }
            pressPaint.setColor(0x4D000000);
            pressRect.set(0f, 0f, size, size);
            setClickable(true);
            setContentDescription("Ver " + c.title);
            setOnClickListener(v -> page.openCategory(c, this));
            requestBitmaps();
        }

        private void requestBitmaps() {
            boolean changed = false;
            for (int i = 0; i < count; i++) {
                Entry e = entries[i];
                if (e == null) {
                    continue;
                }
                Bitmap b = look.iconBitmap(e.comp, e.info, this::onBitmapReady);
                if (b != null && bitmaps[i] != b) {
                    bitmaps[i] = b;
                    changed = true;
                }
            }
            if (changed) {
                invalidate();
            }
        }

        private void onBitmapReady() {
            requestBitmaps();
        }

        @Override
        public void setPressed(boolean pressed) {
            boolean wasPressed = isPressed();
            super.setPressed(pressed);
            if (wasPressed != pressed) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            for (int i = 0; i < count; i++) {
                Bitmap b = bitmaps[i];
                if (b == null || b.isRecycled()) {
                    continue;
                }
                int col = i % 2;
                int row = i / 2;
                float left = gap + col * (mini + gap);
                float top = gap + row * (mini + gap);
                dstRect.set(left - shadowPx, top - shadowPx,
                        left + mini + shadowPx, top + mini + shadowPx);
                canvas.drawBitmap(b, null, dstRect, bitmapPaint);
            }
            if (isPressed()) {
                canvas.drawRoundRect(pressRect, pressRadius, pressRadius, pressPaint);
            }
        }
    }

    static final class ContainerView extends ViewGroup {
        private final int viewHeight;
        private final int iconSide;
        private final int gap;
        private final float cornerF;
        private final float borderRadius;
        private final float centerX;
        private final float baselineY;
        private final String title;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final RectF boxRect = new RectF();
        private final RectF borderRect = new RectF();

        ContainerView(Look look, Container c, Page page, int side, int corner) {
            super(look);
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;
            int textGap = Math.round(7f * density);
            float textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 13f, dm);
            titlePaint.setTextSize(textSize);
            titlePaint.setTypeface(look.typeface(500));
            titlePaint.setColor(Color.WHITE);
            titlePaint.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = titlePaint.getFontMetrics();
            int textHeight = (int) (fm.descent - fm.ascent);
            viewHeight = side + textGap + textHeight;
            centerX = side * 0.5f;
            baselineY = side + textGap - fm.ascent;

            String raw = c.title == null ? "" : c.title;
            CharSequence ellipsized = TextUtils.ellipsize(raw, titlePaint, side,
                    TextUtils.TruncateAt.END);
            title = ellipsized == null ? "" : ellipsized.toString();

            cornerF = corner;
            boxRect.set(0f, 0f, side, side);
            fillPaint.setColor(0x5C16120F);
            fillPaint.setStyle(Paint.Style.FILL);

            float stroke = 1f * density;
            borderPaint.setColor(0x29FFFFFF);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(stroke);
            float half = stroke * 0.5f;
            borderRect.set(half, half, side - half, side - half);
            borderRadius = Math.max(0f, corner - half);

            iconSide = look.iconSide();
            gap = (side - 2 * iconSide) / 3;

            List<Entry> entries = c.entries;
            int count = entries == null ? 0 : entries.size();
            if (count <= 4) {
                for (int i = 0; i < count; i++) {
                    addView(new LibIcon(look, entries.get(i), iconSide));
                }
            } else {
                for (int i = 0; i < 3; i++) {
                    addView(new LibIcon(look, entries.get(i), iconSide));
                }
                List<Entry> next = entries.subList(3, Math.min(7, count));
                addView(new SmallGrid(look, c, next, iconSide, page));
            }
            setClipChildren(false);
            setWillNotDraw(false);
            setContentDescription(c.title);
        }

        int viewHeight() {
            return viewHeight;
        }

        @Override
        protected LayoutParams generateDefaultLayoutParams() {
            return new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                getChildAt(i).measure(
                        MeasureSpec.makeMeasureSpec(iconSide, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(iconSide, MeasureSpec.EXACTLY));
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                int col = i % 2;
                int row = i / 2;
                int left = gap + col * (iconSide + gap);
                int top = gap + row * (iconSide + gap);
                getChildAt(i).layout(left, top, left + iconSide, top + iconSide);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawRoundRect(boxRect, cornerF, cornerF, fillPaint);
            canvas.drawRoundRect(borderRect, borderRadius, borderRadius, borderPaint);
            canvas.drawText(title, centerX, baselineY, titlePaint);
        }
    }

    static final class SearchBar extends FrameLayout {
        private final Page page;
        private final float density;
        private final float strokeWidth;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint magnifierPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF capsuleRect = new RectF();
        private final RectF borderRect = new RectF();
        EditText edit;
        TextView cancel;
        private boolean cancelVisible;
        private int cancelWidth;
        private float magCx;
        private float magCy;
        private float magR;
        private float handleX1;
        private float handleY1;
        private float handleX2;
        private float handleY2;

        SearchBar(Look look, Page page) {
            super(look);
            this.page = page;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            density = dm.density;
            strokeWidth = Math.max(1f, 1f * density);

            fillPaint.setColor(0x29FFFFFF);
            fillPaint.setStyle(Paint.Style.FILL);
            borderPaint.setColor(0x59FFFFFF);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(strokeWidth);
            magnifierPaint.setColor(0x8CFFFFFF);
            magnifierPaint.setStyle(Paint.Style.STROKE);
            magnifierPaint.setStrokeWidth(Math.max(1f, 2f * density));
            magnifierPaint.setStrokeCap(Paint.Cap.ROUND);

            int padLeft = Math.round(40f * density);
            edit = new EditText(look);
            edit.setBackground(null);
            edit.setPadding(padLeft, 0, 0, 0);
            edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            edit.setTypeface(look.typeface(400));
            edit.setTextColor(Color.WHITE);
            edit.setHint("Buscar en la Biblioteca de apps");
            edit.setHintTextColor(0x8CFFFFFF);
            edit.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            edit.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            edit.setSingleLine(true);
            edit.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            edit.setContentDescription("Buscar en la Biblioteca de apps");
            edit.setFocusable(false);
            edit.setFocusableInTouchMode(false);
            edit.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            edit.setHighlightColor(0x33FFFFFF);
            edit.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    SearchBar.this.page.openList();
                }
            });
            edit.setOnTouchListener((v, ev) -> {
                if (ev.getActionMasked() == MotionEvent.ACTION_UP && !v.isFocusableInTouchMode()) {
                    v.setFocusable(true);
                    v.setFocusableInTouchMode(true);
                    v.requestFocus();
                    return true;
                }
                return ev.getActionMasked() == MotionEvent.ACTION_DOWN && !v.isFocusableInTouchMode() ? true : false;
            });

            int padH = Math.round(12f * density);
            cancel = new TextView(look);
            cancel.setText("Cancelar");
            cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            cancel.setTextColor(0xFFFF8A5B);
            cancel.setTypeface(look.typeface(400));
            cancel.setGravity(Gravity.CENTER_VERTICAL);
            cancel.setPadding(padH, 0, padH, 0);
            cancel.setVisibility(View.GONE);
            cancel.setOnClickListener(v -> page.cancelSearch());

            addView(edit);
            addView(cancel);
            setWillNotDraw(false);
            setClipChildren(false);
        }

        void releaseFocus() {
            edit.clearFocus();
            edit.setFocusableInTouchMode(false);
            edit.setFocusable(false);
        }

        void setCancelVisible(boolean visible) {
            if (cancelVisible == visible) {
                return;
            }
            cancelVisible = visible;
            cancel.setVisibility(visible ? View.VISIBLE : View.GONE);
            requestLayout();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(w, h);
            if (cancelVisible) {
                cancel.measure(
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                cancelWidth = cancel.getMeasuredWidth();
            } else {
                cancelWidth = 0;
            }
            int capsuleW = Math.max(0, w - cancelWidth);
            edit.measure(MeasureSpec.makeMeasureSpec(capsuleW, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int w = r - l;
            int h = b - t;
            int capsuleW = Math.max(0, w - cancelWidth);
            edit.layout(0, 0, capsuleW, h);
            if (cancelVisible) {
                int right = Math.min(w, capsuleW + cancelWidth);
                cancel.layout(capsuleW, 0, right, h);
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float strokeHalf = Math.max(1f, 2f * density) * 0.5f;
            magR = 6f * density;
            magCx = 16f * density + strokeHalf + magR;
            magCy = h * 0.5f;
            float d = 0.70710678f;
            float start = magR * d;
            float end = (magR + 4f * density) * d;
            handleX1 = magCx + start;
            handleY1 = magCy + start;
            handleX2 = magCx + end;
            handleY2 = magCy + end;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float capsuleW = w - (cancelVisible ? cancelWidth : 0);
            if (capsuleW <= 0f) {
                return;
            }
            float radius = h * 0.5f;
            capsuleRect.set(0f, 0f, capsuleW, (float) h);
            canvas.drawRoundRect(capsuleRect, radius, radius, fillPaint);
            float half = strokeWidth * 0.5f;
            borderRect.set(half, half, capsuleW - half, h - half);
            float borderRadius = Math.max(0f, radius - half);
            canvas.drawRoundRect(borderRect, borderRadius, borderRadius, borderPaint);
            canvas.drawCircle(magCx, magCy, magR, magnifierPaint);
            canvas.drawLine(handleX1, handleY1, handleX2, handleY2, magnifierPaint);
        }
    }
}
