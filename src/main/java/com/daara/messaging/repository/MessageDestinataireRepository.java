package com.daara.messaging.repository;

import com.daara.common.entity.MessageDestinataire;
import com.daara.common.entity.Message;
import com.daara.common.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des MessageDestinataire.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface MessageDestinataireRepository extends JpaRepository<MessageDestinataire, Long> {

    /**
     * Trouve tous les messages reçus par un utilisateur
     */
    List<MessageDestinataire> findByDestinataireOrderByDateReceptionDesc(User destinataire);

    /**
     * Compte tous les messages reçus par un utilisateur
     */
    long countByDestinataire(User destinataire);

    /**
     * Trouve tous les messages reçus par un utilisateur avec pagination
     */
    Page<MessageDestinataire> findByDestinataire(User destinataire, Pageable pageable);

    /**
     * Trouve les messages non lus d'un utilisateur
     */
    @Query("SELECT md FROM MessageDestinataire md WHERE md.destinataire = :destinataire AND (md.lu IS NULL OR md.lu = false) ORDER BY md.dateReception DESC")
    List<MessageDestinataire> findMessagesNonLus(@Param("destinataire") User destinataire);

    /**
     * Compte les messages non lus d'un utilisateur
     */
    @Query("SELECT COUNT(md) FROM MessageDestinataire md WHERE md.destinataire = :destinataire AND (md.lu IS NULL OR md.lu = false)")
    long countMessagesNonLus(@Param("destinataire") User destinataire);

    /**
     * Trouve les messages lus d'un utilisateur
     */
    @Query("SELECT md FROM MessageDestinataire md WHERE md.destinataire = :destinataire AND md.lu = true ORDER BY md.dateLecture DESC")
    List<MessageDestinataire> findMessagesLus(@Param("destinataire") User destinataire);

    /**
     * Trouve un message destinataire spécifique
     */
    Optional<MessageDestinataire> findByMessageAndDestinataire(Message message, User destinataire);

    /**
     * Trouve tous les destinataires d'un message
     */
    List<MessageDestinataire> findByMessageOrderByDateReceptionAsc(Message message);

    /**
     * Marque tous les messages d'un émetteur comme lus pour un destinataire
     */
    @Modifying
    @Query("UPDATE MessageDestinataire md SET md.lu = true, md.dateLecture = :dateLecture " +
            "WHERE md.destinataire = :destinataire AND md.message.emetteur = :emetteur AND (md.lu IS NULL OR md.lu = false)")
    int marquerMessagesCommeLus(@Param("destinataire") User destinataire,
                                @Param("emetteur") User emetteur,
                                @Param("dateLecture") LocalDateTime dateLecture);

    /**
     * Statistiques de lecture pour un émetteur
     */
    @Query("SELECT COUNT(md) as total, " +
            "SUM(CASE WHEN md.lu = true THEN 1 ELSE 0 END) as lus, " +
            "SUM(CASE WHEN md.recu = true THEN 1 ELSE 0 END) as recus " +
            "FROM MessageDestinataire md WHERE md.message.emetteur = :emetteur")
    Object[] getStatistiquesLecture(@Param("emetteur") User emetteur);

    /**
     * Messages reçus aujourd'hui
     */
    @Query("SELECT md FROM MessageDestinataire md WHERE md.destinataire = :destinataire " +
            "AND CAST(md.dateReception AS date) = CAST(CURRENT_DATE AS date) " +
            "ORDER BY md.dateReception DESC")
    List<MessageDestinataire> findMessagesRecusAujourdhui(@Param("destinataire") User destinataire);

    /**
     * Derniers messages reçus (limité)
     */
    List<MessageDestinataire> findTop10ByDestinataireOrderByDateReceptionDesc(User destinataire);

    /**
     * Messages d'un type spécifique pour un destinataire
     */
    @Query("SELECT md FROM MessageDestinataire md WHERE md.destinataire = :destinataire " +
            "AND md.message.type = :type ORDER BY md.dateReception DESC")
    List<MessageDestinataire> findByDestinataireAndMessageType(@Param("destinataire") User destinataire,
                                                               @Param("type") com.daara.common.enums.MessageType type);

    /**
     * Messages urgents non lus pour un destinataire
     */
    @Query("SELECT md FROM MessageDestinataire md WHERE md.destinataire = :destinataire " +
            "AND md.message.messageUrgent = true AND (md.lu IS NULL OR md.lu = false) " +
            "ORDER BY md.dateReception DESC")
    List<MessageDestinataire> findMessagesUrgentsNonLus(@Param("destinataire") User destinataire);

    /**
     * Marque un message comme reçu
     */
    @Modifying
    @Query("UPDATE MessageDestinataire md SET md.recu = true, md.dateReception = :dateReception " +
            "WHERE md.id = :id")
    int marquerCommeRecu(@Param("id") Long id, @Param("dateReception") LocalDateTime dateReception);
}