package com.example.myapplication;

public class Renter {

    public int id;
    public int bookId;
    public String name;
    public String phone;
    public String address;
    public String startDate;
    public String endDate;
    public double payment;

    public Renter() {}

    public Renter(int id, int bookId, String name, String phone, String address,
                  String startDate, String endDate, double payment) {

        this.id = id;
        this.bookId = bookId;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.startDate = startDate;
        this.endDate = endDate;
        this.payment = payment;
    }

    // Getter + Setter đầy đủ
    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public double getPayment() { return payment; }

    public void setId(int id) { this.id = id; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public void setPayment(double payment) { this.payment = payment; }

    @Override
    public String toString() {
        return  "Tên: " + name +
                "\nSĐT: " + phone +
                "\nĐịa chỉ: " + address +
                "\nNgày thuê: " + startDate +
                "\nNgày trả: " + endDate +
                "\nTiền thuê: " + payment;
    }

}
