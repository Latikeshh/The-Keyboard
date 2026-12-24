package com.laki.keyboard.utils.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;

import com.laki.keyboard.utils.Method;

public class ColorAdapter extends BaseAdapter {

    private final Context context;
    private final int[] colors;
    private int selectedColor;
    private final OnColorSelectedListener listener;

    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    public ColorAdapter(Context context, int[] colors, int selectedColor, OnColorSelectedListener listener) {
        this.context = context;
        this.colors = colors;
        this.selectedColor = selectedColor;
        this.listener = listener;
    }

    public void setSelectedColor(int selectedColor) {
        this.selectedColor = selectedColor;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return colors == null ? 0 : colors.length;
    }

    @Override
    public Object getItem(int position) {
        return colors[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = new View(context);
        int color = colors[position];

        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        
        if (color == selectedColor) {
            gd.setStroke(Method.dpToPx(context, 3), Color.WHITE);
        }
        
        view.setBackground(gd);

        int size = Method.dpToPx(context, 40);
        view.setLayoutParams(new GridView.LayoutParams(size, size));

        view.setOnClickListener(v -> {
            selectedColor = color;
            notifyDataSetChanged();
            if (listener != null) {
                listener.onColorSelected(color);
            }
        });

        return view;
    }
}
