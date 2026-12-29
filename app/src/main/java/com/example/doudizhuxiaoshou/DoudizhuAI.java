package com.example.doudizhuxiaoshou;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** 单步启发式建议器。覆盖常见基础牌型；不是完整博弈树求解器。 */
public final class DoudizhuAI {
    public static final class Recommendation {
        public final List<Integer> cards;
        public final String reason;
        Recommendation(List<Integer> c,String r){cards=Collections.unmodifiableList(new ArrayList<>(c));reason=r;}
    }
    private DoudizhuAI(){}
    public static Recommendation suggest(List<Integer> hand,List<Integer> target){
        if(hand==null||hand.isEmpty())return new Recommendation(Collections.emptyList(),"手牌为空");
        int[] n=new int[18];for(Integer r:hand){if(r==null||r<3||r>17)return new Recommendation(Collections.emptyList(),"手牌数据无效");n[r]++;}
        List<List<Integer>> candidates=new ArrayList<>();
        for(int r=3;r<=17;r++){
            if(n[r]>=1)add(candidates,r,1);
            if(n[r]>=2)add(candidates,r,2);
            if(n[r]>=3)add(candidates,r,3);
            if(r<=15&&n[r]==4)add(candidates,r,4);
        }
        if(n[16]>0&&n[17]>0){List<Integer>x=new ArrayList<>();x.add(16);x.add(17);candidates.add(x);}
        // 三带一、三带二。
        for(int r=3;r<=15;r++)if(n[r]>=3){
            for(int k=3;k<=17;k++)if(k!=r&&n[k]>=1){List<Integer>x=repeat(r,3);x.add(k);candidates.add(x);}
            for(int k=3;k<=15;k++)if(k!=r&&n[k]>=2){List<Integer>x=repeat(r,3);x.addAll(repeat(k,2));candidates.add(x);}
        }
        // 顺子、连对。
        for(int start=3;start<=10;start++)for(int end=start+4;end<=14;end++){
            List<Integer>x=new ArrayList<>();boolean ok=true;for(int r=start;r<=end;r++){if(n[r]<1){ok=false;break;}x.add(r);}if(ok)candidates.add(x);
        }
        for(int start=3;start<=12;start++)for(int end=start+2;end<=14;end++){
            List<Integer>x=new ArrayList<>();boolean ok=true;for(int r=start;r<=end;r++){if(n[r]<2){ok=false;break;}x.add(r);x.add(r);}if(ok)candidates.add(x);
        }
        candidates.removeIf(c->!DoudizhuEngine.classify(c).valid()||(target!=null&&!target.isEmpty()&&!DoudizhuEngine.canBeat(c,target)));
        if(candidates.isEmpty())return new Recommendation(Collections.emptyList(),"没有找到可出的合法候选");
        candidates.sort(Comparator.comparingInt((List<Integer> c)->score(c,hand)).thenComparingInt(List::size));
        List<Integer> best=candidates.get(0);
        return new Recommendation(best,target==null||target.isEmpty()?"优先拆牌成本较低的组合，并尽量减少手牌":"选择能够压过当前牌型且点数成本较低的组合");
    }
    private static int score(List<Integer> c,List<Integer> hand){
        DoudizhuEngine.Play p=DoudizhuEngine.classify(c);
        int score=p.mainRank*8+c.size()*3;
        if(p.type==DoudizhuEngine.Type.BOMB)score+=600;
        if(p.type==DoudizhuEngine.Type.ROCKET)score+=1200;
        if(c.size()==hand.size())score-=500;
        int[] counts=new int[18];for(int r:hand)counts[r]++;
        for(int r:c)if(counts[r]==4&&c.size()<4)score+=40;
        return score;
    }
    private static void add(List<List<Integer>> out,int rank,int count){out.add(repeat(rank,count));}
    private static List<Integer> repeat(int r,int n){List<Integer>x=new ArrayList<>();for(int i=0;i<n;i++)x.add(r);return x;}
}
