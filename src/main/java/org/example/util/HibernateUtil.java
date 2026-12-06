package org.example.util;

import org.example.entity.UserEntity;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class HibernateUtil {
    private static final SessionFactory SESSION_FACTORY = buildSessionFactory(); // создаётся один раз тк тяжёлый

    private HibernateUtil() { }

    // Hibernate конфигурация для подключения
    private static SessionFactory buildSessionFactory(){
        try {
            StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
//                    .loadProperties("hibernate.properties")
//                    .applySetting("hibernate.connection.driver_class","org.postgresql.Driver")
//                    .applySetting("hibernate.connection.url","jdbc:postgresql://localhost:5432/userDB")
//
//                    .applySetting("hibernate.connection.username","postgres123")                        // DB login
//                    .applySetting("hibernate.connection.password","postgres123")                        // DB password
//
//                    .applySetting("hibernate.dialect","org.hibernate.dialect.PostgreSQLDialect")
//                    .applySetting("hibernate.hbm2ddl.auto","update")
//                    .applySetting("hibernate.show_sql","true")
//                    .applySetting("hibernate.format_sql","true")
                    .build(); // Hibernate при старте автоматически должен взять файл hibernate.properties

            return new MetadataSources(registry) // источник метаданных (сущностей). Сюда добавляются @Entity-классы чтобы маппить на таблицы
                    .addAnnotatedClass(UserEntity.class)
//                    .addPackage("org.example.entity")
                    .buildMetadata() // скан и сбор метаданных маппинга, проверяет консистентность (типы, связи) и создаёт внутреннее описание, что к чему маппить
                    .buildSessionFactory(); // создаёт SessionFactory. Здесь Hibernate инициализирует connection pool, подключается к БД для hbm2ddl

        } catch (Exception e) { // если на любом шаге ошибка (неверный пароль, нет БД, constraint) -> исключение
            System.out.println("SessionFactory init error: "+e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory(){
        return SESSION_FACTORY;
    }

    // Закрывает фабрику и пул соединений. Нужно вызывать при завершении программы, иначе JVM может висеть из-за незакрытых потоков пула
    public static void shotDown(){
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()){
            SESSION_FACTORY.close();
        }
    }
}
