package MasterCard.Mastercard.service;

import MasterCard.Mastercard.model.*;
import MasterCard.Mastercard.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class CaseServiceImpl implements CaseService {
    
    private static final Logger logger = LoggerFactory.getLogger(CaseServiceImpl.class);
    
    private final CaseRepository caseRepository;
    private final CaseTransactionRepository caseTransactionRepository;
    private final CaseNoteRepository caseNoteRepository;
    private final CaseAssignmentRepository caseAssignmentRepository;
    private final UserRepository userRepository;
    
    public CaseServiceImpl(
            CaseRepository caseRepository,
            CaseTransactionRepository caseTransactionRepository,
            CaseNoteRepository caseNoteRepository,
            CaseAssignmentRepository caseAssignmentRepository,
            UserRepository userRepository) {
        this.caseRepository = caseRepository;
        this.caseTransactionRepository = caseTransactionRepository;
        this.caseNoteRepository = caseNoteRepository;
        this.caseAssignmentRepository = caseAssignmentRepository;
        this.userRepository = userRepository;
    }
    
    @Override
    @Cacheable(value = "cases", key = "#id")
    public Optional<CaseEntity> findById(Long id) {
        return caseRepository.findById(id);
    }
    
    @Override
    @CacheEvict(value = "cases", allEntries = true)
    public CaseEntity openCaseFromTransaction(TransactionEntity transaction, String caseType, Short priority) {
        MDC.put("transactionId", transaction.getExternalTxnId());
        MDC.put("caseType", caseType);
        
        logger.info("Opening case from transaction: transactionId={}, caseType={}, priority={}", 
            transaction.getId(), caseType, priority);
        
        try {
            // Generate unique case number
            String caseNumber = "CASE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            // Get system user or default user (in production, get from security context)
            UserEntity openedBy = userRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Default user not found"));
            
            CaseEntity caseEntity = new CaseEntity();
            caseEntity.setCaseNumber(caseNumber);
            caseEntity.setStatus("OPEN");
            caseEntity.setCaseType(caseType);
            caseEntity.setPriority(priority);
            caseEntity.setOpenedBy(openedBy);
            caseEntity.setCreatedAt(OffsetDateTime.now());
            caseEntity.setUpdatedAt(OffsetDateTime.now());
            
            caseEntity = caseRepository.save(caseEntity);
            
            // Link transaction to case
            CaseTransactionEntity caseTransaction = new CaseTransactionEntity();
            caseTransaction.setCaseId(caseEntity.getId());
            caseTransaction.setTransactionId(transaction.getId());
            caseTransaction.setLinkType("PRIMARY");
            caseTransactionRepository.save(caseTransaction);
            
            logger.info("Case created successfully: caseId={}, caseNumber={}", 
                caseEntity.getId(), caseEntity.getCaseNumber());
            
            return caseEntity;
        } catch (Exception e) {
            logger.error("Failed to create case", e);
            throw new RuntimeException("Failed to create case", e);
        } finally {
            MDC.clear();
        }
    }
    
    @Override
    @CacheEvict(value = "cases", key = "#caseId")
    public CaseEntity changeStatus(Long caseId, String newStatus, String comment) {
        return caseRepository.findById(caseId).map(caseEntity -> {
            String oldStatus = caseEntity.getStatus();
            
            // Pattern matching with switch expressions (Java 18+)
            String action = switch (newStatus) {
                case "OPEN" -> "Case opened";
                case "UNDER_REVIEW" -> "Case under review";
                case "RESOLVED" -> "Case resolved";
                case "CLOSED" -> "Case closed";
                default -> "Status changed";
            };
            
            caseEntity.setStatus(newStatus);
            caseEntity.setUpdatedAt(OffsetDateTime.now());
            
            // Record pattern for event logging (Java 18+)
            record StatusChange(String caseId, String oldStatus, String newStatus, String action) {}
            StatusChange change = new StatusChange(caseId.toString(), oldStatus, newStatus, action);
            
            logger.info("Case status changed: {}", change);
            
            // Add note if comment provided
            if (comment != null && !comment.isEmpty()) {
                UserEntity systemUser = userRepository.findById(1L)
                    .orElseThrow(() -> new RuntimeException("System user not found"));
                addNote(caseId, systemUser.getId(), comment, "INTERNAL");
            }
            
            return caseRepository.save(caseEntity);
        }).orElseThrow(() -> new RuntimeException("Case not found: " + caseId));
    }
    
    @Override
    @CacheEvict(value = "cases", key = "#caseId")
    public CaseEntity assignCase(Long caseId, Long assigneeUserId, Long assignedByUserId, String comment) {
        return caseRepository.findById(caseId).map(caseEntity -> {
            UserEntity assignee = userRepository.findById(assigneeUserId)
                .orElseThrow(() -> new RuntimeException("Assignee not found: " + assigneeUserId));
            UserEntity assignedBy = userRepository.findById(assignedByUserId)
                .orElseThrow(() -> new RuntimeException("Assigned by user not found: " + assignedByUserId));
            
            // Create assignment record
            CaseAssignmentEntity assignment = new CaseAssignmentEntity();
            assignment.setCaseEntity(caseEntity);
            assignment.setAssignedTo(assignee);
            assignment.setAssignedBy(assignedBy);
            assignment.setAssignedAt(OffsetDateTime.now());
            caseAssignmentRepository.save(assignment);
            
            // Update case
            caseEntity.setCurrentAssignee(assignee);
            caseEntity.setUpdatedAt(OffsetDateTime.now());
            
            // Add note if comment provided
            if (comment != null && !comment.isEmpty()) {
                addNote(caseId, assignedByUserId, comment, "INTERNAL");
            }
            
            logger.info("Case assigned: caseId={}, assigneeId={}", caseId, assigneeUserId);
            
            return caseRepository.save(caseEntity);
        }).orElseThrow(() -> new RuntimeException("Case not found: " + caseId));
    }
    
    @Override
    public void addNote(Long caseId, Long authorUserId, String text, String visibility) {
        CaseEntity caseEntity = caseRepository.findById(caseId)
            .orElseThrow(() -> new RuntimeException("Case not found: " + caseId));
        UserEntity author = userRepository.findById(authorUserId)
            .orElseThrow(() -> new RuntimeException("Author not found: " + authorUserId));
        
        CaseNoteEntity note = new CaseNoteEntity(caseEntity, author, text, visibility);
        caseNoteRepository.save(note);
        
        logger.info("Note added to case: caseId={}, authorId={}", caseId, authorUserId);
    }
    
    public List<CaseEntity> findByStatus(String status) {
        return caseRepository.findByStatus(status);
    }
}

