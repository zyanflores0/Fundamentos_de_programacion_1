public class Main {
    public static void most(int[] num) {
        for (int i = 0; i < num.length; i++) {
            System.out.print(num[i] + " ");
        }
        System.out.println();
    }

    public static void inve(int[] num) {
        int aux;
        int ini = 0;
        int fin = num.length - 1;

        while (ini < fin) {
            aux = num[ini];
            num[ini] = num[fin];
            num[fin] = aux;

            ini++;
            fin--;
        }
    }

    public static int bus(int[] num, int res) {
        for (int i = 0; i < num.length; i++) {
            if (num[i] == res) {
                return i + 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) {

        int[] numeros = {5, 12, 7, 20, 33, 8, 15, 27, 40, 3};

        System.out.println("Arreglo original:");
        most(numeros);

        inve(numeros);

        System.out.println("Arreglo invertido:");
        most(numeros);

        int res = bus(numeros, 20);
        System.out.println("El 20 esta en la posicion: " + res);

        res = bus(numeros, 99);
        System.out.println("El 99 esta en la posicion: " + res);
    }
}

