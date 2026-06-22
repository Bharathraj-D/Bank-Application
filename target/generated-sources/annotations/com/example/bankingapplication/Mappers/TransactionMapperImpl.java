package com.example.bankingapplication.Mappers;

import com.example.bankingapplication.DTO.TransactionDTO;
import com.example.bankingapplication.Models.Transactions;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-09T06:41:36+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 26.0.1 (Oracle Corporation)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public TransactionDTO transactionToTransactionDTO(Transactions transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionDTO transactionDTO = new TransactionDTO();

        transactionDTO.setTransactionId( transaction.getTransactionId() );
        transactionDTO.setType( transaction.getType() );
        transactionDTO.setAmount( transaction.getAmount() );

        return transactionDTO;
    }
}
