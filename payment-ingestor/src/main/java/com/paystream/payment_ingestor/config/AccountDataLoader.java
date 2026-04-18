package com.paystream.payment_ingestor.config;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.paystream.payment_ingestor.entity.Account;
import com.paystream.payment_ingestor.repository.AccountRepository;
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

    // Manually declaring logger — avoids Lombok @Slf4j dependency
    private static final Logger log =
            LoggerFactory.getLogger(AccountDataLoader.class);

    private final AccountRepository accountRepository;

    public AccountDataLoader(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        if (accountRepository.count() > 0) {
            log.info("Accounts already seeded — skipping DataLoader");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        InputStream is = new ClassPathResource("accounts.json").getInputStream();

        // Read as intermediate DTO first to handle field name mapping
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
        log.info("Seeded {} accounts into MySQL", accounts.size());
    }

    // Private inner class — maps exactly to accounts.json field names
    // @JsonIgnoreProperties ignores the _note field on Sandra's record
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class AccountJson {

        @JsonProperty("accountId")
        public String accountId;

        @JsonProperty("accountName")
        public String accountName;

        @JsonProperty("accountType")
        public String accountType;

        @JsonProperty("status")
        public String status;

        @JsonProperty("currency")
        public String currency;

        @JsonProperty("openedDate")
        public LocalDate openedDate;
    }
}