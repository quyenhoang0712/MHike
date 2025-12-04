package com.example.mhike;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.db.DBHelper;
import com.example.mhike.model.Hike;

import java.util.Calendar;
import java.util.Locale;

public class EditHikeActivity extends AppCompatActivity {

    public static final String EXTRA_HIKE_ID = "hike_id";

    private EditText etName, etLocation, etDate, etLength,
            etDescription, etWeather, etGroupSize;
    private Spinner spDifficulty;
    private Switch swParking;
    private Button btnSave, btnDelete, btnObservations;
    private DBHelper dbHelper;
    private Hike currentHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike); // dùng lại layout

        dbHelper = new DBHelper(this);

        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        etDescription = findViewById(R.id.etDescription);
        etWeather = findViewById(R.id.etWeather);
        etGroupSize = findViewById(R.id.etGroupSize);
        spDifficulty = findViewById(R.id.spDifficulty);
        swParking = findViewById(R.id.swParking);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnObservations = findViewById(R.id.btnObservations);
        btnSave.setText("Update Hike");
        btnDelete.setVisibility(View.VISIBLE);
        btnObservations.setVisibility(View.VISIBLE);


        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Easy", "Moderate", "Hard"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDifficulty.setAdapter(adapter);

        etDate.setOnClickListener(v -> showDatePicker());

        long hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Invalid hike", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentHike = dbHelper.getHikeById(hikeId);
        if (currentHike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Prefill
        etName.setText(currentHike.getName());
        etLocation.setText(currentHike.getLocation());
        etDate.setText(currentHike.getDate());
        etLength.setText(String.valueOf(currentHike.getLength()));
        etDescription.setText(currentHike.getDescription());
        etWeather.setText(currentHike.getWeather());
        if (currentHike.getGroupSize() != null) {
            etGroupSize.setText(String.valueOf(currentHike.getGroupSize()));
        }
        swParking.setChecked("Yes".equalsIgnoreCase(currentHike.getParking()));

        String[] difficulties = {"Easy", "Moderate", "Hard"};
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i].equalsIgnoreCase(currentHike.getDifficulty())) {
                spDifficulty.setSelection(i);
                break;
            }
        }

        btnSave.setOnClickListener(v -> onUpdateClicked());
        btnObservations.setOnClickListener(v -> {
            Intent i = new Intent(EditHikeActivity.this, ObservationsActivity.class);
            i.putExtra(ObservationsActivity.EXTRA_HIKE_ID, currentHike.getId());
            i.putExtra(ObservationsActivity.EXTRA_HIKE_NAME, currentHike.getName());
            startActivity(i);
        });
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(EditHikeActivity.this)
                    .setTitle("Delete hike")
                    .setMessage("Delete hike \"" + currentHike.getName() + "\" ?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        dbHelper.deleteHike(currentHike.getId());
                        Toast.makeText(EditHikeActivity.this, "Hike deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(this,
                (DatePicker view, int year, int month, int dayOfMonth) -> {
                    String d = String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etDate.setText(d);
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH));
        dlg.show();
    }

    private void onUpdateClicked() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String weather = etWeather.getText().toString().trim();
        String groupSizeStr = etGroupSize.getText().toString().trim();
        String difficulty = (String) spDifficulty.getSelectedItem();
        String parking = swParking.isChecked() ? "Yes" : "No";

        if (name.isEmpty()) { etName.setError("Required"); return; }
        if (location.isEmpty()) { etLocation.setError("Required"); return; }
        if (date.isEmpty()) { etDate.setError("Required"); return; }
        if (lengthStr.isEmpty()) { etLength.setError("Required"); return; }

        double length;
        try {
            length = Double.parseDouble(lengthStr);
        } catch (NumberFormatException e) {
            etLength.setError("Invalid number");
            return;
        }

        Integer groupSize = null;
        if (!groupSizeStr.isEmpty()) {
            try {
                groupSize = Integer.parseInt(groupSizeStr);
            } catch (NumberFormatException e) {
                etGroupSize.setError("Invalid number");
                return;
            }
        }

        currentHike.setName(name);
        currentHike.setLocation(location);
        currentHike.setDate(date);
        currentHike.setParking(parking);
        currentHike.setLength(length);
        currentHike.setDifficulty(difficulty);
        currentHike.setDescription(description);
        currentHike.setWeather(weather);
        currentHike.setGroupSize(groupSize);

        new AlertDialog.Builder(this)
                .setTitle("Update hike")
                .setMessage("Save changes to \"" + name + "\" ?")
                .setPositiveButton("Update", (dialog, which) -> {
                    dbHelper.updateHike(currentHike);
                    Toast.makeText(this, "Hike updated", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
