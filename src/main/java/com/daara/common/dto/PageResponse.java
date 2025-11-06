package com.daara.common.dto;

/**
 * @author : Mamadou Cherif KASSE
 * @version : 1.0
 * @email : mamadoucherifkasse@gmail.com
 * @created : 12/09/2025, vendredi
 */
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.validation.constraints.Min;
import java.util.List;

/**
 * Réponse paginée standardisée pour les listes de données.
 * Contient les données et les métadonnées de pagination.
 *
 * @param <T> Type des éléments de la page
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Réponse paginée")
public class PageResponse<T> {

    @Schema(description = "Liste des éléments de la page courante")
    @JsonProperty("content")
    private List<T> content;

    @Schema(description = "Numéro de la page courante (commence à 0)", example = "0")
    @JsonProperty("pageNumber")
    @Min(0)
    private Integer pageNumber;

    @Schema(description = "Taille de la page", example = "20")
    @JsonProperty("pageSize")
    @Min(1)
    private Integer pageSize;

    @Schema(description = "Nombre total d'éléments", example = "150")
    @JsonProperty("totalElements")
    private Long totalElements;

    @Schema(description = "Nombre total de pages", example = "8")
    @JsonProperty("totalPages")
    private Integer totalPages;

    @Schema(description = "Indique si c'est la première page", example = "true")
    @JsonProperty("first")
    private Boolean first;

    @Schema(description = "Indique si c'est la dernière page", example = "false")
    @JsonProperty("last")
    private Boolean last;

    @Schema(description = "Indique s'il y a une page suivante", example = "true")
    @JsonProperty("hasNext")
    private Boolean hasNext;

    @Schema(description = "Indique s'il y a une page précédente", example = "false")
    @JsonProperty("hasPrevious")
    private Boolean hasPrevious;

    @Schema(description = "Nombre d'éléments dans la page courante", example = "20")
    @JsonProperty("numberOfElements")
    private Integer numberOfElements;

    @Schema(description = "Indique si la page est vide", example = "false")
    @JsonProperty("empty")
    private Boolean empty;

    @Schema(description = "Critères de tri appliqués")
    @JsonProperty("sort")
    private SortInfo sort;

    // =============================================================================
    // CONSTRUCTEURS
    // =============================================================================

    /**
     * Constructeur à partir d'une Page Spring Data
     */
    public PageResponse(Page<T> page) {
        this.content = page.getContent();
        this.pageNumber = page.getNumber();
        this.pageSize = page.getSize();
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();
        this.first = page.isFirst();
        this.last = page.isLast();
        this.hasNext = page.hasNext();
        this.hasPrevious = page.hasPrevious();
        this.numberOfElements = page.getNumberOfElements();
        this.empty = page.isEmpty();

        if (page.getSort().isSorted()) {
            this.sort = new SortInfo(page.getSort());
        }
    }

    /**
     * Constructeur manuel pour pagination personnalisée
     */
    public PageResponse(List<T> content, Pageable pageable, long totalElements) {
        this.content = content;
        this.pageNumber = pageable.getPageNumber();
        this.pageSize = pageable.getPageSize();
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / pageSize);
        this.first = pageNumber == 0;
        this.last = pageNumber >= totalPages - 1;
        this.hasNext = pageNumber < totalPages - 1;
        this.hasPrevious = pageNumber > 0;
        this.numberOfElements = content != null ? content.size() : 0;
        this.empty = numberOfElements == 0;

        if (pageable.getSort().isSorted()) {
            this.sort = new SortInfo(pageable.getSort());
        }
    }

    // =============================================================================
    // MÉTHODES FACTORY
    // =============================================================================

    /**
     * Crée une PageResponse à partir d'une Page Spring Data
     */
    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page);
    }

    /**
     * Crée une PageResponse vide
     */
    public static <T> PageResponse<T> empty() {
        return PageResponse.<T>builder()
                .content(List.of())
                .pageNumber(0)
                .pageSize(0)
                .totalElements(0L)
                .totalPages(0)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .numberOfElements(0)
                .empty(true)
                .build();
    }

    /**
     * Crée une PageResponse avec une seule page
     */
    public static <T> PageResponse<T> singlePage(List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .pageNumber(0)
                .pageSize(content.size())
                .totalElements((long) content.size())
                .totalPages(1)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .numberOfElements(content.size())
                .empty(content.isEmpty())
                .build();
    }

    // =============================================================================
    // MÉTHODES UTILITAIRES
    // =============================================================================

    /**
     * Retourne le numéro de la page suivante (1-based pour l'UI)
     */
    public Integer getNextPageNumber() {
        return hasNext ? pageNumber + 2 : null;
    }

    /**
     * Retourne le numéro de la page précédente (1-based pour l'UI)
     */
    public Integer getPreviousPageNumber() {
        return hasPrevious ? pageNumber : null;
    }

    /**
     * Retourne le numéro de la page courante (1-based pour l'UI)
     */
    public Integer getCurrentPageNumber() {
        return pageNumber + 1;
    }

    /**
     * Retourne l'index du premier élément de la page
     */
    public Long getStartIndex() {
        return pageNumber * (long) pageSize + 1;
    }

    /**
     * Retourne l'index du dernier élément de la page
     */
    public Long getEndIndex() {
        return Math.min(getStartIndex() + numberOfElements - 1, totalElements);
    }

    /**
     * Retourne une description textuelle de la pagination
     */
    public String getPaginationInfo() {
        if (totalElements == 0) {
            return "Aucun élément trouvé";
        }

        return String.format("Affichage de %d à %d sur %d éléments (page %d sur %d)",
                getStartIndex(), getEndIndex(), totalElements,
                getCurrentPageNumber(), totalPages);
    }

    /**
     * Vérifie si la pagination est nécessaire
     */
    public boolean isPaginationNeeded() {
        return totalPages > 1;
    }

    // =============================================================================
    // CLASSE INTERNE POUR INFORMATIONS DE TRI
    // =============================================================================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Informations de tri")
    public static class SortInfo {

        @Schema(description = "Indique si un tri est appliqué", example = "true")
        @JsonProperty("sorted")
        private Boolean sorted;

        @Schema(description = "Indique si aucun tri n'est appliqué", example = "false")
        @JsonProperty("unsorted")
        private Boolean unsorted;

        @Schema(description = "Liste des critères de tri")
        @JsonProperty("orders")
        private List<SortOrder> orders;

        public SortInfo(org.springframework.data.domain.Sort sort) {
            this.sorted = sort.isSorted();
            this.unsorted = sort.isUnsorted();
            this.orders = sort.stream()
                    .map(order -> new SortOrder(
                            order.getProperty(),
                            order.getDirection().name()))
                    .toList();
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Ordre de tri")
    public static class SortOrder {

        @Schema(description = "Propriété triée", example = "nom")
        @JsonProperty("property")
        private String property;

        @Schema(description = "Direction du tri", example = "ASC", allowableValues = {"ASC", "DESC"})
        @JsonProperty("direction")
        private String direction;
    }
}
