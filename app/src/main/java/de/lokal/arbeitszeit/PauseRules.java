package de.lokal.arbeitszeit;
final class PauseRules {
 static final long MIN=60000L;
 static long required(long presence){long result=0;for(long threshold=360*MIN;threshold<presence;threshold+=390*MIN)result+=Math.min(30*MIN,presence-threshold);return result;}
 static long net(long gross,long actualPause,long gaps){long extra=Math.max(0,required(gross+gaps)-actualPause-gaps);return Math.max(0,gross-actualPause-extra);}
}
