package dao;

import org.springframework.stereotype.Repository;

@Repository("dao")
public class DaoIMP implements IDao {

    @Override
    public double getValue() {
        System.out.println("Version Base de Données (DaoIMP)");
        double data = 25.0;
        return data;
    }
}
