package com.example.bankingapplication.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Component
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long accountNo;

    String holderName;
    String accountType;

    String branch;
    double balance;
    long phoneNo;
    long aadharNo;
    String address;
    String password;
    String email;

    @Version
    long version;
    public Account(String holderName, String accountType, String branch, double balance,String email, long phoneNo, long aadharNo, String address,String password) {
        this.holderName = holderName;
        this.email=email;
        this.accountType = accountType;
        this.branch = branch;
        this.balance = balance;
        this.phoneNo = phoneNo;
        this.aadharNo = aadharNo;
        this.address = address;
        this.password = password;
    }

}
