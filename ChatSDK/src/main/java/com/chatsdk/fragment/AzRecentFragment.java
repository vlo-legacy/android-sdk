package com.chatsdk.fragment;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.CountDownTimer;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.activity.RecentDetailActivity;
import com.chatsdk.adapter.RecentAdapter;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzRecent;

import java.util.ArrayList;
import java.util.List;

public class AzRecentFragment extends MFragment implements CallBack {
    private static final String ACTION_GET_RECENT = "get_recents";

    private BroadcastReceiver showKeyboardReceiver;

    private List<AzRecent> recents = new ArrayList<AzRecent>();
    private List<AzRecent> searchRecents = new ArrayList<>();
    private RecentAdapter adapter;

    private ListView lvRecent;
    private TextView tvNoResult;

    private View vKeyboard;
    private EditText etKeyboardPhone;

    private Animation inAnimation, outAnimation;
    private boolean isShowKeyboard = false;
    private String keySearch;
    private TextView tvNotifyArpu20;
    private boolean isShowNotifyArpu20;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.azstack_fragment_recent, null);

        tvNotifyArpu20 = (TextView) view.findViewById(R.id.tvNotifyArpu20);
        outAnimation = (Animation) AnimationUtils.loadAnimation(getActivity(), R.anim.azstack_out_animation);
        outAnimation.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation arg0) {
                vKeyboard.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationRepeat(Animation arg0) {
            }

            @Override
            public void onAnimationEnd(Animation arg0) {
                vKeyboard.setVisibility(View.GONE);
            }
        });
        inAnimation = (Animation) AnimationUtils.loadAnimation(getActivity(), R.anim.azstack_in_animation);
        inAnimation.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation arg0) {
                vKeyboard.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationRepeat(Animation arg0) {
            }

            @Override
            public void onAnimationEnd(Animation arg0) {
                vKeyboard.setVisibility(View.VISIBLE);
            }
        });

        vKeyboard = view.findViewById(R.id.v_keyboard);
        vKeyboard.setVisibility(View.GONE);
        etKeyboardPhone = (EditText) view.findViewById(R.id.keyboard_et_phone);
        etKeyboardPhone.setSelection(etKeyboardPhone.length());
