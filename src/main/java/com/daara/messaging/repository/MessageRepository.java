package com.daara.messaging.repository;
import com.daara.common.entity.Message;
import com.daara.common.entity.User;
import com.daara.common.entity.Groupe;
import com.daara.common.entity.MessageDestinataire;
import com.daara.common.enums.MessageType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour la gestion des Messages.
 *
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 13/09/2025, vendredi
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /**
     * Trouve tous les messages d'un groupe
     */
    List<Message> findByGroupeOrderByDateEnvoiDesc(Groupe groupe);

    /**
     * Trouve tous les messages d'un groupe avec pagination
     */
    Page<Message> findByGroupe(Groupe groupe, Pageable pageable);

    /**
     * Trouve tous les messages envoyés par un utilisateur
     */
    List<Message> findByEmetteurOrderByDateEnvoiDesc(User emetteur);

    /**
     * Trouve tous les messages envoyés par un utilisateur avec pagination
     */
    Page<Message> findByEmetteur(User emetteur, Pageable pageable);

    /**
     * Trouve les messages par type
     */
    List<Message> findByTypeOrderByDateEnvoiDesc(MessageType type);

    /**
     * Trouve les messages urgents
     */
    @Query("SELECT m FROM Message m WHERE m.messageUrgent = true ORDER BY m.dateEnvoi DESC")
    List<Message> findMessagesUrgents();

    /**
     * Trouve les messages expirés
     */
    @Query("SELECT m FROM Message m WHERE m.expireAt IS NOT NULL AND m.expireAt < :now ORDER BY m.dateEnvoi DESC")
    List<Message> findMessagesExpires(@Param("now") LocalDateTime now);

    /**
     * Trouve les messages avec accusé de réception
     */
    @Query("SELECT m FROM Message m WHERE m.accuseReception = true ORDER BY m.dateEnvoi DESC")
    List<Message> findMessagesAvecAccuseReception();

    /**
     * Trouve les messages ayant des médias
     */
    List<Message> findByMediaIsNotNullOrderByDateEnvoiDesc();

    /**
     * Trouve les messages dans une période
     */
    List<Message> findByDateEnvoiBetweenOrderByDateEnvoiDesc(LocalDateTime dateDebut, LocalDateTime dateFin);

    /**
     * Recherche de messages par contenu
     */
    @Query("SELECT m FROM Message m WHERE " +
            "(LOWER(m.contenu) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(m.sujet) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY m.dateEnvoi DESC")
    List<Message> searchByContenu(@Param("keyword") String keyword);

    /**
     * Recherche de messages par contenu avec pagination
     */
    @Query("SELECT m FROM Message m WHERE " +
            "(LOWER(m.contenu) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(m.sujet) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY m.dateEnvoi DESC")
    Page<Message> searchByContenu(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Trouve les messages avec destinataires multiples
     */
    @Query("SELECT m FROM Message m WHERE SIZE(m.destinataires) > 1 ORDER BY m.dateEnvoi DESC")
    List<Message> findMessagesMultiDestinataires();

    /**
     * Statistiques des messages par jour pour un émetteur
     */
    @Query("SELECT CAST(m.dateEnvoi AS date) as date, COUNT(m) " +
            "FROM Message m WHERE m.emetteur = :emetteur " +
            "GROUP BY CAST(m.dateEnvoi AS date) " +
            "ORDER BY date DESC")
    List<Object[]> getStatistiquesMessagesParJour(@Param("emetteur") User emetteur);

    /**
     * Statistiques par type de message pour un émetteur
     */
    @Query("SELECT m.type, COUNT(m) " +
            "FROM Message m WHERE m.emetteur = :emetteur " +
            "GROUP BY m.type")
    List<Object[]> getStatistiquesParType(@Param("emetteur") User emetteur);

    /**
     * Compte les messages d'un émetteur
     */
    long countByEmetteur(User emetteur);

    /**
     * Compte les messages d'un groupe
     */
    long countByGroupe(Groupe groupe);

    /**
     * Compte les messages d'aujourd'hui pour un émetteur
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.emetteur = :emetteur " +
            "AND CAST(m.dateEnvoi AS date) = CAST(:today AS date)")
    long countMessagesAujourdhui(@Param("emetteur") User emetteur, @Param("today") LocalDate today);

    /**
     * Compte les messages de cette semaine pour un émetteur
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.emetteur = :emetteur " +
            "AND m.dateEnvoi >= :startOfWeek")
    long countMessagesCetteSemaine(@Param("emetteur") User emetteur, @Param("startOfWeek") LocalDateTime startOfWeek);

    /**
     * Messages les plus récents (limité)
     */
    List<Message> findTop10ByOrderByDateEnvoiDesc();

    /**
     * Messages d'un groupe aujourd'hui
     */
    @Query("SELECT m FROM Message m WHERE m.groupe = :groupe " +
            "AND CAST(m.dateEnvoi AS date) = CAST(:today AS date) " +
            "ORDER BY m.dateEnvoi DESC")
    List<Message> findMessagesGroupeAujourdhui(@Param("groupe") Groupe groupe, @Param("today") LocalDate today);

    /**
     * Derniers messages par groupe pour un Oustaz
     */
    @Query("SELECT g, MAX(m.dateEnvoi) FROM Message m " +
            "JOIN m.groupe g WHERE g.oustaz = :oustaz " +
            "GROUP BY g ORDER BY MAX(m.dateEnvoi) DESC")
    List<Object[]> findDerniersMessagesParGroupe(@Param("oustaz") User oustaz);

    /**
     * Supprime les messages expirés
     */
    @Modifying
    @Query("DELETE FROM Message m WHERE m.expireAt IS NOT NULL AND m.expireAt < :now")
    int supprimerMessagesExpires(@Param("now") LocalDateTime now);

    /**
     * Messages d'un utilisateur dans un groupe spécifique
     */
    @Query("SELECT m FROM Message m WHERE m.emetteur = :emetteur AND m.groupe = :groupe ORDER BY m.dateEnvoi DESC")
    List<Message> findByEmetteurAndGroupe(@Param("emetteur") User emetteur, @Param("groupe") Groupe groupe);

    /**
     * Trouve les derniers messages de chaque conversation d'un utilisateur
     * Une conversation peut être :
     * 1. Messages de groupe où l'utilisateur est membre
     * 2. Messages individuels où l'utilisateur est soit émetteur soit destinataire
     */
    @Query("SELECT m FROM Message m WHERE m.id IN (" +
            // Derniers messages des groupes où l'utilisateur est membre (via Talibé)
            "SELECT MAX(mg.id) FROM Message mg " +
            "JOIN mg.groupe g " +
            "JOIN g.talibes t " +
            "WHERE t.id = :userId AND mg.groupe IS NOT NULL " +
            "GROUP BY g.id " +
            "UNION " +
            // Derniers messages des conversations individuelles où l'utilisateur est émetteur
            "SELECT MAX(me.id) FROM Message me " +
            "JOIN me.destinataires md " +
            "WHERE me.emetteur.id = :userId AND me.groupe IS NULL " +
            "GROUP BY md.destinataire.id " +
            "UNION " +
            // Derniers messages des conversations individuelles où l'utilisateur est destinataire
            "SELECT MAX(mr.id) FROM Message mr " +
            "JOIN mr.destinataires mdr " +
            "WHERE mdr.destinataire.id = :userId AND mr.groupe IS NULL " +
            "GROUP BY mr.emetteur.id" +
            ") ORDER BY m.dateEnvoi DESC")
    List<Message> findDerniersMessagesConversations(@Param("userId") Long userId);

    /**
     * Version alternative plus simple pour les derniers messages de conversations individuelles uniquement
     */
    @Query("SELECT m FROM Message m WHERE m.groupe IS NULL AND (" +
            "(m.emetteur.id = :userId) OR " +
            "(m.id IN (SELECT md.message.id FROM MessageDestinataire md WHERE md.destinataire.id = :userId))" +
            ") AND m.id IN (" +
            "SELECT MAX(m2.id) FROM Message m2 " +
            "LEFT JOIN m2.destinataires md2 ON md2.destinataire.id != :userId " +
            "WHERE m2.groupe IS NULL AND (" +
            "(m2.emetteur.id = :userId AND md2.destinataire IS NOT NULL) OR " +
            "(m2.emetteur.id != :userId AND EXISTS(SELECT 1 FROM MessageDestinataire md3 WHERE md3.message = m2 AND md3.destinataire.id = :userId))" +
            ") GROUP BY " +
            "CASE WHEN m2.emetteur.id = :userId THEN md2.destinataire.id ELSE m2.emetteur.id END" +
            ") ORDER BY m.dateEnvoi DESC")
    List<Message> findDerniersMessagesConversationsIndividuelles(@Param("userId") Long userId);

    /**
     * Trouve les derniers messages des groupes où l'utilisateur est membre
     */
    @Query("SELECT m FROM Message m WHERE m.groupe IS NOT NULL AND " +
            "EXISTS(SELECT 1 FROM Groupe g JOIN g.talibes t WHERE g = m.groupe AND t.id = :userId) AND " +
            "m.id IN (" +
            "SELECT MAX(m2.id) FROM Message m2 WHERE m2.groupe = m.groupe GROUP BY m2.groupe.id" +
            ") ORDER BY m.dateEnvoi DESC")
    List<Message> findDerniersMessagesGroupes(@Param("userId") Long userId);


    /**
     * Trouve tous les messages d'une conversation entre deux utilisateurs
     * Une conversation inclut :
     * - Messages envoyés par user1 à user2
     * - Messages envoyés par user2 à user1
     * Exclut les messages de groupe
     */
    @Query("SELECT m FROM Message m WHERE m.groupe IS NULL AND (" +
            "(m.emetteur = :user1 AND EXISTS(SELECT 1 FROM MessageDestinataire md WHERE md.message = m AND md.destinataire = :user2)) OR " +
            "(m.emetteur = :user2 AND EXISTS(SELECT 1 FROM MessageDestinataire md WHERE md.message = m AND md.destinataire = :user1))" +
            ") ORDER BY m.dateEnvoi DESC")
    Page<Message> findConversation(@Param("user1") User user1, @Param("user2") User user2, Pageable pageable);

    /**
     * Trouve les messages non lus d'un utilisateur (toutes conversations confondues)
     */
    @Query("SELECT DISTINCT m FROM Message m JOIN m.destinataires md WHERE " +
            "md.destinataire = :utilisateur AND (md.lu IS NULL OR md.lu = false) " +
            "ORDER BY m.dateEnvoi DESC")
    List<Message> findMessagesNonLus(@Param("utilisateur") User utilisateur);

    /**
     * Compte les messages non lus d'un utilisateur
     */
    @Query("SELECT COUNT(DISTINCT m) FROM Message m JOIN m.destinataires md WHERE " +
            "md.destinataire = :utilisateur AND (md.lu IS NULL OR md.lu = false)")
    long countMessagesNonLus(@Param("utilisateur") User utilisateur);
}