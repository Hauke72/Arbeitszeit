package de.lokal.arbeitszeit;
public class PauseRulesTest {
 public static void main(String[] args){int[][] cases={{359,0,0,359},{360,0,0,360},{361,0,0,360},{375,0,0,360},{389,0,0,360},{390,0,0,360},{391,0,0,361},{522,0,0,492},{677,0,0,647},{750,0,0,720},{751,0,0,720},{765,0,0,720},{780,0,0,720},{781,0,0,721},{677,15,0,647},{677,30,0,647},{677,60,0,617},{647,0,30,647},{662,0,15,647},{647,15,15,632}};for(int[] c:cases){long n=PauseRules.net(c[0]*60000L,c[1]*60000L,c[2]*60000L);if(n!=c[3]*60000L)throw new AssertionError(java.util.Arrays.toString(c)+" got "+n/60000);}System.out.println(cases.length+" tests passed");}
}
