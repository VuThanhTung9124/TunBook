package com.example.myapplication;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class BookDetailActivity extends AppCompatActivity {

    TextView tvDetailTitle, tvDetailAuthor, tvDetailCategory, tvDetailPrice;
    EditText search;
    ImageView btbadd;
    Button timkiem;

    ArrayList<Renter> renterArrayList;
    ArrayAdapter<Renter> arrayAdapter;
    ListView lv;
    ImageView btnBack;

    DatabaseHelper db;
    int bookId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        db = new DatabaseHelper(this);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailAuthor = findViewById(R.id.tvDetailAuthor);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailPrice = findViewById(R.id.tvDetailPrice);
        lv = findViewById(R.id.listRenters);
        btbadd = findViewById(R.id.btnAddRenter);
        search = findViewById(R.id.edtSearchRenter);
        timkiem = findViewById(R.id.btnSearchRenter);
        btnBack = findViewById(R.id.btnBack);



        // Lấy book_id khi bấm Xem Ngay
        bookId = getIntent().getIntExtra("book_id", -1);

        // Load thông tin sách
        String title = getIntent().getStringExtra("title");
        String author = getIntent().getStringExtra("author");
        String category = getIntent().getStringExtra("category");
        double price = getIntent().getDoubleExtra("price", 0);

        tvDetailTitle.setText(title);
        tvDetailAuthor.setText("Tác giả: " + author);
        tvDetailCategory.setText("Thể loại: " + category);
        tvDetailPrice.setText("$" + price);

        // Load danh sách renter từ database
        renterArrayList = db.getRentersByBookId(bookId);
        arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, renterArrayList);
        lv.setAdapter(arrayAdapter);

        // -------------------------------- BẤM CHỌN 1 NGƯỜI THUÊ --------------------------------
        lv.setOnItemClickListener((adapterView, view, position, id) -> {

            Renter r = renterArrayList.get(position);

            new AlertDialog.Builder(BookDetailActivity.this)
                    .setTitle("Thao tác")
                    .setMessage(r.toString())

                    .setPositiveButton("Sửa", (dialog, which) -> {

                        Intent intent = new Intent(BookDetailActivity.this, AddRenter.class);

                        intent.putExtra("edit", true);
                        intent.putExtra("renter_id", r.getId());

                        intent.putExtra("name", r.getName());
                        intent.putExtra("phone", r.getPhone());
                        intent.putExtra("address", r.getAddress());
                        intent.putExtra("start", r.getStartDate());
                        intent.putExtra("end", r.getEndDate());

                        intent.putExtra("book_id", bookId);

                        startActivityForResult(intent, 200);
                    })

                    .setNegativeButton("Xóa", (dialog, which) -> {

                        new AlertDialog.Builder(BookDetailActivity.this)
                                .setTitle("Xác nhận xóa")
                                .setMessage("Bạn chắc chắn muốn xóa người thuê này?")
                                .setNegativeButton("Hủy", null)
                                .setPositiveButton("Xóa", (d, w) -> {
                                    db.deleteRenter(r.getId());
                                    loadRenters();
                                })
                                .show();
                    })
                    .show();
        });

        // -------------------------------- Thêm người thuê --------------------------------
        btbadd.setOnClickListener(view -> {
            Intent intent = new Intent(BookDetailActivity.this, AddRenter.class);
            intent.putExtra("book_id", bookId);
            startActivityForResult(intent, 100);
        });

        timkiem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String du_lieu_tim_kiem = search.getText().toString().trim();

                if (du_lieu_tim_kiem.isEmpty()) {
                    loadRenters();
                    return;
                }

                ArrayList<Renter> ketQua = new ArrayList<>();

                for (int i = 0; i < renterArrayList.size(); i++) {
                    Renter r = renterArrayList.get(i);

                    if (r.getPhone().contains(du_lieu_tim_kiem) && du_lieu_tim_kiem.equals(r.getPhone())) {
                        ketQua.add(r);
                    }
                }


                arrayAdapter = new ArrayAdapter<>(BookDetailActivity.this,
                        android.R.layout.simple_list_item_1,
                        ketQua);

                lv.setAdapter(arrayAdapter);

                if (ketQua.size() == 0) {
                    Toast.makeText(BookDetailActivity.this, "Không tìm thấy người thuê", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });




    }

    // Hàm reload list renter
    private void loadRenters() {
        renterArrayList.clear();
        renterArrayList.addAll(db.getRentersByBookId(bookId));
        arrayAdapter.notifyDataSetChanged();
    }

    // -------------------------------- NHẬN KẾT QUẢ TRẢ VỀ --------------------------------
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            loadRenters();
        }
    }
}
