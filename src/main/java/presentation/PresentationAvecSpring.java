package presentation;

import dao.IDao;
import metier.IMetier;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class PresentationAvecSpring {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext context = new ClassPathXmlApplicationContext("config.xml")) {
            IDao dao = context.getBean("dao", IDao.class);
            IMetier metier = context.getBean("metier", IMetier.class);

            System.out.println("Bean dao chargé : " + dao.getClass().getName());
            System.out.println("Bean metier chargé : " + metier.getClass().getName());
            System.out.println("Résultat (PresentationAvecSpring - XML) = " + metier.calcul());
        }
    }
}
