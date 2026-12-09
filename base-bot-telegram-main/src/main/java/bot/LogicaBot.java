package bot;

public class LogicaBot {

    // Arreglos paralelos
    private String[] nombres = new String[30];
    private double[] precios = new double[30];
    private int[] existencias = new int[30];

    private int contador = 0;

    // Estados del chatbot
    private String estado = "";
    private String nombreTemporal = "";
    private int productoTemporal = -1;

    private boolean activo = false;

    // Método principal que responde a Telegram
    public String responder(String mensaje) {

        mensaje = mensaje.trim();
        String texto = mensaje.toLowerCase();

        if (texto.equals("hola") || texto.equals("menu")) {
            activo = true;
            estado = "";
            return menu();
        }

        if (!activo) {
            return "Escribe hola para iniciar el inventario.";
        }

        if (texto.equals("cancelar")) {
            estado = "";
            return "Operacion cancelada.\n\n" + menu();
        }

        if (estado.equals("nombre")) {
            nombreTemporal = mensaje;
            estado = "precio";
            return "Escribe el precio del producto:";
        }

        if (estado.equals("precio")) {
            try {
                double precio = Double.parseDouble(mensaje.replace(",", "."));

                if (precio <= 0) {
                    return "El precio debe ser mayor que 0. Intenta nuevamente:";
                }

                precios[contador] = precio;
                estado = "existencia";
                return "Escribe la existencia del producto:";

            } catch (NumberFormatException e) {
                return "Precio invalido. Escribe un numero:";
            }
        }

        if (estado.equals("existencia")) {
            try {
                int existencia = Integer.parseInt(mensaje);

                if (existencia < 0) {
                    return "La existencia no puede ser negativa. Intenta nuevamente:";
                }

                nombres[contador] = nombreTemporal;
                existencias[contador] = existencia;
                contador++;

                estado = "";

                return "Producto agregado correctamente.\n\n" + menu();

            } catch (NumberFormatException e) {
                return "Existencia invalida. Escribe un numero entero:";
            }
        }

        if (estado.equals("buscar")) {
            int indice = buscarProducto(mensaje);
            estado = "";

            if (indice == -1) {
                return "Ese producto no esta registrado.\n\n" + menu();
            }

            return "Producto: " + nombres[indice]
                    + "\nPrecio: $" + precios[indice]
                    + "\nExistencia: " + existencias[indice]
                    + "\n\n" + menu();
        }

        if (estado.equals("venderNombre")) {
            productoTemporal = buscarProducto(mensaje);
            estado = "";

            if (productoTemporal == -1) {
                return "Ese producto no esta registrado.\n\n" + menu();
            }

            estado = "venderCantidad";
            return "Cuantas piezas de " + nombres[productoTemporal]
                    + " deseas vender?";
        }

        if (estado.equals("venderCantidad")) {
            try {
                int cantidad = Integer.parseInt(mensaje);

                if (cantidad <= 0) {
                    return "La cantidad debe ser mayor que cero. Intenta nuevamente:";
                }

                if (cantidad > existencias[productoTemporal]) {
                    estado = "";
                    return "No hay suficientes piezas. Solamente quedan "
                            + existencias[productoTemporal]
                            + ". No se realizo la venta.\n\n" + menu();
                }

                existencias[productoTemporal] -= cantidad;
                estado = "";

                return "Venta realizada correctamente.\nQuedan "
                        + existencias[productoTemporal] + " piezas de "
                        + nombres[productoTemporal] + ".\n\n" + menu();

            } catch (NumberFormatException e) {
                return "Cantidad invalida. Escribe un numero entero:";
            }
        }

// Opciones del menu
        switch (texto) {

            case "1":
                if (contador >= 30) {
                    return "El inventario esta lleno. No caben mas productos.";
                }
                estado = "nombre";
                return "Escribe el nombre del producto:";

            case "2":
                return mostrarInventario();

            case "3":
                estado = "buscar";
                return "Escribe el nombre del producto que deseas buscar:";

            case "4":
                estado = "venderNombre";
                return "Escribe el nombre del producto que deseas vender:";

            case "5":
                return reporte();

            case "6":
                activo = false;
                estado = "";
                return "Gracias por utilizar el inventario. Hasta pronto.";

            default:
                return "Opcion no valida. Escribe un numero del 1 al 6.\n\n" + menu();
        }
    }

    // Metodo para mostrar el menu
    private String menu() {
        return "BIENVENIDO AL INVENTARIO\n\n"
                + "1. Agregar producto\n"
                + "2. Mostrar inventario\n"
                + "3. Buscar producto\n"
                + "4. Vender\n"
                + "5. Reporte\n"
                + "6. Salir\n\n"
                + "Escribe el numero de la opcion que deseas:";
    }

    // Metodo para agregar productos
    private void agregarProducto(String nombre, double precio, int existencia) {
        nombres[contador] = nombre;
        precios[contador] = precio;
        existencias[contador] = existencia;
        contador++;
    }

    // Metodo para mostrar inventario
    private String mostrarInventario() {

        if (contador == 0) {
            return "El inventario esta vacio.";
        }

        String resultado = "INVENTARIO DE PRODUCTOS\n\n";

        for (int i = 0; i < contador; i++) {
            resultado += (i + 1) + ". " + nombres[i]
                    + "\nPrecio: $" + precios[i]
                    + "\nExistencia: " + existencias[i]
                    + "\n\n";
        }

        return resultado;
    }

    // Metodo para buscar productos
    private int buscarProducto(String nombre) {

        for (int i = 0; i < contador; i++) {
            if (nombres[i].equalsIgnoreCase(nombre.trim())) {
                return i;
            }
        }

        return -1;
    }

    // Metodo para generar reporte
    private String reporte() {

        if (contador == 0) {
            return "No hay productos registrados para generar el reporte.";
        }

        double valorTotal = 0;
        int productoCaro = 0;

        for (int i = 0; i < contador; i++) {

            valorTotal += precios[i] * existencias[i];

            if (precios[i] > precios[productoCaro]) {
                productoCaro = i;
            }
        }

        return "REPORTE DEL INVENTARIO\n\n"
                + "Valor total del inventario: $"
                + String.format(java.util.Locale.US, "%.2f", valorTotal)
                + "\nProducto mas caro: " + nombres[productoCaro]
                + "\nPrecio: $"
                + String.format(java.util.Locale.US, "%.2f", precios[productoCaro]);
    }
}