package com.microservicioHSest.api.dto;

import java.util.List;

/**
 * Resultado paginado con los elementos de la página y metadatos de navegación.
 *
 * @param <T> tipo de elemento contenido en la página
 */
public class PageResponse<T> {
    /** Elementos devueltos en la página solicitada. */
    private List<T> content;
    /** Índice de página basado en cero. */
    private int page;
    /** Cantidad máxima de elementos por página. */
    private int size;
    /** Cantidad total de filas que coinciden con la consulta. */
    private long totalElements;
    /** Número de páginas calculado a partir del total y el tamaño. */
    private int totalPages;
    /** Indica si la página solicitada es la primera. */
    private boolean first;
    /** Indica si la página solicitada es la última. */
    private boolean last;

    /** Constructor vacío requerido para deserialización. */
    public PageResponse() {
    }

    /**
     * Inicializa los elementos y calcula el número de páginas y los indicadores
     * de primera/última página.
     */
    public PageResponse(List<T> content, int page, int size, long totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (size > 0) ? (int) Math.ceil((double) totalElements / size) : 0;
        this.first = (page == 0);
        this.last = (page >= this.totalPages - 1);
    }

    /** Devuelve los elementos de esta página. */
    public List<T> getContent() {
        return content;
    }

    /** Reemplaza la lista de elementos de esta página. */
    public void setContent(List<T> content) {
        this.content = content;
    }

    /** Devuelve el índice de página solicitado (base cero). */
    public int getPage() {
        return page;
    }

    /** Actualiza el índice de página. */
    public void setPage(int page) {
        this.page = page;
    }

    /** Devuelve el tamaño solicitado para cada página. */
    public int getSize() {
        return size;
    }

    /** Actualiza el tamaño de página. */
    public void setSize(int size) {
        this.size = size;
    }

    /** Devuelve el total de elementos de la consulta completa. */
    public long getTotalElements() {
        return totalElements;
    }

    /** Actualiza el total de elementos. */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    /** Devuelve el total de páginas calculado. */
    public int getTotalPages() {
        return totalPages;
    }

    /** Actualiza el total de páginas. */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    /** Indica si esta es la primera página. */
    public boolean isFirst() {
        return first;
    }

    /** Actualiza el indicador de primera página. */
    public void setFirst(boolean first) {
        this.first = first;
    }

    /** Indica si esta es la última página. */
    public boolean isLast() {
        return last;
    }

    /** Actualiza el indicador de última página. */
    public void setLast(boolean last) {
        this.last = last;
    }
}
