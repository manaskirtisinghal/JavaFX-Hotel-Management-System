package model;

import java.time.LocalDate;

public class Booking
{
    private int roomNumber;
    private String customerName;
    private String status;

    // NEW FIELDS
    private String email;
    private String phone;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int nights;
    private int guests;
    private double totalAmount;

    // OLD CONSTRUCTOR (DO NOT REMOVE)
    public Booking(int roomNumber, String customerName, String status)
    {
        this.roomNumber = roomNumber;
        this.customerName = customerName;
        this.status = status;
    }

    // NEW CONSTRUCTOR
    public Booking(int roomNumber, String customerName, String email,
                   String phone, LocalDate checkIn, LocalDate checkOut,
                   int nights, int guests, double totalAmount, String status)
    {
        this.roomNumber = roomNumber;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.guests = guests;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    // GETTERS & SETTERS

    public int getRoomNumber()
    {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber)
    {
        this.roomNumber = roomNumber;
    }

    public String getCustomerName()
    {
        return customerName;
    }

    public void setCustomerName(String customerName)
    {
        this.customerName = customerName;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public LocalDate getCheckIn()
    {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn)
    {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut()
    {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut)
    {
        this.checkOut = checkOut;
    }

    public int getNights()
    {
        return nights;
    }

    public void setNights(int nights)
    {
        this.nights = nights;
    }

    public int getGuests()
    {
        return guests;
    }

    public void setGuests(int guests)
    {
        this.guests = guests;
    }

    public double getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount)
    {
        this.totalAmount = totalAmount;
    }
}