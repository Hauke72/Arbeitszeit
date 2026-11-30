package de.lokal.arbeitszeit;
import android.app.*;import android.appwidget.*;import android.content.*;import android.widget.*;import java.text.*;import java.util.*;
public class ClockWidget extends AppWidgetProvider {
 static final String START="de.lokal.arbeitszeit.START", STOP="de.lokal.arbeitszeit.STOP";
 static PendingIntent action(Context c,String a,int code){return PendingIntent.getBroadcast(c,code,new Intent(c,ClockWidget.class).setAction(a),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);Store.Entry e;try(Store s=new Store(c)){e=s.running();}for(int id:m.getAppWidgetIds(new ComponentName(c,ClockWidget.class))){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);v.setTextViewText(R.id.status,e==null?"Keine laufende Arbeitszeit":"Seit "+new SimpleDateFormat("dd.MM. HH:mm",Locale.GERMANY).format(new Date(e.a)));v.setTextColor(R.id.start,0xff2f4f4f);v.setTextColor(R.id.stop,0xff733e3e);v.setOnClickPendingIntent(R.id.start,action(c,START,1));v.setOnClickPendingIntent(R.id.stop,action(c,STOP,2));v.setOnClickPendingIntent(R.id.status,PendingIntent.getActivity(c,3,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));m.updateAppWidget(id,v);}}
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){refresh(c);}
 public void onReceive(Context c,Intent i){super.onReceive(c,i);if(START.equals(i.getAction())||STOP.equals(i.getAction())){try(Store s=new Store(c)){Toast.makeText(c,s.stamp(START.equals(i.getAction())),Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(c,"Speichern fehlgeschlagen",Toast.LENGTH_LONG).show();}refresh(c);}}
}
