package com.amjad.recoverchat.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.model.MonitoredApp;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

public class MonitoredAppAdapter extends RecyclerView.Adapter<MonitoredAppAdapter.ViewHolder> {

    public interface OnToggleListener {
        void onToggle(MonitoredApp app, boolean isEnabled);
    }

    public interface OnRemoveListener {
        void onRemove(MonitoredApp app, int position);
    }

    private final List<MonitoredApp> appList;
    private final Context context;
    private OnToggleListener toggleListener;
    private OnRemoveListener removeListener;

    public MonitoredAppAdapter(Context context, List<MonitoredApp> appList) {
        this.context = context;
        this.appList = appList;
    }

    public void setOnToggleListener(OnToggleListener l) { this.toggleListener = l; }
    public void setOnRemoveListener(OnRemoveListener l) { this.removeListener = l; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_monitored_app, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MonitoredApp app = appList.get(position);

        holder.tvAppName.setText(app.getAppName());
        holder.tvPackageName.setText(app.getPackageName());
        holder.switchEnabled.setChecked(app.isEnabled());

        try {
            Drawable icon = context.getPackageManager()
                    .getApplicationIcon(app.getPackageName());
            holder.imgAppIcon.setImageDrawable(icon);
        } catch (PackageManager.NameNotFoundException e) {
            holder.imgAppIcon.setImageResource(R.drawable.ic_default_avatar);
        }

        holder.switchEnabled.setOnCheckedChangeListener((btn, isChecked) -> {
            app.setEnabled(isChecked);
            if (toggleListener != null) toggleListener.onToggle(app, isChecked);
            holder.tvStatus.setText(isChecked ? "Monitoring active" : "Paused");
            holder.tvStatus.setTextColor(isChecked ? 0xFF4CAF50 : 0xFF9E9E9E);
        });

        holder.tvStatus.setText(app.isEnabled() ? "Monitoring active" : "Paused");
        holder.tvStatus.setTextColor(app.isEnabled() ? 0xFF4CAF50 : 0xFF9E9E9E);

        holder.itemView.setOnLongClickListener(v -> {
            if (removeListener != null) removeListener.onRemove(app, position);
            return true;
        });
    }
    public void removeItem(int position) {
        appList.remove(position);
        notifyItemRemoved(position);
    }
    public void addItem(MonitoredApp app) {
        appList.add(app);
        notifyItemInserted(appList.size() - 1);
    }
    @Override
    public int getItemCount() { return appList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAppIcon;
        TextView tvAppName, tvPackageName, tvStatus;
        SwitchMaterial switchEnabled;

        ViewHolder(View itemView) {
            super(itemView);
            imgAppIcon = itemView.findViewById(R.id.imgAppIcon);
            tvAppName = itemView.findViewById(R.id.tvAppName);
            tvPackageName = itemView.findViewById(R.id.tvPackageName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            switchEnabled = itemView.findViewById(R.id.switchEnabled);
        }
    }
}