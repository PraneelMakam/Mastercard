package MasterCard.Mastercard.service;

import MasterCard.Mastercard.model.CaseEntity;
import MasterCard.Mastercard.model.TransactionEntity;
import MasterCard.Mastercard.model.CardholderEntity;
import MasterCard.Mastercard.model.MerchantEntity;
import MasterCard.Mastercard.repository.CaseRepository;
import MasterCard.Mastercard.repository.TransactionRepository;
import MasterCard.Mastercard.repository.CardholderRepository;
import MasterCard.Mastercard.repository.MerchantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CaseServiceIntegrationTest {

    @Autowired
    private CaseService caseService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CaseRepository caseRepository;

    @Autowired
    private CardholderRepository cardholderRepository;

    @Autowired
    private MerchantRepository merchantRepository;

    @Test
    @DisplayName("opening a case from a transaction should create a case and link it")
    void openCaseFromTransaction_createsCase() {
        // Arrange:
        // Either use existing demo data from CommandLineRunner
        // or create your own minimal transaction here
        CardholderEntity cardholder = new CardholderEntity("CUST-REF-1", "Test Cardholder");
        cardholder = cardholderRepository.save(cardholder);

        MerchantEntity merchant = new MerchantEntity("MERCH-1", "Test Merchant");
        merchant = merchantRepository.save(merchant);

        TransactionEntity txn = new TransactionEntity();
        txn.setExternalTxnId("IT-TXN-1");
        txn.setCardholder(cardholder);
        txn.setMerchant(merchant);
        txn.setCardToken("test_token");
        txn.setAmount(new BigDecimal("123.45"));
        txn.setCurrency("USD");
        txn.setTxnTimestamp(OffsetDateTime.now());
        txn.setStatus("APPROVED");
        txn.setIsPotentialFraud(true);
        txn = transactionRepository.save(txn);

        // Act:
        // after you implement CaseService.openCaseFromTransaction
        CaseEntity created = caseService.openCaseFromTransaction(txn, "AUTH_FRAUD", (short) 1);

        // Assert:
        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo("OPEN");
        assertThat(created.getCaseType()).isEqualTo("AUTH_FRAUD");
        assertThat(created.getPriority()).isEqualTo((short) 1);

        // Optional: verify link exists via caseTransactionsRepo
        Optional<CaseEntity> foundCase = caseRepository.findById(created.getId());
        assertThat(foundCase).isPresent();
        assertThat(foundCase.get().getCaseNumber()).isNotNull();
    }
}

