package com.example.bankingapplication.Mappers;

import com.example.bankingapplication.DTO.AccountSend;
import com.example.bankingapplication.Models.Account;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-09T06:41:36+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 26.0.1 (Oracle Corporation)"
)
@Component
public class AccountMapperImpl implements AccountMapper {

    @Override
    public AccountSend accountToAccountSend(Account account) {
        if ( account == null ) {
            return null;
        }

        AccountSend accountSend = new AccountSend();

        accountSend.setPhoneNo( AccountMapper.maskPhoneNo( account.getPhoneNo() ) );
        accountSend.setAadharNo( AccountMapper.maskAadharNo( account.getAadharNo() ) );
        accountSend.setHolderName( account.getHolderName() );
        accountSend.setAccountType( account.getAccountType() );
        accountSend.setBranch( account.getBranch() );
        accountSend.setBalance( account.getBalance() );
        accountSend.setAddress( account.getAddress() );

        return accountSend;
    }
}
