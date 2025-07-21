package com.chatsdk.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.ActionBar;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.adapter.TaskAttachFileAdapter;
import com.chatsdk.common.Common;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.CusFile;
import com.chatsdk.view.ExpandableHeightGridView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Created by tantn on 4/22/2016.
 */
public class TaskDetailActivity extends CusActionbarActivity{
    private static final int REQUEST_ADD_NEW_FILE = 1;
    private static final int REQUEST_PERMISSION_FILE = 0;

    private TaskAttachFileAdapter taskAttachFileAdapter;
    private List<CusFile> attachFiles = new ArrayList<>();
    private ExpandableHeightGridView gvAttach;

    private EditText edtTitleTask, edtAssignTask, editDescription;
    private TextView tvDateFrom, tvDateTo, btnOk, btnCancel;
    private ImageButton imvDateFrom, imvDateTo;
    private MenuItem btnEditTask, btnDoneTask;

    private int mYear = -1;
    private int mMonth = -1;
    private int mDay = -1;

    private int mYearTo = -1;
    private int mMonthTo = -1;
    private int mDayTo = -1;

    private Calendar calendarFrom, calendarTo;
    private int chooseDate = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_task_detail);
//        getSupportActionBar().hide();
        calendarFrom = Calendar.getInstance();
        calendarTo = Calendar.getInstance();

        initActionBar();

        gvAttach = (ExpandableHeightGridView) findViewById(R.id.gv_attach);
        gvAttach.setExpanded(true);
        gvAttach.setNumColumns(Common.screenSize.x / Utils.dpToPx(this, 100) - 1);

        initComponent();
        displayListAttach();
        setListenerView();

    }

    private void initActionBar(){
        ColorDrawable colorDrawable = new ColorDrawable(Color.parseColor("#f9f9f9"));
        ActionBar actionBar = getSupportActionBar();
        actionBar.setBackgroundDrawable(colorDrawable);
        actionBar.setDisplayShowTitleEnabled(true);
        actionBar.setTitle(R.string.chatsdk_task_detail);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
    }

    private void initComponent(){
        edtTitleTask = (EditText)findViewById(R.id.et_title);
        edtAssignTask = (EditText)findViewById(R.id.et_assign);
        editDescription = (EditText)findViewById(R.id.et_description);
        tvDateFrom = (TextView)findViewById(R.id.tv_from_date);
        tvDateTo = (TextView)findViewById(R.id.tv_to_date);
        btnOk = (TextView)findViewById(R.id.tv_ok);
        btnCancel = (TextView)findViewById(R.id.tv_cancel);
        imvDateFrom = (ImageButton)findViewById(R.id.im_add_schedule_1);
        imvDateTo = (ImageButton)findViewById(R.id.im_add_schedule_2);
        imvDateFrom.setEnabled(false);
        imvDateTo.setEnabled(false);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_task, menu);
        btnEditTask = menu.findItem(R.id.action_edit_task);
        btnDoneTask = menu.findItem(R.id.action_done_task);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
//        switch (itemId) {
            if(itemId == R.id.action_edit_task){
                btnEditTask.setVisible(false);
                btnDoneTask.setVisible(true);

                edtTitleTask.setEnabled(true);
                edtAssignTask.setEnabled(true);
                editDescription.setEnabled(true);
                imvDateFrom.setEnabled(true);
                imvDateTo.setEnabled(true);
            }
//            break;
            else if(itemId ==  R.id.action_done_task) {
                btnEditTask.setVisible(true);
                btnDoneTask.setVisible(false);

                edtTitleTask.setEnabled(false);
                edtAssignTask.setEnabled(false);
                editDescription.setEnabled(false);
                imvDateFrom.setEnabled(false);
                imvDateTo.setEnabled(false);
            }
//            break;
            // Android home
            else if(itemId == android.R.id.home) {
                onBackPressed();
                return true;
            }
