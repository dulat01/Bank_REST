package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {
    
    @Query("SELECT t FROM Transfer t WHERE t.fromCard = :card OR t.toCard = :card")
    Page<Transfer> findByCard(@Param("card") Card card, Pageable pageable);
    
    @Query("SELECT t FROM Transfer t WHERE t.fromCard.owner.id = :userId OR t.toCard.owner.id = :userId")
    Page<Transfer> findByUserId(@Param("userId") Long userId, Pageable pageable);
}
