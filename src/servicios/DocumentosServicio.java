package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelos.Documento;

public class DocumentosServicio {

    private static List<Documento> documentos = Collections.emptyList();
    private static String[] encabezados = new String[] { "#", "Primer Apellido", "Segundo Apellido", "Nombres", "Documento" };

    public static String[] getEncabezados() {
        return encabezados;
    }

    public static void cargar(String nombreArchivo) {
        try {
            var lineas = Files.lines(Paths.get(nombreArchivo));
            documentos = lineas
                    .skip(1)
                    .map(linea -> linea.split(";"))
                    .map(partes -> new Documento(partes[0], partes[1], partes[2], partes[3]))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            documentos = Collections.emptyList();
        }
    }

    public static void mostrar(JTable tbl) {
        var datos = documentos.stream()
                .map(documento -> new String[] {
                        String.valueOf(documentos.indexOf(documento) + 1),
                        documento.getApellido1(),
                        documento.getApellido2(),
                        documento.getNombre(),
                        documento.getDocumento()
                })
                .collect(Collectors.toList())
                .toArray(String[][]::new);

        var dtm = new DefaultTableModel(datos, encabezados);
        tbl.setModel(dtm);
    }

    private static boolean esMayor(Documento d1, Documento d2, int criterio) {
        if (criterio == 0) { 
            return d1.getNombreCompleto().compareTo(d2.getNombreCompleto()) > 0 ||
                    (d1.getNombreCompleto().equals(d2.getNombreCompleto())
                            && d1.getDocumento().compareTo(d2.getDocumento()) > 0);
        }
        return d1.getDocumento().compareTo(d2.getDocumento()) > 0 ||
                (d1.getDocumento().equals(d2.getDocumento())
                        && d1.getNombreCompleto().compareTo(d2.getNombreCompleto()) > 0);
    }

    private static void intercambiar(int i, int j) {
        if (0 <= i && i < documentos.size() && 0 <= j && j < documentos.size()) {
            Documento aux = documentos.get(i);
            documentos.set(i, documentos.get(j));
            documentos.set(j, aux);
        }
    }

    // --- ALGORITMOS DE ORDENAMIENTO ---

    public static void ordenarBurbuja(int criterio) {
        for (int i = 0; i < documentos.size() - 1; i++) {
            for (int j = i + 1; j < documentos.size(); j++) {
                if (esMayor(documentos.get(i), documentos.get(j), criterio)) {
                    intercambiar(i, j);
                }
            }
        }
    }

    public static void ordenarSeleccion(int criterio) {
        for (int i = 0; i < documentos.size() - 1; i++) {
            int minimo = i;
            for (int j = i + 1; j < documentos.size(); j++) {
                if (esMayor(documentos.get(minimo), documentos.get(j), criterio)) {
                    minimo = j;
                }
            }
            if (minimo != i) intercambiar(i, minimo);
        }
    }

    public static void ordenarRapido(int criterio) {
        ordenarRapido(0, documentos.size() - 1, criterio);
    }

    private static void ordenarRapido(int inicio, int fin, int criterio) {
        if (inicio < fin) {
            int pivote = getPivote(inicio, fin, criterio);
            ordenarRapido(inicio, pivote - 1, criterio);
            ordenarRapido(pivote + 1, fin, criterio);
        }
    }

    private static int getPivote(int inicio, int fin, int criterio) {
        int pivote = inicio;
        Documento documentoPivote = documentos.get(pivote);
        for (int i = inicio + 1; i <= fin; i++) {
            if (esMayor(documentoPivote, documentos.get(i), criterio)) {
                pivote++;
                intercambiar(i, pivote);
            }
        }
        intercambiar(inicio, pivote);
        return pivote;
    }

    public static void ordenarMezcla(int criterio) {
        ordenarMezcla(0, documentos.size() - 1, criterio);
    }

    private static void ordenarMezcla(int inicio, int fin, int criterio) {
        if (inicio < fin) {
            int medio = (inicio + fin) / 2;
            ordenarMezcla(inicio, medio, criterio);
            ordenarMezcla(medio + 1, fin, criterio);
            mezclar(inicio, medio, fin, criterio);
        }
    }

    private static void mezclar(int inicio, int medio, int fin, int criterio) {
        List<Documento> temp = new ArrayList<>(documentos.subList(inicio, fin + 1));
        int i = 0;
        int j = medio - inicio + 1;
        int k = inicio;
        while (i <= medio - inicio && j <= fin - inicio) {
            if (!esMayor(temp.get(i), temp.get(j), criterio)) {
                documentos.set(k++, temp.get(i++));
            } else {
                documentos.set(k++, temp.get(j++));
            }
        }
        while (i <= medio - inicio) documentos.set(k++, temp.get(i++));
        while (j <= fin - inicio) documentos.set(k++, temp.get(j++));
    }
}