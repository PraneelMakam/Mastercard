package MasterCard.Mastercard.graphql;

import MasterCard.Mastercard.model.CaseEntity;
import MasterCard.Mastercard.model.TransactionEntity;
import MasterCard.Mastercard.model.UserEntity;
import MasterCard.Mastercard.repository.CaseRepository;
import MasterCard.Mastercard.repository.CaseTransactionRepository;
import MasterCard.Mastercard.repository.TransactionRepository;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CaseQueryResolver implements GraphQLQueryResolver {
    
    private final CaseRepository caseRepository;
    private final TransactionRepository transactionRepository;
    private final CaseTransactionRepository caseTransactionRepository;
    
    public CaseQueryResolver(
            CaseRepository caseRepository,
            TransactionRepository transactionRepository,
            CaseTransactionRepository caseTransactionRepository) {
        this.caseRepository = caseRepository;
        this.transactionRepository = transactionRepository;
        this.caseTransactionRepository = caseTransactionRepository;
    }
    
    public Case getCase(Long id) {
        return caseRepository.findById(id)
            .map(this::toGraphQLCase)
            .orElse(null);
    }
    
    public List<Case> getCases(String status, Long assigneeId) {
        if (status != null) {
            return caseRepository.findByStatus(status).stream()
                .map(this::toGraphQLCase)
                .collect(Collectors.toList());
        }
        if (assigneeId != null) {
            return caseRepository.findByCurrentAssignee_Id(assigneeId).stream()
                .map(this::toGraphQLCase)
                .collect(Collectors.toList());
        }
        return caseRepository.findAll().stream()
            .map(this::toGraphQLCase)
            .collect(Collectors.toList());
    }
    
    public Transaction getTransaction(Long id) {
        return transactionRepository.findById(id)
            .map(this::toGraphQLTransaction)
            .orElse(null);
    }
    
    public List<Transaction> getTransactions(String cardToken) {
        if (cardToken != null) {
            return transactionRepository.findByCardToken(cardToken).stream()
                .map(this::toGraphQLTransaction)
                .collect(Collectors.toList());
        }
        return transactionRepository.findAll().stream()
            .map(this::toGraphQLTransaction)
            .collect(Collectors.toList());
    }
    
    private Case toGraphQLCase(CaseEntity entity) {
        Case graphQLCase = new Case();
        graphQLCase.setId(entity.getId().toString());
        graphQLCase.setCaseNumber(entity.getCaseNumber());
        graphQLCase.setStatus(entity.getStatus());
        graphQLCase.setCaseType(entity.getCaseType());
        graphQLCase.setPriority(entity.getPriority().intValue());
        graphQLCase.setOpenedBy(toGraphQLUser(entity.getOpenedBy()));
        if (entity.getCurrentAssignee() != null) {
            graphQLCase.setCurrentAssignee(toGraphQLUser(entity.getCurrentAssignee()));
        }
        graphQLCase.setCreatedAt(entity.getCreatedAt().toString());
        graphQLCase.setUpdatedAt(entity.getUpdatedAt().toString());
        
        // Load transactions
        List<Transaction> transactions = caseTransactionRepository.findByCaseId(entity.getId()).stream()
            .map(ct -> transactionRepository.findById(ct.getTransactionId()))
            .filter(java.util.Optional::isPresent)
            .map(java.util.Optional::get)
            .map(this::toGraphQLTransaction)
            .collect(Collectors.toList());
        graphQLCase.setTransactions(transactions);
        
        return graphQLCase;
    }
    
    private Transaction toGraphQLTransaction(TransactionEntity entity) {
        Transaction transaction = new Transaction();
        transaction.setId(entity.getId().toString());
        transaction.setExternalTxnId(entity.getExternalTxnId());
        transaction.setAmount(entity.getAmount().doubleValue());
        transaction.setCurrency(entity.getCurrency());
        transaction.setStatus(entity.getStatus());
        if (entity.getFraudScore() != null) {
            transaction.setFraudScore(entity.getFraudScore().doubleValue());
        }
        transaction.setCardToken(entity.getCardToken());
        transaction.setTxnTimestamp(entity.getTxnTimestamp().toString());
        return transaction;
    }
    
    private User toGraphQLUser(UserEntity entity) {
        User user = new User();
        user.setId(entity.getId().toString());
        user.setUsername(entity.getUsername());
        user.setDisplayName(entity.getDisplayName());
        user.setEmail(entity.getEmail());
        return user;
    }
}

