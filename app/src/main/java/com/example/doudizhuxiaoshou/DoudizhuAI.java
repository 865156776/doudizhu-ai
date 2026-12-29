package com.example.doudizhuxiaoshou;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** 轻量级单步出牌建议器；当前版本是启发式，不等同于全局博弈最优。 */
public final class DoudizhuAI {
    public static final class Recommendation {
        public final List<Integer> cards;
        public final String reason;
        Recommendation(List<Integer> c,String r){cards=Collections.unmodifiableList(new ArrayList<>(c));reason=r;}
    }
    private DoudizhuAI(){}
    public static Recommendation suggest(List<Integer> hand,List<Integer> target){
        if(hand==null||hand.isEmpty())return new Recommendation(Collections.emptyList(),"手牌为空");
        List<List<Integer>> candidates=new ArrayList<>();
        for(int r:hand)candidates.add(Collections.singletonList(r));
        int[] counts=new int[18];for(int r:hand)counts[r]++;
        for(int r=3;r<=17;r++)if(counts[r]>=2)candidates.add(repeat(r,2));
        for(int r=3;r<=17;r++)if(counts[r]>=3)candidates.add(repeat(r,3));
        for(int r=3;r<=15;r++)if(counts[r]==4)candidates.add(repeat(r,4));
        if(counts[16]>0&&counts[17]>0){List<Integer>x=new ArrayList<>();x.add(16);x.add(17);candidates.add(x);}
        candidates.removeIf(c->!DoudizhuEngine.classify(c).valid()|| (target!=null&&!target.isEmpty()&&!DoudizhuEngine.canBeat(c,target)));
        if(candidates.isEmpty())return new Recommendation(Collections.emptyList(),"没有找到可压过当前牌型的候选");
        candidates.sort(Comparator.comparingInt((List<Integer> c)->score(c,hand)).thenComparingInt(List::size));
        List<Integer> best=candidates.get(0);
        return new Recommendation(best,target==null||target.isEmpty()?"优先保留高价值组合，选择较低点数出牌":"选择能压过上家的低成本牌型");
    }
    private static int score(List<Integer> c,List<Integer> hand){
        DoudizhuEngine.Play p=DoudizhuEngine.classify(c);int score=p.mainRank*10;
        if(p.type==DoudizhuEngine.Type.BOMB)score+=500;
        if(p.type==DoudizhuEngine.Type.ROCKET)score+=1000;
        if(c.size()==hand.size())score-=100;
        return score;
    }
    private static List<Integer> repeat(int r,int n){List<Integer>x=new ArrayList<>();for(int i=0;i<n;i++)x.add(r);return x;}
}
