package com.tomuli.activities;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.widget.EditText;

@SuppressLint("AppCompatCustomView")
public class EditTextWithText extends EditText {
    private String leadText = null;
    public EditTextWithText(Context context) {
        super(context);
    }

    public EditTextWithText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Paint paint = new Paint();
        paint.setTextSize(56);//自定义字大小
        paint.setColor(Color.GRAY);//自定义字颜色
        canvas.drawText("  "+getLeadText(),2,getHeight()/2+20,paint);
        int paddingLeft = (int) paint.measureText(getLeadText());
        //设置距离光标距离左侧的距离
        setPadding(paddingLeft, getPaddingTop(), getPaddingRight(), getPaddingBottom());
        super.onDraw(canvas);
    }
    public void setLeadText(String s){
        leadText = s;
    }
    private String getLeadText(){
        return leadText;
    }
}
