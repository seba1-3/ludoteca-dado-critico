package cl.duoc.ludoteca.util;

import cl.duoc.ludoteca.excepcion.ValidacionException;
import java.util.regex.Pattern;

/** Validaciones de formulario: rechazan datos inválidos con un mensaje que indica qué corregir. */
public final class Validador {
    private static final Pattern CODIGO = Pattern.compile("^(JM|VJ|JR)-\\d{4}$");
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dkK]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
    }

    public static String texto(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' no puede estar vacío.");
        }
        return valor.trim();
    }

    public static <T> T opcion(T valor, String campo) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar un valor en '" + campo + "'.");
        }
        return valor;
    }

    public static int entero(String valor, String campo, int min, int max) throws ValidacionException {
        String t = texto(valor, campo);
        int numero;
        try {
            numero = Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new ValidacionException("'" + campo + "' debe ser un número entero.");
        }
        if (numero < min || numero > max) {
            throw new ValidacionException("'" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return numero;
    }

    public static String codigo(String valor, String tipo) throws ValidacionException {
        String c = texto(valor, "Código").toUpperCase();
        if (!CODIGO.matcher(c).matches()) {
            throw new ValidacionException("El código debe tener el formato XX-0000 con prefijo JM, VJ o JR (ej. JM-0123).");
        }
        String prefijo = switch (tipo) {
            case "Juego de mesa" -> "JM";
            case "Videojuego" -> "VJ";
            default -> "JR";
        };
        if (!c.startsWith(prefijo)) {
            throw new ValidacionException("Para '" + tipo + "' el código debe empezar con " + prefijo + "-.");
        }
        return c;
    }

    public static String rut(String valor) throws ValidacionException {
        String r = texto(valor, "RUT");
        if (!RUT.matcher(r).matches()) {
            throw new ValidacionException("El RUT debe escribirse sin puntos y con guion (ej. 12345678-5).");
        }
        return r.toUpperCase();
    }

    public static String telefono(String valor) throws ValidacionException {
        String t = texto(valor, "Teléfono");
        if (!TELEFONO.matcher(t).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return t;
    }

    public static String correo(String valor) throws ValidacionException {
        String c = texto(valor, "Correo");
        if (!CORREO.matcher(c).matches()) {
            throw new ValidacionException("El correo no tiene un formato válido (ej. nombre@dominio.cl).");
        }
        return c;
    }
}
