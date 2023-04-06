package com.tomuli.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tomuli.R;
import com.tomuli.utils.Common;
import com.tomuli.view.HollowTextView;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ListdDateAdapter extends RecyclerView.Adapter<ListdDateAdapter.ViewHolder> {

    private List<Integer> days;

    private String[] weekDays = { "日", "一", "二", "三", "四", "五", "六" };
    private Integer w;
    public ListdDateAdapter(List<Integer> days, Integer w) {
        // 27 日 - 28 一
        this.days = days;
        this.w = w;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.calendar_item,viewGroup,false);
        ViewHolder viewHolder = new ViewHolder(view);

        viewHolder.dateNumberBeforeUnselected.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Integer i = viewHolder.getAdapterPosition();
                viewGroup.getChildAt(i).findViewById(R.id.dateNumber_before_unselected).setVisibility(View.INVISIBLE);
                viewGroup.getChildAt(i).findViewById(R.id.dateNumber_before_selected).setVisibility(View.VISIBLE);
                viewGroup.getChildAt(w).findViewById(R.id.dateNumber_before_selected).setVisibility(View.INVISIBLE);
                viewGroup.getChildAt(w).findViewById(R.id.dateNumber_before_unselected).setVisibility(View.VISIBLE);
                w = i;
            }
        });



        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
        Integer day = days.get(i);
        viewHolder.weeks.setText(weekDays[i]);
        if (i == w) {
            viewHolder.dateNumberBeforeSelected.setText(String.valueOf(day));
            viewHolder.dateNumberBeforeUnselected.setText(String.valueOf(day));
            if (viewHolder.dateNumberBeforeSelected.getVisibility() == View.INVISIBLE) {
                viewHolder.dateNumberBeforeSelected.setVisibility(View.VISIBLE);
            }
        }else if (i > w) {
            viewHolder.dateNumberAfter.setText(String.valueOf(day));
            if (viewHolder.dateNumberAfter.getVisibility() == View.INVISIBLE) {
                viewHolder.dateNumberAfter.setVisibility(View.VISIBLE);
            }
        } else {
            viewHolder.dateNumberBeforeUnselected.setText(String.valueOf(day));
            viewHolder.dateNumberBeforeSelected.setText(String.valueOf(day));
            if (viewHolder.dateNumberBeforeUnselected.getVisibility() == View.INVISIBLE) {
                viewHolder.dateNumberBeforeUnselected.setVisibility(View.VISIBLE);
            }
        }

    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView weeks;
        TextView dateNumberBeforeUnselected;
        HollowTextView dateNumberBeforeSelected;
        TextView dateNumberAfter;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            dateNumberBeforeUnselected = itemView.findViewById(R.id.dateNumber_before_unselected);
            dateNumberBeforeSelected = itemView.findViewById(R.id.dateNumber_before_selected);
            dateNumberAfter = itemView.findViewById(R.id.dateNumber_after);
            weeks = itemView.findViewById(R.id.weeks);
        }
    }

    public int getSelectedItem() {
        return days.get(w);
    }
}