//        etKeyboardPhone.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Utils.hideKeyboard(getActivity());
//            }
//        });
//        etKeyboardPhone.setOnFocusChangeListener(new View.OnFocusChangeListener() {
//
//            @Override
//            public void onFocusChange(View arg0, boolean arg1) {
//                Utils.hideKeyboard(getActivity());
//            }
//        });
        etKeyboardPhone.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                Utils.hideKeyboard(getActivity());
                return false;
            }
        });

        view.findViewById(R.id.keyboard_num_0).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_1).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_2).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_3).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_4).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_5).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_6).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_7).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_8).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_9).setOnClickListener(this);
        view.findViewById(R.id.keyboard_num_plus).setOnClickListener(this);
        view.findViewById(R.id.keyboard_call).setOnClickListener(this);
        view.findViewById(R.id.keyboard_backspace).setOnTouchListener(new OnTouchListener() {
            private boolean isTouch = false;

            @SuppressLint("SetTextI18n")
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    if (!isTouch) {
                        //clear 1 phat
                        String text = etKeyboardPhone.getText().toString();
                        if (text.length() > 0) {
                            int cus = etKeyboardPhone.getSelectionEnd();
                            if (cus > 0) {
                                etKeyboardPhone.setText(text.substring(0, cus - 1) + text.substring(cus, text.length()));
                                etKeyboardPhone.setSelection(cus - 1);
                            }else{
                                etKeyboardPhone.setText(text.substring(cus, text.length()));
                                etKeyboardPhone.setSelection(0);
                            }
                        }

                        isTouch = true;
                        new CountDownTimer(5000, 100) {
                            @Override
                            public void onTick(long timer) {
                                if (isTouch) {
                                    if (timer <= 4000) {
                                        //start clear
                                        String text = etKeyboardPhone.getText().toString();
                                        if (text.length() > 0) {
                                            int cus = etKeyboardPhone.getSelectionEnd();
                                            if (cus > 0) {
                                                etKeyboardPhone.setText(text.substring(0, cus - 1) + text.substring(cus, text.length()));
                                                etKeyboardPhone.setSelection(cus - 1);
                                            }else{
                                                etKeyboardPhone.setText(text.substring(cus, text.length()));
                                                etKeyboardPhone.setSelection(0);
                                            }
                                        }
                                    }
                                } else {
                                    this.cancel();
                                }
                            }

                            @Override
                            public void onFinish() {
                            }
                        }.start();
                    }
                } else if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                    isTouch = false;
                }
                return false;
            }
        });

        etKeyboardPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                etKeyboardPhone.setSelection(i2);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        lvRecent = (ListView) view.findViewById(R.id.lv_recent);
        tvNoResult = (TextView) view.findViewById(R.id.tv_no_recents);

        // String textHelp = getString(R.string.chatsdk_call_help);
        // ImageSpan spanImage = new ImageSpan(getActivity(),
        // R.drawable.azstack_ic_call_black);
        // int index = textHelp.indexOf("[icon]");
        // spanTextHelp = new SpannableString(textHelp);
        // spanTextHelp.setSpan(spanImage, index, index + 6, 0);
        // tvNoResult.setText(spanTextHelp);

        lvRecent.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                AzRecent recent = recents.get(position);
                Intent intent = new Intent(getActivity(), RecentDetailActivity.class);
                intent.putExtra("phoneNumber", recent.getPhoneNumber());
                intent.putExtra("userId", recent.getUserId());
                intent.putExtra("type", recent.getType());
                intent.putExtra("name", recent.getName());
                intent.putExtra("azStackUserId", recent.getAppUserId());
                startActivity(intent);
            }
        });

        lvRecent.setOnTouchListener(new OnTouchListener() {

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View arg0, MotionEvent arg1) {
                if (isShowKeyboard) {
                    if (AzStackClient.getInstance().azStackKeyboardRecentListener != null)
                        AzStackClient.getInstance().azStackKeyboardRecentListener.onShow(false);

                    // hide keyboard
                    vKeyboard.startAnimation(outAnimation);

                    isShowKeyboard = false;
                }
                return false;
            }
        });

        tvNoResult.setOnTouchListener(new OnTouchListener() {

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View arg0, MotionEvent arg1) {
                if (isShowKeyboard) {
                    if (AzStackClient.getInstance().azStackKeyboardRecentListener != null)
                        AzStackClient.getInstance().azStackKeyboardRecentListener.onShow(false);

                    // hide keyboard
                    vKeyboard.startAnimation(outAnimation);

                    isShowKeyboard = false;
                }
                return false;
            }
        });

        registerBroadcastReceiver();

        return view;
    }

    public boolean isShowNotifyArpu20() {
        return isShowNotifyArpu20;
    }

    public void setShowNotifyArpu20(boolean showNotifyArpu20) {
        isShowNotifyArpu20 = showNotifyArpu20;
    }

    public TextView getTvNotifyArpu20() {
        return tvNotifyArpu20;
    }

    /* call when want show notify banner*/
    public void showNotifyArpu20(String msg) {
        if (isShowNotifyArpu20 && tvNotifyArpu20 != null) {
            tvNotifyArpu20.setText(msg);
            tvNotifyArpu20.setVisibility(View.VISIBLE);
            tvNotifyArpu20.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (AzStackClient.getInstance().getAzStackClickNotifyARPUListener() != null) {
                        AzStackClient.getInstance().getAzStackClickNotifyARPUListener().onClick();
                    }
                }
            });
        } else {
            tvNotifyArpu20.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getRecents();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unRegisterBroadcastReceiver();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.keyboard_num_0) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "0" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_1) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "1" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_2) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "2" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_3) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "3" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_4) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "4" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_5) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "5" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_6) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "6" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_7) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "7" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_8) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "8" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_9) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "9" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_num_plus) {
            int cus = etKeyboardPhone.getSelectionEnd();
            String number = etKeyboardPhone.getText().toString();
            etKeyboardPhone.setText(number.substring(0, cus) + "+" + number.substring(cus, number.length()));
            etKeyboardPhone.setSelection(cus + 1);
        } else if (id == R.id.keyboard_call) {
            String phoneNumber = etKeyboardPhone.getText().toString();
            String name = phoneNumber;

            if (AzStackClient.getInstance().azStackKeyboardRecentListener != null) {
                String name2 = AzStackClient.getInstance().azStackKeyboardRecentListener.getContactNameByPhoneNumber(phoneNumber);
                if (name2 != null && name2.length() > 0)
                    name = name2;
            }

            // kiem tra xem phonenumber nay la ai
            if (phoneNumber.length() > 0) {
                AzStackClient.getInstance().startNewCallOut(getActivity(), null, name,
                        null, phoneNumber, "");
                etKeyboardPhone.setText("");
            }
        }

