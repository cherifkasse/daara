package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Entité d'association pour les destinataires de messages.
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"message", "destinataire"})
@Entity
@Table(name = "messages_destinataires",
        indexes = {
                @Index(name = "idx_msg_dest_message", columnList = "message_id"),
                @Index(name = "idx_msg_dest_destinataire", columnList = "destinataire_id"),
                @Index(name = "idx_msg_dest_lu", columnList = "lu"),
                @Index(name = "idx_msg_dest_date_lecture", columnList = "date_lecture")
        })
@IdClass(MessageDestinataireId.class)
@Getter
public class MessageDestinataire {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id")
    @EqualsAndHashCode.Include
    private Message message;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id")
    @EqualsAndHashCode.Include
    private User destinataire;

    @Column(name = "lu")
    private Boolean lu = false;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    @Column(name = "archive")
    private Boolean archive = false;

    @Column(name = "favori")
    private Boolean favori = false;

    // Méthodes utilitaires
    public void marquerCommeLu() {
        this.lu = true;
        this.dateLecture = LocalDateTime.now();
    }

    public void marquerCommeNonLu() {
        this.lu = false;
        this.dateLecture = null;
    }

    public void archiverMessage() {
        this.archive = true;
    }

    public void desarchiverMessage() {
        this.archive = false;
    }
}

// Classe pour la clé composite
@Data
@EqualsAndHashCode
class MessageDestinataireId implements java.io.Serializable {
    private Long message;
    private Long destinataire;
}
