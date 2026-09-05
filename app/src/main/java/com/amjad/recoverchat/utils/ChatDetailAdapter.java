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
    private final boolean readOnly;
    private OnMessageDeleteListener deleteListener;

    public ChatDetailAdapter(List<Object> items) {
        this(items, false);
    }

    public ChatDetailAdapter(List<Object> items, boolean readOnly) {
        this.items = items;
        this.readOnly = readOnly;
    }

    public interface OnMessageDeleteListener {
        void onMessageDelete(DeletedMessage message, int position);
    }

    public void setOnMessageDeleteListener(OnMessageDeleteListener listener) {
        this.deleteListener = listener;
    }

    // Message ta list theke shoraye dey, HomeFragment/DeletedMediaFragment e pathay
    public void removeItem(int position) {
        if (readOnly) return; // deleted-view e r kono delete kaj cholbe na
        if (position < 0 || position >= items.size()) return;

        Object item = items.get(position);
        if (item instanceof DeletedMessage && deleteListener != null) {
            deleteListener.onMessageDelete((DeletedMessage) item, position);
        }
        items.remove(position);
        notifyItemRemoved(position);

        if (position > 0 && position - 1 < items.size() && items.get(position - 1) instanceof String) {
            boolean nextIsHeaderOrEnd = position >= items.size() ||
                    items.get(position) instanceof String;
            if (nextIsHeaderOrEnd) {
                items.remove(position - 1);
                notifyItemRemoved(position - 1);
            }
        }
    }

    public boolean isSwipeable(int position) {
        if (readOnly) return false;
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

            if (readOnly) {
                // Deleted-view: icon hide, r kono click/delete kaj korbe na
                h.imgDeletedIcon.setVisibility(View.GONE);
                h.imgDeletedIcon.setOnClickListener(null);
                h.bubbleContainer.setBackgroundResource(R.drawable.bg_bubble_deleted);
                h.tvMessageTime.setTextColor(0xFFE57373);
            } else {
                h.imgDeletedIcon.setVisibility(View.VISIBLE);
                h.imgDeletedIcon.setAlpha(0.55f);
                h.imgDeletedIcon.setClickable(true);
                h.imgDeletedIcon.setFocusable(true);

                h.imgDeletedIcon.setOnClickListener(v -> {
                    int pos = h.getAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;
                    removeItem(pos);
                });

                h.bubbleContainer.setBackgroundResource(R.drawable.bg_bubble_normal);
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