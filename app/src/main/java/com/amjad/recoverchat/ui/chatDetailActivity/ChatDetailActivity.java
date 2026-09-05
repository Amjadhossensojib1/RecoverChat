package com.amjad.recoverchat.ui.chatDetailActivity;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.data.MessageStore;
import com.amjad.recoverchat.model.DeletedMessage;
import com.amjad.recoverchat.utils.ChatDetailAdapter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChatDetailActivity extends AppCompatActivity {

    public static final String EXTRA_SENDER_NAME = "sender_name";
    // true dile ei activity shudhu DELETE kora (media) message dekhabe, read-only
    public static final String EXTRA_SHOW_DELETED_ONLY = "show_deleted_only";

    private RecyclerView recyclerView;
    private ChatDetailAdapter adapter;
    private final List<Object> displayList = new ArrayList<>();
    private String senderName;
    private boolean showDeletedOnly;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_detail);

        senderName = getIntent().getStringExtra(EXTRA_SENDER_NAME);
        showDeletedOnly = getIntent().getBooleanExtra(EXTRA_SHOW_DELETED_ONLY, false);

        TextView tvChatName = findViewById(R.id.tvChatName);
        tvChatName.setText(senderName != null ? senderName : "Unknown");

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerChatDetail);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadMessagesForSender(senderName);

        // showDeletedOnly true hole read-only mode (delete icon/swipe kaj korbe na)
        adapter = new ChatDetailAdapter(displayList, showDeletedOnly);

        if (!showDeletedOnly) {
            adapter.setOnMessageDeleteListener((message, position) -> {
                message.setDeleted(true);
                MessageStore.getInstance(ChatDetailActivity.this).removeHomeMessage(message);
                MessageStore.getInstance(ChatDetailActivity.this).saveToMedia(message);

                Toast.makeText(ChatDetailActivity.this,
                        "Moved to Deleted Media ✓", Toast.LENGTH_SHORT).show();
            });
        }

        recyclerView.setAdapter(adapter);

        if (!showDeletedOnly) {
            setupSwipeToMove();
        }
    }

    private void loadMessagesForSender(String senderName) {
        displayList.clear();

        List<DeletedMessage> messages;
        if (showDeletedOnly) {
            // DeletedMediaFragment theke asha hoyeche - shudhu delete kora message
            messages = MessageStore.getInstance(this).getMediaMessagesForSender(senderName);
        } else {
            // HomeFragment theke asha hoyeche - ekhono-na-delete-howa sob message
            messages = MessageStore.getInstance(this).getMessagesForSender(senderName);
        }

        Map<String, List<DeletedMessage>> groupedByDate = new LinkedHashMap<>();

        for (DeletedMessage msg : messages) {
            String date = msg.getDate() != null && !msg.getDate().isEmpty()
                    ? msg.getDate() : "Unknown date";
            groupedByDate.computeIfAbsent(date, k -> new ArrayList<>()).add(msg);
        }

        for (Map.Entry<String, List<DeletedMessage>> entry : groupedByDate.entrySet()) {
            displayList.add(entry.getKey());
            displayList.addAll(entry.getValue());
        }
    }

    private void setupSwipeToMove() {
        ItemTouchHelper.SimpleCallback swipeCallback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

                    @Override
                    public boolean onMove(@NonNull RecyclerView rv,
                                          @NonNull RecyclerView.ViewHolder vh,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public float getSwipeThreshold(@NonNull RecyclerView.ViewHolder viewHolder) {
                        return 0.5f;
                    }

                    @Override
                    public int getSwipeDirs(@NonNull RecyclerView recyclerView,
                                            @NonNull RecyclerView.ViewHolder viewHolder) {
                        int position = viewHolder.getAdapterPosition();
                        if (position == RecyclerView.NO_POSITION) return 0;
                        if (!adapter.isSwipeable(position)) return 0;
                        return super.getSwipeDirs(recyclerView, viewHolder);
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        if (position == RecyclerView.NO_POSITION) return;
                        if (position >= displayList.size()) return;

                        Object item = displayList.get(position);

                        if (!(item instanceof DeletedMessage)) {
                            adapter.notifyItemChanged(position);
                            return;
                        }

                        adapter.removeItem(position);
                    }

                    @Override
                    public void onChildDraw(@NonNull Canvas c,
                                            @NonNull RecyclerView recyclerView,
                                            @NonNull RecyclerView.ViewHolder viewHolder,
                                            float dX, float dY,
                                            int actionState, boolean isCurrentlyActive) {

                        View itemView = viewHolder.itemView;
                        Paint paint = new Paint();

                        paint.setColor(Color.parseColor("#F44336"));
                        RectF bg = new RectF(
                                itemView.getRight() + dX,
                                itemView.getTop(),
                                itemView.getRight(),
                                itemView.getBottom()
                        );
                        c.drawRect(bg, paint);

                        paint.setColor(Color.WHITE);
                        paint.setTextSize(38f);
                        paint.setTextAlign(Paint.Align.CENTER);
                        float textY = itemView.getTop() + (itemView.getHeight() / 2f) + 13f;
                        float textX = itemView.getRight() - 130f;
                        c.drawText("Move →", textX, textY, paint);

                        super.onChildDraw(c, recyclerView, viewHolder,
                                dX, dY, actionState, isCurrentlyActive);
                    }
                };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView);
    }
}