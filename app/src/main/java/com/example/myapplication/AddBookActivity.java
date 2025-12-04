package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class AddBookActivity extends AppCompatActivity {

    EditText edtTitle, edtAuthor, edtPrice;
    Spinner spCategory;
    Button btnSave, btnCancel;
    DatabaseHelper db;

    boolean isEditMode = false;
    int bookId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        db = new DatabaseHelper(this);

        edtTitle  = findViewById(R.id.edtTitle);
        edtAuthor = findViewById(R.id.edtAuthor);
        spCategory = findViewById(R.id.spCategory);
        edtPrice = findViewById(R.id.edtPrice);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // ============================================================
        // ⭐ TẠO DANH SÁCH THỂ LOẠI
        // ============================================================
        String[] categories = {
                "Tiểu thuyết",
                "Truyện tranh",
                "Khoa học",
                "Kinh tế",
                "Lập trình",
                "Tâm lý",
                "Học ngoại ngữ",
                "Kỹ năng sống"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );
        spCategory.setAdapter(adapter);

        // ============================================================
        // ⭐ KIỂM TRA XEM CÓ ĐANG Ở CHẾ ĐỘ EDIT HAY KHÔNG
        // ============================================================
        if (getIntent().getBooleanExtra("edit_mode", false)) {
            isEditMode = true;

            bookId = getIntent().getIntExtra("book_id", -1);
            String title = getIntent().getStringExtra("title");
            String author = getIntent().getStringExtra("author");
            String category = getIntent().getStringExtra("category");
            double price = getIntent().getDoubleExtra("price", 0);

            edtTitle.setText(title);
            edtAuthor.setText(author);
            edtPrice.setText(String.valueOf(price));

            // Set Spinner đúng category
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(category)) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            btnSave.setText("Cập nhật");
        }

        // ============================================================
        // ⭐ NÚT LƯU (THÊM MỚI HOẶC CẬP NHẬT)
        // ============================================================
        btnSave.setOnClickListener(v -> {

            String title = edtTitle.getText().toString().trim();
            String author = edtAuthor.getText().toString().trim();
            String priceStr = edtPrice.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ!", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            String category = spCategory.getSelectedItem().toString();

            if (!isEditMode) {
                // ================================
                // ⭐ THÊM MỚI
                // ================================
                Book book = new Book(0, title, author, category, price, 0);
                db.addBook(book);
                Toast.makeText(this, "Thêm thành công!", Toast.LENGTH_SHORT).show();
            } else {
                // ================================
                // ⭐ CẬP NHẬT
                // ================================
                Book book = new Book(bookId, title, author, category, price, 0);
                db.updateBook(book);
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            }

            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
