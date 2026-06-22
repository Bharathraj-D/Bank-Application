package com.example.bankingapplication.Service;


import com.example.bankingapplication.DTO.LoginMessageDTO;
import com.example.bankingapplication.DTO.TransactionCreate;
import com.example.bankingapplication.DTO.TransactionDetails;
import com.example.bankingapplication.DTO.TransactionMessageDTO;
import com.example.bankingapplication.Models.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MessageService {
    @Autowired
   private KafkaTemplate<String, TransactionMessageDTO> transactionMessageKafkaTemplate;
   @Autowired
    private KafkaTemplate<String, LoginMessageDTO> loginMessageKafkaTemplate;
    public void sendLoginAlert(LoginMessageDTO loginMessageDTO){
        try{
        loginMessageKafkaTemplate.send("login","logins",loginMessageDTO);
    } catch (Exception e) {
            System.out.println("message not sended"+e.getMessage());
    }
        System.out.println("message sended");
    }
    public void sendTransactionAlert(TransactionMessageDTO transactionMessageDTO){
        transactionMessageKafkaTemplate.send("transaction", "transactions", transactionMessageDTO);
        System.out.println("message sended");
    }
    public void sendTransactionAlertMessage(Account sender,Account receiver,double amount){
       if(sender==null||receiver==null){
           System.out.println("Msg not send");
           return;
       }
        String accNo="********"+String.valueOf(sender.getAccountNo()).substring(8);
        String type="debit";
        String email= sender.getEmail();
        TransactionMessageDTO transactionMessageDTO1=new TransactionMessageDTO(accNo,email,amount,type, LocalDateTime.now());
        accNo="********"+String.valueOf(receiver.getAccountNo()).substring(8);
        type="credit";
        email= receiver.getEmail();
        TransactionMessageDTO transactionMessageDTO2=new TransactionMessageDTO(accNo,email,amount,type,LocalDateTime.now());
        sendTransactionAlert(transactionMessageDTO1);
        sendTransactionAlert(transactionMessageDTO2);
    }
}
