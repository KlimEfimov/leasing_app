package ru.bell.javaBellSchoolMay25.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final EntityManagerFactory entityManagerFactory;

    @Bean
    public CommandLineRunner initData(CarRepository carRepository, ClientRepository clientRepository) {
        return args -> {

            EntityManager entityManager = entityManagerFactory.createEntityManager();
            EntityTransaction entityTransaction = entityManager.getTransaction();

            try {
                entityTransaction.begin();
                entityManager.createNativeQuery("TRUNCATE TABLE clients CASCADE").executeUpdate();
                entityManager.createNativeQuery("TRUNCATE TABLE cars CASCADE").executeUpdate();
                entityManager.createNativeQuery("ALTER SEQUENCE clients_id_seq RESTART WITH 1").executeUpdate();
//                entityManager.createNativeQuery("ALTER SEQUENCE cars_id_seq RESTART WITH 1").executeUpdate();
                entityTransaction.commit();

                Car car1 = new Car();
                car1.setVin("XTA210990Y2765432");
                car1.setBrand("Lada");
                car1.setModel("Vesta");
                car1.setYear(2022);
                car1.setPrice(new BigDecimal("1200000.00"));
                car1.setStatus(CarStatus.AVAILABLE);
                carRepository.save(car1);

                Car car2 = new Car();
                car2.setVin("WWW210990Y2765432");
                car2.setBrand("Kia");
                car2.setModel("Rio");
                car2.setYear(2020);
                car2.setPrice(new BigDecimal("1500000.00"));
                car2.setStatus(CarStatus.LEASED);
                carRepository.save(car2);

                Client client1 = new Client();
                client1.setFullName("Иванов Иван Иванович");
                client1.setPassportNumber("1234567890");
                client1.setPhone("+79161234567");
                clientRepository.save(client1);

                Client client2 = new Client();
                client2.setFullName("Петров Петр Иванович");
                client2.setPassportNumber("2345678901");
                client2.setPhone("+79162345678");
                clientRepository.save(client2);

                Client client3 = new Client();
                client3.setFullName("Иванов Иван Иванович");
                client3.setPassportNumber("3456789012");
                client3.setPhone("+79163456789");
                clientRepository.save(client3);

            } catch (Exception e) {
                if (entityTransaction.isActive()) {
                    entityTransaction.rollback();
                }
                throw e;
            } finally {
                entityManager.close();
            }


//            entityManager.createNativeQuery("TRUNCATE TABLE clients CASCADE").executeUpdate();
//            entityManager.createNativeQuery("TRUNCATE TABLE cars CASCADE").executeUpdate();
//
//            // Сброс sequence
//            entityManager.createNativeQuery("ALTER SEQUENCE clients_id_seq RESTART WITH 1").executeUpdate();
//            entityManager.createNativeQuery("ALTER SEQUENCE cars_id_seq RESTART WITH 1").executeUpdate();

//            if (carRepository.count() != 0) {carRepository.deleteAll();}
//            if (clientRepository.count() != 0) {clientRepository.deleteAll();}
//            Car car1 = new Car();
//            car1.setVin("XTA210990Y2765432");
//            car1.setBrand("Lada");
//            car1.setModel("Vesta");
//            car1.setYear(2022);
//            car1.setPrice(new BigDecimal("1200000.00"));
//            car1.setStatus(CarStatus.AVAILABLE);
//            carRepository.save(car1);
//
//            Car car2 = new Car();
//            car2.setVin("WWW210990Y2765432");
//            car2.setBrand("Kia");
//            car2.setModel("Rio");
//            car2.setYear(2020);
//            car2.setPrice(new BigDecimal("1500000.00"));
//            car2.setStatus(CarStatus.LEASED);
//            carRepository.save(car2);
//
//            Client client1 = new Client();
//            client1.setFullName("Иванов Иван Иванович");
//            client1.setPassportNumber("1234567890");
//            client1.setPhone("+79161234567");
//            clientRepository.save(client1);
//
//            Client client2 = new Client();
//            client2.setFullName("Петров Петр Иванович");
//            client2.setPassportNumber("2345678901");
//            client2.setPhone("+79162345678");
//            clientRepository.save(client2);
//
//            Client client3 = new Client();
//            client3.setFullName("Иванов Иван Иванович");
//            client3.setPassportNumber("3456789012");
//            client3.setPhone("+79163456789");
//            clientRepository.save(client3);
        };
    }




}
