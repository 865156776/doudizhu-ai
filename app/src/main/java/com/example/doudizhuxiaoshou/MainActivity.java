package com.example.doudizhuxiaoshou;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 本地手动分析界面；不读取或自动操作第三方游戏。 */
public class MainActivity extends Activity {
    private EditText handInput,targetInput;
    private TextView result;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24,28,24,28);root.setBackgroundColor(Color.rgb(242,246,250));scroll.addView(root);
        TextView title=new TextView(this);title.setText("斗地主助手");title.setTextSize(27);title.setTextColor(Color.rgb(25,45,70));root.addView(title);
        TextView intro=new TextView(this);intro.setText("本地规则分析测试版\n输入手牌和桌面目标牌，获取一条出牌建议。暂不自动识别游戏画面。");intro.setTextSize(15);intro.setTextColor(Color.DKGRAY);intro.setPadding(0,16,0,18);root.addView(intro);
        addLabel(root,"我的手牌（逗号或空格分隔）");
        handInput=new EditText(this);handInput.setSingleLine(false);handInput.setMinLines(2);handInput.setHint("例：3,3,4,5,6,7,8,9,10,J,Q,K,A,2");root.addView(handInput);
        addLabel(root,"桌面需要压过的牌（首出留空）");
        targetInput=new EditText(this);targetInput.setSingleLine(false);targetInput.setMinLines(2);targetInput.setHint("例：8 或 9,9");root.addView(targetInput);
        Button suggest=new Button(this);suggest.setText("分析并给出一条建议");root.addView(suggest);
        result=new TextView(this);result.setTextSize(17);result.setTextColor(Color.rgb(30,55,75));result.setPadding(0,20,0,20);root.addView(result);
        suggest.setOnClickListener(v->analyze());
        Button clear=new Button(this);clear.setText("清空输入");clear.setOnClickListener(v->{handInput.setText("");targetInput.setText("");result.setText("");});root.addView(clear);
        TextView note=new TextView(this);note.setText("牌点输入：3-10、J、Q、K、A、2、小王、大王。\n提示仅供参考：当前为启发式单步建议，不保证全局最优；请自行判断并操作游戏。");note.setTextSize(13);note.setTextColor(Color.GRAY);note.setPadding(0,18,0,0);root.addView(note);
        setContentView(scroll);
    }
    private void addLabel(LinearLayout root,String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(16);t.setTextColor(Color.DKGRAY);t.setPadding(0,12,0,6);root.addView(t);}
    private void analyze(){
        try{
            List<Integer> hand=parse(handInput.getText().toString());
            List<Integer> target=parse(targetInput.getText().toString());
            if(hand.isEmpty())throw new IllegalArgumentException("请先输入自己的手牌");
            DoudizhuEngine.Play targetType=target.isEmpty()?null:DoudizhuEngine.classify(target);
            if(targetType!=null&&!targetType.valid())throw new IllegalArgumentException("桌面目标牌型不合法");
            DoudizhuAI.Recommendation rec=DoudizhuAI.suggest(hand,target);
            if(rec.cards.isEmpty()){result.setText("分析结果：\n"+rec.reason);return;}
            result.setText("建议出牌： "+format(rec.cards)+"\n识别牌型： "+DoudizhuEngine.classify(rec.cards)+"\n理由： "+rec.reason);
        }catch(Exception e){result.setText("输入有误："+e.getMessage());}
    }
    private List<Integer> parse(String raw){
        List<Integer> out=new ArrayList<>();if(raw==null||raw.trim().isEmpty())return out;
        String[] parts=raw.trim().toUpperCase().replace("，",",").replace("、",",").replace(" "," , ").split("[,;；\\s]+");
        for(String p:parts){if(p.isEmpty())continue;int r;
            switch(p){case "J":r=11;break;case "Q":r=12;break;case "K":r=13;break;case "A":r=14;break;case "2":r=15;break;case "小王":case "X":case "SJ":r=16;break;case "大王":case "Y":case "BJ":r=17;break;default:r=Integer.parseInt(p);}
            if(r<3||r>17)throw new IllegalArgumentException("牌点超出范围："+p);out.add(r);
        }
        int[] n=new int[18];for(int r:out)if(++n[r]>(r>=16?1:4))throw new IllegalArgumentException("同点数牌超过牌堆数量："+pName(r));
        return out;
    }
    private String pName(int r){return r==16?"小王":r==17?"大王":String.valueOf(r);}
    private String format(List<Integer> cards){List<Integer>x=new ArrayList<>(cards);Collections.sort(x);StringBuilder b=new StringBuilder();for(int r:x){if(b.length()>0)b.append(" ");b.append(pName(r));}return b.toString();}
}
