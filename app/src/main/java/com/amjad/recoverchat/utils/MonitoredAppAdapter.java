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

public class MonitoredAppAdapter
        extends RecyclerView.Adapter<MonitoredAppAdapter.ViewHolder> {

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

    public void setOnToggleListener(OnToggleListener listener) {
        this.toggleListener = listener;
    }

    public void setOnRemoveListener(OnRemoveListener listener) {
        this.removeListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_monitored_app, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        // Check position
        if (position < 0 || position >= appList.size()) {
            return;
        }

        MonitoredApp app = appList.get(position);

        // Check app object
        if (app == null) {
            holder.tvAppName.setText("Unknown App");
            holder.tvPackageName.setText("Unknown Package");
            holder.tvStatus.setText("Paused");
            holder.switchEnabled.setChecked(false);
            holder.imgAppIcon.setImageResource(
                    R.drawable.ic_default_avatar
            );
            return;
        }

        // Get app information safely
        String appName = app.getAppName();
        String packageName = app.getPackageName();

        // App name
        if (appName == null || appName.trim().isEmpty()) {
            holder.tvAppName.setText("Unknown App");
        } else {
            holder.tvAppName.setText(appName);
        }

        // Package name
        if (packageName == null || packageName.trim().isEmpty()) {
            holder.tvPackageName.setText("Unknown Package");
        } else {
            holder.tvPackageName.setText(packageName);
        }

        // Set switch
        holder.switchEnabled.setOnCheckedChangeListener(null);
        holder.switchEnabled.setChecked(app.isEnabled());

        // App icon
        if (packageName != null && !packageName.trim().isEmpty()) {

            try {

                PackageManager packageManager =
                        context.getPackageManager();

                Drawable icon = packageManager
                        .getApplicationIcon(packageName);

                if (icon != null) {
                    holder.imgAppIcon.setImageDrawable(icon);
                } else {
                    holder.imgAppIcon.setImageResource(
                            R.drawable.ic_default_avatar
                    );
                }

            } catch (PackageManager.NameNotFoundException e) {

                holder.imgAppIcon.setImageResource(
                        R.drawable.ic_default_avatar
                );

            } catch (Exception e) {

                holder.imgAppIcon.setImageResource(
                        R.drawable.ic_default_avatar
                );
            }

        } else {

            holder.imgAppIcon.setImageResource(
                    R.drawable.ic_default_avatar
            );
        }

        // Status
        updateStatus(holder, app.isEnabled());

        // Switch listener
        holder.switchEnabled.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    if (app == null) {
                        return;
                    }

                    app.setEnabled(isChecked);

                    if (toggleListener != null) {
                        toggleListener.onToggle(
                                app,
                                isChecked
                        );
                    }

                    updateStatus(
                            holder,
                            isChecked
                    );
                }
        );

        // Long press remove
        holder.itemView.setOnLongClickListener(v -> {

            int currentPosition = holder.getAdapterPosition();

            if (currentPosition == RecyclerView.NO_POSITION) {
                return true;
            }

            if (removeListener != null) {
                removeListener.onRemove(app, currentPosition);
            }

            return true;
        });
    }

    /**
     * Update monitoring status
     */
    private void updateStatus(
            ViewHolder holder,
            boolean enabled) {

        if (enabled) {

            holder.tvStatus.setText(
                    "Monitoring active"
            );

            holder.tvStatus.setTextColor(
                    0xFF4CAF50
            );

        } else {

            holder.tvStatus.setText(
                    "Paused"
            );

            holder.tvStatus.setTextColor(
                    0xFF9E9E9E
            );
        }
    }

    /**
     * Remove item
     */
    public void removeItem(int position) {

        if (position < 0 || position >= appList.size()) {
            return;
        }

        appList.remove(position);

        notifyItemRemoved(position);
    }

    /**
     * Add item
     */
    public void addItem(MonitoredApp app) {

        if (app == null) {
            return;
        }

        appList.add(app);

        notifyItemInserted(
                appList.size() - 1
        );
    }

    @Override
    public int getItemCount() {

        if (appList == null) {
            return 0;
        }

        return appList.size();
    }

    /**
     * ViewHolder
     */
    static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imgAppIcon;

        TextView tvAppName;
        TextView tvPackageName;
        TextView tvStatus;

        SwitchMaterial switchEnabled;

        ViewHolder(View itemView) {
            super(itemView);

            imgAppIcon =
                    itemView.findViewById(
                            R.id.imgAppIcon
                    );

            tvAppName =
                    itemView.findViewById(
                            R.id.tvAppName
                    );

            tvPackageName =
                    itemView.findViewById(
                            R.id.tvPackageName
                    );

            tvStatus =
                    itemView.findViewById(
                            R.id.tvStatus
                    );

            switchEnabled =
                    itemView.findViewById(
                            R.id.switchEnabled
                    );
        }
    }
}