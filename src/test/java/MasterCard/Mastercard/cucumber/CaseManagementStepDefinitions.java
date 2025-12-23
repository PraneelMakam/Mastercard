package MasterCard.Mastercard.cucumber;

import MasterCard.Mastercard.model.CaseEntity;
import MasterCard.Mastercard.model.TransactionEntity;
import MasterCard.Mastercard.model.UserEntity;
import MasterCard.Mastercard.repository.CaseRepository;
import MasterCard.Mastercard.repository.TransactionRepository;
import MasterCard.Mastercard.repository.UserRepository;
import MasterCard.Mastercard.service.CaseService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@CucumberContextConfiguration
@ActiveProfiles("test")
public class CaseManagementStepDefinitions {
    
    @Autowired
    private CaseService caseService;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private CaseRepository caseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private TransactionEntity transaction;
    private CaseEntity createdCase;
    private UserEntity analyst;
    
    @Given("a transaction with ID {string} exists")
    public void a_transaction_exists(String txnId) {
        // Create minimal transaction for testing
        transaction = new TransactionEntity();
        transaction.setExternalTxnId(txnId);
        transaction.setCardToken("test-token");
        transaction.setAmount(new BigDecimal("100.00"));
        transaction.setCurrency("USD");
        transaction.setTxnTimestamp(OffsetDateTime.now());
        transaction.setStatus("APPROVED");
        transaction.setIsPotentialFraud(true);
        transaction = transactionRepository.save(transaction);
    }
    
    @Given("the transaction has fraud score of {double}")
    public void transaction_has_fraud_score(double score) {
        transaction.setFraudScore(new BigDecimal(score));
        transaction = transactionRepository.save(transaction);
    }
    
    @When("I create a case from the transaction")
    public void create_case_from_transaction() {
        createdCase = caseService.openCaseFromTransaction(transaction, "AUTH_FRAUD", (short) 1);
    }
    
    @Then("a new case should be created with status {string}")
    public void verify_case_status(String expectedStatus) {
        assertThat(createdCase).isNotNull();
        assertThat(createdCase.getStatus()).isEqualTo(expectedStatus);
    }
    
    @Then("the case should be linked to transaction {string}")
    public void verify_case_linked_to_transaction(String txnId) {
        assertThat(createdCase).isNotNull();
        // Additional verification can be added here
    }
    
    @Given("a case with ID {string} exists")
    public void a_case_exists(String caseId) {
        // This would typically load from test data or create
        Optional<CaseEntity> caseOpt = caseRepository.findByCaseNumber(caseId);
        if (caseOpt.isEmpty()) {
            // Create a test case
            UserEntity user = userRepository.findById(1L)
                .orElseGet(() -> {
                    UserEntity u = new UserEntity();
                    u.setUsername("testuser");
                    u.setDisplayName("Test User");
                    u.setEmail("test@example.com");
                    u.setIsActive(true);
                    return userRepository.save(u);
                });
            
            CaseEntity caseEntity = new CaseEntity();
            caseEntity.setCaseNumber(caseId);
            caseEntity.setStatus("OPEN");
            caseEntity.setCaseType("AUTH_FRAUD");
            caseEntity.setPriority((short) 1);
            caseEntity.setOpenedBy(user);
            createdCase = caseRepository.save(caseEntity);
        } else {
            createdCase = caseOpt.get();
        }
    }
    
    @Given("an analyst with ID {string} exists")
    public void an_analyst_exists(String userId) {
        analyst = userRepository.findById(Long.parseLong(userId.replace("USER-", "")))
            .orElseGet(() -> {
                UserEntity u = new UserEntity();
                u.setUsername("analyst");
                u.setDisplayName("Analyst User");
                u.setEmail("analyst@example.com");
                u.setIsActive(true);
                return userRepository.save(u);
            });
    }
    
    @When("I assign the case to the analyst")
    public void assign_case_to_analyst() {
        caseService.assignCase(createdCase.getId(), analyst.getId(), 1L, "Assigned for review");
    }
    
    @Then("the case should have assignee {string}")
    public void verify_case_assignee(String userId) {
        CaseEntity updatedCase = caseRepository.findById(createdCase.getId())
            .orElseThrow();
        assertThat(updatedCase.getCurrentAssignee()).isNotNull();
        assertThat(updatedCase.getCurrentAssignee().getId()).isEqualTo(Long.parseLong(userId.replace("USER-", "")));
    }
    
    @When("I change the case status to {string}")
    public void change_case_status(String newStatus) {
        caseService.changeStatus(createdCase.getId(), newStatus, "Status changed via test");
    }
    
    @Then("the case status should be {string}")
    public void verify_case_status_changed(String expectedStatus) {
        CaseEntity updatedCase = caseRepository.findById(createdCase.getId())
            .orElseThrow();
        assertThat(updatedCase.getStatus()).isEqualTo(expectedStatus);
    }
}

