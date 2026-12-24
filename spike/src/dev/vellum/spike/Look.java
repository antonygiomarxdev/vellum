package dev.vellum.spike;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Look extends Activity {
    private static final int FALLBACK_COLOR = 0xFF1A1612;
    private static final int REQUEST_PICK_IMAGE = 41;

    private static final float ICON_SIDE_FRAC = 0.155f;
    private static final float COL_PITCH_FRAC = 0.229f;
    private static final float ROW_PITCH_FRAC = 0.247f;
    private static final float FIRST_ROW_FRAC = 0.214f;
    private static final float WIDGET_RADIUS_FRAC = 0.074f;
    private static final float DOCK_MARGIN_FRAC = 0.039f;
    private static final float DOCK_HEIGHT_FRAC = 0.267f;
    private static final float DOCK_RADIUS_FRAC = 0.095f;

    private Handler mainHandler;
    private ExecutorService bgExecutor;
    private boolean destroyed;

    RootView root;
    WallView wallView;
    GlassPager glassPager;
    DotsView dotsView;
    DockView dockView;
    private GlassView dockGlass;
    WidgetView widgetView;
    Library.Page libraryPage;
    Library.Usage usage;
    private OnBackInvokedCallback backCallback;

    private Typeface typeface200;
    private Typeface typeface400;
    private Typeface typeface500;
    private Typeface typeface600;
    private String weekdayText = "";
    private String dayText = "";
    private String monthText = "";

    private LauncherActivityInfo[] dockApps = new LauncherActivityInfo[4];
    private List<LauncherActivityInfo> remainingApps = new ArrayList<LauncherActivityInfo>();
    List<LauncherActivityInfo> allApps = new ArrayList<LauncherActivityInfo>();
    Arrange.Layout layout;
    Arrange.Editor editor;
    private boolean pickerOpen;
    Map<String, LauncherActivityInfo> infoByKey = new HashMap<String, LauncherActivityInfo>();

    private final Map<ComponentName, Bitmap> iconCache = new HashMap<ComponentName, Bitmap>();
    private final Map<ComponentName, List<IconView>> iconWaiters =
            new HashMap<ComponentName, List<IconView>>();
    private final Map<ComponentName, List<Runnable>> runnableWaiters =
            new HashMap<ComponentName, List<Runnable>>();
    private final Set<ComponentName> iconLoading = new HashSet<ComponentName>();
    private int iconGeneration = 0;

    private Bitmap currentWall;
    private Bitmap currentBlurred;
    private int wallpaperGeneration = 0;

    private int lastGeomW = -1;
    private int lastGeomH = -1;
    private int lastGeomTop = -1;
    private int lastGeomBottom = -1;
    private boolean dockBuilt = false;
    private boolean displayModeApplied = false;

    int winW;
    int winH;

    float gridLeftF;
    float colPitchF;
    float rowPitchF;
    int iconSide;
    int shadowMargin;
    int iconViewSize;
    int firstRowTop;
    int rowsFit;
    int topInsetPx;
    private int page1Slots;
    int capFirst;
    int capOther;

    int widgetLeft;
    int widgetTop;
    int widgetWidth;
    int widgetHeight;
    private int widgetRadius;

    int dockLeft;
    int dockTop;
    int dockWidth;
    int dockHeight;
    private int dockRadius;

    int dotsTop;
    int dotsHeight;

    private final View.OnLongClickListener pickListener = v -> {
        openPhotoPicker();
        return true;
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mainHandler = new Handler(Looper.getMainLooper());
        bgExecutor = Executors.newSingleThreadExecutor();
        usage = new Library.Usage(this);

        setupWindow();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        loadTypefaces();
        updateDateStrings();
        prepareApps();

        root = new RootView(this);
        wallView = new WallView(this);
        glassPager = new GlassPager(this);
        dotsView = new DotsView(this);
        dockView = new DockView(this);
        glassPager.setDotsView(dotsView);
        libraryPage = new Library.Page(this);

        root.addView(wallView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(glassPager, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(dotsView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(dockView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
        root.requestApplyInsets();
        applySystemBarAppearance();
        applyHighestRefreshRate();

        backCallback = () -> {
            if (editor != null && editor.onBack()) {
                return;
            }
            if (libraryPage != null && libraryPage.handleBack()) {
                return;
            }
            int count = glassPager != null ? glassPager.getChildCount() : 0;
            if (count >= 2 && glassPager.getCurrentPageIndex() == count - 1) {
                glassPager.goToPage(count - 2);
                return;
            }
            finish();
        };
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);

        if (getIntent() != null && getIntent().getBooleanExtra("selfcheck", false)) {
            try {
                Arrange.selfCheck();
                android.util.Log.i("vellum", "selfcheck ok");
            } catch (AssertionError e) {
                android.util.Log.e("vellum", "selfcheck FAILED " + e.getMessage());
            } catch (Throwable t) {
                android.util.Log.e("vellum", "selfcheck FAILED error");
            }
        }

        editor = new Arrange.Editor(this);
        root.addView(editor.overlay(), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (editor != null && editor.onTouch(ev)) {
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    boolean dispatchToViews(MotionEvent ev) {
        return getWindow().superDispatchTouchEvent(ev);
    }

    Bitmap blurredBitmap() {
        return currentBlurred;
    }

    int homePageCount() {
        return Math.max(1, glassPager.getChildCount() - 1);
    }

    int currentHomePage() {
        int max = homePageCount() - 1;
        int current = glassPager.getCurrentPageIndex();
        if (current < 0) {
            return 0;
        }
        if (current > max) {
            return max;
        }
        return current;
    }

    boolean libraryShowing() {
        return glassPager.getChildCount() >= 2
                && glassPager.getCurrentPageIndex() == glassPager.getChildCount() - 1;
    }

    private void setupWindow() {
        Window window = getWindow();
        window.setDecorFitsSystemWindows(false);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setStatusBarContrastEnforced(false);
        window.setNavigationBarContrastEnforced(false);
        window.setBackgroundDrawable(new ColorDrawable(FALLBACK_COLOR));
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    private void applySystemBarAppearance() {
        try {
            Window window = getWindow();
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) {
                controller = window.getDecorView().getWindowInsetsController();
            }
            if (controller != null) {
                controller.setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } catch (Exception e) {
        }
    }

    private void applyHighestRefreshRate() {
        if (displayModeApplied) {
            return;
        }
        try {
            Display display = getDisplay();
            if (display == null) {
                return;
            }
            Display.Mode[] modes = display.getSupportedModes();
            if (modes == null || modes.length == 0) {
                return;
            }
            Display.Mode current = display.getMode();
            if (current == null) {
                return;
            }
            int pw = current.getPhysicalWidth();
            int ph = current.getPhysicalHeight();
            Display.Mode best = null;
            float bestRate = -1f;
            for (Display.Mode mode : modes) {
                if (mode == null) {
                    continue;
                }
                if (mode.getPhysicalWidth() != pw || mode.getPhysicalHeight() != ph) {
                    continue;
                }
                float rate = mode.getRefreshRate();
                if (rate > bestRate) {
                    bestRate = rate;
                    best = mode;
                }
            }
            if (best == null) {
                return;
            }
            Window window = getWindow();
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.preferredDisplayModeId = best.getModeId();
            window.setAttributes(lp);
            displayModeApplied = true;
        } catch (Exception e) {
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applySystemBarAppearance();
            if (!displayModeApplied) {
                applyHighestRefreshRate();
            }
        }
    }

    private void loadTypefaces() {
        typeface200 = loadTypeface(200);
        typeface400 = loadTypeface(400);
        typeface500 = loadTypeface(500);
        typeface600 = loadTypeface(600);
    }

    Typeface typeface(int weight) {
        switch (weight) {
            case 200:
                return typeface200;
            case 500:
                return typeface500;
            case 600:
                return typeface600;
            default:
                return typeface400;
        }
    }

    private Typeface loadTypeface(int weight) {
        try {
            Typeface.Builder builder = new Typeface.Builder(getAssets(), "Geist.ttf");
            builder.setFontVariationSettings("'wght' " + weight);
            Typeface typeface = builder.build();
            if (typeface != null) {
                return typeface;
            }
        } catch (Throwable t) {
        }
        try {
            return Typeface.create(Typeface.SANS_SERIF, weight, false);
        } catch (Throwable t) {
            return Typeface.DEFAULT;
        }
    }

    private void updateDateStrings() {
        try {
            Locale es = new Locale("es");
            LocalDate today = LocalDate.now();
            String weekday = today.getDayOfWeek().getDisplayName(TextStyle.FULL, es);
            weekdayText = weekday.toUpperCase(es);
            dayText = String.valueOf(today.getDayOfMonth());
            String month = today.getMonth().getDisplayName(TextStyle.FULL, es);
            if (month.length() > 0) {
                month = month.substring(0, 1).toUpperCase(es) + month.substring(1);
            }
            monthText = month;
        } catch (Exception e) {
            weekdayText = "";
            dayText = "";
            monthText = "";
        }
    }

    private void prepareApps() {
        List<LauncherActivityInfo> all = queryLauncherActivities();
        LauncherActivityInfo[] dock = new LauncherActivityInfo[4];
        Set<ComponentName> dockUsed = new HashSet<ComponentName>();

        Intent phoneIntent = new Intent(Intent.ACTION_DIAL);
        Intent smsIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"));
        Intent smsViewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:"));
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"));
        browserIntent.addCategory(Intent.CATEGORY_BROWSABLE);
        Intent cameraIntent = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);

        for (int slot = 0; slot < 4; slot++) {
            LauncherActivityInfo chosen = null;
            if (slot == 0) {
                chosen = resolveDockSlot(phoneIntent, all);
            } else if (slot == 1) {
                chosen = resolveDockSlot(smsIntent, all);
                if (chosen == null) {
                    chosen = resolveDockSlot(smsViewIntent, all);
                }
            } else if (slot == 2) {
                chosen = resolveDockSlot(browserIntent, all);
            } else {
                chosen = resolveDockSlot(cameraIntent, all);
            }
            if (chosen != null) {
                ComponentName comp = chosen.getComponentName();
                if (comp == null || dockUsed.contains(comp)) {
                    chosen = null;
                } else {
                    dockUsed.add(comp);
                }
            }
            if (chosen == null) {
                for (LauncherActivityInfo info : all) {
                    ComponentName comp = info.getComponentName();
                    if (comp == null || dockUsed.contains(comp)) {
                        continue;
                    }
                    chosen = info;
                    dockUsed.add(comp);
                    break;
                }
            }
            dock[slot] = chosen;
        }

        dockApps = dock;
        allApps = all;
        infoByKey.clear();
        for (LauncherActivityInfo info : all) {
            if (info == null) {
                continue;
            }
            String key = componentKey(info);
            if (!key.isEmpty()) {
                infoByKey.put(key, info);
            }
        }
        remainingApps = new ArrayList<LauncherActivityInfo>();
        for (LauncherActivityInfo info : all) {
            ComponentName comp = info.getComponentName();
            if (comp != null && dockUsed.contains(comp)) {
                continue;
            }
            remainingApps.add(info);
        }
    }

    private LauncherActivityInfo resolveDockSlot(Intent intent, List<LauncherActivityInfo> all) {
        try {
            PackageManager pm = getPackageManager();
            ResolveInfo resolved = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (resolved == null || resolved.activityInfo == null) {
                return null;
            }
            String pkg = resolved.activityInfo.packageName;
            String cls = resolved.activityInfo.name;
            if (pkg == null) {
                return null;
            }
            if ("android".equals(pkg) || "resolver".equalsIgnoreCase(pkg)) {
                return null;
            }
            if (pkg.toLowerCase(Locale.ROOT).contains("resolver")) {
                return null;
            }
            if (cls != null && cls.contains("ResolverActivity")) {
                return null;
            }
            LauncherActivityInfo firstMatch = null;
            for (LauncherActivityInfo info : all) {
                ComponentName comp = info.getComponentName();
                if (comp == null || !pkg.equals(comp.getPackageName())) {
                    continue;
                }
                if (cls != null && cls.equals(comp.getClassName())) {
                    return info;
                }
                if (firstMatch == null) {
                    firstMatch = info;
                }
            }
            return firstMatch;
        } catch (Exception e) {
            return null;
        }
    }

    private List<LauncherActivityInfo> queryLauncherActivities() {
        List<LauncherActivityInfo> result = new ArrayList<LauncherActivityInfo>();
        try {
            LauncherApps launcherApps =
                    (LauncherApps) getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return result;
            }
            List<LauncherActivityInfo> all =
                    launcherApps.getActivityList(null, Process.myUserHandle());
            if (all == null) {
                return result;
            }
            String ownPackage = getPackageName();
            Set<ComponentName> seen = new HashSet<ComponentName>();
            for (LauncherActivityInfo info : all) {
                try {
                    ComponentName component = info.getComponentName();
                    if (component == null) {
                        continue;
                    }
                    if (ownPackage.equals(component.getPackageName())) {
                        continue;
                    }
                    if (!seen.add(component)) {
                        continue;
                    }
                    result.add(info);
                } catch (Throwable t) {
                }
            }
            Collections.sort(result, new Comparator<LauncherActivityInfo>() {
                @Override
                public int compare(LauncherActivityInfo a, LauncherActivityInfo b) {
                    String la = safeLabel(a);
                    String lb = safeLabel(b);
                    int c = String.CASE_INSENSITIVE_ORDER.compare(la, lb);
                    if (c != 0) {
                        return c;
                    }
                    return componentKey(a).compareTo(componentKey(b));
                }
            });
        } catch (Throwable t) {
        }
        return result;
    }

    private static String safeLabel(LauncherActivityInfo info) {
        try {
            CharSequence cs = info.getLabel();
            if (cs != null) {
                return cs.toString();
            }
        } catch (Throwable t) {
        }
        try {
            ComponentName component = info.getComponentName();
            if (component != null) {
                return component.getPackageName();
            }
        } catch (Throwable t) {
        }
        return "";
    }

    private static String componentKey(LauncherActivityInfo info) {
        try {
            ComponentName component = info.getComponentName();
            if (component != null) {
                return component.flattenToString();
            }
        } catch (Throwable t) {
        }
        return "";
    }

    private void applyGeometry(int width, int height, int topInset, int bottomInset) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (width == lastGeomW && height == lastGeomH && topInset == lastGeomTop
                && bottomInset == lastGeomBottom) {
            return;
        }
        boolean widthChanged = width != lastGeomW;
        boolean sizeChanged = widthChanged || height != lastGeomH;
        lastGeomW = width;
        lastGeomH = height;
        lastGeomTop = topInset;
        lastGeomBottom = bottomInset;
        winW = width;
        winH = height;
        topInsetPx = topInset;

        computeGeometry(width, height, topInset);
        ensureLayout();
        if (libraryPage != null) {
            libraryPage.setGeometry(width, height, topInset, bottomInset,
                    gridLeftF, colPitchF, rowPitchF);
        }

        if (widthChanged) {
            iconGeneration++;
            iconCache.clear();
            iconWaiters.clear();
            runnableWaiters.clear();
            iconLoading.clear();
        }
        if (sizeChanged) {
            startWallpaperLoad();
        }
        rebuildPages();
        if (libraryPage != null) {
            libraryPage.setApps(allApps);
        }
        if (widthChanged || !dockBuilt) {
            dockBuilt = true;
            rebuildDock();
        }
        if (editor != null) {
            editor.onLayoutRebuilt();
        }
    }

    private void computeGeometry(int width, int height, int topInset) {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float density = dm.density;
        float widthF = (float) width;
        float iconSideF = widthF * ICON_SIDE_FRAC;
        colPitchF = widthF * COL_PITCH_FRAC;
        rowPitchF = widthF * ROW_PITCH_FRAC;
        gridLeftF = (widthF - (3f * colPitchF + iconSideF)) * 0.5f;

        iconSide = Math.round(iconSideF);
        shadowMargin = Math.round(14f * density);
        iconViewSize = iconSide + 2 * shadowMargin;
        float firstTopF = Math.max(widthF * FIRST_ROW_FRAC, topInset + 12f * density);
        firstRowTop = Math.round(firstTopF);

        dockLeft = Math.round(widthF * DOCK_MARGIN_FRAC);
        dockWidth = width - 2 * dockLeft;
        dockHeight = Math.round(widthF * DOCK_HEIGHT_FRAC);
        dockTop = height - dockLeft - dockHeight;
        dockRadius = Math.round(widthF * DOCK_RADIUS_FRAC);
        widgetRadius = Math.round(widthF * WIDGET_RADIUS_FRAC);

        int col0 = Math.round(gridLeftF);
        int col3 = Math.round(gridLeftF + 3f * colPitchF);
        widgetLeft = col0;
        widgetWidth = (col3 + iconSide) - col0;
        widgetTop = firstRowTop;
        widgetHeight = Math.round(rowPitchF + iconSideF);

        dotsHeight = Math.max(1, Math.round(5f * density));
        dotsTop = dockTop - Math.round(20f * density) - dotsHeight;

        float dotsArea = (20f + 5f + 12f) * density;
        float available = (dockTop - dotsArea) - firstTopF;
        rowsFit = 1 + (int) ((available - iconSideF) / rowPitchF);
        if (rowsFit < 1) {
            rowsFit = 1;
        }
        if (rowsFit > 6) {
            rowsFit = 6;
        }
        page1Slots = Math.max(0, Math.min(2, rowsFit - 2)) * 4;
        capFirst = Math.max(0, rowsFit - 2) * 4;
        capOther = rowsFit * 4;
    }

    private void ensureLayout() {
        if (layout == null) {
            layout = Arrange.Layout.load(getFilesDir(), capFirst, capOther,
                    infoByKey.keySet());
            if (layout == null) {
                List<String> dockKeys = new ArrayList<String>();
                for (LauncherActivityInfo info : dockApps) {
                    if (info == null) {
                        continue;
                    }
                    String key = componentKey(info);
                    if (!key.isEmpty()) {
                        dockKeys.add(key);
                    }
                }
                List<String> appKeys = new ArrayList<String>();
                for (LauncherActivityInfo info : remainingApps) {
                    if (info == null) {
                        continue;
                    }
                    String key = componentKey(info);
                    if (!key.isEmpty()) {
                        appKeys.add(key);
                    }
                }
                layout = Arrange.Layout.first(capFirst, capOther, dockKeys, appKeys,
                        Math.min(page1Slots, capFirst));
                Arrange.Layout.save(getFilesDir(), layout);
            }
        } else if (layout.capFirst != capFirst || layout.capOther != capOther) {
            Arrange.Layout re = Arrange.Layout.parse(layout.serialize(), capFirst, capOther);
            if (re != null) {
                layout = re;
            }
        }
    }

    LauncherActivityInfo infoFor(String key) {
        if (key == null || infoByKey == null) {
            return null;
        }
        return infoByKey.get(key);
    }

    void applyLayout(Arrange.Layout next, int openPage) {
        layout = next;
        Arrange.Layout.save(getFilesDir(), layout);
        rebuildPages(openPage);
        rebuildDock();
        if (editor != null) {
            editor.onLayoutRebuilt();
        }
    }

    List<IconView> iconViews() {
        List<IconView> result = new ArrayList<IconView>();
        if (glassPager != null) {
            for (int i = 0; i < glassPager.getChildCount(); i++) {
                View child = glassPager.getChildAt(i);
                if (!(child instanceof GridPage)) {
                    continue;
                }
                ViewGroup page = (ViewGroup) child;
                for (int j = 0; j < page.getChildCount(); j++) {
                    View v = page.getChildAt(j);
                    if (v instanceof IconView) {
                        result.add((IconView) v);
                    }
                }
            }
        }
        if (dockView != null) {
            for (int i = 0; i < dockView.getChildCount(); i++) {
                View v = dockView.getChildAt(i);
                if (v instanceof IconView) {
                    result.add((IconView) v);
                }
            }
        }
        return result;
    }

    private void rebuildPages() {
        int openPage = 0;
        if (glassPager != null && glassPager.getChildCount() > 0) {
            openPage = Math.max(0,
                    Math.min(glassPager.getCurrentPageIndex(),
                            glassPager.getChildCount() - 1));
        }
        rebuildPages(openPage);
    }

    private void rebuildPages(int openPage) {
        if (glassPager == null) {
            return;
        }
        glassPager.scrollTo(0, 0);
        glassPager.removeAllViews();

        int pages = 0;
        if (layout != null && layout.pages != null) {
            pages = layout.pages.size();
            for (int i = 0; i < pages; i++) {
                GridPage page = new GridPage(this);
                if (i == 0) {
                    WidgetView widget = new WidgetView(this, widgetRadius);
                    widget.setBlurred(currentBlurred, winW, winH);
                    page.addView(widget);
                    widgetView = widget;
                    glassPager.setWidgetGlass(widget);
                }
                List<String> entries = layout.pages.get(i);
                if (entries != null) {
                    for (int pos = 0; pos < entries.size(); pos++) {
                        String key = entries.get(pos);
                        if (key == null) {
                            continue;
                        }
                        LauncherActivityInfo info = infoFor(key);
                        if (info == null) {
                            continue;
                        }
                        IconView iconView = new IconView(this, info,
                                (i == 0 ? 8 : 0) + pos);
                        iconView.page = i;
                        iconView.pos = pos;
                        iconView.key = key;
                        page.addView(iconView);
                    }
                }
                glassPager.addView(page);
            }
        }

        if (libraryPage != null) {
            glassPager.addView(libraryPage);
            if (currentBlurred != null) {
                libraryPage.setBackdrop(currentBlurred, winW, winH);
            }
        }

        if (dotsView != null) {
            int homePageCount = Math.max(1, glassPager.getChildCount() - 1);
            dotsView.setState(homePageCount,
                    Math.min(glassPager.getCurrentPageIndex(), homePageCount - 1));
        }

        glassPager.scrollTo(Math.max(0, Math.min(openPage, pages - 1)) * winW, 0);
    }

    private void rebuildDock() {
        if (dockView == null) {
            return;
        }
        dockView.removeAllViews();
        GlassView glass = new GlassView(this, dockRadius);
        glass.setBlurred(currentBlurred, winW, winH);
        dockGlass = glass;
        dockView.addView(glass, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (layout != null && layout.dock != null) {
            for (int k = 0; k < layout.dock.size(); k++) {
                String key = layout.dock.get(k);
                if (key == null) {
                    continue;
                }
                LauncherActivityInfo info = infoFor(key);
                if (info == null) {
                    continue;
                }
                IconView iconView = new IconView(this, info, k);
                iconView.inDock = true;
                iconView.pos = k;
                iconView.key = key;
                dockView.addView(iconView, new FrameLayout.LayoutParams(
                        iconViewSize, iconViewSize));
            }
        }
    }

    int iconSide() {
        return iconSide;
    }

    int shadowMargin() {
        return shadowMargin;
    }

    Bitmap iconBitmap(ComponentName comp, LauncherActivityInfo info, Runnable onReady) {
        if (comp == null || info == null) {
            return null;
        }
        return loadIcon(comp, info, null, onReady);
    }

    private void requestIcon(IconView view, LauncherActivityInfo info) {
        if (view == null || info == null) {
            return;
        }
        final ComponentName comp;
        try {
            comp = info.getComponentName();
        } catch (Throwable t) {
            return;
        }
        if (comp == null) {
            return;
        }
        loadIcon(comp, info, view, null);
    }

    private Bitmap loadIcon(ComponentName comp, LauncherActivityInfo info, IconView view,
                            Runnable onReady) {
        Bitmap cached = iconCache.get(comp);
        if (cached != null && !cached.isRecycled()) {
            if (view != null) {
                view.setIconBitmap(cached);
            }
            return cached;
        }
        if (view != null) {
            List<IconView> waiters = iconWaiters.get(comp);
            if (waiters == null) {
                waiters = new ArrayList<IconView>();
                iconWaiters.put(comp, waiters);
            }
            waiters.add(view);
        }
        if (onReady != null) {
            List<Runnable> ready = runnableWaiters.get(comp);
            if (ready == null) {
                ready = new ArrayList<Runnable>();
                runnableWaiters.put(comp, ready);
            }
            ready.add(onReady);
        }
        if (!iconLoading.add(comp)) {
            return null;
        }
        if (bgExecutor == null || bgExecutor.isShutdown()) {
            iconLoading.remove(comp);
            return null;
        }
        final int side = iconSide;
        final int margin = shadowMargin;
        final int gen = iconGeneration;
        final float density = getResources().getDisplayMetrics().density;
        try {
            bgExecutor.execute(() -> {
                Bitmap rendered = null;
                try {
                    rendered = renderIconBitmap(info, side, margin, density);
                } catch (Throwable t) {
                    rendered = null;
                }
                final Bitmap result = rendered;
                mainHandler.post(() -> {
                    if (gen != iconGeneration) {
                        if (result != null && !result.isRecycled()) {
                            result.recycle();
                        }
                        return;
                    }
                    iconLoading.remove(comp);
                    if (result == null) {
                        iconWaiters.remove(comp);
                        runnableWaiters.remove(comp);
                        return;
                    }
                    if (isDestroyed() || destroyed) {
                        if (!result.isRecycled()) {
                            result.recycle();
                        }
                        return;
                    }
                    iconCache.put(comp, result);
                    List<IconView> waiting = iconWaiters.remove(comp);
                    if (waiting != null) {
                        for (IconView v : waiting) {
                            v.setIconBitmap(result);
                        }
                    }
                    List<Runnable> ready = runnableWaiters.remove(comp);
                    if (ready != null) {
                        for (Runnable r : ready) {
                            try {
                                r.run();
                            } catch (Throwable t) {
                            }
                        }
                    }
                });
            });
        } catch (Exception e) {
            iconLoading.remove(comp);
        }
        return null;
    }

    private static Bitmap renderIconBitmap(LauncherActivityInfo info, int side, int margin,
                                           float density) {
        int size = side + 2 * margin;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        float left = (float) margin;
        float top = (float) margin;
        float right = (float) (margin + side);
        float bottom = (float) (margin + side);
        float radius = side * 0.25f;

        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(0x40000000);
        shadowPaint.setMaskFilter(
                new BlurMaskFilter(10f * density, BlurMaskFilter.Blur.NORMAL));
        float offsetY = 4f * density;
        canvas.drawRoundRect(left, top + offsetY, right, bottom + offsetY,
                radius, radius, shadowPaint);

        Drawable icon = null;
        try {
            icon = info.getIcon(0);
        } catch (Throwable t) {
        }
        if (icon == null) {
            try {
                icon = info.getBadgedIcon(0);
            } catch (Throwable t) {
            }
        }
        if (icon == null) {
            bitmap.recycle();
            return null;
        }

        int layer = canvas.saveLayer(left, top, right, bottom, null);
        if (icon instanceof AdaptiveIconDrawable) {
            AdaptiveIconDrawable adaptive = (AdaptiveIconDrawable) icon;
            Drawable background = adaptive.getBackground();
            Drawable foreground = adaptive.getForeground();
            float expand = side * 0.25f;
            int l = Math.round(left - expand);
            int t = Math.round(top - expand);
            int r = Math.round(right + expand);
            int b = Math.round(bottom + expand);
            if (background != null) {
                background.setBounds(l, t, r, b);
                background.draw(canvas);
            }
            if (foreground != null) {
                foreground.setBounds(l, t, r, b);
                foreground.draw(canvas);
            }
        } else {
            Paint whitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            whitePaint.setColor(Color.WHITE);
            canvas.drawRoundRect(left, top, right, bottom, radius, radius, whitePaint);
            icon.setBounds(Math.round(left), Math.round(top),
                    Math.round(right), Math.round(bottom));
            icon.draw(canvas);
        }
        Path maskPath = new Path();
        maskPath.addRoundRect(left, top, right, bottom, radius, radius, Path.Direction.CW);
        maskPath.setFillType(Path.FillType.INVERSE_WINDING);
        Paint maskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        maskPaint.setColor(Color.BLACK);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        canvas.drawPath(maskPath, maskPaint);
        canvas.restoreToCount(layer);
        return bitmap;
    }

    private void launchApp(IconView view) {
        if (view == null) {
            return;
        }
        int margin = view.getMargin();
        int side = view.getIconSide();
        launch(view, view.component, margin, margin, side, side);
    }

    void launch(View anchor, ComponentName comp, int ax, int ay, int aw, int ah) {
        try {
            LauncherApps launcherApps =
                    (LauncherApps) getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null || anchor == null || comp == null) {
                return;
            }
            int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            Rect sourceBounds = new Rect(loc[0] + ax, loc[1] + ay,
                    loc[0] + ax + aw, loc[1] + ay + ah);
            ActivityOptions options = ActivityOptions.makeScaleUpAnimation(anchor, ax, ay, aw, ah);
            launcherApps.startMainActivity(comp, Process.myUserHandle(),
                    sourceBounds, options != null ? options.toBundle() : null);
            try {
                if (usage != null) {
                    usage.record(comp);
                }
            } catch (Throwable t) {
            }
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir la app", Toast.LENGTH_SHORT).show();
        }
    }

    void openPhotoPicker() {
        try {
            Intent intent = new Intent(MediaStore.ACTION_PICK_IMAGES);
            pickerOpen = true;
            startActivityForResult(intent, REQUEST_PICK_IMAGE);
        } catch (Exception e) {
            showPhotoError();
        }
    }

    private void showPhotoError() {
        if (isDestroyed() || destroyed) {
            return;
        }
        Toast.makeText(this, "No se pudo usar la foto", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        pickerOpen = false;
        if (requestCode != REQUEST_PICK_IMAGE) {
            return;
        }
        if (resultCode != RESULT_OK) {
            return;
        }
        if (data == null) {
            showPhotoError();
            return;
        }
        final Uri uri = data.getData();
        if (uri == null) {
            showPhotoError();
            return;
        }
        final int width = winW;
        final int height = winH;
        if (width <= 0 || height <= 0) {
            showPhotoError();
            return;
        }
        if (bgExecutor == null || bgExecutor.isShutdown()) {
            return;
        }
        try {
            bgExecutor.execute(() -> {
                try {
                    WallpaperSet set = processPickedImage(uri, width, height);
                    mainHandler.post(() -> {
                        if (isDestroyed() || destroyed) {
                            recycleSet(set);
                            return;
                        }
                        if (width != winW || height != winH) {
                            recycleSet(set);
                            return;
                        }
                        applyWallpaperSet(set.wall, set.blurred, set.steps);
                    });
                } catch (Exception e) {
                    postPhotoError();
                } catch (OutOfMemoryError e) {
                    postPhotoError();
                }
            });
        } catch (Exception e) {
            postPhotoError();
        }
    }

    private void postPhotoError() {
        mainHandler.post(() -> {
            if (!isDestroyed() && !destroyed) {
                Toast.makeText(Look.this, "No se pudo usar la foto", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private WallpaperSet processPickedImage(Uri uri, int width, int height) throws IOException {
        ContentResolver resolver = getContentResolver();
        Bitmap decoded = decodePhoto(resolver, uri, width, height);
        if (decoded == null) {
            throw new IOException("decode failed");
        }
        Bitmap current = decoded;
        try {
            int orientation = readExifOrientation(resolver, uri);
            Bitmap oriented = applyExifOrientation(current, orientation);
            if (oriented != current) {
                current.recycle();
                current = oriented;
            }
            int bw = current.getWidth();
            int bh = current.getHeight();
            float scale = Math.max(width / (float) bw, height / (float) bh);
            if (scale < 1f) {
                int nw = Math.max(1, Math.round(bw * scale));
                int nh = Math.max(1, Math.round(bh * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(current, nw, nh, true);
                if (scaled != current) {
                    current.recycle();
                    current = scaled;
                }
            }
            float density = getResources().getDisplayMetrics().density;
            WallpaperSet set = buildWallpaperSet(current, width, height, density);
            try {
                writeWallpaperFile(current);
            } catch (Throwable t) {
                recycleSet(set);
                throw t;
            }
            return set;
        } finally {
            if (current != null && !current.isRecycled()) {
                current.recycle();
            }
        }
    }

    private static Bitmap decodePhoto(ContentResolver resolver, Uri uri, int width, int height)
            throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                throw new IOException("no stream");
            }
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("bad bounds");
        }
        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= width
                && bounds.outHeight / (sample * 2) >= height) {
            sample *= 2;
        }
        BitmapFactory.Options decode = new BitmapFactory.Options();
        decode.inSampleSize = sample;
        decode.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                throw new IOException("no stream");
            }
            return BitmapFactory.decodeStream(in, null, decode);
        }
    }

    private static int readExifOrientation(ContentResolver resolver, Uri uri) {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) {
                return ExifInterface.ORIENTATION_NORMAL;
            }
            ExifInterface exif = new ExifInterface(in);
            return exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL);
        } catch (Exception e) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
    }

    private static Bitmap applyExifOrientation(Bitmap source, int orientation) {
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.setScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.setRotate(180f);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.setScale(1f, -1f);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.setRotate(90f);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(-90f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.setRotate(-90f);
                break;
            default:
                return source;
        }
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(),
                matrix, true);
    }

    private void writeWallpaperFile(Bitmap bitmap) throws IOException {
        File dir = getFilesDir();
        File temp = new File(dir, "wallpaper.tmp");
        File target = new File(dir, "wallpaper.jpg");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)) {
                throw new IOException("compress failed");
            }
            out.flush();
        }
        if (target.exists() && !target.delete()) {
            throw new IOException("delete failed");
        }
        if (!temp.renameTo(target)) {
            throw new IOException("rename failed");
        }
    }

    private void startWallpaperLoad() {
        final int width = winW;
        final int height = winH;
        if (width <= 0 || height <= 0) {
            return;
        }
        if (bgExecutor == null || bgExecutor.isShutdown()) {
            return;
        }
        final int gen = ++wallpaperGeneration;
        final float density = getResources().getDisplayMetrics().density;
        try {
            bgExecutor.execute(() -> loadWallpaperTask(gen, width, height, density));
        } catch (Exception e) {
        }
    }

    private void loadWallpaperTask(int gen, int width, int height, float density) {
        WallpaperSet set = null;
        Bitmap source = null;
        try {
            File file = new File(getFilesDir(), "wallpaper.jpg");
            if (file.exists()) {
                try {
                    source = BitmapFactory.decodeFile(file.getAbsolutePath());
                } catch (Exception e) {
                    source = null;
                } catch (OutOfMemoryError e) {
                    source = null;
                }
            }
            if (source == null) {
                try (InputStream in = getAssets().open("wall.jpg")) {
                    source = BitmapFactory.decodeStream(in);
                } catch (Exception e) {
                    source = null;
                } catch (OutOfMemoryError e) {
                    source = null;
                }
            }
        } catch (Exception e) {
            source = null;
        } catch (OutOfMemoryError e) {
            source = null;
        }
        if (source != null) {
            try {
                set = buildWallpaperSet(source, width, height, density);
            } catch (Exception e) {
                set = null;
            } catch (OutOfMemoryError e) {
                set = null;
            } finally {
                if (!source.isRecycled()) {
                    source.recycle();
                }
            }
        }
        if (set == null) {
            try {
                set = buildSolidSet(width, height);
            } catch (Exception e) {
                set = null;
            } catch (OutOfMemoryError e) {
                set = null;
            }
        }
        final WallpaperSet result = set;
        if (result == null) {
            return;
        }
        mainHandler.post(() -> {
            if (isDestroyed() || destroyed) {
                recycleSet(result);
                return;
            }
            if (gen != wallpaperGeneration) {
                recycleSet(result);
                return;
            }
            if (width != winW || height != winH) {
                recycleSet(result);
                return;
            }
            applyWallpaperSet(result.wall, result.blurred, result.steps);
        });
    }

    private static WallpaperSet buildWallpaperSet(Bitmap source, int width, int height,
                                                  float density) {
        Bitmap wall = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        wall.eraseColor(FALLBACK_COLOR);
        Canvas canvas = new Canvas(wall);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG
                | Paint.ANTI_ALIAS_FLAG);
        float srcW = source.getWidth();
        float srcH = source.getHeight();
        float dstAspect = width / (float) height;
        RectF srcRect = new RectF();
        if (srcW / srcH > dstAspect) {
            float cropW = srcH * dstAspect;
            float left = (srcW - cropW) * 0.5f;
            srcRect.set(left, 0f, left + cropW, srcH);
        } else {
            float cropH = srcW / dstAspect;
            float top = (srcH - cropH) * 0.5f;
            srcRect.set(0f, top, srcW, top + cropH);
        }
        RectF dstRect = new RectF(0f, 0f, (float) width, (float) height);
        Matrix matrix = new Matrix();
        matrix.setRectToRect(srcRect, dstRect, Matrix.ScaleToFit.FILL);
        canvas.drawBitmap(source, matrix, paint);

        int smallW = Math.max(1, Math.round(width / 8f));
        int smallH = Math.max(1, Math.round(height / 8f));
        Bitmap small = Bitmap.createScaledBitmap(wall, smallW, smallH, true);
        int[] pixels = new int[smallW * smallH];
        small.getPixels(pixels, 0, smallW, 0, 0, smallW, smallH);
        small.recycle();

        int radius = Math.max(1, Math.round(40f * density / 8f));
        boxBlur3(pixels, smallW, smallH, radius);

        Bitmap smallBlurred = Bitmap.createBitmap(smallW, smallH, Bitmap.Config.ARGB_8888);
        smallBlurred.setPixels(pixels, 0, smallW, 0, 0, smallW, smallH);
        Bitmap blurred = Bitmap.createBitmap(smallW, smallH, Bitmap.Config.ARGB_8888);
        Canvas blurCanvas = new Canvas(blurred);
        Paint blurPaint = new Paint();
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(1.4f);
        blurPaint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        blurCanvas.drawBitmap(smallBlurred, 0f, 0f, blurPaint);
        smallBlurred.recycle();

        int stepW = Math.max(1, width / 4);
        int stepH = Math.max(1, height / 4);
        Bitmap quarter = Bitmap.createScaledBitmap(wall, stepW, stepH, true);
        int[] stepPixels = new int[stepW * stepH];
        quarter.getPixels(stepPixels, 0, stepW, 0, 0, stepW, stepH);
        quarter.recycle();
        int[] stepRadiiDp = { 10, 20, 30, 40 };
        Bitmap[] steps = new Bitmap[stepRadiiDp.length];
        for (int i = 0; i < stepRadiiDp.length; i++) {
            int[] copy = new int[stepPixels.length];
            System.arraycopy(stepPixels, 0, copy, 0, copy.length);
            int stepRadius = Math.max(1, Math.round(stepRadiiDp[i] * density / 4f));
            boxBlur3Fast(copy, stepW, stepH, stepRadius);
            Bitmap step = Bitmap.createBitmap(stepW, stepH, Bitmap.Config.ARGB_8888);
            step.setPixels(copy, 0, stepW, 0, 0, stepW, stepH);
            steps[i] = step;
        }
        return new WallpaperSet(wall, blurred, steps);
    }

    private static WallpaperSet buildSolidSet(int width, int height) {
        Bitmap wall = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        wall.eraseColor(FALLBACK_COLOR);
        Bitmap blurred = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        blurred.eraseColor(FALLBACK_COLOR);
        Bitmap[] steps = new Bitmap[4];
        for (int i = 0; i < steps.length; i++) {
            steps[i] = blurred;
        }
        return new WallpaperSet(wall, blurred, steps);
    }

    private static void boxBlur3Fast(int[] pixels, int w, int h, int radius) {
        if (radius <= 0 || w <= 0 || h <= 0) {
            return;
        }
        int[] temp = new int[pixels.length];
        for (int pass = 0; pass < 3; pass++) {
            blurHorizontalFast(pixels, temp, w, h, radius);
            blurVerticalFast(temp, pixels, w, h, radius);
        }
    }

    private static void blurHorizontalFast(int[] src, int[] dst, int w, int h, int radius) {
        int count = radius * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int sumR = 0;
            int sumG = 0;
            int sumB = 0;
            for (int k = -radius; k <= radius; k++) {
                int xx = k < 0 ? 0 : (k >= w ? w - 1 : k);
                int p = src[row + xx];
                sumR += (p >> 16) & 0xFF;
                sumG += (p >> 8) & 0xFF;
                sumB += p & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                dst[row + x] = 0xFF000000
                        | ((sumR / count) << 16)
                        | ((sumG / count) << 8)
                        | (sumB / count);
                int addX = x + radius + 1;
                if (addX >= w) {
                    addX = w - 1;
                }
                int dropX = x - radius;
                if (dropX < 0) {
                    dropX = 0;
                }
                int add = src[row + addX];
                int drop = src[row + dropX];
                sumR += ((add >> 16) & 0xFF) - ((drop >> 16) & 0xFF);
                sumG += ((add >> 8) & 0xFF) - ((drop >> 8) & 0xFF);
                sumB += (add & 0xFF) - (drop & 0xFF);
            }
        }
    }

    private static void blurVerticalFast(int[] src, int[] dst, int w, int h, int radius) {
        int count = radius * 2 + 1;
        for (int x = 0; x < w; x++) {
            int sumR = 0;
            int sumG = 0;
            int sumB = 0;
            for (int k = -radius; k <= radius; k++) {
                int yy = k < 0 ? 0 : (k >= h ? h - 1 : k);
                int p = src[yy * w + x];
                sumR += (p >> 16) & 0xFF;
                sumG += (p >> 8) & 0xFF;
                sumB += p & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                dst[y * w + x] = 0xFF000000
                        | ((sumR / count) << 16)
                        | ((sumG / count) << 8)
                        | (sumB / count);
                int addY = y + radius + 1;
                if (addY >= h) {
                    addY = h - 1;
                }
                int dropY = y - radius;
                if (dropY < 0) {
                    dropY = 0;
                }
                int add = src[addY * w + x];
                int drop = src[dropY * w + x];
                sumR += ((add >> 16) & 0xFF) - ((drop >> 16) & 0xFF);
                sumG += ((add >> 8) & 0xFF) - ((drop >> 8) & 0xFF);
                sumB += (add & 0xFF) - (drop & 0xFF);
            }
        }
    }

    private static void boxBlur3(int[] pixels, int width, int height, int radius) {
        if (radius <= 0 || width <= 0 || height <= 0) {
            return;
        }
        int[] temp = new int[pixels.length];
        for (int pass = 0; pass < 3; pass++) {
            blurHorizontal(pixels, temp, width, height, radius);
            blurVertical(temp, pixels, width, height, radius);
        }
    }

    private static void blurHorizontal(int[] src, int[] dst, int width, int height, int radius) {
        int count = radius * 2 + 1;
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int sumR = 0;
                int sumG = 0;
                int sumB = 0;
                for (int k = -radius; k <= radius; k++) {
                    int xx = x + k;
                    if (xx < 0) {
                        xx = 0;
                    } else if (xx >= width) {
                        xx = width - 1;
                    }
                    int p = src[row + xx];
                    sumR += (p >> 16) & 0xFF;
                    sumG += (p >> 8) & 0xFF;
                    sumB += p & 0xFF;
                }
                dst[row + x] = 0xFF000000
                        | ((sumR / count) << 16)
                        | ((sumG / count) << 8)
                        | (sumB / count);
            }
        }
    }

    private static void blurVertical(int[] src, int[] dst, int width, int height, int radius) {
        int count = radius * 2 + 1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int sumR = 0;
                int sumG = 0;
                int sumB = 0;
                for (int k = -radius; k <= radius; k++) {
                    int yy = y + k;
                    if (yy < 0) {
                        yy = 0;
                    } else if (yy >= height) {
                        yy = height - 1;
                    }
                    int p = src[yy * width + x];
                    sumR += (p >> 16) & 0xFF;
                    sumG += (p >> 8) & 0xFF;
                    sumB += p & 0xFF;
                }
                dst[y * width + x] = 0xFF000000
                        | ((sumR / count) << 16)
                        | ((sumG / count) << 8)
                        | (sumB / count);
            }
        }
    }

    private void applyWallpaperSet(Bitmap wall, Bitmap blurred, Bitmap[] steps) {
        currentWall = wall;
        currentBlurred = blurred;
        if (wallView != null) {
            wallView.setWallpaper(wall);
            wallView.setSteps(steps);
        }
        if (widgetView != null) {
            widgetView.setBlurred(blurred, winW, winH);
        }
        if (dockGlass != null) {
            dockGlass.setBlurred(blurred, winW, winH);
        }
        if (libraryPage != null) {
            libraryPage.setBackdrop(blurred, winW, winH);
        }
    }

    private static void recycleSet(WallpaperSet set) {
        if (set == null) {
            return;
        }
        if (set.wall != null && !set.wall.isRecycled()) {
            set.wall.recycle();
        }
        if (set.blurred != null && !set.blurred.isRecycled()) {
            set.blurred.recycle();
        }
        if (set.steps != null) {
            for (int i = 0; i < set.steps.length; i++) {
                Bitmap step = set.steps[i];
                if (step != null && !step.isRecycled()) {
                    step.recycle();
                }
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (libraryPage != null) {
            libraryPage.setApps(allApps);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (editor != null && !pickerOpen) {
            editor.endEdit();
        }
        if (libraryPage != null) {
            libraryPage.reset();
        }
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        if (backCallback != null) {
            try {
                getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
            } catch (Throwable t) {
            }
            backCallback = null;
        }
        if (bgExecutor != null) {
            bgExecutor.shutdownNow();
            bgExecutor = null;
        }
        super.onDestroy();
    }

    static class WallpaperSet {
        final Bitmap wall;
        final Bitmap blurred;
        final Bitmap[] steps;

        WallpaperSet(Bitmap wall, Bitmap blurred, Bitmap[] steps) {
            this.wall = wall;
            this.blurred = blurred;
            this.steps = steps;
        }
    }

    static class RootView extends FrameLayout {
        private final Look look;
        private int topInset = 0;
        private int bottomInset = 0;
        private int imeBottom = 0;

        RootView(Look look) {
            super(look);
            this.look = look;
            setOnApplyWindowInsetsListener((v, insets) -> {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                int top = bars.top;
                int bottom = bars.bottom;
                if (top != topInset || bottom != bottomInset) {
                    topInset = top;
                    bottomInset = bottom;
                    v.requestLayout();
                }
                int ime = insets.getInsets(WindowInsets.Type.ime()).bottom;
                if (ime != imeBottom) {
                    imeBottom = ime;
                    if (look.libraryPage != null) {
                        look.libraryPage.setImeBottom(ime);
                    }
                }
                return insets;
            });
        }

        private static void measureExact(View child, int width, int height) {
            child.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            if (width <= 0 || height <= 0) {
                setMeasuredDimension(width, height);
                return;
            }
            look.applyGeometry(width, height, topInset, bottomInset);
            setMeasuredDimension(width, height);
            if (look.wallView != null) {
                measureExact(look.wallView, width, height);
            }
            if (look.glassPager != null) {
                measureExact(look.glassPager, width, height);
            }
            if (look.dotsView != null) {
                measureExact(look.dotsView, width, look.dotsHeight);
            }
            if (look.dockView != null) {
                measureExact(look.dockView, look.dockWidth, look.dockHeight);
            }
            if (look.editor != null) {
                measureExact(look.editor.overlay(), width, height);
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int width = right - left;
            int height = bottom - top;
            if (look.winW <= 0 || look.winH <= 0) {
                return;
            }
            if (look.wallView != null) {
                look.wallView.layout(0, 0, width, height);
            }
            if (look.glassPager != null) {
                look.glassPager.layout(0, 0, width, height);
            }
            if (look.dotsView != null) {
                look.dotsView.layout(0, look.dotsTop, width, look.dotsTop + look.dotsHeight);
            }
            if (look.dockView != null) {
                look.dockView.layout(look.dockLeft, look.dockTop,
                        look.dockLeft + look.dockWidth, look.dockTop + look.dockHeight);
            }
            if (look.editor != null) {
                look.editor.overlay().layout(0, 0, width, height);
            }
        }
    }

    static class WallView extends View {
        private final Paint bitmapPaint = new Paint();
        private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stepOpaquePaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        private final Paint stepAlphaPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        private final RectF stepSrcRect = new RectF();
        private final RectF stepDstRect = new RectF();
        private Bitmap wallpaper;
        private Bitmap[] steps;
        private Matrix[] stepMatrices;
        private float fade;

        WallView(Context context) {
            super(context);
            shadePaint.setStyle(Paint.Style.FILL);
            shadePaint.setDither(true);
            stepOpaquePaint.setAntiAlias(true);
            stepOpaquePaint.setAlpha(255);
            stepAlphaPaint.setAntiAlias(true);
        }

        void setWallpaper(Bitmap bitmap) {
            wallpaper = bitmap;
            invalidate();
        }

        void setBackdrop(Bitmap blurred) {
        }

        void setSteps(Bitmap[] newSteps) {
            steps = newSteps;
            int length = newSteps == null ? 0 : newSteps.length;
            if (stepMatrices == null || stepMatrices.length != length) {
                stepMatrices = new Matrix[length];
                for (int i = 0; i < length; i++) {
                    stepMatrices[i] = new Matrix();
                }
            }
            updateStepMatrices();
            invalidate();
        }

        void setFade(float p) {
            float value = p;
            if (value < 0f) {
                value = 0f;
            }
            if (value > 1f) {
                value = 1f;
            }
            if (fade != value) {
                fade = value;
                invalidate();
            }
        }

        private void updateStepMatrices() {
            if (steps == null || stepMatrices == null) {
                return;
            }
            int w = getWidth();
            int h = getHeight();
            for (int i = 0; i < steps.length && i < stepMatrices.length; i++) {
                Bitmap step = steps[i];
                if (step != null && !step.isRecycled() && w > 0 && h > 0
                        && step.getWidth() > 0 && step.getHeight() > 0) {
                    stepSrcRect.set(0f, 0f, (float) step.getWidth(), (float) step.getHeight());
                    stepDstRect.set(0f, 0f, (float) w, (float) h);
                    stepMatrices[i].setRectToRect(stepSrcRect, stepDstRect,
                            Matrix.ScaleToFit.FILL);
                } else {
                    stepMatrices[i].reset();
                }
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w > 0 && h > 0) {
                LinearGradient gradient = new LinearGradient(0f, 0f, 0f, (float) h,
                        new int[] { 0x590A0806, 0x000A0806, 0x000A0806, 0x590A0806 },
                        new float[] { 0f, 0.30f, 0.70f, 1f },
                        Shader.TileMode.CLAMP);
                shadePaint.setShader(gradient);
            }
            updateStepMatrices();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            if (wallpaper != null && !wallpaper.isRecycled()) {
                canvas.drawBitmap(wallpaper, 0f, 0f, bitmapPaint);
            } else {
                canvas.drawColor(FALLBACK_COLOR);
            }
            if (shadePaint.getShader() != null) {
                canvas.drawRect(0f, 0f, (float) width, (float) height, shadePaint);
            }
            float p = fade;
            if (p > 0f && steps != null && stepMatrices != null) {
                float t = p * 4f;
                int i = (int) t;
                if (i > 3) {
                    i = 3;
                }
                float f = t - i;
                if (i >= 1) {
                    drawStep(canvas, i - 1, stepOpaquePaint);
                    if (i + 1 <= 4 && f > 0f) {
                        stepAlphaPaint.setAlpha((int) (255f * f));
                        drawStep(canvas, i, stepAlphaPaint);
                    }
                } else if (f > 0f) {
                    stepAlphaPaint.setAlpha((int) (255f * f));
                    drawStep(canvas, 0, stepAlphaPaint);
                }
                canvas.drawColor(((int) (0.45f * 255f * p)) << 24);
            }
        }

        private void drawStep(Canvas canvas, int index, Paint paint) {
            if (index < 0 || index >= steps.length || index >= stepMatrices.length) {
                return;
            }
            Bitmap step = steps[index];
            if (step == null || step.isRecycled()) {
                return;
            }
            canvas.drawBitmap(step, stepMatrices[index], paint);
        }
    }

    static class GlassView extends View {
        private final float radius;
        private final float strokeWidth;
        private float borderRadius;
        private final Path clipPath = new Path();
        private final RectF shapeRect = new RectF();
        private final RectF borderRect = new RectF();
        private final RectF blurSrcRect = new RectF();
        private final RectF blurDstRect = new RectF();
        private final Matrix blurMatrix = new Matrix();
        private final Paint bitmapPaint = new Paint();
        private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] loc = new int[2];
        private Bitmap blurred;
        private int winW;
        private int winH;

        GlassView(Context context, int radiusPx) {
            super(context);
            radius = (float) radiusPx;
            float density = context.getResources().getDisplayMetrics().density;
            strokeWidth = Math.max(1f, density);
            bitmapPaint.setFilterBitmap(true);
            bitmapPaint.setDither(true);
            bitmapPaint.setAntiAlias(true);
            tintPaint.setStyle(Paint.Style.FILL);
            tintPaint.setColor(0x5C16120F);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(strokeWidth);
            borderPaint.setColor(0x29FFFFFF);
        }

        // Menus and dialogs: dark enough to read red and white over a light photo.
        void setDark() {
            tintPaint.setColor(0xCC16120F);
            invalidate();
        }

        void setBlurred(Bitmap bitmap, int windowWidth, int windowHeight) {
            blurred = bitmap;
            winW = windowWidth;
            winH = windowHeight;
            if (bitmap != null && windowWidth > 0 && windowHeight > 0) {
                blurSrcRect.set(0f, 0f, (float) bitmap.getWidth(), (float) bitmap.getHeight());
                blurDstRect.set(0f, 0f, (float) windowWidth, (float) windowHeight);
                blurMatrix.setRectToRect(blurSrcRect, blurDstRect, Matrix.ScaleToFit.FILL);
            } else {
                blurMatrix.reset();
            }
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            shapeRect.set(0f, 0f, (float) w, (float) h);
            clipPath.reset();
            clipPath.addRoundRect(shapeRect, radius, radius, Path.Direction.CW);
            float inset = strokeWidth * 0.5f;
            borderRect.set(inset, inset, (float) w - inset, (float) h - inset);
            borderRadius = Math.max(0f, radius - inset);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (blurred == null || blurred.isRecycled()) {
                return;
            }
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0 || winW <= 0 || winH <= 0) {
                return;
            }
            getLocationInWindow(loc);
            canvas.save();
            canvas.clipPath(clipPath);
            canvas.save();
            canvas.translate((float) -loc[0], (float) -loc[1]);
            canvas.drawBitmap(blurred, blurMatrix, bitmapPaint);
            canvas.restore();
            canvas.drawRect(0f, 0f, (float) width, (float) height, tintPaint);
            canvas.drawRoundRect(borderRect, borderRadius, borderRadius, borderPaint);
            canvas.restore();
        }
    }

    static class WidgetView extends GlassView {
        private final Look look;
        private final Paint weekdayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint monthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tempPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint condPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint upcomingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final String weekdayText;
        private final String dayText;
        private final String monthText;
        private final String tempText = "27\u00B0";
        private final String condText = "Despejado";
        private final String upcomingText = "A CONTINUACI\u00D3N";
        private final String titleText = "Revisi\u00F3n de Vellum";
        private final String timeText = "10:30 \u2013 11:00";

        private final float padPx;
        private float innerLeft;
        private float innerTop;
        private float innerRight;
        private float innerBottom;
        private float dividerX;
        private float rightLeftX;
        private float weekdayBaseline;
        private float dayBaseline;
        private float monthBaseline;
        private float tempBaseline;
        private float condBaseline;
        private float upcomingBaseline;
        private float titleBaseline;
        private float timeBaseline;

        WidgetView(Look look, int radiusPx) {
            super(look, radiusPx);
            this.look = look;
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            padPx = 20f * dm.density;
            weekdayText = look.weekdayText != null ? look.weekdayText : "";
            dayText = look.dayText != null ? look.dayText : "";
            monthText = look.monthText != null ? look.monthText : "";

            weekdayPaint.setTypeface(look.typeface500);
            weekdayPaint.setColor(0xFFFF8A5B);
            weekdayPaint.setLetterSpacing(0.08f);
            weekdayPaint.setTextAlign(Paint.Align.LEFT);

            dayPaint.setTypeface(look.typeface200);
            dayPaint.setColor(Color.WHITE);
            dayPaint.setLetterSpacing(-0.03f);
            dayPaint.setTextAlign(Paint.Align.LEFT);

            monthPaint.setTypeface(look.typeface400);
            monthPaint.setColor(0xB8FFFFFF);
            monthPaint.setTextAlign(Paint.Align.LEFT);

            tempPaint.setTypeface(look.typeface200);
            tempPaint.setColor(Color.WHITE);
            tempPaint.setTextAlign(Paint.Align.LEFT);

            condPaint.setTypeface(look.typeface400);
            condPaint.setColor(0xB8FFFFFF);
            condPaint.setTextAlign(Paint.Align.RIGHT);

            upcomingPaint.setTypeface(look.typeface500);
            upcomingPaint.setColor(0x8CFFFFFF);
            upcomingPaint.setLetterSpacing(0.08f);
            upcomingPaint.setTextAlign(Paint.Align.LEFT);

            titlePaint.setTypeface(look.typeface500);
            titlePaint.setColor(Color.WHITE);
            titlePaint.setTextAlign(Paint.Align.LEFT);

            timePaint.setTypeface(look.typeface400);
            timePaint.setColor(0xB8FFFFFF);
            timePaint.setTextAlign(Paint.Align.LEFT);

            dividerPaint.setColor(0x2EFFFFFF);
            dividerPaint.setStyle(Paint.Style.STROKE);
            dividerPaint.setStrokeWidth(Math.max(1f, dm.density));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            computeLayout(w, h);
        }

        private static void setSp(Paint paint, float sp, DisplayMetrics dm) {
            paint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, sp, dm));
        }

        private static float fitWidth(Paint paint, String text, float maxWidth,
                                      float initialSp, DisplayMetrics dm) {
            float sp = initialSp;
            float minSp = initialSp * 0.6f;
            setSp(paint, sp, dm);
            while (paint.measureText(text) > maxWidth && sp > minSp) {
                sp = Math.max(minSp, sp - 0.5f);
                setSp(paint, sp, dm);
            }
            return sp;
        }

        private void computeLayout(int w, int h) {
            DisplayMetrics dm = look.getResources().getDisplayMetrics();
            float density = dm.density;
            innerLeft = padPx;
            innerTop = padPx;
            innerRight = (float) w - padPx;
            innerBottom = (float) h - padPx;
            float innerWidth = Math.max(1f, innerRight - innerLeft);
            float innerHeight = Math.max(1f, innerBottom - innerTop);

            float leftWidth = innerWidth * 0.30f;
            dividerX = innerLeft + leftWidth;
            float rightGap = 14f * density;
            rightLeftX = dividerX + rightGap;
            float rightWidth = Math.max(1f, innerRight - rightLeftX);

            float dayGap = 2f * density;
            float monthGap = 8f * density;
            float weekdaySp = fitWidth(weekdayPaint, weekdayText, leftWidth, 13f, dm);
            float monthSp = fitWidth(monthPaint, monthText, leftWidth, 15f, dm);
            float daySp = fitWidth(dayPaint, dayText, leftWidth, 60f, dm);
            while (true) {
                Paint.FontMetrics fmW = weekdayPaint.getFontMetrics();
                Paint.FontMetrics fmD = dayPaint.getFontMetrics();
                Paint.FontMetrics fmM = monthPaint.getFontMetrics();
                float total = (fmW.descent - fmW.ascent) + dayGap
                        + (fmD.descent - fmD.ascent) + monthGap
                        + (fmM.descent - fmM.ascent);
                if (total <= innerHeight) {
                    break;
                }
                boolean changed = false;
                if (daySp > 36f) {
                    daySp = Math.max(36f, daySp - 0.5f);
                    setSp(dayPaint, daySp, dm);
                    changed = true;
                } else if (monthSp > 9f) {
                    monthSp = Math.max(9f, monthSp - 0.5f);
                    setSp(monthPaint, monthSp, dm);
                    changed = true;
                } else if (weekdaySp > 7.8f) {
                    weekdaySp = Math.max(7.8f, weekdaySp - 0.5f);
                    setSp(weekdayPaint, weekdaySp, dm);
                    changed = true;
                }
                if (!changed) {
                    break;
                }
            }
            Paint.FontMetrics fmW = weekdayPaint.getFontMetrics();
            Paint.FontMetrics fmD = dayPaint.getFontMetrics();
            Paint.FontMetrics fmM = monthPaint.getFontMetrics();
            weekdayBaseline = innerTop - fmW.ascent;
            float dayTop = weekdayBaseline + fmW.descent + dayGap;
            dayBaseline = dayTop - fmD.ascent;
            monthBaseline = innerBottom - fmM.descent;

            float tempSp = 40f;
            float condSp = 15f;
            setSp(tempPaint, tempSp, dm);
            setSp(condPaint, condSp, dm);
            float condGap = 8f * density;
            while (tempPaint.measureText(tempText) + condGap + condPaint.measureText(condText)
                    > rightWidth && (tempSp > 24f || condSp > 9f)) {
                if (tempSp > 24f) {
                    tempSp = Math.max(24f, tempSp - 0.5f);
                }
                if (condSp > 9f) {
                    condSp = Math.max(9f, condSp - 0.5f);
                }
                setSp(tempPaint, tempSp, dm);
                setSp(condPaint, condSp, dm);
            }
            float upcomingSp = fitWidth(upcomingPaint, upcomingText, rightWidth, 12f, dm);
            float titleSp = fitWidth(titlePaint, titleText, rightWidth, 17f, dm);
            float timeSp = fitWidth(timePaint, timeText, rightWidth, 15f, dm);
            float gapUpcoming = 3f * density;
            float gapTitle = 2f * density;
            float topBottomGap = 10f * density;
            while (true) {
                Paint.FontMetrics fmT = tempPaint.getFontMetrics();
                Paint.FontMetrics fmC = condPaint.getFontMetrics();
                float tempH = fmT.descent - fmT.ascent;
                float condRowH = (-fmT.ascent) + fmC.descent;
                float topRowH = Math.max(tempH, condRowH);
                Paint.FontMetrics fmU = upcomingPaint.getFontMetrics();
                Paint.FontMetrics fmTi = titlePaint.getFontMetrics();
                Paint.FontMetrics fmTime = timePaint.getFontMetrics();
                float bottomH = (fmU.descent - fmU.ascent) + gapUpcoming
                        + (fmTi.descent - fmTi.ascent) + gapTitle
                        + (fmTime.descent - fmTime.ascent);
                if (topRowH + topBottomGap + bottomH <= innerHeight) {
                    break;
                }
                boolean changed = false;
                if (tempSp > 24f) {
                    tempSp = Math.max(24f, tempSp - 0.5f);
                    setSp(tempPaint, tempSp, dm);
                    changed = true;
                }
                if (condSp > 9f) {
                    condSp = Math.max(9f, condSp - 0.5f);
                    setSp(condPaint, condSp, dm);
                    changed = true;
                }
                if (upcomingSp > 7.2f) {
                    upcomingSp = Math.max(7.2f, upcomingSp - 0.5f);
                    setSp(upcomingPaint, upcomingSp, dm);
                    changed = true;
                }
                if (titleSp > 10.2f) {
                    titleSp = Math.max(10.2f, titleSp - 0.5f);
                    setSp(titlePaint, titleSp, dm);
                    changed = true;
                }
                if (timeSp > 9f) {
                    timeSp = Math.max(9f, timeSp - 0.5f);
                    setSp(timePaint, timeSp, dm);
                    changed = true;
                }
                if (!changed) {
                    break;
                }
            }
            Paint.FontMetrics fmT = tempPaint.getFontMetrics();
            Paint.FontMetrics fmU = upcomingPaint.getFontMetrics();
            Paint.FontMetrics fmTi = titlePaint.getFontMetrics();
            Paint.FontMetrics fmTime = timePaint.getFontMetrics();
            tempBaseline = innerTop - fmT.ascent;
            condBaseline = tempBaseline;
            timeBaseline = innerBottom - fmTime.descent;
            float titleBottomLine = (timeBaseline + fmTime.ascent) - gapTitle;
            titleBaseline = titleBottomLine - fmTi.descent;
            float upcomingBottomLine = (titleBaseline + fmTi.ascent) - gapUpcoming;
            upcomingBaseline = upcomingBottomLine - fmU.descent;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            canvas.drawLine(dividerX, innerTop, dividerX, innerBottom, dividerPaint);
            canvas.drawText(weekdayText, innerLeft, weekdayBaseline, weekdayPaint);
            canvas.drawText(dayText, innerLeft, dayBaseline, dayPaint);
            canvas.drawText(monthText, innerLeft, monthBaseline, monthPaint);
            canvas.drawText(tempText, rightLeftX, tempBaseline, tempPaint);
            canvas.drawText(condText, innerRight, condBaseline, condPaint);
            canvas.drawText(upcomingText, rightLeftX, upcomingBaseline, upcomingPaint);
            canvas.drawText(titleText, rightLeftX, titleBaseline, titlePaint);
            canvas.drawText(timeText, rightLeftX, timeBaseline, timePaint);
        }
    }

    static class IconView extends View {
        private final Look look;
        final ComponentName component;
        final int slot;
        int page = -1;
        int pos = -1;
        boolean inDock;
        String key;
        private final String label;
        private final int iconSide;
        private final int margin;
        private final float radius;
        private final Paint bitmapPaint = new Paint();
        private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeMinusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float badgeCxPx;
        private final float badgeCyPx;
        private final float badgeRadiusPx;
        private final float badgeMinusHalfPx;
        private final int badgeTouchPx;
        private boolean editing;
        private Bitmap bitmap;

        int getIconSide() {
            return iconSide;
        }

        int getMargin() {
            return margin;
        }

        IconView(Look look, LauncherActivityInfo info, int slot) {
            super(look);
            this.look = look;
            this.slot = slot;
            ComponentName comp = null;
            try {
                comp = info.getComponentName();
            } catch (Throwable t) {
            }
            component = comp;
            label = safeLabel(info);
            iconSide = look.iconSide;
            margin = look.shadowMargin;
            radius = iconSide * 0.25f;
            pressPaint.setColor(0x4D000000);
            float density = look.getResources().getDisplayMetrics().density;
            badgeCxPx = margin + 4f * density;
            badgeCyPx = margin + 4f * density;
            badgeRadiusPx = 12f * density;
            badgeMinusHalfPx = 5f * density;
            badgeTouchPx = Math.max(44, Math.round(44f * density));
            badgeFillPaint.setStyle(Paint.Style.FILL);
            badgeFillPaint.setColor(0xCC1E1A17);
            badgeRingPaint.setStyle(Paint.Style.STROKE);
            badgeRingPaint.setStrokeWidth(1f * density);
            badgeRingPaint.setColor(0x4DFFFFFF);
            badgeMinusPaint.setStyle(Paint.Style.STROKE);
            badgeMinusPaint.setStrokeWidth(2f * density);
            badgeMinusPaint.setStrokeCap(Paint.Cap.ROUND);
            badgeMinusPaint.setColor(0xFFFFFFFF);
            setClickable(true);
            setLongClickable(false);
            setContentDescription(label);
            setOnClickListener(v -> {
                if (look.editor != null && look.editor.isEditing()) {
                    return;
                }
                look.launchApp(this);
            });
            look.requestIcon(this, info);
        }

        void setIconBitmap(Bitmap value) {
            if (bitmap != value) {
                bitmap = value;
                invalidate();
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

        void setEditing(boolean on) {
            if (editing != on) {
                editing = on;
                invalidate();
            }
        }

        float badgeCx() {
            return badgeCxPx;
        }

        float badgeCy() {
            return badgeCyPx;
        }

        int badgeTouch() {
            return badgeTouchPx;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (bitmap == null || bitmap.isRecycled()) {
                return;
            }
            canvas.drawBitmap(bitmap, 0f, 0f, bitmapPaint);
            if (!editing && isPressed()) {
                canvas.drawRoundRect(margin, margin, margin + iconSide, margin + iconSide,
                        radius, radius, pressPaint);
            }
            if (editing) {
                canvas.drawCircle(badgeCxPx, badgeCyPx, badgeRadiusPx, badgeFillPaint);
                canvas.drawCircle(badgeCxPx, badgeCyPx, badgeRadiusPx, badgeRingPaint);
                canvas.drawLine(badgeCxPx - badgeMinusHalfPx, badgeCyPx,
                        badgeCxPx + badgeMinusHalfPx, badgeCyPx, badgeMinusPaint);
            }
        }
    }

    static class GridPage extends ViewGroup {
        private final Look look;

        GridPage(Look look) {
            super(look);
            this.look = look;
        }

        @Override
        protected LayoutParams generateDefaultLayoutParams() {
            return new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child instanceof WidgetView) {
                    child.measure(
                            MeasureSpec.makeMeasureSpec(look.widgetWidth, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(look.widgetHeight, MeasureSpec.EXACTLY));
                } else {
                    int size = look.iconViewSize;
                    child.measure(
                            MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY));
                }
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child instanceof WidgetView) {
                    child.layout(look.widgetLeft, look.widgetTop,
                            look.widgetLeft + look.widgetWidth,
                            look.widgetTop + look.widgetHeight);
                } else if (child instanceof IconView) {
                    IconView iconView = (IconView) child;
                    int col = iconView.slot % 4;
                    int row = iconView.slot / 4;
                    int left = Math.round(look.gridLeftF + col * look.colPitchF)
                            - look.shadowMargin;
                    int top = look.firstRowTop
                            + Math.round(row * look.rowPitchF) - look.shadowMargin;
                    child.layout(left, top, left + look.iconViewSize, top + look.iconViewSize);
                }
            }
        }
    }

    static class GlassPager extends Home.Pager {
        private final Look look;
        private View widgetGlass;
        private DotsView dotsView;
        private ValueAnimator pageAnimator;

        GlassPager(Look look) {
            super(look);
            this.look = look;
        }

        void setWidgetGlass(View view) {
            widgetGlass = view;
        }

        void setDotsView(DotsView view) {
            dotsView = view;
        }

        void goToPage(int page) {
            try {
                int width = getWidth();
                if (width <= 0) {
                    return;
                }
                final int targetX = page * width;
                final int startX = getScrollX();
                cancelPageAnimator();
                if (startX == targetX) {
                    scrollTo(targetX, 0);
                    return;
                }
                final ValueAnimator va = ValueAnimator.ofInt(startX, targetX);
                va.setDuration(250);
                va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        try {
                            int value = (Integer) animation.getAnimatedValue();
                            scrollTo(value, 0);
                        } catch (Throwable t) {
                        }
                    }
                });
                pageAnimator = va;
                va.start();
            } catch (Throwable t) {
            }
        }

        private void cancelPageAnimator() {
            if (pageAnimator != null) {
                ValueAnimator old = pageAnimator;
                pageAnimator = null;
                try {
                    old.cancel();
                } catch (Throwable t) {
                }
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (ev != null && ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                cancelPageAnimator();
            }
            return super.dispatchTouchEvent(ev);
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelPageAnimator();
        }

        @Override
        protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            View widget = widgetGlass;
            if (widget != null) {
                widget.invalidate();
            }
            int n = getChildCount();
            int width = getWidth();
            float p = 0f;
            if (n >= 2 && width > 0) {
                p = (getScrollX() - (n - 2) * (float) width) / width;
                if (p < 0f) {
                    p = 0f;
                } else if (p > 1f) {
                    p = 1f;
                }
            }
            Look look = this.look;
            int visibility = p >= 1f ? View.INVISIBLE : View.VISIBLE;
            if (look != null) {
                WallView wall = look.wallView;
                if (wall != null) {
                    wall.setFade(p);
                }
                DockView dock = look.dockView;
                if (dock != null) {
                    dock.setTranslationY(p * (look.winH - look.dockTop));
                    dock.setAlpha(1f - p);
                    if (dock.getVisibility() != visibility) {
                        dock.setVisibility(visibility);
                    }
                }
                if (p > 0.5f && look.editor != null && look.editor.isEditing()) {
                    look.editor.endEdit();
                }
            }
            DotsView dots = dotsView;
            if (dots != null) {
                dots.setTranslationY(p * (look != null ? look.winH - look.dotsTop : 0));
                dots.setAlpha(1f - p);
                if (dots.getVisibility() != visibility) {
                    dots.setVisibility(visibility);
                }
                int homePageCount = Math.max(1, n - 1);
                int current = getCurrentPageIndex();
                if (current > homePageCount - 1) {
                    current = homePageCount - 1;
                }
                dots.setState(homePageCount, current);
            }
        }
    }

    static class DotsView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pillRect = new RectF();
        private final float dotD;
        private final float gap;
        private final float pillW;
        private int pageCount = 1;
        private int current = 0;

        DotsView(Context context) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            dotD = 5f * density;
            gap = 7f * density;
            pillW = 18f * density;
            dotPaint.setStyle(Paint.Style.FILL);
            dotPaint.setColor(0x73FFFFFF);
            pillPaint.setStyle(Paint.Style.FILL);
            pillPaint.setColor(Color.WHITE);
        }

        void setState(int count, int currentPage) {
            int safeCount = Math.max(1, count);
            int safeCurrent = currentPage;
            if (safeCurrent < 0) {
                safeCurrent = 0;
            }
            if (safeCurrent >= safeCount) {
                safeCurrent = safeCount - 1;
            }
            if (safeCount != pageCount || safeCurrent != current) {
                pageCount = safeCount;
                current = safeCurrent;
                invalidate();
            }
        }

        void setCurrentPage(int page) {
            int safePage = page;
            if (safePage < 0) {
                safePage = 0;
            }
            if (safePage >= pageCount) {
                safePage = pageCount - 1;
            }
            if (safePage != current) {
                current = safePage;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int n = pageCount;
            if (n <= 0) {
                return;
            }
            int cur = current;
            if (cur < 0) {
                cur = 0;
            }
            if (cur >= n) {
                cur = n - 1;
            }
            float width = (float) getWidth();
            if (width <= 0f) {
                return;
            }
            float centerY = getHeight() * 0.5f;
            float total = 0f;
            for (int i = 0; i < n; i++) {
                total += (i == cur) ? pillW : dotD;
                if (i < n - 1) {
                    total += gap;
                }
            }
            float x = (width - total) * 0.5f;
            float half = dotD * 0.5f;
            for (int i = 0; i < n; i++) {
                if (i == cur) {
                    pillRect.set(x, centerY - half, x + pillW, centerY + half);
                    canvas.drawRoundRect(pillRect, half, half, pillPaint);
                    x += pillW + gap;
                } else {
                    canvas.drawCircle(x + half, centerY, half, dotPaint);
                    x += dotD + gap;
                }
            }
        }
    }

    static class DockView extends FrameLayout {
        private final Look look;

        DockView(Look look) {
            super(look);
            this.look = look;
            setClickable(true);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child instanceof GlassView) {
                    child.measure(
                            MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
                } else {
                    int size = look.iconViewSize;
                    child.measure(
                            MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY));
                }
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int width = right - left;
            int height = bottom - top;
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child instanceof GlassView) {
                    child.layout(0, 0, width, height);
                } else if (child instanceof IconView) {
                    IconView iconView = (IconView) child;
                    int col = iconView.slot;
                    int iconLeftScreen = Math.round(look.gridLeftF + col * look.colPitchF);
                    int iconLeft = iconLeftScreen - look.dockLeft - look.shadowMargin;
                    int iconTop = Math.round((height - look.iconSide) / 2f) - look.shadowMargin;
                    child.layout(iconLeft, iconTop,
                            iconLeft + look.iconViewSize, iconTop + look.iconViewSize);
                }
            }
        }
    }
}
