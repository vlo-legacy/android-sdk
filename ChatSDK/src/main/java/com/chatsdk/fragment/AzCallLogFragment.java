package com.chatsdk.fragment;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.adapter.AZSelectNumberAdapter;
import com.chatsdk.adapter.AzCallLogAdapter;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.AzCallLog;
import com.chatsdk.database.model.NumberPhone;
import com.chatsdk.listener.AZOnClickItemListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AzCallLogFragment extends MFragment implements CallBack {

    private RecyclerView rcvCallLog;
    private TextView tvNoRecent;
    private ProgressBar progressBar;
    private AzCallLogAdapter azCallLogAdapter;

    private BroadcastReceiver callLogReceiver;

    private List<AzCallLog> lstCallLog;
    private final String GET_CALL_LOG = "get_call_log";
    private List<NumberPhone> lstNumber = new ArrayList<>();
    private BottomSheetDialog dialog;
    private AzCallLog azCallLog;

    public static AzCallLogFragment newInstance(List<NumberPhone> lstData) {
        AzCallLogFragment fragment = new AzCallLogFragment();
        Bundle args = new Bundle();
        args.putParcelableArrayList("list_number", (ArrayList<? extends Parcelable>) lstData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            lstNumber = getArguments().getParcelableArrayList("list_number");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.az_fragment_call_log, null);

        initControl(view);
        registerBroadcastReceiver();
        return view;
    }

    private void initControl(View view) {
        rcvCallLog = view.findViewById(R.id.rcv_call_log);
        tvNoRecent = view.findViewById(R.id.tv_no_recent);
        progressBar = view.findViewById(R.id.progressbar);
        rcvCallLog.setLayoutManager(new LinearLayoutManager(getActivity()));
    }

    AZOnClickItemListener clickItemListener = new AZOnClickItemListener() {
        @Override
        public void onClick(int pos, Object object) {
            dialogSelectNumber();
            azCallLog = lstCallLog.get(pos);
        }
    };

    private void registerBroadcastReceiver() {
        IntentFilter filter = new IntentFilter(Notify.CALL_LOG.getValue());
        callLogReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                AzCallLog azCallLog = intent.getParcelableExtra("call_log");
                lstCallLog.add(0, azCallLog);
                if (lstCallLog != null && lstCallLog.size() > 0) {
                    rcvCallLog.setVisibility(View.VISIBLE);
                    tvNoRecent.setVisibility(View.GONE);
                    if (azCallLogAdapter == null) {
                        azCallLogAdapter = new AzCallLogAdapter(getActivity(), lstCallLog, clickItemListener);
                        rcvCallLog.setAdapter(azCallLogAdapter);
                    } else {
                        azCallLogAdapter.setNotify(lstCallLog);
                    }
                } else {
                    tvNoRecent.setVisibility(View.VISIBLE);
                    rcvCallLog.setVisibility(View.GONE);
                }
            }
        };
        if (getActivity() != null)
            LocalBroadcastManager.getInstance(getActivity()).registerReceiver(callLogReceiver, filter);
    }

    private void unRegisterBroadcastReceiver() {
        if (getActivity() != null)
            LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(callLogReceiver);
    }

    @Override
    public void onResume() {
        super.onResume();
        getCallLogs();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unRegisterBroadcastReceiver();
    }

    private void getCallLogs() {
        if (getActivity() != null) {
            Object[] params = new Object[1];
            params[0] = GET_CALL_LOG;
            DataHandler dataHandler = new DataHandler(getActivity(), this);
            dataHandler.execute(params);
        }
    }

    private void doGetCallLog() {
        lstCallLog = Common.callLogDb.getAllCallLog();
        Collections.sort(lstCallLog, AzCallLog.COMPARE_BY_TIME);
    }

    private void doneGetCallLog() {
        if (getActivity() != null) {
            progressBar.setVisibility(View.GONE);
            if (lstCallLog != null && lstCallLog.size() > 0) {
                rcvCallLog.setVisibility(View.VISIBLE);
                tvNoRecent.setVisibility(View.GONE);
                if (azCallLogAdapter == null) {
                    azCallLogAdapter = new AzCallLogAdapter(getActivity(), lstCallLog, clickItemListener);
                    rcvCallLog.setAdapter(azCallLogAdapter);
                } else {
                    azCallLogAdapter.setNotify(lstCallLog);
                }
            } else {
                tvNoRecent.setVisibility(View.VISIBLE);
                rcvCallLog.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_CALL_LOG))
            doGetCallLog();
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_CALL_LOG))
            doneGetCallLog();
    }

    //===============show select number to callout===================
    AZOnClickItemListener azOnClickSelectNumber = new AZOnClickItemListener() {
        @Override
        public void onClick(int pos, Object object) {
            if (lstNumber != null && lstNumber.size() > 0) {
                AzStackClient.getInstance().startNewCallOut(getActivity(), null,
                        azCallLog.from, null, azCallLog.from, lstNumber.get(pos).phoneRegisterOut);
                dialog.hide();
            }
        }
    };

    private void dialogSelectNumber() {
        if (getActivity() != null) {
            @SuppressLint("InflateParams") View view = getLayoutInflater().inflate(R.layout.az_layout_select_number, null);
            dialog = new BottomSheetDialog(getActivity());
            RecyclerView recyclerView = view.findViewById(R.id.rcv_number);
            recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
            AZSelectNumberAdapter numberAdapter = new AZSelectNumberAdapter(getActivity(), lstNumber, azOnClickSelectNumber);
            recyclerView.setAdapter(numberAdapter);
            dialog.setContentView(view);
            dialog.show();
        }
    }
}
