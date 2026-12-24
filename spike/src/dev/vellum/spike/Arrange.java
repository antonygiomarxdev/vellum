package dev.vellum.spike;

import android.animation.ValueAnimator;
import android.content.ComponentName;
import android.content.pm.LauncherActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class Arrange {

    static final class Layout {
        final List<List<String>> pages;
        final List<String> dock;
        final int capFirst;
        final int capOther;

        Layout(int capFirst, int capOther) {
            this.capFirst = capFirst;
            this.capOther = capOther;
            this.pages = new ArrayList<>();
            this.pages.add(newEmptyPage(capFirst));
            this.dock = new ArrayList<>();
        }

        int capOf(int page) {
            return page == 0 ? capFirst : capOther;
        }

        Layout copy() {
            Layout c = new Layout(capFirst, capOther);
            c.pages.clear();
            c.pages.addAll(copyPages(pages));
            c.dock.clear();
            c.dock.addAll(dock);
            return c;
        }

        static Layout first(int capFirst, int capOther, List<String> dock, List<String> apps, int firstCount) {
            Layout l = new Layout(capFirst, capOther);
            l.dock.clear();
            Set<String> seen = new HashSet<>();
            if (dock != null) {
                for (String c : dock) {
                    if (c == null) continue;
                    if (seen.add(c)) {
                        l.dock.add(c);
                        if (l.dock.size() == 4) break;
                    }
                }
            }
            if (apps == null) apps = Collections.emptyList();
            int n = Math.min(Math.min(firstCount, capFirst), apps.size());
            if (n < 0) n = 0;
            List<String> page0 = l.pages.get(0);
            int pos = 0;
            for (int i = 0; i < n; i++) {
                String c = apps.get(i);
                if (c == null || !seen.add(c)) continue;
                if (pos < page0.size()) page0.set(pos++, c);
            }
            int rest = apps.size() - n;
            int m = Math.min(capOther, rest);
            if (m < 0) m = 0;
            if (m > 0) {
                List<String> page1 = newEmptyPage(capOther);
                int p = 0;
                for (int i = n; i < n + m && i < apps.size(); i++) {
                    String c = apps.get(i);
                    if (c == null || !seen.add(c)) continue;
                    if (p < page1.size()) page1.set(p++, c);
                }
                if (p > 0) l.pages.add(page1);
            }
            return l;
        }

        boolean contains(String comp) {
            return find(comp) != null;
        }

        int[] find(String comp) {
            if (comp == null) return null;
            for (int pi = 0; pi < pages.size(); pi++) {
                List<String> p = pages.get(pi);
                for (int pos = 0; pos < p.size(); pos++) {
                    if (comp.equals(p.get(pos))) return new int[] {pi, pos};
                }
            }
            int di = dock.indexOf(comp);
            if (di >= 0) return new int[] {-1, di};
            return null;
        }

        void remove(String comp) {
            if (comp == null) return;
            for (List<String> p : pages) {
                for (int i = 0; i < p.size(); i++) {
                    if (comp.equals(p.get(i))) p.set(i, null);
                }
            }
            dock.removeIf(c -> comp.equals(c));
        }

        boolean dropOnPage(String comp, int page, int pos) {
            if (comp == null) return false;
            if (page < 0 || page > pages.size()) return false;
            int cap = capOf(page);
            if (pos < 0 || pos >= cap) return false;
            List<List<String>> wp = copyPages(pages);
            List<String> wd = new ArrayList<>(dock);
            removeFrom(wp, wd, comp);
            if (page == wp.size()) {
                wp.add(newEmptyPage(capOf(page)));
            }
            insertAt(wp, page, pos, comp);
            setPages(wp);
            setDock(wd);
            return true;
        }

        boolean dropOnDock(String comp, int index) {
            if (comp == null) return false;
            List<List<String>> wp = copyPages(pages);
            List<String> wd = new ArrayList<>(dock);
            removeFrom(wp, wd, comp);
            if (wd.size() >= 4) return false;
            int idx = index < 0 ? 0 : Math.min(index, wd.size());
            wd.add(idx, comp);
            setPages(wp);
            setDock(wd);
            return true;
        }

        void addEmptyPage() {
            pages.add(newEmptyPage(capOf(pages.size())));
        }

        boolean lastPageEmpty(String except) {
            if (pages.isEmpty()) return true;
            for (String c : pages.get(pages.size() - 1)) {
                if (c != null && !c.equals(except)) return false;
            }
            return true;
        }

        int removeEmptyPages(int openPage) {
            List<List<String>> kept = new ArrayList<>();
            int before = 0;
            boolean openSurvived = false;
            for (int i = 0; i < pages.size(); i++) {
                List<String> p = pages.get(i);
                boolean empty = true;
                for (String c : p) {
                    if (c != null) {
                        empty = false;
                        break;
                    }
                }
                if (!empty) {
                    if (i == openPage) openSurvived = true;
                    if (i < openPage) before++;
                    kept.add(p);
                }
            }
            if (kept.isEmpty()) {
                pages.clear();
                pages.add(newEmptyPage(capFirst));
                return 0;
            }
            int answer;
            if (openSurvived) {
                answer = before;
            } else {
                answer = before > 0 ? before - 1 : 0;
            }
            pages.clear();
            pages.addAll(kept);
            return answer;
        }

        boolean addToHome(String comp) {
            if (comp == null || contains(comp)) return false;
            if (pages.isEmpty()) pages.add(newEmptyPage(capFirst));
            List<String> last = pages.get(pages.size() - 1);
            for (int i = 0; i < last.size(); i++) {
                if (last.get(i) == null) {
                    last.set(i, comp);
                    return true;
                }
            }
            List<String> p = newEmptyPage(capOf(pages.size()));
            if (p.isEmpty()) return false;
            p.set(0, comp);
            pages.add(p);
            return true;
        }

        String serialize() {
            StringBuilder sb = new StringBuilder();
            sb.append("v1\n");
            sb.append('D');
            for (String c : dock) sb.append(' ').append(c);
            for (List<String> p : pages) {
                sb.append("\nP");
                for (String c : p) sb.append(' ').append(c == null ? "-" : c);
            }
            return sb.toString();
        }

        static Layout parse(String text, int capFirst, int capOther) {
            try {
                if (text == null) return null;
                String[] lines = text.split("\n", -1);
                if (lines.length < 3) return null;
                if (!lines[0].equals("v1")) return null;
                String dockLine = lines[1];
                if (!(dockLine.equals("D") || dockLine.startsWith("D "))) return null;

                Layout l = new Layout(capFirst, capOther);
                l.dock.clear();
                Set<String> seen = new HashSet<>();

                if (!dockLine.equals("D")) {
                    String[] toks = dockLine.substring(2).split(" ", -1);
                    if (toks.length > 4) return null;
                    for (String tok : toks) {
                        if (tok.isEmpty() || tok.equals("-")) return null;
                        if (seen.add(tok)) l.dock.add(tok);
                    }
                }

                List<List<String>> parsed = new ArrayList<>();
                List<String> extraComps = new ArrayList<>();
                List<Integer> extraPages = new ArrayList<>();

                for (int li = 2; li < lines.length; li++) {
                    String line = lines[li];
                    if (!(line.equals("P") || line.startsWith("P "))) return null;
                    int pageIndex = li - 2;
                    int cap = pageIndex == 0 ? capFirst : capOther;
                    List<String> page = new ArrayList<>(Collections.nCopies(cap, (String) null));
                    String[] toks;
                    if (line.equals("P")) {
                        toks = new String[0];
                    } else {
                        toks = line.substring(2).split(" ", -1);
                    }
                    for (int j = 0; j < toks.length; j++) {
                        String tok = toks[j];
                        if (tok.isEmpty()) return null;
                        if (j < cap) {
                            if (!tok.equals("-")) {
                                if (seen.add(tok)) page.set(j, tok);
                            }
                        } else if (!tok.equals("-")) {
                            if (seen.add(tok)) {
                                extraComps.add(tok);
                                extraPages.add(pageIndex + 1);
                            }
                        }
                    }
                    parsed.add(page);
                }

                if (parsed.isEmpty()) return null;
                l.pages.clear();
                l.pages.addAll(parsed);
                for (int i = 0; i < extraComps.size(); i++) {
                    l.dropOnPage(extraComps.get(i), extraPages.get(i), 0);
                }
                return l;
            } catch (RuntimeException e) {
                return null;
            }
        }

        void dropMissing(Set<String> installed) {
            if (installed == null) return;
            for (List<String> p : pages) {
                for (int i = 0; i < p.size(); i++) {
                    String c = p.get(i);
                    if (c != null && !installed.contains(c)) p.set(i, null);
                }
            }
            dock.removeIf(c -> !installed.contains(c));
        }

        static boolean save(File dir, Layout l) {
            if (dir == null || l == null) return false;
            try {
                Path d = dir.toPath();
                Path tmp = d.resolve("arrangement.tmp");
                Path out = d.resolve("arrangement.txt");
                Files.write(tmp, l.serialize().getBytes(StandardCharsets.UTF_8));
                Files.move(tmp, out, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        static Layout load(File dir, int capFirst, int capOther, Set<String> installed) {
            if (dir == null) return null;
            try {
                Path f = dir.toPath().resolve("arrangement.txt");
                if (!Files.isRegularFile(f)) return null;
                String text = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
                Layout l = parse(text, capFirst, capOther);
                if (l == null) return null;
                if (installed != null) l.dropMissing(installed);
                return l;
            } catch (Exception e) {
                return null;
            }
        }

        private void insertAt(List<List<String>> ps, int page, int pos, String comp) {
            while (page >= ps.size()) {
                ps.add(newEmptyPage(capOf(ps.size())));
            }
            List<String> p = ps.get(page);
            if (p.get(pos) == null) {
                p.set(pos, comp);
                return;
            }
            int after = -1;
            for (int j = pos + 1; j < p.size(); j++) {
                if (p.get(j) == null) {
                    after = j;
                    break;
                }
            }
            if (after >= 0) {
                for (int j = after; j > pos; j--) p.set(j, p.get(j - 1));
                p.set(pos, comp);
                return;
            }
            int before = -1;
            for (int j = pos - 1; j >= 0; j--) {
                if (p.get(j) == null) {
                    before = j;
                    break;
                }
            }
            if (before >= 0) {
                for (int j = before; j < pos; j++) p.set(j, p.get(j + 1));
                p.set(pos, comp);
                return;
            }
            int last = -1;
            for (int j = p.size() - 1; j >= 0; j--) {
                String c = p.get(j);
                if (c != null && !c.equals(comp)) {
                    last = j;
                    break;
                }
            }
            if (last < 0) return;
            String moved = p.get(last);
            p.set(last, null);
            insertAt(ps, page, pos, comp);
            insertAt(ps, page + 1, 0, moved);
        }

        private void setPages(List<List<String>> ps) {
            pages.clear();
            pages.addAll(ps);
        }

        private void setDock(List<String> d) {
            dock.clear();
            dock.addAll(d);
        }

        private static void removeFrom(List<List<String>> ps, List<String> d, String comp) {
            for (List<String> p : ps) {
                for (int i = 0; i < p.size(); i++) {
                    if (comp.equals(p.get(i))) p.set(i, null);
                }
            }
            d.removeIf(c -> comp.equals(c));
        }

        private static List<List<String>> copyPages(List<List<String>> src) {
            List<List<String>> out = new ArrayList<>(src.size());
            for (List<String> p : src) out.add(new ArrayList<>(p));
            return out;
        }

        private static List<String> newEmptyPage(int cap) {
            List<String> p = new ArrayList<>(Math.max(0, cap));
            for (int i = 0; i < cap; i++) p.add(null);
            return p;
        }
    }

    static void selfCheck() {
        check("make room after", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(0, "a");
            l.pages.get(0).set(1, "b");
            l.pages.get(0).set(2, "c");
            ensure(l.dropOnPage("d", 0, 1));
            ensure(l.pages.size() == 1);
            ensure(l.pages.get(0).equals(Arrays.asList("a", "d", "b", "c")));
        });

        check("make room before", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(1, "a");
            l.pages.get(0).set(2, "b");
            l.pages.get(0).set(3, "c");
            ensure(l.dropOnPage("d", 0, 2));
            ensure(l.pages.size() == 1);
            ensure(l.pages.get(0).equals(Arrays.asList("a", "b", "d", "c")));
        });

        check("left place empty", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(0, "a");
            l.pages.get(0).set(1, "b");
            l.pages.get(0).set(2, "c");
            ensure(l.dropOnPage("a", 0, 2));
            ensure(l.pages.size() == 1);
            ensure(l.pages.get(0).equals(Arrays.asList(null, "b", "a", "c")));
        });

        check("overflow to next page", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(0, "a");
            l.pages.get(0).set(1, "b");
            l.pages.get(0).set(2, "c");
            l.pages.get(0).set(3, "d");
            l.addEmptyPage();
            l.pages.get(1).set(0, "e");
            l.pages.get(1).set(1, "f");
            ensure(l.dropOnPage("x", 0, 1));
            ensure(l.pages.size() == 2);
            ensure(l.pages.get(0).equals(Arrays.asList("a", "x", "b", "c")));
            ensure(l.pages.get(1).equals(Arrays.asList("d", "e", "f", null, null, null)));
        });

        check("overflow to new page", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(0, "a");
            l.pages.get(0).set(1, "b");
            l.pages.get(0).set(2, "c");
            l.pages.get(0).set(3, "d");
            l.addEmptyPage();
            l.pages.get(1).set(0, "e");
            l.pages.get(1).set(1, "f");
            l.pages.get(1).set(2, "g");
            l.pages.get(1).set(3, "h");
            l.pages.get(1).set(4, "i");
            l.pages.get(1).set(5, "j");
            ensure(l.dropOnPage("x", 0, 2));
            ensure(l.pages.size() == 3);
            ensure(l.pages.get(0).equals(Arrays.asList("a", "b", "x", "c")));
            ensure(l.pages.get(1).equals(Arrays.asList("d", "e", "f", "g", "h", "i")));
            ensure(l.pages.get(2).equals(Arrays.asList("j", null, null, null, null, null)));
        });

        check("dock insert", () -> {
            Layout l = new Layout(4, 6);
            l.dock.add("a");
            l.dock.add("b");
            ensure(l.dropOnDock("c", 1));
            ensure(l.dock.equals(Arrays.asList("a", "c", "b")));
        });

        check("dock reorder", () -> {
            Layout l = new Layout(4, 6);
            l.dock.add("a");
            l.dock.add("b");
            l.dock.add("c");
            l.dock.add("d");
            ensure(l.dropOnDock("a", 3));
            ensure(l.dock.equals(Arrays.asList("b", "c", "d", "a")));
        });

        check("dock full", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(2, "x");
            l.dock.add("a");
            l.dock.add("b");
            l.dock.add("c");
            l.dock.add("d");
            String before = show(l);
            ensure(!l.dropOnDock("x", 1));
            ensure(show(l).equals(before));
            ensure(l.dock.equals(Arrays.asList("a", "b", "c", "d")));
            ensure("x".equals(l.pages.get(0).get(2)));
        });

        check("dock closes up", () -> {
            Layout l = new Layout(4, 6);
            l.dock.add("a");
            l.dock.add("b");
            l.dock.add("c");
            ensure(l.dropOnPage("b", 0, 2));
            ensure(l.dock.equals(Arrays.asList("a", "c")));
            ensure(l.pages.get(0).equals(Arrays.asList(null, null, "b", null)));
        });

        check("remove page", () -> {
            Layout l = new Layout(4, 6);
            l.pages.get(0).set(0, "a");
            l.pages.get(0).set(1, "b");
            l.pages.get(0).set(2, "c");
            l.remove("b");
            ensure(l.pages.get(0).equals(Arrays.asList("a", null, "c", null)));
            ensure(!l.contains("b"));
        });

        check("remove dock", () -> {
            Layout l = new Layout(4, 6);
            l.dock.add("a");
            l.dock.add("b");
            l.dock.add("c");
            l.remove("b");
            ensure(l.dock.equals(Arrays.asList("a", "c")));
            ensure(l.pages.get(0).equals(Arrays.asList((String) null, null, null, null)));
        });

        check("empty page removal", () -> {
            Layout l = new Layout(4, 6);
            l.addEmptyPage();
            l.addEmptyPage();
            l.addEmptyPage();
            l.addEmptyPage();
            l.pages.get(0).set(0, "a");
            l.pages.get(2).set(0, "b");
            l.pages.get(4).set(0, "c");
            int r = l.removeEmptyPages(2);
            ensure(r == 1);
            ensure(l.pages.size() == 3);
            ensure("a".equals(l.pages.get(0).get(0)));
            ensure("b".equals(l.pages.get(1).get(0)));
            ensure("c".equals(l.pages.get(2).get(0)));

            Layout l2 = new Layout(4, 6);
            l2.addEmptyPage();
            l2.addEmptyPage();
            l2.addEmptyPage();
            l2.addEmptyPage();
            l2.pages.get(0).set(0, "a");
            l2.pages.get(2).set(0, "b");
            l2.pages.get(4).set(0, "c");
            int r2 = l2.removeEmptyPages(3);
            ensure(r2 == 1);
            ensure(l2.pages.size() == 3);
            ensure("b".equals(l2.pages.get(1).get(0)));

            Layout only = new Layout(4, 6);
            int r3 = only.removeEmptyPages(0);
            ensure(r3 == 0);
            ensure(only.pages.size() == 1);
            ensure(only.pages.get(0).size() == 4);
            for (String c : only.pages.get(0)) ensure(c == null);

            Layout allEmpty = new Layout(4, 6);
            allEmpty.addEmptyPage();
            int r4 = allEmpty.removeEmptyPages(1);
            ensure(r4 == 0);
            ensure(allEmpty.pages.size() == 1);
            ensure(allEmpty.pages.get(0).size() == 4);
            for (String c : allEmpty.pages.get(0)) ensure(c == null);
        });

        check("add to home", () -> {
            Layout l = new Layout(4, 6);
            ensure(l.addToHome("a"));
            ensure(l.pages.size() == 1);
            ensure(l.pages.get(0).get(0).equals("a"));
            ensure(l.addToHome("b"));
            ensure(l.pages.get(0).get(1).equals("b"));
            ensure(!l.addToHome("a"));
            ensure(l.addToHome("c"));
            ensure(l.addToHome("d"));
            ensure(l.pages.size() == 1);
            ensure(l.addToHome("e"));
            ensure(l.pages.size() == 2);
            ensure(l.pages.get(1).size() == 6);
            ensure(l.pages.get(1).get(0).equals("e"));
            ensure(l.addToHome("f"));
            ensure(l.pages.get(1).get(1).equals("f"));
            l.pages.get(1).set(0, null);
            ensure(l.addToHome("g"));
            ensure(l.pages.get(1).get(0).equals("g"));
            ensure(!l.addToHome("g"));
            l.dock.add("z");
            ensure(!l.addToHome("z"));
        });

        check("round trip", () -> {
            Layout x = new Layout(4, 6);
            x.pages.get(0).set(0, "a");
            x.pages.get(0).set(2, "b");
            x.addEmptyPage();
            x.pages.get(1).set(1, "c");
            x.pages.get(1).set(5, "d");
            x.dock.add("p");
            x.dock.add("q");
            x.dock.add("r");
            Layout y = Layout.parse(x.serialize(), 4, 6);
            ensure(y != null);
            ensure(show(y).equals(show(x)));
            Path tmpDir = null;
            try {
                tmpDir = Files.createTempDirectory("vellum-arrange-");
                ensure(Layout.save(tmpDir.toFile(), x));
                Layout z = Layout.load(tmpDir.toFile(), 4, 6, null);
                ensure(z != null);
                ensure(show(z).equals(show(x)));
            } catch (java.io.IOException e) {
                throw new AssertionError();
            } finally {
                if (tmpDir != null) {
                    try { Files.deleteIfExists(tmpDir.resolve("arrangement.txt")); } catch (Exception ignored) {}
                    try { Files.deleteIfExists(tmpDir.resolve("arrangement.tmp")); } catch (Exception ignored) {}
                    try { Files.deleteIfExists(tmpDir); } catch (Exception ignored) {}
                }
            }
        });

        check("missing app dropped", () -> {
            Layout x = new Layout(4, 6);
            x.pages.get(0).set(0, "a");
            x.pages.get(0).set(1, "b");
            x.pages.get(0).set(2, "c");
            x.dock.add("p");
            x.dock.add("q");
            Path tmpDir = null;
            try {
                tmpDir = Files.createTempDirectory("vellum-arrange-");
                ensure(Layout.save(tmpDir.toFile(), x));
                Set<String> installed = new HashSet<>(Arrays.asList("a", "c", "p"));
                Layout z = Layout.load(tmpDir.toFile(), 4, 6, installed);
                ensure(z != null);
                ensure(z.pages.size() == 1);
                ensure(z.pages.get(0).equals(Arrays.asList("a", null, "c", null)));
                ensure(z.dock.equals(Arrays.asList("p")));
            } catch (java.io.IOException e) {
                throw new AssertionError();
            } finally {
                if (tmpDir != null) {
                    try { Files.deleteIfExists(tmpDir.resolve("arrangement.txt")); } catch (Exception ignored) {}
                    try { Files.deleteIfExists(tmpDir.resolve("arrangement.tmp")); } catch (Exception ignored) {}
                    try { Files.deleteIfExists(tmpDir); } catch (Exception ignored) {}
                }
            }
        });

        check("damaged data", () -> {
            String[] bad = {
                "",
                "garbage",
                "v2\nD\nP a",
                "v1\nP a",
                "v1\nD a b c d e\nP a"
            };
            for (String s : bad) {
                ensure(Layout.parse(s, 4, 6) == null);
            }
            Path tmpDir = null;
            try {
                tmpDir = Files.createTempDirectory("vellum-arrange-");
                Files.write(tmpDir.resolve("arrangement.txt"), "garbage".getBytes(StandardCharsets.UTF_8));
                ensure(Layout.load(tmpDir.toFile(), 4, 6, null) == null);
            } catch (java.io.IOException e) {
                throw new AssertionError();
            } finally {
                if (tmpDir != null) {
                    try { Files.deleteIfExists(tmpDir.resolve("arrangement.txt")); } catch (Exception ignored) {}
                    try { Files.deleteIfExists(tmpDir); } catch (Exception ignored) {}
                }
            }
        });
    }

    private static void check(String name, Runnable body) {
        try {
            body.run();
        } catch (Throwable t) {
            throw new AssertionError(name);
        }
    }

    private static void ensure(boolean cond) {
        if (!cond) throw new AssertionError();
    }

    private static String show(Layout l) {
        StringBuilder sb = new StringBuilder();
        sb.append("caps=").append(l.capFirst).append(',').append(l.capOther);
        sb.append(" dock=").append(l.dock);
        sb.append(" pages=").append(l.pages);
        return sb.toString();
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("selfcheck ok");
    }

    // ===== ANDROID PART (nothing above this line may use android.*) =====

    static final class Editor {
        private static final int IDLE = 0;
        private static final int PRESS = 1;
        private static final int PASS = 2;
        private static final int OWNED_MENU = 3;
        private static final int CONSUMED = 4;
        private static final int DRAG = 5;

        static final class Hit {
            static final int NONE = 0;
            static final int APP = 1;
            static final int WIDGET = 2;
            static final int EMPTY = 3;
            static final int LIB_APP = 4;
            static final int LIB_OTHER = 5;

            int kind = NONE;
            String key;
            Look.IconView view;
            boolean inDock;
            int page;
            int pos;
            Library.Hit lib;
            Rect bounds = new Rect();
        }

        static final class Menu extends FrameLayout {
            Menu(Look look) {
                super(look);
            }
        }

        private final class Capsule extends FrameLayout {
            private final int heightPx;
            private final int widthPx;

            Capsule(String label) {
                super(look);
                heightPx = Math.round(36f * density);
                int padH = Math.round(16f * density);
                Look.GlassView glass = new Look.GlassView(look, Math.round(18f * density));
                Bitmap blurred = look.blurredBitmap();
                if (blurred != null) {
                    glass.setBlurred(blurred, look.winW, look.winH);
                }
                addView(glass, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

                TextView text = new TextView(look);
                text.setText(label);
                text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                text.setTypeface(look.typeface(600));
                text.setTextColor(Color.WHITE);
                text.setGravity(Gravity.CENTER);
                text.setPadding(padH, 0, padH, 0);
                widthPx = Math.round(text.getPaint().measureText(label)) + 2 * padH;
                addView(text, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
                setClickable(true);
            }

            int widthPx() {
                return widthPx;
            }

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int w = widthPx;
                if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY) {
                    w = MeasureSpec.getSize(widthMeasureSpec);
                }
                int h = heightPx;
                if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY) {
                    h = MeasureSpec.getSize(heightMeasureSpec);
                }
                setMeasuredDimension(w, h);
                int cw = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY);
                int ch = MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY);
                int count = getChildCount();
                for (int i = 0; i < count; i++) {
                    getChildAt(i).measure(cw, ch);
                }
            }
        }

        private static final class HeldIconView extends View {
            private final Bitmap bitmap;
            private final Paint paint =
                    new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

            HeldIconView(Look look, Bitmap bitmap) {
                super(look);
                this.bitmap = bitmap;
                setClickable(false);
                setWillNotDraw(false);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                Bitmap b = bitmap;
                if (b != null && !b.isRecycled()) {
                    canvas.drawBitmap(b, 0f, 0f, paint);
                }
            }
        }

        private final Look look;
        private final FrameLayout overlay;
        private final Handler handler;
        private final int touchSlop;
        private final int longPressTimeout;
        private final float density;

        private final Runnable holdRunnable = () -> onHold();
        private final Runnable liftRunnable = () -> onLift();
        private final Runnable restRunnable = () -> onRest();

        private boolean editing;
        private int state = IDLE;

        private ValueAnimator wiggleAnimator;
        private ValueAnimator.AnimatorUpdateListener wiggleListener;
        private Look.IconView[] wiggleViews = new Look.IconView[0];
        private float[] phases = new float[0];
        private String heldKey;
        private boolean isDragging;
        private Arrange.Layout originLayout;
        private Arrange.Layout previewLayout;
        private int previewShown = -1;
        private View dragProxy;
        private Look.IconView dragOrigin;
        private int tPage = -1;
        private int tPos = -1;
        private int tDock = -1;
        private boolean tValid;
        private float lastX;
        private float lastY;
        private int edgeSide;
        private final Runnable edgeRunnable = () -> onEdgeHover();
        private final Runnable pageSettledRunnable = () -> onPageSettled();
        private Capsule editCapsule;
        private Capsule doneCapsule;

        private float downX;
        private float downY;
        private long downTime;
        private Hit downHit;

        private View menuScrim;
        private View proxyView;
        private Menu menuView;
        private Look.IconView hiddenOrigin;
        private String hiddenKey;
        private boolean hiddenInDock;
        private int hiddenPage;
        private int hiddenPos;
        private final Rect menuRect = new Rect();

        private View dialogScrim;
        private FrameLayout dialogPanel;
        private final Rect dialogRect = new Rect();

        Editor(Look look) {
            this.look = look;
            this.overlay = new FrameLayout(look);
            this.overlay.setClickable(false);
            this.overlay.setFocusable(false);
            this.overlay.setClipChildren(false);
            this.overlay.setClipToPadding(false);
            this.handler = new Handler(Looper.getMainLooper());
            ViewConfiguration vc = ViewConfiguration.get(look);
            this.touchSlop = vc.getScaledTouchSlop();
            this.longPressTimeout = ViewConfiguration.getLongPressTimeout();
            this.density = look.getResources().getDisplayMetrics().density;
        }

        FrameLayout overlay() {
            return overlay;
        }

        boolean onTouch(MotionEvent ev) {
            if (ev == null) {
                return false;
            }
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_POINTER_DOWN
                    || action == MotionEvent.ACTION_POINTER_UP) {
                return state == DRAG || state == CONSUMED || state == OWNED_MENU;
            }
            float x = ev.getRawX();
            float y = ev.getRawY();

            boolean dialogOpen = dialogPanel != null;
            boolean menuOpen = menuView != null;
            if ((dialogOpen || menuOpen) && state != OWNED_MENU) {
                if (action == MotionEvent.ACTION_DOWN) {
                    if (dialogOpen && inRect(dialogRect, x, y)) {
                        return false;
                    }
                    if (menuOpen && inRect(menuRect, x, y)) {
                        return false;
                    }
                    if (dialogOpen) {
                        closeDialog();
                    }
                    if (menuOpen) {
                        closeMenu();
                    }
                    cancelTimers();
                    state = CONSUMED;
                    downHit = null;
                    return true;
                }
            }

            if (state == CONSUMED) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    state = IDLE;
                    downHit = null;
                }
                return true;
            }

            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    return onDown(ev, x, y);
                case MotionEvent.ACTION_MOVE:
                    return onMove(x, y);
                case MotionEvent.ACTION_UP:
                    return onUp(x, y);
                case MotionEvent.ACTION_CANCEL:
                    return onCancel();
                default:
                    return false;
            }
        }

        private boolean onDown(MotionEvent ev, float x, float y) {
            cancelTimers();
            state = IDLE;
            downHit = null;
            downX = x;
            downY = y;
            downTime = SystemClock.uptimeMillis();
            if (isInteractiveOverlayAt(x, y)) {
                return false;
            }
            Hit h = hitTest(x, y);
            downHit = h;
            state = PRESS;
            if (editing) {
                if (h.kind == Hit.APP) {
                    handler.postDelayed(liftRunnable, 150L);
                }
            } else {
                if (h.kind == Hit.APP || h.kind == Hit.WIDGET
                        || h.kind == Hit.EMPTY || h.kind == Hit.LIB_APP) {
                    handler.postDelayed(holdRunnable, longPressTimeout);
                }
            }
            return false;
        }

        private boolean onMove(float x, float y) {
            switch (state) {
                case PRESS: {
                    float dx = x - downX;
                    float dy = y - downY;
                    if (dx * dx + dy * dy > (float) touchSlop * touchSlop) {
                        cancelHold();
                        cancelLift();
                        state = PASS;
                    }
                    return false;
                }
                case PASS:
                    return false;
                case OWNED_MENU: {
                    float dx = x - downX;
                    float dy = y - downY;
                    if (dx * dx + dy * dy > (float) touchSlop * touchSlop) {
                        Hit h = downHit;
                        cancelRest();
                        closeMenu();
                        enterEdit();
                        if (h != null && h.kind == Hit.APP) {
                            beginDrag(h, x, y);
                            state = DRAG;
                        } else {
                            state = CONSUMED;
                        }
                    }
                    return true;
                }
                case DRAG:
                    updateDrag(x, y);
                    return true;
                default:
                    return false;
            }
        }

        private boolean onUp(float x, float y) {
            switch (state) {
                case PRESS: {
                    cancelHold();
                    cancelLift();
                    float dx = x - downX;
                    float dy = y - downY;
                    boolean tap = dx * dx + dy * dy < (float) touchSlop * touchSlop;
                    if (editing && tap && downHit != null) {
                        onTapInEdit(downHit);
                    }
                    state = IDLE;
                    downHit = null;
                    return false;
                }
                case PASS:
                    state = IDLE;
                    downHit = null;
                    return false;
                case OWNED_MENU:
                    cancelRest();
                    state = IDLE;
                    downHit = null;
                    return true;
                case DRAG:
                    endDrag(true);
                    state = IDLE;
                    downHit = null;
                    return true;
                default:
                    return false;
            }
        }

        private boolean onCancel() {
            switch (state) {
                case PRESS:
                    cancelHold();
                    cancelLift();
                    state = IDLE;
                    downHit = null;
                    return false;
                case PASS:
                    state = IDLE;
                    downHit = null;
                    return false;
                case OWNED_MENU:
                    cancelRest();
                    state = IDLE;
                    downHit = null;
                    return true;
                case DRAG:
                    endDrag(false);
                    state = IDLE;
                    downHit = null;
                    return true;
                default:
                    return false;
            }
        }

        private void onHold() {
            if (state != PRESS) {
                return;
            }
            Hit h = downHit;
            if (h == null) {
                state = IDLE;
                return;
            }
            if (look.root != null) {
                look.root.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
            sendCancelToViews();
            if (look.glassPager != null) {
                look.glassPager.requestDisallowInterceptTouchEvent(true);
            }
            boolean opened = false;
            switch (h.kind) {
                case Hit.APP:
                    openAppMenu(h);
                    opened = menuView != null;
                    break;
                case Hit.WIDGET:
                    openWidgetMenu(h);
                    opened = menuView != null;
                    break;
                case Hit.EMPTY:
                    enterEdit();
                    state = CONSUMED;
                    break;
                case Hit.LIB_APP:
                    opened = openLibraryMenu(h);
                    break;
                default:
                    state = IDLE;
                    break;
            }
            if (opened) {
                state = OWNED_MENU;
                scheduleRest();
            } else if (state == PRESS) {
                state = IDLE;
            }
        }

        private void onLift() {
            if (state != PRESS) {
                return;
            }
            if (look.root != null) {
                look.root.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
            sendCancelToViews();
            beginDrag(downHit, downX, downY);
            state = DRAG;
        }

        private void onRest() {
            if (state != OWNED_MENU) {
                return;
            }
            closeMenu();
            enterEdit();
            state = CONSUMED;
        }

        private void sendCancelToViews() {
            MotionEvent cancel = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(),
                    MotionEvent.ACTION_CANCEL, downX, downY, 0);
            try {
                look.dispatchToViews(cancel);
            } finally {
                cancel.recycle();
            }
        }

        private void scheduleRest() {
            handler.removeCallbacks(restRunnable);
            handler.postDelayed(restRunnable, 1000L);
        }

        private void cancelHold() {
            handler.removeCallbacks(holdRunnable);
        }

        private void cancelLift() {
            handler.removeCallbacks(liftRunnable);
        }

        private void cancelRest() {
            handler.removeCallbacks(restRunnable);
        }

        private void cancelTimers() {
            handler.removeCallbacks(holdRunnable);
            handler.removeCallbacks(liftRunnable);
            handler.removeCallbacks(restRunnable);
        }

        private static boolean inRect(Rect r, float x, float y) {
            return r != null && !r.isEmpty()
                    && x >= r.left && x < r.right && y >= r.top && y < r.bottom;
        }

        private boolean isInteractiveOverlayAt(float x, float y) {
            int count = overlay.getChildCount();
            if (count == 0) {
                return false;
            }
            int[] loc = new int[2];
            for (int i = 0; i < count; i++) {
                View child = overlay.getChildAt(i);
                if (child == null) {
                    continue;
                }
                if (child == menuScrim || child == dialogScrim || child == proxyView
                        || child == dragProxy) {
                    continue;
                }
                if (child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                if (child.getWidth() <= 0 || child.getHeight() <= 0) {
                    continue;
                }
                child.getLocationOnScreen(loc);
                if (x >= loc[0] && x < loc[0] + child.getWidth()
                        && y >= loc[1] && y < loc[1] + child.getHeight()) {
                    return true;
                }
            }
            return false;
        }

        Hit hitTest(float x, float y) {
            Hit h = new Hit();
            if (look.libraryShowing()) {
                Library.Hit lib = null;
                if (look.libraryPage != null) {
                    lib = look.libraryPage.hitEntry((int) x, (int) y);
                }
                if (lib != null) {
                    h.kind = Hit.LIB_APP;
                    h.lib = lib;
                    if (lib.entry != null && lib.entry.comp != null) {
                        h.key = lib.entry.comp.flattenToString();
                    }
                    h.bounds = lib.bounds != null ? lib.bounds : new Rect();
                    return h;
                }
                h.kind = Hit.LIB_OTHER;
                return h;
            }

            if (y < look.topInsetPx) {
                h.kind = Hit.NONE;
                return h;
            }
            float band = 8f * density;
            if (y >= look.dotsTop - band && y <= look.dotsTop + look.dotsHeight + band) {
                h.kind = Hit.NONE;
                return h;
            }

            int current = look.currentHomePage();
            int[] loc = new int[2];
            List<Look.IconView> views = look.iconViews();
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v == null) {
                        continue;
                    }
                    if (!v.inDock && v.page != current) {
                        continue;
                    }
                    if (v.getVisibility() != View.VISIBLE) {
                        continue;
                    }
                    v.getLocationOnScreen(loc);
                    int margin = v.getMargin();
                    int side = v.getIconSide();
                    int left = loc[0] + margin;
                    int top = loc[1] + margin;
                    int right = left + side;
                    int bottom = top + side;
                    if (x >= left && x < right && y >= top && y < bottom) {
                        h.kind = Hit.APP;
                        h.key = v.key;
                        h.view = v;
                        h.inDock = v.inDock;
                        h.page = v.page;
                        h.pos = v.pos;
                        h.bounds = new Rect(left, top, right, bottom);
                        return h;
                    }
                }
            }

            if (current == 0) {
                int left = look.widgetLeft;
                int top = look.widgetTop;
                int right = left + look.widgetWidth;
                int bottom = top + look.widgetHeight;
                if (x >= left && x < right && y >= top && y < bottom) {
                    h.kind = Hit.WIDGET;
                    h.bounds = new Rect(left, top, right, bottom);
                    return h;
                }
            }

            h.kind = Hit.EMPTY;
            return h;
        }

        private void openMenu(Rect anchor, String[] labels, int[] colors, Runnable[] actions,
                boolean withProxy, ComponentName proxyComp, LauncherActivityInfo proxyInfo,
                Look.IconView originView) {
            openMenu(anchor, labels, colors, actions, withProxy, proxyComp, proxyInfo, originView,
                    true, false);
        }

        private void openMenu(Rect anchor, String[] labels, int[] colors, Runnable[] actions,
                boolean withProxy, ComponentName proxyComp, LauncherActivityInfo proxyInfo,
                Look.IconView originView, boolean withScrim, boolean alignLeft) {
            closeMenu();
            Rect a = anchor != null ? anchor : new Rect();
            if (withScrim) {
                View scrim = new View(look);
                scrim.setBackgroundColor(0x59000000);
                scrim.setClickable(false);
                overlay.addView(scrim, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                menuScrim = scrim;
            }

            int margin = look.shadowMargin();
            int proxySize = look.iconSide() + 2 * margin;
            if (withProxy) {
                Bitmap bmp = look.iconBitmap(proxyComp, proxyInfo, null);
                HeldIconView proxy = new HeldIconView(look, bmp);
                proxy.setScaleX(1.08f);
                proxy.setScaleY(1.08f);
                proxy.setPivotX(proxySize / 2f);
                proxy.setPivotY(proxySize / 2f);
                FrameLayout.LayoutParams plp =
                        new FrameLayout.LayoutParams(proxySize, proxySize);
                plp.gravity = Gravity.TOP | Gravity.START;
                plp.leftMargin = a.left - margin;
                plp.topMargin = a.top - margin;
                overlay.addView(proxy, plp);
                proxyView = proxy;
            }

            if (originView != null) {
                hiddenOrigin = originView;
                hiddenKey = originView.key;
                hiddenInDock = originView.inDock;
                hiddenPage = originView.page;
                hiddenPos = originView.pos;
                originView.setAlpha(0f);
            }

            int panelW = Math.round(250f * density);
            int rowH = Math.round(50f * density);
            int count = labels == null ? 0 : labels.length;
            int panelH = count * rowH + Math.max(0, count - 1);

            int gap = Math.round(10f * density);
            int screenMargin = Math.round(12f * density);
            int left = alignLeft
                    ? a.left
                    : Math.round(a.left + a.width() / 2f - panelW / 2f);
            int minLeft = screenMargin;
            int maxLeft = look.winW - screenMargin - panelW;
            if (maxLeft < minLeft) {
                maxLeft = minLeft;
            }
            if (left < minLeft) {
                left = minLeft;
            }
            if (left > maxLeft) {
                left = maxLeft;
            }
            int top = a.bottom + gap;
            int bottomLimit = look.winH - screenMargin;
            if (top + panelH > bottomLimit) {
                top = a.top - gap - panelH;
            }
            int minTop = screenMargin;
            int maxTop = look.winH - screenMargin - panelH;
            if (maxTop < minTop) {
                maxTop = minTop;
            }
            if (top < minTop) {
                top = minTop;
            }
            if (top > maxTop) {
                top = maxTop;
            }

            Menu menu = new Menu(look);
            menu.setClickable(true);
            Look.GlassView glass = new Look.GlassView(look, Math.round(22f * density));
            glass.setDark();
            Bitmap blurred = look.blurredBitmap();
            if (blurred != null) {
                glass.setBlurred(blurred, look.winW, look.winH);
            }
            menu.addView(glass, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            int padLeft = Math.round(18f * density);
            for (int i = 0; i < count; i++) {
                final Runnable action =
                        actions != null && i < actions.length ? actions[i] : null;
                String label = labels[i] == null ? "" : labels[i];
                int color = colors != null && i < colors.length ? colors[i] : 0;
                int rowTop = i * (rowH + 1);
                TextView row = new TextView(look);
                row.setText(label);
                row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
                row.setTypeface(look.typeface(400));
                row.setTextColor(color != 0 ? color : Color.WHITE);
                row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                row.setPadding(padLeft, 0, padLeft, 0);
                row.setClickable(true);
                row.setOnClickListener(v -> {
                    closeMenu();
                    if (action != null) {
                        action.run();
                    }
                });
                FrameLayout.LayoutParams rlp =
                        new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rowH);
                rlp.gravity = Gravity.TOP | Gravity.START;
                rlp.topMargin = rowTop;
                menu.addView(row, rlp);
                if (i < count - 1) {
                    View sep = new View(look);
                    sep.setBackgroundColor(0x1FFFFFFF);
                    FrameLayout.LayoutParams slp =
                            new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                    slp.gravity = Gravity.TOP | Gravity.START;
                    slp.topMargin = rowTop + rowH;
                    menu.addView(sep, slp);
                }
            }

            FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(panelW, panelH);
            mlp.gravity = Gravity.TOP | Gravity.START;
            mlp.leftMargin = left;
            mlp.topMargin = top;
            overlay.addView(menu, mlp);
            menuView = menu;
            menuRect.set(left, top, left + panelW, top + panelH);
        }

        private void closeMenu() {
            cancelRest();
            if (menuScrim != null) {
                overlay.removeView(menuScrim);
                menuScrim = null;
            }
            if (proxyView != null) {
                overlay.removeView(proxyView);
                proxyView = null;
            }
            if (menuView != null) {
                overlay.removeView(menuView);
                menuView = null;
            }
            if (hiddenOrigin != null) {
                hiddenOrigin.setAlpha(1f);
                hiddenOrigin = null;
            }
            hiddenKey = null;
            hiddenInDock = false;
            hiddenPage = -1;
            hiddenPos = -1;
            menuRect.setEmpty();
            if (state == OWNED_MENU) {
                state = IDLE;
            }
        }

        private void openAppMenu(Hit h) {
            final String key = h.key;
            Runnable edit = () -> enterEdit();
            Runnable remove = () -> showRemoveDialog(key);
            LauncherActivityInfo info = look.infoFor(key);
            ComponentName comp = h.view != null ? h.view.component : null;
            openMenu(h.bounds,
                    new String[] {"Editar pantalla de inicio", "Quitar app"},
                    new int[] {0, 0xFFFF6B5E},
                    new Runnable[] {edit, remove},
                    true, comp, info, h.view);
        }

        private void openWidgetMenu(Hit h) {
            Runnable edit = () -> enterEdit();
            openMenu(h.bounds,
                    new String[] {"Editar pantalla de inicio"},
                    new int[] {0},
                    new Runnable[] {edit},
                    false, null, null, null);
        }

        private boolean openLibraryMenu(Hit h) {
            if (h == null || h.key == null || look.layout == null) {
                state = IDLE;
                return false;
            }
            if (look.layout.contains(h.key)) {
                state = IDLE;
                return false;
            }
            final String key = h.key;
            Runnable add = () -> {
                Arrange.Layout next = look.layout.copy();
                if (next.addToHome(key)) {
                    look.applyLayout(next,
                            Math.min(look.currentHomePage(), next.pages.size() - 1));
                }
            };
            ComponentName comp = null;
            LauncherActivityInfo info = null;
            if (h.lib != null && h.lib.entry != null) {
                comp = h.lib.entry.comp;
                info = h.lib.entry.info;
            }
            if (info == null) {
                info = look.infoFor(key);
            }
            openMenu(h.bounds,
                    new String[] {"Agregar al inicio"},
                    new int[] {0},
                    new Runnable[] {add},
                    true, comp, info, null);
            return menuView != null;
        }

        private void showRemoveDialog(String key) {
            LauncherActivityInfo info = look.infoFor(key);
            if (info == null) {
                return;
            }
            CharSequence rawLabel = info.getLabel();
            if (rawLabel == null) {
                return;
            }
            String label = rawLabel.toString();
            closeDialog();

            View scrim = new View(look);
            scrim.setBackgroundColor(0x73000000);
            scrim.setClickable(false);
            overlay.addView(scrim, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            dialogScrim = scrim;

            final FrameLayout panel = new FrameLayout(look) {
                @Override
                protected void onMeasure(int widthSpec, int heightSpec) {
                    int w = MeasureSpec.getSize(widthSpec);
                    int last = getChildCount() - 1;
                    View contentView = getChildAt(last);
                    contentView.measure(
                            MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                    int h = contentView.getMeasuredHeight();
                    for (int i = 0; i < last; i++) {
                        getChildAt(i).measure(
                                MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                                MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                    }
                    setMeasuredDimension(w, h);
                }
            };
            panel.setClickable(true);
            Look.GlassView glass = new Look.GlassView(look, Math.round(22f * density));
            glass.setDark();
            Bitmap blurred = look.blurredBitmap();
            if (blurred != null) {
                glass.setBlurred(blurred, look.winW, look.winH);
            }
            panel.addView(glass, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            int p20 = Math.round(20f * density);
            LinearLayout content = new LinearLayout(look);
            content.setOrientation(LinearLayout.VERTICAL);

            TextView title = new TextView(look);
            title.setText("\u00bfQuitar " + label + "?");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            title.setTypeface(look.typeface(600));
            title.setTextColor(Color.WHITE);
            title.setGravity(Gravity.CENTER);
            title.setPadding(p20, p20, p20, p20);
            content.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView msg = new TextView(look);
            msg.setText("Sigue en la Biblioteca de apps.");
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            msg.setTypeface(look.typeface(400));
            msg.setTextColor(0xB8FFFFFF);
            msg.setGravity(Gravity.CENTER);
            msg.setPadding(p20, 0, p20, p20);
            content.addView(msg, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            int rowH = Math.round(50f * density);
            addDialogRow(content, "Quitar del inicio", 0xFFFF6B5E, 600, key, true, rowH);
            addDialogRow(content, "Cancelar", Color.WHITE, 400, key, false, rowH);

            panel.addView(content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            int panelW = Math.round(300f * density);
            FrameLayout.LayoutParams lp =
                    new FrameLayout.LayoutParams(panelW, ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.CENTER);
            overlay.addView(panel, lp);
            dialogPanel = panel;
            panel.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                int[] loc = new int[2];
                v.getLocationOnScreen(loc);
                dialogRect.set(loc[0], loc[1], loc[0] + v.getWidth(), loc[1] + v.getHeight());
            });
        }

        private void addDialogRow(LinearLayout parent, String text, int color, int weight,
                final String key, final boolean remove, int rowH) {
            View sep = new View(look);
            sep.setBackgroundColor(0x1FFFFFFF);
            parent.addView(sep, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 1));
            TextView row = new TextView(look);
            row.setText(text);
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            row.setTypeface(look.typeface(weight));
            row.setTextColor(color);
            row.setGravity(Gravity.CENTER);
            row.setClickable(true);
            row.setOnClickListener(v -> {
                closeDialog();
                if (remove) {
                    Arrange.Layout next = look.layout.copy();
                    next.remove(key);
                    look.applyLayout(next, look.currentHomePage());
                }
            });
            parent.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, rowH));
        }

        private void closeDialog() {
            if (dialogScrim != null) {
                overlay.removeView(dialogScrim);
                dialogScrim = null;
            }
            if (dialogPanel != null) {
                overlay.removeView(dialogPanel);
                dialogPanel = null;
            }
            dialogRect.setEmpty();
        }

        boolean onBack() {
            cancelTimers();
            if (dialogPanel != null || dialogScrim != null) {
                closeDialog();
                return true;
            }
            if (menuView != null || menuScrim != null) {
                closeMenu();
                return true;
            }
            if (state == DRAG || dragging()) {
                endDrag(false);
                state = IDLE;
                downHit = null;
                return true;
            }
            if (editing) {
                leaveEdit();
                return true;
            }
            return false;
        }

        boolean isEditing() {
            return editing;
        }

        void onLayoutRebuilt() {
            if (hiddenOrigin != null) {
                hiddenOrigin.setAlpha(1f);
                hiddenOrigin = null;
            }
            if (menuView != null && hiddenKey != null) {
                Look.IconView found = null;
                List<Look.IconView> views = look.iconViews();
                if (views != null) {
                    for (Look.IconView v : views) {
                        if (v == null) {
                            continue;
                        }
                        if (hiddenKey.equals(v.key) && v.inDock == hiddenInDock
                                && (v.inDock || v.page == hiddenPage)
                                && v.pos == hiddenPos) {
                            found = v;
                            break;
                        }
                    }
                    if (found == null) {
                        for (Look.IconView v : views) {
                            if (v != null && hiddenKey.equals(v.key)) {
                                found = v;
                                break;
                            }
                        }
                    }
                }
                if (found != null) {
                    found.setAlpha(0f);
                    hiddenOrigin = found;
                    hiddenInDock = found.inDock;
                    hiddenPage = found.page;
                    hiddenPos = found.pos;
                }
            }
            if (editing) {
                List<Look.IconView> views = look.iconViews();
                if (views != null) {
                    for (Look.IconView v : views) {
                        if (v != null) {
                            v.setEditing(true);
                        }
                    }
                }
                rebuildWiggleViews();
                startWiggle();
            }
            if (isDragging && heldKey != null) {
                List<Look.IconView> views = look.iconViews();
                if (views != null) {
                    for (Look.IconView v : views) {
                        if (v != null && heldKey.equals(v.key)) {
                            v.setAlpha(0f);
                            dragOrigin = v;
                            break;
                        }
                    }
                }
                resetPreviewTranslations();
                applyPreview();
            }
        }

        void endEdit() {
            cancelAll();
            leaveEdit();
        }

        void cancelAll() {
            cancelTimers();
            closeMenu();
            closeDialog();
            if (state == DRAG || dragging()) {
                endDrag(false);
            }
            if (state != IDLE) {
                state = IDLE;
            }
            downHit = null;
        }

        private void enterEdit() {
            if (editing) {
                return;
            }
            editing = true;
            List<Look.IconView> views = look.iconViews();
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v != null) {
                        v.setEditing(true);
                    }
                }
            }
            rebuildWiggleViews();
            startWiggle();
            showBar();
        }

        private void leaveEdit() {
            if (!editing) {
                return;
            }
            editing = false;
            List<Look.IconView> views = look.iconViews();
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v != null) {
                        v.setEditing(false);
                    }
                }
            }
            stopWiggle();
            wiggleViews = new Look.IconView[0];
            phases = new float[0];
            hideBar();
            closeMenu();
            closeDialog();
            if (state == DRAG || dragging()) {
                endDrag(false);
                state = IDLE;
                downHit = null;
            }
            if (look.layout != null) {
                Arrange.Layout next = look.layout.copy();
                int open = next.removeEmptyPages(look.currentHomePage());
                if (next.pages.size() != look.layout.pages.size()) {
                    look.applyLayout(next, open);
                }
            }
        }

        private void rebuildWiggleViews() {
            List<Look.IconView> views = look.iconViews();
            int count = 0;
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v != null) {
                        count++;
                    }
                }
            }
            Look.IconView[] nextViews = new Look.IconView[count];
            float[] nextPhases = new float[count];
            int i = 0;
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v == null) {
                        continue;
                    }
                    nextViews[i] = v;
                    nextPhases[i] = (i * 0.37f) % 1f;
                    i++;
                }
            }
            wiggleViews = nextViews;
            phases = nextPhases;
        }

        private void startWiggle() {
            if (!ValueAnimator.areAnimatorsEnabled()) {
                stopWiggle();
                return;
            }
            if (wiggleAnimator == null) {
                wiggleAnimator = ValueAnimator.ofFloat(0f, 1f);
                wiggleAnimator.setInterpolator(new LinearInterpolator());
                wiggleAnimator.setDuration(260L);
                wiggleAnimator.setRepeatCount(ValueAnimator.INFINITE);
                wiggleAnimator.setRepeatMode(ValueAnimator.RESTART);
                wiggleListener = animation -> {
                    float t = (float) animation.getAnimatedValue();
                    Look.IconView[] vs = wiggleViews;
                    float[] ph = phases;
                    int n = Math.min(vs.length, ph.length);
                    String held = heldKey;
                    for (int i = 0; i < n; i++) {
                        Look.IconView v = vs[i];
                        if (v == null) {
                            continue;
                        }
                        if (held != null && held.equals(v.key)) {
                            continue;
                        }
                        v.setRotation(1.2f * (float) Math.sin(2 * Math.PI * (t + ph[i])));
                    }
                };
                wiggleAnimator.addUpdateListener(wiggleListener);
            }
            if (wiggleAnimator.isStarted()) {
                wiggleAnimator.cancel();
            }
            wiggleAnimator.start();
        }

        private void stopWiggle() {
            if (wiggleAnimator != null) {
                wiggleAnimator.cancel();
                if (wiggleListener != null) {
                    wiggleAnimator.removeUpdateListener(wiggleListener);
                }
                wiggleAnimator = null;
                wiggleListener = null;
            }
            Look.IconView[] vs = wiggleViews;
            for (int i = 0; i < vs.length; i++) {
                Look.IconView v = vs[i];
                if (v != null) {
                    v.setRotation(0f);
                }
            }
        }

        private void showBar() {
            hideBar();
            int h = Math.round(36f * density);
            int y = look.topInsetPx + Math.round(8f * density);
            int x = Math.round(0.055f * look.winW);

            Capsule edit = new Capsule("Editar");
            edit.setOnClickListener(v -> openEditMenu(edit));
            FrameLayout.LayoutParams elp =
                    new FrameLayout.LayoutParams(edit.widthPx(), h);
            elp.gravity = Gravity.TOP | Gravity.START;
            elp.leftMargin = x;
            elp.topMargin = y;
            overlay.addView(edit, elp);
            editCapsule = edit;

            Capsule done = new Capsule("Listo");
            done.setOnClickListener(v -> leaveEdit());
            FrameLayout.LayoutParams dlp =
                    new FrameLayout.LayoutParams(done.widthPx(), h);
            dlp.gravity = Gravity.TOP | Gravity.START;
            dlp.leftMargin = look.winW - x - done.widthPx();
            dlp.topMargin = y;
            overlay.addView(done, dlp);
            doneCapsule = done;
        }

        private void hideBar() {
            if (editCapsule != null) {
                overlay.removeView(editCapsule);
                editCapsule = null;
            }
            if (doneCapsule != null) {
                overlay.removeView(doneCapsule);
                doneCapsule = null;
            }
        }

        private void openEditMenu(Capsule capsule) {
            if (capsule == null) {
                return;
            }
            int[] loc = new int[2];
            capsule.getLocationOnScreen(loc);
            Rect anchor = new Rect(loc[0], loc[1],
                    loc[0] + capsule.getWidth(), loc[1] + capsule.getHeight());
            openMenu(anchor,
                    new String[] {"Fondo de pantalla"},
                    new int[] {Color.WHITE},
                    new Runnable[] {() -> look.openPhotoPicker()},
                    false, null, null, null,
                    false, true);
        }

        private void beginDrag(Hit h, float x, float y) {
            if (h == null || h.kind != Hit.APP || h.key == null || look.layout == null) {
                return;
            }
            if (isDragging) {
                endDrag(false);
            }
            isDragging = true;
            heldKey = h.key;
            originLayout = look.layout.copy();
            previewLayout = originLayout;
            tPage = -1;
            tPos = -1;
            tDock = -1;
            tValid = false;
            edgeSide = 0;
            enterEdit();

            Look.IconView origin = h.view;
            if (origin == null) {
                List<Look.IconView> views = look.iconViews();
                if (views != null) {
                    for (Look.IconView v : views) {
                        if (v != null && heldKey.equals(v.key)) {
                            origin = v;
                            break;
                        }
                    }
                }
            }
            if (origin != null) {
                origin.setAlpha(0f);
                dragOrigin = origin;
            }

            int proxySize = look.iconSide() + 2 * look.shadowMargin();
            ComponentName comp = origin != null ? origin.component : null;
            LauncherActivityInfo info = look.infoFor(heldKey);
            Bitmap bmp = look.iconBitmap(comp, info, null);
            HeldIconView proxy = new HeldIconView(look, bmp);
            FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(proxySize, proxySize);
            plp.gravity = Gravity.TOP | Gravity.START;
            overlay.addView(proxy, plp);
            proxy.setPivotX(proxySize / 2f);
            proxy.setPivotY(proxySize / 2f);
            proxy.setTranslationX(x - proxySize / 2f);
            proxy.setTranslationY(y - proxySize / 2f);
            proxy.animate().scaleX(1.1f).scaleY(1.1f).setDuration(120L);
            dragProxy = proxy;

            updateDrag(x, y);
        }

        private void updateDrag(float x, float y) {
            if (!isDragging || originLayout == null) {
                return;
            }
            lastX = x;
            lastY = y;
            if (dragProxy != null) {
                float half = (look.iconSide() + 2f * look.shadowMargin()) / 2f;
                dragProxy.setTranslationX(x - half);
                dragProxy.setTranslationY(y - half);
            }

            int side = 0;
            if (x < 0.05f * look.winW) {
                side = -1;
            } else if (x > 0.95f * look.winW) {
                side = 1;
            }
            if (side != edgeSide) {
                handler.removeCallbacks(edgeRunnable);
                edgeSide = side;
                if (side != 0) {
                    handler.postDelayed(edgeRunnable, 700L);
                }
            }

            int newDock = -1;
            int newPage = -1;
            int newPos = -1;
            if (y >= look.dockTop) {
                int n = 0;
                for (String c : originLayout.dock) {
                    if (c != null && !c.equals(heldKey)) {
                        n++;
                    }
                }
                float f = (x - (look.gridLeftF + look.iconSide / 2f)) / look.colPitchF;
                int k = Math.round(f);
                if (k < 0) {
                    k = 0;
                }
                if (k > n) {
                    k = n;
                }
                newDock = k;
            } else {
                int page = look.currentHomePage();
                int cap = originLayout.capOf(page);
                int rowBase = page == 0 ? 2 : 0;
                float best = Float.MAX_VALUE;
                int bestPos = 0;
                for (int p = 0; p < cap; p++) {
                    float cx = look.gridLeftF + (p % 4) * look.colPitchF + look.iconSide / 2f;
                    float cy = look.firstRowTop
                            + ((p / 4) + rowBase) * look.rowPitchF + look.iconSide / 2f;
                    float ex = x - cx;
                    float ey = y - cy;
                    float d = ex * ex + ey * ey;
                    if (d < best) {
                        best = d;
                        bestPos = p;
                    }
                }
                newPage = page;
                newPos = bestPos;
            }
            if (newDock != tDock || newPage != tPage || newPos != tPos) {
                tDock = newDock;
                tPage = newPage;
                tPos = newPos;
                applyPreview();
            }
        }

        private float slotCx(int[] slot) {
            int col = slot[0] < 0 ? slot[1] : slot[1] % 4;
            return look.gridLeftF + col * look.colPitchF + look.iconSide / 2f;
        }

        private float slotCy(int[] slot) {
            if (slot[0] < 0) {
                return look.dockTop + look.dockHeight / 2f;
            }
            int row = slot[1] / 4 + (slot[0] == 0 ? 2 : 0);
            return look.firstRowTop + row * look.rowPitchF + look.iconSide / 2f;
        }

        private static boolean sameSlot(int[] a, int[] b, int shown) {
            if (a == null || b == null) {
                return false;
            }
            if (a[0] < 0 && b[0] < 0) {
                return true;
            }
            return a[0] >= 0 && a[0] == b[0] && a[0] == shown;
        }

        private void applyPreview() {
            if (originLayout == null || heldKey == null) {
                return;
            }
            Arrange.Layout pv;
            boolean ok = false;
            if (tDock >= 0) {
                pv = originLayout.copy();
                ok = pv.dropOnDock(heldKey, tDock);
            } else if (tPage >= 0) {
                pv = originLayout.copy();
                ok = pv.dropOnPage(heldKey, tPage, tPos);
            } else {
                pv = originLayout;
            }
            tValid = ok;
            if (!ok) {
                pv = originLayout;
            }
            Arrange.Layout prev = previewLayout != null ? previewLayout : originLayout;
            int shown = look.currentHomePage();
            boolean prevOnShown = previewLayout != null && previewShown == shown;
            List<Look.IconView> views = look.iconViews();
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v == null || v.key == null || heldKey.equals(v.key)) {
                        continue;
                    }
                    int[] from = originLayout.find(v.key);
                    int[] to = pv.find(v.key);
                    int[] was = prev.find(v.key);
                    float dx = 0f;
                    float dy = 0f;
                    if (sameSlot(from, to, shown)) {
                        dx = slotCx(to) - slotCx(from);
                        dy = slotCy(to) - slotCy(from);
                    }
                    float pdx = 0f;
                    float pdy = 0f;
                    boolean prevVisible = from != null
                            && (from[0] < 0 || prevOnShown)
                            && sameSlot(from, was, shown);
                    if (prevVisible) {
                        pdx = slotCx(was) - slotCx(from);
                        pdy = slotCy(was) - slotCy(from);
                    }
                    if (dx != pdx || dy != pdy) {
                        v.animate().translationX(dx).translationY(dy).setDuration(180L);
                    }
                }
            }
            previewLayout = pv;
            previewShown = shown;
        }

        private void resetPreviewTranslations() {
            List<Look.IconView> views = look.iconViews();
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v == null) {
                        continue;
                    }
                    v.animate().cancel();
                    v.setTranslationX(0f);
                    v.setTranslationY(0f);
                }
            }
            previewLayout = originLayout;
            previewShown = -1;
        }

        private boolean inEdgeZone(float x, int side) {
            if (side < 0) {
                return x < 0.05f * look.winW;
            }
            if (side > 0) {
                return x > 0.95f * look.winW;
            }
            return false;
        }

        private void onEdgeHover() {
            if (!isDragging || originLayout == null || edgeSide == 0) {
                return;
            }
            int side = edgeSide;
            int cur = look.currentHomePage();
            boolean pageChanged = false;
            if (side < 0) {
                if (cur > 0) {
                    if (look.glassPager != null) {
                        look.glassPager.goToPage(cur - 1);
                    }
                    pageChanged = true;
                }
            } else if (cur + 1 < look.homePageCount()) {
                if (look.glassPager != null) {
                    look.glassPager.goToPage(cur + 1);
                }
                pageChanged = true;
            } else if (look.layout != null && !originLayout.lastPageEmpty(heldKey)) {
                Arrange.Layout nl = look.layout.copy();
                nl.addEmptyPage();
                originLayout.addEmptyPage();
                look.applyLayout(nl, cur + 1);
                pageChanged = true;
            }
            if (side == edgeSide && inEdgeZone(lastX, side)) {
                handler.removeCallbacks(edgeRunnable);
                handler.postDelayed(edgeRunnable, 700L);
            } else if (side == edgeSide) {
                edgeSide = 0;
            }
            if (pageChanged) {
                handler.removeCallbacks(pageSettledRunnable);
                handler.postDelayed(pageSettledRunnable, 300L);
            }
        }

        private void onPageSettled() {
            if (!isDragging) {
                return;
            }
            resetPreviewTranslations();
            tDock = -1;
            tPage = -1;
            tPos = -1;
            updateDrag(lastX, lastY);
        }

        private void endDrag(boolean drop) {
            // The page may have turned after the last move: aim at the page on screen.
            if (drop && isDragging && tDock < 0 && tPage != look.currentHomePage()) {
                updateDrag(lastX, lastY);
            }
            handler.removeCallbacks(edgeRunnable);
            handler.removeCallbacks(pageSettledRunnable);
            edgeSide = 0;
            resetPreviewTranslations();
            if (dragProxy != null) {
                dragProxy.animate().cancel();
                overlay.removeView(dragProxy);
                dragProxy = null;
            }
            if (dragOrigin != null) {
                dragOrigin.setAlpha(1f);
                dragOrigin = null;
            }
            Arrange.Layout result = null;
            int open = look.currentHomePage();
            if (drop && tValid && isDragging && originLayout != null && look.layout != null) {
                Arrange.Layout nl = originLayout.copy();
                boolean ok = (tDock >= 0)
                        ? nl.dropOnDock(heldKey, tDock)
                        : nl.dropOnPage(heldKey, tPage, tPos);
                if (ok) {
                    result = nl;
                }
            }
            isDragging = false;
            heldKey = null;
            originLayout = null;
            previewLayout = null;
            previewShown = -1;
            tPage = -1;
            tPos = -1;
            tDock = -1;
            tValid = false;
            if (result != null) {
                look.applyLayout(result, open);
            }
        }

        private boolean dragging() {
            return isDragging;
        }

        private void onTapInEdit(Hit h) {
            List<Look.IconView> views = look.iconViews();
            int current = look.currentHomePage();
            int[] loc = new int[2];
            if (views != null) {
                for (Look.IconView v : views) {
                    if (v == null) {
                        continue;
                    }
                    if (v.getVisibility() != View.VISIBLE) {
                        continue;
                    }
                    if (!v.inDock && v.page != current) {
                        continue;
                    }
                    v.getLocationOnScreen(loc);
                    float cx = loc[0] + v.badgeCx();
                    float cy = loc[1] + v.badgeCy();
                    float half = v.badgeTouch() / 2f;
                    if (Math.abs(downX - cx) <= half && Math.abs(downY - cy) <= half) {
                        showRemoveDialog(v.key);
                        return;
                    }
                }
            }
            if (h != null && h.kind == Hit.EMPTY) {
                leaveEdit();
            }
        }
    }
}
