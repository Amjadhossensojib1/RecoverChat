package com.amjad.recoverchat.ui.delatemediaFragment;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.data.MessageStore;
import com.amjad.recoverchat.model.DeletedMessage;
import com.amjad.recoverchat.ui.chatDetailActivity.ChatDetailActivity;
import com.amjad.recoverchat.utils.DeletedMessageAdapter;

import java.util.ArrayList;
import java.util.List;

public class DelatedmediaFragment extends Fragment {

    private RecyclerView recyclerView;
    private DeletedMessageAdapter adapter;
    private TextView tvEmptyState;
    private final List<DeletedMessage> mediaList = new ArrayList<>();

    public DelatedmediaFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_delatedmedia, container, false);

        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        recyclerView = view.findViewById(R.id.recyclerDeletedMedia);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DeletedMessageAdapter(mediaList);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(message -> {
            Intent intent = new Intent(getContext(), ChatDetailActivity.class);
            intent.putExtra(ChatDetailActivity.EXTRA_SENDER_NAME, message.getSenderName());
            intent.putExtra(ChatDetailActivity.EXTRA_SHOW_DELETED_ONLY, true); // shudhu delete kora message dekhabe
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadMediaMessages();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMediaMessages();
    }

    private void loadMediaMessages() {
        mediaList.clear();
        mediaList.addAll(MessageStore.getInstance(requireContext()).getAllMediaMessages());
        if (adapter != null) adapter.notifyDataSetChanged();

        if (tvEmptyState != null) {
            tvEmptyState.setVisibility(mediaList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}