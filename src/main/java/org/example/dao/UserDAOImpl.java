package org.example.dao;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.example.entity.UserEntity;
import org.example.exception.*;
import org.example.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    // логгер
    private static final Logger log = LogManager.getLogger(UserDAOImpl.class);
//    private static final Logger log = LoggerFactory.getLogger(UserDAOImpl.class);

    @Override
    public UserEntity save(UserEntity userEntity) {
        Transaction transactional = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()){
            transactional = session.beginTransaction(); // BEGIN в PostgreSQL
            session.persist(userEntity); // SQL insert и смена состояния объекта (New -> Managed)
            transactional.commit(); // транзакция идёт в бд

            log.debug("юзер сохранён с ID -> {}", userEntity.getId());

            return userEntity; // тут объект переходит в состояние Detached

        } catch (Exception e) {

            if (transactional != null){
                transactional.rollback(); }

            log.error("ОШИБКА не получилось сохранить юзера -> {}",e.getMessage(),e);

            throw new DAOException("""
                    ОШИБКА при сохранении юзера:
                    """, e);
        }
    }

    @Override
    public Optional<UserEntity> findById(Long id) {
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            UserEntity userEntity = session.get(UserEntity.class, id);

            return Optional.ofNullable(userEntity);

        }catch (Exception e){

            log.error("Юзер не найден по ID id={} -> {}", id, e.getMessage(), e);

            throw new UserNotFoundException(id);
        }
    }

    @Override
    public List<UserEntity> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()){
            return session.createNativeQuery("SELECT * FROM users u ORDER BY u.id",UserEntity.class).getResultList(); // создание запроса
//            return session.createQuery("FROM UserEntity u ORDER BY u.id",UserEntity.class).list(); // создание запроса

        } catch (Exception e) {

            log.error("Не получилось загрузить юзера -> {}", e.getMessage(), e);

            throw new DAOException("""
                    ОШИБКА при загрузке списка юзеров
                    """, e);
        }
    }

    @Override
    public UserEntity update(UserEntity userEntity) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()){
            transaction = session.beginTransaction();
            UserEntity mergeUser = session.merge(userEntity);
            transaction.commit();

            log.debug("Изменить юзера по ID id={}", mergeUser.getId());

            return mergeUser;

        } catch (UserNotFoundException e) {
            throw new UserNotFoundException(userEntity.getId());

        } catch (Exception e) {
            if (transaction != null) { transaction.rollback(); }

            throw new DAOException("""
                    ОШИБКА при изменении юзера %s %s
                    не изменён:
                    """, userEntity.getId().toString(), userEntity.getName(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()){
            transaction = session.beginTransaction();
            UserEntity userEntity = session.get(UserEntity.class, id);

            if (userEntity == null){
                transaction.rollback();
                return false;
            }

            session.remove(userEntity);
            transaction.commit();

            log.debug("Удален юзер с ID: id={}: {}", id, userEntity.getName());

            return true;

        } catch (UserNotFoundException e) {

//            log.error("Юзер не найден по ID id={} -> {}", id, e.getMessage(), e);

            throw new UserNotFoundException(id);

        } catch (Exception e){
            if (transaction != null){
                transaction.rollback();
            }

            log.error("Не удалось удалить юзера по ID id={} {}", id, e.getMessage(), e);

            throw new DAOException("Ошибка при удалении юзера: "+id,e);
        }
    }
}
