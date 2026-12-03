package co.com.crediya.solicitudes.domain.model;

import java.util.List;

public record Pagina<T>(List<T> contenido, int pagina, int tamano, long totalElementos, int totalPaginas) {

    public static <T> Pagina<T> de(List<T> contenido, int pagina, int tamano, long totalElementos) {
        int totalPaginas = (int) Math.ceil((double) totalElementos / tamano);
        return new Pagina<>(contenido, pagina, tamano, totalElementos, totalPaginas);
    }
}
