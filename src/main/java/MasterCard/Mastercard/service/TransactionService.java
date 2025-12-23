package MasterCard.Mastercard.service;

import MasterCard.Mastercard.model.TransactionEntity;

import java.util.Optional;

public interface TransactionService {

    Optional<TransactionEntity> findById(Long id);

    TransactionEntity ingestAndScore(TransactionEntity rawTransaction);
}
