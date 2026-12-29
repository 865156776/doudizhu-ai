package com.example.doudizhuxiaoshou;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

/** 本地牌局状态。所有牌以点数表示；同点数的四张牌视为四张不同实体。 */
public final class CardTracker {
    public enum Player { ME, LEFT, RIGHT }
    public static final class Event {
        public final Player player;
        public final List<Integer> cards;
        public final boolean pass;
        public final long time;
        Event(Player p,List<Integer> c,boolean pass){this.player=p;this.cards=Collections.unmodifiableList(new ArrayList<>(c));this.pass=pass;this.time=System.currentTimeMillis();}
    }
    private final List<Event> events=new ArrayList<>();
    private final EnumMap<Player,Integer> handSizes=new EnumMap<>(Player.class);
    private final List<Integer> myHand=new ArrayList<>();
    private final List<Integer> played=new ArrayList<>();
    private final List<Integer> bottom=new ArrayList<>();
    private Player current=Player.ME, lastNonPass=null, landlord=null;
    private List<Integer> lastPlay=Collections.emptyList();
    private boolean started=false;

    public synchronized void startGame(Player first,Player landlordPlayer,List<Integer> bottomCards,List<Integer> ownCards){
        if(first==null||landlordPlayer==null)throw new IllegalArgumentException("玩家不能为空");
        validateCards(bottomCards); validateCards(ownCards);
        if(bottomCards.size()!=3)throw new IllegalArgumentException("底牌必须为3张");
        if(ownCards.size()!=(landlordPlayer==Player.ME?20:17))throw new IllegalArgumentException("自己的初始手牌数量不正确");
        events.clear();played.clear();bottom.clear();myHand.clear();
        bottom.addAll(bottomCards);myHand.addAll(ownCards);
        handSizes.put(Player.ME,ownCards.size());
        handSizes.put(Player.LEFT,landlordPlayer==Player.LEFT?20:17);
        handSizes.put(Player.RIGHT,landlordPlayer==Player.RIGHT?20:17);
        if(landlordPlayer==Player.ME) handSizes.put(Player.ME,20);
        landlord=landlordPlayer;current=first;lastNonPass=null;lastPlay=Collections.emptyList();started=true;
    }
    public synchronized void recordPlay(Player player,List<Integer> cards){
        requireStarted(); if(player!=current)throw new IllegalStateException("不是该玩家的出牌回合");
        validateCards(cards); if(cards.isEmpty())throw new IllegalArgumentException("出牌不能为空");
        DoudizhuEngine.Play p=DoudizhuEngine.classify(cards);
        if(!p.valid())throw new IllegalArgumentException("无法识别的牌型");
        if(!lastPlay.isEmpty()&&!DoudizhuEngine.canBeat(cards,lastPlay))throw new IllegalArgumentException("这手牌不能压过上家");
        if(player==Player.ME&&!removeOwnCards(cards))throw new IllegalArgumentException("自己的手牌中没有这些牌");
        handSizes.put(player,handSizes.get(player)-cards.size());
        played.addAll(cards);Event e=new Event(player,cards,false);events.add(e);
        lastPlay=new ArrayList<>(cards);lastNonPass=player;current=next(player);
    }
    public synchronized void recordPass(Player player){
        requireStarted();if(player!=current)throw new IllegalStateException("不是该玩家的回合");
        events.add(new Event(player,Collections.emptyList(),true));current=next(player);
        if(lastNonPass!=null&&player==next(next(lastNonPass))){lastPlay=Collections.emptyList();lastNonPass=null;}
    }
    private boolean removeOwnCards(List<Integer> cards){
        List<Integer> copy=new ArrayList<>(myHand);
        for(int c:cards)if(!copy.remove((Integer)c))return false;
        myHand.clear();myHand.addAll(copy);return true;
    }
    private static Player next(Player p){return p==Player.ME?Player.LEFT:p==Player.LEFT?Player.RIGHT:Player.ME;}
    private static void validateCards(List<Integer> cards){if(cards==null)throw new IllegalArgumentException("牌列表不能为空");int[] n=new int[18];for(int r:cards){if(r<3||r>17)throw new IllegalArgumentException("牌点数超出范围");if(++n[r]> (r>=16?1:4))throw new IllegalArgumentException("同点数牌数量超出牌堆");}}
    private void requireStarted(){if(!started)throw new IllegalStateException("请先开始新牌局");}
    public synchronized List<Integer> getMyHand(){return Collections.unmodifiableList(new ArrayList<>(myHand));}
    public synchronized List<Integer> getPlayed(){return Collections.unmodifiableList(new ArrayList<>(played));}
    public synchronized List<Event> getEvents(){return Collections.unmodifiableList(new ArrayList<>(events));}
    public synchronized int getHandSize(Player p){return handSizes.get(p);}
    public synchronized Player getCurrentPlayer(){return current;}
    public synchronized Player getLandlord(){return landlord;}
    public synchronized List<Integer> getBottom(){return Collections.unmodifiableList(new ArrayList<>(bottom));}
}
