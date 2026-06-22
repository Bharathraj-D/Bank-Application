package com.example.bankingapplication.Mappers;

import com.example.bankingapplication.DTO.AccountDTO;
import com.example.bankingapplication.DTO.AccountSend;
import com.example.bankingapplication.Models.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;
@Mapper(componentModel = "spring")
public interface AccountMapper {
    @Mapping(source="phoneNo",target = "phoneNo",qualifiedByName = "maskPhoneNo")
    @Mapping(source="aadharNo",target = "aadharNo",qualifiedByName = "maskAadharNo")
    AccountSend accountToAccountSend(Account account);
    @Named("maskPhoneNo")
    static  String maskPhoneNo(long phoneNo) {
        return "******"+String.valueOf(phoneNo).substring(6);
    }
    @Named("maskAadharNo")
    static  String maskAadharNo(long aadharNo) {
        return "********"+String.valueOf(aadharNo).substring(6);
    }
}
