package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper db;
    GridView gridView;
    BookAdapter adapter;
    ArrayList<Book> bookList;

    EditText edtSearch;
//    TextView tvTotal;
    ImageView btnAdd, btnMenu;

    DrawerLayout drawerLayout;
    NavigationView navView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        // Drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);

        // ----- Thêm đây: Lấy Header và cập nhật thông tin user -----
        View headerView = navView.getHeaderView(0); // Lấy header đầu tiên
        TextView tvUserName = headerView.findViewById(R.id.tvUserName);
        TextView tvEmail = headerView.findViewById(R.id.tvEmail);
        ImageView imgAvatar = headerView.findViewById(R.id.imgAvatar);

// Lấy dữ liệu từ SharedPreferences
        SharedPreferences sp = getSharedPreferences("USER", MODE_PRIVATE);
        String username = sp.getString("username", "Tên người dùng");
        String email = sp.getString("email", "email@gmail.com");

// Gán vào TextView
        tvUserName.setText(username);
        tvEmail.setText(email);
        imgAvatar.setImageResource(R.drawable.ic_user); // Hoặc load avatar từ URL nếu có



        // Views
        gridView = findViewById(R.id.gridViewBooks);
        edtSearch = findViewById(R.id.edtSearch);
//        tvTotal = findViewById(R.id.tvTotal);
        btnAdd = findViewById(R.id.btnAdd);
        btnMenu = findViewById(R.id.btnMenu);

        // Load dữ liệu sách
        loadData();

        // Nút mở menu
        btnMenu.setOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // Xử lý click menu
        navView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                loadData();
            }
            else if (id == R.id.nav_category) {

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

                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Chọn thể loại")
                        .setItems(categories, (dialog, which) -> {

                            String selected = categories[which];

                            // Lọc sách theo thể loại
                            bookList = db.getBooksByCategory(selected);
                            adapter = new BookAdapter(MainActivity.this, bookList);
                            gridView.setAdapter(adapter);

//                            tvTotal.setText("Tổng sách: " + bookList.size());
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }

            else if (id == R.id.nav_favorite) {

                // Lấy danh sách sách yêu thích (favorite = 1)
                bookList = db.getFavoriteBooks();

                // Cập nhật adapter để hiển thị lên GridView
                adapter = new BookAdapter(MainActivity.this, bookList);
                gridView.setAdapter(adapter);

                // Hiển thị tổng số sách yêu thích
//                tvTotal.setText("Tổng sách yêu thích: " + bookList.size());
            }


            else if (id == R.id.nav_profile) {
                // TODO: trang cá nhân
            }
            else if (id == R.id.nav_logout) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Nút thêm sách
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddBookActivity.class));
        });

        // Tìm kiếm
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                searchBooks(s.toString());
            }
        });
    }

    // Load toàn bộ dữ liệu
    private void loadData() {
        bookList = db.getAllBooks();
        adapter = new BookAdapter(MainActivity.this, bookList);
        gridView.setAdapter(adapter);
//        updateTotal();
    }

    // Tìm kiếm sách
    private void searchBooks(String keyword) {
        bookList = db.searchBooks(keyword);
        adapter = new BookAdapter(MainActivity.this, bookList);
        gridView.setAdapter(adapter);
//        updateTotal();
    }

    // Tổng giá trị sách
//    private void updateTotal() {
//        tvTotal.setText("Tổng giá trị: $" + db.getTotalPrice());
//    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}
