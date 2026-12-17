package fr.comptagecaisse.app;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.util.Base64;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
  java.util.HashMap<String,Bitmap> recapBitmaps=new java.util.HashMap<>();
  Bitmap getRecapBitmap(String file){
    Bitmap cached=recapBitmaps.get(file);
    if(cached!=null)return cached;
    try(java.io.InputStream in=getAssets().open("recap/"+file)){
      Bitmap bitmap=BitmapFactory.decodeStream(in);
      if(bitmap!=null)recapBitmaps.put(file,bitmap);
      return bitmap;
    }catch(Exception e){return null;}
  }
  String recapImageName(boolean notes,int index){
    int cents=notes?bv[index]:cv[index];
    if(cents%100==0)return (cents/100)+".png";
    return String.format(Locale.US,"0.%02d.png",cents);
  }
  ImageView recapImage(boolean notes,int index,int width){
    ImageView image=new ImageView(this);
    Bitmap bitmap=getRecapBitmap(recapImageName(notes,index));
    if(bitmap!=null)image.setImageBitmap(bitmap);
    image.setScaleType(ImageView.ScaleType.FIT_CENTER);
    image.setPadding(dp(2),dp(2),dp(2),dp(2));
    return image;
  }

  static final int BLACK=Color.BLACK, PANEL=0xff171717, BLUE=0xff65adff, MUTED=0xffbbbbbb, GREEN=0xff16864d, RED=0xffbd3434;
  final String[] bn={"50 €","20 €","10 €","5 €"};
  final int[] bv={5000,2000,1000,500};
  final String[] cn={"2 €","1 €","0,50 €","0,20 €","0,10 €","0,05 €","0,02 €","0,01 €"};
  final int[] cv={200,100,50,20,10,5,2,1};
  final int[] noteColors={0xffe6a64c,0xffd77d37,0xffa65e91,0xff8a9dba};
  long[] nq=new long[4], cq=new long[8];
  int tab=0, selected=0;
  String input="";
  boolean landscape;
  SharedPreferences prefs;
  TextView total, entry;
  LinearLayout notesList, coinsList, portraitList;
  LinearLayout notePane, coinPane;

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    prefs=getSharedPreferences("comptage_caisse",MODE_PRIVATE);
    getWindow().setStatusBarColor(BLACK); getWindow().setNavigationBarColor(BLACK);
    getWindow().getDecorView().setSystemUiVisibility(0);
    if(Build.VERSION.SDK_INT>=30) getWindow().setDecorFitsSystemWindows(true);
    if(b!=null){tab=b.getInt("tab",0);selected=b.getInt("selected",0);input=b.getString("input","");long[] n=b.getLongArray("n"),c=b.getLongArray("c");if(n!=null)nq=n;if(c!=null)cq=c;}
    else {tab=prefs.getInt("tab",0);selected=prefs.getInt("selected",0);input=prefs.getString("input","");for(int i=0;i<4;i++)nq[i]=prefs.getLong("n"+i,0);for(int i=0;i<8;i++)cq[i]=prefs.getLong("c"+i,0);}
    build();
  }
  @Override protected void onSaveInstanceState(Bundle b){b.putInt("tab",tab);b.putInt("selected",selected);b.putString("input",input);b.putLongArray("n",nq);b.putLongArray("c",cq);super.onSaveInstanceState(b);}
  @Override protected void onPause(){save();super.onPause();}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
  GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
  TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
  LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void build(){
    landscape=getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;
    LinearLayout root=column();root.setBackgroundColor(BLACK);
    // Keep Android status/navigation bars visible and give them more breathing room.
    root.setPadding(dp(14),dp(36),dp(14),dp(24));setContentView(root);
    if(landscape){
      total=text("TOTAL GÉNÉRAL   "+money(total()),18,BLUE,true);total.setGravity(Gravity.CENTER);total.setBackground(bg(0xff101d2b,9));
      root.addView(total,new LinearLayout.LayoutParams(-1,dp(34)));
      LinearLayout body=row();LinearLayout.LayoutParams bodyLp=new LinearLayout.LayoutParams(-1,0,1);bodyLp.topMargin=dp(5);root.addView(body,bodyLp);
      LinearLayout lists=row();body.addView(lists,new LinearLayout.LayoutParams(0,-1,2.25f));
      notePane=makeListPane("BILLETS",true);coinPane=makeListPane("PIÈCES",false);
      lists.addView(notePane,new LinearLayout.LayoutParams(0,-1,1));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1.35f);cp.leftMargin=dp(5);lists.addView(coinPane,cp);
      body.addView(makeKeypad(),new LinearLayout.LayoutParams(0,-1,0.9f));
      LinearLayout bottom=row();LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-1,dp(35));bl.topMargin=dp(4);root.addView(bottom,bl);
      Button recap=action("VOIR COMPTAGE",0xff24517a),clear=action("EFFACER TOUT",0xff454545);
      bottom.addView(recap,new LinearLayout.LayoutParams(0,-1,1));LinearLayout.LayoutParams cbl=new LinearLayout.LayoutParams(0,-1,1);cbl.leftMargin=dp(5);bottom.addView(clear,cbl);
      recap.setOnClickListener(v->showRecap());clear.setOnClickListener(v->confirmClear());refresh();
    } else {
      LinearLayout tabs=row();tabs.setBackground(bg(PANEL,9));
      Button a=tab("BILLETS",0),b=tab("PIÈCES",1);tabs.addView(a,new LinearLayout.LayoutParams(0,-1,1));tabs.addView(b,new LinearLayout.LayoutParams(0,-1,1));
      root.addView(tabs,new LinearLayout.LayoutParams(-1,dp(42)));
      portraitList=column();LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-1,0,1);pl.topMargin=dp(7);root.addView(portraitList,pl);
      total=text("TOTAL GÉNÉRAL   "+money(total()),19,BLUE,true);total.setGravity(Gravity.CENTER);total.setBackground(bg(0xff101d2b,9));
      LinearLayout.LayoutParams tl=new LinearLayout.LayoutParams(-1,dp(43));tl.topMargin=dp(6);tl.bottomMargin=dp(6);root.addView(total,tl);
      // The keypad expands to use all remaining height.
      LinearLayout keypad=makeKeypad();root.addView(keypad,new LinearLayout.LayoutParams(-1,0,1));
      LinearLayout bottom=row();LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-1,dp(39));bl.topMargin=dp(7);root.addView(bottom,bl);
      Button recap=action("VOIR COMPTAGE",0xff24517a),clear=action("EFFACER TOUT",0xff454545);
      bottom.addView(recap,new LinearLayout.LayoutParams(0,-1,1));LinearLayout.LayoutParams cbl=new LinearLayout.LayoutParams(0,-1,1);cbl.leftMargin=dp(6);bottom.addView(clear,cbl);
      recap.setOnClickListener(v->showRecap());clear.setOnClickListener(v->confirmClear());refresh();
    }
  }
  Button tab(String label,int which){Button b=action(label,tab==which?0xff263c55:PANEL);b.setOnClickListener(v->{commit();tab=which;selected=0;input="";save();refresh();});return b;}
  Button action(String s,int color){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(12);b.setTypeface(null,1);b.setAllCaps(false);b.setPadding(dp(4),0,dp(4),0);b.setBackground(bg(color,8));return b;}
  LinearLayout makeListPane(String heading,boolean notes){
    LinearLayout pane=column();pane.setBackground(bg(0xff0c0c0c,8));TextView h=text(heading,14,BLUE,true);h.setGravity(Gravity.CENTER);pane.addView(h,new LinearLayout.LayoutParams(-1,dp(25)));
    LinearLayout list=column();if(notes)notesList=list;else coinsList=list;pane.addView(list,new LinearLayout.LayoutParams(-1,0,1));
    return pane;
  }
  void buildRows(LinearLayout list,boolean notes){
    list.removeAllViews();String[] names=notes?bn:cn;int[] vals=notes?bv:cv;long[] qs=notes?nq:cq;
    for(int i=0;i<names.length;i++){
      final int ix=i;LinearLayout line=row();line.setPadding(dp(3),dp(2),dp(4),dp(2));line.setBackground(bg(isSelected(notes,i)?0xff1d2b3b:PANEL,7));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,0,1);lp.setMargins(dp(2),dp(1),dp(2),dp(1));list.addView(line,lp);
      ImageView icon=recapImage(notes,i,notes?67:42);line.addView(icon,new LinearLayout.LayoutParams(dp(notes?67:42),-1));
      TextView mult=text("×",18,Color.WHITE,true);mult.setGravity(Gravity.CENTER);line.addView(mult,new LinearLayout.LayoutParams(dp(19),-1));
      long q=qs[i];if(isSelected(notes,i)&&!input.isEmpty())try{q=Long.parseLong(input);}catch(Exception e){}
      TextView qty=text(""+q,16,Color.WHITE,true);qty.setGravity(Gravity.CENTER);qty.setBackground(bg(0xff292929,5));line.addView(qty,new LinearLayout.LayoutParams(0,-1,1));
      TextView amount=text(money(q*vals[i]),notes?13:12,BLUE,true);amount.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);line.addView(amount,new LinearLayout.LayoutParams(dp(notes?76:69),-1));
      line.setOnClickListener(v->{commit();tab=notes?0:1;selected=ix;input="";save();refresh();});
    }
  }
  boolean isSelected(boolean notes,int i){return (notes?tab==0:tab==1)&&selected==i;}
  class EuroIcon extends View{
    Paint p=new Paint(3);boolean bill;int color;String label;
    EuroIcon(Context c,boolean b,int col,String s){super(c);bill=b;color=col;label=s;}
    protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();p.setColor(color);if(bill){RectF r=new RectF(2, h*.22f,w-2,h*.78f);c.drawRoundRect(r,dp(4),dp(4),p);p.setColor(0x55ffffff);p.setStyle(Paint.Style.STROKE);c.drawRoundRect(r,dp(4),dp(4),p);c.drawOval(new RectF(w*.35f,h*.28f,w*.65f,h*.72f),p);p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(dp(12));c.drawText(label,w/2,h*.58f,p);}else{float r=Math.min(w*.42f,h*.40f);p.setColor(color);c.drawCircle(w/2,h/2,r,p);p.setColor(0xfff4df9b);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));c.drawCircle(w/2,h/2,r*.78f,p);p.setStyle(Paint.Style.FILL);p.setColor(0xff342a13);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(11));c.drawText(label,w/2,h/2+dp(4),p);}}
  }
  LinearLayout makeKeypad(){
    LinearLayout box=column();box.setPadding(dp(4),dp(3),dp(4),dp(3));box.setBackground(bg(0xff0d0d0d,8));
    entry=text("SAISIE : "+(input.isEmpty()?"0":input),14,BLUE,true);entry.setGravity(Gravity.CENTER);entry.setBackground(bg(PANEL,7));box.addView(entry,new LinearLayout.LayoutParams(-1,dp(31)));
    String[][] keys={{"7","8","9"},{"4","5","6"},{"1","2","3"},{"⌫","0","✓"}};
    for(String[] rr:keys){LinearLayout r=row();LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,0,1);rp.topMargin=dp(3);box.addView(r,rp);for(String k:rr){Button b=action(k,k.equals("✓")?GREEN:k.equals("⌫")?RED:PANEL);b.setTextSize(k.equals("✓")?20:17);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-1,1);bp.setMargins(dp(2),0,dp(2),0);r.addView(b,bp);b.setOnClickListener(v->key(k));}}
    return box;
  }
  void key(String k){if(k.equals("✓")){commit();int max=tab==0?4:8;if(selected<max-1)selected++;}else if(k.equals("⌫")){if(!input.isEmpty())input=input.substring(0,input.length()-1);}else if(input.length()<7)input=input.equals("0")?k:input+k;save();refresh();}
  void commit(){if(!input.isEmpty()){long q=0;try{q=Long.parseLong(input);}catch(Exception e){}if(tab==0)nq[selected]=q;else cq[selected]=q;input="";save();}}
  void refresh(){
    if(total!=null)total.setText("TOTAL GÉNÉRAL   "+money(total()));
    if(landscape){buildRows(notesList,true);buildRows(coinsList,false);}
    else if(portraitList!=null){portraitList.removeAllViews();LinearLayout p=makeListPane(tab==0?"BILLETS":"PIÈCES",tab==0);if(tab==0)notesList=(LinearLayout)p.getChildAt(1);else coinsList=(LinearLayout)p.getChildAt(1);portraitList.addView(p,new LinearLayout.LayoutParams(-1,-1));buildRows(tab==0?notesList:coinsList,tab==0);}
    if(entry!=null)entry.setText("SAISIE : "+(input.isEmpty()?"0":input)+"     "+(tab==0?bn[selected]:cn[selected]));
  }
  long total(){long t=0;for(int i=0;i<4;i++)t+=nq[i]*bv[i];for(int i=0;i<8;i++)t+=cq[i]*cv[i];if(!input.isEmpty())try{long q=Long.parseLong(input);t+=(q-(tab==0?nq[selected]:cq[selected]))*(tab==0?bv[selected]:cv[selected]);}catch(Exception e){}return t;}
  String money(long c){return String.format(Locale.FRANCE,"%,.2f €",c/100.0).replace('\u00a0',' ');}
  void save(){if(prefs==null)return;SharedPreferences.Editor e=prefs.edit().putInt("tab",tab).putInt("selected",selected).putString("input",input);for(int i=0;i<4;i++)e.putLong("n"+i,nq[i]);for(int i=0;i<8;i++)e.putLong("c"+i,cq[i]);e.apply();}
  void confirmClear(){new AlertDialog.Builder(this).setTitle("Effacer le comptage ?").setMessage("Toutes les quantités seront remises à zéro.").setNegativeButton("ANNULER",null).setPositiveButton("EFFACER",(d,w)->{nq=new long[4];cq=new long[8];input="";selected=0;save();refresh();}).show();}
  void showRecap(){
    commit();refresh();
    LinearLayout content=column();content.setPadding(dp(10),dp(10),dp(10),dp(10));content.setBackgroundColor(Color.BLACK);
    LinearLayout rows;
    if(landscape){
      rows=row();
      LinearLayout notes=recapColumn(true), coins=recapColumn(false);
      rows.addView(notes,new LinearLayout.LayoutParams(0,-1,1));
      LinearLayout.LayoutParams coinLp=new LinearLayout.LayoutParams(0,-1,1.35f);coinLp.leftMargin=dp(6);rows.addView(coins,coinLp);
      content.addView(rows,new LinearLayout.LayoutParams(-1,0,1));
    }else{
      rows=column();
      rows.addView(recapColumn(true),new LinearLayout.LayoutParams(-1,-2));
      rows.addView(recapColumn(false),new LinearLayout.LayoutParams(-1,-2));
      ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(rows);
      content.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    }
    TextView t=text(money(total()),22,BLUE,true);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(9),0,dp(4));
    content.addView(t,new LinearLayout.LayoutParams(-1,dp(45)));
    AlertDialog dialog=new AlertDialog.Builder(this).setView(content).create();
    Button close=action("FERMER",RED);
    LinearLayout.LayoutParams closeLp=new LinearLayout.LayoutParams(dp(160),dp(46));closeLp.gravity=Gravity.CENTER;closeLp.topMargin=dp(8);
    content.addView(close,closeLp);
    close.setOnClickListener(v->dialog.dismiss());
    dialog.show();
    android.view.Window window=dialog.getWindow();
    if(window!=null){
      android.util.DisplayMetrics dm=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getMetrics(dm);
      window.setBackgroundDrawableResource(android.R.color.transparent);
      window.setLayout((int)(dm.widthPixels*(landscape?.98f:.98f)),(int)(dm.heightPixels*(landscape?.98f:.95f)));
    }
  }
  LinearLayout recapColumn(boolean notes){
    LinearLayout col=column();String[] names=notes?bn:cn;int[] vals=notes?bv:cv;long[] qs=notes?nq:cq;
    TextView heading=text(notes?"BILLETS":"PIÈCES",landscape?11:13,BLUE,true);heading.setGravity(Gravity.CENTER);
    col.addView(heading,new LinearLayout.LayoutParams(-1,dp(landscape?20:26)));
    for(int i=0;i<names.length;i++){
      LinearLayout r=row();r.setPadding(dp(3),dp(1),dp(3),dp(1));r.setBackground(bg(PANEL,6));
      int rowHeight=landscape?(notes?34:25):(notes?48:44);
      LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(rowHeight));rp.setMargins(dp(1),dp(1),dp(1),dp(1));col.addView(r,rp);
      int imageWidth=landscape?(notes?48:30):(notes?70:48);
      ImageView image=recapImage(notes,i,imageWidth);
      r.addView(image,new LinearLayout.LayoutParams(dp(imageWidth),-1));
      TextView n=text(names[i],landscape?11:14,Color.WHITE,true);r.addView(n,new LinearLayout.LayoutParams(0,-2,1));
      TextView q=text("× "+qs[i],landscape?11:15,Color.WHITE,true);q.setGravity(Gravity.CENTER);r.addView(q,new LinearLayout.LayoutParams(dp(landscape?43:64),-2));
      TextView a=text(money(qs[i]*vals[i]),landscape?10:14,BLUE,true);a.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);r.addView(a,new LinearLayout.LayoutParams(dp(landscape?61:88),-2));
    }
    return col;
  }

}
