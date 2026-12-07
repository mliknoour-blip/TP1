package presentation;

import dao.IDao;
import metier.IMetier;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Scanner;

public class PresentationDynamique {
    public static void main(String[] args) throws Exception {
        File configFile = new File("config.txt");
        if (!configFile.exists()) {
            configFile = new File("TP1/config.txt");
        }

        try (Scanner scanner = new Scanner(configFile)) {
            String daoClassName = scanner.nextLine().trim();
            String metierClassName = scanner.nextLine().trim();

            // Chargement dynamique des classes
            Class<?> cDao = Class.forName(daoClassName);
            IDao dao = (IDao) cDao.getDeclaredConstructor().newInstance();

            Class<?> cMetier = Class.forName(metierClassName);
            IMetier metier = (IMetier) cMetier.getDeclaredConstructor().newInstance();

            // Injection de dépendance dynamique via la méthode setDao(IDao)
            Method setDaoMethod = cMetier.getMethod("setDao", IDao.class);
            setDaoMethod.invoke(metier, dao);

            System.out.println("Résultat (PresentationDynamique) = " + metier.calcul());
        }
    }
}
