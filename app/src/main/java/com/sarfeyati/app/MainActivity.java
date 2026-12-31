package com.sarfeyati.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.security.MessageDigest;
import java.util.Locale;

public class MainActivity extends Activity {
    static final int GREEN=0xFFB8E64B, DARK=0xFF273B16, BG=0xFF10130D, CARD=0xFF20271A,
        TEXT=0xFFF2F5E9, MUTED=0xFFAAB49A, RED=0xFFFF7185, GOLD=0xFFFFC56B;
    SharedPreferences auth, data;
    String email="", wallet="مصروفي الشخصي";
    JSONArray transactions=new JSONArray();
    double opening=0;
    FrameLayout root;
    LinearLayout page, transactionList;
    TextView balance, totals, walletTitle;
    EditText amount,note;
    boolean signedIn=false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        auth=getSharedPreferences("local_auth",MODE_PRIVATE);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        showLogin();
    }

    void base() {
        root=new FrameLayout(this); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); root.setBackgroundColor(BG);
        setContentView(root);
    }
    void showLogin() {
        signedIn=false; base();
        ScrollView sc=new ScrollView(this);
        LinearLayout box=col(); box.setPadding(dp(24),dp(36),dp(24),dp(24));
        TextView logo=txt(box,"◈",58,GREEN); logo.setGravity(Gravity.CENTER);
        txt(box,"صرفياتي",30,TEXT);
        txt(box,"أموالك مرتبة، وقراراتك أوضح",15,MUTED);
        EditText mail=field(box,"البريد الإلكتروني"); mail.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText pass=field(box,"كلمة المرور"); pass.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        Button login=btn(box,"تسجيل الدخول",GREEN); login.setTextColor(BG);
        login.setOnClickListener(v->{
            String e=mail.getText().toString().trim().toLowerCase(Locale.ROOT), pw=pass.getText().toString();
            if(e.isEmpty()||pw.length()<6){toast("أدخل البريد وكلمة مرور من 6 أحرف على الأقل");return;}
            String saved=auth.getString("u_"+key(e),"");
            if(saved.isEmpty()){toast("الحساب غير موجود. أنشئ حساباً جديداً أولاً.");return;}
            if(!saved.equals(hash(pw))){toast("كلمة المرور غير صحيحة");return;}
            enter(e);
        });
        Button register=btn(box,"إنشاء حساب جديد",CARD); register.setOnClickListener(v->{
            String e=mail.getText().toString().trim().toLowerCase(Locale.ROOT), pw=pass.getText().toString();
            if(!e.contains("@")||pw.length()<6){toast("اكتب بريداً صحيحاً وكلمة مرور من 6 أحرف على الأقل");return;}
            String k="u_"+key(e);
            if(auth.contains(k)){toast("هذا البريد مسجل بالفعل");return;}
            auth.edit().putString(k,hash(pw)).apply(); enter(e);
        });
        TextView note=txt(box,"ملاحظة: تسجيل الدخول في هذه النسخة محلي على هذا الجهاز. سنربطه بـ Firebase لاحقاً لتعمل المزامنة السحابية.",12,GOLD);
        note.setPadding(0,dp(24),0,0);
        sc.addView(box); root.addView(sc);
        box.setAlpha(0f); box.animate().alpha(1f).setDuration(500).start();
    }
    void enter(String e){email=e;signedIn=true; ensureWallets(); showWallets();}
    String key(String s){try{byte[] d=MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));StringBuilder b=new StringBuilder();for(byte x:d)b.append(String.format("%02x",x));return b.toString();}catch(Exception ex){return s.replaceAll("[^a-zA-Z0-9]","_");}}
    String hash(String s){return key("Sarfeyati|"+s);}
    void ensureWallets(){
        data=getSharedPreferences("user_"+key(email),MODE_PRIVATE);
        if(!data.contains("wallets")) data.edit().putString("wallets",new JSONArray().put("مصرف التجميع").put("مصروفي الشخصي").toString()).apply();
        // Import the old app's primary local wallet into the new personal wallet once.
        if(!auth.getBoolean("legacy_imported",false)){
            SharedPreferences old=getSharedPreferences("wallet_الحساب الأساسي",MODE_PRIVATE);
            data.edit().putString("w_"+key("مصروفي الشخصي")+"_items",old.getString("items","[]"))
                .putString("w_"+key("مصروفي الشخصي")+"_start",old.getString("start","3000")).apply();
            auth.edit().putBoolean("legacy_imported",true).apply();
        }
    }
    JSONArray wallets(){try{return new JSONArray(data.getString("wallets","[]"));}catch(Exception e){return new JSONArray();}}
    void showWallets(){
        base(); ScrollView sc=new ScrollView(this); LinearLayout body=col(); body.setPadding(dp(16),dp(18),dp(16),dp(20));
        LinearLayout header=row(); TextView title=txt(header,"صرفياتي",25,TEXT); Button out=btn(header,"خروج",CARD);out.setTextSize(13);out.setOnClickListener(v->showLogin()); body.addView(header);
        txt(body,"معاملاتي ومحافظي",24,TEXT); txt(body,"اختر مساحة العمل التي تريد فتحها",14,MUTED);
        JSONArray ws=wallets();
        for(int i=0;i<ws.length();i++){
            String name=ws.optString(i); LinearLayout card=col();card.setPadding(dp(16),dp(16),dp(16),dp(16));card.setBackground(round(CARD));
            LinearLayout line=row();TextView nm=txt(line,name,20,TEXT);nm.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL); TextView ico=txt(line,"▣",25,GREEN);line.addView(ico);card.addView(line);
            txt(card,"رصيد مستقل  •  دخل ومصروفات  •  سجل العمليات",12,MUTED);
            Button open=btn(card,"فتح "+name+"  ←",DARK);open.setTextColor(GREEN);open.setOnClickListener(v->{wallet=name;loadWallet();showWallet();});
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(12);body.addView(card,cp);
        }
        Button add=btn(body,"＋ إضافة معاملة / محفظة",GREEN);add.setTextColor(BG);add.setOnClickListener(v->addWallet());
        Button signout=btn(body,"تسجيل الخروج",CARD);signout.setOnClickListener(v->showLogin());
        sc.addView(body);root.addView(sc);
    }
    void addWallet(){
        EditText f=field(null,"اسم المعاملة الجديدة");
        new AlertDialog.Builder(this).setTitle("إضافة معاملة").setView(f).setPositiveButton("إضافة",(d,w)->{
            String n=f.getText().toString().trim();if(n.isEmpty())return;
            JSONArray a=wallets();for(int i=0;i<a.length();i++)if(a.optString(i).equalsIgnoreCase(n)){toast("الاسم موجود بالفعل");return;}
            a.put(n);data.edit().putString("wallets",a.toString()).apply();showWallets();
        }).setNegativeButton("إلغاء",null).show();
    }
    void loadWallet(){
        String k="w_"+key(wallet);opening=Double.parseDouble(data.getString(k+"_start","0"));
        try{transactions=new JSONArray(data.getString(k+"_items","[]"));}catch(Exception e){transactions=new JSONArray();}
    }
    void showWallet(){
        base(); ScrollView sc=new ScrollView(this);page=col();page.setPadding(dp(16),dp(16),dp(16),dp(16));
        Button back=btn(page,"← كل المعاملات",CARD);back.setOnClickListener(v->showWallets());
        LinearLayout hero=col();hero.setBackground(round(DARK));hero.setPadding(dp(16),dp(18),dp(16),dp(18));
        txt(hero,"صرفياتي  /  "+wallet,18,TEXT);txt(hero,"الرصيد الحالي",13,MUTED);
        balance=txt(hero,"",36,GREEN);balance.setOnClickListener(v->editOpening());page.addView(hero);
        totals=txt(page,"",15,TEXT);
        txt(page,"إضافة عملية",20,TEXT);
        amount=field(page,"المبلغ بالجنيه");amount.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        note=field(page,"وصف العملية (مرتب، أكل، مواصلات...)");
        LinearLayout actions=row();Button inc=btn(actions,"＋ دخل",GREEN);inc.setTextColor(BG);inc.setOnClickListener(v->add(1));
        Button dec=btn(actions,"－ مصروف",RED);dec.setOnClickListener(v->add(-1));page.addView(actions);
        txt(page,"سجل العمليات",21,TEXT);txt(page,"اضغط مطولاً على العملية لحذفها",12,MUTED);
        transactionList=col();page.addView(transactionList);
        sc.addView(page);root.addView(sc);render();
        page.setAlpha(0f);page.setTranslationY(dp(16));page.animate().alpha(1f).translationY(0).setDuration(450).start();
    }
    void add(int sign){
        double v=parse(amount.getText().toString());if(v<=0){toast("اكتب مبلغاً صحيحاً");return;}
        String n=note.getText().toString().trim();if(n.isEmpty())n=sign>0?"دخل":"مصروف";
        try{transactions.put(new JSONObject().put("v",v*sign).put("n",n).put("t",System.currentTimeMillis()));}catch(Exception e){return;}
        amount.setText("");note.setText("");save();toast(sign>0?"تم تسجيل الدخل":"تم تسجيل المصروف");
    }
    double total(){double s=opening;for(int i=0;i<transactions.length();i++)s+=transactions.optJSONObject(i).optDouble("v");return s;}
    void render(){
        if(transactionList==null)return;transactionList.removeAllViews();double in=0,out=0;
        for(int i=transactions.length()-1;i>=0;i--){
            JSONObject o=transactions.optJSONObject(i);double v=o.optDouble("v");if(v>0)in+=v;else out-=v;
            LinearLayout card=col();card.setBackground(round(CARD));card.setPadding(dp(12),dp(10),dp(12),dp(10));
            TextView name=txt(card,o.optString("n"),17,TEXT);TextView val=txt(card,(v>0?"+":"")+money(v)+" ج",18,v>0?GREEN:RED);
            txt(card,new java.text.SimpleDateFormat("yyyy/MM/dd  hh:mm a",new Locale("ar","EG")).format(new java.util.Date(o.optLong("t"))),11,MUTED);
            final int ix=i;card.setOnLongClickListener(view->{new AlertDialog.Builder(this).setMessage("حذف هذه العملية؟").setPositiveButton("حذف",(d,w)->{transactions.remove(ix);save();}).setNegativeButton("إلغاء",null).show();return true;});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);transactionList.addView(card,lp);
        }
        if(transactionList.getChildCount()==0)txt(transactionList,"لا توجد عمليات حتى الآن",15,MUTED);
        balance.setText(money(total())+" ج");totals.setText("إجمالي الدخل: "+money(in)+" ج    •    المصروف: "+money(out)+" ج");
    }
    void save(){data.edit().putString("w_"+key(wallet)+"_items",transactions.toString()).putString("w_"+key(wallet)+"_start",String.valueOf(opening)).apply();render();}
    void editOpening(){EditText f=field(null,"رصيد البداية");f.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);f.setText(String.valueOf(opening));new AlertDialog.Builder(this).setTitle("تعديل رصيد البداية").setView(f).setPositiveButton("حفظ",(d,w)->{double x=parse(f.getText().toString());if(x>=0){opening=x;save();}}).setNegativeButton("إلغاء",null).show();}
    double parse(String s){try{return Double.parseDouble(s.replace(',','.').replace('٫','.'));}catch(Exception e){return -1;}}
    String money(double x){return new java.text.DecimalFormat("#,##0.##").format(x);}
    EditText field(LinearLayout parent,String hint){EditText f=new EditText(this);f.setSingleLine(true);f.setTextColor(TEXT);f.setHintTextColor(MUTED);f.setHint(hint);f.setTextSize(16);f.setPadding(dp(16),dp(10),dp(16),dp(10));f.setBackground(round(CARD));if(parent!=null){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(58));lp.bottomMargin=dp(10);parent.addView(f,lp);}return f;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    TextView txt(LinearLayout p,String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setPadding(dp(5),dp(7),dp(5),dp(7));if(p!=null)p.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;}
    Button btn(LinearLayout p,String s,int color){Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTextColor(TEXT);b.setAllCaps(false);b.setBackground(round(color));b.setStateListAnimator(null);LinearLayout.LayoutParams lp;
        if(p.getOrientation()==LinearLayout.HORIZONTAL) lp=new LinearLayout.LayoutParams(0,dp(54),1f);
        else lp=new LinearLayout.LayoutParams(-1,dp(54));
        lp.bottomMargin=dp(9);lp.setMargins(dp(4),dp(3),dp(4),dp(9));p.addView(b,lp);return b;}
    GradientDrawable round(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(20));return d;}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    @Override public void onBackPressed(){if(signedIn)showWallets();else super.onBackPressed();}
}
