package dev.vellum.spike;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.Process;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Home extends Activity {
    private static final String TAG = "VSPIKE";
    private static final int GREEN = 0xFF00AA55;
    private static final String CONTRACT_KEY = "gesture_nav_contract_v1";

    private FrameLayout root;
    private Pager pager;
    private Button contractButton;
    private Button wallButton;
    private boolean contractOn = true;
    private boolean phoneWallpaper = false;

    private Handler mainHandler;
    private SurfaceView overlayView;
    private IconCell hiddenCell;
    private boolean overlayActive = false;
    private Runnable overlayTimeout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            logCount();
        } catch (Throwable t) {
        }

        try {
            setupWindow();
        } catch (Throwable t) {
        }

        mainHandler = new Handler(Looper.getMainLooper());

        root = new FrameLayout(this);
        try {
            root.setBackground(new ColorDrawable(GREEN));
        } catch (Throwable t) {
        }

        try {
            applyInsets();
        } catch (Throwable t) {
        }

        try {
            buildContent();
        } catch (Throwable t) {
        }

        try {
            setContentView(root);
        } catch (Throwable t) {
        }

        try {
            applyBackground();
        } catch (Throwable t) {
        }

        try {
            registerBackCallback();
        } catch (Throwable t) {
        }

        try {
            handleRemoteExtras(getIntent());
        } catch (Throwable t) {
        }

        try {
            Intent startIntent = getIntent();
            if (startIntent != null && startIntent.hasExtra(CONTRACT_KEY)) {
                handleContract(startIntent);
            }
        } catch (Throwable t) {
        }
    }

    private void setupWindow() {
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setDecorFitsSystemWindows(false);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.setBackgroundDrawable(new ColorDrawable(GREEN));
        w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        try {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        } catch (Throwable t) {
        }
        try {
            w.setNavigationBarContrastEnforced(false);
        } catch (Throwable t) {
        }
    }

    private void applyInsets() {
        if (root == null) {
            return;
        }
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                try {
                    Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                } catch (Throwable t) {
                }
                return insets;
            }
        });
        root.requestApplyInsets();
    }

    private void buildContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        pager = new Pager(this);
        GridPage page1 = new GridPage(this);
        GridPage page2 = new GridPage(this);
        populatePages(page1, page2);
        pager.addView(page1);
        pager.addView(page2);
        content.addView(pager, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setGravity(Gravity.CENTER);
        buttonRow.setPadding(dp(this, 4), dp(this, 4), dp(this, 4), dp(this, 4));

        Button qsButton = makeButton("Ajustes r\u00e1pidos");
        qsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openQs();
            }
        });

        contractButton = makeButton(contractOn ? "Contrato: s\u00ed" : "Contrato: no");
        contractButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    contractOn = !contractOn;
                    updateContractButton();
                } catch (Throwable t) {
                }
            }
        });

        wallButton = makeButton(phoneWallpaper ? "Fondo: tel\u00e9fono" : "Fondo: propio");
        wallButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    phoneWallpaper = !phoneWallpaper;
                    applyBackground();
                    updateWallButton();
                } catch (Throwable t) {
                }
            }
        });

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        buttonRow.addView(qsButton, buttonParams);
        buttonRow.addView(contractButton, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        buttonRow.addView(wallButton, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        content.addView(buttonRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        if (root != null) {
            root.addView(content);
        }
    }

    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        b.setSingleLine(false);
        b.setPadding(dp(this, 2), dp(this, 4), dp(this, 2), dp(this, 4));
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        return b;
    }

    private void populatePages(GridPage page1, GridPage page2) {
        List<LauncherActivityInfo> activities = queryLauncherActivities();
        int densityDpi = 0;
        try {
            densityDpi = getResources().getDisplayMetrics().densityDpi;
        } catch (Throwable t) {
        }
        int index = 0;
        for (LauncherActivityInfo info : activities) {
            if (index >= 48) {
                break;
            }
            try {
                ComponentName component = info.getComponentName();
                if (component == null) {
                    continue;
                }
                Drawable icon = null;
                try {
                    icon = info.getIcon(densityDpi);
                } catch (Throwable t) {
                    try {
                        icon = getPackageManager().getActivityIcon(component);
                    } catch (Throwable t2) {
                    }
                }
                String label = safeLabel(info);
                if (label.length() == 0) {
                    label = component.getPackageName();
                }
                IconCell cell = new IconCell(this, component, icon, label);
                if (index < 24) {
                    page1.addView(cell);
                } else {
                    page2.addView(cell);
                }
                index++;
            } catch (Throwable t) {
            }
        }
    }

    private List<LauncherActivityInfo> queryLauncherActivities() {
        List<LauncherActivityInfo> result = new ArrayList<LauncherActivityInfo>();
        try {
            LauncherApps launcherApps = (LauncherApps) getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps == null) {
                return result;
            }
            List<LauncherActivityInfo> all = launcherApps.getActivityList(null, Process.myUserHandle());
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

    private void logCount() {
        int total = 0;
        int none = 0;
        int game = 0;
        int audio = 0;
        int video = 0;
        int image = 0;
        int social = 0;
        int news = 0;
        int maps = 0;
        int productivity = 0;
        int accessibility = 0;
        try {
            LauncherApps launcherApps = (LauncherApps) getSystemService(Context.LAUNCHER_APPS_SERVICE);
            if (launcherApps != null) {
                List<LauncherActivityInfo> all = launcherApps.getActivityList(null, Process.myUserHandle());
                if (all != null) {
                    String ownPackage = getPackageName();
                    Set<String> packages = new HashSet<String>();
                    for (LauncherActivityInfo info : all) {
                        try {
                            ComponentName component = info.getComponentName();
                            if (component == null) {
                                continue;
                            }
                            String pkg = component.getPackageName();
                            if (ownPackage.equals(pkg)) {
                                continue;
                            }
                            if (!packages.add(pkg)) {
                                continue;
                            }
                            total++;
                            ApplicationInfo appInfo = info.getApplicationInfo();
                            int category = appInfo != null
                                    ? appInfo.category
                                    : ApplicationInfo.CATEGORY_UNDEFINED;
                            switch (category) {
                                case ApplicationInfo.CATEGORY_UNDEFINED:
                                    none++;
                                    break;
                                case ApplicationInfo.CATEGORY_GAME:
                                    game++;
                                    break;
                                case ApplicationInfo.CATEGORY_AUDIO:
                                    audio++;
                                    break;
                                case ApplicationInfo.CATEGORY_VIDEO:
                                    video++;
                                    break;
                                case ApplicationInfo.CATEGORY_IMAGE:
                                    image++;
                                    break;
                                case ApplicationInfo.CATEGORY_SOCIAL:
                                    social++;
                                    break;
                                case ApplicationInfo.CATEGORY_NEWS:
                                    news++;
                                    break;
                                case ApplicationInfo.CATEGORY_MAPS:
                                    maps++;
                                    break;
                                case ApplicationInfo.CATEGORY_PRODUCTIVITY:
                                    productivity++;
                                    break;
                                case ApplicationInfo.CATEGORY_ACCESSIBILITY:
                                    accessibility++;
                                    break;
                                default:
                                    break;
                            }
                        } catch (Throwable t) {
                        }
                    }
                }
            }
        } catch (Throwable t) {
        }
        try {
            Log.i(TAG, "COUNT total=" + total
                    + " none=" + none
                    + " game=" + game
                    + " audio=" + audio
                    + " video=" + video
                    + " image=" + image
                    + " social=" + social
                    + " news=" + news
                    + " maps=" + maps
                    + " productivity=" + productivity
                    + " accessibility=" + accessibility);
        } catch (Throwable t) {
        }
    }

    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        try {
            setIntent(intent);
        } catch (Throwable t) {
        }
        try {
            handleRemoteExtras(intent);
        } catch (Throwable t) {
        }
        try {
            handleContract(intent);
        } catch (Throwable t) {
        }
    }

    private void handleRemoteExtras(Intent intent) {
        if (intent == null) {
            return;
        }
        try {
            if (intent.getBooleanExtra("qs", false)) {
                openQs();
            }
        } catch (Throwable t) {
        }
        try {
            if (intent.hasExtra("contract")) {
                contractOn = intent.getBooleanExtra("contract", contractOn);
                updateContractButton();
            }
        } catch (Throwable t) {
        }
        try {
            if (intent.hasExtra("phonewall")) {
                phoneWallpaper = intent.getBooleanExtra("phonewall", phoneWallpaper);
                applyBackground();
                updateWallButton();
            }
        } catch (Throwable t) {
        }
    }

    private void handleContract(Intent intent) {
        if (intent == null) {
            return;
        }
        Bundle extras = null;
        try {
            extras = intent.getBundleExtra(CONTRACT_KEY);
        } catch (Throwable t) {
        }
        if (extras == null) {
            try {
                if (Intent.ACTION_MAIN.equals(intent.getAction())
                        && intent.hasCategory(Intent.CATEGORY_HOME)) {
                    Log.i(TAG, "CONTRACT none");
                }
            } catch (Throwable t) {
            }
            return;
        }

        ComponentName comp = null;
        UserHandle user = null;
        Message callback = null;
        try {
            comp = extras.getParcelable(Intent.EXTRA_COMPONENT_NAME, ComponentName.class);
        } catch (Throwable t) {
        }
        try {
            user = extras.getParcelable(Intent.EXTRA_USER, UserHandle.class);
        } catch (Throwable t) {
        }
        try {
            callback = extras.getParcelable("android.intent.extra.REMOTE_CALLBACK", Message.class);
        } catch (Throwable t) {
        }

        IconCell target = null;
        try {
            if (comp != null) {
                target = findIconOnCurrentPage(comp.getPackageName());
            }
        } catch (Throwable t) {
        }
        boolean iconFound = target != null;
        boolean reply = false;
        if (contractOn && callback != null && callback.replyTo != null && target != null) {
            reply = startContractReply(target, callback);
        }
        try {
            Log.i(TAG, "CONTRACT received reply=" + reply + " iconFound=" + iconFound);
        } catch (Throwable t) {
        }
    }

    private IconCell findIconOnCurrentPage(String packageName) {
        if (packageName == null || pager == null) {
            return null;
        }
        try {
            int pageIndex = pager.getCurrentPageIndex();
            View pageView = pager.getChildAt(pageIndex);
            if (!(pageView instanceof GridPage)) {
                return null;
            }
            GridPage page = (GridPage) pageView;
            for (int i = 0; i < page.getChildCount(); i++) {
                View child = page.getChildAt(i);
                if (child instanceof IconCell) {
                    IconCell cell = (IconCell) child;
                    if (packageName.equals(cell.packageName)) {
                        return cell;
                    }
                }
            }
        } catch (Throwable t) {
        }
        return null;
    }

    private boolean startContractReply(final IconCell target, final Message callback) {
        if (target == null || callback == null || callback.replyTo == null || root == null) {
            return false;
        }
        try {
            if (overlayActive) {
                finishOverlay();
            }
            int[] loc = new int[2];
            target.iconView.getLocationOnScreen(loc);
            int w = target.iconView.getWidth();
            int h = target.iconView.getHeight();
            final RectF iconRect = new RectF(loc[0], loc[1], loc[0] + w, loc[1] + h);
            final Drawable iconDrawable = target.iconDrawable != null
                    ? target.iconDrawable
                    : target.iconView.getDrawable();

            final SurfaceView sv = new SurfaceView(this);
            sv.setZOrderOnTop(true);
            sv.getHolder().setFormat(PixelFormat.TRANSLUCENT);
            sv.setBackgroundColor(Color.TRANSPARENT);

            target.iconView.setVisibility(View.INVISIBLE);
            hiddenCell = target;
            overlayView = sv;
            overlayActive = true;

            final boolean[] replied = new boolean[] { false };
            sv.getHolder().addCallback(new SurfaceHolder.Callback() {
                @Override
                public void surfaceCreated(SurfaceHolder holder) {
                    if (overlayView != sv) {
                        return;
                    }
                    Canvas canvas = null;
                    boolean drew = false;
                    try {
                        canvas = holder.lockCanvas();
                        if (canvas != null) {
                            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
                            if (iconDrawable != null) {
                                Rect saved = new Rect(iconDrawable.getBounds());
                                iconDrawable.setBounds(
                                        Math.round(iconRect.left),
                                        Math.round(iconRect.top),
                                        Math.round(iconRect.right),
                                        Math.round(iconRect.bottom));
                                iconDrawable.draw(canvas);
                                iconDrawable.setBounds(saved);
                            }
                            drew = true;
                        }
                    } catch (Throwable t) {
                    } finally {
                        if (canvas != null) {
                            try {
                                holder.unlockCanvasAndPost(canvas);
                            } catch (Throwable t) {
                            }
                        }
                    }
                    if (drew && !replied[0] && overlayView == sv) {
                        replied[0] = true;
                        try {
                            Message finishMsg = Message.obtain();
                            finishMsg.replyTo = new Messenger(new Handler(
                                    Looper.getMainLooper(),
                                    new Handler.Callback() {
                                        @Override
                                        public boolean handleMessage(Message msg) {
                                            finishOverlay();
                                            return true;
                                        }
                                    }));
                            Message reply = Message.obtain();
                            reply.copyFrom(callback);
                            Bundle b = new Bundle();
                            b.putParcelable("gesture_nav_contract_icon_position", iconRect);
                            b.putParcelable("gesture_nav_contract_surface_control",
                                    sv.getSurfaceControl());
                            b.putParcelable("gesture_nav_contract_finish_callback", finishMsg);
                            reply.setData(b);
                            callback.replyTo.send(reply);
                        } catch (Throwable t) {
                        }
                    }
                }

                @Override
                public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
                }

                @Override
                public void surfaceDestroyed(SurfaceHolder holder) {
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT);
            try {
                lp.leftMargin = -root.getPaddingLeft();
                lp.topMargin = -root.getPaddingTop();
                lp.rightMargin = -root.getPaddingRight();
                lp.bottomMargin = -root.getPaddingBottom();
            } catch (Throwable t) {
            }
            root.addView(sv, lp);

            overlayTimeout = new Runnable() {
                @Override
                public void run() {
                    finishOverlay();
                }
            };
            if (mainHandler != null) {
                mainHandler.postDelayed(overlayTimeout, 1000);
            }
            return true;
        } catch (Throwable t) {
            finishOverlay();
            return false;
        }
    }

    private void finishOverlay() {
        boolean wasActive = overlayActive;
        overlayActive = false;
        try {
            if (mainHandler != null && overlayTimeout != null) {
                mainHandler.removeCallbacks(overlayTimeout);
            }
        } catch (Throwable t) {
        }
        overlayTimeout = null;
        SurfaceView sv = overlayView;
        overlayView = null;
        if (sv != null) {
            try {
                if (root != null) {
                    root.removeView(sv);
                }
            } catch (Throwable t) {
            }
        }
        IconCell cell = hiddenCell;
        hiddenCell = null;
        if (cell != null) {
            try {
                cell.iconView.setVisibility(View.VISIBLE);
            } catch (Throwable t) {
            }
        }
        if (wasActive) {
            try {
                Log.i(TAG, "CONTRACT finished");
            } catch (Throwable t) {
            }
        }
    }

    private void openQs() {
        try {
            Object sb = getSystemService("statusbar");
            if (sb == null) {
                throw new IllegalStateException("statusbar service null");
            }
            sb.getClass().getMethod("expandSettingsPanel").invoke(sb);
            Log.i(TAG, "QS ok");
        } catch (Throwable e) {
            String message;
            if (e instanceof InvocationTargetException) {
                InvocationTargetException ite = (InvocationTargetException) e;
                Throwable cause = ite.getTargetException();
                if (cause == null) {
                    cause = e.getCause();
                }
                message = cause != null ? cause.getMessage() : e.getMessage();
            } else {
                message = e.getMessage();
            }
            try {
                Log.i(TAG, "QS fail " + e.getClass().getSimpleName() + ": " + message);
            } catch (Throwable t) {
            }
        }
    }

    private void applyBackground() {
        try {
            Window w = getWindow();
            if (phoneWallpaper) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
                w.setFormat(PixelFormat.TRANSLUCENT);
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                if (root != null) {
                    root.setBackground(new ColorDrawable(Color.TRANSPARENT));
                }
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
                w.setFormat(PixelFormat.OPAQUE);
                w.setBackgroundDrawable(new ColorDrawable(GREEN));
                if (root != null) {
                    root.setBackground(new ColorDrawable(GREEN));
                }
            }
        } catch (Throwable t) {
        }
    }

    private void updateContractButton() {
        try {
            if (contractButton != null) {
                contractButton.setText(contractOn ? "Contrato: s\u00ed" : "Contrato: no");
            }
        } catch (Throwable t) {
        }
    }

    private void updateWallButton() {
        try {
            if (wallButton != null) {
                wallButton.setText(phoneWallpaper ? "Fondo: tel\u00e9fono" : "Fondo: propio");
            }
        } catch (Throwable t) {
        }
    }

    private void registerBackCallback() {
        try {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    () -> {
                    });
        } catch (Throwable t) {
        }
    }

    @Override
    public void onBackPressed() {
    }

    private static int dp(Context context, int value) {
        try {
            return Math.round(value * context.getResources().getDisplayMetrics().density);
        } catch (Throwable t) {
            return value;
        }
    }

    static class IconCell extends LinearLayout {
        final ComponentName component;
        final String packageName;
        final Drawable iconDrawable;
        final ImageView iconView;
        final TextView labelView;

        IconCell(Context context, ComponentName component, Drawable icon, String label) {
            super(context);
            this.component = component;
            this.packageName = component != null ? component.getPackageName() : "";
            this.iconDrawable = icon;
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            setPadding(0, dp(context, 2), 0, 0);

            int iconSize = dp(context, 60);
            iconView = new ImageView(context);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (icon != null) {
                iconView.setImageDrawable(icon);
            }
            iconView.setVisibility(VISIBLE);
            LayoutParams iconParams = new LayoutParams(iconSize, iconSize);
            iconParams.gravity = Gravity.CENTER_HORIZONTAL;
            addView(iconView, iconParams);

            labelView = new TextView(context);
            labelView.setText(label != null ? label : "");
            labelView.setTextColor(Color.WHITE);
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            labelView.setGravity(Gravity.CENTER);
            labelView.setSingleLine(true);
            labelView.setEllipsize(TextUtils.TruncateAt.END);
            labelView.setMaxLines(1);
            LayoutParams labelParams = new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            addView(labelView, labelParams);

            setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchSelf();
                }
            });
        }

        void launchSelf() {
            try {
                LauncherApps launcherApps =
                        (LauncherApps) getContext().getSystemService(Context.LAUNCHER_APPS_SERVICE);
                if (launcherApps == null || component == null) {
                    return;
                }
                int[] loc = new int[2];
                iconView.getLocationOnScreen(loc);
                int w = iconView.getWidth();
                int h = iconView.getHeight();
                Rect source = new Rect(loc[0], loc[1], loc[0] + w, loc[1] + h);
                ActivityOptions options =
                        ActivityOptions.makeClipRevealAnimation(iconView, 0, 0, w, h);
                launcherApps.startMainActivity(
                        component,
                        Process.myUserHandle(),
                        source,
                        options != null ? options.toBundle() : null);
            } catch (Throwable t) {
            }
        }
    }

    static class GridPage extends ViewGroup {
        private static final int COLS = 4;
        private static final int ROWS = 6;

        GridPage(Context context) {
            super(context);
        }

        @Override
        protected LayoutParams generateDefaultLayoutParams() {
            return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            int cellWidth = width / COLS;
            int cellHeight = height / ROWS;
            int childWidthSpec = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY);
            int childHeightSpec = MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY);
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                try {
                    getChildAt(i).measure(childWidthSpec, childHeightSpec);
                } catch (Throwable t) {
                }
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int width = r - l;
            int height = b - t;
            int cellWidth = width / COLS;
            int cellHeight = height / ROWS;
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                try {
                    View child = getChildAt(i);
                    int col = i % COLS;
                    int row = i / COLS;
                    int left = col * cellWidth;
                    int top = row * cellHeight;
                    child.layout(left, top, left + cellWidth, top + cellHeight);
                } catch (Throwable t2) {
                }
            }
        }
    }

    static class Pager extends ViewGroup {
        private final int touchSlop;
        private final int minFlingVelocity;
        private int activePointerId = MotionEvent.INVALID_POINTER_ID;
        private float downX;
        private float downY;
        private int startScroll;
        private boolean dragging;
        private VelocityTracker velocityTracker;
        private ValueAnimator animator;
        private int settledPage = 0;

        Pager(Context context) {
            super(context);
            ViewConfiguration config = ViewConfiguration.get(context);
            touchSlop = config.getScaledTouchSlop();
            minFlingVelocity = config.getScaledMinimumFlingVelocity();
        }

        @Override
        protected LayoutParams generateDefaultLayoutParams() {
            return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            int childWidthSpec = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY);
            int childHeightSpec = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                try {
                    getChildAt(i).measure(childWidthSpec, childHeightSpec);
                } catch (Throwable t) {
                }
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int width = r - l;
            int height = b - t;
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                try {
                    getChildAt(i).layout(i * width, 0, (i + 1) * width, height);
                } catch (Throwable t2) {
                }
            }
        }

        int getCurrentPageIndex() {
            int width = getWidth();
            int count = getChildCount();
            if (width <= 0 || count <= 0) {
                return 0;
            }
            int page = Math.round(getScrollX() / (float) width);
            return clampPage(page, count);
        }

        private int clampPage(int page, int count) {
            if (page < 0) {
                return 0;
            }
            if (page > count - 1) {
                return count - 1;
            }
            return page;
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            try {
                int action = ev.getActionMasked();
                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        downX = ev.getX();
                        downY = ev.getY();
                        startScroll = getScrollX();
                        dragging = false;
                        activePointerId = ev.getPointerId(0);
                        cancelAnimator();
                        recycleTracker();
                        velocityTracker = VelocityTracker.obtain();
                        velocityTracker.addMovement(ev);
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        if (!dragging) {
                            int index = ev.findPointerIndex(activePointerId);
                            if (index < 0) {
                                index = 0;
                            }
                            float x = ev.getX(index);
                            float y = ev.getY(index);
                            float dx = x - downX;
                            float dy = y - downY;
                            if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                                dragging = true;
                                try {
                                    if (getParent() != null) {
                                        getParent().requestDisallowInterceptTouchEvent(true);
                                    }
                                } catch (Throwable t) {
                                }
                                return true;
                            }
                        } else {
                            return true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (!dragging) {
                            recycleTracker();
                        }
                        dragging = false;
                        return false;
                    default:
                        return false;
                }
            } catch (Throwable t) {
                return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            try {
                int action = ev.getActionMasked();
                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        downX = ev.getX();
                        downY = ev.getY();
                        startScroll = getScrollX();
                        dragging = false;
                        activePointerId = ev.getPointerId(0);
                        cancelAnimator();
                        recycleTracker();
                        velocityTracker = VelocityTracker.obtain();
                        velocityTracker.addMovement(ev);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (velocityTracker != null) {
                            velocityTracker.addMovement(ev);
                        }
                        int index = ev.findPointerIndex(activePointerId);
                        if (index < 0) {
                            index = 0;
                        }
                        float x = ev.getX(index);
                        float y = ev.getY(index);
                        float dx = x - downX;
                        float dy = y - downY;
                        if (!dragging && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                            dragging = true;
                        }
                        if (dragging) {
                            int target = startScroll - Math.round(dx);
                            int maxScroll = Math.max(0, (getChildCount() - 1) * getWidth());
                            if (target < 0) {
                                target = 0;
                            }
                            if (target > maxScroll) {
                                target = maxScroll;
                            }
                            scrollTo(target, 0);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (velocityTracker != null) {
                            velocityTracker.addMovement(ev);
                            velocityTracker.computeCurrentVelocity(1000);
                            float velocityX = velocityTracker.getXVelocity(activePointerId);
                            settle(computeTargetPage(velocityX));
                        } else {
                            settle(getCurrentPageIndex());
                        }
                        recycleTracker();
                        dragging = false;
                        activePointerId = MotionEvent.INVALID_POINTER_ID;
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        recycleTracker();
                        dragging = false;
                        activePointerId = MotionEvent.INVALID_POINTER_ID;
                        settle(getCurrentPageIndex());
                        return true;
                    default:
                        return true;
                }
            } catch (Throwable t) {
                recycleTracker();
                dragging = false;
                return true;
            }
        }

        private int computeTargetPage(float velocityX) {
            int width = getWidth();
            int count = getChildCount();
            if (width <= 0 || count <= 0) {
                return 0;
            }
            int target;
            if (Math.abs(velocityX) > minFlingVelocity) {
                int current = getCurrentPageIndex();
                if (velocityX < 0) {
                    target = current + 1;
                } else {
                    target = current - 1;
                }
            } else {
                target = Math.round(getScrollX() / (float) width);
            }
            return clampPage(target, count);
        }

        private void settle(int targetPage) {
            try {
                int width = getWidth();
                int count = getChildCount();
                if (width <= 0 || count <= 0) {
                    return;
                }
                final int page = clampPage(targetPage, count);
                final int targetX = page * width;
                final int startX = getScrollX();
                cancelAnimator();
                if (startX == targetX) {
                    scrollTo(targetX, 0);
                    settledPage = page;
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
                va.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (animator == va) {
                            animator = null;
                            try {
                                scrollTo(targetX, 0);
                            } catch (Throwable t) {
                            }
                            settledPage = page;
                        }
                    }
                });
                animator = va;
                va.start();
            } catch (Throwable t) {
            }
        }

        private void cancelAnimator() {
            if (animator != null) {
                ValueAnimator old = animator;
                animator = null;
                try {
                    old.cancel();
                } catch (Throwable t) {
                }
            }
        }

        private void recycleTracker() {
            if (velocityTracker != null) {
                try {
                    velocityTracker.recycle();
                } catch (Throwable t) {
                }
                velocityTracker = null;
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelAnimator();
            recycleTracker();
        }
    }
}
