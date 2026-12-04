package vetclinic;

import org.hibernate.cfg.Configuration;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class PetJpa {

    public static void main(String[] args) {

        Configuration config = new Configuration();

        config.addAnnotatedClass(Pet.class);

        config.setProperty("hibernate.connection.url",
                "jdbc:mysql://localhost:3306/vetclinic");

        config.setProperty("hibernate.connection.username", "root");

        config.setProperty("hibernate.connection.password",
                System.getenv("MYSQL_PASSWORD"));

        config.setProperty("hibernate.show_sql", "true");

        config.setProperty("hibernate.hbm2ddl.auto", "validate");
        try (SessionFactory factory = config.buildSessionFactory();
             Session session = factory.openSession()) {

            var pets = session.createQuery("FROM Pet", Pet.class).getResultList();

            for (Pet pet : pets) {
                System.out.println(
                        pet.getId() + " | " +
                                pet.getName() + " | " +
                                pet.getSpeciesId() + " | " +
                                pet.getOwnerId()
                );
            }
        }
    }
}