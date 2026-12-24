package com.laki.keyboard.utils.adapters;

import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.laki.keyboard.models.HelpItem;
import com.laki.keyboard.ui.components.HelpItemUI;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.List;

public class HelpAdapter extends RecyclerView.Adapter<HelpAdapter.ViewHolder> {

    private final List<HelpItem> helpItems;
    private final int[] colors = {
        0xFF4285F4, // Blue
        0xFFEA4335, // Red
        0xFFFBBC05, // Yellow
        0xFF34A853, // Green
        0xFF673AB7, // Purple
        0xFF00BCD4, // Cyan
        0xFFFF6D00, // Orange
        0xFFF06292  // Pink
    };

    public HelpAdapter(List<HelpItem> helpItems) {
        this.helpItems = helpItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        HelpItemUI ui = HelpItemUI.build(parent.getContext());
        return new ViewHolder(ui);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HelpItem item = helpItems.get(position);
        int color = colors[position % colors.length];
        
        holder.ui.ivIcon.setIcon(item.getIcon());
        holder.ui.ivIcon.setIconColor(color);
        holder.ui.ivIcon.setBoxColor((color & 0x00FFFFFF) | 0x22000000);
        holder.ui.ivIcon.setCornerRadius(12);
        holder.ui.ivIcon.setIconPadding(12);

        holder.ui.tvTitle.setText(item.getTitle());
        holder.ui.tvDescription.setText(item.getDescription());
        holder.ui.tvShowcase.setText(item.getShowcase());

        // Handle Expand/Collapse
        holder.ui.root.setOnClickListener(v -> {
            boolean isExpanded = holder.ui.expandableLayout.getVisibility() == View.VISIBLE;
            holder.ui.expandableLayout.setVisibility(isExpanded ? View.GONE : View.VISIBLE);
            holder.ui.ivArrow.setIcon(isExpanded ? IconType.DOWN : IconType.UP);
        });
    }

    @Override
    public int getItemCount() {
        return helpItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final HelpItemUI ui;
        ViewHolder(HelpItemUI ui) {
            super(ui.root);
            this.ui = ui;
        }
    }
}