//        }
        return true;
    }

    private void displayListAttach() {
            if (attachFiles == null)
                attachFiles = new ArrayList<>();
            if (attachFiles.size() == 0 || attachFiles.get(attachFiles.size() - 1).getType() != CusFile.TYPE_ADD_NEW) {
                //add add new
                CusFile newAttach = new CusFile();
                newAttach.setType(CusFile.TYPE_ADD_NEW);
                attachFiles.add(newAttach);
            }
            if (taskAttachFileAdapter == null) {
                taskAttachFileAdapter = new TaskAttachFileAdapter(TaskDetailActivity.this, attachFiles, new TaskAttachFileAdapter.TaskAttachFileAdapterListener() {
                    @Override
                    public void onRemove(int position) {
                        //remove attach
                        if(imvDateFrom.isEnabled() == true && attachFiles.size() > position) {
                            attachFiles.remove(position);
                            displayListAttach();
                        }
                    }
                });
                gvAttach.setAdapter(taskAttachFileAdapter);
            } else {
                taskAttachFileAdapter.setFiles(attachFiles);
            }
            gvAttach.setSelection(gvAttach.getCount());

    }

    private void setListenerView() {
        gvAttach.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> adapterView, View view, int position, long l) {
                //check if click add new
                try {
                    CusFile clickedItem = attachFiles.get(position);
                    if (clickedItem.getType() == CusFile.TYPE_ADD_NEW) {
                        //add new file
                        startExplorer();
                    } else if (clickedItem.getType() == CusFile.TYPE_IMAGE) {
                        Utils.displayImageMesage(getBaseContext(), "file:///" + clickedItem.getPath());
                    } else {
                        Utils.openFile(clickedItem.getPath());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        //choose due date
//        imvDateFrom.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                chooseDate = 1;
//                if (tvDateFrom != null && tvDateFrom.getText().toString().length() > 0) {
//                    DatePickerDialog.newInstance(
//                            TaskDetailActivity.this,
//                            mYear, mMonth, mDay)
//                            .show(getFragmentManager(), "DateFrom"
//                            );
//                } else {
//                    DatePickerDialog.newInstance(
//                            TaskDetailActivity.this,
//                            calendarFrom.get(Calendar.YEAR),
//                            calendarFrom.get(Calendar.MONTH),
//                            calendarFrom.get(Calendar.DAY_OF_MONTH))
//                            .show(getFragmentManager(), "DateFrom"
//                            );
//                }
//            }
//        });
//
//        imvDateTo.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                chooseDate = 2;
//                if (tvDateTo != null && tvDateTo.getText().toString().length() > 0) {
//                    DatePickerDialog.newInstance(
//                            TaskDetailActivity.this,
//                            mYearTo, mMonthTo, mDayTo)
//                            .show(getFragmentManager(), "DateTo"
//                            );
//                } else {
//                    DatePickerDialog.newInstance(
//                            TaskDetailActivity.this,
//                            calendarTo.get(Calendar.YEAR),
//                            calendarTo.get(Calendar.MONTH),
//                            calendarTo.get(Calendar.DAY_OF_MONTH))
//                            .show(getFragmentManager(), "DateTo"
//                            );
//                }
//            }
//        });
    }

    private void startExplorer() {
        if(imvDateFrom.isEnabled() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                List<String> lstPermissions = new ArrayList<>();
                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    lstPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
                }

                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                }

                if (lstPermissions.size() == 0) {
                    Intent intent3 = new Intent(TaskDetailActivity.this, FileExplorerActivity.class);
                    intent3.setType("*/*");
                    startActivityForResult(intent3, REQUEST_ADD_NEW_FILE);
                } else {
                    String[] permissions = new String[lstPermissions.size()];
                    for (int i = 0; i < lstPermissions.size(); i++) {
                        permissions[i] = lstPermissions.get(i);
                    }
                    ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_FILE);
                }
            } else {
                Intent intent3 = new Intent(TaskDetailActivity.this, FileExplorerActivity.class);
                intent3.setType("*/*");
                startActivityForResult(intent3, REQUEST_ADD_NEW_FILE);
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_ADD_NEW_FILE: {
                    try {
                        String filePath = data.getStringExtra("path");
                        String filename = filePath.substring(filePath.lastIndexOf("/") + 1);

                        //check duoi file
                        int typeFile = CusFile.TYPE_OTHER_FILE;
                        String[] strs = filename.split("\\.");
                        if (strs.length > 1) {
                            String strType = strs[strs.length - 1];
                            if (strType.equals("jpg") || strType.equals("jpeg") || strType.equals("png")) {
                                typeFile = CusFile.TYPE_IMAGE;
                            }
                        }
                        CusFile cusFile = new CusFile();
                        cusFile.setType(typeFile);
                        cusFile.setName(filename);
                        cusFile.setPath(filePath);
                        attachFiles.add(attachFiles.size() - 1, cusFile);
                        displayListAttach();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        boolean isGranted = false;
        if (grantResults.length > 0) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    isGranted = false;
                    break;
                } else {
                    isGranted = true;
                }
            }
        }
        switch (requestCode) {
            case REQUEST_PERMISSION_FILE:
                if (isGranted) {
                    Intent intent = new Intent(TaskDetailActivity.this, FileExplorerActivity.class);
                    intent.setType("*/*");
                    startActivityForResult(intent, REQUEST_ADD_NEW_FILE);
                }
                break;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        DatePickerDialog dateFrom = (DatePickerDialog) getFragmentManager()
//                .findFragmentByTag("DateFrom");
//        if (dateFrom != null) dateFrom.setOnDateSetListener(this);
//
//        DatePickerDialog dateTo = (DatePickerDialog) getFragmentManager()
//                .findFragmentByTag("DateTo");
//        if (dateTo != null) dateTo.setOnDateSetListener(this);
    }

//    @Override
//    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
//        calendarFrom.set(year, monthOfYear, dayOfMonth);
//        calendarTo.set(year, monthOfYear, dayOfMonth);
//        Log.e("check", "aaa");
//        if(chooseDate == 1) {
//            mYear = year;
//            mMonth = monthOfYear;
//            mDay = dayOfMonth;
//            String strDate = String.valueOf(dayOfMonth);
//            String strMonth = String.valueOf(monthOfYear + 1);
//            if (dayOfMonth < 10) {
//                strDate = "0" + strDate;
//            }
//            if (monthOfYear + 1 < 10) {
//                strMonth = "0" + strMonth;
//            }
//
//            String dateFrom = strDate + "/" + strMonth + "/" + year;
//            tvDateFrom.setText(dateFrom);
//        }else if(chooseDate == 2) {
//            mYearTo = year;
//            mMonthTo = monthOfYear;
//            mDayTo = dayOfMonth;
//            String strDateTo = String.valueOf(dayOfMonth);
//            String strMonthTo = String.valueOf(monthOfYear + 1);
//            if (dayOfMonth < 10) {
//                strDateTo = "0" + strDateTo;
//            }
//            if (monthOfYear + 1 < 10) {
//                strMonthTo = "0" + strMonthTo;
//            }
//
//            String dateTo = strDateTo + "/" + strMonthTo + "/" + year;
//            tvDateTo.setText(dateTo);
//        }
//    }
}
