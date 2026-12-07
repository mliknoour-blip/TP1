package metier;

import dao.IDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("metier")
public class MetierIMP implements IMetier {

    private IDao dao;

    public MetierIMP() {
    }

    public MetierIMP(IDao dao) {
        this.dao = dao;
    }

    @Autowired
    public void setDao(IDao dao) {
        this.dao = dao;
    }

    @Override
    public double calcul() {
        double value = dao.getValue();
        return value * 2;
    }
}
