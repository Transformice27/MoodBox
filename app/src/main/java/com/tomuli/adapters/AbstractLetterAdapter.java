package com.tomuli.adapters;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tomuli.activities.ImageDetailActivity;
import com.tomuli.models.LettersBean;

public abstract class AbstractLetterAdapter<VH extends RecyclerView.ViewHolder>
        extends RecyclerView.Adapter<VH> {

    protected LettersBean allLetter;
    protected Context mContext;
    protected int imageSize;
    protected boolean isForceOriginal;

    @Override
    public int getItemCount() {
        return allLetter.getPage_count();
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(mContext, ImageDetailActivity.class);
            intent.putExtra("letter", allLetter);
            intent.putExtra("dataType", "二级详情");
            intent.putExtra("index", position);
            mContext.startActivity(intent);
        });
    }
}
