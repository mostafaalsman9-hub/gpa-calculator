package com.mano.gpa;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#14110A"), CARD = Color.parseColor("#2A2312"), ACC = Color.parseColor("#FACC15"),
            TXT = Color.parseColor("#FFF9E6"), SUB = Color.parseColor("#BDB08A"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FB923C"), DEEP = Color.parseColor("#4A3B0E");
    static final String[] G = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"};
    static final double[] P = {4.0, 4.0, 3.7, 3.3, 3.0, 2.7, 2.3, 2.0, 1.7, 1.3, 1.0, 0.0};
    SharedPreferences sp; JSONArray cs; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String f2(double v) { return String.format(Locale.US, "%.2f", v); }
    void save() { sp.edit().putString("c", cs.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { cs = new JSONArray(sp.getString("c", "[]")); } catch (Exception e) { cs = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🎓 معدّلي", 30, ACC, true));
        c.addView(tv("احسب المعدل التراكمي (GPA) بالساعات المعتمدة", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    void render() {
        body.removeAllViews();
        double pts = 0, hrs = 0;
        for (int i = 0; i < cs.length(); i++) { JSONObject o = cs.optJSONObject(i); pts += P[o.optInt("g")] * o.optDouble("h"); hrs += o.optDouble("h"); }
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setGravity(Gravity.CENTER); s.setPadding(dp(16), dp(20), dp(16), dp(20)); s.setBackground(bg(DEEP, 24));
        s.addView(tv("المعدل التراكمي", 13, SUB, false));
        s.addView(tv(hrs > 0 ? f2(pts / hrs) : "—", 50, ACC, true), lp(2));
        s.addView(tv(cs.length() + " مواد   •   " + (hrs == Math.rint(hrs) ? "" + (int) hrs : f2(hrs)) + " ساعة معتمدة", 14, TXT, true), lp(2));
        body.addView(s);
        TextView add = tv("＋ مادة", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addCourse()); body.addView(add, lp(12));
        for (int i = cs.length() - 1; i >= 0; i--) {
            final int k = i; JSONObject o = cs.optJSONObject(i);
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 12));
            TextView l = tv(o.optString("n") + "   •   " + o.optDouble("h") + " ساعة", 15, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            c.addView(l); c.addView(tv(G[o.optInt("g")] + "  (" + P[o.optInt("g")] + ")", 15, o.optInt("g") <= 4 ? GRN : AMB, true));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف المادة؟").setPositiveButton("حذف", (y, w) -> { cs.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(7));
        }
        if (hrs > 0) {
            body.addView(tv("🎯 كام أحتاج؟", 16, TXT, true), lp(16));
            LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(14), dp(12), dp(14), dp(12)); t.setBackground(bg(CARD, 14));
            final EditText tg = new EditText(this); tg.setHint("المعدل المطلوب (مثال 3.5)"); tg.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); tg.setSingleLine(true);
            final EditText nh = new EditText(this); nh.setHint("ساعات الفصل الجاي"); nh.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); nh.setSingleLine(true);
            final TextView out = tv("", 14, GRN, true); final double fp = pts, fh = hrs;
            TextView go = tv("احسب", 15, Color.BLACK, true); go.setGravity(Gravity.CENTER); go.setPadding(dp(10), dp(11), dp(10), dp(11)); go.setBackground(bg(ACC, 12));
            go.setOnClickListener(v -> { try { double T = Double.parseDouble(tg.getText().toString().trim()), H = Double.parseDouble(nh.getText().toString().trim()); if (H <= 0 || T < 0 || T > 4) { out.setText("اكتب معدل بين 0 و 4 وساعات أكبر من صفر"); return; } double need = (T * (fh + H) - fp) / H;
                out.setText(need > 4.0001 ? "مستحيل في فصل واحد: محتاج متوسط " + f2(need) + " وأقصى معدل ٤.٠ (جرب أكتر من فصل)" : need <= 0 ? "وصلت للهدف حتى لو جبت صفر 👌" : "محتاج متوسط " + f2(need) + " في الفصل الجاي"); } catch (Exception e) { out.setText("اكتب الرقمين"); } });
            t.addView(tg); t.addView(nh); t.addView(go, lp(8)); t.addView(out, lp(8)); body.addView(t, lp(8));
        }
        body.addView(tv("المقياس 4.0 (A+ و A = 4.0، A- = 3.7...). جامعتك قد تستخدم جدول مختلف، قارن مع كشف درجاتك. ضغطة طويلة تحذف مادة.", 12, SUB, false), lp(14));
    }

    void addCourse() {
        final EditText n = new EditText(this); n.setHint("اسم المادة"); n.setSingleLine(true);
        final EditText h = new EditText(this); h.setHint("الساعات المعتمدة (مثال 3)"); h.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); h.setSingleLine(true);
        final Spinner g = new Spinner(this); g.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, G));
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(h); f.addView(g);
        new AlertDialog.Builder(this).setTitle("مادة جديدة").setView(f).setPositiveButton("حفظ", (x, w) -> {
            double hv; try { hv = Double.parseDouble(h.getText().toString().trim()); } catch (Exception e) { hv = -1; }
            if (hv <= 0 || hv > 12) { Toast.makeText(this, "اكتب الساعات (١ إلى ١٢)", Toast.LENGTH_SHORT).show(); return; }
            String nm = n.getText().toString().trim(); if (nm.isEmpty()) nm = "مادة " + (cs.length() + 1);
            try { JSONObject o = new JSONObject(); o.put("n", nm); o.put("h", hv); o.put("g", g.getSelectedItemPosition()); cs.put(o); save(); } catch (Exception e) {}
        }).setNegativeButton("إلغاء", null).show();
    }
}
