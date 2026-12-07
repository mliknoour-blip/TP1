package presentation;

import dao.IDao;
import metier.IMetier;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class PresentationAvecAnnotation {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext context = new AnnotationConfigApplicationContext("dao", "metier")) {
            IDao dao = context.getBean(IDao.class);
            IMetier metier = context.getBean(IMetier.class);

            System.out.println("Bean dao scanné : " + dao.getClass().getName());
            System.out.println("Bean metier scanné : " + metier.getClass().getName());
            System.out.println("Résultat (PresentationAvecAnnotation) = " + metier.calcul());
        }
    }
}
