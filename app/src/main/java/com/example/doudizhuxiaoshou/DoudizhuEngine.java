package com.example.doudizhuxiaoshou;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 斗地主基础规则模型。rank: 3..15(2), 16小王, 17大王。 */
public final class DoudizhuEngine {
    private DoudizhuEngine() {}
    public enum Type { INVALID, SINGLE, PAIR, TRIPLE, TRIPLE_SINGLE, TRIPLE_PAIR, STRAIGHT, PAIR_STRAIGHT, AIRPLANE, FOUR_TWO_SINGLE, FOUR_TWO_PAIR, BOMB, ROCKET }
    public static final class Play {
        public final Type type; public final int mainRank; public final int length; public final int cardCount;
        Play(Type t, int r, int l, int c) { type=t; mainRank=r; length=l; cardCount=c; }
        public boolean valid() { return type != Type.INVALID; }
    }
    public static List<Integer> newDeck() {
        List<Integer> d = new ArrayList<>(54);
        for (int r=3;r<=15;r++) for(int s=0;s<4;s++) d.add(r);
        d.add(16); d.add(17); return d;
    }
    public static void shuffle(List<Integer> deck) { Collections.shuffle(deck); }
    public static Play classify(List<Integer> cards) {
        if (cards == null || cards.isEmpty()) return invalid();
        int[] n = new int[18]; for (int r: cards) { if(r<3||r>17) return invalid(); n[r]++; if(n[r]>(r>=16?1:4))return invalid(); }
        int size=cards.size(), distinct=0, single=0, pair=0, triple=0, four=0, rank=0;
        for(int r=3;r<=17;r++) if(n[r]>0){distinct++;rank=r; if(n[r]==1)single++; else if(n[r]==2)pair++; else if(n[r]==3)triple++; else if(n[r]==4)four++; else return invalid();}
        if(size==1)return play(Type.SINGLE,rank,1,size);
        if(size==2){if(distinct==1)return play(Type.PAIR,rank,1,size);if(n[16]==1&&n[17]==1)return play(Type.ROCKET,17,1,size);}
        if(size==3&&triple==1)return play(Type.TRIPLE,rank,1,size);
        if(size==4){if(four==1)return play(Type.BOMB,rank,1,size);if(triple==1&&single==1)return play(Type.TRIPLE_SINGLE,rank,1,size);}
        if(size==5&&triple==1&&pair==1)return play(Type.TRIPLE_PAIR,rank,1,size);
        if(size==6&&four==1&&single==2)return play(Type.FOUR_TWO_SINGLE,rank,1,size);
        if(size==8&&four==1&&pair==2)return play(Type.FOUR_TWO_PAIR,rank,1,size);
        if(distinct==size&&size>=5&&straightRanks(n,size))return play(Type.STRAIGHT,rank,size,size);
        if(size>=6&&size%2==0&&pair==distinct&&distinct==size/2&&consecutive(n,2))return play(Type.PAIR_STRAIGHT,rank,distinct,size);
        return invalid();
    }
    /** 判断 candidate 是否能压过 target。 */
    public static boolean canBeat(List<Integer> candidate,List<Integer> target) {
        Play a=classify(candidate), b=classify(target);
        if(!a.valid()||!b.valid())return false;
        if(a.type==Type.ROCKET)return b.type!=Type.ROCKET;
        if(b.type==Type.ROCKET)return false;
        if(a.type==Type.BOMB&&b.type!=Type.BOMB)return true;
        if(b.type==Type.BOMB&&a.type!=Type.BOMB)return false;
        return a.type==b.type&&a.cardCount==b.cardCount&&a.length==b.length&&a.mainRank>b.mainRank;
    }
    private static boolean straightRanks(int[] n,int size){return consecutive(n,1)&&highestPresent(n)<=14;}
    private static boolean consecutive(int[] n,int count){int lo=18,hi=0,total=0;for(int r=3;r<=17;r++)if(n[r]>0){if(n[r]!=count)return false;lo=Math.min(lo,r);hi=Math.max(hi,r);total++;}return total>0&&hi-lo+1==total&&hi<=14;}
    private static int highestPresent(int[] n){for(int r=17;r>=3;r--)if(n[r]>0)return r;return 0;}
    private static Play play(Type t,int r,int l,int c){return new Play(t,r,l,c);}
    private static Play invalid(){return new Play(Type.INVALID,0,0,0);}
}
