package com.example.bankingapplication.Service;
import com.example.bankingapplication.DTO.*;
import com.example.bankingapplication.Mappers.AccountMapper;
import com.example.bankingapplication.Models.Account;
import com.example.bankingapplication.Models.Transactions;
import com.example.bankingapplication.Repository.AccountRepository;
import org.springframework.transaction.annotation.Transactional;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class AccountServices {
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Autowired
    AccountRepository ar;
    @Autowired
    TransactionsServices tr;
    @Autowired
    MessageService messageService;
    @Transactional
    public ResponseEntity<HttpStatus> createAccount(AccountDTO DTO) {
        Account acc=ar.findByDetails(DTO.getPhoneNo(),DTO.getAadharNo());
        if(acc==null) {
            System.out.println(DTO.getHolderName().substring(0,4).trim()+String.valueOf(DTO.getAadharNo()).substring(0,4));
        String password=passwordEncoder.encode(DTO.getHolderName().substring(0,4).trim()+String.valueOf(DTO.getAadharNo()).substring(0,4));
            Account account = new Account(DTO.getHolderName(), DTO.getAccountType(), DTO.getBranch(), DTO.getBalance(), DTO.getEmail(), DTO.getPhoneNo(), DTO.getAadharNo(), DTO.getAddress(),password);
            ar.save(account);
            return new ResponseEntity<>(HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    @Transactional
    public List<Account> getTheAccounts() {
        return ar.findAll();
    }
    @Transactional
    public ResponseEntity<HttpStatus> deleteAccount(long accountNo) {
        ar.deleteById(accountNo);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }
    @Autowired
    AccountMapper accountMapper;
    @Transactional
    public ResponseEntity<AccountSend> getAccount(AccountCheck accountCheck) {
        Account account= ar.findById(accountCheck.getAccountNo()).orElse(null);
        if(account==null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        boolean check=passwordEncoder.matches(accountCheck.getPassword(),account.getPassword());
        if(check) {
            AccountMapper accountMapper= Mappers.getMapper(AccountMapper.class);
            AccountSend DTO=accountMapper.accountToAccountSend(account);
            String accNo="********"+String.valueOf(account.getAccountNo()).substring(8);
            LoginMessageDTO loginMessageDTO=new LoginMessageDTO(accNo,account.getEmail(),LocalDateTime.now());
            messageService.sendLoginAlert(loginMessageDTO);
            return new ResponseEntity<>(DTO, HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @Transactional
    public ResponseEntity<HttpStatus> makeTransaction(TransactionDetails transaction) {
        if (transaction.getAmount()<= 0) {
            throw new RuntimeException("Invalid Amount");
        }
      long accountNo=transaction.getAccNo();
      String type=transaction.getType();
      double amount=transaction.getAmount();
      Account account=ar.findById(accountNo).orElse(null);
      if(account==null) {
          throw new RuntimeException("Account Not Found");
      }
      else{
      if(type.equalsIgnoreCase("Withdrawal")) {
          if(account.getBalance()>=amount) {
          account.setBalance(account.getBalance()-amount);
          double balance=account.getBalance();
          Transactions transactions=new Transactions(type,accountNo,0,amount,balance,0);
          ar.save(account);
          tr.saveTransaction(transactions);
          }
          else{
              throw new RuntimeException("Not Enough balance in account");
          }
      }else if(type.equalsIgnoreCase("Deposit")) {
          account.setBalance(account.getBalance()+amount);
          double balance=account.getBalance();
          Transactions transactions=new Transactions(type,0,accountNo,amount,0,balance);
          ar.save(account);
          tr.saveTransaction(transactions);
      }
      else{
          throw new RuntimeException("Invalid Transaction");
      }
      return new ResponseEntity<>(HttpStatus.OK);
    }}
    @Transactional
    public ResponseEntity<HttpStatus> makeATransaction(TransactionCreate trans) {
        if (trans.getAmount() <= 0) {
            throw new RuntimeException("Invalid Amount");
        }
        if (trans.getSenderId()==trans.getReceiverId()) {
            throw new RuntimeException("Invalid Account");
        }
        Account sender=ar.findById(trans.getSenderId()).orElse(null);
        Account receiver=ar.findById(trans.getReceiverId()).orElse(null);
        if(sender==null||receiver==null) {
            throw new RuntimeException("Invalid Account");
        }
        else if(sender.getBalance()<trans.getAmount()) {
            throw  new RuntimeException("Not Enough Balance");
        }
        sender.setBalance(sender.getBalance()-trans.getAmount());
        receiver.setBalance(receiver.getBalance()+trans.getAmount());
        ar.save(sender);
        ar.save(receiver);
       Transactions transactions = new Transactions("Online Transaction", trans.getSenderId(),trans.getReceiverId(), trans.getAmount(),sender.getBalance(),receiver.getBalance());
           tr.saveTransaction(transactions);
       return new ResponseEntity<>(HttpStatus.OK);
    }
    @Transactional
    public ResponseEntity<String> makeOnlineTransaction(TransactionCreate trans){
        try{
            makeATransaction(trans);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
        messageService.sendTransactionAlertMessage(ar.findById(trans.getSenderId()).orElse(null),ar.findById(trans.getReceiverId()).orElse(null),trans.getAmount());
        return new ResponseEntity<>("Transaction SuccessFull",HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<String> makeBankTransaction(TransactionDetails transactionDetails){
        try{
            makeTransaction(transactionDetails);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
        if(transactionDetails.getType().equalsIgnoreCase("Withdraw"))
        {
            String accNo="********"+String.valueOf(transactionDetails.getAccNo()).substring(8);
            String email= ar.findById(transactionDetails.getAccNo()).orElse(null).getEmail();
            String type=(transactionDetails.getType().equalsIgnoreCase("withdraw"))?"deposit":"credit";
            TransactionMessageDTO transactionMessageDTO=new TransactionMessageDTO(accNo,email,transactionDetails.getAmount(),type,LocalDateTime.now());
            messageService.sendTransactionAlert(transactionMessageDTO);
        }
        return new ResponseEntity<>(transactionDetails.getType()+" Successfull",HttpStatus.OK);
    }
    public Account getAccountById(long accNo){
        return ar.findById(accNo).orElse(null);
    }
}