//        etKeyboardPhone.setSelection(etKeyboardPhone.getText().toString().length());
    }

    private void getRecents() {
        if (getActivity() != null) {
            Object[] params = new Object[1];
            params[0] = ACTION_GET_RECENT;
            DataHandler handler = new DataHandler(getActivity(), this);
            handler.execute(params);
        }
    }

    private void doGetRecents() {
        recents = Common.messageDb.getRecents();
    }

    private void doneGetRecents() {
        if (getActivity() != null) {
            if (recents != null) {
                if (recents.size() == 0) {
                    lvRecent.setVisibility(View.GONE);
                    tvNoResult.setVisibility(View.VISIBLE);
                } else {
                    lvRecent.setVisibility(View.VISIBLE);
                    tvNoResult.setVisibility(View.GONE);
                }

                if (keySearch != null && keySearch.length() > 0) {
                    searchRecent(keySearch);
                } else {
                    if (adapter == null) {
                        adapter = new RecentAdapter(getActivity(), recents);
                        lvRecent.setAdapter(adapter);
                    } else {
                        adapter.setRecents(recents);
                    }
                }
            }
        }
    }

    public void searchRecent(String key) {
        this.keySearch = key;
        searchRecents.clear();
        if (key.length() == 0) {
            if (adapter == null) {
                adapter = new RecentAdapter(getActivity(), recents);
                lvRecent.setAdapter(adapter);
            } else {
                adapter.setRecents(recents);
            }
            if (recents.size() > 0)
                tvNoResult.setVisibility(View.GONE);
            else
                tvNoResult.setVisibility(View.VISIBLE);
        } else {
            searchRecents = Utils.findRecentsByName(recents, key);
            if (adapter == null) {
                adapter = new RecentAdapter(getActivity(), recents);
                lvRecent.setAdapter(adapter);
            } else {
                adapter.setRecents(searchRecents);
            }
            if (searchRecents.size() > 0)
                tvNoResult.setVisibility(View.GONE);
            else
                tvNoResult.setVisibility(View.VISIBLE);
        }
    }

    public void showKeyboardRecent(boolean show) {
        isShowKeyboard = show;
        if (isShowKeyboard) {
            vKeyboard.startAnimation(inAnimation);
            vKeyboard.setVisibility(View.VISIBLE);
        } else {
            vKeyboard.startAnimation(outAnimation);
        }
    }

    private void registerBroadcastReceiver() {
        IntentFilter filter1 = new IntentFilter(Notify.SHOW_KEYBOARD.getValue());
        showKeyboardReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                isShowKeyboard = intent.getBooleanExtra("show", true);
                if (isShowKeyboard) {
                    vKeyboard.startAnimation(inAnimation);
                    vKeyboard.setVisibility(View.VISIBLE);
                } else {
                    vKeyboard.startAnimation(outAnimation);
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(showKeyboardReceiver, filter1);
    }

    private void unRegisterBroadcastReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(showKeyboardReceiver);
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_RECENT)) {
            doGetRecents();
        }
    }

    @Override
    public void end(Object[] params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_RECENT)) {
            doneGetRecents();
        }
    }
}
