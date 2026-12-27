package com.orderdomain;

import com.orderdomain.cli.Executor;
import com.orderdomain.config.DataLoader;
import com.orderdomain.dao.AccountDao;
import com.orderdomain.dao.OrderDao;
import com.orderdomain.dao.TradeDao;
import com.orderdomain.dao.impl.AccountDaoImpl;
import com.orderdomain.dao.impl.OrderDaoImpl;
import com.orderdomain.dao.impl.TradeDaoImpl;
import com.orderdomain.dao.mapper.AccountRowMapper;
import com.orderdomain.dao.mapper.OrderRowMapper;
import com.orderdomain.dao.mapper.TradeRowMapper;
import com.orderdomain.service.AccountService;
import com.orderdomain.service.MatchingEngine;
import com.orderdomain.service.OrderService;
import com.orderdomain.service.TradeService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Scanner;

public class Main {
    static void main() {

        Properties props = new Properties();
        try (InputStream in = Main.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("application.properties not found on classpath");
            }
            props.load(in);

            StandardEnvironment env = new StandardEnvironment();
            env.getPropertySources().addLast(new PropertiesPropertySource("app", props));

            DriverManagerDataSource dataSource = new DriverManagerDataSource();
            dataSource.setUrl(env.getProperty("spring.datasource.url"));
            dataSource.setUsername(env.getProperty("spring.datasource.username"));
            dataSource.setPassword(env.getProperty("spring.datasource.password"));
            dataSource.setDriverClassName(env.getProperty("spring.datasource.driver-class-name"));

            JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
            AccountDao accountDao = new AccountDaoImpl(jdbcTemplate, new AccountRowMapper(), new OrderRowMapper());
            OrderDao orderDao = new OrderDaoImpl(jdbcTemplate, new OrderRowMapper());
            TradeDao tradeDao = new TradeDaoImpl(jdbcTemplate, new TradeRowMapper());

            AccountService accountService = new AccountService(accountDao);
            TradeService tradeService = new TradeService(tradeDao);
            new DataLoader(tradeService).run();
            ApplicationEventPublisher events = event -> {};
            PlatformTransactionManager txManager = new DataSourceTransactionManager(dataSource);
            TransactionTemplate transactionTemplate = new TransactionTemplate(txManager);
            MatchingEngine matchingEngine = new MatchingEngine(events, accountService, tradeService, tradeDao, orderDao, transactionTemplate);
            OrderService orderService = new OrderService(accountService, orderDao, matchingEngine, events);
            Executor executor = new Executor(accountService, orderService, tradeService);
            executor.init();

            Scanner scanner = new Scanner(System.in);
            boolean exit = false;
            while (!exit) {
                System.out.print("> ");
                String line = scanner.nextLine().trim().toUpperCase();
                exit = executor.dispatchCommand(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
