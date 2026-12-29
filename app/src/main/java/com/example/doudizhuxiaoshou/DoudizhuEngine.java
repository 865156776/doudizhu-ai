package com.example.doudizhuxiaoshou;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 斗地主规则引擎。点数：3..14，2=15，小王=16，大王=17。 */
public final class DoudizhuEngine {
    private DoudizhuEngine() {}
    public enum Type { INVALID, SINGLE, PAIR, TRIPLE, TRIPLE_SINGLE, TRIPLE_PAIR, STRAIGHT, PAIR_STRAIGHT, AIRPLANE, AIRPLANE_SINGLE, AIRPLANE_PAIR, FOUR_TWO_SINGLE, FOUR_TWO_PAIR, BOMB, ROCKET }
    public static final class Play {
        public final Type type;
        public final int mainRank, length, cardCount;
        Play(Type t,int r,int l,int c){type=t;mainRank=r;length=l;cardCount=c;}
        public boolean valid(){return type!=Type.INVALID;}
        @Override public String toString(){return type+"(主牌="+mainRank+",长度="+length+",张数="+cardCount+")";}
    }
    public static List<Integer> newDeck(){
        List<Integer>d=new ArrayList<>(54);
        for(int r=3;r<=15;r++)for(int s=0;s<4;s++)d.add(r);
        d.add(16);d.add(17);return d;
    }
    public static void shuffle(List<Integer> deck){Collections.shuffle(deck);}
    public static Play classify(List<Integer> cards){
        if(cards==null||cards.isEmpty())return invalid();
        int[] n=new int[18];
        for(Integer value:cards){if(value==null||value<3||value>17)return invalid();int r=value;n[r]++;if(n[r]>(r>=16?1:4))return invalid();}
        int size=cards.size(),distinct=0,singles=0,pairs=0,triples=0,fours=0,last=0;
        for(int r=3;r<=17;r++)if(n[r]>0){distinct++;last=r;if(n[r]==1)singles++;else if(n[r]==2)pairs++;else if(n[r]==3)triples++;else if(n[r]==4)fours++;else return invalid();}
        if(size==1)return play(Type.SINGLE,last,1,size);
        if(size==2){if(distinct==1)return play(Type.PAIR,last,1,size);if(n[16]==1&&n[17]==1)return play(Type.ROCKET,17,1,size);}
        if(size==3&&triples==1)return play(Type.TRIPLE,find(n,3),1,size);
        if(size==4){if(fours==1)return play(Type.BOMB,find(n,4),1,size);if(triples==1&&singles==1)return play(Type.TRIPLE_SINGLE,find(n,3),1,size);}
        if(size==5&&triples==1&&pairs==1)return play(Type.TRIPLE_PAIR,find(n,3),1,size);
        if(distinct==size&&size>=5&&consecutive(n,1))return play(Type.STRAIGHT,highest(n),size,size);
        if(size>=6&&size%2==0&&pairs==distinct&&distinct==size/2&&consecutive(n,2))return play(Type.PAIR_STRAIGHT,highest(n),distinct,size);
        // 飞机主体必须为连续三张，且不包含2和王。
        for(int len=2;len<=size/3;len++){
            int core=findTripleRun(n,len);
            if(core>0){
                int remain=size-len*3, outside=0, pairOutside=0;
                boolean bad=false;
                for(int r=3;r<=17;r++){
                    int c=n[r];if(r>=core&&r<core+len)c-=3;
                    if(c<0){bad=true;break;}
                    outside+=c;
                    if(c==2)pairOutside++;
                    if(c>2){bad=true;break;}
                }
                if(!bad&&remain==len&&outside==len)return play(Type.AIRPLANE_SINGLE,core,len,size);
                if(!bad&&remain==len*2&&outside==len*2&&pairOutside==len)return play(Type.AIRPLANE_PAIR,core,len,size);
                if(!bad&&remain==0)return play(Type.AIRPLANE,core,len,size);
            }
        }
        if(size==6&&fours==1&&singles==2)return play(Type.FOUR_TWO_SINGLE,find(n,4),1,size);
        if(size==8&&fours==1&&pairs==2)return play(Type.FOUR_TWO_PAIR,find(n,4),1,size);
        return invalid();
    }
    public static boolean canBeat(List<Integer> candidate,List<Integer> target){
        Play a=classify(candidate),b=classify(target);
        if(!a.valid()||!b.valid())return false;
        if(a.type==Type.ROCKET)return b.type!=Type.ROCKET;
        if(b.type==Type.ROCKET)return false;
        if(a.type==Type.BOMB&&b.type!=Type.BOMB)return true;
        if(b.type==Type.BOMB&&a.type!=Type.BOMB)return false;
        return a.type==b.type&&a.cardCount==b.cardCount&&a.length==b.length&&a.mainRank>b.mainRank;
    }
    private static int find(int[]n,int count){for(int r=3;r<=15;r++)if(n[r]==count)return r;return 0;}
    private static int findTripleRun(int[]n,int len){
        for(int start=3;start<=14-len+1;start++){boolean ok=true;for(int r=start;r<start+len;r++)if(n[r]<3){ok=false;break;}if(ok)return start;}return 0;
    }
    private static boolean consecutive(int[]n,int count){
        int lo=18,hi=0,total=0;
        for(int r=3;r<=17;r++)if(n[r]>0){if(n[r]!=count)return false;lo=Math.min(lo,r);hi=Math.max(hi,r);total++;}
        return total>0&&hi-lo+1==total&&hi<=14;
    }
    private static int highest(int[]n){for(int r=17;r>=3;r--)if(n[r]>0)return r;return 0;}
    private static Play play(Type t,int r,int l,int c){return new Play(t,r,l,c);}
    private static Play invalid(){return play(Type.INVALID,0,0,0);}
}
