package presentation;

import dao.DaoIMP;
import metier.MetierIMP;

public class PresentationStatique {
    public static void main(String[] args) {
        // Instanciation statique (couplage fort à la création)
        DaoIMP dao = new DaoIMP();
        MetierIMP metier = new MetierIMP();

        // Injection de dépendances par setter
        metier.setDao(dao);

        System.out.println("Résultat (PresentationStatique) = " + metier.calcul());
    }
}
