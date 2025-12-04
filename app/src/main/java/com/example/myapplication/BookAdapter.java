package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class BookAdapter extends BaseAdapter {

    Context context;
    ArrayList<Book> list;

    public BookAdapter(Context context, ArrayList<Book> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_book_card, parent, false);
        }

        Book b = list.get(position);

        // ------- ÁNH XẠ VIEW -------
        TextView tvTitleTop = convertView.findViewById(R.id.tvTitleTop);
        TextView tvTitle = convertView.findViewById(R.id.tvTitle);
        TextView tvAuthor = convertView.findViewById(R.id.tvAuthor);
        TextView tvCategory = convertView.findViewById(R.id.tvCategory);
        TextView tvPrice = convertView.findViewById(R.id.tvPrice);

        ImageView btnFavorite = convertView.findViewById(R.id.btnFavorite);
        ImageView btnEdit = convertView.findViewById(R.id.btnEdit);
        ImageView btnDelete = convertView.findViewById(R.id.btnDelete);

        Button btnView = convertView.findViewById(R.id.btnView);

        // ------- GÁN DỮ LIỆU -------
        tvTitleTop.setText(b.getTitle());

        // Lấy số lượng người thuê từ database
        DatabaseHelper db = new DatabaseHelper(context);
        int soNguoiThue = db.getRentersByBookId(b.getId()).size();
        tvTitle.setText("Số người thuê: " + soNguoiThue); // HIỂN THỊ SỐ NGƯỜI THUÊ

        tvAuthor.setText("Tác giả: " + b.getAuthor());
        tvCategory.setText("Thể loại: " + b.getCategory());
        tvPrice.setText("$" + b.getPrice());

        // =============================================================
        // ⭐ HIỂN THỊ ICON YÊU THÍCH THEO TRẠNG THÁI
        // =============================================================
        if (b.getFavorite() == 1) {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            btnFavorite.setColorFilter(0xFFFFB300); // vàng
        } else {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
            btnFavorite.setColorFilter(0xFFAAAAAA); // xám
        }

        // =============================================================
        // ⭐ NÚT EDIT → MỞ AddBookActivity (CHẾ ĐỘ SỬA)
        // =============================================================
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddBookActivity.class);

            intent.putExtra("edit_mode", true);
            intent.putExtra("book_id", b.getId());
            intent.putExtra("title", b.getTitle());
            intent.putExtra("author", b.getAuthor());
            intent.putExtra("category", b.getCategory());
            intent.putExtra("price", b.getPrice());

            context.startActivity(intent);
        });

        // =============================================================
        // ⭐ NÚT DELETE → XÓA SÁCH
        // =============================================================
        btnDelete.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(context)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa sách \"" + b.getTitle() + "\" không?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        DatabaseHelper dbDel = new DatabaseHelper(context);
                        dbDel.deleteBook(b.getId());

                        list.remove(position);
                        notifyDataSetChanged();
                    })
                    .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        // =============================================================
        // ⭐ NÚT YÊU THÍCH (TOGGLE)
        // =============================================================
        btnFavorite.setOnClickListener(v -> {
            DatabaseHelper dbFav = new DatabaseHelper(context);
            int newState = (b.getFavorite() == 1) ? 0 : 1;
            b.setFavorite(newState);
            dbFav.updateBook(b);

            if (newState == 1) {
                btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
                btnFavorite.setColorFilter(0xFFFFB300);
            } else {
                btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
                btnFavorite.setColorFilter(0xFFAAAAAA);
            }

            notifyDataSetChanged();
        });

        // =============================================================
        // ⭐ NÚT XEM CHI TIẾT
        // =============================================================
        btnView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookDetailActivity.class);
            intent.putExtra("book_id", b.getId());      // ★ QUAN TRỌNG!
            intent.putExtra("title", b.getTitle());
            intent.putExtra("author", b.getAuthor());
            intent.putExtra("category", b.getCategory());
            intent.putExtra("price", b.getPrice());

            context.startActivity(intent);
        });

        return convertView;
    }
}
