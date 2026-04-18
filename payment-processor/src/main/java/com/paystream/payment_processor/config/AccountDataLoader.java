package com.paystream.payment_processor.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paystream.payment_processor.entity.Account;
import com.paystream.payment_processor.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
public class AccountDataLoader implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AccountDataLoader.class);

    private final AccountRepository accountRepository;

    public AccountDataLoader(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (accountRepository.count() > 0) {
            log.info("Accounts already seeded — skipping");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        InputStream is = new ClassPathResource("accounts.json")
                .getInputStream();

        AccountJson[] raw = mapper.readValue(is, AccountJson[].class);

        List<Account> accounts = Arrays.stream(raw)
                .map(a -> Account.builder()
                        .accountId(a.accountId)
                        .accountName(a.accountName)
                        .accountType(a.accountType)
                        .status(a.status)
                        .currency(a.currency)
                        .openedDate(a.openedDate)
                        .build())
                .toList();

        accountRepository.saveAll(accounts);
        log.info("Seeded {} accounts into processor MySQL", accounts.size());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class AccountJson {
        @JsonProperty("accountId")   public String accountId;
        @JsonProperty("accountName") public String accountName;
        @JsonProperty("accountType") public String accountType;
        @JsonProperty("status")      public String status;
        @JsonProperty("currency")    public String currency;
        @JsonProperty("openedDate")  public LocalDate openedDate;
    }
}