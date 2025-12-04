package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class AddRenter extends AppCompatActivity {

    EditText Name, Phone, Address, Start, End;
    Button Luu;

    DatabaseHelper db;
    int bookId;
    int renterId = -1; // nếu sửa thì sẽ có id

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_renter);

        db = new DatabaseHelper(this);

        Name = findViewById(R.id.edtName);
        Phone = findViewById(R.id.edtPhone);
        Address = findViewById(R.id.edtAddress);
        Start = findViewById(R.id.edtStart);
        End = findViewById(R.id.edtEnd);
        Luu = findViewById(R.id.btnSaveRenter);

        // Nhận book_id
        bookId = getIntent().getIntExtra("book_id", -1);

        // Nếu là sửa, load dữ liệu lên
        if (getIntent().getBooleanExtra("edit", false)) {

            renterId = getIntent().getIntExtra("renter_id", -1);

            Name.setText(getIntent().getStringExtra("name"));
            Phone.setText(getIntent().getStringExtra("phone"));
            Address.setText(getIntent().getStringExtra("address"));
            Start.setText(getIntent().getStringExtra("start"));
            End.setText(getIntent().getStringExtra("end"));
        }

        Luu.setOnClickListener(v -> {

            String ten = Name.getText().toString().trim();
            String sdt = Phone.getText().toString().trim();
            String diachi = Address.getText().toString().trim();
            String batdau = Start.getText().toString().trim();
            String ketthuc = End.getText().toString().trim();

            double money = (Double.parseDouble(ketthuc) - Double.parseDouble(batdau)) * 5000;

            if (renterId == -1) {
                // -------------------- THÊM MỚI --------------------
                Renter r = new Renter(0, bookId, ten, sdt, diachi, batdau, ketthuc, money);
                db.addRenter(r);

            } else {
                // -------------------- CẬP NHẬT --------------------
                Renter r = new Renter(renterId, bookId, ten, sdt, diachi, batdau, ketthuc, money);
                db.updateRenter(r);
            }

            setResult(RESULT_OK);
            finish();
        });
    }
}
