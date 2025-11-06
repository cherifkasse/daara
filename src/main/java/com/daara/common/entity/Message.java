package com.daara.common.entity;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 11/09/2025, jeudi
 */
import com.daara.common.enums.MessageType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un message dans le système de messagerie.
 */
@Data
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"emetteur", "destinataires", "groupe", "media"})
@Entity
@Table(name = "messages",
        indexes = {
                @Index(name = "idx_message_emetteur", columnList = "emetteur_id"),
                @Index(name = "idx_message_groupe", columnList = "groupe_id"),
                @Index(name = "idx_message_date", columnList = "date_envoi"),
                @Index(name = "idx_message_type", columnList = "type")
        })
public class Message extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emetteur_id", nullable = false)
    private User emetteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageType type;

    @Size(max = 5000, message = "Le contenu ne peut dépasser 5000 caractères")
    @Column(columnDefinition = "TEXT")
    private String contenu;

    @Size(max = 200, message = "Le sujet ne peut dépasser 200 caractères")
    @Column(length = 200)
    private String sujet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "media_id")
    private Media media;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "groupe_id")
    private Groupe groupe;

    @Column(name = "date_envoi", nullable = false)
    private LocalDateTime dateEnvoi = LocalDateTime.now();

    @Column(name = "message_urgent")
    private Boolean messageUrgent = false;

    @Column(name = "accuse_reception")
    private Boolean accuseReception = false;

    @Column(name = "expire_at")
    private LocalDateTime expireAt;

    @OneToMany(mappedBy = "message", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<MessageDestinataire> destinataires = new ArrayList<>();

    // Méthodes utilitaires
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dateEnvoi == null) {
            dateEnvoi = LocalDateTime.now();
        }
    }

    public void addDestinataire(User destinataire) {
        MessageDestinataire md = new MessageDestinataire();
        md.setMessage(this);
        md.setDestinataire(destinataire);
        md.setDateReception(LocalDateTime.now());
        destinataires.add(md);
    }

    public boolean isExpired() {
        return expireAt != null && LocalDateTime.now().isAfter(expireAt);
    }

    public boolean hasMedia() {
        return media != null;
    }

    public boolean isGroupMessage() {
        return groupe != null;
    }

    public int getNombreDestinaires() {
        return destinataires != null ? destinataires.size() : 0;
    }

    public long getNombreLus() {
        return destinataires != null ?
                destinataires.stream().filter(md -> md.getLu() != null && md.getLu()).count() : 0;
    }
}
