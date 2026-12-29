package com.example.doudizhuxiaoshou;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** 基于未知牌池随机分配的近似概率估计，不会声称还原对手真实手牌。 */
public final class OpponentAnalyzer {
    public static final class Result {
        public final double hasAnyBomb, hasRocket, hasRankTwo;
        public final int samples;
        Result(int n,int b,int r,int twos){samples=n;hasAnyBomb=b/(double)n;hasRocket=r/(double)n;hasRankTwo=twos/(double)n;}
    }
    private OpponentAnalyzer(){}
    public static Result estimate(List<Integer> ownHand,List<Integer> played,int leftCount,int rightCount,int samples,long seed){
        if(samples<1||leftCount<0||rightCount<0||leftCount+rightCount>54)throw new IllegalArgumentException("参数不合法");
        int[] seen=new int[18]; count(seen,ownHand);count(seen,played);
        List<Integer> pool=new ArrayList<>();
        for(int rank=3;rank<=17;rank++){
            int total=rank>=16?1:4;
            for(int i=seen[rank];i<total;i++)pool.add(rank);
            if(seen[rank]>total)throw new IllegalArgumentException("已知牌数量超过牌堆");
        }
        if(pool.size()<leftCount+rightCount)throw new IllegalArgumentException("未知牌不足以分配给对手");
        Random random=new Random(seed);int bombs=0,rockets=0,twos=0;
        for(int s=0;s<samples;s++){
            Collections.shuffle(pool,random);
            int[] a=new int[18],b=new int[18];
            for(int i=0;i<leftCount;i++)a[pool.get(i)]++;
            for(int i=leftCount;i<leftCount+rightCount;i++)b[pool.get(i)]++;
            if(hasBomb(a)||hasBomb(b))bombs++;
            if((a[16]>0&&a[17]>0)||(b[16]>0&&b[17]>0))rockets++;
            if(a[15]>0||b[15]>0)twos++;
        }
        return new Result(samples,bombs,rockets,twos);
    }
    private static void count(int[] seen,List<Integer> cards){if(cards==null)return;for(int r:cards){if(r<3||r>17)throw new IllegalArgumentException("牌点数超出范围");seen[r]++;}}
    private static boolean hasBomb(int[] n){for(int r=3;r<=15;r++)if(n[r]==4)return true;return false;}
}
