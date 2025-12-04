package com.example.mhike;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.db.DBHelper;
import com.example.mhike.model.Observation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ObservationsActivity extends AppCompatActivity {

    public static final String EXTRA_HIKE_ID = "hike_id";
    public static final String EXTRA_HIKE_NAME = "hike_name";

    private long hikeId;
    private String hikeName;

    private DBHelper dbHelper;
    private ObservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observations);

        // Lấy dữ liệu truyền sang
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        hikeName = getIntent().getStringExtra(EXTRA_HIKE_NAME);

        if (hikeId == -1) {
            Toast.makeText(this, "Invalid hike", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DBHelper(this);

        TextView tvTitle = findViewById(R.id.tvObsTitle);
        Button btnAdd = findViewById(R.id.btnAddObservation);
        RecyclerView rv = findViewById(R.id.rvObservations);

        tvTitle.setText("Observations for: " + hikeName);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ObservationAdapter(
                dbHelper.getObservationsForHike(hikeId),
                new ObservationAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(Observation o) {
                        showEditDialog(o);
                    }

                    @Override
                    public void onItemLongClick(Observation o) {
                        showDeleteDialog(o);
                    }
                });
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        List<Observation> obs = dbHelper.getObservationsForHike(hikeId);
        adapter.setData(obs);
    }

    // ===== Add / Edit / Delete dialogs =====

    private void showAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_observation, null);
        EditText etTitle = view.findViewById(R.id.etObsTitle);
        EditText etTime = view.findViewById(R.id.etObsTime);
        EditText etComment = view.findViewById(R.id.etObsComment);

        // default current time
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date());
        etTime.setText(now);

        new AlertDialog.Builder(this)
                .setTitle("Add observation")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    String comment = etComment.getText().toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Observation is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (time.isEmpty()) {
                        Toast.makeText(this, "Time is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Observation o = new Observation();
                    o.setHikeId(hikeId);
                    o.setObservationText(title);
                    o.setTime(time);
                    o.setComments(comment);

                    dbHelper.addObservation(o);
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog(Observation obs) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_observation, null);
        EditText etTitle = view.findViewById(R.id.etObsTitle);
        EditText etTime = view.findViewById(R.id.etObsTime);
        EditText etComment = view.findViewById(R.id.etObsComment);

        etTitle.setText(obs.getObservationText());
        etTime.setText(obs.getTime());
        etComment.setText(obs.getComments());

        new AlertDialog.Builder(this)
                .setTitle("Edit observation")
                .setView(view)
                .setPositiveButton("Update", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String time = etTime.getText().toString().trim();
                    String comment = etComment.getText().toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Observation is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (time.isEmpty()) {
                        Toast.makeText(this, "Time is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    obs.setObservationText(title);
                    obs.setTime(time);
                    obs.setComments(comment);

                    dbHelper.updateObservation(obs);
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteDialog(Observation obs) {
        new AlertDialog.Builder(this)
                .setTitle("Delete observation")
                .setMessage("Delete this observation?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteObservation(obs.getId());
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
