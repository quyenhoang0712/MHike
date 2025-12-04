package com.example.mhike;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.db.DBHelper;
import com.example.mhike.model.Hike;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private HikeAdapter adapter;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        Button btnAdd = findViewById(R.id.btnAddHike);
        Button btnDeleteAll = findViewById(R.id.btnDeleteAll);
        RecyclerView rv = findViewById(R.id.rvHikes);
        etSearch = findViewById(R.id.etSearch);   // ô search bạn sẽ thêm trong XML

        // ----- RecyclerView + Adapter -----
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<Hike> hikes = dbHelper.getAllHikes();
        adapter = new HikeAdapter(hikes, new HikeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Hike hike) {
                // mở màn edit hike
                Intent i = new Intent(MainActivity.this, EditHikeActivity.class);
                i.putExtra(EditHikeActivity.EXTRA_HIKE_ID, hike.getId());
                startActivity(i);
            }

            @Override
            public void onItemLongClick(Hike hike) {
                // hỏi confirm xoá 1 hike
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete hike")
                        .setMessage("Delete hike \"" + hike.getName() + "\" ?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            dbHelper.deleteHike(hike.getId());
                            refreshList();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);

        // ----- Nút Add Hike -----
        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AddHikeActivity.class);
            startActivity(i);
        });

        // ----- Nút Delete All -----
        btnDeleteAll.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete all hikes")
                    .setMessage("Are you sure you want to delete ALL hikes?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteAllHikes();
                        refreshList();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // ----- Search theo tên hike -----
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // gọi filter trong adapter mỗi khi user gõ
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        List<Hike> hikes = dbHelper.getAllHikes();
        adapter.setHikes(hikes);      // cập nhật lại list trong adapter
        // đồng thời, filter lại theo từ khoá đang gõ (nếu có)
        if (etSearch != null) {
            adapter.filter(etSearch.getText().toString());
        }
    }
}
