package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    
    Page<Card> findByOwner(User owner, Pageable pageable);
    
    Page<Card> findByOwnerAndStatus(User owner, CardStatus status, Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE c.owner = :owner AND " +
           "(c.maskedNumber LIKE %:search% OR CAST(c.id AS string) LIKE %:search%)")
    Page<Card> findByOwnerAndSearch(@Param("owner") User owner, 
                                   @Param("search") String search, 
                                   Pageable pageable);
    
    Optional<Card> findByCardNumber(String cardNumber);
    
    List<Card> findByOwnerAndIdIn(User owner, List<Long> cardIds);
    
    boolean existsByCardNumber(String cardNumber);
    
    // Методы для администратора
    Page<Card> findByStatus(CardStatus status, Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE " +
           "(c.maskedNumber LIKE %:search% OR CAST(c.id AS string) LIKE %:search% OR " +
           "LOWER(c.owner.firstName) LIKE LOWER(%:search%) OR " +
           "LOWER(c.owner.lastName) LIKE LOWER(%:search%) OR " +
           "LOWER(c.owner.username) LIKE LOWER(%:search%))")
    Page<Card> findBySearch(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE c.status = :status AND " +
           "(c.maskedNumber LIKE %:search% OR CAST(c.id AS string) LIKE %:search% OR " +
           "LOWER(c.owner.firstName) LIKE LOWER(%:search%) OR " +
           "LOWER(c.owner.lastName) LIKE LOWER(%:search%) OR " +
           "LOWER(c.owner.username) LIKE LOWER(%:search%))")
    Page<Card> findByStatusAndSearch(@Param("status") CardStatus status, 
                                   @Param("search") String search, 
                                   Pageable pageable);
}
