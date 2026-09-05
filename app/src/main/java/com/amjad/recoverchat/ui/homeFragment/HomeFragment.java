package com.amjad.recoverchat.ui.homeFragment;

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

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.data.MessageStore;
import com.amjad.recoverchat.model.DeletedMessage;
import com.amjad.recoverchat.service.NotificationEventBus;
import com.amjad.recoverchat.ui.chatDetailActivity.ChatDetailActivity;
import com.amjad.recoverchat.utils.DeletedMessageAdapter;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment implements NotificationEventBus.Listener {

    private RecyclerView recyclerView;
    private DeletedMessageAdapter adapter;
    private final List<DeletedMessage> messageList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerDeletedMessages);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DeletedMessageAdapter(messageList);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(message -> {
            Intent intent = new Intent(getContext(), ChatDetailActivity.class);
            intent.putExtra(ChatDetailActivity.EXTRA_SENDER_NAME, message.getSenderName());
            intent.putExtra(ChatDetailActivity.EXTRA_SHOW_DELETED_ONLY, false); // sob (na-delete-howa) message dekhabe
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        refreshListFromStore();
    }

    @Override
    public void onStart() {
        super.onStart();
        NotificationEventBus.getInstance().register(this);
        refreshListFromStore();
    }

    @Override
    public void onStop() {
        super.onStop();
        NotificationEventBus.getInstance().unregister(this);
    }

    @Override
    public void onNewDeletedMessage(DeletedMessage message) {
        if (getActivity() == null) return;

        getActivity().runOnUiThread(() -> adapter.upsertMessage(message));
    }

    private void refreshListFromStore() {
        if (getContext() == null || adapter == null) return;

        List<DeletedMessage> latest = MessageStore.getInstance(requireContext()).getHomeMessages();

        messageList.clear();
        messageList.addAll(latest);
        adapter.notifyDataSetChanged();
    }
}