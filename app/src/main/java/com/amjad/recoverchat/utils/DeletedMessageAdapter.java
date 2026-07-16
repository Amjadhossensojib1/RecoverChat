package com.amjad.recoverchat.utils;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.model.DeletedMessage;

import java.io.File;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class DeletedMessageAdapter extends RecyclerView.Adapter<DeletedMessageAdapter.ViewHolder> {

    private final List<DeletedMessage> messageList;
    private OnItemClickListener clickListener;

    public DeletedMessageAdapter(List<DeletedMessage> messageList) {
        this.messageList = messageList;
        setHasStableIds(true);
    }
    public interface OnItemClickListener {
        void onItemClick(DeletedMessage message);
    }
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_deleted_message, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DeletedMessage msg = messageList.get(position);
        holder.tvName.setText(msg.getSenderName());
        holder.tvMessage.setText(msg.getMessageText());
        holder.tvTime.setText(msg.getTime());

        String avatarPath = msg.getAvatarPath();
        boolean loaded = false;

        if (avatarPath != null) {
            File file = new File(avatarPath);
            if (file.exists()) {
                android.graphics.Bitmap bitmap = BitmapFactory.decodeFile(avatarPath);
                if (bitmap != null) {
                    holder.imgAvatar.setImageBitmap(bitmap);
                    loaded = true;
                }
            }
        }
        if (!loaded) {
            holder.imgAvatar.setImageResource(R.drawable.ic_default_avatar);
        }
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(msg);
            }
        });
    }
    @Override
    public long getItemId(int position) {
        String id = messageList.get(position).getId();
        return id != null ? id.hashCode() : RecyclerView.NO_ID;
    }
    @Override
    public int getItemCount() {
        return messageList.size();
    }
    public void upsertMessage(DeletedMessage message) {
        int existingIndex = findIndexBySender(message.getSenderName());

        if (existingIndex != -1) {
            DeletedMessage existing = messageList.get(existingIndex);
            existing.setMessageText(message.getMessageText());
            existing.setTime(message.getTime());
            existing.setDate(message.getDate());
            existing.setDeleted(true);
            existing.setAppSource(message.getAppSource());
            existing.setAvatarPath(message.getAvatarPath());

            if (existingIndex != 0) {
                messageList.remove(existingIndex);
                messageList.add(0, existing);
                notifyItemMoved(existingIndex, 0);
            }
            notifyItemChanged(0);
        } else {
            messageList.add(0, message);
            notifyItemInserted(0);
        }
    }
    private int findIndexBySender(String senderName) {
        if (senderName == null) return -1;
        for (int i = 0; i < messageList.size(); i++) {
            if (senderName.equals(messageList.get(i).getSenderName())) {
                return i;
            }
        }
        return -1;
    }
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvMessage, tvTime;
        CircleImageView imgAvatar;
        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
        }
    }
}