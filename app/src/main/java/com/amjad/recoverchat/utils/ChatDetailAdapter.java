package com.amjad.recoverchat.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.model.DeletedMessage;

import java.util.List;

public class ChatDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_DATE_HEADER = 0;
    private static final int TYPE_MESSAGE = 1;

    private final List<Object> items;
    private OnMessageDeleteListener deleteListener;

    public ChatDetailAdapter(List<Object> items) {
        this.items = items;
    }

    public interface OnMessageDeleteListener {
        void onMessageDelete(DeletedMessage message, int position);
    }

    public void setOnMessageDeleteListener(OnMessageDeleteListener listener) {
        this.deleteListener = listener;
    }
    public void removeItem(int position) {
        Object item = items.get(position);
        if (item instanceof DeletedMessage && deleteListener != null) {
            deleteListener.onMessageDelete((DeletedMessage) item, position);
        }
        items.remove(position);
        notifyItemRemoved(position);

        if (position > 0 && items.get(position - 1) instanceof String) {
            boolean nextIsMessageOrEnd = position >= items.size() ||
                    items.get(position) instanceof String;
            if (nextIsMessageOrEnd) {
                items.remove(position - 1);
                notifyItemRemoved(position - 1);
            }
        }
    }

    public boolean isSwipeable(int position) {
        return items.get(position) instanceof DeletedMessage;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_DATE_HEADER : TYPE_MESSAGE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_DATE_HEADER) {
            View view = inflater.inflate(R.layout.item_date_header, parent, false);
            return new DateHeaderHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_chat_message, parent, false);
            return new MessageHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);

        if (holder instanceof DateHeaderHolder) {
            ((DateHeaderHolder) holder).tvDateHeader.setText((String) item);

        } else if (holder instanceof MessageHolder) {
            DeletedMessage msg = (DeletedMessage) item;
            MessageHolder h = (MessageHolder) holder;

            h.tvMessageText.setText(msg.getMessageText());
            h.tvMessageTime.setText(msg.getTime());

            if (msg.isDeleted()) {
                h.bubbleContainer.setBackgroundResource(R.drawable.bg_bubble_deleted);
                h.imgDeletedIcon.setVisibility(View.VISIBLE);
                h.tvMessageTime.setTextColor(0xFFE57373);
            } else {
                h.bubbleContainer.setBackgroundResource(R.drawable.bg_bubble_normal);
                h.imgDeletedIcon.setVisibility(View.GONE);
                h.tvMessageTime.setTextColor(0xFF9E9E9E);
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DateHeaderHolder extends RecyclerView.ViewHolder {
        TextView tvDateHeader;
        DateHeaderHolder(View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tvDateHeader);
        }
    }

    static class MessageHolder extends RecyclerView.ViewHolder {
        LinearLayout bubbleContainer;
        TextView tvMessageText, tvMessageTime;
        ImageView imgDeletedIcon;

        MessageHolder(View itemView) {
            super(itemView);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
            tvMessageTime = itemView.findViewById(R.id.tvMessageTime);
            imgDeletedIcon = itemView.findViewById(R.id.imgDeletedIcon);
        }
    }
}