package ru.bell.javaBellSchoolMay25.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.util.Queries;

import java.sql.ResultSet;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ClientRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<Client> findAll() {
        return jdbcTemplate.query(Queries.CLIENTS_FIND_ALL, this::mapRow);
    }

    public List<Client> findById(long id) {
        return jdbcTemplate.query(Queries.CLIENTS_FIND_BY_ID,
                ps -> ps.setLong(1, id),
                this::mapRow);
    }

    public List<Client> findByName(String name) {
        return jdbcTemplate.query(Queries.CLIENTS_FIND_BY_NAME,
                ps -> ps.setString(1, name),
                this::mapRow);
    }

    public List<Client> findByPassport(String passport) {
        return jdbcTemplate.query(Queries.CLIENTS_FIND_BY_PASSPORT,
                ps -> ps.setString(1, passport),
                this::mapRow);
    }

    public List<Client> findByPhone(String phone) {
        return jdbcTemplate.query(Queries.CLIENTS_FIND_BY_PHONE,
                ps -> ps.setString(1, phone),
                this::mapRow);
    }

    public Client saveClient(Client client) {
        jdbcTemplate.update(Queries.CLIENTS_SAVE_CLIENT,
                client.getFull_name(),
                client.getPassport_number(),
                client.getPhone());
        List<Client> resultClient = jdbcTemplate.query(Queries.CLIENTS_FIND_BY_PASSPORT,
                ps -> ps.setString(1, client.getPassport_number()),
                this::mapRow);
        return resultClient.getFirst();
    }

    public boolean findPassport(String passport) {
        Integer count = jdbcTemplate.queryForObject(Queries.FIND_PASSPORT, Integer.class, passport);
        return count != null && count > 0;
    }

    public boolean findPhone(String phone) {
        Integer count = jdbcTemplate.queryForObject(Queries.FIND_PHONE, Integer.class, phone);
        return count != null && count > 0;
    }

    private Client mapRow(ResultSet resultSet, int rowNumber) {
        try {
            return new Client(
                    resultSet.getLong("id"),
                    resultSet.getString("full_name"),
                    resultSet.getString("passport_number"),
                    resultSet.getString("phone")
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
