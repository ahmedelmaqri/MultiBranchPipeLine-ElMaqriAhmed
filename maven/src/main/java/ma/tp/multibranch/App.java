package ma.tp.multibranch;

/** Point d'entrée exécuté par l'étape « Run » du pipeline (java -jar). */
public class App {

    public static void main(String[] args) {
        Calculator calc = new Calculator();
        String branche = System.getenv().getOrDefault("BRANCH_NAME", "locale");
        System.out.println("=== TP MultiBranch Pipeline - El Maqri Ahmed ===");
        System.out.println("Branche : " + branche);
        System.out.println("12 + 30 = " + calc.add(12, 30));
        System.out.println("50 - 8  = " + calc.subtract(50, 8));
        System.out.println("6 x 7   = " + calc.multiply(6, 7));
        System.out.println("84 / 2  = " + calc.divide(84, 2));
        System.out.println("Application exécutée avec succès.");
    }
}
