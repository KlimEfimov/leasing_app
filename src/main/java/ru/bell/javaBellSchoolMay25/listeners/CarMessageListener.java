package ru.bell.javaBellSchoolMay25.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;

@Component
@RequiredArgsConstructor
public class CarMessageListener {

    private final CarRepository carRepository;

    @RabbitListener(queues = "${rabbitmq.queue.car}")
    public void handleCarMessage(Car car) {
        carRepository.save(car);
    }

}
