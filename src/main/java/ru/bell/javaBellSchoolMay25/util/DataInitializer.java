package ru.bell.javaBellSchoolMay25.util;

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
//@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(CarRepository carRepo, ClientRepository clientRepo) {
        return args -> {
            Car car1 = new Car();
            car1.setVin("XTA210990Y2765432");
            car1.setBrand("Lada");
            car1.setModel("Vesta");
            car1.setYear(2022);
            car1.setPrice(new BigDecimal("1200000.00"));
            car1.setStatus(CarStatus.AVAILABLE);
            carRepo.save(car1);

            Car car2 = new Car();
            car2.setVin("WWW210990Y2765432");
            car2.setBrand("Kia");
            car2.setModel("Rio");
            car2.setYear(2020);
            car2.setPrice(new BigDecimal("1500000.00"));
            car2.setStatus(CarStatus.LEASED);
            carRepo.save(car2);

            if (clientRepo.count() == 0) {
                Client client1 = new Client();
                client1.setFullName("Иванов Иван Иванович");
                client1.setPassportNumber("1234567890");
                client1.setPhone("+79161234567");
                clientRepo.save(client1);

                Client client2 = new Client();
                client2.setFullName("Петров Петр Иванович");
                client2.setPassportNumber("2345678901");
                client2.setPhone("+79162345678");
                clientRepo.save(client2);

                Client client3 = new Client();
                client3.setFullName("Иванов Иван Иванович");
                client3.setPassportNumber("3456789012");
                client3.setPhone("+79163456789");
                clientRepo.save(client3);
            }
        };
    }




}
