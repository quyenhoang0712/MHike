package com.example.mhike;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhike.db.DBHelper;
import com.example.mhike.model.Hike;

import java.util.Calendar;
import java.util.Locale;

public class AddHikeActivity extends AppCompatActivity {

    private EditText etName, etLocation, etDate, etLength,
            etDescription, etWeather, etGroupSize;
    private Spinner spDifficulty;
    private Switch swParking;
    private Button btnSave, btnDelete, btnObservations;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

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
        btnDelete.setVisibility(View.GONE);
        btnObservations.setVisibility(View.GONE);

        // Spinner Difficulty
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Easy", "Moderate", "Hard"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDifficulty.setAdapter(adapter);

        // Date picker
        etDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> onSaveClicked());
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

    private void onSaveClicked() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String weather = etWeather.getText().toString().trim();
        String groupSizeStr = etGroupSize.getText().toString().trim();
        String difficulty = (String) spDifficulty.getSelectedItem();
        String parking = swParking.isChecked() ? "Yes" : "No";

        // Validate required fields
        if (name.isEmpty()) {
            etName.setError("Required");
            return;
        }
        if (location.isEmpty()) {
            etLocation.setError("Required");
            return;
        }
        if (date.isEmpty()) {
            etDate.setError("Required");
            return;
        }
        if (lengthStr.isEmpty()) {
            etLength.setError("Required");
            return;
        }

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

        Hike hike = new Hike();
        hike.setName(name);
        hike.setLocation(location);
        hike.setDate(date);
        hike.setParking(parking);
        hike.setLength(length);
        hike.setDifficulty(difficulty);
        hike.setDescription(description);
        hike.setWeather(weather);
        hike.setGroupSize(groupSize);

        // Confirm trước khi lưu
        new AlertDialog.Builder(this)
                .setTitle("Confirm hike")
                .setMessage(
                        "Name: " + name +
                                "\nLocation: " + location +
                                "\nDate: " + date +
                                "\nParking: " + parking +
                                "\nLength: " + length +
                                "\nDifficulty: " + difficulty
                )
                .setPositiveButton("Save", (dialog, which) -> {
                    dbHelper.addHike(hike);
                    Toast.makeText(this, "Hike saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Edit", null)
                .show();
    }
}
